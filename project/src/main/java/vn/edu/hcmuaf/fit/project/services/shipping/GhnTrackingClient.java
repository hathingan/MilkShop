package vn.edu.hcmuaf.fit.project.services.shipping;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import vn.edu.hcmuaf.fit.project.config.AppConfig;
import vn.edu.hcmuaf.fit.project.model.shipping.ShippingConstants;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class GhnTrackingClient {
    private static final Gson GSON = new Gson();
    private static final int TIMEOUT_MS = 5000;
    private static final String CREATE_ORDER_PATH = "/shiip/public-api/v2/shipping-order/create";
    private static final String DETAIL_PATH = "/shiip/public-api/v2/shipping-order/detail";

    private final String baseUrl;
    private final String token;
    private final String shopId;
    private final int fromDistrictId;
    private final String fromWardCode;

    public GhnTrackingClient() {
        this.baseUrl = trimTrailingSlash(AppConfig.get("ghn.tracking.base_url", ""));
        this.token = AppConfig.get("ghn.token", "");
        this.shopId = AppConfig.get("ghn.shop_id", "");
        this.fromDistrictId = parseIntSafe(AppConfig.get("ghn.from_district_id", "1454"));
        this.fromWardCode = AppConfig.get("ghn.from_ward_code", "21211");
    }

    public boolean isConfigured() {
        return !isBlank(baseUrl) && !isBlank(token) && !isBlank(shopId);
    }

    public GhnTrackingResult createTestShippingOrder(int orderId) {
        ensureConfigured();

        try {
            JsonObject body = buildDemoCreateOrderPayload(orderId);
            String responseStr = postJson(resolveUrl(CREATE_ORDER_PATH), body.toString());
            if (responseStr == null) {
                return GhnTrackingResult.failure("Khong the ket noi GHN staging/test");
            }

            JsonObject response = GSON.fromJson(responseStr, JsonObject.class);
            if (!isSuccessfulResponse(response) || !hasObject(response, "data")) {
                return GhnTrackingResult.failure("GHN khong tra ve du lieu tao van don hop le");
            }

            JsonObject data = response.getAsJsonObject("data");
            String orderCode = getString(data, "order_code");
            if (isBlank(orderCode)) {
                orderCode = getString(data, "OrderCode");
            }
            if (isBlank(orderCode)) {
                return GhnTrackingResult.failure("GHN khong tra ve ma van don");
            }

            String rawStatus = firstNotBlank(getString(data, "status"), "ready_to_pick");
            return GhnTrackingResult.success(orderCode, rawStatus, mapRawStatus(rawStatus),
                    mapRawStatusMessage(rawStatus), parseTimestamp(data, "expected_delivery_time"));
        } catch (RuntimeException e) {
            logSafe("create GHN order failed: " + e.getClass().getSimpleName());
            return GhnTrackingResult.failure("Khong the tao van don GHN staging/test");
        }
    }

    public GhnTrackingResult getShippingOrderDetail(String orderCode) {
        ensureConfigured();
        if (isBlank(orderCode)) {
            return GhnTrackingResult.failure("Ma van don GHN khong hop le");
        }

        try {
            JsonObject body = new JsonObject();
            body.addProperty("order_code", orderCode.trim());

            String responseStr = postJson(resolveUrl(DETAIL_PATH), body.toString());
            if (responseStr == null) {
                return GhnTrackingResult.failure("Khong the ket noi GHN staging/test");
            }

            JsonObject response = GSON.fromJson(responseStr, JsonObject.class);
            if (!isSuccessfulResponse(response) || !hasObject(response, "data")) {
                return GhnTrackingResult.failure("GHN khong tra ve thong tin van don hop le");
            }

            JsonObject data = response.getAsJsonObject("data");
            String rawStatus = getString(data, "status");
            if (isBlank(rawStatus)) {
                return GhnTrackingResult.failure("GHN khong tra ve trang thai van don");
            }

            String resolvedOrderCode = firstNotBlank(getString(data, "order_code"), orderCode.trim());
            return GhnTrackingResult.success(resolvedOrderCode, rawStatus, mapRawStatus(rawStatus),
                    mapRawStatusMessage(rawStatus), parseTimestamp(data, "expected_delivery_time"));
        } catch (RuntimeException e) {
            logSafe("get GHN detail failed: " + e.getClass().getSimpleName());
            return GhnTrackingResult.failure("Khong the lay trang thai GHN staging/test");
        }
    }

    public String mapRawStatus(String rawStatus) {
        if (rawStatus == null) {
            return ShippingConstants.TrackingStatus.SHIPPING;
        }
        return switch (rawStatus.trim()) {
            case "draft", "ready_to_pick" -> ShippingConstants.TrackingStatus.CREATED;
            case "picking", "picked", "storing", "transporting", "sorting", "delivering" ->
                    ShippingConstants.TrackingStatus.DELIVERING;
            case "waiting_to_return", "return", "return_transporting", "return_sorting", "returning", "returned",
                 "delivery_fail", "waiting_to_retry", "lost", "damage" -> ShippingConstants.TrackingStatus.FAILED;
            case "delivered" -> ShippingConstants.TrackingStatus.DELIVERED;
            case "cancel" -> ShippingConstants.TrackingStatus.CANCELLED;
            default -> ShippingConstants.TrackingStatus.SHIPPING;
        };
    }

    public String mapRawStatusMessage(String rawStatus) {
        if (rawStatus == null) {
            return "Đã bàn giao - Đang giao";
        }
        return switch (rawStatus.trim()) {
            case "draft" -> "Đơn nháp";
            case "ready_to_pick" -> "Chờ bàn giao";
            case "picking", "picked", "storing", "transporting", "sorting", "delivering" ->
                    "Đã bàn giao - Đang giao";
            case "waiting_to_return", "return", "return_transporting", "return_sorting", "returning", "returned" ->
                    "Đã bàn giao - đang hoàn hàng";
            case "delivery_fail", "waiting_to_retry" -> "Chờ xác nhận giao lại";
            case "delivered" -> "Hoàn tất";
            case "cancel" -> "Đơn hủy";
            case "lost", "damage" -> "Hàng thất lạc - hư hỏng";
            default -> "Đã bàn giao - Đang giao";
        };
    }

    private void ensureConfigured() {
        if (!isConfigured()) {
            throw new IllegalStateException("Thieu cau hinh GHN staging/test: base URL, token hoac shop id");
        }
    }

    private String postJson(String urlStr, String jsonBody) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Token", token);
            conn.setRequestProperty("ShopId", shopId);
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }

            return readResponse(conn, "POST GHN");
        } catch (IOException e) {
            logSafe("POST GHN failed: " + e.getClass().getSimpleName());
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String getJson(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Token", token);
            conn.setRequestProperty("ShopId", shopId);
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);

            return readResponse(conn, "GET GHN");
        } catch (IOException e) {
            logSafe("GET GHN failed: " + e.getClass().getSimpleName());
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readResponse(HttpURLConnection conn, String operation) throws IOException {
        int status = conn.getResponseCode();
        if (status < 200 || status >= 300) {
            logSafe(operation + " returned HTTP " + status);
            return null;
        }

        try (Scanner scanner = new Scanner(conn.getInputStream(), StandardCharsets.UTF_8.name())) {
            scanner.useDelimiter("\\A");
            return scanner.hasNext() ? scanner.next() : null;
        }
    }

    private JsonObject buildDemoCreateOrderPayload(int orderId) {
        JsonObject body = new JsonObject();
        body.addProperty("payment_type_id", parseIntSafe(AppConfig.get("ghn.demo.payment_type_id", "2")));
        body.addProperty("note", "Demo tracking order " + orderId);
        body.addProperty("required_note", AppConfig.get("ghn.demo.required_note", "KHONGCHOXEMHANG"));
        body.addProperty("from_name", AppConfig.get("ghn.demo.from_name", "Milk Shop"));
        body.addProperty("from_phone", AppConfig.get("ghn.demo.from_phone", "0900000000"));
        body.addProperty("from_address", AppConfig.get("ghn.demo.from_address", "Milk Shop"));
        body.addProperty("from_ward_name", AppConfig.get("ghn.demo.from_ward_name", "Phuong 1"));
        body.addProperty("from_district_name", AppConfig.get("ghn.demo.from_district_name", "Quan 1"));
        body.addProperty("from_province_name", AppConfig.get("ghn.demo.from_province_name", "TP Ho Chi Minh"));
        body.addProperty("from_district_id", fromDistrictId);
        body.addProperty("from_ward_code", fromWardCode);
        body.addProperty("to_name", AppConfig.get("ghn.demo.to_name", "Khach hang demo"));
        body.addProperty("to_phone", AppConfig.get("ghn.demo.to_phone", "0900000001"));
        body.addProperty("to_address", AppConfig.get("ghn.demo.to_address", "Dia chi giao hang demo"));
        body.addProperty("to_ward_code", AppConfig.get("ghn.demo.to_ward_code", "21211"));
        body.addProperty("to_district_id", parseIntSafe(AppConfig.get("ghn.demo.to_district_id", "1454")));
        body.addProperty("weight", parseIntSafe(AppConfig.get("ghn.demo.weight", "500")));
        body.addProperty("length", parseIntSafe(AppConfig.get("ghn.demo.length", "10")));
        body.addProperty("width", parseIntSafe(AppConfig.get("ghn.demo.width", "10")));
        body.addProperty("height", parseIntSafe(AppConfig.get("ghn.demo.height", "10")));
        body.addProperty("service_type_id", parseIntSafe(AppConfig.get("ghn.demo.service_type_id", "2")));

        JsonObject item = new JsonObject();
        item.addProperty("name", "San pham demo");
        item.addProperty("quantity", 1);
        item.addProperty("weight", parseIntSafe(AppConfig.get("ghn.demo.weight", "500")));

        com.google.gson.JsonArray items = new com.google.gson.JsonArray();
        items.add(item);
        body.add("items", items);

        return body;
    }

    private boolean isSuccessfulResponse(JsonObject response) {
        if (response == null) {
            return false;
        }
        if (!response.has("code") || response.get("code").isJsonNull()) {
            return response.has("data") && !response.get("data").isJsonNull();
        }
        return response.get("code").getAsInt() == 200;
    }

    private boolean hasObject(JsonObject object, String memberName) {
        return object != null
                && object.has(memberName)
                && !object.get(memberName).isJsonNull()
                && object.get(memberName).isJsonObject();
    }

    private String getString(JsonObject object, String memberName) {
        if (object == null || !object.has(memberName) || object.get(memberName).isJsonNull()) {
            return null;
        }
        JsonElement element = object.get(memberName);
        return element.isJsonPrimitive() ? element.getAsString() : null;
    }

    private Timestamp parseTimestamp(JsonObject object, String memberName) {
        String value = getString(object, memberName);
        if (isBlank(value)) {
            return null;
        }
        try {
            return Timestamp.from(Instant.parse(value));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String resolveUrl(String path) {
        return baseUrl + path;
    }

    private String firstNotBlank(String first, String fallback) {
        return isBlank(first) ? fallback : first;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String trimTrailingSlash(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static int parseIntSafe(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private void logSafe(String message) {
        System.err.println("[GhnTrackingClient] " + message);
    }
}

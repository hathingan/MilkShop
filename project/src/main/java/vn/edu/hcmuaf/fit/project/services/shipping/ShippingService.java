package vn.edu.hcmuaf.fit.project.services.shipping;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import vn.edu.hcmuaf.fit.project.config.AppConfig;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Tính phí vận chuyển qua GHN API.
 * Nếu API lỗi hoặc timeout → fallback tính đơn giản theo vùng.
 */
public class ShippingService {

    private static final Gson GSON = new Gson();
    private static final int TIMEOUT_MS = 5000; // 5 giây

    private static final String DEFAULT_GHN_BASE_URL = "https://online-gateway.ghn.vn";
    private static final String FEE_PATH = "/shiip/public-api/v2/shipping-order/fee";
    private static final String LEADTIME_PATH = "/shiip/public-api/v2/shipping-order/leadtime";
    private static final String AVAILABLE_SERVICES_PATH = "/shiip/public-api/v2/shipping-order/available-services";
    private static final String PROVINCE_PATH = "/shiip/public-api/master-data/province";
    private static final String DISTRICT_PATH = "/shiip/public-api/master-data/district";
    private static final String WARD_PATH = "/shiip/public-api/master-data/ward";

    // Config từ .env/db.properties
    private final String ghnBaseUrl;
    private final String ghnToken;
    private final String ghnShopId;
    private final int fromDistrictId;
    private final String fromWardCode;

    public ShippingService() {
        this.ghnBaseUrl = trimTrailingSlash(AppConfig.get("ghn.tracking.base_url", DEFAULT_GHN_BASE_URL));
        this.ghnToken = AppConfig.get("ghn.token", "");
        this.ghnShopId = AppConfig.get("ghn.shop_id", "");
        this.fromDistrictId = parseIntSafe(AppConfig.get("ghn.from_district_id", "1454"));
        this.fromWardCode = AppConfig.get("ghn.from_ward_code", "21211");

        if (this.ghnToken.isEmpty()) {
            System.err.println("[ShippingService] WARNING: ghn.token is empty! .env may not be loaded. " +
                    "Check AppConfig logs. hasKey(ghn.token)=" + AppConfig.hasKey("ghn.token"));
        }
    }

    /**
     * Kết quả tính phí ship.
     */
    public static class ShippingResult {
        public final double fee;           // Phí ship (VND)
        public final int estimatedDays;    // Số ngày giao dự kiến
        public final boolean fromApi;      // true = từ GHN API, false = fallback

        public ShippingResult(double fee, int estimatedDays, boolean fromApi) {
            this.fee = fee;
            this.estimatedDays = estimatedDays;
            this.fromApi = fromApi;
        }
    }

    /**
     * Tính phí ship.
     *
     * @param toDistrictId  Mã quận/huyện người nhận (GHN district ID)
     * @param toWardCode    Mã phường/xã người nhận (GHN ward code)
     * @param serviceType   1 = Express (giao nhanh), 2 = Standard (tiêu chuẩn)
     * @param weightGram    Trọng lượng hàng (gram), mặc định 500g nếu <= 0
     * @param insuranceValue Giá trị hàng hóa (VND) để tính phí bảo hiểm
     * @return ShippingResult
     */
    public ShippingResult calculateFee(int toDistrictId, String toWardCode,
                                       int serviceType, int weightGram, long insuranceValue) {
        // Nếu chưa config GHN token → dùng fallback luôn
        if (ghnToken.isEmpty() || ghnShopId.isEmpty()) {
            return fallbackCalculate(toDistrictId, serviceType);
        }

        if (weightGram <= 0) weightGram = 500;

        try {
            // Bước 1: Lấy service_id khả dụng cho route này
            int serviceId = getAvailableServiceId(toDistrictId);
            if (serviceId <= 0) {
                return fallbackCalculate(toDistrictId, serviceType);
            }

            // Bước 2: Gọi fee API với service_id cụ thể
            JsonObject body = new JsonObject();
            body.addProperty("from_district_id", fromDistrictId);
            body.addProperty("from_ward_code", fromWardCode);
            body.addProperty("to_district_id", toDistrictId);
            body.addProperty("to_ward_code", toWardCode != null ? toWardCode : "");
            body.addProperty("service_id", serviceId);
            body.addProperty("weight", weightGram);
            body.addProperty("insurance_value", insuranceValue);

            String responseStr = postJson(resolveUrl(FEE_PATH), body.toString());
            if (responseStr == null) return fallbackCalculate(toDistrictId, serviceType);

            JsonObject resp = GSON.fromJson(responseStr, JsonObject.class);
            int code = resp.has("code") ? resp.get("code").getAsInt() : -1;
            if (code != 200 || !resp.has("data")) {
                return fallbackCalculate(toDistrictId, serviceType);
            }

            JsonObject data = resp.getAsJsonObject("data");
            double totalFee = data.has("total") ? data.get("total").getAsDouble() : 0;

            // Tính thời gian giao
            int days = estimateLeadtime(toDistrictId, toWardCode, serviceId);

            return new ShippingResult(totalFee, days, true);

        } catch (Exception e) {
            e.printStackTrace();
            return fallbackCalculate(toDistrictId, serviceType);
        }
    }

    /**
     * Lấy service_id khả dụng cho route (ưu tiên "Hàng nhẹ" service_type_id=2).
     */
    private int getAvailableServiceId(int toDistrictId) {
        try {
            JsonObject body = new JsonObject();
            body.addProperty("from_district", fromDistrictId);
            body.addProperty("to_district", toDistrictId);
            body.addProperty("shop_id", Integer.parseInt(ghnShopId));

            String resp = postJson(resolveUrl(AVAILABLE_SERVICES_PATH), body.toString());
            if (resp == null) return 0;

            JsonObject json = GSON.fromJson(resp, JsonObject.class);
            if (!json.has("data") || json.get("data").isJsonNull()) return 0;

            // Ưu tiên service_type_id = 2 (Hàng nhẹ / E-commerce standard)
            int fallbackId = 0;
            for (var el : json.getAsJsonArray("data")) {
                JsonObject svc = el.getAsJsonObject();
                int svcId = svc.has("service_id") ? svc.get("service_id").getAsInt() : 0;
                int svcType = svc.has("service_type_id") ? svc.get("service_type_id").getAsInt() : 0;
                if (svcType == 2) return svcId; // Ưu tiên "Hàng nhẹ"
                if (fallbackId == 0 && svcId > 0) fallbackId = svcId;
            }
            return fallbackId;
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Tính thời gian giao hàng dự kiến (ngày).
     */
    private int estimateLeadtime(int toDistrictId, String toWardCode, int serviceId) {
        try {
            JsonObject body = new JsonObject();
            body.addProperty("from_district_id", fromDistrictId);
            body.addProperty("from_ward_code", fromWardCode);
            body.addProperty("to_district_id", toDistrictId);
            body.addProperty("to_ward_code", toWardCode != null ? toWardCode : "");
            body.addProperty("service_id", serviceId);

            String responseStr = postJson(resolveUrl(LEADTIME_PATH), body.toString());
            if (responseStr == null) return 2;

            JsonObject resp = GSON.fromJson(responseStr, JsonObject.class);
            int code = resp.has("code") ? resp.get("code").getAsInt() : -1;
            if (code != 200 || !resp.has("data")) {
                return 2;
            }

            JsonObject data = resp.getAsJsonObject("data");
            if (data.has("leadtime")) {
                long leadtime = data.get("leadtime").getAsLong();
                long now = System.currentTimeMillis() / 1000;
                long diffDays = (leadtime - now) / 86400;
                return Math.max(1, (int) diffDays);
            }
        } catch (Exception e) {
            // Ignore, dùng fallback
        }
        return 2;
    }

    /**
     * Fallback: tính phí đơn giản khi GHN API không khả dụng.
     * - Nội thành (cùng quận với shop): miễn phí standard, 25k express
     * - Ngoại thành: 30k standard, 55k express
     */
    private ShippingResult fallbackCalculate(int toDistrictId, int serviceType) {
        boolean sameDistrict = (toDistrictId == fromDistrictId);

        double fee;
        int days;

        if (serviceType == 1) {
            // Express
            fee = sameDistrict ? 25000 : 55000;
            days = sameDistrict ? 1 : 2;
        } else {
            // Standard
            fee = sameDistrict ? 0 : 30000;
            days = sameDistrict ? 2 : 4;
        }

        return new ShippingResult(fee, days, false);
    }

    /**
     * POST JSON tới GHN API.
     */
    private String postJson(String urlStr, String jsonBody) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Token", ghnToken);
            conn.setRequestProperty("ShopId", ghnShopId);
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            java.io.InputStream is = (status >= 200 && status < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();

            if (is == null) return null;

            try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8.name())) {
                scanner.useDelimiter("\\A");
                return scanner.hasNext() ? scanner.next() : null;
            }

        } catch (IOException e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private String getJson(String urlStr) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Token", ghnToken);
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);

            int status = conn.getResponseCode();
            java.io.InputStream is = (status >= 200 && status < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();
            if (is == null) return null;

            try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8.name())) {
                scanner.useDelimiter("\\A");
                return scanner.hasNext() ? scanner.next() : null;
            }
        } catch (IOException e) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // ─── Resolve tên quận/phường → mã GHN ───────────────────────────────

    /**
     * Kết quả resolve địa chỉ text → mã GHN.
     */
    public static class GhnLocation {
        public final int districtId;
        public final String wardCode;

        public GhnLocation(int districtId, String wardCode) {
            this.districtId = districtId;
            this.wardCode = wardCode;
        }
    }

    /**
     * Resolve tên tỉnh + quận + phường → mã GHN (districtId + wardCode).
     * Dùng GHN master data API, tìm kiếm fuzzy theo tên.
     */
    public GhnLocation resolveLocation(String provinceName, String districtName, String wardName) {
        if (ghnToken.isEmpty()) return null;
        if (districtName == null || districtName.isBlank()) return null;

        try {
            // Bước 1: Tìm province
            int provinceId = resolveProvinceId(provinceName);
            if (provinceId <= 0) return null;

            // Bước 2: Tìm district trong province
            int districtId = resolveDistrictId(provinceId, districtName);
            if (districtId <= 0) return null;

            // Bước 3: Tìm ward trong district
            String wardCode = resolveWardCode(districtId, wardName);

            return new GhnLocation(districtId, wardCode != null ? wardCode : "");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private int resolveProvinceId(String provinceName) {
        if (provinceName == null || provinceName.isBlank()) return 0;
        String resp = getJson(resolveUrl(PROVINCE_PATH));
        if (resp == null) return 0;

        JsonObject json = GSON.fromJson(resp, JsonObject.class);
        if (!json.has("data") || json.get("data").isJsonNull()) return 0;

        String target = normalize(provinceName);
        int bestId = 0;
        int bestScore = 0;

        for (var el : json.getAsJsonArray("data")) {
            JsonObject p = el.getAsJsonObject();
            String[] names = {
                p.has("ProvinceName") ? p.get("ProvinceName").getAsString() : "",
                p.has("NameExtension") ? p.get("NameExtension").toString() : ""
            };
            for (String n : names) {
                int score = fuzzyScore(normalize(n), target);
                if (score > bestScore) {
                    bestScore = score;
                    bestId = p.get("ProvinceID").getAsInt();
                }
            }
        }
        return bestScore >= 3 ? bestId : 0;
    }

    private int resolveDistrictId(int provinceId, String districtName) {
        if (districtName == null || districtName.isBlank()) return 0;

        JsonObject body = new JsonObject();
        body.addProperty("province_id", provinceId);
        String resp = postJson(resolveUrl(DISTRICT_PATH), body.toString());
        if (resp == null) return 0;

        JsonObject json = GSON.fromJson(resp, JsonObject.class);
        if (!json.has("data") || json.get("data").isJsonNull()) return 0;

        String target = normalize(districtName);
        int bestId = 0;
        int bestScore = 0;

        for (var el : json.getAsJsonArray("data")) {
            JsonObject d = el.getAsJsonObject();
            String name = d.has("DistrictName") ? d.get("DistrictName").getAsString() : "";
            int score = fuzzyScore(normalize(name), target);
            // Cũng check NameExtension nếu có
            if (d.has("NameExtension") && d.get("NameExtension").isJsonArray()) {
                for (var ext : d.getAsJsonArray("NameExtension")) {
                    int s2 = fuzzyScore(normalize(ext.getAsString()), target);
                    if (s2 > score) score = s2;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                bestId = d.get("DistrictID").getAsInt();
            }
        }
        return bestScore >= 3 ? bestId : 0;
    }

    private String resolveWardCode(int districtId, String wardName) {
        if (wardName == null || wardName.isBlank()) return null;

        JsonObject body = new JsonObject();
        body.addProperty("district_id", districtId);
        String resp = postJson(resolveUrl(WARD_PATH), body.toString());
        if (resp == null) return null;

        JsonObject json = GSON.fromJson(resp, JsonObject.class);
        if (!json.has("data") || json.get("data").isJsonNull()) return null;

        String target = normalize(wardName);
        String bestCode = null;
        int bestScore = 0;

        for (var el : json.getAsJsonArray("data")) {
            JsonObject w = el.getAsJsonObject();
            String name = w.has("WardName") ? w.get("WardName").getAsString() : "";
            int score = fuzzyScore(normalize(name), target);
            if (w.has("NameExtension") && w.get("NameExtension").isJsonArray()) {
                for (var ext : w.getAsJsonArray("NameExtension")) {
                    int s2 = fuzzyScore(normalize(ext.getAsString()), target);
                    if (s2 > score) score = s2;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                bestCode = w.get("WardCode").getAsString();
            }
        }
        return bestScore >= 2 ? bestCode : null;
    }

    /**
     * Normalize tên địa chỉ: lowercase, bỏ dấu prefix (Quận, Huyện, Phường, Xã, TP, Thành phố...)
     */
    private static String normalize(String s) {
        if (s == null) return "";
        String lower = s.toLowerCase().trim()
                .replaceAll("[\"\\[\\],]", "") // bỏ ký tự JSON
                .replaceAll("^(thành phố|tp\\.?|tỉnh|quận|huyện|thị xã|thị trấn|phường|xã)\\s*", "")
                .replaceAll("\\s+", " ")
                .trim();
        return lower;
    }

    /**
     * Fuzzy score: so sánh 2 chuỗi đã normalize.
     * Ưu tiên exact match > contains > word overlap.
     */
    private static int fuzzyScore(String a, String b) {
        if (a.isEmpty() || b.isEmpty()) return 0;
        if (a.equals(b)) return 100;
        if (a.contains(b) || b.contains(a)) return 50;

        String[] wordsA = a.split("\\s+");
        String[] wordsB = b.split("\\s+");
        int score = 0;
        for (String wa : wordsA) {
            if (wa.length() < 2) continue; // bỏ từ quá ngắn
            for (String wb : wordsB) {
                if (wb.length() < 2) continue;
                if (wa.equals(wb)) score += 5;
                else if (wa.contains(wb) || wb.contains(wa)) score += 3;
            }
        }
        return score;
    }

    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String resolveUrl(String path) {
        return ghnBaseUrl + path;
    }

    private static String trimTrailingSlash(String value) {
        if (value == null || value.isBlank()) {
            return DEFAULT_GHN_BASE_URL;
        }
        String trimmed = value.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}

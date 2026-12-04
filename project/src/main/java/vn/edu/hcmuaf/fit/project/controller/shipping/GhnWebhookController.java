package vn.edu.hcmuaf.fit.project.controller.shipping;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.model.shipping.ShipmentTimelineView;
import vn.edu.hcmuaf.fit.project.services.shipping.ShipmentService;
import vn.edu.hcmuaf.fit.project.util.OrderGson;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Map;

@WebServlet(name = "GhnWebhookController", urlPatterns = {"/api/ghn/webhook"})
public class GhnWebhookController extends HttpServlet {
    private final transient ShipmentService shipmentService = new ShipmentService();
    private final transient Gson gson = OrderGson.withNullSerialized();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");

        JsonObject body = readJsonObject(request);
        String orderCode = firstNotBlank(
                getString(body, "OrderCode"),
                getString(body, "order_code"),
                getString(body, "orderCode")
        );
        String rawStatus = firstNotBlank(getString(body, "Status"), getString(body, "status"));
        Timestamp eventTime = parseTimestamp(firstNotBlank(
                getString(body, "Time"),
                getString(body, "time"),
                getString(body, "UpdatedDate"),
                getString(body, "updated_date")
        ));
        String location = firstNotBlank(
                getString(body, "Warehouse"),
                getString(body, "warehouse"),
                getString(body, "Location"),
                getString(body, "location"),
                "GHN"
        );

        try {
            ShipmentTimelineView timeline = shipmentService.syncGhnWebhook(orderCode, rawStatus, eventTime, location);
            writeJson(response, Map.of(
                    "success", true,
                    "message", "Da dong bo webhook GHN",
                    "data", timeline
            ));
        } catch (Exception e) {
            writeJson(response, Map.of(
                    "success", false,
                    "message", e.getMessage() == null ? "Khong the xu ly webhook GHN" : e.getMessage()
            ));
        }
    }

    private JsonObject readJsonObject(HttpServletRequest request) throws IOException {
        String json = request.getReader().lines().reduce("", (a, b) -> a + b);
        if (json == null || json.isBlank()) {
            return new JsonObject();
        }
        try {
            JsonElement parsed = JsonParser.parseString(json);
            return parsed != null && parsed.isJsonObject() ? parsed.getAsJsonObject() : new JsonObject();
        } catch (RuntimeException e) {
            return new JsonObject();
        }
    }

    private String getString(JsonObject object, String memberName) {
        if (object == null || memberName == null
                || !object.has(memberName) || object.get(memberName).isJsonNull()) {
            return "";
        }
        JsonElement element = object.get(memberName);
        return element.isJsonPrimitive() ? element.getAsString().trim() : "";
    }

    private String firstNotBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return "";
    }

    private Timestamp parseTimestamp(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String normalized = raw.trim();
        try {
            return Timestamp.from(Instant.parse(normalized));
        } catch (DateTimeParseException ignored) {
        }
        if (normalized.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}")) {
            normalized = normalized + ":00";
        }
        if (normalized.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}")) {
            normalized = normalized + ":00";
        }
        try {
            return Timestamp.valueOf(normalized.replace("T", " "));
        } catch (IllegalArgumentException ignored) {
            try {
                return Timestamp.valueOf(LocalDateTime.parse(normalized));
            } catch (DateTimeParseException e) {
                return null;
            }
        }
    }

    private void writeJson(HttpServletResponse response, Object payload) throws IOException {
        response.getWriter().write(gson.toJson(payload));
    }
}

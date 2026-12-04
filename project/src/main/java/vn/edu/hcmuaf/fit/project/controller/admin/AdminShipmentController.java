package vn.edu.hcmuaf.fit.project.controller.admin;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.shipping.ShipmentTimelineView;
import vn.edu.hcmuaf.fit.project.services.shipping.ShipmentService;
import vn.edu.hcmuaf.fit.project.util.OrderGson;

import java.io.IOException;
import java.lang.reflect.Type;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "AdminShipmentController", urlPatterns = {"/api/admin/shipments", "/api/admin/shipments/*"})
public class AdminShipmentController extends HttpServlet {
    private final transient ShipmentService shipmentService = new ShipmentService();
    private final transient Gson gson = OrderGson.withNullSerialized();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            writeJson(response, Map.of("success", false, "message", "Chi admin moi duoc xem tracking"));
            return;
        }

        Integer orderId = parseIdFromPath(request.getPathInfo());
        if (orderId == null || orderId <= 0) {
            badRequest(response, "Order id khong hop le");
            return;
        }

        try {
            ShipmentTimelineView timeline = shipmentService.getAdminTimeline(orderId);
            writeJson(response, Map.of("success", true, "data", timeline));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writeJson(response, Map.of("success", false, "message", e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("application/json;charset=UTF-8");
        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            writeJson(response, Map.of("success", false, "message", "Chi admin moi duoc cap nhat tracking"));
            return;
        }

        String[] segments = pathSegments(request.getPathInfo());
        if (segments.length < 2) {
            badRequest(response, "Duong dan shipment khong hop le");
            return;
        }

        Integer id = parseInteger(segments[0]);
        if (id == null || id <= 0) {
            badRequest(response, "Id khong hop le");
            return;
        }

        Map<String, Object> body = readJsonObject(request);
        try {
            if ("tracking".equalsIgnoreCase(segments[1])) {
                createTracking(response, id, body);
                return;
            }
            if ("events".equalsIgnoreCase(segments[1])) {
                addEvent(response, id, body);
                return;
            }
            if ("sync-ghn".equalsIgnoreCase(segments[1])) {
                syncGhn(response, id);
                return;
            }
            badRequest(response, "Hanh dong shipment khong hop le");
        } catch (IllegalArgumentException e) {
            badRequest(response, e.getMessage());
        } catch (IllegalStateException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJson(response, Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writeJson(response, Map.of("success", false, "message", e.getMessage()));
        }
    }

    private void createTracking(HttpServletResponse response, int orderId, Map<String, Object> body) throws IOException {
        String carrierCode = stringValue(body.get("carrierCode"));
        String carrierName = stringValue(body.get("carrierName"));
        if (carrierCode.isBlank()) {
            throw new IllegalArgumentException("Can chon doi tac van chuyen");
        }
        ShipmentTimelineView timeline = shipmentService.createAdminShipment(orderId, carrierCode, carrierName);
        writeJson(response, Map.of(
                "success", true,
                "message", "Da cap nhat tracking giao hang",
                "data", timeline
        ));
    }

    private void addEvent(HttpServletResponse response, int shipmentId, Map<String, Object> body) throws IOException {
        String eventStatus = stringValue(body.get("eventStatus"));
        String eventMessage = stringValue(body.get("eventMessage"));
        String eventLocation = stringValue(body.get("eventLocation"));
        Timestamp eventTime = parseTimestamp(stringValue(body.get("eventTime")));

        ShipmentTimelineView timeline = shipmentService.addEvent(
                shipmentId, eventStatus, eventMessage, eventLocation, eventTime);
        writeJson(response, Map.of(
                "success", true,
                "message", "Da them moc timeline",
                "data", timeline
        ));
    }

    private void syncGhn(HttpServletResponse response, int orderId) throws IOException {
        ShipmentTimelineView timeline = shipmentService.syncGhnShipment(orderId);
        writeJson(response, Map.of(
                "success", true,
                "message", "Da dong bo trang thai GHN",
                "data", timeline
        ));
    }

    private void badRequest(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        writeJson(response, Map.of("success", false, "message", message));
    }

    private void writeJson(HttpServletResponse response, Object payload) throws IOException {
        response.getWriter().write(gson.toJson(payload));
    }

    private Map<String, Object> readJsonObject(HttpServletRequest request) throws IOException {
        String json = request.getReader().lines().reduce("", (a, b) -> a + b);
        if (json == null || json.isBlank()) return new HashMap<>();
        Type type = new TypeToken<Map<String, Object>>() {}.getType();
        Map<String, Object> map = gson.fromJson(json, type);
        return map == null ? new HashMap<>() : map;
    }

    private Integer parseIdFromPath(String pathInfo) {
        String[] segments = pathSegments(pathInfo);
        return segments.length == 0 ? null : parseInteger(segments[0]);
    }

    private String[] pathSegments(String pathInfo) {
        if (pathInfo == null) return new String[0];
        String trimmed = pathInfo.trim();
        if (trimmed.isEmpty() || "/".equals(trimmed)) return new String[0];
        if (trimmed.startsWith("/")) trimmed = trimmed.substring(1);
        return trimmed.split("/");
    }

    private Integer parseInteger(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Timestamp parseTimestamp(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String normalized = raw.trim();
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
                throw new IllegalArgumentException("Thoi gian timeline khong hop le");
            }
        }
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }

    private boolean isAdmin(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null) return false;
        Object authObj = session.getAttribute("auth");
        if (!(authObj instanceof User)) return false;
        User user = (User) authObj;
        return user.getRole() != null && user.getRole().equalsIgnoreCase("admin");
    }
}

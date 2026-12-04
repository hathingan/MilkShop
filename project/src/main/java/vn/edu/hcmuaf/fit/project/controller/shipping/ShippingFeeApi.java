package vn.edu.hcmuaf.fit.project.controller.shipping;

import com.google.gson.Gson;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.services.shipping.ShippingService;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API tính phí vận chuyển.
 * GET /api/shipping/fee?districtId=...&wardCode=...&serviceType=...&weight=...&value=...
 *
 * Response JSON:
 * { success: true, fee: 37000, estimatedDays: 3, fromApi: true }
 */
@WebServlet(name = "ShippingFeeApi", urlPatterns = "/api/shipping/fee")
public class ShippingFeeApi extends HttpServlet {

    private static final Gson GSON = new Gson();
    private final transient ShippingService shippingService = new ShippingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        String action = request.getParameter("action");

        if ("resolve".equals(action)) {
            handleResolve(request, response);
            return;
        }

        // Default: tính phí ship
        int districtId = parseIntParam(request.getParameter("districtId"), 0);
        String wardCode = request.getParameter("wardCode");
        int serviceType = parseIntParam(request.getParameter("serviceType"), 2);
        int weight = parseIntParam(request.getParameter("weight"), 500);
        long insuranceValue = parseLongParam(request.getParameter("value"), 0);

        if (districtId <= 0) {
            writeJson(response, errorPayload("Thiếu mã quận/huyện (districtId)"));
            return;
        }

        ShippingService.ShippingResult result = shippingService.calculateFee(
                districtId, wardCode, serviceType, weight, insuranceValue);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", true);
        payload.put("fee", result.fee);
        payload.put("estimatedDays", result.estimatedDays);
        payload.put("fromApi", result.fromApi);
        writeJson(response, payload);
    }

    /**
     * Resolve tên tỉnh/quận/phường → mã GHN.
     * GET /api/shipping/fee?action=resolve&province=...&district=...&ward=...
     */
    private void handleResolve(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String province = request.getParameter("province");
        String district = request.getParameter("district");
        String ward = request.getParameter("ward");

        if (district == null || district.isBlank()) {
            writeJson(response, errorPayload("Thiếu tên quận/huyện"));
            return;
        }

        ShippingService.GhnLocation loc = shippingService.resolveLocation(province, district, ward);
        Map<String, Object> payload = new LinkedHashMap<>();
        if (loc != null && loc.districtId > 0) {
            payload.put("success", true);
            payload.put("districtId", loc.districtId);
            payload.put("wardCode", loc.wardCode);
        } else {
            payload.put("success", false);
            payload.put("message", "Không tìm thấy mã GHN cho địa chỉ này");
        }
        writeJson(response, payload);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }

    private void writeJson(HttpServletResponse response, Object payload) throws IOException {
        response.getWriter().write(GSON.toJson(payload));
    }

    private Map<String, Object> errorPayload(String message) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("success", false);
        payload.put("message", message);
        return payload;
    }

    private int parseIntParam(String s, int defaultVal) {
        if (s == null || s.isBlank()) return defaultVal;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private long parseLongParam(String s, long defaultVal) {
        if (s == null || s.isBlank()) return defaultVal;
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }
}

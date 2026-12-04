package vn.edu.hcmuaf.fit.project.controller.order;

import com.google.gson.Gson;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.order.OrderUserInfo;
import vn.edu.hcmuaf.fit.project.model.order.OrderProductDetail;
import vn.edu.hcmuaf.fit.project.model.payment.Payment;
import vn.edu.hcmuaf.fit.project.services.OrderService;
import vn.edu.hcmuaf.fit.project.services.PaymentService;
import vn.edu.hcmuaf.fit.project.util.OrderGson;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "OrderDetail", urlPatterns = {"/api/orders/*"})
public class OrderDetail extends HttpServlet {
    private final transient OrderService orderService = new OrderService();
    private final transient PaymentService paymentService = new PaymentService();
    private final transient Gson gson = OrderGson.standard();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        try {
            // Kiểm tra đăng nhập
            HttpSession session = request.getSession(false);
            Object authObj = session != null ? session.getAttribute("auth") : null;
            if (!(authObj instanceof User)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                writeJson(response, error("Bạn chưa đăng nhập"));
                return;
            }
            User currentUser = (User) authObj;

            // Expect: /api/orders/{orderId}
            Integer orderId = parseOrderIdFromPath(request.getPathInfo());
            if (orderId == null || orderId <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                writeJson(response, error("Missing/invalid order_id"));
                return;
            }

            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                writeJson(response, error("Order not found"));
                return;
            }

            // Chỉ chủ đơn hoặc admin mới được xem
            if (order.getUserId() != currentUser.getId() && !"admin".equals(currentUser.getRole())) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                writeJson(response, error("Bạn không có quyền xem đơn hàng này"));
                return;
            }

            OrderUserInfo user = orderService.getOrderCustomerInfoByOrderId(orderId);
            List<OrderProductDetail> products = orderService.getOrderItemDetailsByOrderId(orderId);
            Map<String, Object> payload = new HashMap<>();
            payload.put("success", true);
            payload.put("order_id", orderId);
            payload.put("order", order);
            payload.put("user", user);
            payload.put("count", products.size());
            payload.put("products", products);
            writeJson(response, payload);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, Object> payload = error("Server error: " + e.getClass().getSimpleName());
            payload.put("detail", e.getMessage());
            writeJson(response, payload);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        handleCancel(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String override = request.getParameter("_method");
        if (override != null && override.equalsIgnoreCase("DELETE")) {
            handleCancel(request, response);
            return;
        }
        response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        response.setContentType("application/json; charset=UTF-8");
        writeJson(response, error("Method not allowed"));
    }

    private void handleCancel(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        try {
            HttpSession session = request.getSession(false);
            Object auth = session == null ? null : session.getAttribute("auth");
            if (!(auth instanceof User)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                writeJson(response, error("Bạn chưa đăng nhập"));
                return;
            }
            User currentUser = (User) auth;

            Integer orderId = parseOrderIdFromPath(request.getPathInfo());
            if (orderId == null || orderId <= 0) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                writeJson(response, error("Thiếu hoặc sai order_id"));
                return;
            }

            Order order = orderService.getOrderById(orderId);
            if (order == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                writeJson(response, error("Không tìm thấy đơn hàng"));
                return;
            }

            if (order.getUserId() != currentUser.getId()) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                writeJson(response, error("Bạn không có quyền hủy đơn này"));
                return;
            }

            String status = order.getStatus() == null ? "" : order.getStatus().toLowerCase();
            boolean canCancel = "pending".equals(status);
            if (!canCancel) {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                writeJson(response, error("Chỉ có thể hủy đơn hàng đang ở trạng thái chờ xử lý."));
                return;
            }

            boolean ok = orderService.cancelOrderAndRestoreStock(orderId);
            if (!ok) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                writeJson(response, error("Hủy đơn thất bại. Vui lòng thử lại."));
                return;
            }

            Map<String, Object> payload = new HashMap<>();
            payload.put("success", true);
            payload.put("order_id", orderId);
            payload.put("status", "cancelled");
            payload.put("message", "Đã hủy đơn hàng");
            writeJson(response, payload);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, Object> payload = error("Server error: " + e.getClass().getSimpleName());
            payload.put("detail", e.getMessage());
            writeJson(response, payload);
        }
    }

    private void writeJson(HttpServletResponse response, Object payload) throws IOException {
        response.getWriter().write(gson.toJson(payload));
    }

    private Map<String, Object> error(String message) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("success", false);
        payload.put("message", message);
        return payload;
    }

    private Integer parseIntOrNull(String s) {
        if (s == null) return null;
        String trimmed = s.trim();
        if (trimmed.isEmpty()) return null;
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseOrderIdFromPath(String pathInfo) {
        if (pathInfo == null) return null;
        String trimmed = pathInfo.trim();
        if (trimmed.isEmpty() || "/".equals(trimmed)) return null;
        if (trimmed.startsWith("/")) trimmed = trimmed.substring(1);
        int slash = trimmed.indexOf('/');
        if (slash >= 0) trimmed = trimmed.substring(0, slash);
        return parseIntOrNull(trimmed);
    }
}


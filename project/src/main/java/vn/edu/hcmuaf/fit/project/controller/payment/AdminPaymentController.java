package vn.edu.hcmuaf.fit.project.controller.payment;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.payment.Payment;
import vn.edu.hcmuaf.fit.project.services.OrderService;
import vn.edu.hcmuaf.fit.project.services.PaymentService;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * API nội bộ cho admin xử lý thanh toán.
 * - GET  /api/admin/payments/{orderId}     → trả về payment của đơn
 * - POST /api/admin/payments/{orderId}/mark-paid   → đánh dấu đã nhận tiền (cho đơn chuyển khoản)
 */
@WebServlet(name = "AdminPaymentController", urlPatterns = {"/api/admin/payments/*"})
public class AdminPaymentController extends HttpServlet {
    private final transient PaymentService paymentService = new PaymentService();
    private final transient OrderService orderService = new OrderService();
    private final transient Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd HH:mm:ss").serializeNulls().create();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        if (!isAdmin(request)) { forbidden(response); return; }

        int orderId = parseOrderIdFromPath(request.getPathInfo());
        if (orderId <= 0) { badRequest(response, "Missing orderId"); return; }

        Payment payment = paymentService.getPaymentByOrderId(orderId);
        Map<String, Object> payload = new HashMap<>();
        payload.put("success", true);
        payload.put("data", payment);
        writeJson(response, payload);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        if (!isAdmin(request)) { forbidden(response); return; }

        String path = request.getPathInfo();
        if (path == null) { badRequest(response, "Missing path"); return; }

        // Expect: /{orderId}/mark-paid
        String[] parts = path.split("/");
        if (parts.length < 3) { badRequest(response, "Invalid path"); return; }
        int orderId;
        try { orderId = Integer.parseInt(parts[1]); } catch (NumberFormatException e) {
            badRequest(response, "Invalid orderId"); return;
        }
        String action = parts[2];

        if (!"mark-paid".equalsIgnoreCase(action)) {
            badRequest(response, "Unknown action: " + action);
            return;
        }

        Order order = orderService.getOrderById(orderId);
        if (order == null) { notFound(response, "Order not found"); return; }

        String txnId = request.getParameter("transactionId");
        if (txnId == null || txnId.isBlank()) {
            txnId = "ADMIN-" + System.currentTimeMillis();
        }
        String gateway = order.getPaymentMethod() == null ? "manual" : ("mock_" + order.getPaymentMethod());

        boolean ok = paymentService.markPaid(orderId, txnId, gateway);
        Map<String, Object> payload = new HashMap<>();
        payload.put("success", ok);
        if (!ok) payload.put("message", "Không cập nhật được trạng thái thanh toán.");
        else payload.put("data", paymentService.getPaymentByOrderId(orderId));
        writeJson(response, payload);
    }

    private static int parseOrderIdFromPath(String path) {
        if (path == null) return -1;
        String[] parts = path.split("/");
        for (String p : parts) {
            if (p == null || p.isBlank()) continue;
            try { return Integer.parseInt(p); } catch (NumberFormatException ignored) {}
        }
        return -1;
    }

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        Object auth = session.getAttribute("auth");
        if (!(auth instanceof User)) return false;
        User u = (User) auth;
        return u.getRole() != null && u.getRole().equalsIgnoreCase("admin");
    }

    private void writeJson(HttpServletResponse response, Object payload) throws IOException {
        response.getWriter().write(gson.toJson(payload));
    }

    private void forbidden(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        Map<String, Object> p = new HashMap<>();
        p.put("success", false); p.put("message", "Forbidden");
        writeJson(response, p);
    }

    private void badRequest(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        Map<String, Object> p = new HashMap<>();
        p.put("success", false); p.put("message", msg);
        writeJson(response, p);
    }

    private void notFound(HttpServletResponse response, String msg) throws IOException {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        Map<String, Object> p = new HashMap<>();
        p.put("success", false); p.put("message", msg);
        writeJson(response, p);
    }
}

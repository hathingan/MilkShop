package vn.edu.hcmuaf.fit.project.controller.payment;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.payment.Payment;
import vn.edu.hcmuaf.fit.project.services.OrderService;
import vn.edu.hcmuaf.fit.project.services.PaymentService;
import vn.edu.hcmuaf.fit.project.services.payment.MockPaymentSignature;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Callback của cổng thanh toán mô phỏng (tương đương VNPay Return/IPN).
 * URL: /payment/mock-callback?orderId=...&status=success|cancel&sig=...&...
 * - Verify chữ ký HMAC để chống giả mạo.
 * - Nếu status=success → markPaid → forward sang /JSP/payment/payment-success.jsp
 * - Nếu status=cancel hoặc sai chữ ký → markFailed → forward sang /JSP/payment/payment-failed.jsp
 */
@WebServlet(name = "MockCallbackController", urlPatterns = {"/payment/mock-callback"})
public class MockCallbackController extends HttpServlet {
    private final transient PaymentService paymentService = new PaymentService();
    private final transient OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        handle(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        handle(request, response);
    }

    private void handle(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        Map<String, String> params = new HashMap<>();
        for (Map.Entry<String, String[]> e : request.getParameterMap().entrySet()) {
            String[] v = e.getValue();
            params.put(e.getKey(), (v != null && v.length > 0) ? v[0] : "");
        }

        boolean signed = MockPaymentSignature.verify(params);
        int orderId = parseInt(params.get("orderId"));
        String status = lower(params.get("status"));
        String gateway = params.getOrDefault("gateway", "mock");

        Order order = orderId > 0 ? orderService.getOrderById(orderId) : null;

        String reason = null;
        boolean success = false;
        if (!signed) {
            reason = "Chữ ký callback không hợp lệ.";
        } else if (order == null) {
            reason = "Không tìm thấy đơn hàng.";
        } else if ("success".equals(status)) {
            String txnId = "MOCK-" + System.currentTimeMillis();
            success = paymentService.markPaid(orderId, txnId, gateway);
            if (!success) reason = "Không cập nhật được trạng thái thanh toán.";
        } else if ("cancel".equals(status)) {
            paymentService.markFailed(orderId);
            reason = "Bạn đã huỷ giao dịch.";
        } else {
            reason = "Trạng thái callback không hợp lệ.";
        }

        request.setAttribute("order", order);
        request.setAttribute("reason", reason);
        request.setAttribute("gateway", gateway);

        Payment payment = orderId > 0 ? paymentService.getPaymentByOrderId(orderId) : null;
        request.setAttribute("payment", payment);

        String view = success
                ? "/JSP/payment/payment-success.jsp"
                : "/JSP/payment/payment-failed.jsp";
        request.getRequestDispatcher(view).forward(request, response);
    }

    private static int parseInt(String s) {
        if (s == null) return -1;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return -1; }
    }

    private static String lower(String s) { return s == null ? "" : s.trim().toLowerCase(); }
}

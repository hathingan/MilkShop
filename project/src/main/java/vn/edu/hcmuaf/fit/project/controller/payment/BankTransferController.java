package vn.edu.hcmuaf.fit.project.controller.payment;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.config.AppConfig;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.payment.Payment;
import vn.edu.hcmuaf.fit.project.services.OrderService;
import vn.edu.hcmuaf.fit.project.services.PaymentService;
import vn.edu.hcmuaf.fit.project.services.payment.MockPaymentSignature;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Trang chuyển khoản ngân hàng MÔ PHỎNG.
 * URL: /thanh-toan/chuyen-khoan?orderId=...
 * Hiển thị số TK ảo + QR VietQR sinh từ api.qrserver.com.
 * Nút "Tôi đã chuyển khoản" sẽ submit tới /payment/mock-callback với chữ ký HMAC.
 */
@WebServlet(name = "BankTransferController", urlPatterns = {"/thanh-toan/chuyen-khoan"})
public class BankTransferController extends HttpServlet {
    private final transient OrderService orderService = new OrderService();
    private final transient PaymentService paymentService = new PaymentService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("auth") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int orderId = parseInt(request.getParameter("orderId"));
        if (orderId <= 0) {
            response.sendRedirect(request.getContextPath() + "/trang-chu");
            return;
        }

        Order order = orderService.getOrderById(orderId);
        if (order == null || order.getUserId() != user.getId()) {
            response.sendRedirect(request.getContextPath() + "/ca-nhan/lich-su-don-hang");
            return;
        }

        String ost = order.getStatus() == null ? "" : order.getStatus().trim().toLowerCase();
        String pm = order.getPaymentMethod() == null ? "" : order.getPaymentMethod().trim().toLowerCase();
        if (!"confirmed".equals(ost) || !"bank".equals(pm)) {
            response.sendRedirect(request.getContextPath() + "/chi-tiet-don-hang?orderId=" + orderId + "&payNotice=not_ready");
            return;
        }

        Payment payment = paymentService.getPaymentByOrderId(orderId);
        if (payment != null && "completed".equalsIgnoreCase(payment.getPaymentStatus())) {
            response.sendRedirect(request.getContextPath() + "/chi-tiet-don-hang?orderId=" + orderId);
            return;
        }

        String bankName = AppConfig.mockBankName();
        String accountNo = AppConfig.mockBankAccountNo();
        String accountName = AppConfig.mockBankAccountName();
        String bankBin = AppConfig.mockBankBin();

        long amount = Math.round(order.getFinalAmount());
        String accountNoClean = accountNo.replaceAll("\\s+", "");
        String qrContent = "https://img.vietqr.io/image/" + bankBin + "-" + accountNoClean
                + "-compact2.png?amount=" + amount
                + "&addInfo=" + urlEncode(order.getOrderCode())
                + "&accountName=" + urlEncode(accountName);

        Map<String, String> params = new LinkedHashMap<>();
        params.put("orderId", String.valueOf(orderId));
        params.put("orderCode", nullToEmpty(order.getOrderCode()));
        params.put("amount", String.valueOf(amount));
        params.put("gateway", "mock_bank");
        params.put("ts", String.valueOf(System.currentTimeMillis()));
        params.put("status", "success");
        String signedSuccess = MockPaymentSignature.signQuery(params);

        params.put("status", "cancel");
        String signedCancel = MockPaymentSignature.signQuery(params);

        request.setAttribute("order", order);
        request.setAttribute("amount", amount);
        request.setAttribute("bankName", bankName);
        request.setAttribute("accountNo", accountNo);
        request.setAttribute("accountName", accountName);
        request.setAttribute("qrContent", qrContent);
        request.setAttribute("paidCallbackQuery", signedSuccess);
        request.setAttribute("cancelCallbackQuery", signedCancel);
        request.getRequestDispatcher("/JSP/payment/bank-transfer.jsp").forward(request, response);
    }

    private static int parseInt(String s) {
        if (s == null) return -1;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return -1; }
    }

    private static String nullToEmpty(String s) { return s == null ? "" : s; }

    private static String urlEncode(String s) {
        if (s == null) return "";
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}

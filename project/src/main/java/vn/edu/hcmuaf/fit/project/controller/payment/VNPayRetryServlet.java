package vn.edu.hcmuaf.fit.project.controller.payment;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.dao.order.OrderDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.services.payment.VNPayService;

import java.io.IOException;

/**
 * Thử lại thanh toán VNPay cho đơn đã tạo.
 * URL: /thanh-toan/vnpay?orderId=xxx
 */
@WebServlet(name = "VNPayRetryServlet", urlPatterns = "/thanh-toan/vnpay")
public class VNPayRetryServlet extends HttpServlet {

    private final VNPayService vnPayService = new VNPayService();
    private final OrderDao orderDao = new OrderDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("auth") : null;

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        int orderId = parsePositiveInt(request.getParameter("orderId"));
        if (orderId <= 0) {
            response.sendRedirect(request.getContextPath() + "/ca-nhan/lich-su-don-hang");
            return;
        }

        Order order = orderDao.getOrderById(orderId);

        if (order == null || order.getUserId() != user.getId()) {
            response.sendRedirect(request.getContextPath() + "/ca-nhan/lich-su-don-hang");
            return;
        }

        // Không yêu cầu shop xác nhận đơn trước khi thanh toán.
        long amount = Math.round(order.getFinalAmount());
        String orderInfo = "Thanh toan don hang " + order.getOrderCode();
        String ipAddr = getClientIp(request);

        VNPayService.CreateResult result = vnPayService.createPayment(
                order.getId(),
                order.getOrderCode(),
                amount,
                orderInfo,
                ipAddr
        );

        if (result.success) {
            response.sendRedirect(result.payUrl);
        } else {
            request.setAttribute("order", order);
            request.setAttribute("reason", result.errorMessage);
            request.getRequestDispatcher("/JSP/payment/payment-failed.jsp")
                    .forward(request, response);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // Lấy IP đầu tiên nếu có nhiều
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip == null ? "127.0.0.1" : ip;
    }

    private int parsePositiveInt(String s) {
        if (s == null || s.isBlank()) {
            return -1;
        }

        try {
            int v = Integer.parseInt(s.trim());
            return v > 0 ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
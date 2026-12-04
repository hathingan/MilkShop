package vn.edu.hcmuaf.fit.project.controller.order;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.dao.order.OrderDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.order.Order;

import java.io.IOException;

/**
 * Trang xác nhận đặt hàng thành công (GET, sau redirect PRG từ {@link CheckoutController}).
 */
@WebServlet(name = "OrderSuccessController", value = "/dat-hang-thanh-cong")
public class OrderSuccessController extends HttpServlet {
    private final transient OrderDao orderDao = new OrderDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("auth") : null;
        if (user == null) {
            String target = request.getRequestURI();
            if (request.getQueryString() != null) {
                target += "?" + request.getQueryString();
            }
            response.sendRedirect(request.getContextPath() + "/login?redirect="
                    + java.net.URLEncoder.encode(target, java.nio.charset.StandardCharsets.UTF_8));
            return;
        }

        Integer orderId = parsePositiveInt(request.getParameter("orderId"));
        if (orderId == null) {
            response.sendRedirect(request.getContextPath() + "/ca-nhan/lich-su-don-hang");
            return;
        }

        Order order = orderDao.getOrderById(orderId);
        if (order == null || order.getUserId() != user.getId()) {
            response.sendRedirect(request.getContextPath() + "/ca-nhan/lich-su-don-hang");
            return;
        }

        request.setAttribute("orderId", order.getId());
        String code = order.getOrderCode();
        if (code != null && !code.isBlank()) {
            request.setAttribute("orderCode", code.trim());
        }
        request.getRequestDispatcher("/JSP/order/order-success.jsp").forward(request, response);
    }

    private Integer parsePositiveInt(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            int v = Integer.parseInt(s.trim());
            return v > 0 ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

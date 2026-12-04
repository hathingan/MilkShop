package vn.edu.hcmuaf.fit.project.controller.order;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.order.OrderProductDetail;
import vn.edu.hcmuaf.fit.project.model.order.OrderUserInfo;
import vn.edu.hcmuaf.fit.project.model.payment.Payment;
import vn.edu.hcmuaf.fit.project.model.shipping.ShipmentTimelineView;
import vn.edu.hcmuaf.fit.project.services.OrderService;
import vn.edu.hcmuaf.fit.project.services.PaymentService;
import vn.edu.hcmuaf.fit.project.services.shipping.ShipmentService;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "OrderDetailPage", urlPatterns = {"/order", "/order/*", "/chi-tiet-don-hang"})
public class OrderDetailPage extends HttpServlet {

    private final transient OrderService orderService = new OrderService();
    private final transient PaymentService paymentService = new PaymentService();
    private final transient ShipmentService shipmentService = new ShipmentService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("auth") : null;

        if (user == null) {
            String target = request.getRequestURI();
            if (request.getQueryString() != null) target += "?" + request.getQueryString();
            String loginUrl = request.getContextPath() + "/login?redirect="
                    + java.net.URLEncoder.encode(target, java.nio.charset.StandardCharsets.UTF_8);
            response.sendRedirect(response.encodeRedirectURL(loginUrl));
            return;
        }

        // Lấy orderId từ query param hoặc path
        Integer orderId = parseOrderId(request);
        if (orderId == null) {
            response.sendRedirect(request.getContextPath() + "/ca-nhan/lich-su-don-hang");
            return;
        }

        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            request.setAttribute("errorMessage", "Đơn hàng không tồn tại.");
            request.getRequestDispatcher("/JSP/order/order-detail.jsp").forward(request, response);
            return;
        }

        // Kiểm tra quyền: chỉ chủ đơn hoặc admin
        if (order.getUserId() != user.getId() && !"admin".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/ca-nhan/lich-su-don-hang");
            return;
        }

        // Lấy thông tin chi tiết
        List<OrderProductDetail> products = orderService.getOrderItemDetailsByOrderId(orderId);
        OrderUserInfo userInfo = orderService.getOrderCustomerInfoByOrderId(orderId);
        Payment payment = paymentService.getPaymentByOrderId(orderId);
        ShipmentTimelineView shipmentTimeline = loadShipmentTimeline(orderId, user);

        // Set attributes cho JSP
        request.setAttribute("order", order);
        request.setAttribute("orderProducts", products);
        request.setAttribute("orderUserInfo", userInfo);
        request.setAttribute("payment", payment);
        request.setAttribute("shipmentTimeline", shipmentTimeline);

        request.getRequestDispatcher("/JSP/order/order-detail.jsp").forward(request, response);
    }

    private ShipmentTimelineView loadShipmentTimeline(int orderId, User user) {
        try {
            if ("admin".equalsIgnoreCase(user.getRole())) {
                return shipmentService.getAdminTimeline(orderId);
            }
            return shipmentService.getCustomerTimeline(orderId, user.getId());
        } catch (Exception e) {
            e.printStackTrace();
            return shipmentService.buildTimelineView(null, List.of());
        }
    }

    private Integer parseOrderId(HttpServletRequest request) {
        // Thử từ query param ?orderId=
        String param = request.getParameter("orderId");
        if (param != null && !param.isBlank()) {
            try {
                int v = Integer.parseInt(param.trim());
                if (v > 0) return v;
            } catch (NumberFormatException ignored) {}
        }

        // Thử từ path: /chi-tiet-don-hang/123 hoặc /order/123
        String pathInfo = request.getPathInfo();
        if (pathInfo != null && !pathInfo.isBlank()) {
            String trimmed = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
            try {
                int v = Integer.parseInt(trimmed.trim());
                if (v > 0) return v;
            } catch (NumberFormatException ignored) {}
        }

        return null;
    }
}

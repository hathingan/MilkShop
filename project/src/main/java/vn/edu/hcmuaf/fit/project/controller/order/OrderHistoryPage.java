package vn.edu.hcmuaf.fit.project.controller.order;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.shipping.ShipmentTimelineView;
import vn.edu.hcmuaf.fit.project.services.OrderService;
import vn.edu.hcmuaf.fit.project.services.shipping.ShipmentService;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(
        name = "OrderHistoryPage",
        urlPatterns = {"/ca-nhan/lich-su-don-hang", "/lich-su-don-hang", "/lich-su-giao-hang"})
public class OrderHistoryPage extends HttpServlet {

    private static final int PAGE_SIZE = 10;
    private final transient OrderService orderService = new OrderService();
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

        // Phân trang
        int page = 1;
        String pageParam = request.getParameter("page");
        if (pageParam != null) {
            try {
                page = Math.max(1, Integer.parseInt(pageParam.trim()));
            } catch (NumberFormatException ignored) {}
        }

        int totalOrders = orderService.countOrdersByUserId(user.getId());
        int totalPages = (int) Math.ceil((double) totalOrders / PAGE_SIZE);
        if (page > totalPages && totalPages > 0) page = totalPages;

        int offset = (page - 1) * PAGE_SIZE;
        List<Order> orders = orderService.getOrdersByUserId(user.getId(), PAGE_SIZE, offset);
        Map<Integer, ShipmentTimelineView> shipmentTimelineByOrderId = buildShipmentTimelineMap(orders, user.getId());

        request.setAttribute("orders", orders);
        request.setAttribute("shipmentTimelineByOrderId", shipmentTimelineByOrderId);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalOrders", totalOrders);

        request.getRequestDispatcher("/JSP/order/order-history.jsp").forward(request, response);
    }

    private Map<Integer, ShipmentTimelineView> buildShipmentTimelineMap(List<Order> orders, int userId) {
        Map<Integer, ShipmentTimelineView> timelineByOrderId = new HashMap<>();
        if (orders == null || orders.isEmpty()) {
            return timelineByOrderId;
        }
        for (Order order : orders) {
            if (order == null) {
                continue;
            }
            try {
                timelineByOrderId.put(order.getId(), shipmentService.getCustomerTimeline(order.getId(), userId));
            } catch (Exception e) {
                e.printStackTrace();
                timelineByOrderId.put(order.getId(), shipmentService.buildTimelineView(null, List.of()));
            }
        }
        return timelineByOrderId;
    }
}

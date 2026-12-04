package vn.edu.hcmuaf.fit.project.controller.order;

import com.google.gson.Gson;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.services.OrderService;
import vn.edu.hcmuaf.fit.project.util.OrderGson;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "OrderHistory", value = "/api/orders")
public class OrderHistory extends HttpServlet {
    private final transient OrderService orderService = new OrderService();
    private final transient Gson gson = OrderGson.standard();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        try {
            // Kiểm tra đăng nhập
            javax.servlet.http.HttpSession session = request.getSession(false);
            Object authObj = session != null ? session.getAttribute("auth") : null;
            if (!(authObj instanceof vn.edu.hcmuaf.fit.project.model.auth.User)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                writeJson(response, error("Bạn chưa đăng nhập"));
                return;
            }
            vn.edu.hcmuaf.fit.project.model.auth.User currentUser =
                    (vn.edu.hcmuaf.fit.project.model.auth.User) authObj;

            // Chỉ admin mới được xem đơn của người khác
            Integer userId;
            if ("admin".equals(currentUser.getRole())) {
                String userIdParam = request.getParameter("user_id");
                userId = parseIntOrNull(userIdParam);
            } else {
                userId = currentUser.getId();
            }

            List<Order> orders;
            Map<String, Object> payload = new HashMap<>();
            payload.put("success", true);
            if (userId != null && userId > 0) {
                orders = orderService.getOrdersByUserId(userId);
                payload.put("user_id", userId);
            } else {
                orders = orderService.getAllOrders();
            }
            payload.put("count", orders.size());
            payload.put("data", orders);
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
}


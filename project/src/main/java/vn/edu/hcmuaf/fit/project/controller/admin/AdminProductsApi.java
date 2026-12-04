package vn.edu.hcmuaf.fit.project.controller.admin;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.product.Product;
import vn.edu.hcmuaf.fit.project.services.ProductService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AdminProductsApi", urlPatterns = {"/api/admin/products"})
public class AdminProductsApi extends HttpServlet {
    private final transient ProductService productService = new ProductService();
    private final transient Gson gson = new GsonBuilder().create();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        if (!isAdmin(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            writeJson(response, Map.of("success", false, "message", "Forbidden"));
            return;
        }
        try {
            List<Product> products = productService.getProductsForAdminPicker();
            List<Map<String, Object>> rows = new ArrayList<>();
            for (Product p : products) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", p.getId());
                row.put("name", p.getName());
                row.put("price", p.getPrice());
                row.put("thumbnailUrl", p.getImg());
                rows.add(row);
            }
            Map<String, Object> payload = new HashMap<>();
            payload.put("success", true);
            payload.put("count", rows.size());
            payload.put("data", rows);
            writeJson(response, payload);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writeJson(response, Map.of("success", false, "message", e.getMessage()));
        }
    }

    private void writeJson(HttpServletResponse response, Object payload) throws IOException {
        response.getWriter().write(gson.toJson(payload));
    }

    private boolean isAdmin(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null) return false;
        Object authObj = session.getAttribute("auth");
        if (!(authObj instanceof User)) return false;
        User user = (User) authObj;
        return user.getRole() != null && user.getRole().equalsIgnoreCase("admin");
    }
}

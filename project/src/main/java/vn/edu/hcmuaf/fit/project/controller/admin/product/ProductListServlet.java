package vn.edu.hcmuaf.fit.project.controller.admin.product;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.admin.product.ProductDAO;
import vn.edu.hcmuaf.fit.project.dao.product.CategoriesDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.product.Categories;
import vn.edu.hcmuaf.fit.project.model.product.Product;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "ProductListServlet", value = "/admin/products")
public class ProductListServlet extends HttpServlet {
    private final transient ProductDAO productDAO = new ProductDAO();
    private final transient CategoriesDao categoriesDao = new CategoriesDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        var session = request.getSession(false);
        if (session == null || !(session.getAttribute("auth") instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("auth");
        if (user.getRole() == null || !user.getRole().equalsIgnoreCase("admin")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String keyword = trimToNull(request.getParameter("q"));
        Integer categoryId = parseIntNullable(request.getParameter("categoryId"));
        String status = normalizeStatus(request.getParameter("status"));

        int pageSize = parsePositiveInt(request.getParameter("pageSize"), 10);
        if (pageSize != 10 && pageSize != 20 && pageSize != 50) {
            pageSize = 10;
        }
        int page = parsePositiveInt(request.getParameter("page"), 1);

        int totalCount = productDAO.countFilteredProducts(keyword, categoryId, status);
        int totalPages = totalCount == 0 ? 1 : (int) Math.ceil(totalCount / (double) pageSize);
        if (page > totalPages) page = totalPages;
        if (page < 1) page = 1;
        int offset = (page - 1) * pageSize;

        List<Product> products = productDAO.findFilteredProducts(keyword, categoryId, status, pageSize, offset);
        request.setAttribute("products", products);
        request.setAttribute("productCount", totalCount);
        request.setAttribute("page", page);
        request.setAttribute("currentPage", page);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("startItem", totalCount == 0 ? 0 : offset + 1);
        request.setAttribute("endItem", Math.min(offset + pageSize, totalCount));
        request.setAttribute("searchKeyword", keyword == null ? "" : keyword);
        request.setAttribute("selectedCategoryId", categoryId);
        request.setAttribute("selectedStatus", status == null ? "" : status);
        request.setAttribute("baseListPath", "/admin/products");

        List<Categories> categories = new ArrayList<>(categoriesDao.getCategories());
        categories.removeIf(c -> c.getIsActive() == 0);
        request.setAttribute("categories", categories);
        request.getRequestDispatcher("/JSP/admin/product/admin-products.jsp").forward(request, response);
    }

    private Integer parseIntNullable(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parsePositiveInt(String value, int defaultValue) {
        Integer parsed = parseIntNullable(value);
        if (parsed == null || parsed <= 0) return defaultValue;
        return parsed;
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeStatus(String status) {
        if (status == null) return null;
        String normalized = status.trim().toLowerCase();
        return switch (normalized) {
            case "in_stock", "low_stock", "out_stock" -> normalized;
            default -> null;
        };
    }
}

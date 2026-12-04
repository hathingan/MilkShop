package vn.edu.hcmuaf.fit.project.controller.admin.inventory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.admin.inventory.InventoryDAO;
import vn.edu.hcmuaf.fit.project.dao.product.BrandDao;
import vn.edu.hcmuaf.fit.project.dao.product.CategoriesDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.product.Brand;
import vn.edu.hcmuaf.fit.project.model.product.Categories;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet(name = "InventoryManagement", value = "/admin/inventory")
public class InventoryManagement extends HttpServlet {

    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final CategoriesDao categoriesDao = new CategoriesDao();
    private final BrandDao brandDao = new BrandDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request, response)) return;
        request.setCharacterEncoding("UTF-8");

        String keyword     = trim(request.getParameter("q"));
        Integer categoryId = parseIntNullable(request.getParameter("categoryId"));
        Integer brandId    = parseIntNullable(request.getParameter("brandId"));
        String stockFilter = trim(request.getParameter("stock")); // ok | low | out

        int pageSize = 10;
        int page     = parsePositiveInt(request.getParameter("page"), 1);
        int total    = inventoryDAO.countInventory(keyword, categoryId, brandId, stockFilter);
        int totalPages = total == 0 ? 1 : (int) Math.ceil(total / (double) pageSize);
        if (page > totalPages) page = totalPages;
        int offset = (page - 1) * pageSize;

        List<Map<String, Object>> items = inventoryDAO.getInventoryList(
                keyword, categoryId, brandId, stockFilter, pageSize, offset);
        Map<String, Object> summary = inventoryDAO.getSummary();

        List<Categories> categories = categoriesDao.getCategories();
        List<Brand> brands = brandDao.getAllBrands();

        request.setAttribute("items",        items);
        request.setAttribute("summary",      summary);
        request.setAttribute("categories",   categories);
        request.setAttribute("brands",       brands);
        request.setAttribute("keyword",      keyword == null ? "" : keyword);
        request.setAttribute("selectedCat",  categoryId);
        request.setAttribute("selectedBrand",brandId);
        request.setAttribute("stockFilter",  stockFilter == null ? "" : stockFilter);
        request.setAttribute("currentPage",  page);
        request.setAttribute("totalPages",   totalPages);
        request.setAttribute("totalItems",   total);
        request.setAttribute("pageSize",     pageSize);
        request.setAttribute("startPage",    Math.max(1, page - 2));
        request.setAttribute("endPage",      Math.min(totalPages, page + 2));

        request.getRequestDispatcher("/JSP/admin/admin-inventory.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request, response)) return;
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        String action = trim(request.getParameter("action"));

        if ("adjust".equals(action)) {
            Integer variantId  = parseIntNullable(request.getParameter("variantId"));
            Integer newQty     = parseIntNullable(request.getParameter("quantity"));
            String note        = trim(request.getParameter("note"));

            if (variantId == null || newQty == null || newQty < 0) {
                response.getWriter().print("{\"success\":false,\"message\":\"Dữ liệu không hợp lệ\"}");
                return;
            }

            User admin = getAdmin(request);
            int adminId = admin != null ? admin.getId() : 0;
            boolean ok = inventoryDAO.adjustStock(variantId, newQty, note, adminId);
            response.getWriter().print("{\"success\":" + ok + "}");
            return;
        }

        response.getWriter().print("{\"success\":false,\"message\":\"Action không hợp lệ\"}");
    }

    // ── helpers ──────────────────────────────────────────────────────────────
    private boolean isAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        var session = request.getSession(false);
        if (session == null || !(session.getAttribute("auth") instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        User user = (User) session.getAttribute("auth");
        if (!"admin".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        return true;
    }

    private User getAdmin(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null) return null;
        Object o = session.getAttribute("auth");
        return o instanceof User ? (User) o : null;
    }

    private String trim(String s) { return s == null ? null : s.trim().isEmpty() ? null : s.trim(); }

    private Integer parseIntNullable(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    private int parsePositiveInt(String s, int def) {
        Integer v = parseIntNullable(s);
        return (v == null || v <= 0) ? def : v;
    }
}

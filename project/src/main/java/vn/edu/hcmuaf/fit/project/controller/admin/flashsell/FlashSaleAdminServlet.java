package vn.edu.hcmuaf.fit.project.controller.admin.flashsell;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.admin.flashsell.FlashSaleAdminDAO;
import vn.edu.hcmuaf.fit.project.dao.product.BrandDao;
import vn.edu.hcmuaf.fit.project.dao.product.CategoriesDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.product.Brand;
import vn.edu.hcmuaf.fit.project.model.product.Categories;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet(name = "FlashSaleAdminServlet", value = "/admin/flash-sell")
public class FlashSaleAdminServlet extends HttpServlet {
    private final transient FlashSaleAdminDAO flashSaleAdminDAO = new FlashSaleAdminDAO();
    private final transient CategoriesDao categoriesDao = new CategoriesDao();
    private final transient BrandDao brandDao = new BrandDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdmin(request, response)) return;
        request.setCharacterEncoding("UTF-8");

        String keyword = trimToNull(request.getParameter("q"));
        Integer categoryId = parseIntNullable(request.getParameter("categoryId"));
        Integer brandId = parseIntNullable(request.getParameter("brandId"));

        int pageSize = 10;
        int page = parsePositiveInt(request.getParameter("page"), 1);
        int totalCount = flashSaleAdminDAO.countFlashProducts(keyword, categoryId, brandId);
        int totalPages = totalCount == 0 ? 1 : (int) Math.ceil(totalCount / (double) pageSize);
        if (page > totalPages) page = totalPages;
        if (page < 1) page = 1;
        int offset = (page - 1) * pageSize;

        List<Map<String, Object>> flashProducts = flashSaleAdminDAO.findFlashProducts(keyword, categoryId, brandId, pageSize, offset);
        List<Map<String, Object>> activeFlashItems = flashSaleAdminDAO.getActiveFlashItems();

        List<Categories> categories = new ArrayList<>(categoriesDao.getCategories());
        categories.removeIf(c -> c.getIsActive() == 0);

        List<Brand> brands = new ArrayList<>(brandDao.getAllBrands());
        brands.removeIf(b -> b.getIsActive() == 0);

        request.setAttribute("flashProducts", flashProducts);
        request.setAttribute("activeFlashItems", activeFlashItems);
        request.setAttribute("categories", categories);
        request.setAttribute("brands", brands);
        request.setAttribute("selectedCategoryId", categoryId);
        request.setAttribute("selectedBrandId", brandId);
        request.setAttribute("searchKeyword", keyword == null ? "" : keyword);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("baseListPath", "/admin/flash-sell");
        request.setAttribute("startPage", Math.max(1, page - 2));
        request.setAttribute("endPage", Math.min(totalPages, page + 2));

        request.getRequestDispatcher("/JSP/admin/flash-sell/admin-flash-sell.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdmin(request, response)) return;
        request.setCharacterEncoding("UTF-8");

        String startTimeRaw = trimToNull(request.getParameter("startTime"));
        String endTimeRaw = trimToNull(request.getParameter("endTime"));
        int isActive = request.getParameter("isActive") != null ? 1 : 0;

        java.sql.Timestamp startTime = parseTimestamp(startTimeRaw);
        java.sql.Timestamp endTime = parseTimestamp(endTimeRaw);

        List<FlashSaleAdminDAO.FlashSaleItemInput> items = parseItems(request);
        flashSaleAdminDAO.saveFlashSaleItems(items);

        response.sendRedirect(request.getContextPath() + "/admin/flash-sell");
    }

    private boolean isAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        var session = request.getSession(false);
        if (session == null || !(session.getAttribute("auth") instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        User user = (User) session.getAttribute("auth");
        if (user.getRole() == null || !user.getRole().equalsIgnoreCase("admin")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden");
            return false;
        }
        return true;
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

    private java.sql.Timestamp parseTimestamp(String value) {
        if (value == null || value.isEmpty()) return null;
        String normalized = value.replace('T', ' ');
        if (normalized.length() == 16) {
            normalized = normalized + ":00";
        }
        try {
            return java.sql.Timestamp.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private List<FlashSaleAdminDAO.FlashSaleItemInput> parseItems(HttpServletRequest request) {
        java.util.Map<Integer, FlashSaleAdminDAO.FlashSaleItemInput> byIndex = new java.util.TreeMap<>();
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("^items\\[(\\d+)]\\.([a-zA-Z0-9_]+)$");
        
        for (String key : request.getParameterMap().keySet()) {
            java.util.regex.Matcher matcher = pattern.matcher(key);
            if (!matcher.matches()) continue;
            int index = Integer.parseInt(matcher.group(1));
            String field = matcher.group(2);
            String value = trimToNull(request.getParameter(key));

            FlashSaleAdminDAO.FlashSaleItemInput item = byIndex.computeIfAbsent(index, k -> new FlashSaleAdminDAO.FlashSaleItemInput());
            switch (field) {
                case "variantId" -> item.variantId = parseIntNullable(value) == null ? 0 : parseIntNullable(value);
                case "salePrice" -> item.salePrice = parseDoubleNullable(value);
                case "flashStock" -> item.flashStock = parseIntNullable(value);
                case "selected" -> item.selected = "true".equals(value);
                default -> { }
            }
        }

        int isActive = request.getParameter("isActive") != null ? 1 : 0;
        java.sql.Timestamp startTime = parseTimestamp(trimToNull(request.getParameter("startTime")));
        java.sql.Timestamp endTime = parseTimestamp(trimToNull(request.getParameter("endTime")));

        // Chỉ lấy những item được chọn (checkbox ticked)
        List<FlashSaleAdminDAO.FlashSaleItemInput> selectedItems = new ArrayList<>();
        for (FlashSaleAdminDAO.FlashSaleItemInput item : byIndex.values()) {
            if (item.selected && item.variantId > 0) {
                item.isActive = isActive;
                item.startTime = startTime;
                item.endTime = endTime;
                selectedItems.add(item);
            }
        }

        return selectedItems;
    }

    private Double parseDoubleNullable(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return Double.parseDouble(value.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

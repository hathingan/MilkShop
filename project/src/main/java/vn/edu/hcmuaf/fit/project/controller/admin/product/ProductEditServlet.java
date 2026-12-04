package vn.edu.hcmuaf.fit.project.controller.admin.product;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.admin.product.ProductDAO;
import vn.edu.hcmuaf.fit.project.dao.admin.product.ProductVariantDAO;
import vn.edu.hcmuaf.fit.project.dao.product.BrandDao;
import vn.edu.hcmuaf.fit.project.dao.product.CategoriesDao;
import vn.edu.hcmuaf.fit.project.model.admin.product.Product;
import vn.edu.hcmuaf.fit.project.model.admin.product.ProductVariant;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.services.admin.product.ProductService;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@WebServlet(name = "ProductEditServlet", value = "/admin/products/edit")
public class ProductEditServlet extends HttpServlet {
    private final transient ProductDAO productDAO = new ProductDAO();
    private final transient ProductVariantDAO productVariantDAO = new ProductVariantDAO();
    private final transient BrandDao brandDao = new BrandDao();
    private final transient CategoriesDao categoriesDao = new CategoriesDao();
    private final transient ProductService productService = new ProductService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdmin(request, response)) return;

        Integer id = parseIntNullable(request.getParameter("id"));
        if (id == null) {
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }

        Product product = productDAO.findById(id);
        if (product == null) {
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }

        List<ProductVariant> variants = productVariantDAO.findByProductId(id);
        request.setAttribute("product", product);
        request.setAttribute("variants", variants);
        request.setAttribute("brands", brandDao.getAllBrands());
        request.setAttribute("categories", categoriesDao.getCategories());
        request.getRequestDispatcher("/JSP/admin/product/admin-product-edit.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!isAdmin(request, response)) return;
        request.setCharacterEncoding("UTF-8");

        Integer productId = parseIntNullable(request.getParameter("id"));
        if (productId == null) {
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }

        Product product = new Product();
        product.setId(productId);
        product.setName(trimToNull(request.getParameter("name")));
        String slug = trimToNull(request.getParameter("slug"));
        if (slug == null && product.getName() != null) {
            slug = slugify(product.getName());
        }
        product.setSlug(slug);
        product.setCategoryId(parseIntNullable(request.getParameter("category_id")));
        product.setBrandId(parseIntNullable(request.getParameter("brand_id")));
        product.setDescription(trimToNull(request.getParameter("description")));
        int isActive = parseIntSafe(request.getParameter("is_active"), 1);
        product.setIsActive(isActive);

        List<ProductVariant> variants = parseVariants(request);
        if (product.getName() == null || product.getCategoryId() == null || product.getBrandId() == null || variants.isEmpty()) {
            reloadEditPage(request, response, productId, "Vui lòng nhập đủ thông tin bắt buộc và tối thiểu 1 biến thể hợp lệ.");
            return;
        }

        boolean ok = productService.updateProductWithVariants(product, variants);
        if (ok) {
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }

        reloadEditPage(request, response, productId, "Không thể lưu thay đổi. Vui lòng thử lại.");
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

    private int parseIntSafe(String value, int defaultValue) {
        Integer parsed = parseIntNullable(value);
        return parsed == null ? defaultValue : parsed;
    }

    private Double parseDoubleNullable(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String slugify(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        String ascii = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        String slug = ascii.toLowerCase()
                .replace("đ", "d")
                .replaceAll("[^a-z0-9\\s-]", "")
                .trim()
                .replaceAll("\\s+", "-");
        return slug.isEmpty() ? null : slug;
    }

    private List<ProductVariant> parseVariants(HttpServletRequest request) {
        Map<Integer, ProductVariant> byIndex = new TreeMap<>();
        Pattern pattern = Pattern.compile("^variants\\[(\\d+)]\\.([a-zA-Z0-9_]+)$");
        for (String key : request.getParameterMap().keySet()) {
            Matcher matcher = pattern.matcher(key);
            if (!matcher.matches()) continue;
            int index = Integer.parseInt(matcher.group(1));
            String field = matcher.group(2);
            String value = trimToNull(request.getParameter(key));

            ProductVariant variant = byIndex.computeIfAbsent(index, k -> new ProductVariant());
            switch (field) {
                case "id" -> variant.setId(parseIntSafe(value, 0));
                case "thumbnail_url" -> variant.setThumbnailUrl(value);
                case "weight" -> variant.setWeight(value);
                case "age_range" -> variant.setAgeRange(value);
                case "flavor" -> variant.setFlavor(value);
                case "original_price" -> variant.setOriginalPrice(parseDoubleNullable(value));
                case "price" -> variant.setPrice(parseDoubleNullable(value));
                case "unit_cost" -> variant.setUnitCost(parseDoubleNullable(value));
                default -> { }
            }
        }

        List<ProductVariant> variants = new ArrayList<>(byIndex.values());
        variants.sort(Comparator.comparing(ProductVariant::getWeight, Comparator.nullsLast(String::compareTo)));
        variants.removeIf(v -> v.getId() <= 0 || v.getWeight() == null || v.getPrice() == null);
        return variants;
    }

    private void reloadEditPage(HttpServletRequest request, HttpServletResponse response, int productId, String message)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        request.setAttribute("product", productDAO.findById(productId));
        request.setAttribute("variants", productVariantDAO.findByProductId(productId));
        request.setAttribute("brands", brandDao.getAllBrands());
        request.setAttribute("categories", categoriesDao.getCategories());
        request.getRequestDispatcher("/JSP/admin/product/admin-product-edit.jsp").forward(request, response);
    }
}

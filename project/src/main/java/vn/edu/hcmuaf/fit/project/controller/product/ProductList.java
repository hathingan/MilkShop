package vn.edu.hcmuaf.fit.project.controller.product;

import com.google.gson.Gson;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import vn.edu.hcmuaf.fit.project.model.product.Brand;
import vn.edu.hcmuaf.fit.project.model.product.Categories;
import vn.edu.hcmuaf.fit.project.model.product.Product;
import vn.edu.hcmuaf.fit.project.services.ProductService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "ProductList", urlPatterns = {"/san-pham", "/category", "/brand", "/danh-muc/*", "/thuong-hieu/*", "/san-pham-moi", "/san-pham-nguoi-lon", "/goi-y-tim-kiem"})
public class ProductList extends HttpServlet {
    private final transient Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        ProductService service = new ProductService();
        String path = request.getServletPath();
        if ("/goi-y-tim-kiem".equals(path)) {
            writeSearchSuggestionsJson(request, response, service);
            return;
        }

        String sort = request.getParameter("sort");
        String keyword = normalizeKeyword(request.getParameter("q"));
        int pageSize = 10;
        int currentPage = parsePositiveInt(request.getParameter("page"), 1);

        List<Product> products;
        int totalProducts;
        String pageTitle;
        String categorySlug = null;
        String brandSlug = null;

        if (!keyword.isEmpty()) {
            pageTitle = "Kết quả tìm kiếm cho: " + keyword;
            totalProducts = service.searchProductsCount(keyword);
            int totalPages = Math.max(1, (int) Math.ceil((double) totalProducts / pageSize));
            currentPage = Math.min(currentPage, totalPages);
            products = service.searchProducts(keyword, sort, pageSize, (currentPage - 1) * pageSize);

            request.setAttribute("searchKeyword", keyword);
            request.setAttribute("products", products);
            request.setAttribute("pageTitle", pageTitle);
            request.setAttribute("categories", service.getCategories());
            request.setAttribute("brands", service.getBrands());
            request.setAttribute("sort", sort);
            request.setAttribute("totalProducts", totalProducts);
            request.setAttribute("pageSize", pageSize);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("baseListPath", "/san-pham");
            request.setAttribute("appendSlugParam", false);
            request.getRequestDispatcher("/JSP/product/product-list.jsp").forward(request, response);
            return;
        }

        switch (path) {
            case "/category":
            case "/danh-muc": {
                categorySlug = resolveSlug(request);
                // Tìm tên danh mục để hiển thị tiêu đề
                pageTitle = resolveCategoryName(service.getCategories(), categorySlug);
                totalProducts = service.getProductsByCategoryCount(categorySlug);
                int totalPages = Math.max(1, (int) Math.ceil((double) totalProducts / pageSize));
                currentPage = Math.min(currentPage, totalPages);
                products = service.getProductsByCategory(categorySlug, sort, pageSize, (currentPage - 1) * pageSize);
                request.setAttribute("categorySlug", categorySlug);
                break;
            }
            case "/brand":
            case "/thuong-hieu": {
                brandSlug = resolveSlug(request);
                pageTitle = resolveBrandName(service.getBrands(), brandSlug);
                totalProducts = service.getProductsByBrandCount(brandSlug);
                int totalPages = Math.max(1, (int) Math.ceil((double) totalProducts / pageSize));
                currentPage = Math.min(currentPage, totalPages);
                products = service.getProductsByBrand(brandSlug, sort, pageSize, (currentPage - 1) * pageSize);
                request.setAttribute("brandSlug", brandSlug);
                break;
            }
            case "/san-pham-moi": {
                pageTitle = "Sản phẩm mới";
                totalProducts = service.getNewProductCount();
                int totalPages = Math.max(1, (int) Math.ceil((double) totalProducts / pageSize));
                currentPage = Math.min(currentPage, totalPages);
                products = service.getNewProduct(pageSize, (currentPage - 1) * pageSize);
                break;
            }
            case "/san-pham-nguoi-lon": {
                pageTitle = "Sữa cho người lớn";
                totalProducts = service.getAdultMilkProductCount();
                int totalPages = Math.max(1, (int) Math.ceil((double) totalProducts / pageSize));
                currentPage = Math.min(currentPage, totalPages);
                products = service.getAdultMilkProduct(pageSize, (currentPage - 1) * pageSize);
                break;
            }
            default: {
                pageTitle = "Tất cả sản phẩm";
                totalProducts = service.getAllProductsCount();
                int totalPages = Math.max(1, (int) Math.ceil((double) totalProducts / pageSize));
                currentPage = Math.min(currentPage, totalPages);
                products = service.getAllProducts(sort, pageSize, (currentPage - 1) * pageSize);
            }
        }

        if ("/category".equals(path) || "/danh-muc".equals(path)) {
            totalProducts = service.getProductsByCategoryCount(categorySlug);
        } else if ("/brand".equals(path) || "/thuong-hieu".equals(path)) {
            totalProducts = service.getProductsByBrandCount(brandSlug);
        } else if ("/san-pham-moi".equals(path)) {
            totalProducts = service.getNewProductCount();
        } else if ("/san-pham-nguoi-lon".equals(path)) {
            totalProducts = service.getAdultMilkProductCount();
        } else {
            totalProducts = service.getAllProductsCount();
        }

        int totalPages = Math.max(1, (int) Math.ceil((double) totalProducts / pageSize));

        request.setAttribute("products", products);
        request.setAttribute("pageTitle", pageTitle);
        request.setAttribute("categories", service.getCategories());
        request.setAttribute("brands", service.getBrands());
        request.setAttribute("sort", sort);
        request.setAttribute("totalProducts", totalProducts);
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("currentPage", currentPage);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("baseListPath", buildBasePath(path, categorySlug, brandSlug));
        request.setAttribute("appendSlugParam", "/category".equals(path) || "/brand".equals(path));

        request.getRequestDispatcher("/JSP/product/product-list.jsp").forward(request, response);
    }

    private int parsePositiveInt(String value, int defaultValue) {
        try {
            int parsed = Integer.parseInt(value);
            return parsed > 0 ? parsed : defaultValue;
        } catch (Exception e) {
            return defaultValue;
        }
    }

    private String resolveSlug(HttpServletRequest request) {
        String slug = request.getParameter("slug");
        if (slug != null && !slug.trim().isEmpty()) return slug.trim();

        String pathInfo = request.getPathInfo();
        if (pathInfo != null && pathInfo.length() > 1) return pathInfo.substring(1);

        return null;
    }

    private String buildBasePath(String path, String categorySlug, String brandSlug) {
        if ("/danh-muc".equals(path) && categorySlug != null && !categorySlug.isEmpty()) {
            return "/danh-muc/" + categorySlug;
        }
        if ("/thuong-hieu".equals(path) && brandSlug != null && !brandSlug.isEmpty()) {
            return "/thuong-hieu/" + brandSlug;
        }
        return path;
    }

    private String resolveCategoryName(List<Categories> categories, String slug) {
        if (slug == null) return "Danh mục";
        for (Categories c : categories) {
            if (slug.equals(c.getSlug())) return c.getName();
        }
        return slug;
    }

    private String resolveBrandName(List<Brand> brands, String slug) {
        if (slug == null) return "Thương hiệu";
        for (Brand b : brands) {
            if (slug.equals(b.getSlug())) return b.getName();
        }
        return slug;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null) return "";
        return keyword.trim();
    }

    private void writeSearchSuggestionsJson(HttpServletRequest request, HttpServletResponse response, ProductService service) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        String keyword = normalizeKeyword(request.getParameter("q"));
        if (keyword.length() < 2) {
            response.getWriter().write("[]");
            return;
        }

        List<Product> products = service.searchProducts(keyword, "newest", 8, 0);
        List<Map<String, Object>> payload = new ArrayList<>();
        for (Product p : products) {
            Map<String, Object> row = new HashMap<>();
            row.put("id", p.getId());
            row.put("name", p.getName());
            row.put("slug", p.getSlug());
            row.put("brand", p.getBrand());
            row.put("img", p.getImg());
            row.put("price", p.getPrice());
            payload.add(row);
        }

        response.getWriter().write(gson.toJson(payload));
    }
}

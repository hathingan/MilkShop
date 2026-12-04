package vn.edu.hcmuaf.fit.project.controller.admin.product;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.product.BrandDao;
import vn.edu.hcmuaf.fit.project.dao.product.CategoriesDao;
import vn.edu.hcmuaf.fit.project.model.product.Brand;
import vn.edu.hcmuaf.fit.project.model.product.Categories;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "AdminProductCategories", value = "/admin/product-categories")
public class AdminProductCategories extends HttpServlet {

    // ─── GET: Hiển thị trang danh sách ───────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        BrandDao brandDao = new BrandDao();
        CategoriesDao categoriesDao = new CategoriesDao();

        if("brand-delete".equals(action)) {
            int id = parseIntSafe(request.getParameter("brandId"), 0);
            Brand br = new Brand();
            br.setId(id);
            brandDao.deleteBrand(br);
            response.sendRedirect(request.getContextPath() +"/admin/product-categories");
            return;
        }
        if("category-delete".equals(action)) {
            int id = parseIntSafe(request.getParameter("categoryId"), 0);
            Categories cat = new Categories();
            cat.setId(id);
            categoriesDao.deleteCategories(cat);
            response.sendRedirect(request.getContextPath() + "/admin/product-categories");
            return;


        }


        request.setAttribute("brands", brandDao.getAllBrands());
        request.setAttribute("categories", categoriesDao.getCategories());

        request.getRequestDispatcher("/JSP/admin/product/admin-product-categories.jsp")
               .forward(request, response);
    }

    // ─── POST: Xử lý insert / update ─────────────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/admin/product-categories");
            return;
        }

        switch (action) {

            // ── BRAND INSERT ──────────────────────────────────────────────────
            case "brand-insert": {
                Brand brand = new Brand(
                        0,
                        request.getParameter("brandName"),
                        request.getParameter("brandSlug"),
                        request.getParameter("brandLogo"),
                        request.getParameter("brandOrigin")
                );
                new BrandDao().insertBrand(brand);
                break;
            }

            // ── BRAND UPDATE ──────────────────────────────────────────────────
            case "brand-update": {
                int id = parseIntSafe(request.getParameter("brandId"), 0);
                Brand brand = new Brand(
                        id,
                        request.getParameter("brandName"),
                        request.getParameter("brandSlug"),
                        request.getParameter("brandLogo"),
                        request.getParameter("brandOrigin")
                );
                new BrandDao().updateBrand(brand);
                break;
            }

            // ── CATEGORY INSERT ───────────────────────────────────────────────
            case "category-insert": {
                Categories cat = new Categories();
                cat.setName(request.getParameter("categoryName"));
                cat.setSlug(request.getParameter("categorySlug"));
                cat.setParentId(parseIntSafe(request.getParameter("categoryParent"), 0));
                cat.setIconUrl(request.getParameter("categoryIcon"));
                new CategoriesDao().insertCategories(cat);
                break;
            }

            // ── CATEGORY UPDATE ───────────────────────────────────────────────
            case "category-update": {
                int id = parseIntSafe(request.getParameter("categoryId"), 0);
                Categories cat = new Categories();
                cat.setId(id);
                cat.setName(request.getParameter("categoryName"));
                cat.setSlug(request.getParameter("categorySlug"));
                cat.setParentId(parseIntSafe(request.getParameter("categoryParent"), 0));
                cat.setIconUrl(request.getParameter("categoryIcon"));
                new CategoriesDao().updateCategories(cat);
                break;
            }

            default:
                break;
        }

        // Sau khi xử lý xong → redirect về trang danh sách (PRG pattern)
        response.sendRedirect(request.getContextPath() + "/admin/product-categories");
    }

    // ─── Helper: parse int an toàn ───────────────────────────────────────────
    private int parseIntSafe(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}

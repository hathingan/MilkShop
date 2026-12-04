package vn.edu.hcmuaf.fit.project.controller.product;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import vn.edu.hcmuaf.fit.project.dao.review.ReviewDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import vn.edu.hcmuaf.fit.project.model.product.Product;
import vn.edu.hcmuaf.fit.project.model.review.Review;
import vn.edu.hcmuaf.fit.project.services.ProductService;
import vn.edu.hcmuaf.fit.project.services.WishListService;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "ProductDetail", urlPatterns = {"/san-pham-chi-tiet", "/san-pham-chi-tiet/*"})
public class ProductDetail extends HttpServlet {

    private final transient ReviewDao reviewDao = new ReviewDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        String idParam = request.getParameter("id");
        ProductService productService = new ProductService();
        Product product = null;

        // Redirect old ID-based URLs to new Slug-based URLs if possible
        if (idParam != null && (pathInfo == null || pathInfo.equals("/"))) {
            try {
                int id = Integer.parseInt(idParam);
                Product p = productService.getProductById(id);
                if (p != null && p.getSlug() != null && !p.getSlug().isEmpty()) {
                    response.sendRedirect(request.getContextPath() + "/san-pham-chi-tiet/" + p.getSlug());
                    return;
                }
            } catch (NumberFormatException e) {
                // Ignore invalid ID
            }
        }

        if (pathInfo != null && pathInfo.length() > 1) {
            String slug = pathInfo.substring(1); // remove first slash
            product = productService.getProductBySlug(slug);
        } else if (idParam != null) {
            try {
                product = productService.getProductById(Integer.parseInt(idParam));
            } catch (NumberFormatException e) {
                product = null;
            }
        }

        if (product == null) {
            response.sendRedirect(request.getContextPath() + "/trang-chu");
            return;
        }

        request.setAttribute("detail", product);

        HttpSession session = request.getSession(false);
        Object auth = session == null ? null : session.getAttribute("auth");
        if (auth instanceof User) {
            User user = (User) auth;
            boolean isWishlisted = new WishListService().isInWishlist(user.getId(), product.getId());
            request.setAttribute("isWishlisted", isWishlisted);
        }

        // Feature products / related products
        List<Product> relatedProducts = productService.getRelatedProducts(product.getCategory());
        request.setAttribute("relatedProducts", relatedProducts);

        // ─── Đánh giá sản phẩm ─────────────────────────────────────────
        List<Review> comments = reviewDao.getReviewsByProductId(product.getId());
        request.setAttribute("comments", comments);

        int[] counts = reviewDao.getCountByRating(product.getId());
        int totalReviews = counts[1] + counts[2] + counts[3] + counts[4] + counts[5];
        double averageRating = 0.0;
        if (totalReviews > 0) {
            averageRating = (1.0 * counts[1] + 2.0 * counts[2] + 3.0 * counts[3]
                    + 4.0 * counts[4] + 5.0 * counts[5]) / totalReviews;
        }
        request.setAttribute("averageRating", averageRating);
        request.setAttribute("count1", counts[1]);
        request.setAttribute("count2", counts[2]);
        request.setAttribute("count3", counts[3]);
        request.setAttribute("count4", counts[4]);
        request.setAttribute("count5", counts[5]);
        request.setAttribute("percent1", totalReviews > 0 ? counts[1] * 100 / totalReviews : 0);
        request.setAttribute("percent2", totalReviews > 0 ? counts[2] * 100 / totalReviews : 0);
        request.setAttribute("percent3", totalReviews > 0 ? counts[3] * 100 / totalReviews : 0);
        request.setAttribute("percent4", totalReviews > 0 ? counts[4] * 100 / totalReviews : 0);
        request.setAttribute("percent5", totalReviews > 0 ? counts[5] * 100 / totalReviews : 0);

        request.getRequestDispatcher("/JSP/product/product-detail.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

    }
}

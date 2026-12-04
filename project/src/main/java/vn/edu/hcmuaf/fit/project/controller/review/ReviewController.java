package vn.edu.hcmuaf.fit.project.controller.review;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.dao.review.ReviewDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;

/**
 * Controller xử lý thêm đánh giá sản phẩm.
 * Form submit từ product-detail.jsp tới /add-comment (POST).
 */
@WebServlet(name = "ReviewController", value = "/add-comment")
public class ReviewController extends HttpServlet {

    private final transient ReviewDao reviewDao = new ReviewDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        User user = session != null ? (User) session.getAttribute("auth") : null;

        // Phải đăng nhập mới được đánh giá
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String productIdStr = request.getParameter("product_id");
        String ratingStr = request.getParameter("rating");
        String content = request.getParameter("content");

        if (productIdStr == null || ratingStr == null) {
            response.sendRedirect(request.getHeader("Referer"));
            return;
        }

        int productId;
        int rating;
        try {
            productId = Integer.parseInt(productIdStr.trim());
            rating = Integer.parseInt(ratingStr.trim());
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getHeader("Referer"));
            return;
        }

        if (rating < 1 || rating > 5) rating = 5;
        if (content != null) content = content.trim();
        if (content != null && content.isEmpty()) content = null;

        // Kiểm tra đã đánh giá chưa (mỗi user chỉ 1 lần/sản phẩm)
        if (reviewDao.hasUserReviewed(user.getId(), productId)) {
            response.sendRedirect(request.getHeader("Referer"));
            return;
        }

        // Thêm đánh giá
        reviewDao.addReview(user.getId(), productId, rating, content);

        // Redirect về trang sản phẩm
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            response.sendRedirect(referer);
        } else {
            response.sendRedirect(request.getContextPath() + "/san-pham-chi-tiet?id=" + productId);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/trang-chu");
    }
}

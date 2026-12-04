package vn.edu.hcmuaf.fit.project.dao.review;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.review.Review;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO cho đánh giá sản phẩm.
 */
public class ReviewDao {

    /**
     * Lấy tất cả đánh giá của 1 sản phẩm, mới nhất trước.
     */
    public List<Review> getReviewsByProductId(int productId) {
        String sql = "SELECT r.id, r.user_id, r.product_id, r.rating, r.comments, r.created_at, " +
                     "u.full_name AS user_name " +
                     "FROM reviews r " +
                     "JOIN users u ON u.id = r.user_id " +
                     "WHERE r.product_id = ? " +
                     "ORDER BY r.created_at DESC";
        List<Review> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review r = new Review();
                    r.setId(rs.getInt("id"));
                    r.setUserId(rs.getInt("user_id"));
                    r.setProductId(rs.getInt("product_id"));
                    r.setRating(rs.getInt("rating"));
                    r.setContent(rs.getString("comments"));
                    r.setCreatedAt(rs.getTimestamp("created_at"));
                    r.setNameCus(rs.getString("user_name"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Thêm đánh giá mới.
     */
    public boolean addReview(int userId, int productId, int rating, String content) {
        String sql = "INSERT INTO reviews (user_id, product_id, rating, comments) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.setInt(3, Math.max(1, Math.min(5, rating)));
            ps.setString(4, content);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Kiểm tra user đã đánh giá sản phẩm này chưa (mỗi user chỉ đánh giá 1 lần).
     */
    public boolean hasUserReviewed(int userId, int productId) {
        String sql = "SELECT 1 FROM reviews WHERE user_id = ? AND product_id = ? LIMIT 1";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Đếm số đánh giá theo từng mức sao cho 1 sản phẩm.
     * Trả về mảng int[6]: index 0 không dùng, index 1-5 = count cho 1-5 sao.
     */
    public int[] getCountByRating(int productId) {
        int[] counts = new int[6]; // index 0 unused
        String sql = "SELECT rating, COUNT(*) AS cnt FROM reviews WHERE product_id = ? GROUP BY rating";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int r = rs.getInt("rating");
                    if (r >= 1 && r <= 5) counts[r] = rs.getInt("cnt");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return counts;
    }
}

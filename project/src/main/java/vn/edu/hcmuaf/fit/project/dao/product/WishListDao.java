package vn.edu.hcmuaf.fit.project.dao.product;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.product.WishList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class WishListDao {

    /**
     * Schema mới: user_wishlist_items có variant_id (không còn product_id).
     * JOIN qua product_variants -> products để lấy tên, ảnh, giá.
     */
    public List<WishList> getWishListById(int userId) {
        List<WishList> list = new ArrayList<>();
        String sql =
            "SELECT uwi.user_id, p.id AS product_id, p.name, " +
            "  v.thumbnail_url, v.original_price, v.price AS current_price, p.slug " +
            "FROM user_wishlist_items uwi " +
            "JOIN product_variants v ON uwi.variant_id = v.id " +
            "JOIN products p ON v.product_id = p.id " +
            "WHERE uwi.user_id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new WishList(
                            rs.getInt("user_id"),
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getString("thumbnail_url"),
                            rs.getDouble("original_price"),
                            rs.getDouble("current_price"),
                            rs.getString("slug")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Kiểm tra product có trong wishlist của user không.
     * Vì wishlist lưu variant_id, ta kiểm tra qua JOIN products.
     */
    public boolean isProductInWishlist(int userId, int productId) {
        String sql =
            "SELECT 1 FROM user_wishlist_items uwi " +
            "JOIN product_variants v ON uwi.variant_id = v.id " +
            "WHERE uwi.user_id = ? AND v.product_id = ? LIMIT 1";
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
     * Thêm sản phẩm vào wishlist bằng cách lấy variant rẻ nhất của product.
     */
    public boolean addToWishList(int userId, int productId) {
        // Lấy variant_id rẻ nhất
        String getVariantSql =
            "SELECT id FROM product_variants WHERE product_id = ? ORDER BY price ASC LIMIT 1";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement psV = conn.prepareStatement(getVariantSql)) {
            psV.setInt(1, productId);
            try (ResultSet rs = psV.executeQuery()) {
                if (!rs.next()) return false;
                int variantId = rs.getInt("id");

                String insertSql =
                    "INSERT INTO user_wishlist_items (user_id, variant_id) " +
                    "SELECT ?, ? WHERE NOT EXISTS (" +
                    "  SELECT 1 FROM user_wishlist_items WHERE user_id = ? AND variant_id = ?" +
                    ")";
                try (PreparedStatement psI = conn.prepareStatement(insertSql)) {
                    psI.setInt(1, userId);
                    psI.setInt(2, variantId);
                    psI.setInt(3, userId);
                    psI.setInt(4, variantId);
                    return psI.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Xóa sản phẩm khỏi wishlist theo product_id (xóa tất cả variants liên quan).
     */
    public boolean removeFromWishList(int userId, int productId) {
        String sql =
            "DELETE uwi FROM user_wishlist_items uwi " +
            "JOIN product_variants v ON uwi.variant_id = v.id " +
            "WHERE uwi.user_id = ? AND v.product_id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public int removeManyFromWishList(int userId, List<Integer> productIds) {
        if (productIds == null || productIds.isEmpty()) return 0;
        int removed = 0;
        for (Integer productId : productIds) {
            if (productId != null && productId > 0 && removeFromWishList(userId, productId)) {
                removed++;
            }
        }
        return removed;
    }
}

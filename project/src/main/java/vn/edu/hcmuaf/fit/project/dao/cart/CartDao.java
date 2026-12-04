package vn.edu.hcmuaf.fit.project.dao.cart;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DAO cho giỏ hàng persistent (bảng cart_items).
 * Lưu giỏ hàng vào DB cho user đã đăng nhập.
 */
public class CartDao {

    /**
     * Lấy giỏ hàng từ DB: Map<variantId, quantity>
     */
    public Map<Integer, Integer> getCartByUserId(int userId) {
        String sql = "SELECT variant_id, quantity FROM cart_items WHERE user_id = ? ORDER BY created_at ASC";
        Map<Integer, Integer> cart = new LinkedHashMap<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cart.put(rs.getInt("variant_id"), rs.getInt("quantity"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cart;
    }

    /**
     * Thêm hoặc cập nhật số lượng item trong giỏ.
     * Dùng INSERT ... ON DUPLICATE KEY UPDATE.
     */
    public boolean upsertItem(int userId, int variantId, int quantity) {
        String sql = "INSERT INTO cart_items (user_id, variant_id, quantity) VALUES (?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE quantity = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, variantId);
            ps.setInt(3, quantity);
            ps.setInt(4, quantity);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Xóa 1 item khỏi giỏ.
     */
    public boolean removeItem(int userId, int variantId) {
        String sql = "DELETE FROM cart_items WHERE user_id = ? AND variant_id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, variantId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Xóa toàn bộ giỏ hàng (sau khi đặt hàng thành công).
     */
    public boolean clearCart(int userId) {
        String sql = "DELETE FROM cart_items WHERE user_id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Merge session cart vào DB cart (khi user login).
     * Giữ số lượng lớn hơn giữa session và DB.
     */
    public void mergeSessionCart(int userId, Map<Integer, Integer> sessionCart) {
        if (sessionCart == null || sessionCart.isEmpty()) return;
        Map<Integer, Integer> dbCart = getCartByUserId(userId);
        for (Map.Entry<Integer, Integer> entry : sessionCart.entrySet()) {
            int variantId = entry.getKey();
            int sessionQty = entry.getValue();
            int dbQty = dbCart.getOrDefault(variantId, 0);
            int finalQty = Math.max(sessionQty, dbQty);
            upsertItem(userId, variantId, finalQty);
        }
    }

    /**
     * Đồng bộ toàn bộ session cart vào DB (ghi đè).
     */
    public void syncFromSession(int userId, Map<Integer, Integer> sessionCart) {
        if (sessionCart == null) return;
        clearCart(userId);
        for (Map.Entry<Integer, Integer> entry : sessionCart.entrySet()) {
            if (entry.getValue() > 0) {
                upsertItem(userId, entry.getKey(), entry.getValue());
            }
        }
    }
}

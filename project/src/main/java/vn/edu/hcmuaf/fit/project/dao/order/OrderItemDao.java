package vn.edu.hcmuaf.fit.project.dao.order;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.order.OrderItem;
import vn.edu.hcmuaf.fit.project.model.order.OrderProductDetail;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Schema mới: order_items có cột variant_id (FK -> product_variants.id),
 * KHÔNG còn product_id. Tất cả query bên dưới đã update theo schema này.
 */
public class OrderItemDao {

    public List<OrderItem> getAllOrderItems() {
        String sql = "SELECT * FROM order_items";
        List<OrderItem> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToOrderItem(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public OrderItem getOrderItemById(int id) {
        String sql = "SELECT * FROM order_items WHERE id = ?";
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToOrderItem(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<OrderItem> getOrderItemsByOrderId(int orderId) {
        String sql = "SELECT * FROM order_items WHERE order_id = ?";
        List<OrderItem> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToOrderItem(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy chi tiết sản phẩm trong đơn (kèm tên SP, ảnh) — JOIN qua product_variants.
     * Schema mới: thumbnail_url chuyển từ products sang product_variants.
     */
    public List<OrderProductDetail> getOrderItemDetailsByOrderId(int orderId) {
        String sql = """
                SELECT oi.id, oi.order_id, p.id AS product_id, p.name AS product_name, v.thumbnail_url,
                       oi.quantity, oi.unit_price, oi.subtotal
                FROM order_items oi
                JOIN product_variants v ON v.id = oi.variant_id
                JOIN products p ON p.id = v.product_id
                WHERE oi.order_id = ?
                ORDER BY oi.id ASC
                """;
        List<OrderProductDetail> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                OrderProductDetail item = new OrderProductDetail();
                item.setId(rs.getInt("id"));
                item.setOrderId(rs.getInt("order_id"));
                item.setProductId(rs.getInt("product_id"));
                item.setProductName(rs.getString("product_name"));
                item.setThumbnailUrl(rs.getString("thumbnail_url"));
                item.setQuantity(rs.getInt("quantity"));
                item.setUnitPrice(rs.getDouble("unit_price"));
                item.setSubtotal(rs.getDouble("subtotal"));
                list.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Lấy order items theo variant_id (đổi tên ngữ nghĩa từ product_id cũ). */
    public List<OrderItem> getOrderItemsByVariantId(int variantId) {
        String sql = "SELECT * FROM order_items WHERE variant_id = ?";
        List<OrderItem> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setInt(1, variantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToOrderItem(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int createOrderItem(OrderItem item) {
        String sql = "INSERT INTO order_items (order_id, variant_id, quantity, unit_price, subtotal, flash_sale_item_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            bindInsert(ps, item);
            int result = ps.executeUpdate();
            if (result > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public boolean createOrderItems(List<OrderItem> items) {
        String sql = "INSERT INTO order_items (order_id, variant_id, quantity, unit_price, subtotal, flash_sale_item_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            for (OrderItem item : items) {
                bindInsert(ps, item);
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            return results.length > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean createOrderItems(Connection conn, List<OrderItem> items) throws SQLException {
        if (conn == null) return false;
        if (items == null || items.isEmpty()) return false;
        String sql = "INSERT INTO order_items (order_id, variant_id, quantity, unit_price, subtotal, flash_sale_item_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (OrderItem item : items) {
                bindInsert(ps, item);
                ps.addBatch();
            }
            int[] results = ps.executeBatch();
            return results.length > 0;
        }
    }

    public boolean updateOrderItem(OrderItem item) {
        String sql = "UPDATE order_items SET quantity = ?, unit_price = ?, subtotal = ?, flash_sale_item_id = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, item.getQuantity());
            ps.setDouble(2, item.getUnitPrice());
            ps.setDouble(3, item.getSubtotal());
            if (item.getFlashSaleItemId() != null) {
                ps.setInt(4, item.getFlashSaleItemId());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setInt(5, item.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteOrderItem(int id) {
        String sql = "DELETE FROM order_items WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteOrderItemsByOrderId(int orderId) {
        String sql = "DELETE FROM order_items WHERE order_id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void deleteOrderItemsByOrderId(Connection conn, int orderId) throws SQLException {
        if (conn == null) return;
        String sql = "DELETE FROM order_items WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.executeUpdate();
        }
    }

    private void bindInsert(PreparedStatement ps, OrderItem item) throws SQLException {
        ps.setInt(1, item.getOrderId());
        ps.setInt(2, item.getVariantId());
        ps.setInt(3, item.getQuantity());
        ps.setDouble(4, item.getUnitPrice());
        ps.setDouble(5, item.getSubtotal());
        if (item.getFlashSaleItemId() != null) {
            ps.setInt(6, item.getFlashSaleItemId());
        } else {
            ps.setNull(6, Types.INTEGER);
        }
    }

    private OrderItem mapResultSetToOrderItem(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(rs.getInt("id"));
        item.setOrderId(rs.getInt("order_id"));
        item.setVariantId(rs.getInt("variant_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitPrice(rs.getDouble("unit_price"));
        item.setSubtotal(rs.getDouble("subtotal"));
        int flashSaleId = rs.getInt("flash_sale_item_id");
        if (!rs.wasNull()) {
            item.setFlashSaleItemId(flashSaleId);
        } else {
            item.setFlashSaleItemId(null);
        }
        return item;
    }
}

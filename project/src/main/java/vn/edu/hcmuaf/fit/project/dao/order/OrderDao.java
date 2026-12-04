package vn.edu.hcmuaf.fit.project.dao.order;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.order.Order;
import vn.edu.hcmuaf.fit.project.model.order.OrderUserInfo;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderDao {
    
    // Lấy tất cả đơn hàng
    public List<Order> getAllOrders() {
        String sql = """
                SELECT o.*, p.payment_status AS payment_status
                FROM orders o
                LEFT JOIN payments p ON p.order_id = o.id
                ORDER BY o.created_at DESC
                """;
        List<Order> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                list.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy tất cả đơn hàng kèm tên user (dùng cho màn admin)
    public List<Map<String, Object>> getAllOrdersWithUserName() {
        String sql = """
                SELECT o.id, o.user_id, u.full_name AS user_name, u.phone AS user_phone, u.address AS user_address,
                       o.order_code, o.status,
                       o.total_amount, o.shipping_fee, o.discount_amount, o.final_amount,
                       o.notes, o.receive_type, o.delivery_method, o.payment_method, o.invoice_request,
                       o.created_at, o.updated_at,
                       p.payment_status AS payment_status,
                       os.id AS shipment_id,
                       os.carrier_code AS shipment_carrier_code
                FROM orders o
                LEFT JOIN users u ON u.id = o.user_id
                LEFT JOIN payments p ON p.order_id = o.id
                LEFT JOIN order_shipments os ON os.order_id = o.id
                ORDER BY o.created_at DESC
                """;
        List<Map<String, Object>> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("userId", rs.getInt("user_id"));
                row.put("userName", rs.getString("user_name"));
                String up = rs.getString("user_phone");
                String ua = rs.getString("user_address");
                row.put("phone", up != null ? up : "");
                row.put("address", ua != null ? ua : "");
                row.put("orderCode", rs.getString("order_code"));
                row.put("status", rs.getString("status"));
                row.put("totalAmount", rs.getDouble("total_amount"));
                row.put("shippingFee", rs.getDouble("shipping_fee"));
                row.put("discountAmount", rs.getDouble("discount_amount"));
                row.put("finalAmount", rs.getDouble("final_amount"));
                row.put("notes", rs.getString("notes"));
                row.put("receiveType", rs.getString("receive_type"));
                row.put("deliveryMethod", rs.getString("delivery_method"));
                row.put("paymentMethod", rs.getString("payment_method"));
                row.put("invoiceRequest", rs.getBoolean("invoice_request"));
                row.put("createdAt", rs.getTimestamp("created_at"));
                row.put("updatedAt", rs.getTimestamp("updated_at"));
                row.put("paymentStatus", rs.getString("payment_status"));
                row.put("hasShipment", rs.getInt("shipment_id") > 0);
                row.put("shipmentCarrierCode", rs.getString("shipment_carrier_code"));
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    // Lấy đơn hàng theo ID
    public Order getOrderById(int id) {
        String sql = """
                SELECT o.*, p.payment_status AS payment_status
                FROM orders o
                LEFT JOIN payments p ON p.order_id = o.id
                WHERE o.id = ?
                """;
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToOrder(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public OrderUserInfo getOrderCustomerInfoByOrderId(int orderId) {
        String sql = """
                SELECT u.id AS user_id, u.full_name, u.phone, u.address
                FROM orders o
                JOIN users u ON u.id = o.user_id
                WHERE o.id = ?
                """;
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                OrderUserInfo info = new OrderUserInfo();
                info.setUserId(rs.getInt("user_id"));
                info.setFullName(rs.getString("full_name"));
                info.setPhone(rs.getString("phone"));
                info.setAddress(rs.getString("address"));
                return info;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Lấy đơn hàng theo mã đơn hàng
    public Order getOrderByOrderCode(String orderCode) {
        String sql = """
                SELECT o.*, p.payment_status AS payment_status
                FROM orders o
                LEFT JOIN payments p ON p.order_id = o.id
                WHERE o.order_code = ?
                """;
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setString(1, orderCode);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToOrder(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Lấy đơn hàng theo user_id
    public List<Order> getOrdersByUserId(int userId) {
        String sql = """
                SELECT o.*, p.payment_status AS payment_status
                FROM orders o
                LEFT JOIN payments p ON p.order_id = o.id
                WHERE o.user_id = ?
                ORDER BY o.created_at DESC
                """;
        List<Order> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                list.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy đơn hàng theo user_id có phân trang
    public List<Order> getOrdersByUserId(int userId, int limit, int offset) {
        String sql = """
                SELECT o.*, p.payment_status AS payment_status
                FROM orders o
                LEFT JOIN payments p ON p.order_id = o.id
                WHERE o.user_id = ?
                ORDER BY o.created_at DESC
                LIMIT ? OFFSET ?
                """;
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToOrder(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Đếm tổng đơn hàng của user
    public int countOrdersByUserId(int userId) {
        String sql = "SELECT COUNT(*) FROM orders WHERE user_id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    // Lấy đơn hàng theo trạng thái
    public List<Order> getOrdersByStatus(String status) {
        String sql = """
                SELECT o.*, p.payment_status AS payment_status
                FROM orders o
                LEFT JOIN payments p ON p.order_id = o.id
                WHERE o.status = ?
                ORDER BY o.created_at DESC
                """;
        List<Order> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                list.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    // Tạo đơn hàng mới
    public int createOrder(Order order) {
        String sql = "INSERT INTO orders (user_id, order_code, status, total_amount, shipping_fee, discount_amount, final_amount, notes, receive_type, delivery_method, payment_method, invoice_request) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, order.getUserId());
            ps.setString(2, order.getOrderCode());
            ps.setString(3, order.getStatus());
            ps.setDouble(4, order.getTotalAmount());
            ps.setDouble(5, order.getShippingFee());
            ps.setDouble(6, order.getDiscountAmount());
            ps.setDouble(7, order.getFinalAmount());
            ps.setString(8, order.getNotes());
            ps.setString(9, order.getReceiveType());
            ps.setString(10, order.getDeliveryMethod());
            ps.setString(11, order.getPaymentMethod());
            ps.setBoolean(12, order.isInvoiceRequest());
            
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

    // Tạo đơn hàng mới (dùng chung connection để transaction ở Service)
    public int createOrder(Connection conn, Order order) throws SQLException {
        if (conn == null) return -1;
        String sql = "INSERT INTO orders (user_id, order_code, status, total_amount, shipping_fee, discount_amount, final_amount, notes, receive_type, delivery_method, payment_method, invoice_request) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserId());
            ps.setString(2, order.getOrderCode());
            ps.setString(3, order.getStatus());
            ps.setDouble(4, order.getTotalAmount());
            ps.setDouble(5, order.getShippingFee());
            ps.setDouble(6, order.getDiscountAmount());
            ps.setDouble(7, order.getFinalAmount());
            ps.setString(8, order.getNotes());
            ps.setString(9, order.getReceiveType());
            ps.setString(10, order.getDeliveryMethod());
            ps.setString(11, order.getPaymentMethod());
            ps.setBoolean(12, order.isInvoiceRequest());

            int result = ps.executeUpdate();
            if (result <= 0) return -1;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            return -1;
        }
    }
    
    // Cập nhật trạng thái đơn hàng
    public boolean updateOrderStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, orderId);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateOrderStatus(Connection conn, int orderId, String status) throws SQLException {
        if (conn == null) return false;
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        }
    }
    
    // Cập nhật đơn hàng
    public boolean updateOrder(Order order) {
        String sql = "UPDATE orders SET status = ?, total_amount = ?, shipping_fee = ?, discount_amount = ?, final_amount = ?, notes = ?, receive_type = ?, delivery_method = ?, payment_method = ?, invoice_request = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, order.getStatus());
            ps.setDouble(2, order.getTotalAmount());
            ps.setDouble(3, order.getShippingFee());
            ps.setDouble(4, order.getDiscountAmount());
            ps.setDouble(5, order.getFinalAmount());
            ps.setString(6, order.getNotes());
            ps.setString(7, order.getReceiveType());
            ps.setString(8, order.getDeliveryMethod());
            ps.setString(9, order.getPaymentMethod());
            ps.setBoolean(10, order.isInvoiceRequest());
            ps.setInt(11, order.getId());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateOrder(Connection conn, Order order) throws SQLException {
        if (conn == null) return false;
        String sql = "UPDATE orders SET status = ?, total_amount = ?, shipping_fee = ?, discount_amount = ?, final_amount = ?, notes = ?, receive_type = ?, delivery_method = ?, payment_method = ?, invoice_request = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, order.getStatus());
            ps.setDouble(2, order.getTotalAmount());
            ps.setDouble(3, order.getShippingFee());
            ps.setDouble(4, order.getDiscountAmount());
            ps.setDouble(5, order.getFinalAmount());
            ps.setString(6, order.getNotes());
            ps.setString(7, order.getReceiveType());
            ps.setString(8, order.getDeliveryMethod());
            ps.setString(9, order.getPaymentMethod());
            ps.setBoolean(10, order.isInvoiceRequest());
            ps.setInt(11, order.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Đơn đã xác nhận (CK/Ví) chưa thanh toán quá N ngày kể từ {@code updated_at} → hủy + payment expired.
     */
    public int expireOverdueAwaitingPayment(int unpaidMaxDays) {
        if (unpaidMaxDays < 1) unpaidMaxDays = 1;
        String sql = """
                UPDATE orders o
                INNER JOIN payments p ON p.order_id = o.id
                SET o.status = 'cancelled',
                    o.updated_at = CURRENT_TIMESTAMP,
                    p.payment_status = 'expired',
                    p.paid_at = NULL
                WHERE o.status = 'confirmed'
                  AND LOWER(TRIM(o.payment_method)) IN ('bank', 'vnpay')
                  AND o.updated_at < DATE_SUB(NOW(), INTERVAL ? DAY)
                  AND LOWER(COALESCE(p.payment_status, '')) = 'pending'
                """;
        try (Connection c = DBConnect.getConnection()) {
            if (c == null) return 0;
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, unpaidMaxDays);
                return ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    // Xóa đơn hàng
    public boolean deleteOrder(int orderId) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, orderId);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Helper method để map ResultSet sang Order object
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setUserId(rs.getInt("user_id"));
        order.setOrderCode(rs.getString("order_code"));
        order.setStatus(rs.getString("status"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setShippingFee(rs.getDouble("shipping_fee"));
        order.setDiscountAmount(rs.getDouble("discount_amount"));
        order.setFinalAmount(rs.getDouble("final_amount"));
        order.setNotes(rs.getString("notes"));
        order.setReceiveType(rs.getString("receive_type"));
        order.setDeliveryMethod(rs.getString("delivery_method"));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setInvoiceRequest(rs.getBoolean("invoice_request"));
        try {
            order.setPaymentStatus(rs.getString("payment_status"));
        } catch (SQLException e) {
            order.setPaymentStatus(null);
        }
        order.setPaymentDueAt(null);
        order.setCreatedAt(rs.getTimestamp("created_at"));
        order.setUpdatedAt(rs.getTimestamp("updated_at"));
        return order;
    }
}

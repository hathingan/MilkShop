package vn.edu.hcmuaf.fit.project.dao.payment;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.payment.Payment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDao {
    
    // Lấy tất cả payments
    public List<Payment> getAllPayments() {
        String sql = "SELECT * FROM payments ORDER BY created_at DESC";
        List<Payment> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Payment payment = mapResultSetToPayment(rs);
                list.add(payment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    // Lấy payment theo ID
    public Payment getPaymentById(int id) {
        String sql = "SELECT * FROM payments WHERE id = ?";
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Lấy payment theo order_id
    public Payment getPaymentByOrderId(int orderId) {
        String sql = "SELECT * FROM payments WHERE order_id = ?";
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Lấy payments theo transaction_id
    public Payment getPaymentByTransactionId(String transactionId) {
        String sql = "SELECT * FROM payments WHERE transaction_id = ?";
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setString(1, transactionId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToPayment(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // Lấy payments theo trạng thái
    public List<Payment> getPaymentsByStatus(String status) {
        String sql = "SELECT * FROM payments WHERE payment_status = ? ORDER BY created_at DESC";
        List<Payment> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Payment payment = mapResultSetToPayment(rs);
                list.add(payment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    // Lấy payments theo phương thức thanh toán
    public List<Payment> getPaymentsByMethod(String paymentMethod) {
        String sql = "SELECT * FROM payments WHERE payment_method = ? ORDER BY created_at DESC";
        List<Payment> list = new ArrayList<>();
        try (Statement statement = DBConnect.getStatement()) {
            PreparedStatement ps = statement.getConnection().prepareStatement(sql);
            ps.setString(1, paymentMethod);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Payment payment = mapResultSetToPayment(rs);
                list.add(payment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    // Tạo payment mới
    public int createPayment(Payment payment) {
        String sql = "INSERT INTO payments (order_id, payment_method, payment_status, transaction_id, amount, paid_at, payment_gateway) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, payment.getOrderId());
            ps.setString(2, payment.getPaymentMethod());
            ps.setString(3, payment.getPaymentStatus());
            if (payment.getTransactionId() != null) {
                ps.setString(4, payment.getTransactionId());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setDouble(5, payment.getAmount());
            if (payment.getPaidAt() != null) {
                ps.setTimestamp(6, payment.getPaidAt());
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }
            if (payment.getPaymentGateway() != null) {
                ps.setString(7, payment.getPaymentGateway());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }
            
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

    // Tạo payment mới (dùng chung connection cho transaction ở Service)
    public int createPayment(Connection conn, Payment payment) throws SQLException {
        if (conn == null) return -1;
        String sql = "INSERT INTO payments (order_id, payment_method, payment_status, transaction_id, amount, paid_at, payment_gateway) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, payment.getOrderId());
            ps.setString(2, payment.getPaymentMethod());
            ps.setString(3, payment.getPaymentStatus());
            if (payment.getTransactionId() != null) {
                ps.setString(4, payment.getTransactionId());
            } else {
                ps.setNull(4, Types.VARCHAR);
            }
            ps.setDouble(5, payment.getAmount());
            if (payment.getPaidAt() != null) {
                ps.setTimestamp(6, payment.getPaidAt());
            } else {
                ps.setNull(6, Types.TIMESTAMP);
            }
            if (payment.getPaymentGateway() != null) {
                ps.setString(7, payment.getPaymentGateway());
            } else {
                ps.setNull(7, Types.VARCHAR);
            }
            int result = ps.executeUpdate();
            if (result <= 0) return -1;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            return -1;
        }
    }
    
    // Cập nhật trạng thái payment
    public boolean updatePaymentStatus(int paymentId, String status) {
        String sql = "UPDATE payments SET payment_status = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, paymentId);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Cập nhật payment khi thanh toán thành công
    public boolean updatePaymentSuccess(int paymentId, String transactionId, Timestamp paidAt) {
        String sql = "UPDATE payments SET payment_status = 'completed', transaction_id = ?, paid_at = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, transactionId);
            ps.setTimestamp(2, paidAt);
            ps.setInt(3, paymentId);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Cập nhật trạng thái payment theo order_id (dùng chung connection)
    public boolean updatePaymentStatusByOrderId(Connection conn, int orderId, String status,
                                                String transactionId, Timestamp paidAt) throws SQLException {
        if (conn == null) return false;
        String sql = "UPDATE payments SET payment_status = ?, transaction_id = ?, paid_at = ? WHERE order_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            if (transactionId != null) ps.setString(2, transactionId); else ps.setNull(2, Types.VARCHAR);
            if (paidAt != null) ps.setTimestamp(3, paidAt); else ps.setNull(3, Types.TIMESTAMP);
            ps.setInt(4, orderId);
            return ps.executeUpdate() > 0;
        }
    }
    
    // Cập nhật payment
    public boolean updatePayment(Payment payment) {
        String sql = "UPDATE payments SET payment_method = ?, payment_status = ?, transaction_id = ?, amount = ?, paid_at = ?, payment_gateway = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, payment.getPaymentMethod());
            ps.setString(2, payment.getPaymentStatus());
            if (payment.getTransactionId() != null) {
                ps.setString(3, payment.getTransactionId());
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            ps.setDouble(4, payment.getAmount());
            if (payment.getPaidAt() != null) {
                ps.setTimestamp(5, payment.getPaidAt());
            } else {
                ps.setNull(5, Types.TIMESTAMP);
            }
            if (payment.getPaymentGateway() != null) {
                ps.setString(6, payment.getPaymentGateway());
            } else {
                ps.setNull(6, Types.VARCHAR);
            }
            ps.setInt(7, payment.getId());
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Xóa payment
    public boolean deletePayment(int id) {
        String sql = "DELETE FROM payments WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Helper method để map ResultSet sang Payment object
    private Payment mapResultSetToPayment(ResultSet rs) throws SQLException {
        Payment payment = new Payment();
        payment.setId(rs.getInt("id"));
        payment.setOrderId(rs.getInt("order_id"));
        payment.setPaymentMethod(rs.getString("payment_method"));
        payment.setPaymentStatus(rs.getString("payment_status"));
        String transactionId = rs.getString("transaction_id");
        payment.setTransactionId(rs.wasNull() ? null : transactionId);
        payment.setAmount(rs.getDouble("amount"));
        payment.setPaidAt(rs.getTimestamp("paid_at"));
        String gateway = rs.getString("payment_gateway");
        payment.setPaymentGateway(rs.wasNull() ? null : gateway);
        payment.setCreatedAt(rs.getTimestamp("created_at"));
        payment.setUpdatedAt(rs.getTimestamp("updated_at"));
        return payment;
    }
}

package vn.edu.hcmuaf.fit.project.dao.shipping;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.shipping.OrderShipment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ShipmentDao {

    public OrderShipment findByOrderId(int orderId) {
        String sql = """
                SELECT *
                FROM order_shipments
                WHERE order_id = ?
                """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToShipment(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public OrderShipment findById(int shipmentId) {
        String sql = """
                SELECT *
                FROM order_shipments
                WHERE id = ?
                """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToShipment(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public OrderShipment findByTrackingCode(String trackingCode) {
        if (trackingCode == null || trackingCode.isBlank()) {
            return null;
        }
        String sql = """
                SELECT *
                FROM order_shipments
                WHERE tracking_code = ?
                """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trackingCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToShipment(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int create(OrderShipment shipment) {
        try (Connection conn = DBConnect.getConnection()) {
            return create(conn, shipment);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int create(Connection conn, OrderShipment shipment) throws SQLException {
        String sql = """
                INSERT INTO order_shipments
                    (order_id, carrier_code, carrier_name, tracking_code, tracking_status, estimated_delivery_time)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, shipment.getOrderId());
            ps.setString(2, shipment.getCarrierCode());
            ps.setString(3, shipment.getCarrierName());
            ps.setString(4, shipment.getTrackingCode());
            ps.setString(5, shipment.getTrackingStatus());
            ps.setTimestamp(6, shipment.getEstimatedDeliveryTime());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                return 0;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    public boolean updateTrackingStatus(Connection conn, int shipmentId, String trackingStatus) throws SQLException {
        String sql = """
                UPDATE order_shipments
                SET tracking_status = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trackingStatus);
            ps.setInt(2, shipmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateTrackingCode(Connection conn, int shipmentId, String trackingCode) throws SQLException {
        String sql = """
                UPDATE order_shipments
                SET tracking_code = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trackingCode);
            ps.setInt(2, shipmentId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean orderBelongsToUser(int orderId, int userId) {
        String sql = """
                SELECT 1
                FROM orders
                WHERE id = ? AND user_id = ?
                LIMIT 1
                """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private OrderShipment mapResultSetToShipment(ResultSet rs) throws SQLException {
        OrderShipment shipment = new OrderShipment();
        shipment.setId(rs.getInt("id"));
        shipment.setOrderId(rs.getInt("order_id"));
        shipment.setCarrierCode(rs.getString("carrier_code"));
        shipment.setCarrierName(rs.getString("carrier_name"));
        shipment.setTrackingCode(rs.getString("tracking_code"));
        shipment.setTrackingStatus(rs.getString("tracking_status"));
        shipment.setEstimatedDeliveryTime(rs.getTimestamp("estimated_delivery_time"));
        shipment.setCreatedAt(rs.getTimestamp("created_at"));
        shipment.setUpdatedAt(rs.getTimestamp("updated_at"));
        return shipment;
    }
}

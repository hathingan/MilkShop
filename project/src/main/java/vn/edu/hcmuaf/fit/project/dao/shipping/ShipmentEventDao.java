package vn.edu.hcmuaf.fit.project.dao.shipping;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.shipping.ShipmentEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ShipmentEventDao {

    public int create(ShipmentEvent event) {
        try (Connection conn = DBConnect.getConnection()) {
            return create(conn, event);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int create(Connection conn, ShipmentEvent event) throws SQLException {
        String sql = """
                INSERT INTO shipment_events
                    (shipment_id, event_status, event_message, event_location, event_time)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, event.getShipmentId());
            ps.setString(2, event.getEventStatus());
            ps.setString(3, event.getEventMessage());
            ps.setString(4, event.getEventLocation());
            ps.setTimestamp(5, event.getEventTime());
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

    public boolean createAll(Connection conn, List<ShipmentEvent> events) throws SQLException {
        if (events == null || events.isEmpty()) {
            return true;
        }
        for (ShipmentEvent event : events) {
            if (create(conn, event) <= 0) {
                return false;
            }
        }
        return true;
    }

    public boolean existsByShipmentIdAndStatus(int shipmentId, String eventStatus) {
        String sql = """
                SELECT 1
                FROM shipment_events
                WHERE shipment_id = ? AND event_status = ?
                LIMIT 1
                """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipmentId);
            ps.setString(2, eventStatus);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean existsByShipmentIdAndStatus(Connection conn, int shipmentId, String eventStatus) throws SQLException {
        String sql = """
                SELECT 1
                FROM shipment_events
                WHERE shipment_id = ? AND event_status = ?
                LIMIT 1
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipmentId);
            ps.setString(2, eventStatus);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<ShipmentEvent> findByShipmentId(int shipmentId) {
        String sql = """
                SELECT *
                FROM shipment_events
                WHERE shipment_id = ?
                ORDER BY event_time ASC, id ASC
                """;
        List<ShipmentEvent> events = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    events.add(mapResultSetToEvent(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return events;
    }

    public ShipmentEvent findLatestByShipmentId(int shipmentId) {
        String sql = """
                SELECT *
                FROM shipment_events
                WHERE shipment_id = ?
                ORDER BY event_time DESC, id DESC
                LIMIT 1
                """;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToEvent(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private ShipmentEvent mapResultSetToEvent(ResultSet rs) throws SQLException {
        ShipmentEvent event = new ShipmentEvent();
        event.setId(rs.getInt("id"));
        event.setShipmentId(rs.getInt("shipment_id"));
        event.setEventStatus(rs.getString("event_status"));
        event.setEventMessage(rs.getString("event_message"));
        event.setEventLocation(rs.getString("event_location"));
        event.setEventTime(rs.getTimestamp("event_time"));
        event.setCreatedAt(rs.getTimestamp("created_at"));
        return event;
    }
}

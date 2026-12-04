package vn.edu.hcmuaf.fit.project.dao.profile;

import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.profile.UserAddress;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserAddressDao {

        private static final String SELECT_BY_USER = "SELECT id, user_id, receiver_name, phone_number, province, " +
            "district, ward, street_address, is_default, created_at, updated_at " +
            "FROM user_addresses WHERE user_id = ? ORDER BY is_default DESC, updated_at DESC";

        private static final String SELECT_ONE_SQL = "SELECT id, user_id, receiver_name, phone_number, province, " +
            "district, ward, street_address, is_default, created_at, updated_at " +
            "FROM user_addresses WHERE id = ? AND user_id = ? LIMIT 1";

        private static final String INSERT_SQL = "INSERT INTO user_addresses " +
            "(user_id, receiver_name, phone_number, province, district, ward, street_address, is_default) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        private static final String UPDATE_SQL = "UPDATE user_addresses SET receiver_name = ?, phone_number = ?, " +
            "province = ?, district = ?, ward = ?, street_address = ?, is_default = ? " +
            "WHERE id = ? AND user_id = ?";

    private static final String CLEAR_DEFAULT_SQL = "UPDATE user_addresses SET is_default = FALSE WHERE user_id = ?";
    private static final String FORCE_DEFAULT_SQL = "UPDATE user_addresses SET is_default = TRUE WHERE id = ? AND user_id = ?";

    public List<UserAddress> findByUserId(int userId) {
        List<UserAddress> addresses = new ArrayList<>();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_USER)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    UserAddress address = new UserAddress();
                    address.setId(rs.getInt("id"));
                    address.setUserId(rs.getInt("user_id"));
                    address.setReceiverName(rs.getString("receiver_name"));
                    address.setPhoneNumber(rs.getString("phone_number"));
                    address.setProvince(rs.getString("province"));
                    address.setDistrict(rs.getString("district"));
                    address.setWard(rs.getString("ward"));
                    address.setStreetAddress(rs.getString("street_address"));
                    address.setDefaultAddress(rs.getBoolean("is_default"));
                    address.setCreatedAt(rs.getTimestamp("created_at"));
                    address.setUpdatedAt(rs.getTimestamp("updated_at"));
                    addresses.add(address);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return addresses;
    }

    public UserAddress findByIdAndUser(int id, int userId) {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ONE_SQL)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserAddress address = new UserAddress();
                    address.setId(rs.getInt("id"));
                    address.setUserId(rs.getInt("user_id"));
                    address.setReceiverName(rs.getString("receiver_name"));
                    address.setPhoneNumber(rs.getString("phone_number"));
                    address.setProvince(rs.getString("province"));
                    address.setDistrict(rs.getString("district"));
                    address.setWard(rs.getString("ward"));
                    address.setStreetAddress(rs.getString("street_address"));
                    address.setDefaultAddress(rs.getBoolean("is_default"));
                    address.setCreatedAt(rs.getTimestamp("created_at"));
                    address.setUpdatedAt(rs.getTimestamp("updated_at"));
                    return address;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(UserAddress address) {
        return insert(address, false);
    }

    public boolean insert(UserAddress address, boolean resetDefault) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);

            if (resetDefault) {
                try (PreparedStatement ps = conn.prepareStatement(CLEAR_DEFAULT_SQL)) {
                    ps.setInt(1, address.getUserId());
                    ps.executeUpdate();
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
                ps.setInt(1, address.getUserId());
                ps.setString(2, address.getReceiverName());
                ps.setString(3, address.getPhoneNumber());
                ps.setString(4, address.getProvince());
                ps.setString(5, address.getDistrict());
                ps.setString(6, address.getWard());
                ps.setString(7, address.getStreetAddress());
                ps.setBoolean(8, address.isDefaultAddress());
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    public boolean update(UserAddress address, boolean resetDefault) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);

            if (resetDefault) {
                try (PreparedStatement ps = conn.prepareStatement(CLEAR_DEFAULT_SQL)) {
                    ps.setInt(1, address.getUserId());
                    ps.executeUpdate();
                }
            }

            int affected;
            try (PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
                ps.setString(1, address.getReceiverName());
                ps.setString(2, address.getPhoneNumber());
                ps.setString(3, address.getProvince());
                ps.setString(4, address.getDistrict());
                ps.setString(5, address.getWard());
                ps.setString(6, address.getStreetAddress());
                ps.setBoolean(7, address.isDefaultAddress());
                ps.setInt(8, address.getId());
                ps.setInt(9, address.getUserId());
                affected = ps.executeUpdate();
            }

            if (affected == 0) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    public boolean setDefaultAddress(int userId, int addressId) {
        Connection conn = null;
        try {
            conn = DBConnect.getConnection();
            if (conn == null) {
                return false;
            }
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(CLEAR_DEFAULT_SQL)) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }

            int affected;
            try (PreparedStatement ps = conn.prepareStatement(FORCE_DEFAULT_SQL)) {
                ps.setInt(1, addressId);
                ps.setInt(2, userId);
                affected = ps.executeUpdate();
            }

            if (affected == 0) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    public void clearDefault(int userId) {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(CLEAR_DEFAULT_SQL)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

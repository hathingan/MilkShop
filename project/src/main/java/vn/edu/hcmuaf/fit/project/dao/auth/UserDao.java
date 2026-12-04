package vn.edu.hcmuaf.fit.project.dao.auth;

import org.mindrot.jbcrypt.BCrypt;
import vn.edu.hcmuaf.fit.project.dao.db.DBConnect;
import vn.edu.hcmuaf.fit.project.model.auth.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class UserDao {


    // câp nhật quyền role cho người dùng
    public boolean updateRole(int userId, String newRole) {
        String query = "UPDATE users SET role = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pre = conn.prepareStatement(query)) {

            pre.setString(1, newRole != null ? newRole.trim().toLowerCase() : "staff");
            pre.setInt(2, userId);

            return pre.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    // lấy tất cả user theo role
    public List<User> getUserByRole(String groupRole) {
        List<User> list = new ArrayList<>();

        String query = "";
        if("management".equalsIgnoreCase(groupRole)){
            query = "SELECT * FROM users WHERE LOWER(role) IN ('admin', 'staff') ORDER BY id DESC";
        }else{
            query = "SELECT * FROM users WHERE LOWER(role) = 'customer' ORDER BY id DESC";
        }

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setFull_name(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setGender(rs.getString("gender"));
                user.setPhone(rs.getString("phone"));
                user.setAddress(rs.getString("address"));
                user.setRole(rs.getString("role"));
                user.setCreated_at(rs.getTimestamp("created_at"));
                user.setAccount_locked(rs.getInt("account_locked"));
                user.setLock_time(rs.getTimestamp("lock_time"));

                list.add(user);
                System.out.println("ADD SUCCESS: " + user.getId());
            }
            } catch(Exception e){
                e.printStackTrace();

        }
        return list;

    }
        //lọc người dùng theo từ khóa
    public List<User> searchUsersByGroup(String keyword, String groupRole, String statusFilter) {

        List<User> result = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM users WHERE 1=1 ");

      // phaan loại xem là customer hay là admin+staff
        if ("management".equalsIgnoreCase(groupRole)) {
            query.append(" AND LOWER(role) IN ('admin', 'staff') ");
        } else if ("customer".equalsIgnoreCase(groupRole)) {
            query.append(" AND LOWER(role) = 'customer' ");
        }

        //lọc theo tên, email, số điện thoại
        if (keyword != null && !keyword.trim().isEmpty()) {
            query.append(" AND (LOWER(full_name) LIKE ? OR LOWER(email) LIKE ? OR phone LIKE ?) ");
        }

        //lọc theo trạng thái tài khoản khóa hoặc không
        if (statusFilter != null && !statusFilter.trim().isEmpty()) {
            query.append(" AND account_locked = ? ");
        }

        query.append(" ORDER BY id DESC ");

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pre = conn.prepareStatement(query.toString())) {

            int paramIndex = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String matchKeyword = "%" + keyword.trim().toLowerCase() + "%";
                pre.setString(paramIndex++, matchKeyword);
                pre.setString(paramIndex++, matchKeyword);
                pre.setString(paramIndex++, matchKeyword);
            }

            if (statusFilter != null && !statusFilter.trim().isEmpty()) {
                int lockedValue = "active".equalsIgnoreCase(statusFilter) ? 0 : 1;
                pre.setInt(paramIndex++, lockedValue);
            }

            try (ResultSet rs = pre.executeQuery()) {
                while (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setFull_name(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setGender(rs.getString("gender"));
                    user.setPassword_hash(rs.getString("password_hash"));
                    user.setPhone(rs.getString("phone"));
                    user.setAddress(rs.getString("address"));
                    user.setRole(rs.getString("role"));
                    user.setCreated_at(rs.getTimestamp("created_at"));
                    user.setAccount_locked(rs.getInt("account_locked"));
                    user.setLock_time(rs.getTimestamp("lock_time"));

                    try {
                        user.setCount_failed(rs.getInt("count_failed"));
                    } catch (SQLException ignored) {}

                    result.add(user);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
        //khóa hoặc mở tài khoản
    public boolean toggleLockUser(int userId, int status){
        String query = "UPDATE users SET account_locked = ? WHERE id = ?";
        try(Connection conn = DBConnect.getConnection();
            PreparedStatement pre = conn.prepareStatement(query)){
            pre.setInt(1, status);
            pre.setInt(2, userId);

            int row = pre.executeUpdate();
            return row > 0;


        }catch(Exception e){
            e.printStackTrace();
        }
        return false;
    }

    //kiểm tra user đã tồn taij chưa
    public boolean isExist(String email) {

        String query = "SELECT 1 FROM users WHERE email =  ? LIMIT 1";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);

            pre.setString(1, email);
            ResultSet res = pre.executeQuery();
            return res.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // mã hóa mật khẩu
    public String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // đămg kí tài khoản
    public boolean register(String userName, String email, String password, String phone, String address, String role) {

        if (isExist(email)) {
            return false;
        }
        String query = "INSERT INTO users (full_name, email, password_hash, phone, address, role, account_locked, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, 0, NOW())";

        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);

            String hashedPass = hashPassword(password);
            pre.setString(1, userName);
            pre.setString(2, email);
            pre.setString(3, hashedPass);

            //sdt trống
            if (phone == null || phone.trim().isEmpty()) {
                pre.setNull(4, java.sql.Types.VARCHAR);
            } else {
                pre.setString(4, phone.trim());
            }

            //address chưa có
            if (address == null || address.trim().isEmpty()) {
                pre.setString(5, "Chưa cập nhật");
            } else {
                pre.setString(5, address.trim());
            }
            pre.setString(6, role != null ? role.trim().toLowerCase() : "customer");
            int rows = pre.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    //tìm user theo email
    public User findByEmail(String email) {
        String query = "SELECT * FROM users WHERE email = ?  LIMIT 1";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);
            pre.setString(1, email);
            ResultSet res = pre.executeQuery();
            if (res.next()) {
                User user = new User(
                        res.getInt("id"),
                        res.getString("full_name"),
                        res.getString("email"),
                        res.getString("gender"),
                        res.getString("password_hash"),
                        res.getString("phone"),
                        res.getString("address"),
                        res.getString("role"),
                        res.getTimestamp("created_at")
                );
                user.setCount_failed(res.getInt("count_failed"));
                user.setLock_time(res.getTimestamp("lock_time"));
                user.setAccount_locked(res.getInt("account_locked"));

                return user;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // tìm user theo tên và email
    public User findUserByNameAndEmail(String username, String email) {
        String query = "SELECT * FROM users WHERE full_name = ? AND email = ? LIMIT 1";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);
            pre.setString(1, username);
            pre.setString(2, email);

            ResultSet res = pre.executeQuery();
            if (res.next()) {
                return new User(
                        res.getInt("id"),
                        res.getString("full_name"),
                        res.getString("email"),
                        res.getString("gender"),
                        res.getString("password_hash"),
                        res.getString("phone"),
                        res.getString("address"),
                        res.getString("role"),
                        res.getTimestamp("created_at")
                );
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
        return null;
    }

    // thêm user từ Google
    public boolean insertGoogleUser(User user) {
        String query = "INSERT INTO users (full_name, email, gender, password_hash, phone, address, role) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement pre = conn.prepareStatement(query)) {

            pre.setString(1, user.getFull_name());
            pre.setString(2, user.getEmail());
            pre.setString(3, user.getGender());
            pre.setString(4, user.getPassword_hash());
            pre.setString(5, user.getPhone());
            pre.setString(6, user.getAddress());
            pre.setString(7, user.getRole());

            return pre.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;

    }

    public User findById(int id) {
        String query = "SELECT * FROM users WHERE id = ? LIMIT 1";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);
            pre.setInt(1, id);
            ResultSet res = pre.executeQuery();
            if (res.next()) {
                return new User(
                        res.getInt("id"),
                        res.getString("full_name"),
                        res.getString("email"),
                        res.getString("gender"),
                        res.getString("password_hash"),
                        res.getString("phone"),
                        res.getString("address"),
                        res.getString("role"),
                        res.getTimestamp("created_at")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updatePhoneAndAddress(int userId, String phone, String address) {
        if (userId <= 0) return false;
        String query = "UPDATE users SET phone = ?, address = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);
            pre.setString(1, phone);
            pre.setString(2, address);
            pre.setInt(3, userId);
            return pre.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // cập nhật mật khẩu mới theo email
    public boolean updatePasswordByEmail(String email, String newPassword) {
        String query = "UPDATE users SET password_hash = ? WHERE email = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);

            String newHashPassword = hashPassword(newPassword);

            pre.setString(1, newHashPassword);
            pre.setString(2, email);

            return pre.executeUpdate() > 0;


        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;

    }

    // lưu reset token
    public boolean saveResetToken(String email, String token) {
        String query = "UPDATE users SET token = ?, reset_token_expiry = DATE_ADD(NOW(), INTERVAL 15 MINUTE) WHERE email = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);
            pre.setString(1, token);
            pre.setString(2, email);

            return pre.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // tìm user qua reset token để biết user nào đang hoạt động
    public User findByResetToken(String token) {
        String query = "SELECT * FROM users WHERE token = ? AND reset_token_expiry > NOW()";

        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);

            pre.setString(1, token);
            ResultSet res = pre.executeQuery();
            if (res.next()) {
                return new User(
                        res.getInt("id"),
                        res.getString("full_name"),
                        res.getString("email"),
                        res.getString("gender"),
                        res.getString("password_hash"),
                        res.getString("phone"),
                        res.getString("address"),
                        res.getString("role"),
                        res.getTimestamp("created_at")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }


        return null;
    }


    // đăng nhập
    public User login(String email, String password) {
        User user = findByEmail(email);
        if (user == null) {
            return null;
        }
        if (password == null || user.getPassword_hash() == null) {
            return null;
        }

        if (BCrypt.checkpw(password, user.getPassword_hash())) {
            return user;
        }
        return null;
    }

    // đinhj dạng email
    public boolean isValidEmail(String email) {
        String emailRegex = "^(?=.{1,254}$)(?=.{1,64}@)[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email != null && email.matches(emailRegex);
    }


    public boolean updatePasswordByToken(String token, String password) {
        String query = "UPDATE users SET password_hash = ?, token = NULL, reset_token_expiry = NULL WHERE token = ?";

        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);

            // hash password
            String hashedPassword = hashPassword(password);

            pre.setString(1, hashedPassword);
            pre.setString(2, token);

            return pre.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // tăng số lần đăng nhập sai
    public void increaseCountFailed(int id) {

        String query = "UPDATE users SET count_failed = count_failed +1 WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);
            pre.setInt(1, id);
            pre.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //reset lại khi login thành ccong
    public void resetCountFailed(int id) {
        String query = "UPDATE users SET count_failed = 0, lock_time = NULL WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {

            PreparedStatement pre = conn.prepareStatement(query);
            pre.setInt(1, id);
            pre.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();


        }
    }

    // khóa tài khoản
    public void lockUser(int id) {
        String query = "UPDATE users SET lock_time = ? WHERE id = ?";
        try (Connection conn = DBConnect.getConnection()) {
            PreparedStatement pre = conn.prepareStatement(query);

            Timestamp lockUntil = new Timestamp(System.currentTimeMillis() + 5 * 60 * 1000);

            pre.setTimestamp(1, lockUntil);
            pre.setInt(2, id);
            pre.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //cập nhật thông tin người dùng
    public boolean updateProfile(int id, String fullName, String email, String gender, String phone, String address) {
        String sql = "UPDATE users SET full_name=?, email=?, gender=?, phone = ?, address = ?WHERE id=?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, gender);
            ps.setString(4, phone);
            ps.setString(5, address != null ? address.trim() : "Chưa cập nhật");
            ps.setInt(6, id);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}



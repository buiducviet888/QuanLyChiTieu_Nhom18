package DAO;

import model.User;
import util.JDBCUtil;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class UserDAO {

    public User checkLogin(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) {
                return null;
            }

            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, username);

                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }

                    User user = mapUser(rs);

                    if (user.getRole() != null && user.getRole().equalsIgnoreCase("Banned")) {
                        return user;
                    }

                    String storedPassword = user.getPassword();
                    if (!PasswordUtil.verifyPassword(password, storedPassword)) {
                        return null;
                    }

                    if (!PasswordUtil.isHashed(storedPassword)) {
                        String upgradedHash = PasswordUtil.hashPassword(password);
                        updatePasswordHash(user.getUserId(), upgradedHash);
                        user.setPassword(upgradedHash);
                    }

                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Loi truy van dang nhap: " + e.getMessage());
        }

        return null;
    }

    public ArrayList<User> selectAll() {
        ArrayList<User> ketQua = new ArrayList<>();
        String sql = "SELECT * FROM users";

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) {
                return ketQua;
            }

            try (PreparedStatement st = con.prepareStatement(sql);
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    ketQua.add(mapUser(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Loi lay danh sach user: " + e.getMessage());
            e.printStackTrace();
        }

        return ketQua;
    }

    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) {
                return false;
            }

            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, username);

                try (ResultSet rs = st.executeQuery()) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Loi kiem tra username: " + e.getMessage());
        }

        return false;
    }

    public boolean register(String username, String password) {
        return register(username, password, null, null, null);
    }

    public boolean register(String username, String password, String email, String phone, String hoTen) {
        String sql = "INSERT INTO users (username, password, email, phone, ho_ten, created_at, role) VALUES (?, ?, ?, ?, ?, GETDATE(), N'User')";
        String hashedPassword = PasswordUtil.hashPassword(password);

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) {
                return false;
            }

            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, username);
                st.setString(2, hashedPassword);
                st.setString(3, email);
                st.setString(4, phone);
                st.setString(5, hoTen);
                return st.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Loi dang ky tai khoan: " + e.getMessage());
        }

        return false;
    }

    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) {
                return null;
            }

            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setInt(1, userId);
                try (ResultSet rs = st.executeQuery()) {
                    if (rs.next()) {
                        return mapUser(rs);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Loi lay user theo id: " + e.getMessage());
        }

        return null;
    }

    public boolean updateProfile(int userId, String hoTen, String email, String phone) {
        String sql = "UPDATE users SET ho_ten = ?, email = ?, phone = ? WHERE user_id = ?";

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) {
                return false;
            }

            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, hoTen);
                st.setString(2, email);
                st.setString(3, phone);
                st.setInt(4, userId);
                return st.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Loi whimsical profile: " + e.getMessage());
        }

        return false;
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        String sql = "SELECT password FROM users WHERE user_id = ?";

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) {
                return false;
            }

            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setInt(1, userId);

                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }

                    String storedPassword = rs.getString("password");
                    if (!PasswordUtil.verifyPassword(oldPassword, storedPassword)) {
                        return false;
                    }

                    return updatePasswordHash(userId, PasswordUtil.hashPassword(newPassword));
                }
            }
        } catch (SQLException e) {
            System.err.println("Loi doi mat khau: " + e.getMessage());
        }

        return false;
    }

    public boolean adminUpdateUserFull(int userId, String hoTen, String email, String phone, String password) {
        String sql;
        boolean hasNewPassword = (password != null && !password.trim().isEmpty());

        if (hasNewPassword) {
            sql = "UPDATE users SET ho_ten = ?, email = ?, phone = ?, password = ? WHERE user_id = ?";
        } else {
            sql = "UPDATE users SET ho_ten = ?, email = ?, phone = ? WHERE user_id = ?";
        }

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, hoTen);
                st.setString(2, email);
                st.setString(3, phone);

                if (hasNewPassword) {
                    String hashedPassword = PasswordUtil.hashPassword(password.trim());
                    st.setString(4, hashedPassword);
                    st.setInt(5, userId);
                } else {
                    st.setInt(4, userId);
                }

                return st.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Loi Admin cap nhat toan dien user: " + e.getMessage());
            return false;
        }
    }

    private boolean updatePasswordHash(int userId, String hashedPassword) {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) {
                return false;
            }

            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, hashedPassword);
                st.setInt(2, userId);
                return st.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Loi cap nhat mat khau da ma hoa: " + e.getMessage());
        }

        return false;
    }

    public boolean toggleUserStatus(int userId, String status) {
        String sql = "UPDATE users SET role = ? WHERE user_id = ?";
        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setNString(1, status);
                st.setInt(2, userId);
                return st.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Loi thay doi trang thai user tu Admin: " + e.getMessage());
            return false;
        }
    }

    public boolean adminResetPassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE user_id = ?";
        String hashedPassword = PasswordUtil.hashPassword(newPassword);
        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, hashedPassword);
                st.setInt(2, userId);
                return st.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Loi reset mat khau tu Admin: " + e.getMessage());
            return false;
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        String roleVal = "User";
        try {
            roleVal = rs.getString("role");
            if (roleVal == null || roleVal.trim().isEmpty()) {
                roleVal = "User";
            }
        } catch (Exception ignored) {
        }

        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("ho_ten"),
                rs.getTimestamp("created_at"),
                roleVal
        );
    }
}
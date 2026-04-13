package DAO;

import model.User;
import util.JDBCUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class UserDAO {

    public User checkLogin(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) {
                return null;
            }

            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, username);
                st.setString(2, password);

                try (ResultSet rs = st.executeQuery()) {
                    if (rs.next()) {
                        return mapUser(rs);
                    }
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
        String sql = "INSERT INTO users (username, password, email, phone, ho_ten, created_at) VALUES (?, ?, ?, ?, ?, GETDATE())";

        try (Connection con = JDBCUtil.getConnection()) {
            if (con == null) {
                return false;
            }

            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, username);
                st.setString(2, password);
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

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("ho_ten"),
                rs.getTimestamp("created_at")
        );
    }
}

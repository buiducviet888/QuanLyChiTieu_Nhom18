package DAO;

import model.User;
import util.JDBCUtil;
import java.sql.*;
import java.util.ArrayList;

public class UserDAO {

    public User checkLogin(String username, String password) {
        User user = null;
        Connection con = null;
        try {
            con = JDBCUtil.getConnection();
            // Truy vấn lấy toàn bộ thông tin người dùng dựa trên username và password
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

            PreparedStatement st = con.prepareStatement(sql);
            st.setString(1, username);
            st.setString(2, password);

            ResultSet rs = st.executeQuery();

            if (rs.next()) {
                // Khởi tạo đối tượng User với ĐẦY ĐỦ 7 tham số để khớp với model
                user = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("ho_ten"), // Thêm họ tên từ SQL
                        rs.getTimestamp("created_at")
                );
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi truy vấn Đăng nhập: " + e.getMessage());
        } finally {
            JDBCUtil.closeConnection(con);
        }
        return user;
    }

    // 2. Lấy danh sách tất cả người dùng
    public ArrayList<User> selectAll() {
        ArrayList<User> ketQua = new ArrayList<User>();
        Connection con = null;
        try {
            con = JDBCUtil.getConnection();
            String sql = "SELECT * FROM users";
            PreparedStatement st = con.prepareStatement(sql);
            ResultSet rs = st.executeQuery();

            while (rs.next()) {
                // Khởi tạo User với đầy đủ tham số để không bị lỗi Constructor
                User u = new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("ho_ten"), // Bổ sung để khớp model mới
                        rs.getTimestamp("created_at")
                );
                ketQua.add(u);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi lấy danh sách User: " + e.getMessage());
            e.printStackTrace();
        } finally {
            JDBCUtil.closeConnection(con);
        }
        return ketQua;
    }
}
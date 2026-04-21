package DAO;

import util.JDBCUtil;
import util.UserSession;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {
    public List<Object[]> getExpenseSummary(LocalDate fromDate, LocalDate toDate) {
        List<Object[]> rows = new ArrayList<>();
        int userId = UserSession.currentUser != null ? UserSession.currentUser.getUserId() : -1;
        if (userId <= 0) {
            return rows;
        }

        double totalExpense = getTotalExpense(fromDate, toDate);
        String sql = "SELECT d.ten_danhmuc, SUM(g.so_tien) AS tong_tien " +
                "FROM giao_dich g " +
                "JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE g.user_id = ? AND d.loai_danhmuc = N'Chi' AND g.ngay_qd BETWEEN ? AND ? " +
                "GROUP BY d.ten_danhmuc ORDER BY tong_tien DESC";

        try (Connection con = JDBCUtil.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, userId);
            st.setDate(2, Date.valueOf(fromDate));
            st.setDate(3, Date.valueOf(toDate));

            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    double amount = rs.getDouble("tong_tien");
                    double percent = totalExpense > 0 ? (amount * 100.0 / totalExpense) : 0;
                    rows.add(new Object[]{rs.getString("ten_danhmuc"), amount, percent});
                }
            }
        } catch (SQLException e) {
            System.err.println("Loi lay bao cao chi tieu: " + e.getMessage());
        }

        return rows;
    }

    public double getTotalExpense(LocalDate fromDate, LocalDate toDate) {
        int userId = UserSession.currentUser != null ? UserSession.currentUser.getUserId() : -1;
        if (userId <= 0) {
            return 0;
        }

        String sql = "SELECT SUM(g.so_tien) " +
                "FROM giao_dich g " +
                "JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE g.user_id = ? AND d.loai_danhmuc = N'Chi' AND g.ngay_qd BETWEEN ? AND ?";

        try (Connection con = JDBCUtil.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, userId);
            st.setDate(2, Date.valueOf(fromDate));
            st.setDate(3, Date.valueOf(toDate));

            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Loi tinh tong chi tieu: " + e.getMessage());
        }

        return 0;
    }
}

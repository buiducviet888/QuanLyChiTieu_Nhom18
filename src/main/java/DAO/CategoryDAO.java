package DAO;

import model.Category;
import util.JDBCUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT id_danhmuc, ten_danhmuc, loai_danhmuc, icon FROM danh_muc ORDER BY loai_danhmuc DESC, ten_danhmuc ASC";

        try (Connection con = JDBCUtil.getConnection();
             PreparedStatement st = con.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                categories.add(new Category(
                        rs.getInt("id_danhmuc"),
                        rs.getString("ten_danhmuc"),
                        rs.getString("loai_danhmuc"),
                        rs.getString("icon")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Loi lay danh sach danh muc: " + e.getMessage());
        }

        return categories;
    }

    public boolean insertCategory(String name, String type, String icon) {
        String sql = "INSERT INTO danh_muc (ten_danhmuc, loai_danhmuc, icon) VALUES (?, ?, ?)";

        try (Connection con = JDBCUtil.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setNString(1, name);
            st.setNString(2, type);
            st.setNString(3, icon);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Loi them danh muc: " + e.getMessage());
            return false;
        }
    }

    public boolean updateCategory(int id, String name, String type, String icon) {
        String sql = "UPDATE danh_muc SET ten_danhmuc = ?, loai_danhmuc = ?, icon = ? WHERE id_danhmuc = ?";

        try (Connection con = JDBCUtil.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setNString(1, name);
            st.setNString(2, type);
            st.setNString(3, icon);
            st.setInt(4, id);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Loi cap nhat danh muc: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteCategory(int id) {
        String sql = "DELETE FROM danh_muc WHERE id_danhmuc = ?";

        try (Connection con = JDBCUtil.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            return st.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Loi xoa danh muc: " + e.getMessage());
            return false;
        }
    }

    public boolean isNameExists(String name, Integer excludeId) {
        String sql = "SELECT COUNT(*) FROM danh_muc WHERE ten_danhmuc = ?" +
                (excludeId != null ? " AND id_danhmuc <> ?" : "");

        try (Connection con = JDBCUtil.getConnection();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setNString(1, name);
            if (excludeId != null) {
                st.setInt(2, excludeId);
            }

            try (ResultSet rs = st.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Loi kiem tra ten danh muc: " + e.getMessage());
            return false;
        }
    }

    public boolean isCategoryInUse(int id) {
        String[] queries = {
                "SELECT COUNT(*) FROM giao_dich WHERE id_danhmuc = ?",
                "SELECT COUNT(*) FROM han_muc_chi_tiet WHERE id_danhmuc = ?"
        };

        try (Connection con = JDBCUtil.getConnection()) {
            for (String sql : queries) {
                try (PreparedStatement st = con.prepareStatement(sql)) {
                    st.setInt(1, id);
                    try (ResultSet rs = st.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            return true;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Loi kiem tra danh muc dang duoc su dung: " + e.getMessage());
        }

        return false;
    }
}

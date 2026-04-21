package util;

import model.Category;
import model.User;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class BackupRestoreUtil {
    private BackupRestoreUtil() {
    }

    public static void backupCurrentUser(Path path) throws IOException, SQLException {
        User user = UserSession.currentUser;
        if (user == null) {
            throw new IllegalStateException("Chua co user dang dang nhap");
        }

        StringBuilder sql = new StringBuilder();
        sql.append("-- BACKUP FOR USER ").append(user.getUserId()).append(System.lineSeparator());
        sql.append("SET IDENTITY_INSERT danh_muc ON;").append(System.lineSeparator());

        List<Integer> categoryIds = getReferencedCategoryIds(user.getUserId());
        for (Category category : getCategoriesByIds(categoryIds)) {
            sql.append("IF NOT EXISTS (SELECT 1 FROM danh_muc WHERE id_danhmuc = ").append(category.getId()).append(") ")
                    .append("INSERT INTO danh_muc (id_danhmuc, ten_danhmuc, loai_danhmuc, icon) VALUES (")
                    .append(category.getId()).append(", ")
                    .append(toSqlNString(category.getName())).append(", ")
                    .append(toSqlNString(category.getType())).append(", ")
                    .append(toSqlNString(category.getIcon())).append(");")
                    .append(System.lineSeparator());
        }
        sql.append("SET IDENTITY_INSERT danh_muc OFF;").append(System.lineSeparator());
        sql.append("DELETE FROM lich_su_muc_tieu WHERE id_muctieu IN (SELECT id_muctieu FROM muc_tieu WHERE user_id = ").append(user.getUserId()).append(");").append(System.lineSeparator());
        sql.append("DELETE FROM muc_tieu WHERE user_id = ").append(user.getUserId()).append(";").append(System.lineSeparator());
        sql.append("DELETE FROM han_muc_chi_tiet WHERE user_id = ").append(user.getUserId()).append(";").append(System.lineSeparator());
        sql.append("DELETE FROM giao_dich WHERE user_id = ").append(user.getUserId()).append(";").append(System.lineSeparator());
        sql.append("UPDATE users SET username = ").append(toSqlNString(user.getUsername()))
                .append(", password = ").append(toSqlNString(user.getPassword()))
                .append(", email = ").append(toSqlNString(user.getEmail()))
                .append(", phone = ").append(toSqlNString(user.getPhone()))
                .append(", ho_ten = ").append(toSqlNString(user.getHo_ten()))
                .append(", created_at = ").append(toSqlDateTime(user.getCreated_at() != null ? user.getCreated_at().toString() : null))
                .append(" WHERE user_id = ").append(user.getUserId()).append(";").append(System.lineSeparator());

        backupTable(sql, "giao_dich", user.getUserId(),
                "id_giaodich, user_id, id_danhmuc, so_tien, ngay_qd, ghi_chu, phuong_thuc_tt",
                "SELECT id_giaodich, user_id, id_danhmuc, so_tien, ngay_qd, ghi_chu, phuong_thuc_tt FROM giao_dich WHERE user_id = ? ORDER BY id_giaodich",
                true);
        backupTable(sql, "han_muc_chi_tiet", user.getUserId(),
                "id_hanmuc, user_id, id_danhmuc, so_tien_hanmuc, thang, nam",
                "SELECT id_hanmuc, user_id, id_danhmuc, so_tien_hanmuc, thang, nam FROM han_muc_chi_tiet WHERE user_id = ? ORDER BY id_hanmuc",
                true);
        backupTable(sql, "muc_tieu", user.getUserId(),
                "id_muctieu, user_id, ten_muctieu, so_tien_muctieu, so_tien_tich_luy, icon, trang_thai",
                "SELECT id_muctieu, user_id, ten_muctieu, so_tien_muctieu, so_tien_tich_luy, icon, trang_thai FROM muc_tieu WHERE user_id = ? ORDER BY id_muctieu",
                true);
        backupLichSuMucTieu(sql, user.getUserId());
        Files.writeString(path, sql.toString(), StandardCharsets.UTF_8);
    }

    public static void restoreCurrentUser(Path path) throws IOException, SQLException {
        String content = Files.readString(path, StandardCharsets.UTF_8);
        String cleanedContent = content.replaceAll("(?m)^\\s*--.*$", "");
        String[] statements = cleanedContent.split(";\\s*(\\r?\\n|$)");

        try (Connection con = JDBCUtil.getConnection();
             Statement st = con.createStatement()) {
            for (String raw : statements) {
                String sql = raw.trim();
                if (sql.isEmpty() || sql.startsWith("--")) {
                    continue;
                }
                st.execute(sql);
            }
        }
    }

    private static void backupTable(StringBuilder sql, String tableName, int userId, String columns, String selectSql, boolean identity) throws SQLException {
        if (identity) {
            sql.append("SET IDENTITY_INSERT ").append(tableName).append(" ON;").append(System.lineSeparator());
        }

        try (Connection con = JDBCUtil.getConnection();
             PreparedStatement st = con.prepareStatement(selectSql)) {
            st.setInt(1, userId);
            try (ResultSet rs = st.executeQuery()) {
                int columnCount = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    sql.append("INSERT INTO ").append(tableName).append(" (").append(columns).append(") VALUES (");
                    for (int i = 1; i <= columnCount; i++) {
                        if (i > 1) {
                            sql.append(", ");
                        }
                        sql.append(toSqlValue(rs.getObject(i)));
                    }
                    sql.append(");").append(System.lineSeparator());
                }
            }
        }

        if (identity) {
            sql.append("SET IDENTITY_INSERT ").append(tableName).append(" OFF;").append(System.lineSeparator());
        }
    }

    private static void backupLichSuMucTieu(StringBuilder sql, int userId) throws SQLException {
        String selectSql = "SELECT ls.id_lichsu, ls.id_muctieu, ls.so_tien_thay_doi, ls.ngay_thuc_hien, ls.ghi_chu " +
                "FROM lich_su_muc_tieu ls JOIN muc_tieu mt ON ls.id_muctieu = mt.id_muctieu " +
                "WHERE mt.user_id = ? ORDER BY ls.id_lichsu";

        sql.append("SET IDENTITY_INSERT lich_su_muc_tieu ON;").append(System.lineSeparator());
        try (Connection con = JDBCUtil.getConnection();
             PreparedStatement st = con.prepareStatement(selectSql)) {
            st.setInt(1, userId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    sql.append("INSERT INTO lich_su_muc_tieu (id_lichsu, id_muctieu, so_tien_thay_doi, ngay_thuc_hien, ghi_chu) VALUES (")
                            .append(rs.getInt(1)).append(", ")
                            .append(rs.getInt(2)).append(", ")
                            .append(rs.getDouble(3)).append(", ")
                            .append(toSqlDateTime(rs.getTimestamp(4) != null ? rs.getTimestamp(4).toString() : null)).append(", ")
                            .append(toSqlNString(rs.getString(5))).append(");")
                            .append(System.lineSeparator());
                }
            }
        }
        sql.append("SET IDENTITY_INSERT lich_su_muc_tieu OFF;").append(System.lineSeparator());
    }

    private static List<Integer> getReferencedCategoryIds(int userId) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        String[] queries = {
                "SELECT DISTINCT id_danhmuc FROM giao_dich WHERE user_id = ?",
                "SELECT DISTINCT id_danhmuc FROM han_muc_chi_tiet WHERE user_id = ?"
        };

        try (Connection con = JDBCUtil.getConnection()) {
            for (String query : queries) {
                try (PreparedStatement st = con.prepareStatement(query)) {
                    st.setInt(1, userId);
                    try (ResultSet rs = st.executeQuery()) {
                        while (rs.next()) {
                            int id = rs.getInt(1);
                            if (!ids.contains(id)) {
                                ids.add(id);
                            }
                        }
                    }
                }
            }
        }

        return ids;
    }

    private static List<Category> getCategoriesByIds(List<Integer> ids) throws SQLException {
        List<Category> categories = new ArrayList<>();
        if (ids.isEmpty()) {
            return categories;
        }

        StringBuilder sql = new StringBuilder("SELECT id_danhmuc, ten_danhmuc, loai_danhmuc, icon FROM danh_muc WHERE id_danhmuc IN (");
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append("?");
        }
        sql.append(")");

        try (Connection con = JDBCUtil.getConnection();
             PreparedStatement st = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < ids.size(); i++) {
                st.setInt(i + 1, ids.get(i));
            }
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    categories.add(new Category(
                            rs.getInt("id_danhmuc"),
                            rs.getString("ten_danhmuc"),
                            rs.getString("loai_danhmuc"),
                            rs.getString("icon")
                    ));
                }
            }
        }

        return categories;
    }

    private static String toSqlValue(Object value) {
        if (value == null) {
            return "NULL";
        }
        if (value instanceof Number) {
            return value.toString();
        }
        if (value instanceof java.sql.Date) {
            return "CAST(N'" + value + "' AS date)";
        }
        if (value instanceof java.sql.Timestamp) {
            return toSqlDateTime(value.toString());
        }
        return toSqlNString(String.valueOf(value));
    }

    private static String toSqlNString(String value) {
        if (value == null) {
            return "NULL";
        }
        return "N'" + value.replace("'", "''") + "'";
    }

    private static String toSqlDateTime(String value) {
        if (value == null) {
            return "NULL";
        }
        return "CAST(N'" + value.replace("'", "''") + "' AS datetime)";
    }
}

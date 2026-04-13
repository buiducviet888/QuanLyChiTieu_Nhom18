package util;

import java.sql.Connection;
import java.sql.DriverManager;

public class JDBCUtil {
    public static Connection getConnection() {
        Connection c = null;
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
           String url = "jdbc:sqlserver://127.0.0.1;databaseName=QuanLyChiTieu_Nhom18;user=sa;password=123;encrypt=true;trustServerCertificate=true";

            c = DriverManager.getConnection(url);
        } catch (Exception e) {
            System.err.println("❌ Lỗi kết nối: " + e.getMessage());
        }
        return c;
    }

    public static void closeConnection(Connection c) {
        try {
            if (c != null && !c.isClosed()) c.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
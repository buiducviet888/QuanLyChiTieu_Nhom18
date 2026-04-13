package DAO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.JDBCUtil;
import util.UserSession;

public class GiaoDichDAO {
    private int getCurrentUserId() {
        return UserSession.currentUser != null ? UserSession.currentUser.getUserId() : -1;
    }

    public List<Object[]> getGiaoDichByDate(String ngay) {
        List<Object[]> list = new ArrayList<>();
        int userId = getCurrentUserId();
        if (userId <= 0) return list;

        String sql = "SELECT d.icon, d.ten_danhmuc, g.ghi_chu, g.so_tien, g.phuong_thuc_tt, g.id_giaodich " +
                "FROM giao_dich g JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE g.ngay_qd = ? AND g.user_id = ? ORDER BY g.id_giaodich DESC";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ngay);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                        rs.getString(1) + " " + rs.getString(2),
                        rs.getString(3),
                        rs.getDouble(4),
                        rs.getString(5),
                        rs.getInt(6)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    //  Lấy TOP giao dịch gần nhất ( bảng ở Trang Chủ)
    public List<Object[]> getTopRecentGiaoDich(int limit) {
        List<Object[]> list = new ArrayList<>();
        int userId = getCurrentUserId();
        if (userId <= 0) return list;

        String sql = "SELECT TOP " + limit + " g.id_giaodich, g.ghi_chu, g.so_tien, " +
                "d.loai_danhmuc, d.ten_danhmuc, g.ngay_qd " +
                "FROM giao_dich g " +
                "JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE g.user_id = ? " +
                "ORDER BY g.ngay_qd DESC, g.id_giaodich DESC";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("id_giaodich"),
                        rs.getString("ghi_chu").isEmpty() ? rs.getString("ten_danhmuc") : rs.getString("ghi_chu"),
                        rs.getDouble("so_tien"),
                        rs.getString("loai_danhmuc"),
                        rs.getString("ten_danhmuc"),
                        rs.getDate("ngay_qd").toString()
                });
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi DAO (Recent Transactions): " + e.getMessage());
        }
        return list;
    }

    //  Lấy hạn mức theo Tháng và Năm
    public List<Object[]> getDanhSachHanMuc(int thang, int nam) {
        List<Object[]> list = new ArrayList<>();
        int userId = getCurrentUserId();
        if (userId <= 0) return list;
        String sql = "SELECT d.ten_danhmuc, d.icon, " +
                "ISNULL((SELECT SUM(so_tien) FROM giao_dich WHERE id_danhmuc = d.id_danhmuc AND user_id = ? " +
                "AND MONTH(ngay_qd) = ? AND YEAR(ngay_qd) = ?), 0) as da_dung, " +
                "ISNULL(h.so_tien_hanmuc, 0) as han_muc " +
                "FROM danh_muc d " +
                "LEFT JOIN han_muc_chi_tiet h ON d.id_danhmuc = h.id_danhmuc AND h.user_id = ? " +
                "WHERE d.loai_danhmuc = N'Chi' " +
                "ORDER BY da_dung DESC";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, thang);
            ps.setInt(3, nam);
            ps.setInt(4, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double daDung = rs.getDouble("da_dung");
                double hanMuc = rs.getDouble("han_muc");

                if (hanMuc > 0 || daDung > 0) {
                    int phanTram = (hanMuc > 0) ? (int) ((daDung / hanMuc) * 100) : 0;
                    list.add(new Object[]{
                            rs.getString("ten_danhmuc"),
                            rs.getString("icon"),
                            daDung,
                            hanMuc,
                            phanTram
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("??? L???i DAO (H???n m???c): " + e.getMessage());
        }
        return list;
    }

    // CẬP NHẬT THÔNG TIN GIAO DỊCH
    public boolean updateGiaoDich(int idGD, int idDanhMuc, double soTien, String ghiChu, String hinhThuc) {
        int userId = getCurrentUserId();
        if (userId <= 0) return false;
        String sql = "UPDATE giao_dich SET id_danhmuc = ?, so_tien = ?, ghi_chu = ?, phuong_thuc_tt = ? WHERE id_giaodich = ? AND user_id = ?";
        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idDanhMuc);
            ps.setDouble(2, soTien);
            ps.setNString(3, ghiChu);
            ps.setNString(4, hinhThuc);
            ps.setInt(5, idGD);
            ps.setInt(6, userId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Lỗi Update Giao dịch: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    public boolean deleteGiaoDich(int id) {
        int userId = getCurrentUserId();
        if (userId <= 0) return false;
        String sql = "DELETE FROM giao_dich WHERE id_giaodich = ? AND user_id = ?";
        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    // TRUY VẤN DANH SÁCH LỊCH SỬ GIAO DỊCH CHI TIẾT PHÂN LOẠI THEO DANH MỤC
    public List<Object[]> getLichSuGiaoDichByDanhMuc(String tenDM, int thang, int nam) {
        List<Object[]> list = new ArrayList<>();
        int userId = getCurrentUserId();
        if (userId <= 0) return list;
        String sql = "SELECT g.ngay_qd, g.ghi_chu, g.so_tien, g.phuong_thuc_tt " +
                "FROM giao_dich g " +
                "JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE d.ten_danhmuc = ? " +
                "AND g.user_id = ? " +
                "AND MONTH(g.ngay_qd) = ? " +
                "AND YEAR(g.ngay_qd) = ? " +
                "ORDER BY g.ngay_qd DESC";

        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tenDM);
            ps.setInt(2, userId);
            ps.setInt(3, thang);
            ps.setInt(4, nam);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                        rs.getDate("ngay_qd"),
                        rs.getString("ghi_chu"),
                        rs.getDouble("so_tien"),
                        rs.getString("phuong_thuc_tt")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }


    // Xóa hạn mức của một tháng cụ thể
    public void deleteHanMucThang(String tenDM, int thang, int nam) {
        int userId = getCurrentUserId();
        if (userId <= 0) return;
        String sql = "DELETE FROM han_muc_chi_tiet " +
                "WHERE id_danhmuc = (SELECT id_danhmuc FROM danh_muc WHERE ten_danhmuc = ?) " +
                "AND thang = ? AND nam = ? AND user_id = ?";
        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, tenDM);
            ps.setInt(2, thang);
            ps.setInt(3, nam);
            ps.setInt(4, userId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Đã gỡ hạn mức tháng " + thang + " của mục: " + tenDM);
            }
        } catch (SQLException e) {
            System.err.println("❌ Lỗi DAO (Xóa hạn mức tháng): " + e.getMessage());
        }
    }

    // LẤY DANH SÁCH CÁC THÁNG CÓ DỮ LIỆU TRONG DATABASE ĐỂ HIỂN THỊ LÊN BỘ LỌC
    public List<String> getDanhSachThangCoData() {
        List<String> list = new ArrayList<>();
        int userId = getCurrentUserId();
        if (userId <= 0) return list;
        String sql = "SELECT DISTINCT MONTH(ngay_qd) as m, YEAR(ngay_qd) as y " +
                "FROM giao_dich WHERE user_id = ? " +
                "ORDER BY y DESC, m DESC";
        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add("Tháng " + rs.getInt("m") + "/" + rs.getInt("y"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    //  Lấy danh sách Mục tiêu lớn
    public List<Object[]> getDanhSachMucTieu() {
        List<Object[]> list = new ArrayList<>();
        int userId = getCurrentUserId();
        if (userId <= 0) return list;
        String sql = "SELECT id_muctieu, ten_muctieu, so_tien_muctieu, so_tien_tich_luy, icon FROM muc_tieu WHERE user_id = ?";

        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getDouble(3),
                        rs.getDouble(4),
                        rs.getString(5)
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // TRUY VẤN ID CỦA DANH MỤC DỰA TRÊN TÊN DANH MỤC TƯƠNG ỨNG
    public int getIdDanhMucByName(String tenDM) {
        int id = -1;
        String sql = "SELECT id_danhmuc FROM danh_muc WHERE ten_danhmuc = ?";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, tenDM);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                id = rs.getInt("id_danhmuc");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return id;
    }

    // TRUY VẤN TOÀN BỘ DANH SÁCH CÁC KHOẢN THU VÀ CHI ĐỂ PHÂN LOẠI GIAO DỊCH
    public List<String[]> getTatCaDanhMucThuChi() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT ten_danhmuc, icon FROM danh_muc ORDER BY loai_danhmuc DESC, ten_danhmuc ASC";

        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{rs.getString("ten_danhmuc"), rs.getString("icon")});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    //  tính tổng tất cả các khoản thu từ trước đến nay
    public double getTongSoDuThucTe() {
        double tongThu = 0;
        double tongChi = 0;
        int userId = getCurrentUserId();
        if (userId <= 0) return 0;
        String sqlThu = "SELECT SUM(g.so_tien) FROM giao_dich g " +
                "JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE d.loai_danhmuc = N'Thu' AND g.user_id = ?";

        String sqlChi = "SELECT SUM(g.so_tien) FROM giao_dich g " +
                "JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE d.loai_danhmuc = N'Chi' AND g.user_id = ?";

        try (Connection conn = util.JDBCUtil.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlThu)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) tongThu = rs.getDouble(1);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlChi)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) tongChi = rs.getDouble(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return tongThu - tongChi;
    }

    // TRUY VẤN TẤT CẢ TÊN VÀ BIỂU TƯỢNG CỦA DANH MỤC ĐỂ HIỂN THỊ LÊN GIAO DIỆN
    public List<String[]> getAllTenAndIconDanhMuc() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT ten_danhmuc, icon FROM danh_muc " +
                "WHERE loai_danhmuc = N'Chi' " +
                "ORDER BY ten_danhmuc ASC";

        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String ten = rs.getString("ten_danhmuc");
                String icon = rs.getString("icon");

                if (ten != null) {
                    list.add(new String[]{ten, (icon != null ? icon : "✨")});
                }
            }
        } catch (Exception e) {
            System.out.println("❌ Lỗi lấy danh sách danh mục (Chỉ loại Chi): " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // CẬP NHẬT TOÀN BỘ THÔNG TIN DANH MỤC BAO GỒM TÊN VÀ HẠN MỨC CHI TIÊU THEO THỜI GIAN
    public void updateDanhMucFull(String tenCu, String tenMoi, double soTienMoi, int thang, int nam) {
        String sqlUpdateName = "UPDATE danh_muc SET ten_danhmuc = ? WHERE ten_danhmuc = ?";
        String sqlUpdateMoney = "UPDATE han_muc_chi_tiet SET so_tien_hanmuc = ? " +
                "WHERE id_danhmuc = (SELECT id_danhmuc FROM danh_muc WHERE ten_danhmuc = ?) " +
                "AND thang = ? AND nam = ?";

        try (Connection conn = util.JDBCUtil.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(sqlUpdateName)) {
                ps1.setString(1, tenMoi);
                ps1.setString(2, tenCu);
                ps1.executeUpdate();
            }


            try (PreparedStatement ps2 = conn.prepareStatement(sqlUpdateMoney)) {
                ps2.setDouble(1, soTienMoi);
                ps2.setString(2, tenMoi);
                ps2.setInt(3, thang);
                ps2.setInt(4, nam);
                int rows = ps2.executeUpdate();
                if (rows > 0) {
                    System.out.println("✅ Đã cập nhật xong hạn mức " + soTienMoi + " cho tháng " + thang + "/" + nam);
                } else {
                    insertDanhMucTong(getCurrentUserId(), getIdDanhMucByName(tenMoi), soTienMoi, thang, nam);
                }
            }

            conn.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //  Thêm danh mục mới
    public void insertDanhMucTong(int idUser, int idDM, double soTien, int thang, int nam) {
        String sql = "INSERT INTO han_muc_chi_tiet (user_id, id_danhmuc, so_tien_hanmuc, thang, nam) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUser);
            ps.setInt(2, idDM);
            ps.setDouble(3, soTien);
            ps.setInt(4, thang);
            ps.setInt(5, nam);
            ps.executeUpdate();
            System.out.println("✅ Đã thêm hạn mức thành công!");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // THÊM MỚI MỤC TIÊU TIẾT KIỆM
    public void insertMucTieuMoi(int userId, String ten, double dich, String icon) {
        String sql = "INSERT INTO muc_tieu (user_id, ten_muctieu, so_tien_muctieu, so_tien_tich_luy, icon, trang_thai) " +
                "VALUES (?, ?, ?, 0, ?, N'Đang thực hiện')";

        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, ten);
            ps.setDouble(3, dich);
            ps.setString(4, icon);

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✅ Đã thêm mục tiêu mới: " + ten);
            }

        } catch (Exception e) {
            System.err.println("❌ Lỗi khi thêm mục tiêu: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public void updateThongTinMT(int idMT, String tenMoi, double tienDichMoi) {

        String sql = "UPDATE muc_tieu SET ten_muctieu = ?, so_tien_muctieu = ? WHERE id_muctieu = ?";

        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tenMoi);
            ps.setDouble(2, tienDichMoi);
            ps.setInt(3, idMT);

            ps.executeUpdate();
            System.out.println("✅ Đã cập nhật thông tin mục tiêu ID: " + idMT);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // TRUY VẤN LỊCH SỬ CÁC ĐỢT ĐÓNG  CHO MỤC TIÊU
    public List<Object[]> getLichSuTichLuy(int idMT) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT ngay_thuc_hien, so_tien_thay_doi, ghi_chu FROM lich_su_muc_tieu WHERE id_muctieu = ? ORDER BY ngay_thuc_hien DESC";

        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMT);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                        rs.getTimestamp("ngay_thuc_hien"),
                        rs.getDouble("so_tien_thay_doi"),
                        rs.getString("ghi_chu")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Lấy tổng thu nhập theo tháng và năm
    public double getTongThuTheoThang(int m, int y) {
        double tong = 0;
        int userId = getCurrentUserId();
        if (userId <= 0) return 0;
        String sql = "SELECT SUM(g.so_tien) FROM giao_dich g " +
                "JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE d.loai_danhmuc = N'Thu' " +
                "AND g.user_id = ? AND MONTH(g.ngay_qd) = ? AND YEAR(g.ngay_qd) = ?";

        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, m);
            ps.setInt(3, y);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) tong = rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return tong;
    }

    // Lấy tổng tiền đã tích lũy trong tất cả mục tiêu
    public double getTongTienTichLuy() {
        double tong = 0;
        int userId = getCurrentUserId();
        if (userId <= 0) return 0;
        String sql = "SELECT SUM(so_tien_tich_luy) FROM muc_tieu WHERE user_id = ?";
        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) tong = rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return tong;
    }

    // CẬP NHẬT TIỀN TÍCH LŨY VÀO MỤC TIÊU ĐỒNG THỜI GHI LẠI LỊCH SỬ GIAO DỊCH
    public void updateTienMucTieuPhucTap(int idMT, double soTienThayDoi, String ghiChu) {
        String sqlUpdate = "UPDATE muc_tieu SET so_tien_tich_luy = so_tien_tich_luy + ? WHERE id_muctieu = ?";
        String sqlInsertHis = "INSERT INTO lich_su_muc_tieu (id_muctieu, so_tien_thay_doi, ngay_thuc_hien, ghi_chu) VALUES (?, ?, GETDATE(), ?)";
        try (Connection conn = util.JDBCUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlUpdate);
                 PreparedStatement ps2 = conn.prepareStatement(sqlInsertHis)) {
                ps1.setDouble(1, soTienThayDoi);
                ps1.setInt(2, idMT);
                ps1.executeUpdate();

                ps2.setInt(1, idMT);
                ps2.setDouble(2, soTienThayDoi);
                ps2.setNString(3, ghiChu);
                ps2.executeUpdate();
                conn.commit();
            } catch (Exception e) { conn.rollback(); e.printStackTrace(); }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // THÊM GIAO DỊCH MỚI CÓ KIỂM TRA HẠN MỨC CHI TIÊU CỦA DANH MỤC
    public boolean insertGiaoDichCoKiemTra(String ngay, int idDanhMuc, double soTien, String ghiChu, int thang, int nam, String hinhThuc) {

        int userId = getCurrentUserId();
        if (userId <= 0) return false;
        String sqlCheckType = "SELECT loai_danhmuc FROM danh_muc WHERE id_danhmuc = ?";
        String sqlCheckLimit = "SELECT so_tien_hanmuc FROM han_muc_chi_tiet " +
                "WHERE id_danhmuc = ? AND thang = ? AND nam = ? AND user_id = ?";
        String sqlInsert = "INSERT INTO giao_dich (ngay_qd, id_danhmuc, so_tien, ghi_chu, user_id, phuong_thuc_tt) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = JDBCUtil.getConnection()) {
            try (PreparedStatement psType = conn.prepareStatement(sqlCheckType)) {
                psType.setInt(1, idDanhMuc);
                try (ResultSet rsType = psType.executeQuery()) {
                    if (rsType.next()) {
                        String loai = rsType.getString("loai_danhmuc");
                        if (loai != null && loai.trim().equalsIgnoreCase("Thu")) {
                            return executeInsert(conn, sqlInsert, ngay, idDanhMuc, soTien, ghiChu, hinhThuc, userId);
                        }
                    }
                }
            }

            try (PreparedStatement psCheck = conn.prepareStatement(sqlCheckLimit)) {
                psCheck.setInt(1, idDanhMuc);
                psCheck.setInt(2, thang);
                psCheck.setInt(3, nam);
                psCheck.setInt(4, userId);

                try (ResultSet rs = psCheck.executeQuery()) {
                    if (!rs.next() || rs.getDouble("so_tien_hanmuc") <= 0) {
                        System.out.println("⚠️ Việt ơi, mục Chi này chưa có hạn mức!");
                        return false;
                    }
                }
            }

            return executeInsert(conn, sqlInsert, ngay, idDanhMuc, soTien, ghiChu, hinhThuc, userId);

        } catch (SQLException e) {
            System.err.println("❌ Lỗi SQL tại DAO: " + e.getMessage());
            return false;
        }
    }

    // HÀM TRỢ TRẠNG THÁI THÀNH CÔNG/THẤT BẠI
    private boolean executeInsert(Connection conn, String sql, String ngay, int idDM, double tien, String note, String pttt, int userId) throws SQLException {
        try (PreparedStatement psIns = conn.prepareStatement(sql)) {
            psIns.setString(1, ngay);
            psIns.setInt(2, idDM);
            psIns.setDouble(3, tien);
            psIns.setNString(4, note);
            psIns.setInt(5, userId);
            psIns.setNString(6, pttt);
            return psIns.executeUpdate() > 0;
        }
    }

    // xóa mục tiêu
    public void deleteMucTieu(int idMT) {
        String sql1 = "DELETE FROM lich_su_muc_tieu WHERE id_muctieu = ?";
        String sql2 = "DELETE FROM muc_tieu WHERE id_muctieu = ?";
        try (Connection conn = util.JDBCUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sql1);
                 PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                ps1.setInt(1, idMT);
                ps1.executeUpdate();
                ps2.setInt(1, idMT);
                ps2.executeUpdate();
                conn.commit();
            } catch (Exception e) { conn.rollback(); e.printStackTrace(); }
        } catch (Exception e) { e.printStackTrace(); }
    }

    // LẤY TỔNG SỐ TIỀN ĐÃ CHI TRONG MỘT THÁNG CỤ THỂ ĐỂ HIỂN THỊ BÁO CÁO
    public double getTongChiTheoThang(int m, int y) {
        double tong = 0;
        int userId = getCurrentUserId();
        if (userId <= 0) return 0;
        String sql = "SELECT SUM(g.so_tien) FROM giao_dich g " +
                "JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE d.loai_danhmuc = N'Chi' " +
                "AND g.user_id = ? AND MONTH(g.ngay_qd) = ? AND YEAR(g.ngay_qd) = ?";
        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, m);
            ps.setInt(3, y);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) tong = rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return tong;
    }
}

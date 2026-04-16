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

    public List<Object[]> getDanhSachHanMuc(int thang, int nam) {
        List<Object[]> list = new ArrayList<>();
        int userId = getCurrentUserId();
        if (userId <= 0) return list;


        String sql = "SELECT d.ten_danhmuc, d.icon, h.so_tien_hanmuc as han_muc, " +
                "ISNULL((SELECT SUM(g.so_tien) FROM giao_dich g WHERE g.id_danhmuc = d.id_danhmuc " +
                "AND g.user_id = ? AND MONTH(g.ngay_qd) = ? AND YEAR(g.ngay_qd) = ?), 0) as da_dung " +
                "FROM han_muc_chi_tiet h " +
                "JOIN danh_muc d ON h.id_danhmuc = d.id_danhmuc " +
                "WHERE h.user_id = ? AND h.thang = ? AND h.nam = ? AND h.so_tien_hanmuc > 0 " +
                "ORDER BY da_dung DESC";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, thang);
            ps.setInt(3, nam);
            ps.setInt(4, userId);
            ps.setInt(5, thang);
            ps.setInt(6, nam);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                double daDung = rs.getDouble("da_dung");
                double hanMuc = rs.getDouble("han_muc");
                int phanTram = (int) ((daDung / hanMuc) * 100);

                list.add(new Object[]{
                        rs.getString("ten_danhmuc"),
                        rs.getString("icon"),
                        daDung,
                        hanMuc,
                        phanTram
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    public List<String[]> getDanhMucTheoHanMucThucTe(int thang, int nam) {
        List<String[]> list = new ArrayList<>();
        int userId = getCurrentUserId();
        if (userId <= 0) return list;

        String sql = "SELECT d.ten_danhmuc, d.icon FROM han_muc_chi_tiet h " +
                "JOIN danh_muc d ON h.id_danhmuc = d.id_danhmuc " +
                "WHERE h.user_id = ? AND h.thang = ? AND h.nam = ? AND h.so_tien_hanmuc > 0";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, thang);
            ps.setInt(3, nam);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{rs.getString("ten_danhmuc"), rs.getString("icon")});
            }
        } catch (SQLException e) {
            e.printStackTrace();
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
    public List<String[]> getTatCaDanhMucThu() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT ten_danhmuc, icon FROM danh_muc WHERE loai_danhmuc = N'Thu'";
        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new String[]{rs.getString("ten_danhmuc"), rs.getString("icon")});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
    public boolean copyHanMucThangTruoc(int thangHT, int namHT) {
        int userId = util.UserSession.currentUser.getUserId();
        if (userId <= 0) return false;

        int tTruoc = (thangHT == 1) ? 12 : thangHT - 1;
        int nTruoc = (thangHT == 1) ? namHT - 1 : namHT;


        String sql = "INSERT INTO han_muc_chi_tiet (user_id, id_danhmuc, so_tien_hanmuc, thang, nam) " +
                "SELECT user_id, id_danhmuc, so_tien_hanmuc, ?, ? " +
                "FROM han_muc_chi_tiet " +
                "WHERE user_id = ? AND thang = ? AND nam = ? " +
                "AND id_danhmuc NOT IN ( " +
                "    SELECT id_danhmuc FROM han_muc_chi_tiet " +
                "    WHERE user_id = ? AND thang = ? AND nam = ? " +
                ")";

        try (java.sql.Connection conn = util.JDBCUtil.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, thangHT);
            ps.setInt(2, namHT);
            ps.setInt(3, userId);
            ps.setInt(4, tTruoc);
            ps.setInt(5, nTruoc);
            ps.setInt(6, userId);
            ps.setInt(7, thangHT);
            ps.setInt(8, namHT);

            return ps.executeUpdate() > 0;
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
            return false;
        }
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
                        System.out.println("⚠️  mục Chi này chưa có hạn mức!");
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
    public boolean deleteMucTieu(int idMT) {
        String sql1 = "DELETE FROM lich_su_muc_tieu WHERE id_muctieu = ?";
        String sql2 = "DELETE FROM muc_tieu WHERE id_muctieu = ?";
        try (java.sql.Connection conn = util.JDBCUtil.getConnection()) {
            conn.setAutoCommit(false);
            try (java.sql.PreparedStatement ps1 = conn.prepareStatement(sql1);
                 java.sql.PreparedStatement ps2 = conn.prepareStatement(sql2)) {
                ps1.setInt(1, idMT);
                ps1.executeUpdate();
                ps2.setInt(1, idMT);
                ps2.executeUpdate();
                conn.commit();
                return true;
            } catch (Exception e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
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

    public java.util.Map<Integer, double[]> getThongKeTheoNam(int nam) {
        java.util.Map<Integer, double[]> data = new java.util.LinkedHashMap<>();
        int userId = getCurrentUserId();
        if (userId <= 0) return data;

        for (int i = 1; i <= 12; i++) {
            data.put(i, new double[]{0.0, 0.0, 0.0});
        }

        String sqlGiaoDich = "SELECT MONTH(g.ngay_qd) as thang, " +
                "SUM(CASE WHEN d.loai_danhmuc = N'Thu' THEN g.so_tien ELSE 0 END) as tong_thu, " +
                "SUM(CASE WHEN d.loai_danhmuc = N'Chi' THEN g.so_tien ELSE 0 END) as tong_chi " +
                "FROM giao_dich g JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE g.user_id = ? AND YEAR(g.ngay_qd) = ? " +
                "GROUP BY MONTH(g.ngay_qd)";

        String sqlTichLuy = "SELECT MONTH(ls.ngay_thuc_hien) as thang, " +
                "SUM(ls.so_tien_thay_doi) as tong_tich_luy " +
                "FROM lich_su_muc_tieu ls " +
                "JOIN muc_tieu mt ON ls.id_muctieu = mt.id_muctieu " +
                "WHERE mt.user_id = ? AND YEAR(ls.ngay_thuc_hien) = ? AND ls.so_tien_thay_doi > 0 " +
                "GROUP BY MONTH(ls.ngay_thuc_hien)";

        try (Connection conn = JDBCUtil.getConnection()) {
            // Lấy Thu/Chi
            try (PreparedStatement ps1 = conn.prepareStatement(sqlGiaoDich)) {
                ps1.setInt(1, userId);
                ps1.setInt(2, nam);
                ResultSet rs1 = ps1.executeQuery();
                while (rs1.next()) {
                    int thang = rs1.getInt("thang");
                    double[] vals = data.get(thang);
                    vals[0] = rs1.getDouble("tong_thu");
                    vals[1] = rs1.getDouble("tong_chi");
                }
            }

            try (PreparedStatement ps2 = conn.prepareStatement(sqlTichLuy)) {
                ps2.setInt(1, userId);
                ps2.setInt(2, nam);
                ResultSet rs2 = ps2.executeQuery();
                while (rs2.next()) {
                    int thang = rs2.getInt("thang");
                    double[] vals = data.get(thang);
                    vals[2] = rs2.getDouble("tong_tich_luy");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return data;
    }
    public List<Integer> getDanhSachNamCoData() {
        List<Integer> list = new ArrayList<>();
        int userId = getCurrentUserId();
        if (userId <= 0) return list;


        String sql = "SELECT DISTINCT YEAR(ngay_qd) as nam FROM giao_dich " +
                "WHERE user_id = ? ORDER BY nam DESC";

        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getInt("nam"));
            }
        } catch (Exception e) { e.printStackTrace(); }


        if (list.isEmpty()) {
            list.add(java.time.LocalDate.now().getYear());
        }
        return list;
    }

    public java.util.Map<String, double[]> getSoSanhDanhMucTheoNam(int nam) {
        java.util.Map<String, double[]> data = new java.util.HashMap<>();
        int userId = getCurrentUserId();
        String sql = "SELECT d.ten_danhmuc, MONTH(g.ngay_qd) as thang, SUM(g.so_tien) as tong " +
                "FROM giao_dich g JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                "WHERE g.user_id = ? AND YEAR(g.ngay_qd) = ? AND d.loai_danhmuc = N'Chi' " +
                "GROUP BY d.ten_danhmuc, MONTH(g.ngay_qd)";
        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, nam);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String ten = rs.getString("ten_danhmuc");
                int m = rs.getInt("thang");
                double t = rs.getDouble("tong");
                if (!data.containsKey(ten)) data.put(ten, new double[12]);
                data.get(ten)[m - 1] = t;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return data;
    }

    public List<Object[]> getTopGiaoDichLinhHoat(String loaiLoc, int giaTri, int nam) {
        List<Object[]> list = new ArrayList<>();
        int userId = getCurrentUserId();
        String sql = "";

        if (loaiLoc.equals("Tháng")) {
            sql = "SELECT g.ngay_qd, d.ten_danhmuc, g.so_tien, g.ghi_chu " +
                    "FROM giao_dich g JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                    "WHERE g.user_id = ? AND MONTH(g.ngay_qd) = ? AND YEAR(g.ngay_qd) = ? " +
                    "AND d.loai_danhmuc = N'Chi' ORDER BY g.so_tien DESC";
        } else {
            sql = "SELECT g.ngay_qd, d.ten_danhmuc, g.so_tien, g.ghi_chu " +
                    "FROM giao_dich g JOIN danh_muc d ON g.id_danhmuc = d.id_danhmuc " +
                    "WHERE g.user_id = ? AND YEAR(g.ngay_qd) = ? " +
                    "AND d.loai_danhmuc = N'Chi' ORDER BY g.so_tien DESC";
        }

        try (Connection conn = util.JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            if (loaiLoc.equals("Tháng")) {
                ps.setInt(2, giaTri);
                ps.setInt(3, nam);
            } else {
                ps.setInt(2, nam);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{rs.getDate(1), rs.getString(2), rs.getDouble(3), rs.getString(4)});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}

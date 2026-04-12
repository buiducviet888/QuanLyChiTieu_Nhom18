package model;

import java.util.Date;

public class GiaoDich {
    private int idGiaoDich;
    private int userId;
    private int idDanhMuc;
    private String tenDanhMuc;
    private String icon;
    private double soTien;
    private Date ngayQd;
    private String ghiChu;
    private String phuongThucTT;

    public GiaoDich() {}

    public GiaoDich(int idGiaoDich, String icon, String tenDanhMuc, String ghiChu, double soTien, String phuongThucTT) {
        this.idGiaoDich = idGiaoDich;
        this.icon = icon;
        this.tenDanhMuc = tenDanhMuc;
        this.ghiChu = ghiChu;
        this.soTien = soTien;
        this.phuongThucTT = phuongThucTT;
    }

    public String getDisplayDanhMuc() {
        return icon + " " + tenDanhMuc;
    }

    public double getSoTien() { return soTien; }
    public String getGhiChu() { return ghiChu; }
    public String getPhuongThucTT() { return phuongThucTT; }
}
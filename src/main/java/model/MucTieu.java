package model;

public class MucTieu {
    private String tenMucTieu;
    private String icon;
    private double soTienMucTieu;
    private double soTienTichLuy;

    public MucTieu(String tenMucTieu, String icon, double soTienTichLuy, double soTienMucTieu) {
        this.tenMucTieu = tenMucTieu;
        this.icon = icon;
        this.soTienTichLuy = soTienTichLuy;
        this.soTienMucTieu = soTienMucTieu;
    }

    public int getPhanTram() {
        if (soTienMucTieu == 0) return 0;
        return (int) ((soTienTichLuy / soTienMucTieu) * 100);
    }

    public String getTenMucTieu() { return tenMucTieu; }
    public String getIcon() { return icon; }
    public double getSoTienTichLuy() { return soTienTichLuy; }
    public double getSoTienMucTieu() { return soTienMucTieu; }
}
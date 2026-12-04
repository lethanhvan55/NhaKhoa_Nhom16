
package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PhieuTienDoDieuTri {

    private String maPhieuTD;
    private String maKeHoach;
    private String maLichHen;
    private String maDV;
    private int soLuongThucHien;
    private double donGia;
    private LocalDateTime ngayThucHien;
    private String ghiChu;

    public PhieuTienDoDieuTri() {
    }

    public PhieuTienDoDieuTri(String maPhieuTD, String maKeHoach, String maLichHen, String maDV, int soLuongThucHien, double donGia, LocalDateTime ngayThucHien, String ghiChu) {
        this.maPhieuTD = maPhieuTD;
        this.maKeHoach = maKeHoach;
        this.maLichHen = maLichHen;
        this.maDV = maDV;
        this.soLuongThucHien = soLuongThucHien;
        this.donGia = donGia;
        this.ngayThucHien = ngayThucHien;
        this.ghiChu = ghiChu;
    }

    public String getMaPhieuTD() {
        return maPhieuTD;
    }

    public void setMaPhieuTD(String maPhieuTD) {
        this.maPhieuTD = maPhieuTD;
    }

    public String getMaKeHoach() {
        return maKeHoach;
    }

    public void setMaKeHoach(String maKeHoach) {
        this.maKeHoach = maKeHoach;
    }

    public String getMaLichHen() {
        return maLichHen;
    }

    public void setMaLichHen(String maLichHen) {
        this.maLichHen = maLichHen;
    }

    public String getMaDV() {
        return maDV;
    }

    public void setMaDV(String maDV) {
        this.maDV = maDV;
    }

    public int getSoLuongThucHien() {
        return soLuongThucHien;
    }

    public void setSoLuongThucHien(int soLuongThucHien) {
        this.soLuongThucHien = soLuongThucHien;
    }

    public double getDonGia() {
        return donGia;
    }

    public void setDonGia(double donGia) {
        this.donGia = donGia;
    }

    public LocalDateTime getNgayThucHien() {
        return ngayThucHien;
    }

    public void setNgayThucHien(LocalDateTime ngayThucHien) {
        this.ngayThucHien = ngayThucHien;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}

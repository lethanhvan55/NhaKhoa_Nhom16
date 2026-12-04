
package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class PhieuKetCa {

    private String maPhieuKetCa;
    private String maNV;
    private LocalDate ngayLamViec;
    private String caLamViec;
    private LocalDateTime thoiGianKetCa;

    private double tongTienMat;
    private double tongChuyenKhoan;
    private double tongDoanhThu;

    private double tienMatThucTe;
    private double chenhLech;

    private String ghiChu;

    public PhieuKetCa() {
    }

    public PhieuKetCa(String maNV, LocalDate ngayLamViec,
                      String caLamViec, double tongTienMat,
                      double tongChuyenKhoan, double tongDoanhThu,
                      double tienMatThucTe, String ghiChu) {
        this.maNV = maNV;
        this.ngayLamViec = ngayLamViec;
        this.caLamViec = caLamViec;
        this.tongTienMat = tongTienMat;
        this.tongChuyenKhoan = tongChuyenKhoan;
        this.tongDoanhThu = tongDoanhThu;
        this.tienMatThucTe = tienMatThucTe;
        this.chenhLech = tienMatThucTe - tongTienMat;
        this.ghiChu = ghiChu;
    }

    public String getMaPhieuKetCa() {
        return maPhieuKetCa;
    }

    public void setMaPhieuKetCa(String maPhieuKetCa) {
        this.maPhieuKetCa = maPhieuKetCa;
    }

    public String getMaNV() {
        return maNV;
    }

    public void setMaNV(String maNV) {
        this.maNV = maNV;
    }

    public LocalDate getNgayLamViec() {
        return ngayLamViec;
    }

    public void setNgayLamViec(LocalDate ngayLamViec) {
        this.ngayLamViec = ngayLamViec;
    }

    public String getCaLamViec() {
        return caLamViec;
    }

    public void setCaLamViec(String caLamViec) {
        this.caLamViec = caLamViec;
    }

    public LocalDateTime getThoiGianKetCa() {
        return thoiGianKetCa;
    }

    public void setThoiGianKetCa(LocalDateTime thoiGianKetCa) {
        this.thoiGianKetCa = thoiGianKetCa;
    }

    public double getTongTienMat() {
        return tongTienMat;
    }

    public void setTongTienMat(double tongTienMat) {
        this.tongTienMat = tongTienMat;
    }

    public double getTongChuyenKhoan() {
        return tongChuyenKhoan;
    }

    public void setTongChuyenKhoan(double tongChuyenKhoan) {
        this.tongChuyenKhoan = tongChuyenKhoan;
    }

    public double getTongDoanhThu() {
        return tongDoanhThu;
    }

    public void setTongDoanhThu(double tongDoanhThu) {
        this.tongDoanhThu = tongDoanhThu;
    }

    public double getTienMatThucTe() {
        return tienMatThucTe;
    }

    public void setTienMatThucTe(double tienMatThucTe) {
        this.tienMatThucTe = tienMatThucTe;
    }

    public double getChenhLech() {
        return chenhLech;
    }

    public void setChenhLech(double chenhLech) {
        this.chenhLech = chenhLech;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}

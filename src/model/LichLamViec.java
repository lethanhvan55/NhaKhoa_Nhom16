package model;

import java.time.LocalDate;

public class LichLamViec {
    private String maPhanCong;
    private NhanVien maNhanVien;
    private LocalDate ngayLam;
    private String caLam;
    private String trangThai;
    private String ghiChu;

    public LichLamViec() {
    }

    public LichLamViec(String maPhanCong, NhanVien maNhanVien,
                       LocalDate ngayLam, String caLam,
                       String trangThai, String ghiChu) {
        this.maPhanCong = maPhanCong;
        this.maNhanVien = maNhanVien;
        this.ngayLam = ngayLam;
        this.caLam = caLam;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    public String getMaPhanCong() {
        return maPhanCong;
    }

    public void setMaPhanCong(String maPhanCong) {
        this.maPhanCong = maPhanCong;
    }

    public NhanVien getMaNhanVien() {
        return maNhanVien;
    }

    public void setMaNhanVien(NhanVien maNhanVien) {
        this.maNhanVien = maNhanVien;
    }

    public LocalDate getNgayLam() {
        return ngayLam;
    }

    public void setNgayLam(LocalDate ngayLam) {
        this.ngayLam = ngayLam;
    }

    public String getCaLam() {
        return caLam;
    }

    public void setCaLam(String caLam) {
        this.caLam = caLam;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
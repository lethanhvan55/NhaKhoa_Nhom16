
package model;

public class ChiTietKhuyenMai {
    private KhuyenMai khuyenMai;
    private DichVu dichVu;

    public ChiTietKhuyenMai() {
    }

    public ChiTietKhuyenMai(KhuyenMai khuyenMai, DichVu dichVu) {
        this.khuyenMai = khuyenMai;
        this.dichVu = dichVu;
    }

    public KhuyenMai getKhuyenMai() {
        return khuyenMai;
    }

    public void setKhuyenMai(KhuyenMai khuyenMai) {
        this.khuyenMai = khuyenMai;
    }

    public DichVu getDichVu() {
        return dichVu;
    }

    public void setDichVu(DichVu dichVu) {
        this.dichVu = dichVu;
    }
}

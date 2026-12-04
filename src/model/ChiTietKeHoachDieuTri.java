
package model;

public class ChiTietKeHoachDieuTri {

    private KeHoachDieuTri keHoachDieuTri;
    private DichVu dichVu;
    private int soLuong;
    private int soLuongDaThucHien;
    private double donGia;
    private String trangThai;
    private String ghiChu;

    public ChiTietKeHoachDieuTri() {
        this.soLuong = 1;
        this.soLuongDaThucHien = 0;
        this.trangThai = "Chưa thực hiện";
    }

    public ChiTietKeHoachDieuTri(KeHoachDieuTri keHoachDieuTri, DichVu dichVu, int soLuong, int soLuongDaThucHien, double donGia, String trangThai, String ghiChu) {
        this.keHoachDieuTri = keHoachDieuTri;
        this.dichVu = dichVu;
        setSoLuong(soLuong);
        setSoLuongDaThucHien(soLuongDaThucHien);
        setDonGia(donGia);
        setTrangThai(trangThai);
        setGhiChu(ghiChu);
    }

    public KeHoachDieuTri getKeHoachDieuTri() {
        return keHoachDieuTri;
    }

    public void setKeHoachDieuTri(KeHoachDieuTri keHoachDieuTri) {
        this.keHoachDieuTri = keHoachDieuTri;
    }

    public DichVu getDichVu() {
        return dichVu;
    }

    public void setDichVu(DichVu dichVu) {
        this.dichVu = dichVu;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        if (soLuong <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
        }

        if (soLuong < soLuongDaThucHien) {
            throw new IllegalArgumentException("Số lượng không được nhỏ hơn số lượng đã thực hiện.");
        }

        this.soLuong = soLuong;
        capNhatTrangThaiTheoTienDo();
    }

    public int getSoLuongDaThucHien() {
        return soLuongDaThucHien;
    }

    public void setSoLuongDaThucHien(int soLuongDaThucHien) {
        if (soLuongDaThucHien < 0 || soLuongDaThucHien > soLuong) {
            throw new IllegalArgumentException("Số lượng đã thực hiện phải từ 0 đến số lượng dự kiến.");
        }

        this.soLuongDaThucHien = soLuongDaThucHien;
        capNhatTrangThaiTheoTienDo();
    }

    public int getSoLuongConLai() {
        return soLuong - soLuongDaThucHien;
    }

    public double getDonGia() {
        return donGia;
    }

    public void setDonGia(double donGia) {
        if (donGia < 0) {
            throw new IllegalArgumentException("Đơn giá không được âm.");
        }
        this.donGia = donGia;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        if (trangThai == null || !(trangThai.equals("Chưa thực hiện") || trangThai.equals("Đang thực hiện") || trangThai.equals("Hoàn thành") || trangThai.equals("Đã hủy"))) {
            throw new IllegalArgumentException("Trạng thái không hợp lệ.");
        }

        this.trangThai = trangThai;
    }

    public void capNhatTrangThaiTheoTienDo() {
        if (soLuong <= 0) {
            return;
        }

        if ("Đã hủy".equals(trangThai)) {
            return;
        }

        if (soLuongDaThucHien == 0) {
            trangThai = "Chưa thực hiện";
        } else if (soLuongDaThucHien < soLuong) {
            trangThai = "Đang thực hiện";
        } else {
            trangThai = "Hoàn thành";
        }
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }

    public double tinhThanhTien() {
        return soLuong * donGia;
    }

    @Override
    public String toString() {
        return "ChiTietKeHoachDieuTri{" +
                "keHoachDieuTri=" + keHoachDieuTri +
                ", dichVu=" + dichVu +
                ", soLuong=" + soLuong +
                ", soLuongDaThucHien=" + soLuongDaThucHien +
                ", donGia=" + donGia +
                ", trangThai='" + trangThai + '\'' +
                ", ghiChu='" + ghiChu + '\'' +
                ", thanhTien=" + tinhThanhTien() +
                '}';
    }
}

package utils;

public final class PhienDangNhap {

    private static String maNV;
    private static String hoTen;
    private static String quyen;

    private PhienDangNhap() {
    }

    public static void setMaNV(String maNhanVien) {
        maNV = maNhanVien;
    }

    public static String getMaNV() {
        return maNV;
    }

    public static void setPhien(String maNhanVien, String tenNhanVien, String vaiTro) {
        maNV = maNhanVien;
        hoTen = tenNhanVien;
        quyen = vaiTro;
    }

    public static String getHoTen() {
        return hoTen;
    }

    public static String getQuyen() {
        return quyen;
    }

    public static void clear() {
        maNV = null;
        hoTen = null;
        quyen = null;
    }
}
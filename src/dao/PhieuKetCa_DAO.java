
package dao;

import connectDB.ConnectDB;
import model.PhieuKetCa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class PhieuKetCa_DAO {

    // =====================================================
    // KIỂM TRA NHÂN VIÊN CÓ CA ĐƯỢC PHÂN CÔNG HAY KHÔNG
    // =====================================================
    public PhieuKetCa layThongTinKetCa(String maNV, LocalDate ngay) {

        String sqlCa = """
        SELECT CaLamViec
        FROM LichLamViec
        WHERE MaNhanVien = ?
          AND NgayPhanCong = ?
          AND TrangThai = N'Đã phân công'
    """;

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sqlCa)) {

            ps.setString(1, maNV);
            ps.setDate(2, java.sql.Date.valueOf(ngay));

            String caDuocChon = null;
            LocalTime gioKetThucDuocChon = null;
            LocalTime gioHienTai = LocalTime.now();

            // 1. Tìm ca đã kết thúc gần nhất và chưa kết ca
            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String ca = rs.getString("CaLamViec");
                    LocalTime gioKetThuc = null;

                    switch (ca) {
                        case "Ca sáng (07:30 - 11:30)" ->
                                gioKetThuc = LocalTime.of(11, 30);

                        case "Ca chiều (13:30 - 17:30)" ->
                                gioKetThuc = LocalTime.of(17, 30);

                        case "Ca tối (18:00 - 21:00)" ->
                                gioKetThuc = LocalTime.of(21, 0);
                    }

                    // Bỏ qua ca chưa kết thúc
                    if (gioKetThuc == null || gioHienTai.isBefore(gioKetThuc)) {
                        continue;
                    }

                    // Bỏ qua ca đã kết ca
                    if (daKetCa(con, maNV, ngay, ca)) {
                        continue;
                    }

                    // Chọn ca có giờ kết thúc gần nhất
                    if (gioKetThucDuocChon == null
                            || gioKetThuc.isAfter(gioKetThucDuocChon)) {

                        caDuocChon = ca;
                        gioKetThucDuocChon = gioKetThuc;
                    }
                }
            }

            // Không có ca nào đủ điều kiện kết ca
            if (caDuocChon == null) {
                return null;
            }

            // 2. Xác định khoảng thời gian của ca
            LocalTime gioBatDau;

            switch (caDuocChon) {
                case "Ca sáng (07:30 - 11:30)" ->
                        gioBatDau = LocalTime.of(7, 30);

                case "Ca chiều (13:30 - 17:30)" ->
                        gioBatDau = LocalTime.of(13, 30);

                case "Ca tối (18:00 - 21:00)" ->
                        gioBatDau = LocalTime.of(18, 0);

                default -> {
                    return null;
                }
            }

            LocalDateTime thoiGianBatDau =
                    LocalDateTime.of(ngay, gioBatDau);

            LocalDateTime thoiGianKetThuc =
                    LocalDateTime.of(ngay, gioKetThucDuocChon);

            // 3. Tính doanh thu theo hình thức thanh toán
            String sqlDoanhThu = """
            SELECT KieuThanhToan, SUM(TongThanhToan) AS TongTien
            FROM (
                SELECT
                    hd.MaHD,
                    hd.KieuThanhToan,
                    SUM(ct.SoLuong * ct.DonGia)
                    * (1 - hd.ChietKhau / 100.0)
                    * (1 + hd.VAT / 100.0) AS TongThanhToan
                FROM HoaDon hd
                JOIN ChiTietHoaDon ct ON hd.MaHD = ct.MaHD
                WHERE hd.MaNV = ?
                  AND hd.TrangThai = N'Đã thanh toán'
                  AND hd.NgayLap >= ?
                  AND hd.NgayLap <= ?
                GROUP BY
                    hd.MaHD,
                    hd.KieuThanhToan,
                    hd.ChietKhau,
                    hd.VAT
            ) AS DoanhThuTheoHoaDon
            GROUP BY KieuThanhToan
        """;

            double tongTienMat = 0;
            double tongChuyenKhoan = 0;

            try (PreparedStatement psDoanhThu =
                         con.prepareStatement(sqlDoanhThu)) {

                psDoanhThu.setString(1, maNV);
                psDoanhThu.setTimestamp(
                        2, java.sql.Timestamp.valueOf(thoiGianBatDau)
                );
                psDoanhThu.setTimestamp(
                        3, java.sql.Timestamp.valueOf(thoiGianKetThuc)
                );

                try (ResultSet rsDoanhThu = psDoanhThu.executeQuery()) {

                    while (rsDoanhThu.next()) {

                        boolean chuyenKhoan =
                                rsDoanhThu.getBoolean("KieuThanhToan");

                        double tongTien =
                                rsDoanhThu.getDouble("TongTien");

                        if (chuyenKhoan) {
                            tongChuyenKhoan += tongTien;
                        } else {
                            tongTienMat += tongTien;
                        }
                    }
                }
            }

            // 4. Tạo đối tượng thông tin kết ca
            PhieuKetCa phieu = new PhieuKetCa();

            phieu.setMaNV(maNV);
            phieu.setNgayLamViec(ngay);
            phieu.setCaLamViec(caDuocChon);

            phieu.setTongTienMat(tongTienMat);
            phieu.setTongChuyenKhoan(tongChuyenKhoan);
            phieu.setTongDoanhThu(tongTienMat + tongChuyenKhoan);

            return phieu;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // =====================================================
    // KIỂM TRA CA ĐÃ KẾT CA CHƯA
    // =====================================================
    private boolean daKetCa(Connection con, String maNV,
                            LocalDate ngay, String caLamViec)
            throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM PhieuKetCa
            WHERE MaNV = ?
              AND NgayLamViec = ?
              AND CaLamViec = ?
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maNV);
            ps.setDate(2, java.sql.Date.valueOf(ngay));
            ps.setString(3, caLamViec);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // =====================================================
    // TỰ SINH MÃ PHIẾU KẾT CA: KC0001, KC0002...
    // =====================================================
    private String taoMaPhieuKetCa(Connection con) throws SQLException {

        String sql = """
            SELECT ISNULL(
                MAX(CAST(SUBSTRING(MaPhieuKetCa, 3, 4) AS INT)), 0
            ) + 1
            FROM PhieuKetCa
            WHERE MaPhieuKetCa LIKE 'KC[0-9][0-9][0-9][0-9]'
        """;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                int stt = rs.getInt(1);

                if (stt > 9999) {
                    throw new SQLException("Đã vượt quá số lượng mã phiếu kết ca!");
                }

                return String.format("KC%04d", stt);
            }
        }

        return "KC0001";
    }

    // =====================================================
    // LƯU PHIẾU KẾT CA
    // =====================================================
    public boolean themPhieuKetCa(PhieuKetCa p) {

        if (p == null || p.getMaNV() == null || p.getNgayLamViec() == null || p.getCaLamViec() == null || p.getTienMatThucTe() < 0) {
            return false;
        }

        String sql = """
            INSERT INTO PhieuKetCa (MaPhieuKetCa, MaNV, NgayLamViec, CaLamViec, TongTienMat, TongChuyenKhoan, TongDoanhThu,TienMatThucTe, ChenhLech, GhiChu)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection con = ConnectDB.getInstance().getConnection()) {

            // Kiểm tra tránh lưu trùng phiếu
            if (daKetCa(con, p.getMaNV(),
                    p.getNgayLamViec(), p.getCaLamViec())) {
                return false;
            }

            String maPhieu = taoMaPhieuKetCa(con);

            double chenhLech = p.getTienMatThucTe() - p.getTongTienMat();

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, maPhieu);
                ps.setString(2, p.getMaNV());
                ps.setDate(3, java.sql.Date.valueOf(p.getNgayLamViec()));
                ps.setString(4, p.getCaLamViec());

                ps.setDouble(5, p.getTongTienMat());
                ps.setDouble(6, p.getTongChuyenKhoan());
                ps.setDouble(7, p.getTongDoanhThu());

                ps.setDouble(8, p.getTienMatThucTe());
                ps.setDouble(9, chenhLech);
                ps.setString(10, p.getGhiChu());

                boolean daLuu = ps.executeUpdate() > 0;

                if (daLuu) {
                    p.setMaPhieuKetCa(maPhieu);
                    p.setChenhLech(chenhLech);
                }

                return daLuu;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
    // =====================================================
// LẤY PHIẾU KẾT CA THEO MÃ PHIẾU
// =====================================================
    public PhieuKetCa layPhieuKetCaTheoMa(String maPhieu) {

        String sql = """
        SELECT pk.*, nv.HoTen
        FROM PhieuKetCa pk
        JOIN NhanVien nv ON pk.MaNV = nv.MaNV
        WHERE pk.MaPhieuKetCa = ?
    """;

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maPhieu);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    PhieuKetCa p = new PhieuKetCa();

                    p.setMaPhieuKetCa(rs.getString("MaPhieuKetCa"));
                    p.setMaNV(rs.getString("MaNV"));
                //    p.setTenNhanVien(rs.getString("HoTen"));

                    p.setNgayLamViec(
                            rs.getDate("NgayLamViec").toLocalDate()
                    );

                    p.setCaLamViec(rs.getString("CaLamViec"));

                    p.setThoiGianKetCa(
                            rs.getTimestamp("ThoiGianKetCa").toLocalDateTime()
                    );

                    p.setTongTienMat(rs.getDouble("TongTienMat"));
                    p.setTongChuyenKhoan(rs.getDouble("TongChuyenKhoan"));
                    p.setTongDoanhThu(rs.getDouble("TongDoanhThu"));

                    p.setTienMatThucTe(rs.getDouble("TienMatThucTe"));
                    p.setChenhLech(rs.getDouble("ChenhLech"));

                    p.setGhiChu(rs.getString("GhiChu"));

                    return p;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}

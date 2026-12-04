
package dao;

import connectDB.ConnectDB;
import model.PhieuTienDoDieuTri;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class PhieuTienDoDieuTri_DAO {

    // ================= TỰ SINH MÃ PHIẾU =================
    private String taoMaPhieuTD(Connection con) throws SQLException {
        String sql = """
            SELECT ISNULL(
                MAX(CAST(SUBSTRING(MaPhieuTD, 3, 4) AS INT)), 0
            ) + 1
            FROM PhieuTienDoDieuTri
            WHERE MaPhieuTD LIKE 'TD[0-9][0-9][0-9][0-9]'
            """;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                int stt = rs.getInt(1);

                if (stt > 9999) {
                    throw new SQLException("Đã vượt quá số lượng mã phiếu tiến độ!");
                }

                return String.format("TD%04d", stt);
            }
        }

        return null;
    }

    // ================= THÊM PHIẾU TIẾN ĐỘ =================

    public boolean themPhieuTienDo(PhieuTienDoDieuTri p) {
        if (p == null || p.getMaKeHoach() == null || p.getMaLichHen() == null || p.getMaDV() == null || p.getSoLuongThucHien() <= 0 || p.getDonGia() < 0) {
            return false;
        }

        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return false;

        boolean autoCommit = true;

        try {
            autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);

            // 1. Kiểm tra dịch vụ thuộc kế hoạch và lịch hẹn
            String sqlKiemTra = """
        SELECT ct.SoLuong,
               ct.SoLuongDaThucHien,
               ct.TrangThai,
               kh.MaHoSo AS MaHoSoKH,
               lh.MaHoSo AS MaHoSoLH
        FROM ChiTietKeHoachDieuTri ct
        JOIN KeHoachDieuTri kh
            ON ct.MaKeHoach = kh.MaKeHoach
        JOIN LichHen lh
            ON lh.MaLichHen = ?
        WHERE ct.MaKeHoach = ?
          AND ct.MaDV = ?
          AND lh.TrangThai = N'Đang chờ khám'
        """;

            int soLuongKeHoach;
            int soLuongDaThucHien;
            String trangThai;

            try (PreparedStatement ps = con.prepareStatement(sqlKiemTra)) {
                ps.setString(1, p.getMaLichHen().trim());
                ps.setString(2, p.getMaKeHoach().trim());
                ps.setString(3, p.getMaDV().trim());

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Không tìm thấy dịch vụ trong kế hoạch hoặc lịch hẹn."
                        );
                    }

                    String maHoSoKH = rs.getString("MaHoSoKH");
                    String maHoSoLH = rs.getString("MaHoSoLH");

                    if (maHoSoLH == null
                            || !maHoSoKH.trim().equals(maHoSoLH.trim())) {
                        throw new SQLException(
                                "Lịch hẹn không thuộc hồ sơ của kế hoạch điều trị."
                        );
                    }

                    soLuongKeHoach = rs.getInt("SoLuong");
                    soLuongDaThucHien = rs.getInt("SoLuongDaThucHien");
                    trangThai = rs.getString("TrangThai");
                }
            }

            if ("Đã hủy".equals(trangThai)) {
                throw new SQLException("Dịch vụ đã bị hủy.");
            }

            // 2. Tính tổng số lượng sau lần thực hiện này
            int soLuongMoi = soLuongDaThucHien + p.getSoLuongThucHien();

            if (soLuongMoi > soLuongKeHoach) {
                throw new SQLException(
                        "Số lượng thực hiện vượt quá số lượng trong kế hoạch."
                );
            }

            // 3. Sinh mã phiếu tiến độ
            String maPhieuTD = taoMaPhieuTD(con);

            if (maPhieuTD == null) {
                throw new SQLException("Không thể sinh mã phiếu tiến độ.");
            }

            // 4. Thêm lịch sử thực hiện dịch vụ
            String sqlThem = """
            INSERT INTO PhieuTienDoDieuTri
            (MaPhieuTD, MaKeHoach, MaLichHen, MaDV,
             SoLuongThucHien, DonGia, NgayThucHien, GhiChu)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

            try (PreparedStatement ps = con.prepareStatement(sqlThem)) {
                ps.setString(1, maPhieuTD);
                ps.setString(2, p.getMaKeHoach().trim());
                ps.setString(3, p.getMaLichHen().trim());
                ps.setString(4, p.getMaDV().trim());
                ps.setInt(5, p.getSoLuongThucHien());
                ps.setDouble(6, p.getDonGia());

                if (p.getNgayThucHien() != null) {
                    ps.setTimestamp(
                            7,
                            Timestamp.valueOf(p.getNgayThucHien())
                    );
                } else {
                    ps.setTimestamp(
                            7,
                            new Timestamp(System.currentTimeMillis())
                    );
                }

                ps.setString(8, p.getGhiChu());

                ps.executeUpdate();
            }

            // 5. Cập nhật số lượng và trạng thái chi tiết kế hoạch
            String trangThaiMoi;

            if (soLuongMoi == 0) {
                trangThaiMoi = "Chưa thực hiện";
            } else if (soLuongMoi < soLuongKeHoach) {
                trangThaiMoi = "Đang thực hiện";
            } else {
                trangThaiMoi = "Hoàn thành";
            }

            String sqlCapNhatCT = """
            UPDATE ChiTietKeHoachDieuTri
            SET SoLuongDaThucHien = ?,
                TrangThai = ?
            WHERE MaKeHoach = ?
              AND MaDV = ?
        """;

            try (PreparedStatement ps = con.prepareStatement(sqlCapNhatCT)) {
                ps.setInt(1, soLuongMoi);
                ps.setString(2, trangThaiMoi);
                ps.setString(3, p.getMaKeHoach().trim());
                ps.setString(4, p.getMaDV().trim());

                if (ps.executeUpdate() <= 0) {
                    throw new SQLException(
                            "Không thể cập nhật tiến độ dịch vụ."
                    );
                }
            }

            // 6. Cập nhật trạng thái kế hoạch
            if (!capNhatTrangThaiKeHoach(con, p.getMaKeHoach().trim())) {
                throw new SQLException(
                        "Không thể cập nhật trạng thái kế hoạch."
                );
            }

            con.commit();

            p.setMaPhieuTD(maPhieuTD);
            return true;

        } catch (SQLException e) {
            try {
                con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }

            e.printStackTrace();
            return false;

        } finally {
            try {
                con.setAutoCommit(autoCommit);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private boolean capNhatTrangThaiKeHoach(
            Connection con,
            String maKeHoach
    ) throws SQLException {

        String sql = """
            UPDATE KeHoachDieuTri
            SET TrangThai = (
                SELECT CASE
                    WHEN COUNT(*) = 0
                        THEN N'Chưa thực hiện'

                    WHEN SUM(
                        CASE
                            WHEN TrangThai = N'Đã hủy'
                            THEN 1 ELSE 0
                        END
                    ) = COUNT(*)
                        THEN N'Đã hủy'

                    WHEN SUM(
                        CASE
                            WHEN TrangThai NOT IN (
                                N'Hoàn thành',
                                N'Đã hủy'
                            )
                            THEN 1 ELSE 0
                        END
                    ) = 0
                        THEN N'Hoàn thành'

                    WHEN SUM(
                        CASE
                            WHEN TrangThai IN (
                                N'Đang thực hiện',
                                N'Hoàn thành'
                            )
                            THEN 1 ELSE 0
                        END
                    ) > 0
                        THEN N'Đang thực hiện'

                    ELSE N'Chưa thực hiện'
                END
                FROM ChiTietKeHoachDieuTri
                WHERE MaKeHoach = ?
            )
            WHERE MaKeHoach = ?
            """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maKeHoach);
            ps.setString(2, maKeHoach);

            return ps.executeUpdate() > 0;
        }
    }


    // ================= LẤY PHIẾU THEO LỊCH HẸN =================
    public List<PhieuTienDoDieuTri> layDanhSachTheoLichHen(String maLichHen) {
        List<PhieuTienDoDieuTri> ds = new ArrayList<>();

        String sql = """
            SELECT MaPhieuTD, MaKeHoach, MaLichHen, MaDV,
                   SoLuongThucHien, DonGia, NgayThucHien, GhiChu
            FROM PhieuTienDoDieuTri
            WHERE MaLichHen = ?
            ORDER BY NgayThucHien
            """;

        Connection con = ConnectDB.getInstance().getConnection();

        if (con == null) {
            return ds;
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maLichHen);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PhieuTienDoDieuTri p = new PhieuTienDoDieuTri();

                    p.setMaPhieuTD(rs.getString("MaPhieuTD").trim());
                    p.setMaKeHoach(rs.getString("MaKeHoach").trim());
                    p.setMaLichHen(rs.getString("MaLichHen").trim());
                    p.setMaDV(rs.getString("MaDV").trim());
                    p.setSoLuongThucHien(rs.getInt("SoLuongThucHien"));
                    p.setDonGia(rs.getDouble("DonGia"));

                    Timestamp timestamp = rs.getTimestamp("NgayThucHien");

                    if (timestamp != null) {
                        p.setNgayThucHien(timestamp.toLocalDateTime());
                    }

                    p.setGhiChu(rs.getString("GhiChu"));

                    ds.add(p);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ds;
    }
    public String layMaLichHenMoiNhatTheoMaKeHoach(String maKeHoach) {
        String sql = """
            SELECT TOP 1 lh.MaLichHen
            FROM LichHen lh
            JOIN KeHoachDieuTri kh
                ON kh.MaHoSo = lh.MaHoSo
            WHERE kh.MaKeHoach = ?
              AND lh.TrangThai = N'Đang chờ khám'
            ORDER BY lh.NgayHen DESC, lh.GioHen DESC
            """;

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (con == null) {
                return null;
            }

            ps.setString(1, maKeHoach);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("MaLichHen").trim();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}

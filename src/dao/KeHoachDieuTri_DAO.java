
package dao;
import connectDB.ConnectDB;
import model.BenhNhan;
import model.DichVu;
import model.HoSoBenhNhan;
import model.KeHoachDieuTri;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public class KeHoachDieuTri_DAO {
    public List<KeHoachDieuTri> getAll() {
        List<KeHoachDieuTri> ds = new ArrayList<>();

        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return ds;

        String sql = """
        SELECT kh.*, hs.MaBenhNhan, hs.MaHoSo,
               bn.HoTen
        FROM KeHoachDieuTri kh
        JOIN HoSoBenhNhan hs ON kh.MaHoSo = hs.MaHoSo
        JOIN BenhNhan bn ON hs.MaBenhNhan = bn.MaBenhNhan
        ORDER BY kh.MaKeHoach ASC
        """;

        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                BenhNhan bn = new BenhNhan();
                bn.setMaBenhNhan(rs.getString("MaBenhNhan"));
                bn.setHoTen(rs.getString("HoTen"));

                HoSoBenhNhan hs = new HoSoBenhNhan();
                hs.setMaHoSo(rs.getString("MaHoSo"));
                hs.setMaBenhNhan(bn);

                ds.add(new KeHoachDieuTri(
                        rs.getString("MaKeHoach"),
                        hs,
                        rs.getString("ChanDoan"),
                        rs.getDate("NgayBatDau") != null
                                ? rs.getDate("NgayBatDau").toLocalDate() : null,
                        rs.getDate("NgayKetThuc") != null
                                ? rs.getDate("NgayKetThuc").toLocalDate() : null,
                        rs.getDouble("ChiPhiDuKien"),
                        rs.getString("TrangThai")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ds;
    }
    public List<KeHoachDieuTri> timKiemNangCao(String tuKhoa, String trangThai, LocalDate tuNgay, LocalDate denNgay) {
        List<KeHoachDieuTri> ds = new ArrayList<>();
        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return ds;
        StringBuilder sql = new StringBuilder("""
    SELECT kh.*, hs.MaBenhNhan, hs.MaHoSo, bn.HoTen
    FROM KeHoachDieuTri kh
    JOIN HoSoBenhNhan hs ON kh.MaHoSo = hs.MaHoSo
    JOIN BenhNhan bn ON hs.MaBenhNhan = bn.MaBenhNhan
    WHERE 1=1
    """);
        List<Object> params = new ArrayList<>();
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            sql.append(" AND (kh.MaKeHoach LIKE ? OR hs.MaBenhNhan LIKE ?)");
            params.add("%" + tuKhoa.trim() + "%");
            params.add("%" + tuKhoa.trim() + "%");
        }
        if (trangThai != null && !trangThai.trim().isEmpty() && !trangThai.equalsIgnoreCase("Tất cả trạng thái")) {
            sql.append(" AND kh.TrangThai = ?");
            params.add(trangThai.trim());
        }
        if (tuNgay != null) {
            sql.append(" AND kh.NgayBatDau >= ?");
            params.add(Date.valueOf(tuNgay));
        }
        if (denNgay != null) {
            sql.append(" AND kh.NgayKetThuc <= ?");
            params.add(Date.valueOf(denNgay));
        }
        sql.append(" ORDER BY kh.MaKeHoach ASC");
        try (PreparedStatement stmt = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) stmt.setObject(i + 1, params.get(i));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BenhNhan bn = new BenhNhan();
                    bn.setMaBenhNhan(rs.getString("MaBenhNhan"));
                    bn.setHoTen(rs.getString("HoTen"));

                    HoSoBenhNhan hs = new HoSoBenhNhan();
                    hs.setMaHoSo(rs.getString("MaHoSo"));
                    hs.setMaBenhNhan(bn);

                    ds.add(new KeHoachDieuTri(
                            rs.getString("MaKeHoach"),
                            hs,
                            rs.getString("ChanDoan"),
                            rs.getDate("NgayBatDau") != null ? rs.getDate("NgayBatDau").toLocalDate() : null,
                            rs.getDate("NgayKetThuc") != null ? rs.getDate("NgayKetThuc").toLocalDate() : null,
                            rs.getDouble("ChiPhiDuKien"),
                            rs.getString("TrangThai")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }
    public boolean themKeHoach(KeHoachDieuTri kh) {
        if (kh == null || kh.getMaHoSo() == null || kh.getMaHoSo().getMaHoSo() == null || kh.getMaHoSo().getMaHoSo().trim().isEmpty()) {
            return false;
        }
        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return false;
        String sql = """
    INSERT INTO KeHoachDieuTri
    (MaKeHoach, MaHoSo, ChanDoan, NgayBatDau,
     NgayKetThuc, ChiPhiDuKien, TrangThai)
    VALUES (?, ?, ?, ?, ?, ?, ?)
    """;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, kh.getMaKeHoach());
            stmt.setString(2, kh.getMaHoSo() != null ? kh.getMaHoSo().getMaHoSo() : null);
            stmt.setString(3, kh.getChanDoan());
            stmt.setDate(4, kh.getNgayBatDau() != null ? Date.valueOf(kh.getNgayBatDau()) : null);
            stmt.setDate(5, kh.getNgayKetThuc() != null ? Date.valueOf(kh.getNgayKetThuc()) : null);
            stmt.setBigDecimal(6, BigDecimal.valueOf(kh.getChiPhiDuKien()));
            stmt.setString(7, "Chưa thực hiện");
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean suaKeHoach(KeHoachDieuTri kh) {
        if (kh == null) return false;
        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return false;
        String sql = """
    UPDATE KeHoachDieuTri
    SET ChanDoan = ?,
        NgayBatDau = ?,
        NgayKetThuc = ?,
        ChiPhiDuKien = ?
    WHERE MaKeHoach = ?
    """;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, kh.getChanDoan());
            stmt.setDate(2, kh.getNgayBatDau() != null ? Date.valueOf(kh.getNgayBatDau()) : null);
            stmt.setDate(3, kh.getNgayKetThuc() != null ? Date.valueOf(kh.getNgayKetThuc()) : null);
            stmt.setBigDecimal(4, BigDecimal.valueOf(kh.getChiPhiDuKien()));
            stmt.setString(5, kh.getMaKeHoach());
        //   stmt.setString(6, kh.getTrangThai());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean xoaKeHoach(String maKeHoach) {
        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null || maKeHoach == null || maKeHoach.trim().isEmpty()) return false;
        String sqlXoaCT = "DELETE FROM ChiTietKeHoachDieuTri WHERE MaKeHoach = ?";
        String sqlXoaKH = "DELETE FROM KeHoachDieuTri WHERE MaKeHoach = ?";
        boolean autoCommit = true;
        try {
            autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            String sqlKiemTra = """
    SELECT COUNT(*)
    FROM ChiTietKeHoachDieuTri
    WHERE MaKeHoach = ?
      AND (
          SoLuongDaThucHien > 0
          OR TrangThai <> N'Chưa thực hiện'
      )
""";

            try (PreparedStatement ps = con.prepareStatement(sqlKiemTra)) {
                ps.setString(1, maKeHoach.trim());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        con.rollback();
                        return false;
                    }
                }
            }
            try (PreparedStatement psCT = con.prepareStatement(sqlXoaCT); PreparedStatement psKH = con.prepareStatement(sqlXoaKH)) {
                psCT.setString(1, maKeHoach);
                psCT.executeUpdate();
                psKH.setString(1, maKeHoach);
                int affected = psKH.executeUpdate();
                if (affected <= 0) {
                    con.rollback();
                    return false;
                }
                con.commit();
                return true;
            }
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
    public List<Map<String, Object>> getChiTietDichVuTheoMaKeHoach(String maKeHoach) {
        List<Map<String, Object>> ds = new ArrayList<>();

        if (maKeHoach == null || maKeHoach.trim().isEmpty()) {
            return ds;
        }

        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return ds;

        String sql = """
        SELECT
            ct.MaDV,
            dv.TenDV,
            ct.SoLuong,
            ct.SoLuongDaThucHien,
            ct.DonGia,
            ct.TrangThai,
            ct.GhiChu,
            (CAST(ct.SoLuong AS DECIMAL(18,2)) * ct.DonGia) AS ThanhTien
        FROM ChiTietKeHoachDieuTri ct
        JOIN DichVu dv ON ct.MaDV = dv.MaDV
        WHERE ct.MaKeHoach = ?
        ORDER BY ct.MaDV ASC
        """;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maKeHoach.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> item = new LinkedHashMap<>();

                    item.put("MaDV", rs.getString("MaDV"));
                    item.put("TenDV", rs.getString("TenDV"));
                    item.put("SoLuong", rs.getInt("SoLuong"));
                    item.put("SoLuongDaThucHien",
                            rs.getInt("SoLuongDaThucHien"));
                    item.put("DonGia", rs.getBigDecimal("DonGia"));
                    item.put("TrangThai", rs.getString("TrangThai"));
                    item.put("GhiChu", rs.getString("GhiChu"));
                    item.put("ThanhTien", rs.getBigDecimal("ThanhTien"));

                    ds.add(item);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ds;
    }
    public boolean themKeHoachVaChiTiet(KeHoachDieuTri kh, List<Map<String, Object>> danhSachDV) {
        if (kh == null || kh.getMaHoSo() == null || kh.getMaHoSo().getMaHoSo() == null || kh.getMaHoSo().getMaHoSo().trim().isEmpty() || danhSachDV == null || danhSachDV.isEmpty()) {
            return false;
        }
        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return false;
        String sqlKH = """
    INSERT INTO KeHoachDieuTri
    (MaKeHoach, MaHoSo, ChanDoan, NgayBatDau,
     NgayKetThuc, ChiPhiDuKien, TrangThai)
    VALUES (?, ?, ?, ?, ?, ?, ?)
    """;
        String sqlCT = "INSERT INTO ChiTietKeHoachDieuTri(MaKeHoach, MaDV, SoLuong, SoLuongDaThucHien, DonGia, TrangThai) VALUES (?, ?, ?, 0, ?, N'Chưa thực hiện')";
        boolean autoCommit = true;
        try {
            autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            BigDecimal tongChiPhi = tinhTongChiPhiDanhSach(danhSachDV);
            try (PreparedStatement stmt = con.prepareStatement(sqlKH)) {
                stmt.setString(1, kh.getMaKeHoach());
                stmt.setString(2, kh.getMaHoSo() != null ? kh.getMaHoSo().getMaHoSo() : null);
                stmt.setString(3, kh.getChanDoan());
                stmt.setDate(4, kh.getNgayBatDau() != null ? Date.valueOf(kh.getNgayBatDau()) : null);
                stmt.setDate(5, kh.getNgayKetThuc() != null ? Date.valueOf(kh.getNgayKetThuc()) : null);
                stmt.setBigDecimal(6, tongChiPhi);
                stmt.setString(7, "Chưa thực hiện");
                stmt.executeUpdate();
            }
            ghiChiTietBatch(con, sqlCT, kh.getMaKeHoach(), danhSachDV);
            con.commit();
            return true;
        } catch (SQLException | IllegalArgumentException e) {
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
    public boolean suaKeHoachVaChiTiet(
            KeHoachDieuTri kh,
            List<Map<String, Object>> danhSachDV
    ) {
        if (kh == null || danhSachDV == null || danhSachDV.isEmpty()) {
            return false;
        }

        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return false;

        boolean autoCommit = true;

        try {
            autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);

            // 1. Kiểm tra danh sách dịch vụ gửi lên, không cho trùng mã dịch vụ.
            Map<String, Map<String, Object>> dsMoi = new LinkedHashMap<>();

            for (Map<String, Object> item : danhSachDV) {
                if (item == null || item.get("MaDV") == null) {
                    throw new SQLException("Thông tin dịch vụ không hợp lệ.");
                }

                String maDV = String.valueOf(item.get("MaDV")).trim();

                if (maDV.isEmpty()) {
                    throw new SQLException("Mã dịch vụ không được để trống.");
                }

                if (dsMoi.containsKey(maDV)) {
                    throw new SQLException("Dịch vụ " + maDV + " bị trùng trong kế hoạch.");
                }

                int soLuong = parseSoLuongHopLe(item.get("SoLuong"));
                BigDecimal donGia = parseDonGiaHopLe(item.get("DonGia"));

                item.put("MaDV", maDV);
                item.put("SoLuong", soLuong);
                item.put("DonGia", donGia);

                dsMoi.put(maDV, item);
            }

            // 2. Đọc các dịch vụ hiện có trong kế hoạch.
            Map<String, Integer> soLuongDaThucHienCu = new LinkedHashMap<>();
            Map<String, String> trangThaiCu = new LinkedHashMap<>();

            String sqlDocCT = """
            SELECT MaDV, SoLuongDaThucHien, TrangThai
            FROM ChiTietKeHoachDieuTri
            WHERE MaKeHoach = ?
        """;

            try (PreparedStatement ps = con.prepareStatement(sqlDocCT)) {
                ps.setString(1, kh.getMaKeHoach());

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String maDV = rs.getString("MaDV");

                        soLuongDaThucHienCu.put(
                                maDV,
                                rs.getInt("SoLuongDaThucHien")
                        );

                        trangThaiCu.put(
                                maDV,
                                rs.getString("TrangThai")
                        );
                    }
                }
            }

            // 3. Cập nhật những dịch vụ đã tồn tại.
            String sqlCapNhatCT = """
    UPDATE ChiTietKeHoachDieuTri
    SET SoLuong = ?,
        DonGia = CASE
            WHEN SoLuongDaThucHien = 0 THEN ?
            ELSE DonGia
        END,
        TrangThai = CASE
            WHEN TrangThai = N'Đã hủy' THEN TrangThai
            WHEN SoLuongDaThucHien = 0 THEN N'Chưa thực hiện'
            WHEN SoLuongDaThucHien < ? THEN N'Đang thực hiện'
            ELSE N'Hoàn thành'
        END
    WHERE MaKeHoach = ?
      AND MaDV = ?
      AND SoLuongDaThucHien <= ?
""";

            for (String maDV : soLuongDaThucHienCu.keySet()) {
                Map<String, Object> item = dsMoi.get(maDV);

                if (item == null) {
                    int daThucHien = soLuongDaThucHienCu.get(maDV);
                    String trangThai = trangThaiCu.get(maDV);

                    // Không cho xóa dịch vụ đã thực hiện hoặc đang thực hiện.
                    if (daThucHien > 0
                            || !"Chưa thực hiện".equals(trangThai)) {
                        if (!"Đã hủy".equals(trangThai)) {
                            throw new SQLException(
                                    "Không thể xóa dịch vụ " + maDV
                                            + " vì dịch vụ đã bắt đầu thực hiện."
                            );
                        }
                        // Dịch vụ đã hủy được giữ lại để bảo toàn lịch sử.
                        continue;
                    }

                    // Chỉ xóa dịch vụ chưa thực hiện lần nào.
                    String sqlXoa = """
                    DELETE FROM ChiTietKeHoachDieuTri
                    WHERE MaKeHoach = ? AND MaDV = ?
                """;

                    try (PreparedStatement ps = con.prepareStatement(sqlXoa)) {
                        ps.setString(1, kh.getMaKeHoach());
                        ps.setString(2, maDV);
                        ps.executeUpdate();
                    }

                    continue;
                }

                int soLuongMoi = parseSoLuongHopLe(item.get("SoLuong"));
                BigDecimal donGiaMoi = parseDonGiaHopLe(item.get("DonGia"));
                int daThucHien = soLuongDaThucHienCu.get(maDV);

                if (soLuongMoi < daThucHien) {
                    throw new SQLException(
                            "Số lượng dự kiến của dịch vụ " + maDV
                                    + " không được nhỏ hơn số lượng đã thực hiện ("
                                    + daThucHien + ")."
                    );
                }

                try (PreparedStatement ps = con.prepareStatement(sqlCapNhatCT)) {
                    ps.setInt(1, soLuongMoi);
                    ps.setBigDecimal(2, donGiaMoi);
                    ps.setInt(3, soLuongMoi);
                    ps.setString(4, kh.getMaKeHoach());
                    ps.setString(5, maDV);
                    ps.setInt(6, soLuongMoi);

                    int affected = ps.executeUpdate();

                    if (affected <= 0) {
                        throw new SQLException(
                                "Không thể cập nhật dịch vụ " + maDV + "."
                        );
                    }
                }
            }

            // 4. Thêm những dịch vụ mới chưa có trong kế hoạch.
            String sqlThemCT = """
            INSERT INTO ChiTietKeHoachDieuTri
                (MaKeHoach, MaDV, SoLuong, SoLuongDaThucHien, DonGia, TrangThai)
            VALUES (?, ?, ?, 0, ?, N'Chưa thực hiện')
        """;

            try (PreparedStatement ps = con.prepareStatement(sqlThemCT)) {
                for (String maDV : dsMoi.keySet()) {
                    if (soLuongDaThucHienCu.containsKey(maDV)) {
                        continue;
                    }

                    Map<String, Object> item = dsMoi.get(maDV);

                    ps.setString(1, kh.getMaKeHoach());
                    ps.setString(2, maDV);
                    ps.setInt(3, parseSoLuongHopLe(item.get("SoLuong")));
                    ps.setBigDecimal(4, parseDonGiaHopLe(item.get("DonGia")));

                    ps.addBatch();
                }

                ps.executeBatch();
            }

            // 5. Cập nhật thông tin chung của kế hoạch.
            String sqlKH = """
    UPDATE KeHoachDieuTri
    SET ChanDoan = ?,
        NgayBatDau = ?,
        NgayKetThuc = ?
    WHERE MaKeHoach = ?
""";

            try (PreparedStatement ps = con.prepareStatement(sqlKH)) {
                ps.setString(1, kh.getChanDoan());
                ps.setDate(2, kh.getNgayBatDau() != null
                        ? Date.valueOf(kh.getNgayBatDau()) : null);
                ps.setDate(3, kh.getNgayKetThuc() != null
                        ? Date.valueOf(kh.getNgayKetThuc()) : null);
                ps.setString(4, kh.getMaKeHoach());

                if (ps.executeUpdate() <= 0) {
                    throw new SQLException("Không tìm thấy kế hoạch điều trị.");
                }
            }


            // 6. Tính lại tổng chi phí từ các dịch vụ đang được lưu.
            String sqlTong = """
            SELECT COALESCE(SUM(
                CAST(SoLuong AS DECIMAL(18,2)) * DonGia
            ), 0) AS TongChiPhi
            FROM ChiTietKeHoachDieuTri
            WHERE MaKeHoach = ?
        """;

            BigDecimal tongChiPhi;

            try (PreparedStatement ps = con.prepareStatement(sqlTong)) {
                ps.setString(1, kh.getMaKeHoach());

                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    tongChiPhi = rs.getBigDecimal("TongChiPhi");
                }
            }

            String sqlCapNhatChiPhi = """
            UPDATE KeHoachDieuTri
            SET ChiPhiDuKien = ?
            WHERE MaKeHoach = ?
        """;

            try (PreparedStatement ps = con.prepareStatement(sqlCapNhatChiPhi)) {
                ps.setBigDecimal(1, tongChiPhi);
                ps.setString(2, kh.getMaKeHoach());
                ps.executeUpdate();
            }


            con.commit();
            return true;

        } catch (SQLException | IllegalArgumentException e) {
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
    private BigDecimal tinhTongChiPhiDanhSach(List<Map<String, Object>> danhSachDV) {
        BigDecimal tong = BigDecimal.ZERO;
        for (Map<String, Object> item : danhSachDV) {
            if (item == null) continue;
            int soLuong = parseSoLuongHopLe(item.get("SoLuong"));
            BigDecimal donGia = parseDonGiaHopLe(item.get("DonGia"));
            tong = tong.add(donGia.multiply(BigDecimal.valueOf(soLuong)));
        }
        return tong;
    }

    private void ghiChiTietBatch(
            Connection con,
            String sqlCT,
            String maKeHoach,
            List<Map<String, Object>> danhSachDV
    ) throws SQLException {

        try (PreparedStatement psCT = con.prepareStatement(sqlCT)) {
            for (Map<String, Object> item : danhSachDV) {

                if (item == null) {
                    throw new SQLException("Chi tiết dịch vụ không hợp lệ.");
                }

                String maDV = item.get("MaDV") != null
                        ? String.valueOf(item.get("MaDV")).trim()
                        : "";

                if (maDV.isEmpty()) {
                    throw new SQLException("Mã dịch vụ không được để trống.");
                }

                int soLuong = parseSoLuongHopLe(item.get("SoLuong"));
                BigDecimal donGia = parseDonGiaHopLe(item.get("DonGia"));

                psCT.setString(1, maKeHoach);
                psCT.setString(2, maDV);
                psCT.setInt(3, soLuong);
                psCT.setBigDecimal(4, donGia);

                psCT.addBatch();
            }

            psCT.executeBatch();
        }
    }

    private int parseSoLuongHopLe(Object raw) {
        if (raw == null) return 1;
        try {
            int sl = Integer.parseInt(String.valueOf(raw).trim());
            return sl > 0 ? sl : 1;
        } catch (NumberFormatException e) {
            return 1;
        }
    }
    private BigDecimal parseDonGiaHopLe(Object raw) {
        if (raw == null) return BigDecimal.ZERO;
        try {
            String value = String.valueOf(raw).trim().replaceAll("[^0-9,.-]", "");
            if (value.isEmpty()) return BigDecimal.ZERO;
            if (value.contains(",") && value.contains(".")) {
                if (value.lastIndexOf(",") > value.lastIndexOf(".")) {
                    value = value.replace(".", "").replace(",", ".");
                } else {
                    value = value.replace(",", "");
                }
            } else if (value.contains(",")) {
                value = value.replace(",", ".");
            }
            BigDecimal gia = new BigDecimal(value);
            return gia.signum() >= 0 ? gia : BigDecimal.ZERO;
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
    public List<KeHoachDieuTri> getKeHoachTheoMaBenhNhan(String maBenhNhan) {
        List<KeHoachDieuTri> ds = new ArrayList<>();
        if (maBenhNhan == null || maBenhNhan.trim().isEmpty()) return ds;
        String sql = """
    SELECT kh.*, hs.MaBenhNhan, hs.MaHoSo, bn.HoTen
    FROM KeHoachDieuTri kh
    JOIN HoSoBenhNhan hs ON kh.MaHoSo = hs.MaHoSo
    JOIN BenhNhan bn ON hs.MaBenhNhan = bn.MaBenhNhan
    WHERE hs.MaBenhNhan = ?
    ORDER BY kh.NgayBatDau DESC
    """;
        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return ds;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, maBenhNhan.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BenhNhan bn = new BenhNhan();
                    bn.setMaBenhNhan(rs.getString("MaBenhNhan"));
                    bn.setHoTen(rs.getString("HoTen"));

                    HoSoBenhNhan hs = new HoSoBenhNhan();
                    hs.setMaHoSo(rs.getString("MaHoSo"));
                    hs.setMaBenhNhan(bn);

                    ds.add(new KeHoachDieuTri(
                            rs.getString("MaKeHoach"),
                            hs,
                            rs.getString("ChanDoan"),
                            rs.getDate("NgayBatDau") != null
                                    ? rs.getDate("NgayBatDau").toLocalDate() : null,
                            rs.getDate("NgayKetThuc") != null
                                    ? rs.getDate("NgayKetThuc").toLocalDate() : null,
                            rs.getDouble("ChiPhiDuKien"),
                            rs.getString("TrangThai")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }
    public List<DichVu> getDichVuTuLichHenTheoKeHoachVaHoSo(
            String maHoSo, String maKeHoach) {

        List<DichVu> ds = new ArrayList<>();

        String sql = """
        SELECT DISTINCT dv.MaDV, dv.TenDV, dv.DonGia,
               dv.ThoiGianDuKien, dv.TrangThai
        FROM HoSoBenhNhan hs
        JOIN LichHen lh ON lh.MaHoSo = hs.MaHoSo
        JOIN KeHoachDieuTri kh ON kh.MaHoSo = hs.MaHoSo
        JOIN DichVu dv ON lh.MaDichVu = dv.MaDV
        WHERE hs.MaHoSo = ?
          AND kh.MaKeHoach = ?
          AND lh.TrangThai NOT IN (N'Hủy', N'Không đến')
        ORDER BY dv.MaDV
        """;

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maHoSo);
            ps.setString(2, maKeHoach);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DichVu dv = new DichVu();
                    dv.setMaDV(rs.getString("MaDV"));
                    dv.setTenDV(rs.getString("TenDV"));
                    dv.setDonGia(rs.getDouble("DonGia"));
                    dv.setThoiGianDuKien(rs.getString("ThoiGianDuKien"));
                    dv.setTrangThai(rs.getString("TrangThai"));

                    ds.add(dv);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ds;
    }
    public String sinhMaKeHoachMoi() {
        String sql = "SELECT MAX(CAST(RIGHT(MaKeHoach, 4) AS INT)) AS MaxMa FROM KeHoachDieuTri";
        try (Connection con = ConnectDB.getInstance().getConnection(); PreparedStatement stmt = con.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                int maxMa = rs.getInt("MaxMa");
                int so = rs.wasNull() ? 1 : maxMa + 1;
                if (so > 9999) return null;
                return String.format("KH%04d", so);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public boolean capNhatTienDoVaTrangThaiKeHoach(
            String maKeHoach,
            String maDV,
            int soLuongDaThucHien
    ) {
        if (maKeHoach == null || maDV == null
                || maKeHoach.trim().isEmpty()
                || maDV.trim().isEmpty()
                || soLuongDaThucHien < 0) {
            return false;
        }

        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return false;

        boolean autoCommit = true;

        try {
            autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);

            String sqlCT = """
            UPDATE ChiTietKeHoachDieuTri
            SET SoLuongDaThucHien = ?,
                TrangThai = CASE
                    WHEN ? = 0 THEN N'Chưa thực hiện'
                    WHEN ? < SoLuong THEN N'Đang thực hiện'
                    ELSE N'Hoàn thành'
                END
            WHERE MaKeHoach = ?
              AND MaDV = ?
              AND TrangThai <> N'Đã hủy'
              AND ? <= SoLuong
        """;

            try (PreparedStatement ps = con.prepareStatement(sqlCT)) {
                ps.setInt(1, soLuongDaThucHien);
                ps.setInt(2, soLuongDaThucHien);
                ps.setInt(3, soLuongDaThucHien);
                ps.setString(4, maKeHoach.trim());
                ps.setString(5, maDV.trim());
                ps.setInt(6, soLuongDaThucHien);

                if (ps.executeUpdate() <= 0) {
                    con.rollback();
                    return false;
                }
            }

            if (!capNhatTrangThaiKeHoachTheoTienDo(
                    con, maKeHoach.trim())) {
                throw new SQLException(
                        "Không thể cập nhật trạng thái kế hoạch."
                );
            }

            con.commit();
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
    private boolean capNhatTrangThaiKeHoachTheoTienDo(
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
                    CASE WHEN TrangThai = N'Đã hủy'
                         THEN 1 ELSE 0 END
                ) = COUNT(*)
                    THEN N'Đã hủy'
                WHEN SUM(
                    CASE WHEN TrangThai NOT IN (N'Hoàn thành', N'Đã hủy')
                         THEN 1 ELSE 0 END
                ) = 0
                    THEN N'Hoàn thành'
                WHEN SUM(
                    CASE WHEN TrangThai IN (N'Đang thực hiện', N'Hoàn thành')
                         THEN 1 ELSE 0 END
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
    public List<DichVu> getDichVuTheoMaHoSo(String maHoSo) {
        List<DichVu> ds = new ArrayList<>();

        if (maHoSo == null || maHoSo.trim().isEmpty()) {
            return ds;
        }

        String sql = """
        SELECT DISTINCT
            dv.MaDV, dv.TenDV, dv.DonGia,
            dv.ThoiGianDuKien, dv.TrangThai
        FROM HoSoBenhNhan hs
        JOIN LichHen lh ON lh.MaHoSo = hs.MaHoSo
        JOIN DichVu dv ON lh.MaDichVu = dv.MaDV
        WHERE hs.MaHoSo = ?
          AND lh.TrangThai NOT IN (N'Hủy', N'Không đến')
        ORDER BY dv.MaDV
        """;

        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return ds;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHoSo.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new DichVu(
                            rs.getString("MaDV"),
                            rs.getString("TenDV"),
                            rs.getDouble("DonGia"),
                            rs.getString("ThoiGianDuKien"),
                            rs.getString("TrangThai")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ds;
    }
    public String getMaKeHoachTheoMaHoSo(String maHoSo) {
        String sql = """
        SELECT MaKeHoach
        FROM KeHoachDieuTri
        WHERE MaHoSo = ?
        """;

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maHoSo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("MaKeHoach");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
}

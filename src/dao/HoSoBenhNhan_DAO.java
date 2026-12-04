package dao;

import connectDB.ConnectDB;
import model.HoSoBenhNhan;
import model.BenhNhan;
import model.NhanVien;


import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HoSoBenhNhan_DAO {

    // ================= LẤY TẤT CẢ HỒ SƠ BỆNH NHÂN =================
    public List<HoSoBenhNhan> getAllHoSoBenhNhan() {
        List<HoSoBenhNhan> list = new ArrayList<>();

        String sql = """
        SELECT hs.*,
               bn.HoTen AS TenBenhNhan,
               nv.HoTen AS TenNhanVien
        FROM HoSoBenhNhan hs
        JOIN BenhNhan bn ON hs.MaBenhNhan = bn.MaBenhNhan
        LEFT JOIN NhanVien nv ON hs.MaNV = nv.MaNV
        """;

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(docHoSoBenhNhan(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // ================= TÌM KIẾM HỒ SƠ BỆNH NHÂN =================
    public ArrayList<HoSoBenhNhan> timKiemHoSoBenhNhan(String tuKhoa) {
        ArrayList<HoSoBenhNhan> dsHoSo = new ArrayList<>();

        if (tuKhoa == null) {
            tuKhoa = "";
        }

        String sql = """
        SELECT hs.*,
               bn.HoTen AS TenBenhNhan,
               nv.HoTen AS TenNhanVien
        FROM HoSoBenhNhan hs
        JOIN BenhNhan bn ON hs.MaBenhNhan = bn.MaBenhNhan
        LEFT JOIN NhanVien nv ON hs.MaNV = nv.MaNV
        WHERE hs.MaHoSo LIKE ?
           OR hs.MaBenhNhan LIKE ?
           OR bn.HoTen LIKE ?
           OR hs.MaNV LIKE ?
           OR nv.HoTen LIKE ?
        """;

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String keyword = "%" + tuKhoa.trim() + "%";

            for (int i = 1; i <= 5; i++) {
                ps.setString(i, keyword);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dsHoSo.add(docHoSoBenhNhan(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return dsHoSo;
    }

    // ================= THÊM HỒ SƠ BỆNH NHÂN =================
    public boolean insert(HoSoBenhNhan hs) {
        if (hs == null) {
            return false;
        }

        if (hs.getMaBenhNhan() == null
                || hs.getMaBenhNhan().getMaBenhNhan() == null
                || hs.getMaBenhNhan().getMaBenhNhan().trim().isEmpty()) {
            return false;
        }

        if (hs.getMaNV() == null
                || hs.getMaNV().getMaNV() == null
                || hs.getMaNV().getMaNV().trim().isEmpty()) {
            return false;
        }

        if (hs.getNgayKham() == null) {
            return false;
        }

        if (hs.getNgayKham().isAfter(java.time.LocalDate.now())) {
            return false;
        }

        if (hs.getTinhTrangRangMieng() == null
                || hs.getTinhTrangRangMieng().trim().isEmpty()
                || hs.getChanDoan() == null
                || hs.getChanDoan().trim().isEmpty()
                || hs.getPhuongPhapDieuTri() == null
                || hs.getPhuongPhapDieuTri().trim().isEmpty()) {
            return false;
        }

        String maMoi = sinhMaHoSoMoi();

        if (maMoi == null || maMoi.trim().isEmpty()) {
            return false;
        }

        String sql =
                "INSERT INTO HoSoBenhNhan "
                        + "(MaHoSo, MaBenhNhan, MaNV, NgayKham, "
                        + "TinhTrangRangMieng, ChanDoan, PhuongPhapDieuTri, "
                        + "TienSuBenh, DiUng, BenhLyNen, NguoiLienHe, SoDTNLH, GhiChu) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (
                Connection con = ConnectDB.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
        ) {
            ps.setString(1, maMoi);
            ps.setString(2, hs.getMaBenhNhan().getMaBenhNhan().trim());
            ps.setString(3, hs.getMaNV().getMaNV().trim());
            ps.setDate(4, Date.valueOf(hs.getNgayKham()));

            ps.setString(5, hs.getTinhTrangRangMieng().trim());
            ps.setString(6, hs.getChanDoan().trim());
            ps.setString(7, hs.getPhuongPhapDieuTri().trim());

            ps.setString(8, hs.getTienSuBenh());
            ps.setString(9, hs.getDiUng());
            ps.setString(10, hs.getBenhLyNen());
            ps.setString(11, hs.getNguoiLienHe());
            ps.setString(12, hs.getSoDTNLH());
            ps.setString(13, hs.getGhiChu());
            int rows = ps.executeUpdate();

            if (rows > 0) {
                hs.setMaHoSo(maMoi);
                return true;
            }

            return false;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================= CẬP NHẬT HỒ SƠ BỆNH NHÂN =================
    public boolean update(HoSoBenhNhan hs) {

        if (hs == null || hs.getMaHoSo() == null
                || hs.getMaHoSo().trim().isEmpty()) {
            return false;
        }

        if (hs.getMaBenhNhan() == null
                || hs.getMaBenhNhan().getMaBenhNhan() == null
                || hs.getMaBenhNhan().getMaBenhNhan().trim().isEmpty()) {
            return false;
        }

        if (hs.getMaNV() == null
                || hs.getMaNV().getMaNV() == null
                || hs.getMaNV().getMaNV().trim().isEmpty()) {
            return false;
        }

        String sql = "UPDATE HoSoBenhNhan SET "
                + "MaBenhNhan = ?, MaNV = ?, NgayKham = ?, "
                + "TinhTrangRangMieng = ?, ChanDoan = ?, PhuongPhapDieuTri = ?, "
                + "TienSuBenh = ?, DiUng = ?, BenhLyNen = ?, "
                + "NguoiLienHe = ?, SoDTNLH = ?, GhiChu = ? "
                + "WHERE MaHoSo = ?";

        Connection con = ConnectDB.getConnection();

        if (con == null) {
            return false;
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hs.getMaBenhNhan().getMaBenhNhan());
            ps.setString(2, hs.getMaNV().getMaNV());
            ps.setDate(3, Date.valueOf(hs.getNgayKham()));

            ps.setString(4, hs.getTinhTrangRangMieng().trim());
            ps.setString(5, hs.getChanDoan().trim());
            ps.setString(6, hs.getPhuongPhapDieuTri().trim());

            ps.setString(7, hs.getTienSuBenh());
            ps.setString(8, hs.getDiUng());
            ps.setString(9, hs.getBenhLyNen());
            ps.setString(10, hs.getNguoiLienHe());
            ps.setString(11, hs.getSoDTNLH());
            ps.setString(12, hs.getGhiChu());

            ps.setString(13, hs.getMaHoSo().trim());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================= XÓA HỒ SƠ BỆNH NHÂN =================
    public boolean delete(String maHoSo) {

        if (maHoSo == null || maHoSo.trim().isEmpty()) {
            return false;
        }

        String sql = "DELETE FROM HoSoBenhNhan WHERE MaHoSo = ?";

        Connection con = ConnectDB.getConnection();

        if (con == null) {
            return false;
        }

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maHoSo.trim());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================= SINH MÃ HỒ SƠ MỚI =================
    public String sinhMaHoSoMoi() {
        String sql =
                "SELECT ISNULL(MAX(CAST(RIGHT(MaHoSo, 4) AS INT)), 0) + 1 "
                        + "FROM HoSoBenhNhan "
                        + "WHERE MaHoSo LIKE 'HS[0-9][0-9][0-9][0-9]'";

        try (
                Connection con = ConnectDB.getInstance().getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            if (rs.next()) {
                int so = rs.getInt(1);

                if (so > 9999) {
                    return null;
                }

                return String.format("HS%04d", so);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }
    public ArrayList<HoSoBenhNhan> getHoSoTheoMaBenhNhan(String maBenhNhan) {
        ArrayList<HoSoBenhNhan> dsHoSo = new ArrayList<>();

        if (maBenhNhan == null || maBenhNhan.trim().isEmpty()) {
            return dsHoSo;
        }

        String sql = """
        SELECT hs.*,
               bn.HoTen AS TenBenhNhan,
               nv.HoTen AS TenNhanVien
        FROM HoSoBenhNhan hs
        JOIN BenhNhan bn ON hs.MaBenhNhan = bn.MaBenhNhan
        LEFT JOIN NhanVien nv ON hs.MaNV = nv.MaNV
        WHERE hs.MaBenhNhan = ?
        ORDER BY hs.NgayKham DESC
        """;

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maBenhNhan.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    dsHoSo.add(docHoSoBenhNhan(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return dsHoSo;
    }
    // ================= KIỂM TRA DỮ LIỆU =================
    private boolean kiemTraDuLieu(HoSoBenhNhan hs) {

        if (hs.getMaBenhNhan() == null
                || hs.getMaBenhNhan().getMaBenhNhan() == null
                || hs.getMaBenhNhan().getMaBenhNhan().trim().isEmpty()) {
            return false;
        }

// Kiểm tra nhân viên
        if (hs.getMaNV() == null
                || hs.getMaNV().getMaNV() == null
                || hs.getMaNV().getMaNV().trim().isEmpty()) {
            return false;
        }

        if (hs.getNgayKham() == null) {
            return false;
        }

        if (hs.getNgayKham().isAfter(LocalDate.now())) {
            return false;
        }

        if (hs.getTinhTrangRangMieng() == null
                || hs.getTinhTrangRangMieng().trim().isEmpty()) {
            return false;
        }

        if (hs.getChanDoan() == null || hs.getChanDoan().trim().isEmpty()) {
            return false;
        }

        if (hs.getPhuongPhapDieuTri() == null
                || hs.getPhuongPhapDieuTri().trim().isEmpty()) {
            return false;
        }

        return true;
    }

    // ================= ĐỌC DỮ LIỆU TỪ RESULTSET =================
    private HoSoBenhNhan docHoSoBenhNhan(ResultSet rs) throws SQLException {

        Date ngaySQL = rs.getDate("NgayKham");

        BenhNhan bn = new BenhNhan();
        bn.setMaBenhNhan(rs.getString("MaBenhNhan"));
        bn.setHoTen(rs.getString("TenBenhNhan"));

        NhanVien nhanVien = new NhanVien();

        String maNV = rs.getString("MaNV");
        nhanVien.setMaNV(maNV != null ? maNV.trim() : null);
        nhanVien.setHoTen(rs.getString("TenNhanVien"));

        return new HoSoBenhNhan(
                rs.getString("MaHoSo").trim(),
                bn,
                nhanVien,
                ngaySQL != null ? ngaySQL.toLocalDate() : null,
                rs.getString("TinhTrangRangMieng"),
                rs.getString("ChanDoan"),
                rs.getString("PhuongPhapDieuTri"),
                rs.getString("TienSuBenh"),
                rs.getString("DiUng"),
                rs.getString("BenhLyNen"),
                rs.getString("NguoiLienHe"),
                rs.getString("SoDTNLH"),
                rs.getString("GhiChu")
        );
    }
    public List<HoSoBenhNhan> getHoSoChuaCoKeHoach() {
        List<HoSoBenhNhan> ds = new ArrayList<>();

        String sql = """
        SELECT hs.*,
               bn.HoTen AS TenBenhNhan,
               nv.HoTen AS TenNhanVien
        FROM HoSoBenhNhan hs
        JOIN BenhNhan bn ON hs.MaBenhNhan = bn.MaBenhNhan
        LEFT JOIN NhanVien nv ON hs.MaNV = nv.MaNV
        WHERE NOT EXISTS (
            SELECT 1
            FROM KeHoachDieuTri kh
            WHERE kh.MaHoSo = hs.MaHoSo
        )
        ORDER BY hs.NgayKham DESC
        """;

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ds.add(docHoSoBenhNhan(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ds;
    }
}
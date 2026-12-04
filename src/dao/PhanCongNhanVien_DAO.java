package dao;

import connectDB.ConnectDB;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PhanCongNhanVien_DAO {

    public static class LichTrucDTO {
        public String maPhanCong;
        public String maNV;
        public String tenNV;
        public String chucVu;
        public String caLamViec;
        public String trangThai;
        public String ghiChu;

        public LichTrucDTO(String maPhanCong, String maNV, String tenNV, String chucVu,
                           String caLamViec, String trangThai, String ghiChu) {
            this.maPhanCong = maPhanCong;
            this.maNV = maNV;
            this.tenNV = tenNV;
            this.chucVu = chucVu;
            this.caLamViec = caLamViec;
            this.trangThai = trangThai;
            this.ghiChu = ghiChu;
        }
    }

    public List<LichTrucDTO> getDanhSachNhanVienTrongCa(LocalDate ngayPhanCong, String caFilter) {
        List<LichTrucDTO> ds = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "SELECT llv.MaPhanCong, nv.MaNV, nv.HoTen, nv.ChucVu, llv.CaLamViec, llv.TrangThai, ISNULL(llv.GhiChu, N'') AS GhiChu " +
            "FROM LichLamViec llv " +
            "JOIN NhanVien nv ON llv.MaNhanVien = nv.MaNV " +
            "WHERE llv.NgayPhanCong = ? "
        );

        boolean locTheoCa = caFilter != null && !caFilter.equalsIgnoreCase("Tất cả");
        if (locTheoCa) {
            sql.append("AND llv.CaLamViec = ? ");
        }
        sql.append("ORDER BY llv.CaLamViec ASC, nv.MaNV ASC");

        try {
            Connection con = ConnectDB.getInstance().getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
                ps.setDate(1, Date.valueOf(ngayPhanCong));
                if (locTheoCa) {
                    ps.setString(2, caFilter);
                }

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ds.add(new LichTrucDTO(
                            rs.getString("MaPhanCong"),
                            rs.getString("MaNV"),
                            rs.getString("HoTen"),
                            rs.getString("ChucVu"),
                            rs.getString("CaLamViec"),
                            rs.getString("TrangThai"),
                            rs.getString("GhiChu")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ds;
    }
}
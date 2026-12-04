package dao;

import connectDB.ConnectDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ChiTietKeHoachDieuTri_DAO {
    public boolean capNhatSoLuongDaThucHien(String maKeHoach, String maDV, int soLuongDaThucHien) {
        if (maKeHoach == null || maDV == null || maKeHoach.trim().isEmpty() || maDV.trim().isEmpty() || soLuongDaThucHien < 0) {
            return false;
        }

        Connection con = ConnectDB.getInstance().getConnection();
        if (con == null) return false;

        String sql = """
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

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, soLuongDaThucHien);
            ps.setInt(2, soLuongDaThucHien);
            ps.setInt(3, soLuongDaThucHien);
            ps.setString(4, maKeHoach.trim());
            ps.setString(5, maDV.trim());
            ps.setInt(6, soLuongDaThucHien);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}

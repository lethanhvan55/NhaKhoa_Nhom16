
package dao;

import model.VatTu;
import connectDB.ConnectDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class VatTuDAO {

    // Đọc dữ liệu vật tư từ ResultSet
    private VatTu docDuLieu(ResultSet rs) throws SQLException {
        VatTu vt = new VatTu();

        vt.setMaVT(rs.getString("MaVT").trim());
        vt.setTenVatTu(rs.getString("TenVatTu"));
        vt.setDonViTinh(rs.getString("DonViTinh"));
        vt.setSoLuongTon(rs.getInt("SoLuongTon"));
        vt.setSoLuongToiThieu(rs.getInt("SoLuongToiThieu"));

        Date hsd = rs.getDate("HanSuDung");
        vt.setHanSuDung(hsd != null ? hsd.toLocalDate() : null);

        vt.setHinhAnh(rs.getString("HinhAnh"));
        vt.setMoTa(rs.getString("MoTa"));

        return vt;
    }

    // 1. Lấy toàn bộ danh sách vật tư
    public List<VatTu> getAll() throws SQLException {
        List<VatTu> danhSach = new ArrayList<>();

        String sql = "SELECT MaVT, TenVatTu, DonViTinh, SoLuongTon, "
                + "SoLuongToiThieu, HanSuDung, HinhAnh, MoTa "
                + "FROM VatTu";

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                danhSach.add(docDuLieu(rs));
            }
        }

        return danhSach;
    }

    // 2. Lấy vật tư theo mã
    public VatTu getById(String maVT) throws SQLException {
        String sql = "SELECT MaVT, TenVatTu, DonViTinh, SoLuongTon, "
                + "SoLuongToiThieu, HanSuDung, HinhAnh, MoTa "
                + "FROM VatTu WHERE MaVT = ?";

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maVT);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return docDuLieu(rs);
                }
            }
        }

        return null;
    }

    // 3. Thêm vật tư
    public boolean insert(VatTu vt) throws SQLException {
        String sql = "INSERT INTO VatTu "
                + "(MaVT, TenVatTu, DonViTinh, SoLuongTon, "
                + "SoLuongToiThieu, HanSuDung, HinhAnh, MoTa) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, vt.getMaVT());
            ps.setString(2, vt.getTenVatTu());
            ps.setString(3, vt.getDonViTinh());
            ps.setInt(4, vt.getSoLuongTon());
            ps.setInt(5, vt.getSoLuongToiThieu());

            if (vt.getHanSuDung() != null) {
                ps.setDate(6, Date.valueOf(vt.getHanSuDung()));
            } else {
                ps.setNull(6, java.sql.Types.DATE);
            }

            ps.setString(7, vt.getHinhAnh());
            ps.setString(8, vt.getMoTa());

            return ps.executeUpdate() > 0;
        }
    }

    // 4. Cập nhật vật tư
    public boolean update(VatTu vt) throws SQLException {
        String sql = "UPDATE VatTu SET "
                + "TenVatTu = ?, DonViTinh = ?, SoLuongTon = ?, "
                + "SoLuongToiThieu = ?, HanSuDung = ?, "
                + "HinhAnh = ?, MoTa = ? "
                + "WHERE MaVT = ?";

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, vt.getTenVatTu());
            ps.setString(2, vt.getDonViTinh());
            ps.setInt(3, vt.getSoLuongTon());
            ps.setInt(4, vt.getSoLuongToiThieu());

            if (vt.getHanSuDung() != null) {
                ps.setDate(5, Date.valueOf(vt.getHanSuDung()));
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }

            ps.setString(6, vt.getHinhAnh());
            ps.setString(7, vt.getMoTa());
            ps.setString(8, vt.getMaVT());

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Xóa vật tư
    public boolean delete(String maVT) throws SQLException {
        String sql = "DELETE FROM VatTu WHERE MaVT = ?";

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, maVT);

            return ps.executeUpdate() > 0;
        }
    }

    // 6. Tìm kiếm vật tư
    public List<VatTu> timKiem(
            String ma,
            String ten,
            String danhMuc,
            String trangThai
    ) throws SQLException {

        List<VatTu> danhSach = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
                "SELECT MaVT, TenVatTu, DonViTinh, SoLuongTon, "
                        + "SoLuongToiThieu, HanSuDung, HinhAnh, MoTa "
                        + "FROM VatTu WHERE 1=1 "
        );

        // Tìm mã hoặc tên vật tư
        boolean coMa = ma != null && !ma.trim().isEmpty();
        boolean coTen = ten != null && !ten.trim().isEmpty();

        if (coMa || coTen) {
            sql.append(" AND (");

            if (coMa) {
                sql.append("LTRIM(RTRIM(MaVT)) LIKE ? ");
            }

            if (coTen) {
                if (coMa) {
                    sql.append(" OR ");
                }
                sql.append("TenVatTu LIKE ? ");
            }

            sql.append(") ");
        }

        // Lọc đơn vị tính theo ComboBox danh mục hiện tại
        if (danhMuc != null
                && !danhMuc.trim().isEmpty()
                && !danhMuc.equalsIgnoreCase("Tất cả danh mục")
                && !danhMuc.equalsIgnoreCase("Tất cả")) {

            sql.append(" AND DonViTinh = ? ");
        }

        try (Connection con = ConnectDB.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            int index = 1;

            if (coMa) {
                ps.setString(index++, "%" + ma.trim() + "%");
            }

            if (coTen) {
                ps.setString(index++, "%" + ten.trim() + "%");
            }

            if (danhMuc != null
                    && !danhMuc.trim().isEmpty()
                    && !danhMuc.equalsIgnoreCase("Tất cả danh mục")
                    && !danhMuc.equalsIgnoreCase("Tất cả")) {

                ps.setString(index++, danhMuc);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    VatTu vt = docDuLieu(rs);

                    int ton = vt.getSoLuongTon();
                    int min = vt.getSoLuongToiThieu();

                    String tt;

                    if (ton <= 0) {
                        tt = "Hết hàng";
                    } else if (ton <= min) {
                        tt = "Tồn thấp";
                    } else {
                        tt = "Còn hàng";
                    }

                    // Lọc trạng thái kho
                    if (trangThai == null
                            || trangThai.trim().isEmpty()
                            || trangThai.equalsIgnoreCase("Tất cả")
                            || trangThai.equalsIgnoreCase("Tất cả trạng thái")
                            || tt.equalsIgnoreCase(trangThai.trim())) {

                        danhSach.add(vt);
                    }
                }
            }
        }

        return danhSach;
    }
}

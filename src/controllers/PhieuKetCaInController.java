
package controllers;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import model.PhieuKetCa;

public class PhieuKetCaInController {

    @FXML
    private Label lblMaPhieu;

    @FXML
    private Label lblMaNV;

    @FXML
    private Label lblNgayLamViec;

    @FXML
    private Label lblCaLamViec;

    @FXML
    private Label lblThoiGianKetCa;

    @FXML
    private Label lblTienMat;

    @FXML
    private Label lblChuyenKhoan;

    @FXML
    private Label lblTongDoanhThu;

    @FXML
    private Label lblTienMatThucTe;

    @FXML
    private Label lblChenhLech;

    @FXML
    private Label lblGhiChu;

    private final NumberFormat dinhDangTien = NumberFormat.getNumberInstance(new Locale("vi", "VN"));
    private final DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter dinhDangNgayGio = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML
    public void initialize() {
        dinhDangTien.setMaximumFractionDigits(0);
    }

    public void setData(PhieuKetCa p) {

        if (p == null) {
            return;
        }

        lblMaPhieu.setText("Mã phiếu: " + p.getMaPhieuKetCa());

        lblMaNV.setText(p.getMaNV());

        lblNgayLamViec.setText(p.getNgayLamViec() != null ? p.getNgayLamViec().format(dinhDangNgay) : "");

        lblCaLamViec.setText(p.getCaLamViec());
        lblThoiGianKetCa.setText(p.getThoiGianKetCa() != null ? p.getThoiGianKetCa().format(dinhDangNgayGio) : "");
        lblTienMat.setText(dinhDangTien.format(p.getTongTienMat()) + " đ");
        lblChuyenKhoan.setText(dinhDangTien.format(p.getTongChuyenKhoan()) + " đ");

        lblTongDoanhThu.setText(dinhDangTien.format(p.getTongDoanhThu()) + " đ");
        lblTienMatThucTe.setText(dinhDangTien.format(p.getTienMatThucTe()) + " đ");
        double chenhLech = p.getChenhLech();
        lblChenhLech.setText((chenhLech > 0 ? "+" : "") + dinhDangTien.format(chenhLech) + " đ");
        String ghiChu = p.getGhiChu();
        lblGhiChu.setText(ghiChu == null || ghiChu.trim().isEmpty() ? "Không có" : ghiChu);
    }
}

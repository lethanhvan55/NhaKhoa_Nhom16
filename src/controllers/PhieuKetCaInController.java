
package controllers;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import model.PhieuKetCa;
import ui.PhieuKetCaInPanel;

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

    @FXML
    private HBox boxThaoTac;

    private final NumberFormat dinhDangTien = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
    private final DateTimeFormatter dinhDangNgay = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final DateTimeFormatter dinhDangNgayGio = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private PhieuKetCa phieuKetCa;

    @FXML
    public void initialize() {
        dinhDangTien.setMaximumFractionDigits(0);
    }

    public void setData(PhieuKetCa p) {
        if (p == null) {
            return;
        }

        this.phieuKetCa = p;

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

    public void anNutThaoTac() {
        if (boxThaoTac != null) {
            boxThaoTac.setVisible(false);
            boxThaoTac.setManaged(false);
        }
    }

    @FXML
    private void xuLyIn() {
        if (phieuKetCa == null) {
            return;
        }

        PhieuKetCaInPanel.inPhieuKetCa(phieuKetCa);
    }

    @FXML
    private void xuLyXuatPDF() {
        if (phieuKetCa == null) {
            return;
        }

        PhieuKetCaInPanel.xuatPDF(phieuKetCa);
    }

    @FXML
    private void xuLyDong() {
        if (lblMaPhieu.getScene() == null) {
            return;
        }

        Stage stage = (Stage) lblMaPhieu.getScene().getWindow();
        stage.close();
    }
}

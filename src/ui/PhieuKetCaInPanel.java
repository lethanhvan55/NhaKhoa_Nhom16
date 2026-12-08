
package ui;

import controllers.PhieuKetCaInController;
import javafx.fxml.FXMLLoader;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.PhieuKetCa;
import utils.JavaFXRuntime;

import java.io.IOException;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.PdfWriter;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;

public class PhieuKetCaInPanel {

    private static VBox taoGiaoDienPhieuKetCa(PhieuKetCa p) throws IOException {
        FXMLLoader loader = new FXMLLoader(PhieuKetCaInPanel.class.getResource("/FXML/PhieuKetCaIn.fxml"));
        VBox phieuUI = loader.load();

        PhieuKetCaInController ctrl = loader.getController();
        ctrl.setData(p);

        phieuUI.getProperties().put("controller", ctrl);

        return phieuUI;
    }

    private static void thucHienFX(Runnable hanhDong) {
        JavaFXRuntime.chay(hanhDong);
    }

    private static void hienThongBao(String tieuDe, String noiDung, Alert.AlertType loai) {
        Alert alert = new Alert(loai);
        alert.setTitle(tieuDe);
        alert.setHeaderText(null);
        alert.setContentText(noiDung);
        alert.showAndWait();
    }

    // Xem trước phiếu kết ca
    public static void previewPhieuKetCa(PhieuKetCa p) {
        if (p == null) return;

        thucHienFX(() -> {
            try {
                VBox root = taoGiaoDienPhieuKetCa(p);

                Stage stage = new Stage();
                stage.setTitle("Xem trước phiếu kết ca - " + p.getMaPhieuKetCa());
                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.show();
                stage.toFront();

            } catch (Exception e) {
                e.printStackTrace();
                hienThongBao("Lỗi", "Không thể mở phiếu kết ca: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }

    // In phiếu kết ca
    public static void inPhieuKetCa(PhieuKetCa p) {
        if (p == null) return;

        thucHienFX(() -> {
            Stage stage = null;

            try {
                VBox root = taoGiaoDienPhieuKetCa(p);

                PhieuKetCaInController ctrl = (PhieuKetCaInController) root.getProperties().get("controller");
                if (ctrl != null) {
                    ctrl.anNutThaoTac();
                }

                stage = new Stage();
                stage.setTitle("In phiếu kết ca");
                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.show();

                root.applyCss();
                root.layout();

                PrinterJob job = PrinterJob.createPrinterJob();

                if (job == null) {
                    stage.close();
                    hienThongBao("Thông báo", "Không tìm thấy máy in!", Alert.AlertType.WARNING);
                    return;
                }

                job.getJobSettings().setJobName(p.getMaPhieuKetCa());

                boolean thanhCong = job.showPrintDialog(stage);

                if (thanhCong) {
                    thanhCong = job.printPage(root);

                    if (thanhCong) {
                        job.endJob();
                        stage.close();
                        hienThongBao("Thông báo", "Đã gửi phiếu kết ca đến máy in!", Alert.AlertType.INFORMATION);
                    } else {
                        job.cancelJob();
                        stage.close();
                        hienThongBao("Lỗi", "Không thể in phiếu kết ca!", Alert.AlertType.ERROR);
                    }
                } else {
                    job.cancelJob();
                    stage.close();
                }

            } catch (Exception e) {
                if (stage != null) {
                    stage.close();
                }

                e.printStackTrace();
                hienThongBao("Lỗi", "Không thể in phiếu: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }


    public static void xuatPDF(PhieuKetCa p) {
        if (p == null) {
            JOptionPane.showMessageDialog(null, "Không có dữ liệu phiếu kết ca để xuất PDF!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu phiếu kết ca PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("PhieuKetCa_" + p.getMaPhieuKetCa() + ".pdf"));

        if (chooser.showSaveDialog(null) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        if (file.exists()) {
            int xacNhan = JOptionPane.showConfirmDialog(null, "File đã tồn tại. Bạn có muốn ghi đè không?", "Xác nhận", JOptionPane.YES_NO_OPTION);

            if (xacNhan != JOptionPane.YES_OPTION) {
                return;
            }
        }

        File fileLuu = file;

        thucHienFX(() -> {
            Document document = new Document(PageSize.A4, 20, 20, 20, 20);

            try {
                // Tạo giao diện phiếu kết ca từ FXML
                VBox phieuUI = taoGiaoDienPhieuKetCa(p);

                PhieuKetCaInController ctrl = (PhieuKetCaInController) phieuUI.getProperties().get("controller");

                if (ctrl != null) {
                    ctrl.anNutThaoTac();
                }

                Scene scene = new Scene(phieuUI);

                // Tính toán kích thước giao diện
                phieuUI.applyCss();
                phieuUI.autosize();
                phieuUI.layout();

                double width = phieuUI.getBoundsInLocal().getWidth();
                double height = phieuUI.getBoundsInLocal().getHeight();

                if (width <= 0 || height <= 0) {
                    throw new IllegalStateException("Không xác định được kích thước phiếu kết ca!");
                }

                // Chụp giao diện thành ảnh
                SnapshotParameters params = new SnapshotParameters();
                params.setFill(javafx.scene.paint.Color.WHITE);

                WritableImage image = new WritableImage((int) Math.ceil(width), (int) Math.ceil(height));
                phieuUI.snapshot(params, image);

                // Chuyển ảnh thành dữ liệu PNG
                try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                    boolean taoAnhThanhCong = ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", output);

                    if (!taoAnhThanhCong) {
                        throw new IOException("Không thể chuyển giao diện phiếu kết ca thành ảnh PNG!");
                    }

                    // Tạo file PDF
                    PdfWriter.getInstance(document, new FileOutputStream(fileLuu));
                    document.open();

                    com.lowagie.text.Image pdfImage = com.lowagie.text.Image.getInstance(output.toByteArray());
                    pdfImage.scaleToFit(document.getPageSize().getWidth() - 40, document.getPageSize().getHeight() - 40);
                    pdfImage.setAlignment(Element.ALIGN_CENTER);

                    document.add(pdfImage);
                }

                document.close();

                javax.swing.SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(null, "Xuất phiếu kết ca PDF thành công!\n" + fileLuu.getAbsolutePath(), "Thông báo", JOptionPane.INFORMATION_MESSAGE)
                );

            } catch (Exception e) {
                if (document.isOpen()) {
                    try {
                        document.close();
                    } catch (Exception ex) {
                        e.addSuppressed(ex);
                    }
                }

                e.printStackTrace();

                javax.swing.SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(null, "Lỗi khi xuất PDF: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE)
                );
            }
        });
    }

}

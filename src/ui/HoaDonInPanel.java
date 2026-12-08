
package ui;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.PageSize;
import com.lowagie.text.pdf.PdfWriter;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import model.HoaDon;
import utils.JavaFXRuntime;
import controllers.HoaDonInController;

import javafx.fxml.FXMLLoader;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class HoaDonInPanel {

    private static VBox taoGiaoDienHoaDon(HoaDon hd) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                HoaDonInPanel.class.getResource("/FXML/HoaDonIn.fxml")
        );

        VBox hoaDonUI = loader.load();

        HoaDonInController ctrl = loader.getController();
        ctrl.setData(hd);

        return hoaDonUI;
    }

    private static void thucHienFX(Runnable hanhDong) {
        JavaFXRuntime.chay(hanhDong);
    }

    public static void inHoaDonFXML(HoaDon hd) {
        if (hd == null) {
            System.err.println("Không có dữ liệu hóa đơn để in!");
            return;
        }

        thucHienFX(() -> {
            try {
                VBox hoaDonUI = taoGiaoDienHoaDon(hd);

                Stage stage = new Stage();
                stage.setTitle("In hóa đơn - " + hd.getMaHD());
                stage.setScene(new Scene(hoaDonUI));
                stage.setResizable(false);

                PrinterJob job = PrinterJob.createPrinterJob();

                if (job == null) {
                    System.err.println("Không khởi tạo được PrinterJob!");
                    stage.close();
                    return;
                }

                job.getJobSettings().setJobName(hd.getMaHD());

                hoaDonUI.applyCss();
                hoaDonUI.layout();

                stage.setOnShown(event -> javafx.application.Platform.runLater(() -> {
                    try {
                        boolean chapNhan = job.showPrintDialog(stage);

                        if (chapNhan) {
                            boolean success = job.printPage(hoaDonUI);

                            if (success) {
                                job.endJob();
                                System.out.println("In hóa đơn " + hd.getMaHD() + " thành công!");
                            } else {
                                job.cancelJob();
                                System.err.println("In hóa đơn thất bại!");
                            }
                        } else {
                            job.cancelJob();
                            System.out.println("Đã hủy in hóa đơn.");
                        }

                    } catch (Exception e) {
                        job.cancelJob();
                        System.err.println("Lỗi khi in hóa đơn:");
                        e.printStackTrace();
                    } finally {
                        stage.close();
                    }
                }));

                stage.show();

            } catch (Exception e) {
                System.err.println("Lỗi khi tạo giao diện in hóa đơn:");
                e.printStackTrace();
            }
        });
    }
    public static void inHoaDonNhanh(HoaDon hd) {
        if (hd == null) {
            System.err.println("Không có dữ liệu hóa đơn để in!");
            return;
        }

        thucHienFX(() -> {
            try {
                VBox hoaDonUI = taoGiaoDienHoaDon(hd);

                PrinterJob job = PrinterJob.createPrinterJob();

                if (job != null) {
                    job.getJobSettings().setJobName(hd.getMaHD());

                    boolean success = job.printPage(hoaDonUI);

                    if (success) {
                        job.endJob();
                        System.out.println("In nhanh hóa đơn " + hd.getMaHD() + " thành công!");
                    } else {
                        job.cancelJob();
                        System.err.println("In nhanh hóa đơn thất bại!");
                    }
                } else {
                    System.err.println("Không có máy in mặc định!");
                }

            } catch (Exception e) {
                System.err.println("Lỗi khi in nhanh hóa đơn:");
                e.printStackTrace();
            }
        });
    }

    public static void previewHoaDon(HoaDon hd) {
        if (hd == null) {
            System.err.println("Không có dữ liệu hóa đơn để xem trước!");
            return;
        }

        thucHienFX(() -> {
            try {
                VBox root = taoGiaoDienHoaDon(hd);

                Stage stage = new Stage();
                stage.setTitle("Xem trước hóa đơn - " + hd.getMaHD());
                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.show();

                System.out.println("Đã hiển thị xem trước hóa đơn " + hd.getMaHD());

            } catch (Exception e) {
                System.err.println("Lỗi khi xem trước hóa đơn:");
                e.printStackTrace();
            }
        });
    }
    public static void xuatHoaDonPDF(HoaDon hd) {
        if (hd == null) {
            JOptionPane.showMessageDialog(null, "Không có dữ liệu hóa đơn để xuất PDF!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Lưu hóa đơn PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File("HoaDon_" + hd.getMaHD() + ".pdf"));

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
            try {
                // Tạo giao diện hóa đơn từ file FXML
                VBox hoaDonUI = taoGiaoDienHoaDon(hd);
                Scene scene = new Scene(hoaDonUI);

                // Tính toán kích thước giao diện
                hoaDonUI.applyCss();
                hoaDonUI.autosize();
                hoaDonUI.layout();

                double width = hoaDonUI.getBoundsInLocal().getWidth();
                double height = hoaDonUI.getBoundsInLocal().getHeight();

                if (width <= 0 || height <= 0) {
                    throw new IllegalStateException("Không xác định được kích thước giao diện hóa đơn!");
                }

                // Chụp giao diện hóa đơn thành ảnh
                SnapshotParameters params = new SnapshotParameters();
                params.setFill(javafx.scene.paint.Color.WHITE);

                WritableImage image = new WritableImage((int) Math.ceil(width), (int) Math.ceil(height));
                hoaDonUI.snapshot(params, image);

                // Chuyển ảnh thành dữ liệu PNG
                try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                    boolean taoAnhThanhCong = ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", output);

                    if (!taoAnhThanhCong) {
                        throw new IOException("Không thể chuyển giao diện hóa đơn thành ảnh PNG!");
                    }

                    // Tạo file PDF
                    Document document = new Document(PageSize.A4, 20, 20, 20, 20);
                    PdfWriter.getInstance(document, new FileOutputStream(fileLuu));

                    document.open();

                    com.lowagie.text.Image pdfImage = com.lowagie.text.Image.getInstance(output.toByteArray());
                    pdfImage.scaleToFit(document.getPageSize().getWidth() - 40, document.getPageSize().getHeight() - 40);
                    pdfImage.setAlignment(Element.ALIGN_CENTER);

                    document.add(pdfImage);
                    document.close();
                }

                javax.swing.SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(null, "Xuất hóa đơn PDF thành công!\n" + fileLuu.getAbsolutePath(), "Thông báo", JOptionPane.INFORMATION_MESSAGE)
                );

            } catch (Exception e) {
                e.printStackTrace();

                javax.swing.SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(null, "Lỗi khi xuất PDF: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE)
                );
            }
        });
    }
}

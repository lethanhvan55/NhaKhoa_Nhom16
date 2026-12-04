
package ui;

import java.io.IOException;

import controllers.PhieuKetCaInController;
import javafx.fxml.FXMLLoader;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.PhieuKetCa;
import utils.JavaFXRuntime;

public class PhieuKetCaInPanel {

    // Tạo giao diện phiếu kết ca từ file FXML
    private static VBox taoGiaoDienPhieuKetCa(PhieuKetCa p)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                PhieuKetCaInPanel.class.getResource(
                        "/FXML/PhieuKetCaIn.fxml"
                )
        );

        VBox phieuUI = loader.load();

        PhieuKetCaInController ctrl = loader.getController();
        ctrl.setData(p);

        return phieuUI;
    }

    // Chạy thao tác trên JavaFX Application Thread
    private static void thucHienFX(Runnable hanhDong) {
        JavaFXRuntime.chay(hanhDong);
    }

    // Xem trước phiếu kết ca
    public static void previewPhieuKetCa(PhieuKetCa p) {

        if (p == null) {
            return;
        }

        thucHienFX(() -> {
            try {
                VBox root = taoGiaoDienPhieuKetCa(p);

                Stage stage = new Stage();
                stage.setTitle(
                        "Xem trước phiếu kết ca - "
                                + p.getMaPhieuKetCa()
                );

                stage.setScene(new Scene(root));
                stage.setResizable(false);
                stage.show();

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // In phiếu kết ca
    public static void inPhieuKetCa(PhieuKetCa p) {

        if (p == null) {
            return;
        }

        thucHienFX(() -> {
            try {
                VBox root = taoGiaoDienPhieuKetCa(p);

                PrinterJob job = PrinterJob.createPrinterJob();

                if (job == null) {
                    System.out.println("Không tìm thấy máy in!");
                    return;
                }

                Stage stage = new Stage();
                stage.setTitle("In phiếu kết ca");

                if (job.showPrintDialog(stage)) {

                    boolean thanhCong = job.printPage(root);

                    if (thanhCong) {
                        job.endJob();
                    } else {
                        job.cancelJob();
                    }
                } else {
                    job.cancelJob();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}

package ui;

import dao.KeHoachDieuTri_DAO;
import dao.PhieuTienDoDieuTri_DAO;
import model.PhieuTienDoDieuTri;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class FormTienDoDieuTriDialog extends JDialog {

    private String maKeHoach;

    private String maLichHen;

    private PhieuTienDoDieuTri_DAO phieuTienDoDAO;

    private JTable tblChiTiet;
    private DefaultTableModel modelChiTiet;

    private JButton btnCapNhat;
    private JButton btnDong;


    private KeHoachDieuTri_DAO keHoachDAO;

    public FormTienDoDieuTriDialog(
            JFrame parent,
            String maKeHoach,
            String maLichHen
    ) {
        super(parent, "Theo dõi tiến độ điều trị", true);

        this.maKeHoach = maKeHoach;
        this.maLichHen = maLichHen;

        keHoachDAO = new KeHoachDieuTri_DAO();
        phieuTienDoDAO = new PhieuTienDoDieuTri_DAO();

        setSize(850, 500);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        taoGiaoDien();
        loadChiTietTienDo();
    }
    private void taoGiaoDien() {
        setLayout(new BorderLayout(10, 10));

        // Tiêu đề
        JLabel lblTieuDe = new JLabel("CHI TIẾT TIẾN ĐỘ ĐIỀU TRỊ - " + maKeHoach, SwingConstants.CENTER);
        lblTieuDe.setFont(new Font("Arial", Font.BOLD, 18));
        lblTieuDe.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 10));

        add(lblTieuDe, BorderLayout.NORTH);

        // Bảng chi tiết dịch vụ
        String[] columns = {
                "Mã dịch vụ",
                "Tên dịch vụ",
                "Số lượng dự kiến",
                "Đã thực hiện",
                "Trạng thái",
                "Đơn giá"
        };

        modelChiTiet = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblChiTiet = new JTable(modelChiTiet);
        tblChiTiet.setRowHeight(30);
        tblChiTiet.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(tblChiTiet);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));

        add(scrollPane, BorderLayout.CENTER);

        // Các nút chức năng
        JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        btnCapNhat = new JButton("Cập nhật tiến độ");
        btnDong = new JButton("Đóng");

        pnlNut.add(btnCapNhat);
        pnlNut.add(btnDong);

        add(pnlNut, BorderLayout.SOUTH);
        btnCapNhat.addActionListener(e -> xuLyCapNhatTienDo());
        btnDong.addActionListener(e -> dispose());
    }
    private void loadChiTietTienDo() {
        modelChiTiet.setRowCount(0);

        List<Map<String, Object>> ds =
                keHoachDAO.getChiTietDichVuTheoMaKeHoach(maKeHoach);

        if (ds == null || ds.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kế hoạch này chưa có dịch vụ nào!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        for (Map<String, Object> item : ds) {
            modelChiTiet.addRow(new Object[]{
                    item.get("MaDV"),
                    item.get("TenDV"),
                    item.get("SoLuong"),
                    item.get("SoLuongDaThucHien"),
                    item.get("TrangThai"),
                    item.get("DonGia")
            });
        }
    }
    private void xuLyCapNhatTienDo() {
        int row = tblChiTiet.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn dịch vụ cần cập nhật tiến độ!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String maDV = String.valueOf(modelChiTiet.getValueAt(row, 0));
        String tenDV = String.valueOf(modelChiTiet.getValueAt(row, 1));

        int soLuong = Integer.parseInt(
                String.valueOf(modelChiTiet.getValueAt(row, 2))
        );

        int daThucHien = Integer.parseInt(
                String.valueOf(modelChiTiet.getValueAt(row, 3))
        );

        String trangThai = String.valueOf(
                modelChiTiet.getValueAt(row, 4)
        );

        if ("Đã hủy".equals(trangThai)) {
            JOptionPane.showMessageDialog(this, "Dịch vụ này đã bị hủy, không thể cập nhật tiến độ!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int soLuongConLai = soLuong - daThucHien;

        if (soLuongConLai <= 0) {
            JOptionPane.showMessageDialog(this, "Dịch vụ này đã hoàn thành đủ số lượng!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String input = JOptionPane.showInputDialog(
                this,
                "Dịch vụ: " + tenDV
                        + "\nSố lượng theo kế hoạch: " + soLuong
                        + "\nĐã thực hiện: " + daThucHien
                        + "\nCòn lại: " + soLuongConLai
                        + "\n\nNhập số lượng thực hiện trong lần khám này:"
        );

        if (input == null) {
            return;
        }

        int soLuongLanNay;

        try {
            soLuongLanNay = Integer.parseInt(input.trim());

            if (soLuongLanNay <= 0 || soLuongLanNay > soLuongConLai) {
                JOptionPane.showMessageDialog(this, "Số lượng thực hiện phải lớn hơn 0 và không vượt quá số lượng còn lại!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
                return;
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số nguyên hợp lệ!", "Lỗi nhập liệu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double donGia = Double.parseDouble(
                    String.valueOf(modelChiTiet.getValueAt(row, 5))
            );

            PhieuTienDoDieuTri p = new PhieuTienDoDieuTri();

            p.setMaKeHoach(maKeHoach);
            p.setMaLichHen(maLichHen);
            p.setMaDV(maDV);
            p.setSoLuongThucHien(soLuongLanNay);
            p.setDonGia(donGia);
            p.setNgayThucHien(LocalDateTime.now());
            p.setGhiChu("Cập nhật tiến độ trong lần khám " + maLichHen);

            boolean ketQua = phieuTienDoDAO.themPhieuTienDo(p);

            if (ketQua) {
                JOptionPane.showMessageDialog(this, "Cập nhật tiến độ dịch vụ thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);

                loadChiTietTienDo();

            } else {
                JOptionPane.showMessageDialog(this, "Cập nhật tiến độ thất bại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Có lỗi xảy ra khi cập nhật tiến độ: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    }
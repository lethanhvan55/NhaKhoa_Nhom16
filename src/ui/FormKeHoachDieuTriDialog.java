package ui;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import com.toedter.calendar.JDateChooser;
import dao.HoSoBenhNhan_DAO;
import dao.KeHoachDieuTri_DAO;
import dao.BenhNhan_DAO;
import dao.DichVu_DAO;
import model.BenhNhan;
import model.HoSoBenhNhan;
import model.KeHoachDieuTri;
import model.DichVu;
import utils.GiaoDienStyle;
public class FormKeHoachDieuTriDialog extends JDialog implements ActionListener {
    private Color mauChuDao = GiaoDienStyle.MAU_NAVY;
    private Color mauNen = GiaoDienStyle.MAU_NEN;
    private Color mauTrang = GiaoDienStyle.MAU_TRANG;
    private JTextField txtMaKH;
    private JComboBox<HoSoBenhNhan> cboHoSo;
    private JTextField txtChanDoan;
    private JDateChooser dcNgayBatDau;
    private JDateChooser dcNgayKetThuc;
    private JComboBox<String> cboTrangThai;
    private JComboBox<String> cboDichVu;
    private JSpinner spnSoLuong;
    private JButton btnThemDV;
    private JButton btnXoaDV;
    private JTable tblDichVu;
    private DefaultTableModel modelDichVu;
    private JLabel lblTongTien;
    private JButton btnLuu;
    private JButton btnHuy;
    private DecimalFormat df = new DecimalFormat("#,##0");
    private double tongChiPhi = 0;
    private KeHoachDieuTri_DAO khDao = new KeHoachDieuTri_DAO();
    private boolean isThemMoi = true;
    private boolean boQuaGoiYTheoBenhNhan = false;
    private boolean daLuuThanhCong = false;
    private String maKeHoachDaLuu = null;
    public FormKeHoachDieuTriDialog(JFrame parent) {
        super(parent, "Lập Kế Hoạch Điều Trị Mới", true);
        this.isThemMoi = true;
        khoiTaoGiaoDien();
        dangKySuKien();
        loadDataCombobox();
        txtMaKH.setText(sinhMaTuDong());
        txtMaKH.setEditable(false);
    }
    public FormKeHoachDieuTriDialog(JFrame parent, String maKH) {
        super(parent, "Chỉnh Sửa Kế Hoạch Điều Trị", true);
        this.isThemMoi = false;
        khoiTaoGiaoDien();
        dangKySuKien();
        loadDataCombobox();
        loadDuLieuLenForm(maKH);
        txtMaKH.setEditable(false);
    }
    public FormKeHoachDieuTriDialog(
            JFrame parent,
            String maHoSo,
            List<DichVu> dsDichVuTuLichHen) {

        super(parent, "Lập Kế Hoạch Điều Trị Mới", true);

        this.isThemMoi = true;
        this.boQuaGoiYTheoBenhNhan = true;

        khoiTaoGiaoDien();
        dangKySuKien();
        loadDataCombobox();

        txtMaKH.setText(sinhMaTuDong());
        txtMaKH.setEditable(false);

        napDichVuTuLichHen(dsDichVuTuLichHen);

        // Chọn đúng hồ sơ của lịch hẹn
        boolean timThayHoSo = false;

        for (int i = 0; i < cboHoSo.getItemCount(); i++) {
            HoSoBenhNhan hs = cboHoSo.getItemAt(i);

            if (hs != null && hs.getMaHoSo().equals(maHoSo)) {
                cboHoSo.setSelectedIndex(i);
                timThayHoSo = true;
                break;
            }
        }

        if (!timThayHoSo) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không tìm thấy hồ sơ phù hợp để lập kế hoạch!",
                    "Cảnh báo",
                    JOptionPane.WARNING_MESSAGE
            );
            dispose();
            return;
        }

        cboHoSo.setEnabled(false);

        tinhLaiTongChiPhi();
    }
    private void khoiTaoGiaoDien() {
        setSize(850, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());
        JPanel pnlMain = new JPanel(new BorderLayout(10, 10));
        pnlMain.setBackground(mauNen);
        pnlMain.setBorder(new EmptyBorder(15, 15, 15, 15));
        pnlMain.add(taoFormThongTinChung(), BorderLayout.NORTH);
        pnlMain.add(taoKhuVucDichVu(), BorderLayout.CENTER);
        pnlMain.add(taoPanelNutThaoTac(), BorderLayout.SOUTH);
        add(pnlMain, BorderLayout.CENTER);
    }
    private JPanel taoFormThongTinChung() {
        JPanel pnl = new JPanel(new GridBagLayout());
        pnl.setBackground(mauTrang);
        pnl.setBorder(new CompoundBorder(new LineBorder(new Color(218, 228, 238), 1, true), BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0), "Thông tin chung kế hoạch", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Segoe UI", Font.BOLD, 14), mauChuDao)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        txtMaKH = new JTextField();
        txtMaKH.setPreferredSize(new Dimension(180, 30));
        cboHoSo = new JComboBox<>();
        cboHoSo.setPreferredSize(new Dimension(180, 30));
        txtChanDoan = new JTextField();
        txtChanDoan.setPreferredSize(new Dimension(180, 30));
        dcNgayBatDau = new JDateChooser();
        dcNgayBatDau.setDateFormatString("dd/MM/yyyy");
        dcNgayBatDau.setPreferredSize(new Dimension(180, 30));
        dcNgayBatDau.setDate(new Date());
        dcNgayKetThuc = new JDateChooser();
        dcNgayKetThuc.setDateFormatString("dd/MM/yyyy");
        dcNgayKetThuc.setPreferredSize(new Dimension(180, 30));
        dcNgayKetThuc.setDate(new Date());
        cboTrangThai = new JComboBox<>(new String[]{"Chưa thực hiện", "Đang thực hiện", "Hoàn thành", "Đã hủy"});
        cboTrangThai.setEnabled(false);
        cboTrangThai.setPreferredSize(new Dimension(180, 30));
        themTruongForm(pnl, gbc, "Mã kế hoạch:", txtMaKH, 0, 0);
        themTruongForm(pnl, gbc, "Hồ sơ bệnh nhân *:", cboHoSo, 2, 0);
        themTruongForm(pnl, gbc, "Chẩn đoán *:", txtChanDoan, 0, 1);
        themTruongForm(pnl, gbc, "Ngày bắt đầu *:", dcNgayBatDau, 2, 1);
        themTruongForm(pnl, gbc, "Ngày kết thúc *:", dcNgayKetThuc, 0, 2);
        themTruongForm(pnl, gbc, "Trạng thái:", cboTrangThai, 2, 2);
        return pnl;
    }
    private void themTruongForm(JPanel pnl, GridBagConstraints gbc, String label, JComponent comp, int x, int y) {
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(60, 80, 100));
        pnl.add(lbl, gbc);
        gbc.gridx = x + 1;
        gbc.weightx = 1;
        pnl.add(comp, gbc);
    }
    private JPanel taoKhuVucDichVu() {
        JPanel pnl = new JPanel(new BorderLayout(5, 8));
        pnl.setBackground(mauTrang);
        pnl.setBorder(new CompoundBorder(new LineBorder(new Color(218, 228, 238), 1, true), BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0), "Chi tiết dịch vụ điều trị", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Segoe UI", Font.BOLD, 14), mauChuDao)));
        JPanel pnlChonDV = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pnlChonDV.setBackground(mauTrang);
        cboDichVu = new JComboBox<>();
        cboDichVu.setPreferredSize(new Dimension(280, 32));
        spnSoLuong = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        spnSoLuong.setPreferredSize(new Dimension(60, 32));
        btnThemDV = GiaoDienStyle.taoNut("+ Thêm DV", GiaoDienStyle.MAU_TEAL, 105);
        btnXoaDV = GiaoDienStyle.taoNut("Xóa DV", GiaoDienStyle.MAU_DO, 90);
        pnlChonDV.add(new JLabel("Chọn dịch vụ:"));
        pnlChonDV.add(cboDichVu);
        pnlChonDV.add(new JLabel("SL:"));
        pnlChonDV.add(spnSoLuong);
        pnlChonDV.add(btnThemDV);
        pnlChonDV.add(btnXoaDV);
        pnl.add(pnlChonDV, BorderLayout.NORTH);
        String[] cot = {"STT", "Mã DV", "Tên dịch vụ", "SL", "Đơn giá", "Thành tiền"};
        modelDichVu = new DefaultTableModel(null, cot) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblDichVu = new JTable(modelDichVu);
        GiaoDienStyle.dinhDangBang(tblDichVu);
        tblDichVu.setRowHeight(30);
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tblDichVu.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        tblDichVu.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);
        JScrollPane scrTable = new JScrollPane(tblDichVu);
        scrTable.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        scrTable.getViewport().setBackground(Color.WHITE);
        pnl.add(scrTable, BorderLayout.CENTER);
        lblTongTien = new JLabel("Tổng chi phí dự kiến: 0 VNĐ  ", SwingConstants.RIGHT);
        lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTongTien.setForeground(mauChuDao);
        lblTongTien.setBorder(new EmptyBorder(8, 5, 8, 10));
        pnl.add(lblTongTien, BorderLayout.SOUTH);
        return pnl;
    }
    private JPanel taoPanelNutThaoTac() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        pnl.setBackground(mauNen);
        btnLuu = GiaoDienStyle.taoNut("Lưu kế hoạch", GiaoDienStyle.MAU_TEAL, 130);
        btnHuy = GiaoDienStyle.taoNut("Hủy bỏ", GiaoDienStyle.MAU_DO, 100);
        pnl.add(btnLuu);
        pnl.add(btnHuy);
        return pnl;
    }
    private void dangKySuKien() {
        btnThemDV.addActionListener(this);
        btnXoaDV.addActionListener(this);
        btnLuu.addActionListener(this);
        btnHuy.addActionListener(this);
        cboHoSo.addActionListener(e -> {
            if (!boQuaGoiYTheoBenhNhan
                    && cboHoSo.getSelectedItem() != null
                    && isThemMoi
                    && modelDichVu.getRowCount() == 0) {

                HoSoBenhNhan hs = (HoSoBenhNhan) cboHoSo.getSelectedItem();

                if (hs.getMaHoSo() != null) {
                    loadDichVuGoiYTheoHoSo(hs.getMaHoSo());
                }
            }
        });
    }
    private void loadDataCombobox() {
        cboHoSo.removeAllItems();
        cboHoSo.addItem(null);

        try {
            HoSoBenhNhan_DAO hsDao = new HoSoBenhNhan_DAO();
            List<HoSoBenhNhan> dsHS = isThemMoi ? hsDao.getHoSoChuaCoKeHoach() : hsDao.getAllHoSoBenhNhan();

            if (dsHS != null) {
                for (HoSoBenhNhan hs : dsHS) {
                    cboHoSo.addItem(hs);
                }
            }

            cboHoSo.setRenderer(new javax.swing.DefaultListCellRenderer() {
                @Override
                public java.awt.Component getListCellRendererComponent(
                        javax.swing.JList<?> list,
                        Object value,
                        int index,
                        boolean isSelected,
                        boolean cellHasFocus) {

                    super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus);

                    if (value == null) {
                        setText("-- Chọn hồ sơ bệnh nhân --");
                    } else if (value instanceof HoSoBenhNhan) {
                        HoSoBenhNhan hs = (HoSoBenhNhan) value;

                        String maBN = "";
                        String tenBN = "";

                        if (hs.getMaBenhNhan() != null) {
                            maBN = hs.getMaBenhNhan().getMaBenhNhan();
                            tenBN = hs.getMaBenhNhan().getHoTen();
                        }

                        setText(hs.getMaHoSo() + " - " + maBN + " - " + tenBN);
                    }

                    return this;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Không tải được danh sách hồ sơ: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        // Phần tải danh sách dịch vụ giữ nguyên
        cboDichVu.removeAllItems();
        cboDichVu.addItem("Chọn dịch vụ");

        try {
            DichVu_DAO dvDao = new DichVu_DAO();
            List<DichVu> dsDV = dvDao.getAllDichVu();

            if (dsDV != null) {
                for (DichVu dv : dsDV) {
                    String itemText = dv.getMaDV() + " - "
                            + dv.getTenDV() + " ("
                            + df.format(dv.getDonGia()) + ")";
                    cboDichVu.addItem(itemText);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Không tải được danh sách dịch vụ: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    private String sinhMaTuDong() {
        try {
            List<KeHoachDieuTri> ds = khDao.getAll();
            if (ds == null || ds.isEmpty()) return "KH0001";
            int max = 0;
            for (KeHoachDieuTri kh : ds) {
                try {
                    String ma = kh.getMaKeHoach();
                    if (ma != null) {
                        int so = Integer.parseInt(ma.replaceAll("\\D+", ""));
                        if (so > max) max = so;
                    }
                } catch (Exception ignored) {
                }
            }
            return String.format("KH%04d", max + 1);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Không tạo được mã kế hoạch: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return "KH0001";
        }
    }
    private void loadDichVuGoiYTheoHoSo(String maHoSo) {
        modelDichVu.setRowCount(0);

        try {
            List<DichVu> dsDV = khDao.getDichVuTheoMaHoSo(maHoSo);

            int stt = 1;

            if (dsDV != null) {
                for (DichVu dv : dsDV) {
                    int soLuong = 1;
                    double donGia = dv.getDonGia();
                    double thanhTien = donGia * soLuong;

                    modelDichVu.addRow(new Object[]{
                            stt++,
                            dv.getMaDV(),
                            dv.getTenDV(),
                            soLuong,
                            df.format(donGia),
                            df.format(thanhTien)
                    });
                }
            }

            tinhLaiTongChiPhi();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Không tải được dịch vụ gợi ý: " + e.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    private void loadDuLieuLenForm(String maKH) {
        try {
            List<KeHoachDieuTri> ds = khDao.getAll();
            boolean timThay = false;
            if (ds != null) {
                for (KeHoachDieuTri kh : ds) {
                    if (kh.getMaKeHoach() != null && kh.getMaKeHoach().equals(maKH)) {
                        timThay = true;
                        txtMaKH.setText(kh.getMaKeHoach());
                        txtChanDoan.setText(kh.getChanDoan() == null ? "" : kh.getChanDoan());
                        if (kh.getNgayBatDau() != null) dcNgayBatDau.setDate(Date.from(kh.getNgayBatDau().atStartOfDay(ZoneId.systemDefault()).toInstant()));
                        if (kh.getNgayKetThuc() != null) dcNgayKetThuc.setDate(Date.from(kh.getNgayKetThuc().atStartOfDay(ZoneId.systemDefault()).toInstant()));
                        cboTrangThai.setSelectedItem(kh.getTrangThai());
                        if (kh.getMaHoSo() != null) {
                            String maHoSo = kh.getMaHoSo().getMaHoSo();

                            for (int i = 0; i < cboHoSo.getItemCount(); i++) {
                                HoSoBenhNhan hs = cboHoSo.getItemAt(i);

                                if (hs != null && maHoSo.equals(hs.getMaHoSo())) {
                                    cboHoSo.setSelectedIndex(i);
                                    break;
                                }
                            }
                        }
                        break;
                    }
                }
            }
            if (!timThay) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy kế hoạch có mã " + maKH, "Thông báo", JOptionPane.WARNING_MESSAGE);
                dispose();
                return;
            }
            modelDichVu.setRowCount(0);
            List<Map<String, Object>> dsCT = khDao.getChiTietDichVuTheoMaKeHoach(maKH);
            int stt = 1;
            if (dsCT != null) {
                for (Map<String, Object> ct : dsCT) {
                    int sl = Integer.parseInt(String.valueOf(ct.get("SoLuong")));
                    double dg = Double.parseDouble(String.valueOf(ct.get("DonGia")));
                    double tt = ct.get("ThanhTien") == null ? dg * sl : Double.parseDouble(String.valueOf(ct.get("ThanhTien")));
                    modelDichVu.addRow(new Object[]{stt++, ct.get("MaDV"), ct.get("TenDV"), sl, df.format(dg), df.format(tt)});
                }
            }
            tinhLaiTongChiPhi();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Không tải được dữ liệu kế hoạch: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src.equals(btnThemDV)) xuLyThemDichVuVaoBang();
        else if (src.equals(btnXoaDV)) xuLyXoaDichVuKhoiBang();
        else if (src.equals(btnLuu)) xuLyLuuKeHoach();
        else if (src.equals(btnHuy)) dispose();
    }
    private void xuLyThemDichVuVaoBang() {
        if (cboDichVu.getSelectedIndex() <= 0 || cboDichVu.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dịch vụ!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            try {
                spnSoLuong.commitEdit();
            } catch (java.text.ParseException ignored) {
            }

            String selectedDV = String.valueOf(cboDichVu.getSelectedItem());
            int viTriPhanCach = selectedDV.indexOf(" - ");
            int viTriMoNgoac = selectedDV.lastIndexOf(" (");
            int viTriDongNgoac = selectedDV.lastIndexOf(")");
            if (viTriPhanCach < 0 || viTriMoNgoac < 0 || viTriDongNgoac <= viTriMoNgoac) {
                throw new IllegalArgumentException("Thông tin dịch vụ không hợp lệ.");
            }

            String maDV = selectedDV.substring(0, viTriPhanCach).trim();
            String tenDV = selectedDV.substring(viTriPhanCach + 3, viTriMoNgoac).trim();
            String giaStr = selectedDV.substring(viTriMoNgoac + 2, viTriDongNgoac).replaceAll("[^0-9]", "");
            if (giaStr.isEmpty()) {
                throw new IllegalArgumentException("Không xác định được đơn giá dịch vụ.");
            }

            double donGia = Double.parseDouble(giaStr);
            int soLuong = Integer.parseInt(String.valueOf(spnSoLuong.getValue()).trim());
            if (soLuong <= 0) {
                soLuong = 1;
            }
            double thanhTien = donGia * soLuong;

            boolean daTonTai = false;
            for (int i = 0; i < modelDichVu.getRowCount(); i++) {
                if (String.valueOf(modelDichVu.getValueAt(i, 1)).trim().equals(maDV)) {
                    int slCu = Integer.parseInt(String.valueOf(modelDichVu.getValueAt(i, 3)).trim());
                    int slMoi = slCu + soLuong;
                    double thanhTienMoi = donGia * slMoi;

                    modelDichVu.setValueAt(slMoi, i, 3);
                    modelDichVu.setValueAt(df.format(donGia), i, 4);
                    modelDichVu.setValueAt(df.format(thanhTienMoi), i, 5);
                    daTonTai = true;
                    break;
                }
            }

            if (!daTonTai) {
                int sttMoi = modelDichVu.getRowCount() + 1;
                modelDichVu.addRow(new Object[]{
                        sttMoi, maDV, tenDV, soLuong, df.format(donGia), df.format(thanhTien)
                });
            }

            tinhLaiTongChiPhi();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không thể thêm dịch vụ: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void xuLyXoaDichVuKhoiBang() {
        int row = tblDichVu.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dịch vụ cần xóa khỏi bảng!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        modelDichVu.removeRow(tblDichVu.convertRowIndexToModel(row));
        for (int i = 0; i < modelDichVu.getRowCount(); i++) modelDichVu.setValueAt(i + 1, i, 0);
        tinhLaiTongChiPhi();
    }
    private void tinhLaiTongChiPhi() {
        tongChiPhi = 0;
        for (int i = 0; i < modelDichVu.getRowCount(); i++) {
            try {
                tongChiPhi += docSoTien(modelDichVu.getValueAt(i, 5));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        lblTongTien.setText("Tổng chi phí dự kiến: " + df.format(tongChiPhi) + " VNĐ  ");
    }
    private double docSoTien(Object giaTri) {
        if (giaTri == null) return 0;
        String chuoi = giaTri.toString().replaceAll("[^0-9,.-]", "").replace(",", "").replace(".", "");
        return chuoi.isEmpty() ? 0 : Double.parseDouble(chuoi);
    }
    private void xuLyLuuKeHoach() {
        if (cboHoSo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hồ sơ bệnh nhân!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String chanDoan = txtChanDoan.getText().trim();
        if (chanDoan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập chẩn đoán!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            txtChanDoan.requestFocus();
            return;
        }
        if (dcNgayBatDau.getDate() == null || dcNgayKetThuc.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalDate ngayBD = dcNgayBatDau.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate ngayKT = dcNgayKetThuc.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        if (ngayKT.isBefore(ngayBD)) {
            JOptionPane.showMessageDialog(this, "Ngày kết thúc không được trước ngày bắt đầu!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (modelDichVu.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Kế hoạch điều trị phải có ít nhất 1 dịch vụ!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String maKH = txtMaKH.getText().trim();
            HoSoBenhNhan hs = (HoSoBenhNhan) cboHoSo.getSelectedItem();
            String trangThai = "Chưa thực hiện";
            KeHoachDieuTri kh = new KeHoachDieuTri(maKH, hs, chanDoan, ngayBD, ngayKT, tongChiPhi, trangThai);
            List<Map<String, Object>> dsDV = new ArrayList<>();
            for (int i = 0; i < modelDichVu.getRowCount(); i++) {
                String maDV = String.valueOf(modelDichVu.getValueAt(i, 1)).trim();
                int sl = Integer.parseInt(String.valueOf(modelDichVu.getValueAt(i, 3)).trim());
                double dg = docSoTien(modelDichVu.getValueAt(i, 4));
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("MaDV", maDV);
                item.put("SoLuong", sl);
                item.put("DonGia", dg);
                dsDV.add(item);
            }
            boolean kq = isThemMoi ? khDao.themKeHoachVaChiTiet(kh, dsDV) : khDao.suaKeHoachVaChiTiet(kh, dsDV);
            if (kq) {
                daLuuThanhCong = true;
                maKeHoachDaLuu = maKH;
                String thongBao = isThemMoi ? "Thêm mới kế hoạch thành công!" : "Cập nhật kế hoạch thành công!";
                JOptionPane.showMessageDialog(this, thongBao, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Thực hiện thất bại! Vui lòng kiểm tra dữ liệu và kết nối cơ sở dữ liệu.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cảnh báo", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void napDichVuTuLichHen(List<DichVu> dsDV) {

        modelDichVu.setRowCount(0);

        if (dsDV == null || dsDV.isEmpty()) {
            return;
        }

        int stt = 1;

        for (DichVu dv : dsDV) {
            int soLuong = 1;
            double donGia = dv.getDonGia();
            double thanhTien = donGia * soLuong;

            modelDichVu.addRow(new Object[]{stt++, dv.getMaDV(), dv.getTenDV(), soLuong, df.format(donGia), df.format(thanhTien)});
        }

        tinhLaiTongChiPhi();
    }
    public boolean isDaLuuThanhCong() {
        return daLuuThanhCong;
    }

    public String getMaKeHoachDaLuu() {
        return maKeHoachDaLuu;
    }
}

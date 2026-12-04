package ui;

import com.formdev.flatlaf.FlatClientProperties;
import dao.PhanCongNhanVien_DAO;
import dao.PhanCongNhanVien_DAO.LichTrucDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class XemLichLamViecPanel extends JPanel {

    public static final String CA_TAT_CA = "Tất cả";
    public static final String CA_SANG = "Ca sáng (07:30 - 11:30)";
    public static final String CA_CHIEU = "Ca chiều (13:30 - 17:30)";
    public static final String CA_TOI = "Ca tối (18:00 - 21:00)";

    private JSpinner spnNgayLam;
    private JComboBox<String> cboCaLam;
    private JTextField txtTimKiem;
    private JLabel lblThongKeCa;
    private JTable tblLichTruc;
    private DefaultTableModel tableModel;

    private final PhanCongNhanVien_DAO phanCongDAO = new PhanCongNhanVien_DAO();

    public XemLichLamViecPanel() {
        initUI();
        chonCaHienTaiVaTaiDuLieu();
    }

    private void initUI() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(15, 15, 15, 15));
        setBackground(new Color(245, 247, 250));

        // 1. HEADER & THANH CÔNG CỤ LỌC
        JPanel pnlTop = new JPanel(new BorderLayout(10, 10));
        pnlTop.setOpaque(false);

        JLabel lblTitle = new JLabel("LỊCH LÀM VIỆC & NHÂN SỰ TRONG CA");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(25, 118, 210));
        pnlTop.add(lblTitle, BorderLayout.NORTH);

        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        pnlFilter.setBackground(Color.WHITE);
        pnlFilter.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        // Chọn ngày
        pnlFilter.add(new JLabel("Ngày làm việc:"));
        SpinnerDateModel dateModel = new SpinnerDateModel();
        spnNgayLam = new JSpinner(dateModel);
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spnNgayLam, "dd/MM/yyyy");
        spnNgayLam.setEditor(dateEditor);
        spnNgayLam.setPreferredSize(new Dimension(125, 32));
        pnlFilter.add(spnNgayLam);

        // Chọn ca (khớp CK_LLV_CaLamViec trong database_2.sql)
        pnlFilter.add(new JLabel("Ca trực:"));
        cboCaLam = new JComboBox<>(new String[]{
                CA_TAT_CA,
                CA_SANG,
                CA_CHIEU,
                CA_TOI
        });
        cboCaLam.setPreferredSize(new Dimension(210, 32));
        pnlFilter.add(cboCaLam);

        // Tìm nhanh theo tên / mã NV / mã phân công
        txtTimKiem = new JTextField();
        txtTimKiem.setPreferredSize(new Dimension(210, 32));
        txtTimKiem.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Tìm tên, mã NV hoặc mã PC...");
        pnlFilter.add(txtTimKiem);

        // Nút lọc & nút Ca hiện tại
        JButton btnXem = new JButton("Xem lịch");
        btnXem.setPreferredSize(new Dimension(95, 32));
        btnXem.setBackground(new Color(25, 118, 210));
        btnXem.setForeground(Color.WHITE);
        btnXem.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnCaHienTai = new JButton("Ca hiện tại");
        btnCaHienTai.setPreferredSize(new Dimension(105, 32));
        btnCaHienTai.setBackground(new Color(46, 125, 50));
        btnCaHienTai.setForeground(Color.WHITE);
        btnCaHienTai.setFont(new Font("Segoe UI", Font.BOLD, 13));

        pnlFilter.add(btnXem);
        pnlFilter.add(btnCaHienTai);

        pnlTop.add(pnlFilter, BorderLayout.CENTER);
        add(pnlTop, BorderLayout.NORTH);

        // 2. BẢNG HIỂN THỊ NHÂN VIÊN TRONG CA
        String[] columns = {
                "STT",
                "Mã PC",
                "Mã NV",
                "Họ và Tên",
                "Chức vụ",
                "Ca làm việc",
                "Trạng thái",
                "Ghi chú"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblLichTruc = new JTable(tableModel);
        tblLichTruc.setRowHeight(36);
        tblLichTruc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tblLichTruc.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tblLichTruc.getTableHeader().setBackground(new Color(232, 240, 254));
        tblLichTruc.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblLichTruc.setShowHorizontalLines(true);
        tblLichTruc.setGridColor(new Color(230, 230, 230));

        // Căn giữa các cột ngắn
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblLichTruc.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblLichTruc.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        tblLichTruc.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        tblLichTruc.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        tblLichTruc.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);

        tblLichTruc.getColumnModel().getColumn(0).setMaxWidth(55);
        tblLichTruc.getColumnModel().getColumn(1).setPreferredWidth(85);
        tblLichTruc.getColumnModel().getColumn(2).setPreferredWidth(85);
        tblLichTruc.getColumnModel().getColumn(3).setPreferredWidth(180);
        tblLichTruc.getColumnModel().getColumn(5).setPreferredWidth(190);

        JScrollPane scrollPane = new JScrollPane(tblLichTruc);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // 3. FOOTER THỐNG KÊ NHANH
        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBottom.setOpaque(false);
        lblThongKeCa = new JLabel("Tổng số nhân viên trong ca: 0");
        lblThongKeCa.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblThongKeCa.setForeground(new Color(55, 71, 79));
        pnlBottom.add(lblThongKeCa);
        add(pnlBottom, BorderLayout.SOUTH);

        // SỰ KIỆN
        btnXem.addActionListener(e -> loadDuLieu());
        cboCaLam.addActionListener(e -> loadDuLieu());
        spnNgayLam.addChangeListener(e -> loadDuLieu());
        btnCaHienTai.addActionListener(e -> chonCaHienTaiVaTaiDuLieu());
        txtTimKiem.addActionListener(e -> loadDuLieu());
        txtTimKiem.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                loadDuLieu();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                loadDuLieu();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                loadDuLieu();
            }
        });
    }

    /**
     * Tự động xác định ca làm việc theo giờ hiện tại:
     * - Trước 12:30 -> Ca sáng (07:30 - 11:30)
     * - Từ 12:30 đến trước 17:45 -> Ca chiều (13:30 - 17:30)
     * - Từ 17:45 trở đi -> Ca tối (18:00 - 21:00)
     */
    private void chonCaHienTaiVaTaiDuLieu() {
        spnNgayLam.setValue(new Date());
        LocalTime now = LocalTime.now();

        if (now.isBefore(LocalTime.of(12, 30))) {
            cboCaLam.setSelectedItem(CA_SANG);
        } else if (now.isBefore(LocalTime.of(17, 45))) {
            cboCaLam.setSelectedItem(CA_CHIEU);
        } else {
            cboCaLam.setSelectedItem(CA_TOI);
        }
        loadDuLieu();
    }

    public void loadDuLieu() {
        Date selectedDate = (Date) spnNgayLam.getValue();
        LocalDate localDate = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        String ca = (String) cboCaLam.getSelectedItem();
        String keyword = txtTimKiem.getText().trim().toLowerCase();

        List<LichTrucDTO> danhSach = phanCongDAO.getDanhSachNhanVienTrongCa(localDate, ca);
        tableModel.setRowCount(0);

        int stt = 1;
        for (LichTrucDTO item : danhSach) {
            String maPC = item.maPhanCong != null ? item.maPhanCong : "";
            String maNV = item.maNV != null ? item.maNV : "";
            String tenNV = item.tenNV != null ? item.tenNV : "";
            String chucVu = item.chucVu != null ? item.chucVu : "";
            String caLam = item.caLamViec != null ? item.caLamViec : "";
            String trangThai = item.trangThai != null ? item.trangThai : "";
            String ghiChu = item.ghiChu != null ? item.ghiChu : "";

            if (!keyword.isEmpty()
                    && !tenNV.toLowerCase().contains(keyword)
                    && !maNV.toLowerCase().contains(keyword)
                    && !maPC.toLowerCase().contains(keyword)) {
                continue;
            }

            tableModel.addRow(new Object[]{
                    stt++,
                    maPC,
                    maNV,
                    tenNV,
                    chucVu,
                    caLam,
                    trangThai,
                    ghiChu
            });
        }
        lblThongKeCa.setText("Tổng số nhân viên trong ca: " + (stt - 1));
    }
}
package ui;

import connectDB.ConnectDB;
import dao.BenhNhan_DAO;
import dao.HoSoBenhNhan_DAO;
import dao.KeHoachDieuTri_DAO;
import dao.NhanVien_DAO;
import model.*;
import utils.GiaoDienStyle;

import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.JTextComponent;

import com.toedter.calendar.JDateChooser;
import dao.LichHenDAO;

public class HoSoBenhNhanPanel extends JPanel implements ActionListener, MouseListener {

    private final Color NAVY = GiaoDienStyle.MAU_NAVY;
    private final Color BG = GiaoDienStyle.MAU_NEN;
    private final Color WHITE = GiaoDienStyle.MAU_TRANG;
    private final Color MUTED = GiaoDienStyle.MAU_PHU;
    private final Color BLUE = GiaoDienStyle.MAU_TEAL;
    private final Color GREEN = new Color(40, 150, 90);
    private final Color RED = GiaoDienStyle.MAU_DO;

    private JTable tblHoSo;
    private DefaultTableModel modelTable;

    private JTextField txtMaBenhNhan;
    private JTextField txtMaKeHoach;

    private JDateChooser dcNgayKham;

    private JTextArea txtTinhTrangRangMieng;
    private JTextArea txtChanDoan;
    private JTextArea txtPhuongPhapDieuTri;
    private JTextArea txtTienSuBenh;
    private JTextArea txtDiUng;
    private JTextArea txtBenhLyNen;
    private JTextArea txtNguoiLienHe;
    private JTextField txtSoDTNLH;
    private JTextArea txtGhiChu;

    private JButton btnChonBN;
    private JButton btnThemBenhNhan;
    private JButton btnLuu;
    private JButton btnXoa;
    private JButton btnHuy;
    private JButton btnXemChiTiet;

    private final String maNVHienTai;
    private String maLichHenTuCheckIn;

    private final HoSoBenhNhan_DAO hoSoDAO = new HoSoBenhNhan_DAO();
    private final BenhNhan_DAO benhNhanDAO = new BenhNhan_DAO();
    private final KeHoachDieuTri_DAO keHoachDAO = new KeHoachDieuTri_DAO();
    private final NhanVien_DAO nhanVienDAO = new NhanVien_DAO();
    private final LichHenDAO lichHenDAO = new LichHenDAO();
    private List<DichVu> dsDichVuTuLichHen = new ArrayList<>();

    private String tenNVHienTai = "";
    private String maHoSoDangChon = "";
    private String maBenhNhanDangChon = "";
    private String maNhanVienDangChon = "";
    private String maKeHoachDangChon = "";
    private String maBenhNhanTuCheckIn = "";

    private boolean dangThemMoi = false;
    private boolean daHienCanhBao = false;

    public HoSoBenhNhanPanel(String maNVHienTai) {
        this.maNVHienTai = maNVHienTai;

        NhanVien nv = nhanVienDAO.getNhanVienTheoMa(maNVHienTai);

        if (nv != null) {
            tenNVHienTai = nv.getHoTen();
        }

        khoiTaoPanel();
    }

    public HoSoBenhNhanPanel() {
        this(null);
    }

    private void khoiTaoPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        taoGiaoDien();
        dangKySuKien();
        taiDanhSachHoSo();
        datTrangThaiBanDau();
    }

    private void taoGiaoDien() {
        JLabel lblTieuDe = new JLabel("QUẢN LÝ HỒ SƠ BỆNH NHÂN");
        lblTieuDe.setFont(new Font("Arial", Font.BOLD, 23));
        lblTieuDe.setForeground(NAVY);
        lblTieuDe.setBorder(new EmptyBorder(0, 0, 10, 0));

        add(lblTieuDe, BorderLayout.NORTH);

        JPanel pnlDanhSach = taoPanelDanhSach();
        JPanel pnlChiTiet = taoPanelChiTiet();

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pnlDanhSach, pnlChiTiet);

        splitPane.setResizeWeight(0.75);
        splitPane.setContinuousLayout(true);
        splitPane.setOneTouchExpandable(true);
        splitPane.setBorder(null);

        add(splitPane, BorderLayout.CENTER);

        splitPane.setDividerLocation(0.75);
    }

    private JPanel taoPanelDanhSach() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)), new EmptyBorder(12, 12, 12, 12)));

        JLabel lblDanhSach = new JLabel("Danh sách hồ sơ bệnh nhân");
        lblDanhSach.setFont(new Font("Arial", Font.BOLD, 17));
        lblDanhSach.setForeground(NAVY);

        panel.add(lblDanhSach, BorderLayout.NORTH);

        String[] columns = {
                "Mã hồ sơ",
                "Mã BN",
                "Tên Nhân Viên",
                "Mã KH",
                "Ngày khám",
                "Tình trạng răng miệng",
                "Chẩn đoán",
                "Phương pháp điều trị",
                "Tiền sử bệnh",
                "Dị ứng",
                "Bệnh lý nền",
                "Người liên hệ",
                "SĐT người liên hệ",
                "Ghi chú"
        };

        modelTable = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {

                return false;
            }
        };

        tblHoSo = new JTable(modelTable);
        tblHoSo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblHoSo.setRowHeight(28);
        tblHoSo.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        // Cố định độ rộng tương đối giữa các cột
        tblHoSo.getColumnModel().getColumn(2).setPreferredWidth(180); // Tên nhân viên
        tblHoSo.getColumnModel().getColumn(3).setPreferredWidth(70);  // Mã KH
        tblHoSo.setFillsViewportHeight(true);

        GiaoDienStyle.dinhDangBang(tblHoSo);

        JScrollPane scrollTable = new JScrollPane(tblHoSo, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        scrollTable.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

        scrollTable.getViewport().setBackground(WHITE);

        panel.add(scrollTable, BorderLayout.CENTER);

        return panel;
    }
    private void xemChiTiet() {
        int row = tblHoSo.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng chọn hồ sơ bệnh nhân cần xem chi tiết!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = tblHoSo.convertRowIndexToModel(row);

        String maBN = layGiaTriBang(modelRow, 1);
        String maKH = layGiaTriBang(modelRow, 3);

        BenhNhan bn = benhNhanDAO.getBenhNhanTheoMa(maBN);

        if (bn == null) {
            hienThiCanhBao("Không tìm thấy thông tin bệnh nhân!");
            return;
        }

        String gioiTinh = bn.isGioiTinh() ? "Nam" : "Nữ";

        String thongTinBN = "THÔNG TIN BỆNH NHÂN\n" + "Mã bệnh nhân: " + bn.getMaBenhNhan() + "\n" + "Họ tên: " + bn.getHoTen() + "\n" + "Ngày sinh: " + bn.getNgaySinh() + "\n" + "Giới tính: " + gioiTinh + "\n" + "Số điện thoại: " + bn.getSoDT() + "\n" + "Email: " + bn.getEmail() + "\n" + "Địa chỉ: " + bn.getDiaChi();

        String thongTinHS = "\n\nTHÔNG TIN HỒ SƠ KHÁM BỆNH\n" + "Mã hồ sơ: " + layGiaTriBang(modelRow, 0) + "\n" + "Ngày khám: " + layGiaTriBang(modelRow, 4) + "\n" + "Tình trạng răng miệng: " + layGiaTriBang(modelRow, 5) + "\n" + "Chẩn đoán: " + layGiaTriBang(modelRow, 6) + "\n" + "Phương pháp điều trị: " + layGiaTriBang(modelRow, 7) + "\n" + "Tiền sử bệnh: " + layGiaTriBang(modelRow, 8) + "\n" + "Dị ứng: " + layGiaTriBang(modelRow, 9) + "\n" + "Bệnh lý nền: " + layGiaTriBang(modelRow, 10) + "\n" + "Ghi chú: " + layGiaTriBang(modelRow, 13);

        String thongTinKH = "\n\nTHÔNG TIN KẾ HOẠCH ĐIỀU TRỊ\n" + "Mã kế hoạch: " + maKH + "\n" + "Chẩn đoán: " + layGiaTriBang(modelRow, 6);

        JTextArea txtChiTiet = new JTextArea(thongTinBN + thongTinHS + thongTinKH);

        txtChiTiet.setEditable(false);
        txtChiTiet.setLineWrap(true);
        txtChiTiet.setWrapStyleWord(true);
        txtChiTiet.setFont(new Font("Arial", Font.PLAIN, 14));
        txtChiTiet.setCaretPosition(0);

        JScrollPane scroll = new JScrollPane(txtChiTiet);
        scroll.setPreferredSize(new Dimension(550, 450));

        JOptionPane.showMessageDialog(this, scroll, "Chi tiết bệnh nhân và kế hoạch điều trị",JOptionPane.INFORMATION_MESSAGE);}
    public void nhanMaBenhNhanTuCheckIn(String maBN) {
        if (maBN == null || maBN.trim().isEmpty()) {
            return;
        }

        xoaForm();
        datTrangThaiBanDau();

        maBenhNhanTuCheckIn = maBN.trim();

        txtMaBenhNhan.setText(maBenhNhanTuCheckIn);

        khoaForm(false);

        dangThemMoi = true;

        btnChonBN.setEnabled(false);
        btnThemBenhNhan.setEnabled(true);
        btnLuu.setEnabled(false);
        btnXoa.setEnabled(false);
    }
    private JPanel taoPanelChiTiet() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblChiTiet = new JLabel("Thông tin hồ sơ khám bệnh");
        lblChiTiet.setFont(new Font("Arial", Font.BOLD, 17));
        lblChiTiet.setForeground(NAVY);

        panel.add(lblChiTiet, BorderLayout.NORTH);

        txtMaBenhNhan = new JTextField();
        txtMaKeHoach = new JTextField();
        txtMaBenhNhan.setEditable(false);
        txtMaKeHoach.setEditable(false);

//        txtMaBenhNhan.setToolTipText("Nhập mã bệnh nhân đã tồn tại");
//        txtMaKeHoach.setToolTipText("Nhập mã kế hoạch điều trị đã tồn tại");

        dcNgayKham = new JDateChooser();
        dcNgayKham.setDateFormatString("dd/MM/yyyy");
        dcNgayKham.setPreferredSize(new Dimension(180, 30));

        txtTinhTrangRangMieng = taoTextArea(2);
        txtChanDoan = taoTextArea(2);
        txtPhuongPhapDieuTri = taoTextArea(2);
        txtTienSuBenh = taoTextArea(2);
        txtDiUng = taoTextArea(2);
        txtBenhLyNen = taoTextArea(2);
        txtNguoiLienHe = taoTextArea(2);
        txtSoDTNLH = new JTextField();
        txtGhiChu = taoTextArea(2);

        // Kiểm tra đã chọn bệnh nhân trước khi nhập
        kiemTraTruocKhiNhap(txtTinhTrangRangMieng);
        kiemTraTruocKhiNhap(txtChanDoan);
        kiemTraTruocKhiNhap(txtPhuongPhapDieuTri);
        kiemTraTruocKhiNhap(txtTienSuBenh);
        kiemTraTruocKhiNhap(txtDiUng);
        kiemTraTruocKhiNhap(txtBenhLyNen);
        kiemTraTruocKhiNhap(txtNguoiLienHe);
        kiemTraTruocKhiNhap(txtSoDTNLH);
        kiemTraTruocKhiNhap(txtGhiChu);

        JPanel pnlForm = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlForm.setBackground(WHITE);

        JPanel pnlTrai = new JPanel(new GridBagLayout());
        pnlTrai.setBackground(WHITE);

        themTruong(pnlTrai, 0, "Mã bệnh nhân:", txtMaBenhNhan);
        themTruong(pnlTrai, 1, "Ngày khám:", dcNgayKham);
        themTruong(pnlTrai, 2, "Tình trạng răng miệng:", taoScroll(txtTinhTrangRangMieng));
        themTruong(pnlTrai, 3, "Phương pháp điều trị:", taoScroll(txtPhuongPhapDieuTri));
        themTruong(pnlTrai, 4, "Dị ứng:", taoScroll(txtDiUng));
        themTruong(pnlTrai, 5, "Người liên hệ:", taoScroll(txtNguoiLienHe));

        JPanel pnlPhai = new JPanel(new GridBagLayout());
        pnlPhai.setBackground(WHITE);

        themTruong(pnlPhai, 0, "Mã kế hoạch:", txtMaKeHoach);
        themTruong(pnlPhai, 1, "SĐT người liên hệ:", txtSoDTNLH);
        themTruong(pnlPhai, 2, "Chẩn đoán:", taoScroll(txtChanDoan));
        themTruong(pnlPhai, 3, "Tiền sử bệnh:", taoScroll(txtTienSuBenh));
        themTruong(pnlPhai, 4, "Bệnh lý nền:", taoScroll(txtBenhLyNen));
        themTruong(pnlPhai, 5, "Ghi chú:", taoScroll(txtGhiChu));

        pnlForm.add(pnlTrai);
        pnlForm.add(pnlPhai);

        panel.add(pnlForm, BorderLayout.CENTER);

        JPanel pnlNut = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 10, 5));
        pnlNut.setBackground(WHITE);

        btnChonBN = GiaoDienStyle.taoNut("Chọn bệnh nhân", BLUE, 13);
        btnThemBenhNhan = GiaoDienStyle.taoNut("Thêm bệnh nhân", GREEN, 13);
        btnLuu = GiaoDienStyle.taoNut("Lưu", GREEN, 13);
        btnXoa = GiaoDienStyle.taoNut("Xóa", RED, 13);
        btnHuy = GiaoDienStyle.taoNut("Làm mới", MUTED, 13);
        btnXemChiTiet = GiaoDienStyle.taoNut("Xem chi tiết", BLUE, 13);

        JButton[] dsNut = {
                btnChonBN,btnThemBenhNhan, btnLuu, btnXoa, btnHuy, btnXemChiTiet
        };

        for (JButton nut : dsNut) {
            nut.setFont(new Font("Arial", Font.BOLD, 13));
            nut.setPreferredSize(new Dimension(115, 36));
            nut.setHorizontalAlignment(SwingConstants.CENTER);
            nut.setIcon(null);
        }
        btnChonBN.setPreferredSize(new Dimension(130, 36));
        btnThemBenhNhan.setPreferredSize(new Dimension(145, 36));
        btnLuu.setPreferredSize(new Dimension(100, 36));
        btnXoa.setPreferredSize(new Dimension(100, 36));
        btnHuy.setPreferredSize(new Dimension(115, 36));
        btnXemChiTiet.setPreferredSize(new Dimension(125, 36));

        pnlNut.add(btnChonBN);
        pnlNut.add(btnThemBenhNhan);
        pnlNut.add(btnLuu);
        pnlNut.add(btnXoa);
        pnlNut.add(btnHuy);
        pnlNut.add(btnXemChiTiet);

        panel.add(pnlNut, BorderLayout.SOUTH);

        return panel;
    }

    private JTextArea taoTextArea(int soDong) {
        JTextArea textArea = new JTextArea(soDong, 15);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(new Font("Arial", Font.PLAIN, 13));
        return textArea;
    }
    private void kiemTraTruocKhiNhap(JTextComponent txt) {
        txt.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {

                // Chỉ cảnh báo khi đang thêm hồ sơ mới
                // và chưa chọn bệnh nhân
                if (dangThemMoi
                        && (maBenhNhanTuCheckIn == null
                        || maBenhNhanTuCheckIn.trim().isEmpty())
                        && !daHienCanhBao) {

                    daHienCanhBao = true;

                    JOptionPane.showMessageDialog(
                            HoSoBenhNhanPanel.this,
                            "Vui lòng chọn bệnh nhân!",
                            "Thông báo",
                            JOptionPane.WARNING_MESSAGE
                    );

                    btnChonBN.requestFocusInWindow();
                }
            }
        });
    }

    private JScrollPane taoScroll(JTextArea textArea) {
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(180, 30));
        return scrollPane;
    }

    private void themTruong(JPanel panel, int row, String ten, JComponent component) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.gridy = row;

        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;

        JLabel label = new JLabel(ten);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        panel.add(component, gbc);
    }

    private void dangKySuKien() {
        btnChonBN.addActionListener(this);
        btnThemBenhNhan.addActionListener(this);
        btnXemChiTiet.addActionListener(this);
        btnLuu.addActionListener(this);
        btnXoa.addActionListener(this);
        btnHuy.addActionListener(this);
        tblHoSo.addMouseListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == btnChonBN) {
            batDauThemMoi();
        }
        else if (source == btnThemBenhNhan) {
            themHoSo();
        }
        else if (source == btnLuu) {
            suaHoSo();
        }
        else if (source == btnXemChiTiet) {
            xemChiTiet();
        }
        else if (source == btnXoa) {
            xoaHoSo();
        }
        else if (source == btnHuy) {
            xoaForm();
            tblHoSo.clearSelection();
            datTrangThaiBanDau();
        }
    }

    // ===================== TẢI DANH SÁCH =====================

    private void taiDanhSachHoSo() {
        modelTable.setRowCount(0);

        List<HoSoBenhNhan> dsHoSo = hoSoDAO.getAllHoSoBenhNhan();
        List<KeHoachDieuTri> dsKeHoach = keHoachDAO.getAll();

        Map<String, String> mapMaKeHoach = new LinkedHashMap<>();

        // Ánh xạ mã hồ sơ -> mã kế hoạch
        for (KeHoachDieuTri kh : dsKeHoach) {
            if (kh.getMaHoSo() != null) {
                mapMaKeHoach.put(
                        kh.getMaHoSo().getMaHoSo(),
                        kh.getMaKeHoach()
                );
            }
        }

        for (HoSoBenhNhan hs : dsHoSo) {
            String maHS = hs.getMaHoSo();

            Object[] row = {
                    maHS,
                    hs.getMaBenhNhan() == null
                            ? "" : hs.getMaBenhNhan().getMaBenhNhan(),

                    hs.getMaNV() == null
                            ? "" : hs.getMaNV().getHoTen(),

                    mapMaKeHoach.getOrDefault(maHS, ""),

                    hs.getNgayKham() == null
                            ? "" : hs.getNgayKham().toString(),

                    hs.getTinhTrangRangMieng(),
                    hs.getChanDoan(),
                    hs.getPhuongPhapDieuTri(),

                    hs.getTienSuBenh() == null ? "" : hs.getTienSuBenh(),
                    hs.getDiUng() == null ? "" : hs.getDiUng(),
                    hs.getBenhLyNen() == null ? "" : hs.getBenhLyNen(),
                    hs.getNguoiLienHe() == null ? "" : hs.getNguoiLienHe(),
                    hs.getSoDTNLH() == null ? "" : hs.getSoDTNLH(),
                    hs.getGhiChu() == null ? "" : hs.getGhiChu()
            };

            modelTable.addRow(row);
        }
    }

    private String layTenBenhNhan(HoSoBenhNhan hs) {
        return hs.getMaBenhNhan() == null ? "" : hs.getMaBenhNhan().getHoTen();
    }

    private String layTenNhanVien(HoSoBenhNhan hs) {
        return hs.getMaNV() == null ? "" : hs.getMaNV().getHoTen();
    }



    // ===================== CHỌN HỒ SƠ =====================

    @Override
    public void mouseClicked(MouseEvent e) {
        int row = tblHoSo.getSelectedRow();

        if (row < 0) {
            return;
        }

        int modelRow = tblHoSo.convertRowIndexToModel(row);

        maHoSoDangChon = layGiaTriBang(modelRow, 0);
        maBenhNhanDangChon = layGiaTriBang(modelRow, 1);
        maNhanVienDangChon = layGiaTriBang(modelRow, 2);
        maKeHoachDangChon = layGiaTriBang(modelRow, 3);

        hienThiChiTiet(modelRow);

        btnChonBN.setEnabled(false);
        btnThemBenhNhan.setEnabled(false);
        btnLuu.setEnabled(true);
        btnXoa.setEnabled(true);

        dangThemMoi = false;
        khoaForm(false);
    }

    @Override
    public void mousePressed(MouseEvent e) {}

    @Override
    public void mouseReleased(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}

    private void hienThiChiTiet(int row) {
        txtMaBenhNhan.setText(layGiaTriBang(row, 1));
        txtMaKeHoach.setText(layGiaTriBang(row, 3));

        String ngayKham = layGiaTriBang(row, 4);
        try {
            if (!ngayKham.isEmpty()) {
                LocalDate localDate = LocalDate.parse(ngayKham);

                Date date = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

                dcNgayKham.setDate(date);
            } else {
                dcNgayKham.setDate(null);
            }
        } catch (Exception ex) {
            dcNgayKham.setDate(null);
        }

        txtTinhTrangRangMieng.setText(layGiaTriBang(row, 5));
        txtChanDoan.setText(layGiaTriBang(row, 6));
        txtPhuongPhapDieuTri.setText(layGiaTriBang(row, 7));
        txtTienSuBenh.setText(layGiaTriBang(row, 8));
        txtDiUng.setText(layGiaTriBang(row, 9));
        txtBenhLyNen.setText(layGiaTriBang(row, 10));
        txtNguoiLienHe.setText(layGiaTriBang(row, 11));
        txtSoDTNLH.setText(layGiaTriBang(row, 12));
        txtGhiChu.setText(layGiaTriBang(row, 13));
    }

    private String layGiaTriBang(int row, int column) {
        Object value = modelTable.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }


    private void batDauThemMoi() {

        // Xóa dữ liệu và mã lịch hẹn của lần chọn trước
        xoaForm();

        maBenhNhanTuCheckIn = null;
        maLichHenTuCheckIn = null;

        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);

        LocalDate ngayHen = LocalDate.now();

        ChonBenhNhanCoLichHen_Dialog dialog =
                new ChonBenhNhanCoLichHen_Dialog(parent, ngayHen);

        dialog.setVisible(true);

        // Lấy mã bệnh nhân và mã lịch hẹn được chọn
        String maBN = dialog.getMaBenhNhanChon();
        String maLH = dialog.getMaLichHenChon();

        // Không chọn lịch hẹn hoặc nhấn Hủy
        if (maBN == null || maLH == null) {
            datTrangThaiBanDau();
            return;
        }

        BenhNhan bn = benhNhanDAO.getBenhNhanTheoMa(maBN);

        if (bn == null) {
            hienThiCanhBao("Không tìm thấy thông tin bệnh nhân!");
            datTrangThaiBanDau();
            return;
        }

        // Lưu mã để sử dụng trong quá trình làm việc
        maBenhNhanTuCheckIn = maBN;
        maLichHenTuCheckIn = maLH;

// Lấy thông tin lịch hẹn đã chọn
        LichHen lichHen = lichHenDAO.getThongTinLichHen(maLH);

        if (lichHen == null || lichHen.getNgayHen() == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không tìm thấy thông tin ngày hẹn.",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE
            );

            xoaForm();
            datTrangThaiBanDau();
            return;
        }

   // Tự động lấy ngày hẹn làm ngày khám
        dcNgayKham.setDate(java.sql.Date.valueOf(lichHen.getNgayHen()));

   // Không cho sửa ngày khám để tránh sai lệch khi liên kết
        dcNgayKham.setEnabled(false);

   // Lấy dịch vụ của lịch hẹn
        dsDichVuTuLichHen = lichHenDAO.getDanhSachDichVuTheoLichHen(maLichHenTuCheckIn);

        if (dsDichVuTuLichHen == null || dsDichVuTuLichHen.isEmpty()) {
            hienThiCanhBao("Lịch hẹn này chưa có dịch vụ!");
            xoaForm();
            datTrangThaiBanDau();
            return;
        }

        daHienCanhBao = false;

        txtMaBenhNhan.setText(maBN);

        khoaForm(false);

        dangThemMoi = true;

        btnThemBenhNhan.setEnabled(true);
        btnLuu.setEnabled(false);
        btnXoa.setEnabled(false);
        btnChonBN.setEnabled(false);
    }

    private void themHoSo() {
        if (!kiemTraDuLieu()) {
            return;
        }

        if (maNVHienTai == null || maNVHienTai.trim().isEmpty()) {
            hienThiCanhBao("Không tìm thấy mã nhân viên đang đăng nhập!");
            return;
        }

        if (maBenhNhanTuCheckIn == null
                || maBenhNhanTuCheckIn.trim().isEmpty()) {
            hienThiCanhBao("Vui lòng chọn bệnh nhân từ lịch hẹn!");
            return;
        }

        if (maLichHenTuCheckIn == null
                || maLichHenTuCheckIn.trim().isEmpty()) {
            hienThiCanhBao("Không tìm thấy mã lịch hẹn!");
            return;
        }

        if (dsDichVuTuLichHen == null || dsDichVuTuLichHen.isEmpty()) {
            hienThiCanhBao("Lịch hẹn chưa có dịch vụ!");
            return;
        }

        try {
            String maBN = maBenhNhanTuCheckIn.trim();

            BenhNhan bn = benhNhanDAO.getBenhNhanTheoMa(maBN);

            if (bn == null) {
                hienThiCanhBao("Không tìm thấy thông tin bệnh nhân!");
                return;
            }

            Date ngayKhamDate = dcNgayKham.getDate();

            if (ngayKhamDate == null) {
                hienThiCanhBao("Vui lòng chọn ngày khám!");
                return;
            }

            LocalDate ngayKham = ngayKhamDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            NhanVien nv = new NhanVien();
            nv.setMaNV(maNVHienTai.trim());

            // =========================================
            // BƯỚC 1: TẠO HỒ SƠ BỆNH NHÂN TRƯỚC
            // =========================================

            HoSoBenhNhan hs = new HoSoBenhNhan(
                    null,
                    bn,
                    nv,
                    ngayKham,
                    txtTinhTrangRangMieng.getText().trim(),
                    txtChanDoan.getText().trim(),
                    txtPhuongPhapDieuTri.getText().trim(),
                    giaTriHoacNull(txtTienSuBenh.getText()),
                    giaTriHoacNull(txtDiUng.getText()),
                    giaTriHoacNull(txtBenhLyNen.getText()),
                    giaTriHoacNull(txtNguoiLienHe.getText()),
                    giaTriHoacNull(txtSoDTNLH.getText()),
                    giaTriHoacNull(txtGhiChu.getText())
            );

            boolean themHoSo = hoSoDAO.insert(hs);

            if (!themHoSo) {
                hienThiCanhBao("Thêm hồ sơ bệnh nhân thất bại!");
                return;
            }

            // DAO đã tự sinh mã và gán vào đối tượng hs
            String maHS = hs.getMaHoSo();

            // =========================================
            // BƯỚC 2: TẠO KẾ HOẠCH ĐIỀU TRỊ
            // =========================================

            String maKH = keHoachDAO.sinhMaKeHoachMoi();

            if (maKH == null || maKH.trim().isEmpty()) {
                hienThiCanhBao(
                        "Đã tạo hồ sơ " + maHS
                                + " nhưng không thể sinh mã kế hoạch điều trị!"
                );
                return;
            }

            KeHoachDieuTri kh = new KeHoachDieuTri();
            kh.setMaKeHoach(maKH);
            kh.setMaHoSo(hs);
            kh.setChanDoan(txtChanDoan.getText().trim());
            kh.setNgayBatDau(ngayKham);
            kh.setNgayKetThuc(ngayKham);
            kh.setTrangThai("Chưa thực hiện");

            // =========================================
            // BƯỚC 3: ĐƯA DỊCH VỤ LỊCH HẸN VÀO KẾ HOẠCH
            // =========================================

            List<Map<String, Object>> dsChiTietDV = new ArrayList<>();

            double tongChiPhi = 0;

            for (DichVu dv : dsDichVuTuLichHen) {
                Map<String, Object> chiTiet = new LinkedHashMap<>();

                chiTiet.put("MaDV", dv.getMaDV());
                chiTiet.put("SoLuong", 1);
                chiTiet.put("DonGia", dv.getDonGia());

                dsChiTietDV.add(chiTiet);

                tongChiPhi += dv.getDonGia();
            }

            kh.setChiPhiDuKien(tongChiPhi);

            // Thêm kế hoạch và các dịch vụ chi tiết
            boolean themKeHoach = keHoachDAO.themKeHoachVaChiTiet(kh, dsChiTietDV);

            if (!themKeHoach) {
                hienThiCanhBao(
                        "Đã tạo hồ sơ " + maHS
                                + " nhưng thêm kế hoạch điều trị thất bại!"
                );
                return;
            }

            // =========================================
            // BƯỚC 4: LIÊN KẾT LỊCH HẸN VỚI HỒ SƠ
            // =========================================

            boolean capNhatLichHen;

            try (Connection con = ConnectDB.getInstance().getConnection()) {
                capNhatLichHen = lichHenDAO.capNhatMaHoSo(con, maLichHenTuCheckIn, maHS);
            }

            if (!capNhatLichHen) {
                hienThiCanhBao(
                        "Đã tạo hồ sơ và kế hoạch điều trị thành công, "
                                + "nhưng chưa liên kết được hồ sơ với lịch hẹn!"
                );
                return;
            }

            // =========================================
            // BƯỚC 5: THÔNG BÁO VÀ LÀM MỚI
            // =========================================

            JOptionPane.showMessageDialog(
                    this,
                    "Tạo hồ sơ và kế hoạch điều trị thành công!"
                            + "\nMã bệnh nhân: " + maBN
                            + "\nMã hồ sơ: " + maHS
                            + "\nMã kế hoạch: " + maKH,
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );

            taiDanhSachHoSo();

            xoaForm();
            tblHoSo.clearSelection();
            datTrangThaiBanDau();

        } catch (Exception ex) {
            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi khi thêm hồ sơ: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    // ===================== SỬA HỒ SƠ =====================

    private void suaHoSo() {
        if (maHoSoDangChon == null || maHoSoDangChon.trim().isEmpty()) {
            hienThiCanhBao("Vui lòng chọn hồ sơ cần sửa từ bảng.");
            return;
        }

        if (!kiemTraDuLieu()) {
            return;
        }

        try {
            LocalDate ngayKham = dcNgayKham.getDate()
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            String maBN = txtMaBenhNhan.getText().trim();
            if (maBN.isEmpty()) {
                hienThiCanhBao("Mã bệnh nhân không được để trống.");
                return;
            }

            BenhNhan bn = new BenhNhan();
            bn.setMaBenhNhan(maBN);

            // Lấy lại hồ sơ đang chọn theo mã bệnh nhân
            List<HoSoBenhNhan> dsHoSo =
                    hoSoDAO.getHoSoTheoMaBenhNhan(maBenhNhanDangChon);

            NhanVien nv = null;

            if (dsHoSo != null) {
                for (HoSoBenhNhan hoSo : dsHoSo) {
                    if (maHoSoDangChon.equals(hoSo.getMaHoSo())) {
                        nv = hoSo.getMaNV();
                        break;
                    }
                }
            }

            if (nv == null) {
                JOptionPane.showMessageDialog(this,
                        "Không tìm thấy thông tin nhân viên của hồ sơ!");
                return;
            }


            HoSoBenhNhan hs = new HoSoBenhNhan(
                    maHoSoDangChon,
                    bn,
                    nv,
                    ngayKham,
                    txtTinhTrangRangMieng.getText().trim(),
                    txtChanDoan.getText().trim(),
                    txtPhuongPhapDieuTri.getText().trim(),
                    giaTriHoacNull(txtTienSuBenh.getText()),
                    giaTriHoacNull(txtDiUng.getText()),
                    giaTriHoacNull(txtBenhLyNen.getText()),
                    giaTriHoacNull(txtNguoiLienHe.getText()),
                    giaTriHoacNull(txtSoDTNLH.getText()),
                    giaTriHoacNull(txtGhiChu.getText())
            );

            boolean thanhCong = hoSoDAO.update(hs);

            if (thanhCong) {
                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật hồ sơ thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );

                taiDanhSachHoSo();
                xoaForm();
                tblHoSo.clearSelection();
                datTrangThaiBanDau();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Cập nhật hồ sơ thất bại!",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {
            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi khi cập nhật hồ sơ: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private boolean kiemTraDuLieu() {
        if (dcNgayKham.getDate() == null) {
            hienThiCanhBao("Vui lòng chọn ngày khám.");
            return false;
        }

        LocalDate ngayKham = dcNgayKham.getDate()
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        if (ngayKham.isAfter(LocalDate.now())) {
            hienThiCanhBao("Ngày khám không được lớn hơn ngày hiện tại.");
            return false;
        }

        if (txtTinhTrangRangMieng.getText().trim().isEmpty()) {
            hienThiCanhBao("Vui lòng nhập tình trạng răng miệng.");
            txtTinhTrangRangMieng.requestFocusInWindow();
            return false;
        }

        if (txtChanDoan.getText().trim().isEmpty()) {
            hienThiCanhBao("Vui lòng nhập chẩn đoán.");
            txtChanDoan.requestFocusInWindow();
            return false;
        }

        if (txtPhuongPhapDieuTri.getText().trim().isEmpty()) {
            hienThiCanhBao("Vui lòng nhập phương pháp điều trị.");
            txtPhuongPhapDieuTri.requestFocusInWindow();
            return false;
        }

        String soDT = txtSoDTNLH.getText().trim();

        if (!soDT.isEmpty() && !soDT.matches("\\d{10}")) {
            hienThiCanhBao(
                    "Số điện thoại người liên hệ phải gồm đúng 10 chữ số."
            );
            txtSoDTNLH.requestFocusInWindow();
            return false;
        }

        return true;
    }

    private void hienThiCanhBao(String noiDung) {
        JOptionPane.showMessageDialog(
                this,
                noiDung,
                "Dữ liệu chưa hợp lệ",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private String giaTriHoacNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }


    private void xoaHoSo() {
        if (maHoSoDangChon == null || maHoSoDangChon.isEmpty()) {
            hienThiCanhBao("Vui lòng chọn hồ sơ cần xóa.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa hồ sơ "
                        + maHoSoDangChon + "?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean thanhCong = hoSoDAO.delete(maHoSoDangChon);

            if (thanhCong) {
                JOptionPane.showMessageDialog(
                        this,
                        "Xóa hồ sơ thành công!",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );

                taiDanhSachHoSo();
                xoaForm();
                tblHoSo.clearSelection();
                datTrangThaiBanDau();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Không thể xóa hồ sơ.",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {
            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Xóa hồ sơ thất bại: " + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void xoaForm() {
        txtMaBenhNhan.setText("");
        txtMaKeHoach.setText("");

        dcNgayKham.setDate(null);

        txtTinhTrangRangMieng.setText("");
        txtChanDoan.setText("");
        txtPhuongPhapDieuTri.setText("");
        txtTienSuBenh.setText("");
        txtDiUng.setText("");
        txtBenhLyNen.setText("");
        txtNguoiLienHe.setText("");
        txtSoDTNLH.setText("");
        txtGhiChu.setText("");

        maHoSoDangChon = "";
        maBenhNhanDangChon = "";
        maNhanVienDangChon = "";
        maKeHoachDangChon = "";
        maBenhNhanTuCheckIn = "";
        maLichHenTuCheckIn = null;
        dsDichVuTuLichHen.clear();

        daHienCanhBao = false;
    }
    private void khoaForm(boolean khoa) {
        dcNgayKham.setEnabled(!khoa);

        txtTinhTrangRangMieng.setEditable(!khoa);
        txtChanDoan.setEditable(!khoa);
        txtPhuongPhapDieuTri.setEditable(!khoa);
        txtTienSuBenh.setEditable(!khoa);
        txtDiUng.setEditable(!khoa);
        txtBenhLyNen.setEditable(!khoa);
        txtNguoiLienHe.setEditable(!khoa);
        txtSoDTNLH.setEditable(!khoa);
        txtGhiChu.setEditable(!khoa);
    }
    private void datTrangThaiBanDau() {

        btnChonBN.setEnabled(true);

        // Chưa chọn bệnh nhân thì chưa được thêm
        btnThemBenhNhan.setEnabled(false);

        // Chỉ bật Lưu khi chọn hồ sơ cần sửa
        btnLuu.setEnabled(false);

        btnXoa.setEnabled(false);

        khoaForm(true);

        maHoSoDangChon = "";
        maBenhNhanDangChon = "";
        maNhanVienDangChon = "";
        maKeHoachDangChon = "";

        dangThemMoi = false;
    }


}
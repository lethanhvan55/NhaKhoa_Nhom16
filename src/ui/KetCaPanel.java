
package ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import dao.PhieuKetCa_DAO;
import model.PhieuKetCa;
import utils.GiaoDienStyle;
import utils.PhienDangNhap;

public class KetCaPanel extends JPanel implements ActionListener {

    // ================= MÀU SẮC =================
    private final Color XANH_DAM = GiaoDienStyle.MAU_NAVY;
    private final Color XANH = GiaoDienStyle.MAU_TEAL;
    private final Color NEN = GiaoDienStyle.MAU_NEN;
    private final Color CHU = GiaoDienStyle.MAU_CHU;
    private final Color VIEN = GiaoDienStyle.MAU_VIEN;

    // ================= THÔNG TIN CA =================
    private JLabel lblNhanVien;
    private JLabel lblNgayLamViec;
    private JLabel lblCaLamViec;
    private JLabel lblThoiGianKetCa;

    // ================= DOANH THU =================
    private JLabel lblTienMat;
    private JLabel lblChuyenKhoan;
    private JLabel lblTongDoanhThu;
    private JLabel lblChenhLech;

    // ================= DANH SÁCH HÓA ĐƠN =================
    private JTable tblHoaDon;
    private DefaultTableModel modelHoaDon;
    private JLabel lblSoLuongHoaDon;

    // ================= NHẬP LIỆU =================
    private JTextField txtTienMatThucTe;
    private JTextArea txtGhiChu;

    // ================= NÚT CHỨC NĂNG =================
    private JButton btnHuyBo;
    private JButton btnXacNhan;

    // ================= DAO VÀ DỮ LIỆU =================
    private final PhieuKetCa_DAO ketCaDAO = new PhieuKetCa_DAO();

    private PhieuKetCa phieuDangKetCa;

    private final NumberFormat dinhDangTien =
            NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    private final DateTimeFormatter dinhDangNgay =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final DateTimeFormatter dinhDangNgayGio =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // ================= CONSTRUCTOR =================
    public KetCaPanel() {

        setLayout(new BorderLayout());
        setBackground(NEN);

        add(taoTieuDe(), BorderLayout.NORTH);
        add(taoNoiDung(), BorderLayout.CENTER);

        btnXacNhan.addActionListener(this);
        btnHuyBo.addActionListener(this);

        taiThongTinKetCa();
    }

    // ================= TIÊU ĐỀ =================
    private JPanel taoTieuDe() {

        JPanel pnl = new JPanel(new BorderLayout());

        pnl.setBackground(XANH_DAM);
        pnl.setBorder(new EmptyBorder(18, 25, 18, 25));

        JLabel lblTieuDe = new JLabel("KẾT CA THU NGÂN");

        lblTieuDe.setFont(new Font("Arial", Font.BOLD, 25));
        lblTieuDe.setForeground(Color.WHITE);

        pnl.add(lblTieuDe, BorderLayout.WEST);

        return pnl;
    }

    // ================= NỘI DUNG CHÍNH =================
    private JPanel taoNoiDung() {

        JPanel pnl = new JPanel(new BorderLayout());

        pnl.setBackground(NEN);
        pnl.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel pnlChinh = new JPanel();

        pnlChinh.setLayout(
                new BoxLayout(pnlChinh, BoxLayout.Y_AXIS)
        );

        pnlChinh.setOpaque(false);

        // 1. Thông tin ca
        JPanel pnlThongTin = taoThongTinCa();

        pnlThongTin.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlChinh.add(pnlThongTin);
        pnlChinh.add(Box.createVerticalStrut(16));

        // 2. Danh sách hóa đơn
        JPanel pnlHoaDon = taoDanhSachHoaDon();

        pnlHoaDon.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlHoaDon.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 270)
        );

        pnlChinh.add(pnlHoaDon);
        pnlChinh.add(Box.createVerticalStrut(16));

        // 3. Tổng hợp doanh thu
        JPanel pnlDoanhThu = taoDoanhThu();

        pnlDoanhThu.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlChinh.add(pnlDoanhThu);
        pnlChinh.add(Box.createVerticalStrut(16));

        // 4. Tiền mặt thực tế và chênh lệch
        JPanel pnlKetCa = taoThongTinKetCa();

        pnlKetCa.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlChinh.add(pnlKetCa);
        pnlChinh.add(Box.createVerticalStrut(16));

        // 5. Ghi chú
        JPanel pnlGhiChu = taoGhiChu();

        pnlGhiChu.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlGhiChu.setPreferredSize(new Dimension(0, 130));
        pnlGhiChu.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 150)
        );

        pnlChinh.add(pnlGhiChu);
        pnlChinh.add(Box.createVerticalStrut(18));

        // 6. Nút chức năng
        JPanel pnlNut = taoNutChucNang();

        pnlNut.setAlignmentX(Component.LEFT_ALIGNMENT);

        pnlChinh.add(pnlNut);

        JScrollPane scroll = new JScrollPane(pnlChinh);

        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.getVerticalScrollBar().setUnitIncrement(16);

        pnl.add(scroll, BorderLayout.CENTER);

        return pnl;
    }

    // ================= THÔNG TIN CA =================
    private JPanel taoThongTinCa() {

        JPanel pnl = new JPanel(new GridLayout(1, 4, 12, 0));

        pnl.setOpaque(false);

        lblNhanVien = taoGiaTriThongTin();
        lblNgayLamViec = taoGiaTriThongTin();
        lblCaLamViec = taoGiaTriThongTin();
        lblThoiGianKetCa = taoGiaTriThongTin();

        pnl.add(taoTheThongTin("Nhân viên", lblNhanVien));
        pnl.add(taoTheThongTin("Ngày làm việc", lblNgayLamViec));
        pnl.add(taoTheThongTin("Ca làm việc", lblCaLamViec));
        pnl.add(taoTheThongTin("Thời gian kết ca", lblThoiGianKetCa));

        return pnl;
    }

    private JPanel taoTheThongTin(String tieuDe, JLabel giaTri) {

        JPanel pnl = new JPanel(new BorderLayout(0, 12));

        pnl.setBackground(Color.WHITE);

        pnl.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(VIEN, 1, true),
                new EmptyBorder(16, 14, 16, 14)
        ));

        JLabel lbl = new JLabel(tieuDe);

        lbl.setFont(new Font("Arial", Font.PLAIN, 14));
        lbl.setForeground(GiaoDienStyle.MAU_PHU);

        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(giaTri, BorderLayout.CENTER);

        return pnl;
    }

    private JLabel taoGiaTriThongTin() {

        JLabel lbl = new JLabel("—");

        lbl.setFont(new Font("Arial", Font.BOLD, 16));
        lbl.setForeground(CHU);

        return lbl;
    }

    // ================= DANH SÁCH HÓA ĐƠN =================
    private JPanel taoDanhSachHoaDon() {

        JPanel pnl = new JPanel(new BorderLayout());

        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new LineBorder(VIEN, 1, true));

        // Tiêu đề
        JPanel pnlTieuDe = new JPanel(new BorderLayout());

        pnlTieuDe.setBackground(new Color(204, 251, 241));
        pnlTieuDe.setBorder(
                new EmptyBorder(14, 16, 14, 16)
        );

        JLabel lblTieuDe = new JLabel(
                "DANH SÁCH HÓA ĐƠN TRONG CA"
        );

        lblTieuDe.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        lblTieuDe.setForeground(XANH_DAM);

        lblSoLuongHoaDon = new JLabel("0 hóa đơn");

        lblSoLuongHoaDon.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        lblSoLuongHoaDon.setForeground(
                GiaoDienStyle.MAU_PHU
        );

        pnlTieuDe.add(lblTieuDe, BorderLayout.WEST);
        pnlTieuDe.add(lblSoLuongHoaDon, BorderLayout.EAST);

        // Bảng dữ liệu
        String[] cot = {
                "Mã hóa đơn",
                "Ngày lập",
                "Hình thức thanh toán",
                "Trạng thái",
                "Tổng thanh toán"
        };

        modelHoaDon = new DefaultTableModel(cot, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        tblHoaDon = new JTable(modelHoaDon);

        tblHoaDon.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        tblHoaDon.setRowHeight(36);

        tblHoaDon.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tblHoaDon.setShowGrid(true);
        tblHoaDon.setGridColor(VIEN);

        tblHoaDon.setFillsViewportHeight(true);

        tblHoaDon.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        tblHoaDon.getTableHeader().setBackground(
                new Color(241, 245, 249)
        );

        tblHoaDon.getTableHeader().setForeground(CHU);

        tblHoaDon.getTableHeader().setReorderingAllowed(false);

        // Độ rộng cột
        tblHoaDon.getColumnModel()
                .getColumn(0).setPreferredWidth(100);

        tblHoaDon.getColumnModel()
                .getColumn(1).setPreferredWidth(150);

        tblHoaDon.getColumnModel()
                .getColumn(2).setPreferredWidth(180);

        tblHoaDon.getColumnModel()
                .getColumn(3).setPreferredWidth(130);

        tblHoaDon.getColumnModel()
                .getColumn(4).setPreferredWidth(150);

        JScrollPane scroll = new JScrollPane(tblHoaDon);

        scroll.setBorder(BorderFactory.createEmptyBorder());

        scroll.setPreferredSize(new Dimension(0, 180));

        pnl.add(pnlTieuDe, BorderLayout.NORTH);
        pnl.add(scroll, BorderLayout.CENTER);

        return pnl;
    }

    // ================= CẬP NHẬT BẢNG HÓA ĐƠN =================
    // Mỗi phần tử Object[] có thứ tự:
    // [Mã HD, Ngày lập, Hình thức thanh toán, Trạng thái, Tổng thanh toán]

    public void capNhatDanhSachHoaDon(
            List<Object[]> danhSach) {

        modelHoaDon.setRowCount(0);

        if (danhSach == null || danhSach.isEmpty()) {

            lblSoLuongHoaDon.setText("0 hóa đơn");

            return;
        }

        for (Object[] dong : danhSach) {

            modelHoaDon.addRow(dong);
        }

        lblSoLuongHoaDon.setText(
                danhSach.size() + " hóa đơn"
        );
    }

    // ================= TỔNG HỢP DOANH THU =================
    private JPanel taoDoanhThu() {

        JPanel pnl = new JPanel(new BorderLayout());

        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new LineBorder(VIEN, 1, true));

        JLabel lblTieuDe = new JLabel(
                "  TỔNG HỢP DOANH THU"
        );

        lblTieuDe.setFont(
                new Font("Arial", Font.BOLD, 19)
        );

        lblTieuDe.setForeground(XANH_DAM);
        lblTieuDe.setOpaque(true);
        lblTieuDe.setBackground(new Color(204, 251, 241));

        lblTieuDe.setBorder(
                new EmptyBorder(14, 10, 14, 10)
        );

        JPanel pnlDong = new JPanel(new GridLayout(3, 1));

        pnlDong.setBackground(Color.WHITE);

        lblTienMat = taoGiaTriTien();
        lblChuyenKhoan = taoGiaTriTien();
        lblTongDoanhThu = taoGiaTriTien();

        pnlDong.add(
                taoDongDoanhThu(
                        "Tổng tiền mặt",
                        lblTienMat,
                        false
                )
        );

        pnlDong.add(
                taoDongDoanhThu(
                        "Tổng chuyển khoản",
                        lblChuyenKhoan,
                        false
                )
        );

        pnlDong.add(
                taoDongDoanhThu(
                        "Tổng doanh thu",
                        lblTongDoanhThu,
                        true
                )
        );

        pnl.add(lblTieuDe, BorderLayout.NORTH);
        pnl.add(pnlDong, BorderLayout.CENTER);

        return pnl;
    }

    private JLabel taoGiaTriTien() {

        JLabel lbl = new JLabel("0 đ");

        lbl.setFont(
                new Font("Arial", Font.BOLD, 17)
        );

        lbl.setForeground(CHU);
        lbl.setHorizontalAlignment(SwingConstants.RIGHT);

        return lbl;
    }

    private JPanel taoDongDoanhThu(
            String ten,
            JLabel giaTri,
            boolean tong) {

        JPanel pnl = new JPanel(new BorderLayout());

        pnl.setBackground(
                tong ? new Color(240, 253, 250) : Color.WHITE
        );

        JLabel lblTen = new JLabel(ten);

        lblTen.setFont(new Font(
                "Arial",
                tong ? Font.BOLD : Font.PLAIN,
                16
        ));

        lblTen.setForeground(CHU);

        if (tong) {
            giaTri.setForeground(XANH);
        }

        pnl.add(lblTen, BorderLayout.WEST);
        pnl.add(giaTri, BorderLayout.EAST);

        pnl.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, VIEN),
                new EmptyBorder(15, 20, 15, 20)
        ));

        return pnl;
    }

    // ================= TIỀN MẶT THỰC TẾ =================
    private JPanel taoThongTinKetCa() {

        JPanel pnl = new JPanel(new GridLayout(2, 1));

        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new LineBorder(VIEN, 1, true));

        // Tiền mặt thực tế
        JPanel pnlTienMat = new JPanel(new BorderLayout(15, 0));

        pnlTienMat.setBackground(Color.WHITE);
        pnlTienMat.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel lblTenTienMat = new JLabel("Tiền mặt thực tế");
        lblTenTienMat.setFont(new Font("Arial", Font.PLAIN, 16));
        lblTenTienMat.setForeground(CHU);

        txtTienMatThucTe = new JTextField();
        txtTienMatThucTe.setFont(new Font("Arial", Font.PLAIN, 16));
        txtTienMatThucTe.setPreferredSize(new Dimension(180, 38));

        txtTienMatThucTe.setBorder(BorderFactory.createCompoundBorder(new LineBorder(VIEN, 1, true), new EmptyBorder(5, 10, 5, 10)));
        txtTienMatThucTe.getDocument().addDocumentListener(new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                capNhatChenhLech();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                capNhatChenhLech();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                capNhatChenhLech();
            }
        });

        pnlTienMat.add(lblTenTienMat, BorderLayout.WEST);

        pnlTienMat.add(txtTienMatThucTe, BorderLayout.EAST);

        // Chênh lệch
        JPanel pnlChenhLech = new JPanel(new BorderLayout());

        pnlChenhLech.setBackground(Color.WHITE);
        pnlChenhLech.setBorder(
                new EmptyBorder(15, 20, 15, 20)
        );

        JLabel lblTenChenhLech = new JLabel("Chênh lệch");
        lblTenChenhLech.setFont(new Font("Arial", Font.PLAIN, 16));
        lblTenChenhLech.setForeground(CHU);
        lblChenhLech = new JLabel("—");

        lblChenhLech.setFont(new Font("Arial", Font.BOLD, 17));

        lblChenhLech.setForeground(XANH);
        lblChenhLech.setHorizontalAlignment(SwingConstants.RIGHT);

        pnlChenhLech.add(lblTenChenhLech, BorderLayout.WEST);

        pnlChenhLech.add(lblChenhLech, BorderLayout.EAST);
        pnl.add(pnlTienMat);
        pnl.add(pnlChenhLech);
        return pnl;
    }

    // ================= GHI CHÚ =================
    private JPanel taoGhiChu() {

        JPanel pnl = new JPanel(new BorderLayout(0, 8));

        pnl.setBackground(Color.WHITE);

        pnl.setBorder(new CompoundBorder(new LineBorder(VIEN, 1, true), new EmptyBorder(14, 18, 14, 18)));

        JLabel lbl = new JLabel("Ghi chú kết ca");
        lbl.setFont(new Font("Arial", Font.BOLD, 16));

        lbl.setForeground(CHU);
        txtGhiChu = new JTextArea(3, 20);
        txtGhiChu.setFont(new Font("Arial", Font.PLAIN, 14));
        txtGhiChu.setLineWrap(true);
        txtGhiChu.setWrapStyleWord(true);

        txtGhiChu.setBorder(
                new EmptyBorder(8, 8, 8, 8)
        );

        JScrollPane scroll = new JScrollPane(txtGhiChu);

        scroll.setBorder(
                new LineBorder(VIEN, 1, true)
        );

        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(scroll, BorderLayout.CENTER);

        return pnl;
    }
    // ================= CẬP NHẬT CHÊNH LỆCH =================
    // ================= CẬP NHẬT CHÊNH LỆCH =================
    private void capNhatChenhLech() {

        if (phieuDangKetCa == null) {
            lblChenhLech.setText("—");
            lblChenhLech.setForeground(XANH);
            return;
        }

        String tienNhap = txtTienMatThucTe.getText().trim();

        if (tienNhap.isEmpty()) {
            lblChenhLech.setText("Chưa xác định");
            lblChenhLech.setForeground(XANH);
            return;
        }

        try {
            String soTien = tienNhap.replaceAll("[^0-9]", "");

            if (soTien.isEmpty()) {
                lblChenhLech.setText("Không hợp lệ");
                lblChenhLech.setForeground(GiaoDienStyle.MAU_DO);
                return;
            }

            double tienMatThucTe = Double.parseDouble(soTien);
            double chenhLech = tienMatThucTe - phieuDangKetCa.getTongTienMat();

            lblChenhLech.setText(dinhDangTien.format(chenhLech) + " đ");

            if (chenhLech < 0) {
                lblChenhLech.setForeground(GiaoDienStyle.MAU_DO);
            } else {
                lblChenhLech.setForeground(XANH);
            }

        } catch (NumberFormatException e) {
            lblChenhLech.setText("Không hợp lệ");
            lblChenhLech.setForeground(GiaoDienStyle.MAU_DO);
        }
    }

    // ================= NÚT CHỨC NĂNG =================
    private JPanel taoNutChucNang() {

        JPanel pnl = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );

        pnl.setOpaque(false);

        btnHuyBo = new JButton("Hủy bỏ");
        btnXacNhan = new JButton("Xác nhận kết ca");

        dinhDangNut(
                btnHuyBo,
                new Color(226, 232, 240),
                CHU
        );

        dinhDangNut(btnXacNhan, XANH, Color.WHITE);
        pnl.add(btnHuyBo);
        pnl.add(btnXacNhan);

        return pnl;
    }

    private void dinhDangNut(JButton btn, Color nen, Color chu) {

        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setForeground(chu);
        btn.setBackground(nen);
        btn.setFocusPainted(false);

        btn.setBorder(new EmptyBorder(12, 25, 12, 25));

        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.setOpaque(true);
    }

    // ================= TẢI THÔNG TIN KẾT CA =================

    private void taiThongTinKetCa() {

        String maNV = PhienDangNhap.getMaNV();

        // Xóa dữ liệu hóa đơn cũ
        modelHoaDon.setRowCount(0);
        lblSoLuongHoaDon.setText("0 hóa đơn");

        if (maNV == null || maNV.trim().isEmpty()) {

            lblNhanVien.setText("—");
            lblNgayLamViec.setText("—");
            lblCaLamViec.setText("—");
            lblThoiGianKetCa.setText("—");

            lblTienMat.setText("0 đ");
            lblChuyenKhoan.setText("0 đ");
            lblTongDoanhThu.setText("0 đ");
            lblChenhLech.setText("0 đ");

            txtTienMatThucTe.setText("");
            txtGhiChu.setText("");

            phieuDangKetCa = null;
            btnXacNhan.setEnabled(false);

            return;
        }

        // Lấy ngày làm việc hiện tại
        LocalDate ngay = LocalDate.now();

        // Lấy thông tin ca cần kết
        phieuDangKetCa = ketCaDAO.layThongTinKetCa(maNV, ngay);

        lblNhanVien.setText("Mã nhân viên: " + maNV);
        lblNgayLamViec.setText(ngay.format(dinhDangNgay));

        if (phieuDangKetCa == null) {

            lblCaLamViec.setText("Không có ca đủ điều kiện kết ca");
            lblThoiGianKetCa.setText("--");

            lblTienMat.setText("0 đ");
            lblChuyenKhoan.setText("0 đ");
            lblTongDoanhThu.setText("0 đ");
            lblChenhLech.setText("0 đ");

            txtTienMatThucTe.setText("");
            txtGhiChu.setText("");

            btnXacNhan.setEnabled(false);

            return;
        }

        // Lấy danh sách hóa đơn trong ca
        List<Object[]> danhSachHoaDon = ketCaDAO.layDanhSachHoaDonTrongCa(maNV, ngay, phieuDangKetCa.getCaLamViec());
        capNhatDanhSachHoaDon(danhSachHoaDon);

        // Hiển thị thông tin ca
        lblCaLamViec.setText(phieuDangKetCa.getCaLamViec());
        lblThoiGianKetCa.setText("Chờ xác nhận");

        // Hiển thị doanh thu
        lblTienMat.setText(dinhDangTien.format(phieuDangKetCa.getTongTienMat()) + " đ");
        lblChuyenKhoan.setText(dinhDangTien.format(phieuDangKetCa.getTongChuyenKhoan()) + " đ");
        lblTongDoanhThu.setText(dinhDangTien.format(phieuDangKetCa.getTongDoanhThu()) + " đ");

        txtTienMatThucTe.setText("");
        txtGhiChu.setText("");
        capNhatChenhLech();

        btnXacNhan.setEnabled(true);
    }


    // ================= XỬ LÝ XÁC NHẬN KẾT CA =================
    private void xuLyXacNhanKetCa() {
        if (phieuDangKetCa == null) {
            JOptionPane.showMessageDialog(this, "Không có ca nào đủ điều kiện kết ca!", "Thông báo", JOptionPane.WARNING_MESSAGE);

            return;
        }
        String tienNhap = txtTienMatThucTe.getText().trim();

        if (tienNhap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số tiền mặt thực tế!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            txtTienMatThucTe.requestFocus();

            return;
        }

        double tienMatThucTe;

        try {

            String soTien = tienNhap.replaceAll("[^0-9]", "");

            if (soTien.isEmpty()) {
                throw new NumberFormatException();
            }

            tienMatThucTe = Double.parseDouble(soTien);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số tiền mặt thực tế không hợp lệ!", "Thông báo", JOptionPane.WARNING_MESSAGE);

            return;
        }

        int luaChon = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn kết ca " + phieuDangKetCa.getCaLamViec() + " không?", "Xác nhận kết ca", JOptionPane.YES_NO_OPTION);

        if (luaChon != JOptionPane.YES_OPTION) {
            return;
        }

        phieuDangKetCa.setTienMatThucTe(tienMatThucTe);
        phieuDangKetCa.setChenhLech(tienMatThucTe - phieuDangKetCa.getTongTienMat());
        phieuDangKetCa.setGhiChu(txtGhiChu.getText().trim());
        boolean ketQua = ketCaDAO.themPhieuKetCa(phieuDangKetCa);

        if (ketQua) {

            JOptionPane.showMessageDialog(
                    this,
                    "Kết ca thành công!\n"
                            + "Ca: "
                            + phieuDangKetCa.getCaLamViec()
                            + "\nTiền mặt thực tế: "
                            + dinhDangTien.format(tienMatThucTe)
                            + " đ\nChênh lệch: "
                            + dinhDangTien.format(
                            phieuDangKetCa.getChenhLech()
                    ) + " đ",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );
            // Lấy phiếu kết ca vừa lưu
            PhieuKetCa phieuDaLuu = ketCaDAO.layPhieuKetCaTheoMa(phieuDangKetCa.getMaPhieuKetCa());

            // Xem trước và in phiếu
            if (phieuDaLuu != null) {

                PhieuKetCaInPanel.previewPhieuKetCa(phieuDaLuu);

            } else {

                JOptionPane.showMessageDialog(this, "Đã lưu phiếu kết ca nhưng không lấy được dữ liệu để in!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            }

            taiThongTinKetCa();

        } else {

            JOptionPane.showMessageDialog(this, "Kết ca thất bại! Có thể ca này đã được kết ca trước đó.", "Thông báo", JOptionPane.ERROR_MESSAGE);

            taiThongTinKetCa();
        }
    }

    // ================= XỬ LÝ SỰ KIỆN =================
    @Override
    public void actionPerformed(ActionEvent e) {

        Object o = e.getSource();

        if (o.equals(btnXacNhan)) {

            xuLyXacNhanKetCa();

        } else if (o.equals(btnHuyBo)) {
            txtTienMatThucTe.setText("");
            txtGhiChu.setText("");
            capNhatChenhLech();
            taiThongTinKetCa();
        }
    }
    public void refreshData() {
        taiThongTinKetCa();
    }
}

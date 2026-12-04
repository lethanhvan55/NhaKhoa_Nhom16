
package ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

import dao.PhieuKetCa_DAO;
import model.PhieuKetCa;
import utils.GiaoDienStyle;
import utils.PhienDangNhap;

public class KetCaPanel extends JPanel implements ActionListener {

    // ================= MÀU SẮC DÙNG CHUNG =================
    private final Color XANH_DAM = GiaoDienStyle.MAU_NAVY;
    private final Color XANH = GiaoDienStyle.MAU_TEAL;
    private final Color NEN = GiaoDienStyle.MAU_NEN;
    private final Color CHU = GiaoDienStyle.MAU_CHU;
    private final Color VIEN = GiaoDienStyle.MAU_VIEN;

    private JLabel lblNhanVien;
    private JLabel lblNgayLamViec;
    private JLabel lblCaLamViec;
    private JLabel lblThoiGianKetCa;

    private JLabel lblTienMat;
    private JLabel lblChuyenKhoan;
    private JLabel lblTongDoanhThu;
    private JLabel lblChenhLech;

    private JTextField txtTienMatThucTe;
    private JTextArea txtGhiChu;

    private JButton btnHuyBo;
    private JButton btnXacNhan;
    private final PhieuKetCa_DAO ketCaDAO = new PhieuKetCa_DAO();

    private PhieuKetCa phieuDangKetCa;
    private final NumberFormat dinhDangTien = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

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

    // ================= NỘI DUNG =================
    private JPanel taoNoiDung() {
        JPanel pnl = new JPanel(new BorderLayout(0, 18));
        pnl.setBackground(NEN);
        pnl.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel pnlThongTin = taoThongTinCa();
        JPanel pnlDoanhThu = taoDoanhThu();
        JPanel pnlKetCa = taoThongTinKetCa();

        JPanel pnlTren = new JPanel(new BorderLayout(0, 18));
        pnlTren.setOpaque(false);
        pnlTren.add(pnlThongTin, BorderLayout.NORTH);
        pnlTren.add(pnlDoanhThu, BorderLayout.CENTER);

        JPanel pnlGiua = new JPanel(new BorderLayout(0, 18));
        pnlGiua.setOpaque(false);
        pnlGiua.add(pnlKetCa, BorderLayout.CENTER);
        pnlGiua.add(taoGhiChu(), BorderLayout.SOUTH);

        JPanel pnlChinh = new JPanel(new BorderLayout(0, 18));
        pnlChinh.setOpaque(false);
        pnlChinh.add(pnlTren, BorderLayout.NORTH);
        pnlChinh.add(pnlGiua, BorderLayout.CENTER);
        pnlChinh.add(taoNutChucNang(), BorderLayout.SOUTH);

        pnl.add(pnlChinh, BorderLayout.CENTER);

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

    // ================= DOANH THU =================
    private JPanel taoDoanhThu() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new LineBorder(VIEN, 1, true));

        JLabel lblTieuDe = new JLabel("  TỔNG HỢP DOANH THU");
        lblTieuDe.setFont(new Font("Arial", Font.BOLD, 19));
        lblTieuDe.setForeground(XANH_DAM);
        lblTieuDe.setOpaque(true);
        lblTieuDe.setBackground(new Color(204, 251, 241));
        lblTieuDe.setBorder(new EmptyBorder(14, 10, 14, 10));

        JPanel pnlDong = new JPanel(new GridLayout(3, 1));
        pnlDong.setBackground(Color.WHITE);

        lblTienMat = taoGiaTriTien();
        lblChuyenKhoan = taoGiaTriTien();
        lblTongDoanhThu = taoGiaTriTien();

        pnlDong.add(taoDongDoanhThu("Tổng tiền mặt", lblTienMat, false));
        pnlDong.add(taoDongDoanhThu("Tổng chuyển khoản", lblChuyenKhoan, false));
        pnlDong.add(taoDongDoanhThu("Tổng doanh thu", lblTongDoanhThu, true));

        pnl.add(lblTieuDe, BorderLayout.NORTH);
        pnl.add(pnlDong, BorderLayout.CENTER);

        return pnl;
    }

    private JLabel taoGiaTriTien() {
        JLabel lbl = new JLabel("—");
        lbl.setFont(new Font("Arial", Font.BOLD, 17));
        lbl.setForeground(CHU);
        lbl.setHorizontalAlignment(SwingConstants.RIGHT);
        return lbl;
    }

    private JPanel taoDongDoanhThu(String ten, JLabel giaTri, boolean tong) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(tong ? new Color(240, 253, 250) : Color.WHITE);

        JLabel lblTen = new JLabel(ten);
        lblTen.setFont(new Font("Arial",
                tong ? Font.BOLD : Font.PLAIN, 16));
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

    // ================= TIỀN THỰC TẾ =================
    private JPanel taoThongTinKetCa() {
        JPanel pnl = new JPanel(new GridLayout(2, 1, 0, 0));
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(new LineBorder(VIEN, 1, true));

        JPanel pnlTienMat = new JPanel(new BorderLayout(15, 0));
        pnlTienMat.setBackground(Color.WHITE);
        pnlTienMat.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel lblTenTienMat = new JLabel("Tiền mặt thực tế");
        lblTenTienMat.setFont(new Font("Arial", Font.PLAIN, 16));
        lblTenTienMat.setForeground(CHU);

        txtTienMatThucTe = new JTextField();
        txtTienMatThucTe.setFont(new Font("Arial", Font.PLAIN, 16));
        txtTienMatThucTe.setPreferredSize(new Dimension(180, 38));
        txtTienMatThucTe.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(VIEN, 1, true),
                new EmptyBorder(5, 10, 5, 10)
        ));

        pnlTienMat.add(lblTenTienMat, BorderLayout.WEST);
        pnlTienMat.add(txtTienMatThucTe, BorderLayout.EAST);

        JPanel pnlChenhLech = new JPanel(new BorderLayout());
        pnlChenhLech.setBackground(Color.WHITE);
        pnlChenhLech.setBorder(new EmptyBorder(15, 20, 15, 20));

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
        pnl.setBorder(new CompoundBorder(
                new LineBorder(VIEN, 1, true),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JLabel lbl = new JLabel("Ghi chú kết ca");
        lbl.setFont(new Font("Arial", Font.BOLD, 16));
        lbl.setForeground(CHU);

        txtGhiChu = new JTextArea(3, 20);
        txtGhiChu.setFont(new Font("Arial", Font.PLAIN, 14));
        txtGhiChu.setLineWrap(true);
        txtGhiChu.setWrapStyleWord(true);
        txtGhiChu.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(txtGhiChu);
        scroll.setBorder(new LineBorder(VIEN, 1, true));

        pnl.add(lbl, BorderLayout.NORTH);
        pnl.add(scroll, BorderLayout.CENTER);

        return pnl;
    }

    // ================= NÚT CHỨC NĂNG =================
    private JPanel taoNutChucNang() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        pnl.setOpaque(false);

        btnHuyBo = new JButton("Hủy bỏ");
        btnXacNhan = new JButton("Xác nhận kết ca");

        dinhDangNut(btnHuyBo, new Color(226, 232, 240), CHU);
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
    private void taiThongTinKetCa() {

        String maNV = PhienDangNhap.getMaNV();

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

            JOptionPane.showMessageDialog(this, "Không xác định được nhân viên đang đăng nhập!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate ngay = LocalDate.now();
        phieuDangKetCa = ketCaDAO.layThongTinKetCa(maNV, ngay);

        lblNhanVien.setText("Mã nhân viên: " + maNV);
        lblNgayLamViec.setText(ngay.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        if (phieuDangKetCa == null) {

            lblCaLamViec.setText("Không có ca đủ điều kiện kết ca");
            lblThoiGianKetCa.setText("--");

            lblTienMat.setText("0 đ");
            lblChuyenKhoan.setText("0 đ");
            lblTongDoanhThu.setText("0 đ");
            lblChenhLech.setText("0 đ");

            btnXacNhan.setEnabled(false);

            return;
        }
        lblCaLamViec.setText(phieuDangKetCa.getCaLamViec());
        lblThoiGianKetCa.setText("Chờ xác nhận");
        lblTienMat.setText(dinhDangTien.format(phieuDangKetCa.getTongTienMat()) + " đ");
        lblChuyenKhoan.setText(dinhDangTien.format(phieuDangKetCa.getTongChuyenKhoan()) + " đ");
        lblTongDoanhThu.setText(dinhDangTien.format(phieuDangKetCa.getTongDoanhThu()) + " đ");
        lblChenhLech.setText("Chưa xác định");
        txtTienMatThucTe.setText("");
        txtGhiChu.setText("");
        btnXacNhan.setEnabled(true);
    }

    private void xuLyXacNhanKetCa() {

        if (phieuDangKetCa == null) {
            JOptionPane.showMessageDialog(this,
                    "Không có ca nào đủ điều kiện kết ca!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String tienNhap = txtTienMatThucTe.getText().trim();

        if (tienNhap.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập số tiền mặt thực tế!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            txtTienMatThucTe.requestFocus();
            return;
        }

        double tienMatThucTe;

        try {
            // Cho phép nhập tiền theo dạng 1.500.000
            String soTien = tienNhap.replaceAll("[^0-9]", "");

            if (soTien.isEmpty()) {
                throw new NumberFormatException();
            }

            tienMatThucTe = Double.parseDouble(soTien);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Số tiền mặt thực tế không hợp lệ!",
                    "Thông báo",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int luaChon = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn kết ca "
                        + phieuDangKetCa.getCaLamViec() + " không?",
                "Xác nhận kết ca",
                JOptionPane.YES_NO_OPTION
        );

        if (luaChon != JOptionPane.YES_OPTION) {
            return;
        }

        phieuDangKetCa.setTienMatThucTe(tienMatThucTe);
        phieuDangKetCa.setChenhLech(
                tienMatThucTe - phieuDangKetCa.getTongTienMat()
        );
        phieuDangKetCa.setGhiChu(txtGhiChu.getText().trim());

        boolean ketQua = ketCaDAO.themPhieuKetCa(phieuDangKetCa);

        if (ketQua) {

            JOptionPane.showMessageDialog(
                    this,
                    "Kết ca thành công!\n"
                            + "Ca: " + phieuDangKetCa.getCaLamViec() + "\n"
                            + "Tiền mặt thực tế: "
                            + dinhDangTien.format(tienMatThucTe) + " đ\n"
                            + "Chênh lệch: "
                            + dinhDangTien.format(
                            phieuDangKetCa.getChenhLech()
                    ) + " đ",
                    "Thông báo",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Lấy lại phiếu kết ca vừa lưu từ SQL
            PhieuKetCa phieuDaLuu
                    = ketCaDAO.layPhieuKetCaTheoMa(
                    phieuDangKetCa.getMaPhieuKetCa()
            );

            // Mở cửa sổ xem trước phiếu kết ca
            if (phieuDaLuu != null) {

                PhieuKetCaInPanel.previewPhieuKetCa(phieuDaLuu);

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Đã lưu phiếu kết ca nhưng không lấy được dữ liệu để in!",
                        "Thông báo",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            // Tải lại thông tin sau khi kết ca
            taiThongTinKetCa();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Kết ca thất bại! Có thể ca này đã được kết ca trước đó.",
                    "Thông báo",
                    JOptionPane.ERROR_MESSAGE
            );

            taiThongTinKetCa();
        }
    }


    // ================= CHẠY THỬ GIAO DIỆN =================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Kết ca thu ngân");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1100, 750);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new KetCaPanel());
            frame.setVisible(true);
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object o = e.getSource();
        if (o.equals(btnXacNhan)) {
            xuLyXacNhanKetCa();
        } else if (o.equals(btnHuyBo)) {
            txtTienMatThucTe.setText("");
            txtGhiChu.setText("");
            taiThongTinKetCa();
        }
    }
}

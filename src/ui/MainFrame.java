package ui;

import utils.PhienDangNhap;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame {

    private Color mauMenu = new Color(35, 70, 110);

    private JPanel pnlNoiDung;
    private CardLayout clNoiDung;

    private LeftMenuPanel pnlMenu;

    private JLabel lblTenNguoiDung;
    private JLabel lblVaiTro;

    private TiepNhanLichHenPanel pnlTiepNhanLichHen;
    private CheckInPanel pnlCheckIn;
    private HoSoBenhNhanPanel pnlHoSoBenhNhan;
    private TaoHoaDonPanel pnlTaoHoaDon;
    private HomePanel pnlTrangChu;
    private PhanCongNhanVienPanel pnlPhanCongNhanVien;
    private XemLichLamViecPanel pnlXemLichLamViec;
    private KetCaPanel pnlKetCa;
    private TaiKhoanPanel pnlTaiKhoan;

    private String maNVHienTai;

    public MainFrame() {
        this(null);
    }

    public MainFrame(String maNV) {
        this.maNVHienTai = maNV;

        if (maNV != null && !maNV.trim().isEmpty()) {
            PhienDangNhap.setMaNV(maNV);
        }

        khoiTaoCuaSo();
        taoMenu();
        taoNoiDung();
    }

    private void khoiTaoCuaSo() {
        setTitle("Phần mềm quản lý nha khoa");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
    }

    private void taoMenu() {
        pnlMenu = new LeftMenuPanel(this);
        add(pnlMenu, BorderLayout.WEST);
    }

    private void taoNoiDung() {
        clNoiDung = new CardLayout();
        pnlNoiDung = new JPanel(clNoiDung);

        pnlNoiDung.setBorder(new EmptyBorder(10, 10, 10, 10));
        pnlNoiDung.setBackground(Color.WHITE);

        pnlTrangChu = new HomePanel();
        pnlNoiDung.add(pnlTrangChu, "Trang chủ");

        pnlHoSoBenhNhan = new HoSoBenhNhanPanel(maNVHienTai);
        pnlNoiDung.add(pnlHoSoBenhNhan, "Hồ sơ bệnh nhân");

        pnlTaoHoaDon = new TaoHoaDonPanel();
        pnlNoiDung.add(pnlTaoHoaDon, "Tạo hóa đơn");

        pnlTiepNhanLichHen = new TiepNhanLichHenPanel(this);
        pnlNoiDung.add(pnlTiepNhanLichHen, "Tiếp nhận lịch hẹn");

        pnlCheckIn = new CheckInPanel(this);
        pnlNoiDung.add(pnlCheckIn, "Check In");

        pnlPhanCongNhanVien = new PhanCongNhanVienPanel();
        pnlNoiDung.add(pnlPhanCongNhanVien, "Phân công nhân viên");

        pnlXemLichLamViec = new XemLichLamViecPanel();
        pnlNoiDung.add(pnlXemLichLamViec, "Xem lịch làm việc");

        pnlKetCa = new KetCaPanel();
        pnlNoiDung.add(pnlKetCa, "Kết ca");

        pnlNoiDung.add(new KeHoachDieuTriPanel(), "Kế hoạch điều trị");
        pnlNoiDung.add(new DichVuPanel(), "Dịch vụ");
        pnlNoiDung.add(new PhongDieuTriPanel(), "Phòng điều trị");
        pnlNoiDung.add(new VatTuPanel(), "Vật tư");
        pnlNoiDung.add(new NhanVienPanel(), "Nhân viên");
        pnlTaiKhoan = new TaiKhoanPanel();
        pnlNoiDung.add(pnlTaiKhoan, "Tài khoản");
        pnlNoiDung.add(new TraCuuHoaDonPanel(), "Tra cứu hóa đơn");
        pnlNoiDung.add(new KhuyenMaiPanel(), "Khuyến mãi");
        pnlNoiDung.add(new HoTroPanel(), "Hỗ trợ");
        pnlNoiDung.add(new ThongKeDoanhThuPanel(), "Thống kê doanh thu");
        pnlNoiDung.add(new ThongKeDichVuPanel(), "Thống kê dịch vụ");
        pnlNoiDung.add(new ThongKeKhachHangPanel(), "Thống kê khách hàng");
        pnlNoiDung.add(new TimKiemBenhNhanPanel(), "Tìm kiếm bệnh nhân");
        pnlNoiDung.add(new TimKiemNhanVienPanel(), "Tìm kiếm nhân viên");
        pnlNoiDung.add(new TimKiemPhongDieuTriPanel(), "Tìm kiếm phòng điều trị");
        pnlNoiDung.add(new TimKiemDichVuPanel(), "Tìm kiếm dịch vụ");
        pnlNoiDung.add(new TimKiemVatTuPanel(), "Tìm kiếm vật tư");

        add(pnlNoiDung, BorderLayout.CENTER);

        hienThiManHinh("Trang chủ");
    }

    public void capNhatThongTinNguoiDung(String tenNguoiDung, String vaiTro) {
        if (pnlMenu != null) {
            pnlMenu.capNhatThongTinNguoiDung(tenNguoiDung, vaiTro);
        }
        if (pnlTaiKhoan != null) {
            pnlTaiKhoan.apDungPhanQuyen(vaiTro);
        }
    }

    private JPanel taoManHinhTam(String tenManHinh) {
        JPanel pnlTam = new JPanel();
        pnlTam.setLayout(new BorderLayout());
        pnlTam.setBackground(new Color(245, 247, 250));
        pnlTam.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel lblTenManHinh = new JLabel(tenManHinh);
        lblTenManHinh.setFont(new Font("Arial", Font.BOLD, 24));
        lblTenManHinh.setForeground(mauMenu);

        pnlTam.add(lblTenManHinh, BorderLayout.NORTH);
        return pnlTam;
    }

    public void hienThiManHinh(String tenManHinh) {
        clNoiDung.show(pnlNoiDung, tenManHinh);

        if ("Tiếp nhận lịch hẹn".equals(tenManHinh)) {
            if (pnlTiepNhanLichHen != null) {
                pnlTiepNhanLichHen.refreshData();
            }
        } else if ("Check In".equals(tenManHinh)) {
            if (pnlCheckIn != null) {
                pnlCheckIn.refreshData();
            }
        } else if ("Tạo hóa đơn".equals(tenManHinh)) {
            if (pnlTaoHoaDon != null) {
                pnlTaoHoaDon.refreshData();
            }
        } else if ("Trang chủ".equals(tenManHinh)) {
            if (pnlTrangChu != null) {
                pnlTrangChu.refreshData();
            }
        } else if ("Phân công nhân viên".equals(tenManHinh)) {
            if (pnlPhanCongNhanVien != null) {
                pnlPhanCongNhanVien.refreshData();
            }
        } else if ("Xem lịch làm việc".equals(tenManHinh)) {
            if (pnlXemLichLamViec != null) {
                pnlXemLichLamViec.loadDuLieu();
            }
        } else if ("Kết ca".equals(tenManHinh)) {
            if (pnlKetCa != null) {
                pnlKetCa.refreshData();
            }
        }
    }

    public void moHoSoBenhNhan(String maBenhNhan) {
        if (maBenhNhan == null || maBenhNhan.trim().isEmpty()) {
            return;
        }
        pnlHoSoBenhNhan.nhanMaBenhNhanTuCheckIn(maBenhNhan);
        hienThiManHinh("Hồ sơ bệnh nhân");
    }

    public void dangXuat() {
        PhienDangNhap.clear();
        dispose();
        new DangNhapPanel().setVisible(true);
    }
}
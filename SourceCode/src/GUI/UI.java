
package GUI;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import Controller.DangNhapController;
import Entity.TaiKhoan;
import Entity.NhanVien;
import Entity.VaiTro;
import Util.PhienDangNhap;

public class UI extends JFrame {

    // ================= MÀU SẮC =================

    private final Color NEN_MENU = new Color(238, 240, 243);
    private final Color NEN_CHINH = new Color(247, 248, 250);
    private final Color VANG = new Color(255, 226, 122);
    private final Color HOVER = new Color(255, 235, 170);
    private final Color CHU = new Color(45, 45, 45);

    // ================= THÀNH PHẦN GIAO DIỆN =================

    private JPanel sidebar;
    private JPanel header;
    private JPanel contentPanel;
    private JPanel menuPanel;
    private JPanel bottomPanel;
    private JPanel mainContent;

    private JLabel placeholder;
    private JLabel logo;

    private JButton menuDangChon;

    private boolean thuGon = false;

    // Mỗi màn hình chỉ được tạo khi người dùng chọn menu lần đầu.
    private final Set<String> cacTrangDaTao = new HashSet<>();

    // ================= KHỞI TẠO =================

    public UI() {

        setTitle("UltraMart - Hệ thống quản lý siêu thị điện máy");

        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(NEN_CHINH);

        taoSidebar();
        taoKhuVucChinh();

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setResizable(true);
    }

    // ================= ĐỌC ẢNH =================

    private ImageIcon docAnh(String tenAnh) {

        if (tenAnh == null || tenAnh.isEmpty()) {
            return null;
        }

        File file = new File("images", tenAnh);

        if (file.exists() && file.isFile()) {
            return new ImageIcon(file.getAbsolutePath());
        }

        File anhTrongSourceCode = new File("SourceCode/images", tenAnh);
        if (anhTrongSourceCode.isFile()) {
            return new ImageIcon(anhTrongSourceCode.getAbsolutePath());
        }

        URL url = getClass().getResource("/images/" + tenAnh);
        if (url == null) {
            url = getClass().getResource("/" + tenAnh);
        }

        if (url != null) {
            return new ImageIcon(url);
        }

        System.out.println("Không tìm thấy ảnh: " + tenAnh);

        return null;
    }

    // ================= THAY ĐỔI KÍCH THƯỚC ẢNH =================

    private ImageIcon doiKichThuocAnh(
            String tenAnh,
            int rongToiDa,
            int caoToiDa) {

        ImageIcon icon = docAnh(tenAnh);

        if (icon == null) {
            return null;
        }

        int rongGoc = icon.getIconWidth();
        int caoGoc = icon.getIconHeight();

        if (rongGoc <= 0 || caoGoc <= 0) {
            return null;
        }

        double tyLe = Math.min(
                (double) rongToiDa / rongGoc,
                (double) caoToiDa / caoGoc
        );

        int rongMoi = Math.max(1, (int) (rongGoc * tyLe));
        int caoMoi = Math.max(1, (int) (caoGoc * tyLe));

        Image image = icon.getImage().getScaledInstance(
                rongMoi,
                caoMoi,
                Image.SCALE_SMOOTH
        );

        return new ImageIcon(image);
    }

    // ================= SIDEBAR =================

    private void taoSidebar() {

        sidebar = new JPanel(new BorderLayout());

        sidebar.setPreferredSize(new Dimension(153, 0));
        sidebar.setMinimumSize(new Dimension(65, 0));
        sidebar.setBackground(NEN_MENU);

        // ---------- Logo ----------

        header = new JPanel(new BorderLayout());

        header.setPreferredSize(new Dimension(153, 105));
        header.setBackground(NEN_MENU);

        ImageIcon logoIcon = doiKichThuocAnh("logo.png", 120, 95);

        if (logoIcon != null) {

            logo = new JLabel(logoIcon);

        } else {

            logo = new JLabel(
                    "<html><center>"
                    + "<font color='#FF8C00' size='6'><b>U</b></font>"
                    + "<br><b>Ultramart</b>"
                    + "</center></html>",
                    SwingConstants.CENTER
            );
        }

        logo.setHorizontalAlignment(SwingConstants.CENTER);
        header.add(logo, BorderLayout.CENTER);

        // ---------- Nút thu gọn ----------

        JButton btnThuGon = new JButton();

        ImageIcon menuIcon = doiKichThuocAnh("menu.png", 20, 20);

        if (menuIcon != null) {
            btnThuGon.setIcon(menuIcon);
        } else {
            btnThuGon.setText("☰");
        }

        btnThuGon.setFont(new Font("Arial", Font.PLAIN, 19));
        btnThuGon.setForeground(CHU);
        btnThuGon.setBorderPainted(false);
        btnThuGon.setContentAreaFilled(false);
        btnThuGon.setFocusPainted(false);
        btnThuGon.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnThuGon.setPreferredSize(new Dimension(35, 40));

        header.add(btnThuGon, BorderLayout.EAST);

        // ---------- Danh sách menu ----------

        menuPanel = new JPanel();

        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(NEN_MENU);

        taoMenu("⌂", "trangchu.png", "Trang chủ");
        taoMenu("▦", "sanpham.png", "Sản phẩm");
        taoMenu("▤", "hoadon.png", "Hóa đơn");
        taoMenu("♙", "nhanvien.png", "Nhân viên");
        taoMenu("◷", "calam.png", "Ca làm");
        taoMenu("◔", "thongke.png", "Báo cáo");
        taoMenu("%", "voucher.png", "Ưu đãi");
        taoMenu("♟", "khachhang.png", "Khách hàng");
        taoMenu("↔", "doitra.png", "Đổi Trả");

        chonMenu((JButton) menuPanel.getComponent(0));

        // ---------- Menu phía dưới ----------

        bottomPanel = new JPanel();

        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(NEN_MENU);
        bottomPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JButton btnHuongDan = taoNutMenu(
                "ⓘ", "huongdan.png", "Hướng dẫn");

        JButton btnDoiMatKhau = taoNutMenu(
                "⚿", "doimk.png", "Đổi mật khẩu");

        JButton btnDangXuat = taoNutMenu(
                "⇥", "dangxuat.png", "Đăng xuất");

        bottomPanel.add(btnHuongDan);
        bottomPanel.add(btnDoiMatKhau);
        bottomPanel.add(btnDangXuat);

        // ---------- Hướng dẫn ----------

        btnHuongDan.addActionListener(e -> {

            JOptionPane.showMessageDialog(
                    this,
                    "Chọn chức năng trên thanh menu để sử dụng hệ thống UltraMart.",
                    "Hướng dẫn",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        // ---------- Đổi mật khẩu ----------

        btnDoiMatKhau.addActionListener(e -> xuLyDoiMatKhau());

        // ---------- Đăng xuất ----------

        btnDangXuat.addActionListener(e -> {

            int luaChon = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn có chắc chắn muốn đăng xuất?",
                    "Xác nhận đăng xuất",
                    JOptionPane.YES_NO_OPTION
            );

            if (luaChon == JOptionPane.YES_OPTION) {

                new DangNhapController().dangXuat();

                dispose();

                new DangNhapGUI().setVisible(true);
            }
        });

        sidebar.add(header, BorderLayout.NORTH);
        sidebar.add(menuPanel, BorderLayout.CENTER);
        sidebar.add(bottomPanel, BorderLayout.SOUTH);

        // ---------- Sự kiện thu gọn menu ----------

        btnThuGon.addActionListener(e -> {

            thuGon = !thuGon;

            int rong = thuGon ? 65 : 153;

            sidebar.setPreferredSize(new Dimension(rong, 0));
            header.setPreferredSize(new Dimension(rong, 105));

            logo.setVisible(!thuGon);

            capNhatMenuThuGon(menuPanel, rong);
            capNhatMenuThuGon(bottomPanel, rong);

            sidebar.revalidate();
            sidebar.repaint();

            revalidate();
        });
    }

    // ================= XỬ LÝ ĐỔI MẬT KHẨU =================

    private void xuLyDoiMatKhau() {

        JPasswordField matKhauCu = new JPasswordField(16);
        JPasswordField matKhauMoi = new JPasswordField(16);
        JPasswordField xacNhan = new JPasswordField(16);

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));

        form.add(new JLabel("Mật khẩu hiện tại"));
        form.add(matKhauCu);

        form.add(new JLabel("Mật khẩu mới (ít nhất 8 ký tự)"));
        form.add(matKhauMoi);

        form.add(new JLabel("Nhập lại mật khẩu mới"));
        form.add(xacNhan);

        int ketQua = JOptionPane.showConfirmDialog(
                this,
                form,
                "Đổi mật khẩu",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (ketQua != JOptionPane.OK_OPTION) {
            return;
        }

        String mkCu = new String(matKhauCu.getPassword());
        String mkMoi = new String(matKhauMoi.getPassword());
        String nhapLai = new String(xacNhan.getPassword());

        if (mkMoi.length() < 8) {

            JOptionPane.showMessageDialog(
                    this,
                    "Mật khẩu mới phải có ít nhất 8 ký tự.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        if (!mkMoi.equals(nhapLai)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Mật khẩu mới nhập lại không khớp.",
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        try {

            boolean thanhCong = new DangNhapController().doiMatKhau(
                    mkCu,
                    mkMoi
            );

            if (thanhCong) {

                JOptionPane.showMessageDialog(
                        this,
                        "Đổi mật khẩu thành công."
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Mật khẩu hiện tại không đúng.",
                        "Lỗi",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= CẬP NHẬT MENU KHI THU GỌN =================

    private void capNhatMenuThuGon(JPanel panel, int rong) {

        for (Component c : panel.getComponents()) {

            if (!(c instanceof JButton)) {
                continue;
            }

            JButton btn = (JButton) c;

            String ten = (String) btn.getClientProperty("ten");

            btn.setText(thuGon ? "" : ten);

            btn.setHorizontalAlignment(
                    thuGon
                    ? SwingConstants.CENTER
                    : SwingConstants.LEFT
            );

            btn.setBorder(new EmptyBorder(
                    0,
                    thuGon ? 0 : 25,
                    0,
                    5
            ));

            btn.setPreferredSize(new Dimension(rong, 39));
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
        }
    }

    // ================= TẠO MENU =================

    private void taoMenu(
            String kyTuDuPhong,
            String tenAnh,
            String ten) {

        JButton btn = taoNutMenu(kyTuDuPhong, tenAnh, ten);

        btn.addActionListener(e -> {

            if (hienThiManHinh(ten)) {
                chonMenu(btn);
            }
        });

        menuPanel.add(btn);
    }

    // ================= TẠO NÚT MENU =================

    private JButton taoNutMenu(
            String kyTuDuPhong,
            String tenAnh,
            String ten) {

        JButton btn = new JButton(ten);

        btn.putClientProperty("ten", ten);

        ImageIcon icon = doiKichThuocAnh(tenAnh, 18, 18);

        if (icon != null) {

            btn.setIcon(icon);

        } else {

            btn.setText(kyTuDuPhong + "    " + ten);
        }

        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setForeground(CHU);
        btn.setBackground(NEN_MENU);

        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);

        btn.setPreferredSize(new Dimension(153, 39));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));

        btn.setBorder(new EmptyBorder(0, 25, 0, 5));

        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);

        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {

                if (btn != menuDangChon) {
                    btn.setBackground(HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {

                if (btn != menuDangChon) {
                    btn.setBackground(NEN_MENU);
                }
            }
        });

        return btn;
    }

    // ================= CHỌN MENU =================

    private void chonMenu(JButton btn) {

        if (menuDangChon != null) {
            menuDangChon.setBackground(NEN_MENU);
        }

        menuDangChon = btn;

        menuDangChon.setBackground(VANG);
    }

    // ================= KHU VỰC CHÍNH =================

    private void taoKhuVucChinh() {

        contentPanel = new JPanel(new BorderLayout(0, 0));

        contentPanel.setBackground(NEN_CHINH);

        // Giảm khoảng trống viền để tăng diện tích nội dung
        contentPanel.setBorder(
                new EmptyBorder(12, 18, 12, 18)
        );

        // ---------- Thanh phía trên ----------

        JPanel topBar = new JPanel(new BorderLayout(20, 0));

        topBar.setOpaque(false);
        topBar.setPreferredSize(new Dimension(0, 62));

        // ---------- Thông tin tài khoản ----------

        JPanel userPanel = new JPanel(new BorderLayout(9, 0));

        userPanel.setBackground(new Color(238, 240, 243));
        userPanel.setBorder(new EmptyBorder(7, 10, 7, 12));
        userPanel.setPreferredSize(new Dimension(220, 58));

        ImageIcon avatarIcon = doiKichThuocAnh("Thụy.png", 24, 24);

        JLabel avatar;

        if (avatarIcon != null) {

            avatar = new JLabel(avatarIcon);

        } else {

            avatar = new JLabel("👨🏻");
            avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        }

        TaiKhoan taiKhoan = PhienDangNhap.getTaiKhoan();

        String tenNguoiDung =
                taiKhoan != null && taiKhoan.getNhanVien() != null
                ? taiKhoan.getNhanVien().getHoTen()
                : "Chưa đăng nhập";

        String vaiTro = taiKhoan != null
                ? taiKhoan.getVaiTro().getTenHienThi()
                : "";

        String tenAnToan = tenNguoiDung
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");

        String vaiTroAnToan = vaiTro
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");

        JLabel userInfo = new JLabel(
                "<html><div style='width:155px'><b>"
                + tenAnToan
                + "</b><br><font color='#777777' size='3'>"
                + vaiTroAnToan
                + "</font></div></html>"
        );

        userInfo.setFont(new Font("Arial", Font.PLAIN, 12));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);

        userPanel.add(avatar, BorderLayout.WEST);
        userPanel.add(userInfo, BorderLayout.CENTER);

        topBar.add(userPanel, BorderLayout.EAST);

        // ---------- Khu vực nội dung chính ----------

        mainContent = new JPanel(new CardLayout());

        mainContent.setOpaque(false);
        mainContent.setBorder(BorderFactory.createEmptyBorder());

        // Trang chủ tổng quan
        mainContent.add(new TrangChuPanel(), "Trang chủ");

        cacTrangDaTao.add("Trang chủ");
        ((CardLayout) mainContent.getLayout()).show(mainContent, "Trang chủ");

        // Màn hình chưa triển khai
        placeholder = new JLabel("", SwingConstants.CENTER);

        placeholder.setFont(new Font("Arial", Font.PLAIN, 18));

        mainContent.add(placeholder, "Khác");

        contentPanel.add(topBar, BorderLayout.NORTH);

        /*
         * KHÔNG BỌC mainContent BẰNG JScrollPane.
         * CardLayout sẽ tự mở rộng màn hình con theo vùng hiển thị.
         */
        contentPanel.add(mainContent, BorderLayout.CENTER);
    }

    // ================= CHUYỂN MÀN HÌNH =================

    private boolean hienThiManHinh(String ten) {
        String tenTrang = ten == null ? "" : ten.trim();

        boolean canQuyenQuanLy = "Sản phẩm".equals(tenTrang)
                || "Ưu đãi".equals(tenTrang)
                || "Nhân viên".equals(tenTrang)
                || "Ca làm".equals(tenTrang)
                || "Báo cáo".equals(tenTrang);

        if (canQuyenQuanLy && !PhienDangNhap.coQuyenQuanLy()) {
            JOptionPane.showMessageDialog(this,
                    "Chức năng này cần quyền quản lý.",
                    "Không đủ quyền", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            if (!cacTrangDaTao.contains(tenTrang)) {
                JPanel trang = taoTrangChucNang(tenTrang);
                if (trang == null) {
                    placeholder.setText("Màn hình " + tenTrang + " chưa được triển khai.");
                    ((CardLayout) mainContent.getLayout()).show(mainContent, "Khác");
                    return true;
                }
                mainContent.add(trang, tenTrang);
                cacTrangDaTao.add(tenTrang);
            }

            ((CardLayout) mainContent.getLayout()).show(mainContent, tenTrang);
            mainContent.revalidate();
            mainContent.repaint();
            return true;
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Không mở được màn hình " + tenTrang + ":\n" + ex.getMessage(),
                    "Lỗi tải giao diện", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private JPanel taoTrangChucNang(String tenTrang) {
        switch (tenTrang) {
            case "Trang chủ":
                return new TrangChuPanel();
            case "Sản phẩm":
                return new GiaoDienQuanLySanPham();
            case "Hóa đơn":
                return new TaoHoaDonUI();
            case "Nhân viên":
                return new NhanVienPanel();
            case "Ca làm":
                return new CaLamPanel();
            case "Báo cáo":
                return new ThongKePanel();
            case "Ưu đãi":
                return new GiaoDienQuanLyUuDai();
            case "Khách hàng":
                return new KhachHangUI();
            case "Đổi Trả":
                // Dùng DoiTraUI: danh sách và popup tạo phiếu ba bước.
                return new DoiTraUI(
                        PhienDangNhap.getNhanVien(),
                        this::xacThucQuanLyDoiTra
                );
            default:
                return null;
        }
    }

    /** Xác thực người duyệt mà không thay đổi phiên đăng nhập hiện tại. */
    private NhanVien xacThucQuanLyDoiTra() {
        JTextField tenDangNhap = new JTextField(20);
        JPasswordField matKhau = new JPasswordField(20);
        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Tài khoản quản lý duyệt phiếu"));
        form.add(tenDangNhap);
        form.add(new JLabel("Mật khẩu"));
        form.add(matKhau);

        TaiKhoan hienTai = PhienDangNhap.getTaiKhoan();
        if (hienTai != null && hienTai.getVaiTro() == VaiTro.QUAN_LY) {
            tenDangNhap.setText(hienTai.getTenDangNhap());
        }

        while (true) {
            int luaChon = JOptionPane.showConfirmDialog(this, form,
                    "Quản lý xác nhận đổi trả", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            if (luaChon != JOptionPane.OK_OPTION) {
                matKhau.setText("");
                return null;
            }

            char[] kyTuMatKhau = matKhau.getPassword();
            try {
                if (tenDangNhap.getText().trim().isEmpty() || kyTuMatKhau.length == 0) {
                    throw new IllegalArgumentException("Nhập tài khoản và mật khẩu quản lý.");
                }
                // DAO chỉ kiểm tra thông tin; DangNhapController.dangNhap sẽ đổi phiên.
                TaiKhoan quanLy = new DAO.TaiKhoanDAO().dangNhap(
                        tenDangNhap.getText().trim(), new String(kyTuMatKhau));
                if (quanLy == null || !quanLy.isHoatDong()
                        || quanLy.getVaiTro() != VaiTro.QUAN_LY
                        || quanLy.getNhanVien() == null
                        || !quanLy.getNhanVien().isDangLam()) {
                    throw new IllegalArgumentException(
                            "Cần tài khoản quản lý đang hoạt động để duyệt phiếu.");
                }
                return quanLy.getNhanVien();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "Không xác thực được quản lý", JOptionPane.ERROR_MESSAGE);
            } finally {
                Arrays.fill(kyTuMatKhau, '\0');
                matKhau.setText("");
            }
        }
    }

    // ================= CHẠY CHƯƠNG TRÌNH =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );

            } catch (Exception e) {

                e.printStackTrace();
            }

            new DangNhapGUI().setVisible(true);
        });
    }
}

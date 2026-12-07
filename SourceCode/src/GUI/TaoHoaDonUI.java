
package GUI;

import java.awt.*;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.swing.*;

import DAO.KhachHangDAO;
import DAO.SanPhamDAO;
import DAO.UuDaiDAO;
import DTO.HoaDonHienThi;
import Entity.NhanVien;
import Util.PhienDangNhap;
import java.awt.Dialog;
import java.awt.KeyboardFocusManager;
import java.awt.Window;
import javax.swing.JDialog;

import Controller.HoaDonController;
import Controller.UuDaiController;
import Entity.HoaDon;
import Entity.ChiTietHoaDon;
import Entity.KhachHang;
import Entity.SanPham;
import Entity.UuDai;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import DAO.HoaDonDAO;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.JComboBox;
import javax.swing.JCheckBox;
import java.sql.Date;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;

import java.sql.ResultSetMetaData;

public class TaoHoaDonUI extends JPanel {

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
	private final CardLayout invoiceLayout = new CardLayout();
	private final JPanel invoicePages = new JPanel(invoiceLayout);
	private LapHoaDonPosPanel posDangMo;
	private static final String TRANG_HOA_DON = "Danh sách và tạo hóa đơn";

	private JTable tblHoaDon;
	private JScrollPane scrollHoaDon;
	private JTable tblSanPham;
	private JTable tblDaChon;

	private DefaultTableModel modelHoaDon;
	private DefaultTableModel modelSanPham;
	private DefaultTableModel modelDaChon;

	private JTextField txtLocHoaDon;
	private final javax.swing.Timer henTimHoaDon = new javax.swing.Timer(250, e -> timHoaDonTuDong());
	private int phienTimHoaDon;
	private static final String GOI_Y_NGAY_LOC = "Ngày nhập theo định dạng dd/MM/yyyy";
	private JLabel dateHint;
	private JTextField txtNgayTu;
	private JTextField txtNgayDen;
	private JCheckBox chkHDThanhToan;
	private JCheckBox chkHDChoThanhToan;
	private JCheckBox chkHDDaHuy;
	private JCheckBox chkHDDaCoc;
	private JCheckBox chkHDCocQuaHan;
	private JCheckBox chkHDDaHoanCoc;
	private JCheckBox chkHDTienMat;
	private JCheckBox chkHDNganHang;
	private JCheckBox chkHDHomNay;
	private JCheckBox chkHD7Ngay;
	private JCheckBox chkHDTatCa;
	private JTextField txtTimSanPham;
	private JPanel pnlDanhSachThe;
	private String danhMucDangChon = "Tất cả";
	private String maDanhMucDangChon = null;
	private JSpinner spnSoLuong;
	private JLabel lblMaHD;
	private JLabel lblTongTien;
	private final HoaDonDAO hoaDonDAO = new HoaDonDAO();

	// Cờ chặn vòng lặp khi code tự cập nhật bảng "Sản phẩm đã chọn"
	private boolean dangCapNhatBang = false;

	private String layMaNhanVienDangNhap() {
		Entity.NhanVien nhanVien = Util.PhienDangNhap.getNhanVien();
		return nhanVien == null ? null : nhanVien.getMaNV();
	}

	private Connection getConnection() throws Exception {
		Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
		return ConnectDB.Connect.moKetNoiMoi();
	}

	private JLabel logo;
	private JButton menuDangChon;

	private boolean thuGon = false;
	private KhachHangItem khachHangDangChon = new KhachHangItem(null, "Khách lẻ");
	private JLabel lblKhachHangDangChon;
	private final UuDaiController uuDaiController = new UuDaiController();
	private final HoaDonController hoaDonController = new HoaDonController();
	private UuDai uuDaiDangChon;
	private JLabel lblUuDaiDangChon;

	private JLabel lblTamTinh;
	private JLabel lblGiamGia;
	private JLabel lblTongThue;

	// Bảng và ô tìm kiếm khách hàng
	private JTable tblTraCuuKH;
	private DefaultTableModel modelTraCuuKH;
	private TableRowSorter<DefaultTableModel> sorterKH;
	private JTextField txtTimKiemKH;

	// Lưu mã khách hàng được chọn
	private String maKHDaChon = null;

	// ================= KHỞI TẠO =================

	public TaoHoaDonUI() {
		this(false);
	}

	public TaoHoaDonUI(boolean moLapHoaDon) {
		this(moLapHoaDon, new ArrayList<>());
	}

	TaoHoaDonUI(boolean moLapHoaDon, List<BanTam> hoaDonTam) {
		this.hoaDonTam = hoaDonTam;

		setLayout(new BorderLayout());
		setBackground(NEN_CHINH);

		// Chỉ tạo vùng nội dung hóa đơn
		mainContent = new JPanel(new BorderLayout());
		mainContent.setBackground(NEN_CHINH);
		mainContent.setBorder(new EmptyBorder(5, 5, 5, 5));

		// Trang danh sách hóa đơn là trang mặc định
		invoicePages.add(mainContent, TRANG_HOA_DON);

		add(invoicePages, BorderLayout.CENTER);

		// Hiển thị danh sách hóa đơn
		if (moLapHoaDon) {
			hienTaoHoaDon(false);
		} else {
			hienDanhSachHoaDon();
		}

	}

	private void hienThiTrangNoiBo(String tenTrang, JPanel noiDung) {
		while (invoicePages.getComponentCount() > 1) {
			invoicePages.remove(1);
		}
		invoicePages.add(noiDung, tenTrang);
		invoiceLayout.show(invoicePages, tenTrang);
		invoicePages.revalidate();
		invoicePages.repaint();
	}

	private void quayVeTrangHoaDon() {
		invoiceLayout.show(invoicePages, TRANG_HOA_DON);
		invoicePages.revalidate();
		invoicePages.repaint();
	}

	private static class KhachHangItem {
		String maKH;
		String hoTen;

		KhachHangItem(String maKH, String hoTen) {
			this.maKH = maKH;
			this.hoTen = hoTen;
		}

		@Override
		public String toString() {
			return maKH == null ? "Khách lẻ" : maKH + " - " + hoTen;
		}
	}

	// ================= ĐỌC ẢNH =================

	/*
	 * Ưu tiên đọc ảnh từ thư mục images nằm ở thư mục gốc project. Nếu không tìm
	 * thấy thì thử đọc ảnh từ classpath.
	 */
	private ImageIcon docAnh(String tenAnh) {
		if (tenAnh == null || tenAnh.isEmpty()) {
			return null;
		}

		// Cách 1: Đọc từ thư mục images bên ngoài src
		File file = new File("images", tenAnh);

		if (file.exists() && file.isFile()) {
			return new ImageIcon(file.getAbsolutePath());
		}

		// Cách 2: Đọc ảnh nếu images nằm trong src
		URL url = getClass().getResource("/images/" + tenAnh);

		if (url != null) {
			return new ImageIcon(url);
		}

		System.out.println("Không tìm thấy ảnh: " + tenAnh);
		return null;
	}

	// Thay đổi kích thước ảnh
	private ImageIcon doiKichThuocAnh(String tenAnh, int rongToiDa, int caoToiDa) {

		ImageIcon icon = docAnh(tenAnh);

		if (icon == null) {
			return null;
		}

		int rongGoc = icon.getIconWidth();
		int caoGoc = icon.getIconHeight();

		if (rongGoc <= 0 || caoGoc <= 0) {
			return null;
		}

		// Tính tỷ lệ để ảnh không bị kéo giãn
		double tyLe = Math.min((double) rongToiDa / rongGoc, (double) caoToiDa / caoGoc);

		int rongMoi = Math.max(1, (int) (rongGoc * tyLe));
		int caoMoi = Math.max(1, (int) (caoGoc * tyLe));

		Image image = icon.getImage().getScaledInstance(rongMoi, caoMoi, Image.SCALE_SMOOTH);

		return new ImageIcon(image);
	}

	// ================= THANH MENU BÊN TRÁI =================

	private void taoSidebar() {
		sidebar = new JPanel(new BorderLayout());
		sidebar.setPreferredSize(new Dimension(153, 0));
		sidebar.setBackground(NEN_MENU);

		// ---------- Phần logo ----------

		header = new JPanel(new BorderLayout());
		header.setPreferredSize(new Dimension(153, 105));
		header.setBackground(NEN_MENU);

		ImageIcon logoIcon = doiKichThuocAnh("logo.png", 110, 100);

		if (logoIcon != null) {
			logo = new JLabel(logoIcon);
		} else {
			logo = new JLabel("<html><center>" + "<font color='#FF8C00' size='6'><b>U</b></font>"
					+ "<br><b>Ultramart</b>" + "</center></html>", SwingConstants.CENTER);
		}

		logo.setHorizontalAlignment(SwingConstants.CENTER);
		header.add(logo, BorderLayout.CENTER);

		// ---------- Nút thu gọn menu ----------

		JButton btnThuGon = new JButton();

		ImageIcon menuIcon = doiKichThuocAnh("menu.png", 24, 24);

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

		taoMenu("trangchu.png", "Trang chủ");
		taoMenu("sanpham.png", "Sản phẩm");
		taoMenu("hoadon.png", "Hóa đơn");
		taoMenu("nhanvien.png", "Nhân viên");
		taoMenu("thongke.png", "Báo cáo");
		taoMenu("voucher.png", "Ưu đãi");
		taoMenu("khachhang.png", "Khách hàng");
		taoMenu("doitra.png", "Đổi Trả");

		// Chọn Trang chủ mặc định
		chonMenu((JButton) menuPanel.getComponent(0));

		// ---------- Khu vực dưới cùng ----------

		bottomPanel = new JPanel();
		bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
		bottomPanel.setBackground(NEN_MENU);
		bottomPanel.setBorder(new EmptyBorder(0, 0, 35, 0));

		JButton btnHuongDan = taoNutMenu("huongdan.png", "Hướng dẫn");

		JButton btnDangXuat = taoNutMenu("dangxuat.png", "Đăng xuất");

		bottomPanel.add(btnHuongDan);
		bottomPanel.add(btnDangXuat);

		// Sự kiện hướng dẫn
		btnHuongDan.addActionListener(e -> {
			JOptionPane.showMessageDialog(this, "Chọn chức năng trên thanh menu " + "để sử dụng hệ thống UltraMart.",
					"Hướng dẫn", JOptionPane.INFORMATION_MESSAGE);
		});

		// Sự kiện đăng xuất
		btnDangXuat.addActionListener(e -> {
			int luaChon = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn đăng xuất?", "Xác nhận đăng xuất",
					JOptionPane.YES_NO_OPTION);

			if (luaChon == JOptionPane.YES_OPTION) {
				JOptionPane.showMessageDialog(this, "Bạn đã xác nhận đăng xuất.");
			}
		});

		sidebar.add(header, BorderLayout.NORTH);
		sidebar.add(menuPanel, BorderLayout.CENTER);
		sidebar.add(bottomPanel, BorderLayout.SOUTH);

		// ---------- Xử lý thu gọn menu ----------

		btnThuGon.addActionListener(e -> {
			thuGon = !thuGon;

			sidebar.setPreferredSize(new Dimension(thuGon ? 65 : 153, 0));

			header.setPreferredSize(new Dimension(thuGon ? 65 : 153, 105));

			// Ẩn logo khi thu gọn
			logo.setVisible(!thuGon);

			// Thu gọn các menu chính
			for (Component c : menuPanel.getComponents()) {
				if (c instanceof JButton) {
					JButton b = (JButton) c;

					String ten = (String) b.getClientProperty("ten");

					b.setText(thuGon ? "" : ten);

					b.setHorizontalAlignment(thuGon ? SwingConstants.CENTER : SwingConstants.LEFT);

					b.setBorder(new EmptyBorder(0, thuGon ? 0 : 25, 0, 5));

					b.setPreferredSize(new Dimension(thuGon ? 65 : 153, 39));

					b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
				}
			}

			// Thu gọn Hướng dẫn và Đăng xuất
			for (Component c : bottomPanel.getComponents()) {
				if (c instanceof JButton) {
					JButton b = (JButton) c;

					String ten = (String) b.getClientProperty("ten");

					b.setText(thuGon ? "" : ten);

					b.setHorizontalAlignment(thuGon ? SwingConstants.CENTER : SwingConstants.LEFT);

					b.setBorder(new EmptyBorder(0, thuGon ? 0 : 25, 0, 5));

					b.setPreferredSize(new Dimension(thuGon ? 65 : 153, 39));

					b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
				}
			}

			sidebar.revalidate();
			sidebar.repaint();
		});
	}

	// ================= TẠO MENU =================

	private void taoMenu(String tenAnh, String ten) {

		JButton btn = taoNutMenu(tenAnh, ten);

		btn.addActionListener(e -> {

			chonMenu(btn);

			switch (ten) {

			case "Trang chủ":
				hienTrangChu();
				break;

			case "Hóa đơn":
				hienDanhSachHoaDon();
				break;
			}

		});
		menuPanel.add(btn);
	}

	// ================= TẠO NÚT MENU CÓ ẢNH =================

	private JButton taoNutMenu(String tenAnh, String ten) {

		JButton btn = new JButton(ten);

		// Lưu tên để sử dụng khi thu gọn
		btn.putClientProperty("ten", ten);

		// Đọc ảnh biểu tượng
		ImageIcon icon = doiKichThuocAnh(tenAnh, 18, 18);

		if (icon != null) {
			btn.setIcon(icon);
		} else {
			// Nếu chưa có ảnh thì dùng ký tự thay thế
			btn.setText("    " + ten);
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

		// Hiệu ứng khi rê chuột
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
		contentPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

		// ---------- Thanh phía trên ----------

		JPanel topBar = new JPanel(new BorderLayout(20, 0));

		topBar.setOpaque(false);
		topBar.setPreferredSize(new Dimension(0, 65));

		// ---------- Ô tìm kiếm ----------

		JPanel searchPanel = new JPanel(new BorderLayout());

		searchPanel.setBackground(Color.WHITE);
		searchPanel.setPreferredSize(new Dimension(263, 35));

		searchPanel.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(225, 228, 232)), new EmptyBorder(0, 12, 0, 5)));

		JTextField txtTimKiem = new JTextField();
		txtTimKiem.setText("Tra cứu sản phẩm / hóa đơn");

		txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 15));

		txtTimKiem.setForeground(new Color(105, 110, 120));

		txtTimKiem.setBorder(null);
		txtTimKiem.setOpaque(false);

		// ---------- Nút tìm kiếm bằng hình ảnh ----------

		JButton btnTim = new JButton();

		// Đọc ảnh search.png và giữ nguyên tỷ lệ ảnh
		ImageIcon searchIcon = doiKichThuocAnh("search.png", 20, 20);

		if (searchIcon != null) {
			btnTim.setIcon(searchIcon);
		} else {
			// Dùng ký tự thay thế nếu chưa có ảnh search.png
			btnTim.setText("⌕");
			btnTim.setFont(new Font("Arial", Font.PLAIN, 27));
		}

		btnTim.setPreferredSize(new Dimension(35, 35));
		btnTim.setBorderPainted(false);
		btnTim.setContentAreaFilled(false);
		btnTim.setFocusPainted(false);
		btnTim.setCursor(new Cursor(Cursor.HAND_CURSOR));

		searchPanel.add(txtTimKiem, BorderLayout.CENTER);

		searchPanel.add(btnTim, BorderLayout.EAST);

		// ---------- Thông tin tài khoản ----------

		JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));

		userPanel.setBackground(new Color(238, 240, 243));

		userPanel.setPreferredSize(new Dimension(155, 63));

		// Đọc ảnh đại diện nếu có
		ImageIcon avatarIcon = doiKichThuocAnh("Thụy.png", 24, 24);

		JLabel avatar;

		if (avatarIcon != null) {
			avatar = new JLabel(avatarIcon);
		} else {
			avatar = new JLabel("👨🏻");
			avatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
		}

		JLabel userInfo = new JLabel("<html><b>Phạm Nguyễn<br>" + "Vĩnh Thụy</b>"
				+ "<br><font color='#777777' size='3'>" + "Quản lý</font></html>");

		userInfo.setFont(new Font("Segoe UI", Font.PLAIN, 15));

		userPanel.add(avatar);
		userPanel.add(userInfo);

		topBar.add(searchPanel, BorderLayout.WEST);
		topBar.add(userPanel, BorderLayout.EAST);

		// ---------- Khu vực nội dung ----------

//        JPanel mainContent = new JPanel();
		mainContent = new JPanel(new BorderLayout());
		hienTrangChu();
		mainContent.setOpaque(false);

		contentPanel.add(topBar, BorderLayout.NORTH);

		contentPanel.add(mainContent, BorderLayout.CENTER);
	}

	private void hienTrangChu() {

		mainContent.removeAll();

		JPanel p = new JPanel();

		p.setOpaque(false);

		p.add(new JLabel("Trang chủ UltraMart"));

		mainContent.add(p, BorderLayout.CENTER);

		mainContent.revalidate();
		mainContent.repaint();

	}

	// ================= DANH SÁCH HÓA ĐƠN =================

	void taiLaiKhiMoTrang() {
		if (!mainContent.isShowing()) return;
		if (posDangMo != null && posDangMo.isShowing()) {
			posDangMo.capNhatNgayLap();
			posDangMo.capNhatTien();
		} else if (txtLocHoaDon != null && txtLocHoaDon.isShowing()) {
			loadHoaDon(txtLocHoaDon.getText(), true);
		}
	}

	private void hienDanhSachHoaDon() {
		posDangMo = null;
		mainContent.removeAll();
		JPanel page = new JPanel(new BorderLayout(10, 10));
		page.setOpaque(false);

		JPanel filterCard = new JPanel(new BorderLayout(10, 10));
		filterCard.setBackground(Color.WHITE);
		filterCard.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(224, 228, 233)), new EmptyBorder(9, 12, 8, 12)));

		JPanel filterHeader = new JPanel(new BorderLayout(16, 0));
		filterHeader.setOpaque(false);
		JLabel filterTitle = new JLabel("Bộ lọc");
		filterTitle.setFont(new Font("Arial", Font.BOLD, 16));
		txtLocHoaDon = new JTextField();
		txtLocHoaDon.setFont(new Font("Arial", Font.PLAIN, 13));
		txtLocHoaDon.setPreferredSize(new Dimension(300, 36));
		txtLocHoaDon.setToolTipText("Tìm theo mã hóa đơn hoặc tên khách hàng");
		filterHeader.add(filterTitle, BorderLayout.WEST);
		filterHeader.add(txtLocHoaDon, BorderLayout.CENTER);
		filterCard.add(filterHeader, BorderLayout.NORTH);

		chkHDThanhToan = new JCheckBox("Đã thanh toán");
		chkHDChoThanhToan = new JCheckBox("Chờ thanh toán");
		chkHDDaHuy = new JCheckBox("Đã hủy");
		chkHDDaCoc = new JCheckBox("Đã đặt cọc");
		chkHDCocQuaHan = new JCheckBox("Quá hạn, chờ hoàn");
		chkHDDaHoanCoc = new JCheckBox("Đã hoàn cọc");
		chkHDTienMat = new JCheckBox("Tiền mặt");
		chkHDNganHang = new JCheckBox("Ngân hàng");
		chkHDHomNay = new JCheckBox("Hôm nay", true);
		chkHD7Ngay = new JCheckBox("7 ngày qua");
		chkHDTatCa = new JCheckBox("Tất cả");
		javax.swing.ButtonGroup nhomThoiGian = new javax.swing.ButtonGroup();
		nhomThoiGian.add(chkHDHomNay);
		nhomThoiGian.add(chkHD7Ngay);
		nhomThoiGian.add(chkHDTatCa);

		JPanel groups = new JPanel(new GridLayout(1, 4, 10, 0));
		groups.setOpaque(false);
		groups.add(taoNhomLoc("Trạng thái", chkHDThanhToan, chkHDChoThanhToan, chkHDDaHuy));
		groups.add(taoNhomLoc("Đặt cọc", chkHDDaCoc, chkHDCocQuaHan, chkHDDaHoanCoc));
		groups.add(taoNhomLoc("Hình thức", chkHDTienMat, chkHDNganHang));
		groups.add(taoNhomLoc("Thời gian", chkHDHomNay, chkHD7Ngay, chkHDTatCa));
		filterCard.add(groups, BorderLayout.CENTER);

		JPanel filterActions = new JPanel(new BorderLayout());
		filterActions.setOpaque(false);
		JLabel activeFilters = new JLabel("Kết quả cập nhật khi chọn bộ lọc");
		activeFilters.setForeground(new Color(105, 112, 120));
		JPanel filterButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		filterButtons.setOpaque(false);
		JButton btnXoaLoc = taoNutPhu("Xóa lọc");
		filterButtons.add(btnXoaLoc);
		filterActions.add(activeFilters, BorderLayout.WEST);
		filterActions.add(filterButtons, BorderLayout.EAST);
		filterCard.add(filterActions, BorderLayout.SOUTH);
		page.add(filterCard, BorderLayout.NORTH);

		JPanel results = new JPanel(new BorderLayout(8, 6));
		results.setOpaque(false);
		JPanel resultsHeader = new JPanel(new BorderLayout(8, 4));
		resultsHeader.setOpaque(false);
		JLabel title = new JLabel("Quản lý hóa đơn");
		title.setFont(new Font("Arial", Font.BOLD, 19));
		JPanel titleRow = new JPanel(new BorderLayout(8, 0));
		titleRow.setOpaque(false);
		titleRow.add(title, BorderLayout.WEST);
		JButton btnTao = taoNutChinh("+ Tạo hóa đơn", new Color(255, 211, 76));
		if (Util.PhienDangNhap.coQuyen("HOA_DON_TAO")) titleRow.add(btnTao, BorderLayout.EAST);
		resultsHeader.add(titleRow, BorderLayout.NORTH);

		JPanel dateAndActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		dateAndActions.setOpaque(false);
		dateAndActions.add(new JLabel("Từ ngày:"));
		txtNgayTu = new JTextField(9);
		DatePickerDialog.tuChenGachNgay(txtNgayTu);
		txtNgayTu.setToolTipText("dd/MM/yyyy");
		dateAndActions.add(DatePickerDialog.taoONgay(this, txtNgayTu, () -> loadHoaDon(txtLocHoaDon.getText()), true,
				date -> DatePickerDialog.mocNgayLoc(txtNgayDen) == null || !date.isAfter(DatePickerDialog.mocNgayLoc(txtNgayDen))));
		dateAndActions.add(new JLabel("Đến ngày:"));
		txtNgayDen = new JTextField(9);
		DatePickerDialog.tuChenGachNgay(txtNgayDen);
		txtNgayDen.setToolTipText("dd/MM/yyyy");
		dateAndActions.add(DatePickerDialog.taoONgay(this, txtNgayDen, () -> loadHoaDon(txtLocHoaDon.getText()), true,
				date -> DatePickerDialog.mocNgayLoc(txtNgayTu) == null || !date.isBefore(DatePickerDialog.mocNgayLoc(txtNgayTu))));
		resultsHeader.add(dateAndActions, BorderLayout.SOUTH);
		results.add(resultsHeader, BorderLayout.NORTH);

		modelHoaDon = new DefaultTableModel(new String[] { "Mã HD", "Thời gian", "Khách hàng", "Tổng tiền", "Ưu đãi",
				"Thành tiền", "PTTT", "Trạng thái" }, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		tblHoaDon = taoBangBanHang(modelHoaDon);
		tblHoaDon.setRowHeight(40);
		tblHoaDon.setSelectionForeground(Color.BLACK);
		tblHoaDon.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		tblHoaDon.setFillsViewportHeight(false);
		tblHoaDon.setShowVerticalLines(false);
		tblHoaDon.setGridColor(new Color(231, 234, 238));
		tblHoaDon.setSelectionBackground(new Color(255, 241, 194));
		tblHoaDon.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
		tblHoaDon.getTableHeader().setBackground(new Color(225, 247, 250));
		tblHoaDon.getTableHeader().setReorderingAllowed(false);
		tblHoaDon.setAutoCreateRowSorter(true);
		dinhDangCotTien(tblHoaDon, 3, 4, 5);
		scrollHoaDon = new JScrollPane(tblHoaDon);
		scrollHoaDon.setBorder(BorderFactory.createLineBorder(new Color(224, 228, 233)));
		JPanel tableArea = new JPanel();
		tableArea.setLayout(new BoxLayout(tableArea, BoxLayout.Y_AXIS));
		tableArea.setOpaque(false);
		scrollHoaDon.setAlignmentX(Component.LEFT_ALIGNMENT);
		tableArea.add(scrollHoaDon);
		results.add(tableArea, BorderLayout.CENTER);

		JPanel resultActions = new JPanel(new BorderLayout());
		resultActions.setOpaque(false);
		dateHint = new JLabel(GOI_Y_NGAY_LOC);
		dateHint.setForeground(new Color(110, 116, 124));
		resultActions.add(dateHint, BorderLayout.WEST);
		JButton btnXemChiTiet = taoNutChinh("Xem chi tiết", new Color(43, 112, 177));
		btnXemChiTiet.setForeground(Color.WHITE);
		JPanel nutKetQua = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		nutKetQua.setOpaque(false);
		JButton btnDatCoc = taoNutChinh("Xử lý đặt cọc", VANG);
		btnDatCoc.addActionListener(e -> xuLyDonCocDaChon());
		if (Util.PhienDangNhap.coQuyen("HOA_DON_COC")) nutKetQua.add(btnDatCoc);
		nutKetQua.add(btnXemChiTiet);
		resultActions.add(nutKetQua, BorderLayout.EAST);
		results.add(resultActions, BorderLayout.SOUTH);
		page.add(results, BorderLayout.CENTER);

		for (JCheckBox mucLoc : new JCheckBox[] { chkHDThanhToan, chkHDChoThanhToan, chkHDDaHuy, chkHDDaCoc,
				chkHDCocQuaHan, chkHDDaHoanCoc, chkHDTienMat,
				chkHDNganHang }) {
			mucLoc.addActionListener(e -> loadHoaDon(txtLocHoaDon.getText()));
		}
		txtLocHoaDon.addActionListener(e -> loadHoaDon(txtLocHoaDon.getText()));
		henTimHoaDon.setRepeats(false);
		txtLocHoaDon.getDocument().addDocumentListener(new DocumentListener() {
			private void lapLichTim() {
				phienTimHoaDon++;
				henTimHoaDon.restart();
			}

			@Override public void insertUpdate(DocumentEvent e) { lapLichTim(); }
			@Override public void removeUpdate(DocumentEvent e) { lapLichTim(); }
			@Override public void changedUpdate(DocumentEvent e) { lapLichTim(); }
		});
		txtNgayTu.addActionListener(e -> loadHoaDon(txtLocHoaDon.getText()));
		txtNgayDen.addActionListener(e -> loadHoaDon(txtLocHoaDon.getText()));
		btnXoaLoc.addActionListener(e -> {
			datBoLocHoaDon("", false);
			loadHoaDon("");
		});
		for (JCheckBox mocNgay : new JCheckBox[] { chkHDHomNay, chkHD7Ngay, chkHDTatCa }) {
			mocNgay.addActionListener(e -> {
				txtNgayTu.setText("");
				txtNgayDen.setText("");
				loadHoaDon(txtLocHoaDon.getText());
			});
		}
		btnTao.addActionListener(e -> hienTaoHoaDon(true));
		tblHoaDon.addMouseListener(new java.awt.event.MouseAdapter() {
			public void mouseClicked(java.awt.event.MouseEvent e) {
				if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount()==2 && tblHoaDon.rowAtPoint(e.getPoint())>=0)
					btnXemChiTiet.doClick();
			}
		});
		btnXemChiTiet.addActionListener(e -> {
			int selectedRow = tblHoaDon.getSelectedRow();
			if (selectedRow < 0) {
				JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn cần xem chi tiết!", "Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			int modelRow = tblHoaDon.convertRowIndexToModel(selectedRow);
			String maHD = modelHoaDon.getValueAt(modelRow, 0).toString();
			moChiTietHoaDon(maHD);
		});

		loadHoaDon("");
		mainContent.add(page, BorderLayout.CENTER);
		mainContent.revalidate();
		mainContent.repaint();
	}

	private void datBoLocHoaDon(String tuKhoa, boolean homNay) {
		txtLocHoaDon.setText(tuKhoa);
		txtNgayTu.setText("");
		txtNgayDen.setText("");
		chkHDThanhToan.setSelected(false);
		chkHDChoThanhToan.setSelected(false);
		chkHDDaHuy.setSelected(false);
		chkHDDaCoc.setSelected(false);
		chkHDCocQuaHan.setSelected(false);
		chkHDDaHoanCoc.setSelected(false);
		chkHDTienMat.setSelected(false);
		chkHDNganHang.setSelected(false);
		(homNay ? chkHDHomNay : chkHDTatCa).setSelected(true);
	}

	void xemDanhSachHomNay() {
		quayVeTrangHoaDon();
		datBoLocHoaDon("", true);
		loadHoaDon("");
	}

	void xemChiTietTuTrangChu(String maHD) {
		if (maHD == null || maHD.isBlank())
			return;
		quayVeTrangHoaDon();
		datBoLocHoaDon(maHD, false);
		// Dùng kết quả danh sách có kiểm tra ca trực và quyền xem của tài khoản.
		if (!loadHoaDon(maHD))
			return;
		for (int dong = 0; dong < modelHoaDon.getRowCount(); dong++) {
			if (maHD.equals(modelHoaDon.getValueAt(dong, 0))) {
				moChiTietHoaDon(maHD);
				return;
			}
		}
		JOptionPane.showMessageDialog(this, "Hóa đơn không có trong phạm vi bạn được xem.", "Không thể xem hóa đơn",
				JOptionPane.INFORMATION_MESSAGE);
	}

	private void moChiTietHoaDon(String maHD) {
		ChiTietHoaDonUI trangChiTiet = new ChiTietHoaDonUI(maHD, this::quayVeTrangHoaDon, Util.PhienDangNhap.coQuyen("HOA_DON_COC") ? () -> {
			xuLyDonCoc(maHD);
			moChiTietHoaDon(maHD);
		} : null);
		hienThiTrangNoiBo("Chi tiết " + maHD, trangChiTiet);
	}

	private void capNhatKichThuocBangHoaDon() {
		if (scrollHoaDon == null || tblHoaDon == null || modelHoaDon == null)
			return;
		int soDongHienThi = Math.max(1, Math.min(modelHoaDon.getRowCount(), 7));
		int chieuCao = tblHoaDon.getTableHeader().getPreferredSize().height + soDongHienThi * tblHoaDon.getRowHeight()
				+ 3;
		scrollHoaDon.setPreferredSize(new Dimension(100, chieuCao));
		scrollHoaDon.setMaximumSize(new Dimension(Integer.MAX_VALUE, chieuCao));
		scrollHoaDon.revalidate();
		scrollHoaDon.repaint();
		if (scrollHoaDon.getParent() != null)
			scrollHoaDon.getParent().revalidate();
	}

	private JPanel taoNhomLoc(String tieuDe, JCheckBox... checkboxes) {
		JPanel panel = new JPanel();
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(Color.WHITE);
		JLabel title = new JLabel(tieuDe);
		title.setFont(new Font("Segoe UI", Font.BOLD, 15));
		title.setForeground(new Color(100, 107, 116));
		panel.add(title);
		for (JCheckBox checkbox : checkboxes) {
			checkbox.setOpaque(false);
			checkbox.setFont(new Font("Segoe UI", Font.PLAIN, 15));
			panel.add(checkbox);
		}
		return panel;
	}

	private JButton taoNutPhu(String text) {
		JButton button = new JButton(text);
		button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		button.setFocusPainted(false);
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return button;
	}

	private JButton taoNutChinh(String text, Color background) {
		JButton button = new JButton(text);
		button.setFont(new Font("Segoe UI", Font.BOLD, 15));
		button.setBackground(background);
		button.setForeground(new Color(43, 48, 54));
		button.setFocusPainted(false);
		button.setBorderPainted(false);
		button.setOpaque(true);
		button.setCursor(new Cursor(Cursor.HAND_CURSOR));
		return button;
	}

	private String maNhanVienXemHoaDon() {
		Entity.NhanVien nhanVien = Util.PhienDangNhap.getNhanVien();
		if (nhanVien == null || nhanVien.getMaNV() == null || nhanVien.getMaNV().isBlank()) {
			throw new IllegalStateException("Vui lòng đăng nhập để xem hóa đơn.");
		}
		return Util.PhienDangNhap.coQuyen("HOA_DON_XEM_LIEN_CA") ? null : nhanVien.getMaNV();
	}

	private void timHoaDonTuDong() {
		if (txtLocHoaDon != null && txtLocHoaDon.isShowing()) {
			loadHoaDon(txtLocHoaDon.getText(), true);
		}
	}

	private boolean loadHoaDon(String tuKhoa) {
		return loadHoaDon(tuKhoa, false);
	}

	private boolean loadHoaDon(String tuKhoa, boolean tuDong) {
		henTimHoaDon.stop();
		int phien = ++phienTimHoaDon;
		if (modelHoaDon == null)
			return false;
		try {
			java.util.function.Consumer<String> thongBaoNgay = loi -> JOptionPane.showMessageDialog(
					this, loi, "Đã điều chỉnh ngày", JOptionPane.INFORMATION_MESSAGE);
			LocalDate tuNgay = DatePickerDialog.chuanHoaNgayLoc(txtNgayTu, "Từ ngày", thongBaoNgay);
			LocalDate denNgay = DatePickerDialog.chuanHoaNgayLoc(txtNgayDen, "Đến ngày", thongBaoNgay);
			if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
				throw new IllegalArgumentException("Từ ngày phải bằng hoặc trước Đến ngày.");
			}

			List<String> statuses = new java.util.ArrayList<>();
			if (chkHDThanhToan != null && chkHDThanhToan.isSelected())
				statuses.add("Đã thanh toán");
			if (chkHDChoThanhToan != null && chkHDChoThanhToan.isSelected()) {
				statuses.add("Chờ thanh toán");
				statuses.add("Chưa thanh toán");
			}
			if (chkHDDaHuy != null && chkHDDaHuy.isSelected()) {
				statuses.add("Đã hủy");
				statuses.add("Đã huỷ");
			}

			if (chkHDDaCoc.isSelected()) statuses.add("Đã đặt cọc");
			if (chkHDCocQuaHan.isSelected()) statuses.add("Quá hạn – chờ hoàn cọc");
			if (chkHDDaHoanCoc.isSelected()) statuses.add("Đã hủy – đã hoàn cọc");

			List<String> methods = new java.util.ArrayList<>();
			if (chkHDTienMat != null && chkHDTienMat.isSelected())
				methods.add("Tiền mặt");
			if (chkHDNganHang != null && chkHDNganHang.isSelected()) {
				methods.add("Chuyển khoản");
				methods.add("Ngân hàng");
			}

			LocalDateTime hienTai = LocalDateTime.now();
			LocalDate today = hienTai.toLocalDate();
			// Ngày nhập tay được ưu tiên. Chỉ dùng mốc nhanh nếu cả hai ô trống.
			if (tuNgay == null && denNgay == null) {
				if (chkHDHomNay.isSelected()) {
					tuNgay = today;
					denNgay = today;
				} else if (chkHD7Ngay.isSelected()) {
					tuNgay = today.minusDays(6);
					denNgay = today;
				}
			}

			String maNhanVien = maNhanVienXemHoaDon();
			if (tuDong) {
				LocalDate batDau = tuNgay;
				LocalDate ketThuc = denNgay;
				new SwingWorker<List<HoaDonHienThi>, Void>() {
					@Override protected List<HoaDonHienThi> doInBackground() throws Exception {
						return hoaDonDAO.layDanhSachHoaDon(tuKhoa, statuses, methods, batDau, ketThuc,
								maNhanVien, hienTai);
					}

					@Override protected void done() {
						if (phien != phienTimHoaDon || !txtLocHoaDon.isShowing()) return;
						try {
							hienKetQuaHoaDon(get());
						} catch (InterruptedException ex) {
							Thread.currentThread().interrupt();
						} catch (java.util.concurrent.ExecutionException ex) {
							bienDoiLoiTimHoaDon(ex.getCause());
						}
					}
				}.execute();
				return true;
			}
			hienKetQuaHoaDon(hoaDonDAO.layDanhSachHoaDon(tuKhoa, statuses, methods, tuNgay, denNgay,
					maNhanVien, hienTai));
		} catch (IllegalArgumentException ex) {
			bienDoiLoiTimHoaDon(ex);
			if (tuDong) {
				return false;
			}
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Ngày lọc không hợp lệ", JOptionPane.WARNING_MESSAGE);
			return false;
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Không thể tải danh sách hóa đơn.\n" + ex.getMessage(), "Lỗi",
					JOptionPane.ERROR_MESSAGE);
			ex.printStackTrace();
			return false;
		}
		return true;
	}

	private void bienDoiLoiTimHoaDon(Throwable ex) {
		String loi = ex == null ? null : ex.getMessage();
		dateHint.setText(loi == null ? "Không thể tìm hóa đơn." : loi);
		dateHint.setForeground(new Color(170, 60, 40));
		txtLocHoaDon.setToolTipText(loi == null ? "Không thể tìm hóa đơn." : loi);
	}

	private void hienKetQuaHoaDon(List<HoaDonHienThi> ketQua) {
		dateHint.setText(GOI_Y_NGAY_LOC);
		dateHint.setForeground(new Color(110, 116, 124));
		txtLocHoaDon.setToolTipText("Tìm theo mã hóa đơn hoặc tên khách hàng");
		modelHoaDon.setRowCount(0);
		for (HoaDonHienThi hoaDon : ketQua) {
			String thoiGian = hoaDon.getNgayLap() == null ? "—"
					: hoaDon.getNgayLap().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
			modelHoaDon.addRow(new Object[] { hoaDon.getMaHD(), thoiGian, hoaDon.getTenKhachHang(),
					hoaDon.getTongTruocGiam(), hoaDon.getTienUuDai(), hoaDon.getThanhTien(),
					hoaDon.getPhuongThucTT(), hoaDon.getTrangThai() });
		}
		capNhatKichThuocBangHoaDon();
	}


	// ================= TẠO HÓA ĐƠN =================

	private JTable taoBangBanHang(DefaultTableModel model) {
		return new JTable(model) {
			@Override
			public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
				Component cell = super.prepareRenderer(renderer, row, column);
				boolean duocChon = isRowSelected(row);
				cell.setFont(getFont().deriveFont(duocChon ? Font.BOLD : Font.PLAIN));
				cell.setForeground(duocChon ? Color.BLACK : getForeground());
				cell.setBackground(duocChon ? VANG : getBackground());
				return cell;
			}
		};
	}

	private final List<BanTam> hoaDonTam;

	record BanTam(LocalDateTime lucLuu, String maNhanVien, List<LapHoaDonPosPanel.DongBan> dongHang,
			KhachHang khach, UuDai uuDai, boolean tuDong, java.util.Map<String,String> uuDaiSanPham) {
		@Override
		public String toString() {
			return lucLuu.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")) + " · "
					+ (khach == null ? "Khách lẻ" : khach.getHoTen()) + " · " + dongHang.size() + " dòng";
		}
	}

	private JButton nutMoTam;
	void moBanTamTuTrangChu() {
		if (nutMoTam != null && Util.PhienDangNhap.coQuyen("HOA_DON_TAO")) nutMoTam.doClick();
	}

	private void hienTaoHoaDon(boolean hienNutQuayLai) {
		Util.PhienDangNhap.yeuCau("HOA_DON_TAO");
		NhanVien nv = nhanVienHienTai();
		LapHoaDonPosPanel pos = new LapHoaDonPosPanel(new NghiepVuPOS(), nv.getMaNV(), nv.getHoTen(),
				doiKichThuocAnh("search.png", 22, 22));
		posDangMo = pos;
		JPanel trang = new JPanel(new BorderLayout());
		JPanel thanhTren = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
		JButton quayLai = taoNutPhu("← Quay về danh sách hóa đơn");
		JButton luuTam = taoNutChinh("Lưu tạm", VANG);
		JButton moTam = taoNutPhu("Mở hóa đơn tạm");
		nutMoTam = moTam;
		JButton taoMoi = taoNutChinh("+ Tạo hóa đơn mới", VANG);
		quayLai.addActionListener(e -> {
			if (xuLyGioDangNhap(pos))
				hienDanhSachHoaDon();
		});
		luuTam.addActionListener(e -> {
			if (pos.gio.isEmpty()) {
				pos.bao("Giỏ hàng chưa có sản phẩm.");
				return;
			}
			luuTamGio(pos);
			xoaTrangThaiGio(pos);
			pos.bao("Đã lưu tạm trong phiên làm việc.");
		});
		taoMoi.addActionListener(e -> {
			if (xuLyGioDangNhap(pos))
				xoaTrangThaiGio(pos);
		});
		moTam.addActionListener(e -> {
			List<BanTam> cuaToi = hoaDonTam.stream().filter(t -> t.maNhanVien().equals(pos.maNhanVien)).toList();
			if (cuaToi.isEmpty()) {
				pos.bao("Bạn chưa có hóa đơn tạm trong phiên làm việc này.");
				return;
			}
			JList<BanTam> dsTam = new JList<>(cuaToi.toArray(BanTam[]::new));
			dsTam.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
			dsTam.setFont(new Font("Segoe UI",Font.PLAIN,18));
			dsTam.setFixedCellHeight(48);
			dsTam.setSelectionBackground(VANG);
			dsTam.setSelectionForeground(Color.BLACK);
			dsTam.setSelectedIndex(cuaToi.size()-1);
			JScrollPane cuonTam = new JScrollPane(dsTam);
			cuonTam.setPreferredSize(new Dimension(Math.min(720, Math.max(280,trang.getWidth()-96)),
					Math.min(380,Math.max(160,trang.getHeight()-120))));
			int luaChon = JOptionPane.showOptionDialog(trang,cuonTam,"Hóa đơn tạm",
					JOptionPane.DEFAULT_OPTION,JOptionPane.PLAIN_MESSAGE,null,new String[]{"Mở hóa đơn","Đóng"},"Mở hóa đơn");
			BanTam chon = luaChon == 0 ? dsTam.getSelectedValue() : null;
			if (chon == null || !xuLyGioDangNhap(pos))
				return;
			xoaTrangThaiGio(pos);
			pos.gio.addAll(chon.dongHang());
			pos.khachHang = chon.khach();
			pos.uuDai = chon.uuDai();
            pos.tuDongUuDai=chon.tuDong();pos.maUuDaiSanPham=chon.uuDaiSanPham();
			if (pos.khachHang != null)
				pos.khach.setText(pos.khachHang.getSoDienThoai());
			hoaDonTam.remove(chon);
			pos.veLai();
		});
		if (hienNutQuayLai) {
			thanhTren.add(quayLai);
		}

		thanhTren.add(luuTam);
		thanhTren.add(moTam);
		thanhTren.add(taoMoi);
		trang.add(thanhTren, BorderLayout.NORTH);
		trang.add(pos, BorderLayout.CENTER);
		mainContent.removeAll();
		mainContent.add(trang, BorderLayout.CENTER);
		invoiceLayout.show(invoicePages, TRANG_HOA_DON);
		mainContent.revalidate();
		mainContent.repaint();
	}

	private boolean xuLyGioDangNhap(LapHoaDonPosPanel pos) {
		if (pos.gio.isEmpty())
			return true;
		Object[] luaChon = { "Lưu tạm", "Bỏ giỏ", "Ở lại" };
		int chon = JOptionPane.showOptionDialog(pos, "Bạn muốn xử lý giỏ đang nhập thế nào?", "Giỏ hàng đang nhập",
				JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, luaChon, luaChon[0]);
		if (chon == 0)
			luuTamGio(pos);
		return chon == 0 || chon == 1;
	}

	private void luuTamGio(LapHoaDonPosPanel pos) {
		hoaDonTam.add(new BanTam(LocalDateTime.now(), pos.maNhanVien, List.copyOf(pos.gio), pos.khachHang, pos.uuDai, pos.tuDongUuDai, java.util.Map.copyOf(pos.maUuDaiSanPham)));
	}

	private void xoaTrangThaiGio(LapHoaDonPosPanel pos) {
		pos.gio.clear();
		pos.dongChon = -1;
		pos.khachHang = null;
		pos.uuDai = null;
        pos.tuDongUuDai=true;pos.maUuDaiSanPham=java.util.Map.of();
		pos.khach.setText("");
		pos.sanPham.setText("");
		pos.veLai();
		pos.sanPham.requestFocusInWindow();
	}

	private void dinhDangCotTien(JTable table, int... cols) {

		DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
			@Override
			protected void setValue(Object value) {
				if (value instanceof Number)
					setText(String.format("%,.0f", ((Number) value).doubleValue()));
				else
					super.setValue(value);
			}
		};

		r.setHorizontalAlignment(SwingConstants.RIGHT);

		for (int c : cols) {
			table.getColumnModel().getColumn(c).setCellRenderer(r);
		}
	}

	private static NhanVien nhanVienHienTai() {
		NhanVien nv = PhienDangNhap.getNhanVien();
		if (nv == null || nv.getMaNV() == null || nv.getMaNV().isBlank()) {
			throw new IllegalStateException("Vui lòng đăng nhập trước khi mở POS.");
		}
		return nv;
	}

	private static final class NghiepVuPOS implements LapHoaDonPosPanel.NghiepVu {
		private final SanPhamDAO sanPhamDAO = new SanPhamDAO();
		private final KhachHangDAO khachHangDAO = new KhachHangDAO();
		private final UuDaiDAO uuDaiDAO = new UuDaiDAO();
		private final HoaDonController hoaDonController = new HoaDonController();

		@Override
		public List<LapHoaDonPosPanel.MatHang> timSanPham(String tuKhoa) throws SQLException {
			SanPham khopMa = sanPhamDAO.timTheoMa(tuKhoa);
			if (khopMa != null) {
				return khopMa.isTrangThaiSanPham() ? List.of(chuyen(khopMa)) : List.of();
			}
			return sanPhamDAO.timTheoTen(tuKhoa).stream().filter(SanPham::isTrangThaiSanPham)
					.limit(30).map(this::chuyen).toList();
		}

		private boolean dangBan(SanPham sp) {
			return sp.isTrangThaiSanPham() && sp.getSoLuongTon() > 0;
		}

		private LapHoaDonPosPanel.MatHang chuyen(SanPham sp) {
			if (sp.getSoLuongTon() > 0 && (sp.getGiaBan() == null || sp.getPhanTramThue() == null)) {
				throw new IllegalStateException("Sản phẩm " + sp.getMaSP() + " thiếu cấu hình giá hoặc VAT.");
			}
			return new LapHoaDonPosPanel.MatHang(sp.getMaSP(), sp.getTenSP(), sp.getGiaBan(), sp.getPhanTramThue(),
					sp.getSoLuongTon(), sp.isQuanLySerial(), sp.getDanhMuc()==null?null:sp.getDanhMuc().getMaDM());
		}

		@Override
		public KhachHang timKhachHang(String tuKhoa) throws SQLException {
			return tuKhoa.matches("[0-9]+") ? khachHangDAO.timTheoSoDienThoai(tuKhoa) : khachHangDAO.timTheoMa(tuKhoa);
		}

		@Override
		public DTO.DuLieuUuDai taiUuDai(KhachHang kh) throws SQLException {
            return new UuDaiController().taiChoKhach(kh);
        }

		@Override
		public String thanhToan(LapHoaDonPosPanel.DuThao duThao) throws SQLException {
			docVaKiemTraHoaDon(duThao);
			Window cha = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
			JDialog hopThoai = new JDialog(cha, "Thanh toán hóa đơn", Dialog.ModalityType.APPLICATION_MODAL);
			hopThoai.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			String[] maDaLuu = { null };
			HoaDon[] hoaDonDaLuu = { null };
			hopThoai.setContentPane(new ThanhToanUI(duThao.tongDaHienThi(), (phuongThuc, tienKhachTra) -> {
				try {
					HoaDon hoaDon = docVaKiemTraHoaDon(duThao);
					maDaLuu[0] = hoaDonController.xacNhanVaLuuHoaDon(hoaDon, phuongThuc, tienKhachTra);
					hoaDonDaLuu[0] = hoaDon;
					return true;
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(hopThoai, ex.getMessage(), "Chưa lưu hóa đơn",
							JOptionPane.ERROR_MESSAGE);
					return false;
				}
			}, hopThoai::dispose));
			CuaSoHoaDon.datCoHopThoai(hopThoai, cha, 1000, 740, true);
			hopThoai.setVisible(true);

			if (hoaDonDaLuu[0] != null) {
				try {
					new InHoaDonUI(cha, hoaDonDaLuu[0]).setVisible(true);
				} catch (RuntimeException ex) {
					JOptionPane.showMessageDialog(cha, "Hóa đơn " + maDaLuu[0] + " đã lưu, nhưng không mở được bản in.",
							"Xem trước hóa đơn", JOptionPane.WARNING_MESSAGE);
				}
			}

			return maDaLuu[0];
		}

		@Override
		public String nhanDatCoc(LapHoaDonPosPanel.DuThao duThao) throws SQLException {
			new DAO.HoaDonDAO().xuLyCocHetHan();
			HoaDon hd = docVaKiemTraHoaDon(duThao, true);
			if (hd.getKhachHang() == null)
				throw new IllegalArgumentException("Hãy chọn khách hàng trước khi nhận cọc.");
			Window cha = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
			BigDecimal tong = hd.getTongTien();
			var ketQua = moNhanCoc(cha, hd, hoaDonController);
			if (ketQua == null) return null;
			HoaDon daLuu = ketQua.hoaDon();
			JOptionPane.showMessageDialog(cha,
					"Mã đơn: " + daLuu.getMaHD() + "\n"
					+ "Đã cọc: " + daLuu.getTienDatCoc().stripTrailingZeros().toPlainString() + " VNĐ\n"
					+ "Còn lại: " + daLuu.tinhTienConLaiSauCoc().stripTrailingZeros().toPlainString() + " VNĐ\n"
					+ "Giữ hàng đến: " + ketQua.hanGiuHang().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + "\n"
					+ "Sau hạn giữ hàng, khách được hoàn toàn bộ tiền cọc.",
					"Xác nhận đã nhận cọc", JOptionPane.INFORMATION_MESSAGE);
			return daLuu.getMaHD();
		}

		private HoaDon docVaKiemTraHoaDon(LapHoaDonPosPanel.DuThao duThao) throws SQLException {
			return docVaKiemTraHoaDon(duThao, false);
		}

		private HoaDon docVaKiemTraHoaDon(LapHoaDonPosPanel.DuThao duThao, boolean datCoc) throws SQLException {
			NhanVien nv = nhanVienHienTai();
			if (!nv.getMaNV().equals(duThao.maNhanVien())) {
				throw new IllegalStateException("Phiên thu ngân đã thay đổi. Vui lòng mở lại POS.");
			}
			KhachHang kh = duThao.maKhachHang() == null ? null : khachHangDAO.timTheoMa(duThao.maKhachHang());
			UuDai ud = duThao.maUuDai() == null ? null : uuDaiDAO.timTheoMa(duThao.maUuDai());
			if ((duThao.maKhachHang() != null && kh == null) || (duThao.maUuDai() != null && ud == null)) {
				throw new IllegalStateException("Khách hàng hoặc ưu đãi đã thay đổi. Kiểm tra lại giỏ hàng.");
			}
			HoaDon hoaDon = new HoaDon(null, LocalDateTime.now(), null, null, BigDecimal.ZERO,
					BigDecimal.ZERO, nv, kh, ud, null);
			for (LapHoaDonPosPanel.DongBan dong : duThao.dongHang()) {
				SanPham sp = sanPhamDAO.timTheoMa(dong.matHang().ma());
				if (sp == null || !dangBan(sp) || sp.getSoLuongTon() < dong.soLuong()) {
					throw new IllegalStateException(
							"Sản phẩm " + dong.matHang().ma() + " đã ngừng bán hoặc thiếu tồn kho.");
				}
				LapHoaDonPosPanel.MatHang moi = chuyen(sp);
				if (moi.giaGomVat().compareTo(dong.matHang().giaGomVat()) != 0
						|| moi.thueSuat().compareTo(dong.matHang().thueSuat()) != 0
						|| moi.quanLySerial() != dong.matHang().quanLySerial()) {
					throw new IllegalStateException("Thông tin " + moi.ma() + " đã đổi. Xóa dòng và quét lại.");
				}
				ChiTietHoaDon ct = new ChiTietHoaDon(hoaDon, sp, dong.soLuong(), moi.giaGomVat(), moi.thueSuat());
				if (!datCoc) ct.ganSerial(dong.serial());
				hoaDon.themChiTiet(ct);
			}
			UuDaiController uu = new UuDaiController();
            uu.chonThuCong(hoaDon,uu.taiChoKhach(kh),duThao.maUuDaiSanPham(),duThao.maUuDai(),LocalDateTime.now());
            if (hoaDonController.tinhTienHoaDon(hoaDon).compareTo(duThao.tongDaHienThi()) != 0) {
				throw new IllegalStateException("Tổng tiền đã đổi. Kiểm tra lại giá và ưu đãi.");
			}
			return hoaDon;
		}
	}

	public static void main(String[] args) {
		UI.main(args);
	}


	private static DAO.HoaDonDAO.ThongTinCoc moNhanCoc(Window cha, HoaDon hd, HoaDonController controller) {
		BigDecimal tong = hd.getTongTien();
		BigDecimal muc = HoaDonController.cocToiThieu(tong);
		JDialog hop = new JDialog(cha, "Thanh toán tiền cọc", Dialog.ModalityType.APPLICATION_MODAL);
		hop.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		JPanel trang = new JPanel(new BorderLayout());
		JPanel dau = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
		dau.add(new JLabel("Tổng đơn " + tienCocHienThi(tong) + "   ·   Cọc tối thiểu 20%: " + tienCocHienThi(muc)));
		dau.add(new JLabel("Tiền cọc (đồng)"));
		JTextField nhap = new JTextField(muc.toPlainString(), 12);
		dau.add(nhap);
		trang.add(dau, BorderLayout.NORTH);
		JPanel than = new JPanel(new BorderLayout());
		trang.add(than);
		var ketQua = new java.util.concurrent.atomic.AtomicReference<DAO.HoaDonDAO.ThongTinCoc>();
		Runnable capNhat = () -> {
			than.removeAll();
			try {
				BigDecimal coc = new BigDecimal(nhap.getText().strip());
				if (coc.compareTo(muc)<0 || coc.compareTo(tong)>=0 || coc.stripTrailingZeros().scale()>0)
					throw new NumberFormatException();
				than.add(new JLabel("Còn lại khi giao hàng: " + tienCocHienThi(HoaDon.tinhTienConLaiSauCoc(tong, coc))), BorderLayout.NORTH);
				than.add(new ThanhToanUI(coc, (pt, tienDua) -> {
					try {
						String ref = null;
						if (!"Tiền mặt".equals(pt)) {
							ref = JOptionPane.showInputDialog(hop, "Mã giao dịch chuyển khoản");
							if (ref == null) return false;
						}
						ketQua.set(controller.nhanDatCoc(hd, coc, pt, ref));
						return true;
					} catch (Exception ex) {
						JOptionPane.showMessageDialog(hop, ex.getMessage());
						return false;
					}
				}, hop::dispose));
			} catch (NumberFormatException ex) {
				than.add(new JLabel("Nhập số đồng nguyên từ mức cọc tối thiểu đến dưới tổng đơn.", SwingConstants.CENTER));
			}
			than.revalidate();
			than.repaint();
		};
		nhap.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			public void insertUpdate(javax.swing.event.DocumentEvent e) { capNhat.run(); }
			public void removeUpdate(javax.swing.event.DocumentEvent e) { capNhat.run(); }
			public void changedUpdate(javax.swing.event.DocumentEvent e) { capNhat.run(); }
		});
		capNhat.run();
		hop.setContentPane(trang);
		CuaSoHoaDon.datCoHopThoai(hop, cha, 1040, 760, true);
		hop.setVisible(true);
		return ketQua.get();
	}

	private static String tienCocHienThi(BigDecimal tien) {
		return java.text.NumberFormat.getNumberInstance(java.util.Locale.forLanguageTag("vi-VN"))
				.format(tien) + " VNĐ";
	}

	@FunctionalInterface
	private interface LuuThanhToanCoc<T> {
		T luu(String phuongThuc, BigDecimal tienDua, String thamChieu) throws SQLException;
	}

	private static JPanel taoTheTienCoc(String tieuDe, BigDecimal soTien, boolean noiBat) {
		JPanel the = new JPanel(new BorderLayout(0, 3));
		the.setBackground(noiBat ? new Color(255, 226, 122) : Color.WHITE);
		the.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(221, 225, 230)),
				BorderFactory.createEmptyBorder(8, 12, 8, 12)));
		JLabel nhan = new JLabel(tieuDe);
		nhan.setFont(new Font("Segoe UI", Font.BOLD, 16));
		JLabel tien = new JLabel(tienCocHienThi(soTien));
		tien.setFont(new Font("Segoe UI", Font.BOLD, 23));
		the.add(nhan, BorderLayout.NORTH);
		the.add(tien, BorderLayout.CENTER);
		return the;
	}

	private static <T> T moThanhToanCoc(Window cha, String tieuDe, BigDecimal canThu,
			BigDecimal tongDon, BigDecimal daCoc, LuuThanhToanCoc<T> xuLy) {
		JDialog hop = new JDialog(cha, tieuDe, Dialog.ModalityType.APPLICATION_MODAL);
		hop.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		java.util.concurrent.atomic.AtomicReference<T> ketQua = new java.util.concurrent.atomic.AtomicReference<>();
		JPanel noiDung = new JPanel(new BorderLayout());
		JPanel tomTat = CuaSoHoaDon.luoiCoGian(3, 10, 620);
		tomTat.setBorder(BorderFactory.createEmptyBorder(12, 20, 0, 20));
		tomTat.add(taoTheTienCoc("Tổng đơn", tongDon, false));
		tomTat.add(taoTheTienCoc("Đã cọc", daCoc, false));
		tomTat.add(taoTheTienCoc("Còn phải thu", canThu, true));
		noiDung.add(tomTat, BorderLayout.NORTH);
		noiDung.add(new ThanhToanUI(canThu, (pt, tienDua) -> {
			try {
				String thamChieu = null;
				if (!"Tiền mặt".equals(pt)) {
					thamChieu = JOptionPane.showInputDialog(hop, "Mã giao dịch ngân hàng đã đối chiếu");
					if (thamChieu == null) return false;
				}
				ketQua.set(xuLy.luu(pt, tienDua, thamChieu));
                return ketQua.get() != null;
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(hop, ex.getMessage(), "Chưa lưu giao dịch", JOptionPane.ERROR_MESSAGE);
				return false;
			}
		}, hop::dispose), BorderLayout.CENTER);
		hop.setContentPane(noiDung);
		CuaSoHoaDon.datCoHopThoai(hop, cha, 1000, 740, true);
		hop.setVisible(true);
		return ketQua.get();
	}

	private record GiaoDichCocUI(String phuongThuc, String thamChieu, BigDecimal soTien) { }

	private static GiaoDichCocUI nhapGiaoDichCoc(Component cha, String tieuDe, BigDecimal soTien, boolean choNhap) {
		JTextField tien = new JTextField(choNhap ? "" : soTien.stripTrailingZeros().toPlainString());
		tien.setEditable(choNhap);
		JComboBox<String> pt = new JComboBox<>(new String[]{"Tiền mặt", "Chuyển khoản"});
		JTextField thamChieu = new JTextField();
		JPanel form = new JPanel(new GridLayout(0, 1, 4, 4));
		form.add(new JLabel(choNhap ? "Số tiền cọc (nhập bằng chữ số)" : "Số tiền (đồng)"));
		form.add(tien);
		form.add(new JLabel("Phương thức"));
		form.add(pt);
		form.add(new JLabel("Mã giao dịch (bắt buộc khi chuyển khoản)"));
		form.add(thamChieu);
		form.add(new JLabel("Chỉ xác nhận khi bạn đã thực hiện giao dịch tiền."));
		if (JOptionPane.showConfirmDialog(cha, form, tieuDe, JOptionPane.OK_CANCEL_OPTION)
				!= JOptionPane.OK_OPTION) return null;
		BigDecimal giaTri;
		try { giaTri = new BigDecimal(tien.getText().trim()); }
		catch (NumberFormatException ex) { throw new IllegalArgumentException("Số tiền không hợp lệ."); }
		return new GiaoDichCocUI((String) pt.getSelectedItem(), thamChieu.getText(), giaTri);
	}

	private void xuLyDonCocDaChon() {
		int row = tblHoaDon.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Chọn hóa đơn đặt cọc cần xử lý.");
			return;
		}
		String ma = modelHoaDon.getValueAt(tblHoaDon.convertRowIndexToModel(row), 0).toString();
		xuLyDonCoc(ma);
	}

	private void xuLyDonCoc(String ma) {
		try {
			var data = hoaDonController.xemDatCoc(ma);
			HoaDon hd = data.hoaDon();
			String tieuDe = "Đơn " + ma + " · " + hd.getTrangThai();
			String nv = nhanVienHienTai().getMaNV();
			if ("Đã đặt cọc".equals(hd.getTrangThai())) {
				BigDecimal conLai = hd.tinhTienConLaiSauCoc();
				String thongTin = "Tổng đơn: " + tienCocHienThi(hd.getTongTien())
						+ "   ·   Đã cọc: " + tienCocHienThi(hd.getTienDatCoc())
						+ "   ·   Còn phải thu: " + tienCocHienThi(conLai);
				String han = data.hanGiuHang().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
				if (JOptionPane.showConfirmDialog(this,
						"Đơn: " + ma + "\n" + thongTin + "\nHạn giữ hàng: " + han
								+ "\nChuyển sang thanh toán phần còn lại?",
						"Giao hàng và thu phần còn lại", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION)
					return;
				java.util.Map<String, List<String>> serial = new java.util.LinkedHashMap<>();
				HoaDon daThu = moThanhToanCoc(SwingUtilities.getWindowAncestor(this),
						"Thu phần còn lại · " + ma, conLai, hd.getTongTien(), hd.getTienDatCoc(),
						(pt, tienDua, thamChieu) -> {
for (ChiTietHoaDon ct : hd.getDsChiTiet()) {
					String maSP = ct.getSanPham().getMaSP();
					SanPham sp = new SanPhamDAO().timTheoMa(maSP);
					if (sp == null) throw new IllegalStateException("Không tìm thấy sản phẩm " + maSP);
					if (!sp.isQuanLySerial() || serial.containsKey(maSP)) continue;
					List<String> ds = LapHoaDonPosPanel.quetSerial(this, sp.getTenSP(),
							ct.getSoLuong(), List.of());
					if (ds == null) return null;
					serial.put(maSP, ds);
				}
				return hoaDonController.thuTienDatCoc(ma, nv, pt, tienDua, thamChieu, serial);
                    });
				if (daThu == null) return;
				loadHoaDon(txtLocHoaDon.getText());
				try {
					new InHoaDonUI(SwingUtilities.getWindowAncestor(this), daThu).setVisible(true);
				} catch (RuntimeException ex) {
					JOptionPane.showMessageDialog(this, "Đã lưu thanh toán. Có thể mở lại hóa đơn để in.");
				}
			} else if ("Quá hạn – chờ hoàn cọc".equals(hd.getTrangThai())) {
				GiaoDichCocUI gd = nhapGiaoDichCoc(this, "Hoàn toàn bộ tiền cọc · " + ma, hd.getTienDatCoc(), false);
				if (gd == null) return;
				hoaDonController.ghiNhanHoanCoc(ma, nv, gd.phuongThuc(), gd.thamChieu());
				JOptionPane.showMessageDialog(this, "Đã ghi nhận hoàn cọc cho " + ma);
				loadHoaDon(txtLocHoaDon.getText());
			} else {
				JOptionPane.showMessageDialog(this, tieuDe);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Xử lý đặt cọc", JOptionPane.WARNING_MESSAGE);
		}
	}

	private static final class LapHoaDonPosPanel extends JPanel {
		public interface NghiepVu {
			List<MatHang> timSanPham(String maHoacTen) throws Exception;

			KhachHang timKhachHang(String soDienThoaiHoacMa) throws Exception;

			DTO.DuLieuUuDai taiUuDai(KhachHang kh) throws Exception;

			// Trả mã hóa đơn sau khi lưu thành công. Trả null nếu khách hủy thanh toán.
			// Kiểm tra lại giá, tồn kho, ưu đãi và serial trước khi commit.
			String thanhToan(DuThao duThao) throws Exception;
			String nhanDatCoc(DuThao duThao) throws Exception;
		}

		public record MatHang(String ma, String ten, BigDecimal giaGomVat, BigDecimal thueSuat, int ton,
				boolean quanLySerial, String maDanhMuc) {
			@Override
			public String toString() {
				return ma + " · " + ten + (ton <= 0 ? " · Hết hàng" : "");
			}
		}

		public record DongBan(MatHang matHang, int soLuong, List<String> serial) {
			public DongBan {
				serial = List.copyOf(serial);
			}
		}

		public record DuThao(LocalDateTime ngayGioDuKien, String maNhanVien, String maKhachHang, String maUuDai,
				List<DongBan> dongHang, BigDecimal tongDaHienThi, java.util.Map<String,String> maUuDaiSanPham) {
			public DuThao {
				dongHang = List.copyOf(dongHang);maUuDaiSanPham=java.util.Map.copyOf(maUuDaiSanPham);
			}
		}

		private static final Color VANG = new Color(255, 226, 122);
		private static final Color VANG_NHAT = new Color(255, 245, 201);
		private static final Color NEN = new Color(246, 247, 250);
		private static final int[] COT = { 30, 14, 16, 19, 15, 6 };
		private final NghiepVu nghiepVu;
		private final String maNhanVien;
		private final String tenNhanVien;
		private final UuDaiController uuDaiController = new UuDaiController();
		private final HoaDonController tinhTienController = new HoaDonController();
		private final List<DongBan> gio = new ArrayList<>();
		private final JPanel bang = new JPanel();
		private final JPanel tomTat = new JPanel();
		private final JPanel xemTruocSanPham = doc(Color.WHITE);
		private MatHang hangDangXem;

		private final JTextField sanPham = new JTextField();
		private final JTextField khach = new JTextField();
		private final JLabel thongTinKhach = label("Khách lẻ", 19, true);
		private final JLabel diemKhachHang = label("", 15, false);
		private final JLabel thongTinUuDai = label("Chưa áp dụng", 16, false);
		private final JLabel thongTinLap = label("", 16, false);
		private final JLabel canhBao = label("", 15, true);
		private final JButton thanhToan = nut("Thanh toán", true);
		private final JCheckBox cheDoDatCoc = new JCheckBox("Đặt cọc giữ hàng");
		private KhachHang khachHang;
		private UuDai uuDai;
        private boolean tuDongUuDai=true, dangTinhUuDai;
        private java.util.Map<String,String> maUuDaiSanPham=java.util.Map.of();
        private DTO.PhuongAnUuDai phuongAn;
        private DTO.DuLieuUuDai duLieuUuDai;
        private int phienTinh;
        private SwingWorker<DTO.PhuongAnUuDai,Void> workerUuDai;
        private DTO.PhuongAnUuDai tinhPhuongAn(HoaDon hd,DTO.DuLieuUuDai data,boolean tuDong,
                java.util.Map<String,String> ma,String maHD) {
            return tuDong?uuDaiController.timTotNhat(hd,data,LocalDateTime.now())
                    :uuDaiController.chonThuCong(hd,data,ma,maHD,LocalDateTime.now());
        }
		private BigDecimal tong = BigDecimal.ZERO;
		private int dongChon = -1;

		public LapHoaDonPosPanel(NghiepVu nghiepVu, String maNhanVien, String tenNhanVien, Icon iconTimKiem) {
			this.nghiepVu = Objects.requireNonNull(nghiepVu);
			this.maNhanVien = Objects.requireNonNull(maNhanVien);
			this.tenNhanVien = Objects.requireNonNull(tenNhanVien);
			setLayout(new BorderLayout(14, 14));
			setBackground(NEN);
			setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

			JPanel dau = doc(NEN);
			JPanel tieuDe = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
			tieuDe.setOpaque(false);
			JLabel thuongHieu = label("UltraMart", 27, true);
			thuongHieu.setForeground(new Color(226, 91, 0));
			tieuDe.add(thuongHieu);
			tieuDe.add(label("   |   Lập hóa đơn", 27, true));
			tieuDe.setAlignmentX(Component.LEFT_ALIGNMENT);
			dau.add(tieuDe);
			dau.add(Box.createVerticalStrut(6));
			dau.add(thongTinLap);
			add(dau, BorderLayout.NORTH);

			JPanel trai = new JPanel(new BorderLayout(0, 12));
			trai.setOpaque(false);
			JPanel traSanPham = the();
			JPanel oQuet = new JPanel(new BorderLayout(8, 0));
			oQuet.setOpaque(false);
			sanPham.setFont(new Font("Segoe UI", Font.PLAIN, 19));
			sanPham.setPreferredSize(new Dimension(240, 40));
			sanPham.setToolTipText("Nhập mã hoặc tên sản phẩm rồi nhấn Enter để xem thông tin");
			sanPham.addActionListener(e -> {
				if (hangDangXem == null)
					timSanPhamDeXem();
				else
					themMatHangDangXem();
			});
			sanPham.getDocument().addDocumentListener(new DocumentListener() {
				@Override
				public void insertUpdate(DocumentEvent e) {
					henGoiY();
				}

				@Override
				public void removeUpdate(DocumentEvent e) {
					henGoiY();
				}

				@Override
				public void changedUpdate(DocumentEvent e) {
					henGoiY();
				}
			});
			JButton timSanPham = nut(iconTimKiem == null ? "Tìm" : "", false);
			timSanPham.setIcon(iconTimKiem);
			timSanPham.setPreferredSize(new Dimension(48, 40));
			timSanPham.setToolTipText("Tìm sản phẩm");
			timSanPham.getAccessibleContext().setAccessibleName("Tìm sản phẩm");
			timSanPham.addActionListener(e -> timSanPhamDeXem());
			oQuet.add(sanPham);
			oQuet.add(timSanPham, BorderLayout.EAST);
			traSanPham.add(label("Nhập mã hoặc tên sản phẩm", 17, true), BorderLayout.NORTH);
			traSanPham.add(oQuet);
			xemTruocSanPham.setVisible(false);
			traSanPham.add(xemTruocSanPham, BorderLayout.SOUTH);
			trai.add(traSanPham, BorderLayout.NORTH);

			JPanel gioHang = the();
			JPanel dauGio = new JPanel(new BorderLayout());
			dauGio.setOpaque(false);
			dauGio.add(label("Giỏ hàng", 22, true));
			JButton xoaHet = nut("Xóa tất cả", false);
			xoaHet.addActionListener(e -> {
				if (!gio.isEmpty() && JOptionPane.showConfirmDialog(this, "Xóa toàn bộ giỏ hàng?", "Xác nhận",
						JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
					gio.clear();
					dongChon = -1;
					veLai();
				}
			});
			dauGio.add(xoaHet, BorderLayout.EAST);
			gioHang.add(dauGio, BorderLayout.NORTH);
			bang.setLayout(new BorderLayout());
			bang.setBackground(Color.WHITE);
			JScrollPane scrollGio = new JScrollPane(bang);
			scrollGio.setBorder(null);
			scrollGio.getVerticalScrollBar().setUnitIncrement(40);
			gioHang.add(scrollGio);
			trai.add(gioHang);

			JPanel phai = doc(NEN);
			JPanel theKhach = the();
			theKhach.add(label("Khách hàng", 21, true), BorderLayout.NORTH);
			JPanel timKhach = new JPanel(new BorderLayout(6, 0));
			timKhach.setAlignmentX(Component.LEFT_ALIGNMENT);
			timKhach.setOpaque(false);
			timKhach.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
			khach.setFont(new Font("Segoe UI", Font.PLAIN, 16));
			khach.setPreferredSize(new Dimension(180, 30));
			khach.setMinimumSize(new Dimension(80, 30));
			khach.setToolTipText("Số điện thoại hoặc mã khách hàng");
			khach.addActionListener(e -> timKhachHang());
			JButton tim = nut("Tìm kiếm", true);
			tim.addActionListener(e -> timKhachHang());
			tim.setPreferredSize(new Dimension(70, 30));
			tim.setText("Tìm");
			timKhach.add(khach, BorderLayout.CENTER);
			timKhach.add(tim, BorderLayout.EAST);
			JPanel noiDungKhach = doc(Color.WHITE);
			thongTinKhach.setAlignmentX(Component.LEFT_ALIGNMENT);
			noiDungKhach.add(label("Số điện thoại hoặc Mã KH", 15, false));
			noiDungKhach.add(timKhach);
			noiDungKhach.add(Box.createVerticalStrut(8));
			noiDungKhach.add(thongTinKhach);
			noiDungKhach.add(diemKhachHang);
			theKhach.add(noiDungKhach);
			themThe(phai, gonTheoNoiDung(theKhach));

			JPanel theUuDai = the();
			theUuDai.add(label("Ưu đãi", 21, true), BorderLayout.NORTH);
			theUuDai.add(thongTinUuDai);
			JPanel nutUuDai = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
			nutUuDai.setOpaque(false);
			JButton chon = nut("Đổi ưu đãi", true);
			chon.addActionListener(e -> chonUuDai());
			JButton bo = nut("Áp dụng tốt nhất", true);
			bo.addActionListener(e -> {
                tuDongUuDai=true;maUuDaiSanPham=java.util.Map.of();uuDai=null;veLai();
            });
			nutUuDai.add(chon);
			nutUuDai.add(bo);
			theUuDai.add(nutUuDai, BorderLayout.SOUTH);
			themThe(phai, gonTheoNoiDung(theUuDai));

			JPanel theTien = the();
			theTien.add(label("Thanh toán", 21, true), BorderLayout.NORTH);
			tomTat.setLayout(new BoxLayout(tomTat, BoxLayout.Y_AXIS));
			tomTat.setOpaque(false);
			theTien.add(tomTat);
			JPanel cuoi = doc(Color.WHITE);
			canhBao.setForeground(new Color(152, 78, 0));
			cuoi.add(canhBao);
			cuoi.add(Box.createVerticalStrut(8));
			thanhToan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
			thanhToan.addActionListener(e -> thanhToan());
			cheDoDatCoc.setOpaque(false);
			cheDoDatCoc.setFont(new Font("Segoe UI", Font.BOLD, 16));
			cheDoDatCoc.addActionListener(e -> veLai());
			cuoi.add(cheDoDatCoc);
			cuoi.add(Box.createVerticalStrut(6));
			cuoi.add(thanhToan);
			theTien.add(cuoi, BorderLayout.SOUTH);
			themThe(phai, theTien);

			JScrollPane scrollPhai = new JScrollPane(phai);
			scrollPhai.setBorder(null);
			scrollPhai.getVerticalScrollBar().setUnitIncrement(40);

			trai.setMinimumSize(new Dimension(0, 0));
			scrollPhai.setMinimumSize(new Dimension(0, 0));

			JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, trai, scrollPhai);

			split.setBorder(null);
			split.setDividerSize(8);
			split.setResizeWeight(0.70);
			split.setEnabled(false); // Không cho kéo vạch chia cột

			add(split, BorderLayout.CENTER);
			Runnable canHaiCot = () -> {
				int rong = split.getWidth() - split.getDividerSize();
				if (rong <= 0) return;
				int rongCotPhai = Math.max((int) (rong * 0.30), Math.min(325, rong / 2));
				split.setDividerLocation(rong - rongCotPhai);
			};
			split.addComponentListener(new java.awt.event.ComponentAdapter() {
				@Override public void componentResized(java.awt.event.ComponentEvent e) {
					canHaiCot.run();
				}
			});
			SwingUtilities.invokeLater(canHaiCot);
			veLai();
		}

		private void xoaXemTruocSanPham() {
			hangDangXem = null;
			xemTruocSanPham.removeAll();
			xemTruocSanPham.setVisible(false);
			revalidate();
			repaint();
		}

		private int phienTim;
		private final javax.swing.Timer goiY = new javax.swing.Timer(240, e -> timSanPhamDeXem());
		private void henGoiY() {
			phienTim++;
			goiY.stop();
			xoaXemTruocSanPham();
			if (!sanPham.getText().isBlank()) { goiY.setRepeats(false); goiY.restart(); }
		}
		private void timSanPhamDeXem() {
			goiY.stop();
			String q = sanPham.getText().strip();
			if (q.isEmpty()) return;
			int phien = ++phienTim;
			new javax.swing.SwingWorker<List<MatHang>, Void>() {
				protected List<MatHang> doInBackground() throws Exception { return nghiepVu.timSanPham(q); }
				protected void done() {
					if (phien != phienTim) return;
					try {
						List<MatHang> ds = get();
						if (ds.isEmpty()) thongBaoXemTruoc("Không tìm thấy sản phẩm đang kinh doanh.");
						else hienThiXemTruoc(ds);
					} catch (Exception ex) { thongBaoXemTruoc("Không tải được sản phẩm."); }
				}
			}.execute();
		}

		private void thongBaoXemTruoc(String noiDung) {
			xoaXemTruocSanPham();
			xemTruocSanPham.add(label(noiDung, 16, false));
			xemTruocSanPham.setVisible(true);
			revalidate();
			repaint();
		}

		private void hienThiXemTruoc(List<MatHang> ketQua) {
			xoaXemTruocSanPham();

			JPanel hangCanTrai = new JPanel(new java.awt.GridBagLayout());
			hangCanTrai.setOpaque(false);
			hangCanTrai.setAlignmentX(Component.LEFT_ALIGNMENT);
			JPanel cumXemTruoc = new JPanel(new BorderLayout(0, 8));
			cumXemTruoc.setBackground(Color.WHITE);
			cumXemTruoc.setBorder(BorderFactory.createCompoundBorder(
					BorderFactory.createLineBorder(new Color(221, 225, 230)),
					BorderFactory.createEmptyBorder(8, 10, 8, 10)));
			JPanel thongTin = new JPanel(new BorderLayout(12, 0));
			thongTin.setOpaque(false);
			thongTin.setAlignmentX(Component.LEFT_ALIGNMENT);

			if (ketQua.size() > 1) {
				JList<MatHang> chon = new JList<>(ketQua.toArray(MatHang[]::new));
				chon.setVisibleRowCount(Math.min(4, ketQua.size()));
				chon.setFixedCellHeight(32);
				chon.setFont(new Font("Segoe UI",Font.PLAIN,16));
				chon.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
				chon.setSelectionBackground(new Color(255,226,122));
				chon.setSelectionForeground(Color.BLACK);
				chon.addListSelectionListener(e -> {
					if (!e.getValueIsAdjusting() && chon.getSelectedValue()!=null)
						dienThongTinXemTruoc(thongTin,chon.getSelectedValue());
				});
				JScrollPane cuonGoiY = new JScrollPane(chon);
				cuonGoiY.setPreferredSize(new Dimension(240, chon.getVisibleRowCount() * 32 + 3));
				cuonGoiY.getVerticalScrollBar().setUnitIncrement(32);
				cumXemTruoc.add(cuonGoiY, BorderLayout.CENTER);
				chon.setSelectedIndex(0);
				chon.addMouseListener(new java.awt.event.MouseAdapter() {
					@Override public void mouseClicked(java.awt.event.MouseEvent e) {
						int dong = chon.locationToIndex(e.getPoint());
						if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2 && dong >= 0
								&& chon.getCellBounds(dong, dong).contains(e.getPoint())) themMatHangDangXem();
					}
				});
			} else {
				dienThongTinXemTruoc(thongTin, ketQua.get(0));
			}
			cumXemTruoc.add(thongTin, BorderLayout.SOUTH);

			java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
			c.weightx = 1;
			c.anchor = java.awt.GridBagConstraints.WEST;
			c.insets = new Insets(6, 0, 0, 0);
			c.fill = GridBagConstraints.HORIZONTAL;
			hangCanTrai.add(cumXemTruoc, c);
			xemTruocSanPham.add(hangCanTrai);
			xemTruocSanPham.setVisible(true);
			revalidate();
			repaint();
		}

		private void dienThongTinXemTruoc(JPanel thongTin, MatHang hang) {
			hangDangXem = hang;
			thongTin.removeAll();
			JPanel noiDung = doc(Color.WHITE);
			noiDung.add(label(hang.ten() + " · " + hang.ma(), 18, true));
			boolean hetHang = hang.ton() <= 0;
			String gia = hang.giaGomVat() == null ? "Chưa cập nhật" : tien(hang.giaGomVat());
			noiDung.add(label("Giá gồm VAT: " + gia, 16, false));
			JLabel ton = label(hetHang ? "HẾT HÀNG · Tồn kho: 0" : "Tồn kho: " + hang.ton(), 16, hetHang);
			if (hetHang) ton.setForeground(new Color(174, 43, 37));
			noiDung.add(ton);
			noiDung.add(label(hang.quanLySerial() ? "Yêu cầu Serial/IMEI" : "Không yêu cầu Serial/IMEI", 16, false));
			JButton them = nut("Thêm vào giỏ", true);
			them.setEnabled(!hetHang);
			them.addActionListener(e -> themMatHangDangXem());
			JPanel cumNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
			cumNut.setOpaque(false);
			cumNut.add(them);
			thongTin.add(noiDung, BorderLayout.CENTER);
			thongTin.add(cumNut, BorderLayout.EAST);
			thongTin.revalidate();
			thongTin.repaint();
		}

		private void themMatHangDangXem() {
			MatHang hang = hangDangXem;
			if (hang == null)
				return;
			if (hang.ton() <= 0) {
				bao("Sản phẩm " + hang.ma() + " đã hết hàng.");
				return;
			}
			try {
				int viTri = -1;
				for (int i = 0; i < gio.size(); i++) {
					if (gio.get(i).matHang().ma().equals(hang.ma())) {
						viTri = i;
						break;
					}
				}
				DongBan cu = viTri < 0 ? null : gio.get(viTri);
				int soLuong = cu == null ? 1 : cu.soLuong() + 1;
				if (soLuong > hang.ton()) {
					bao("Số lượng vượt tồn kho.");
					return;
				}
				if (cu != null && cu.matHang().quanLySerial() != hang.quanLySerial()) {
					bao("Cấu hình serial đã đổi. Hãy xóa dòng cũ rồi tìm lại sản phẩm.");
					return;
				}
				List<String> serial = boSungSerial(hang, soLuong, cu == null ? List.of() : cu.serial());
				if (serial == null)
					return;
				DongBan dongMoi = new DongBan(hang, soLuong, serial);
				if (viTri < 0) {
					gio.add(dongMoi);
					dongChon = gio.size() - 1;
				} else {
					gio.set(viTri, dongMoi);
					dongChon = viTri;
				}
				sauKhiThem();
			} catch (Exception ex) {
				bao(ex.getMessage());
			}
		}

		private List<String> boSungSerial(MatHang hang, int soLuong, List<String> daNhap) {
			if (cheDoDatCoc.isSelected() || !hang.quanLySerial() || daNhap.size() >= soLuong)
				return daNhap;
			return quetSerial(this, hang.ten(), soLuong, daNhap);
		}

		private static List<String> quetSerial(Component cha, String tenHang, int soLuong, List<String> daNhap) {
			List<String> ketQua = new ArrayList<>(daNhap);
			JTextField oSerial = new JTextField(24);
			oSerial.setFont(new Font("Segoe UI", Font.PLAIN, 18));
			JLabel tienDo = label("", 16, true);
			JLabel loi = label(" ", 15, false);
			loi.setForeground(new Color(160, 55, 30));
			JPanel noiDung = doc(Color.WHITE);
			noiDung.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
			noiDung.add(label(tenHang, 20, true));
			noiDung.add(tienDo);
			noiDung.add(Box.createVerticalStrut(8));
			noiDung.add(label("Quét hoặc nhập serial, sau đó nhấn Enter", 16, false));
			noiDung.add(oSerial);
			noiDung.add(loi);
			JButton ghiNhan = nut("Ghi nhận serial", true);
			JButton huy = nut("Hủy", false);
			JDialog hop = taoHopXacNhan(cha, "Nhập Serial/IMEI", noiDung, ghiNhan, huy);
			tienDo.setText("Đã nhập " + ketQua.size() + "/" + soLuong + " serial");
			boolean[] xong = { false };
			Runnable docMa = () -> {
				String ma = oSerial.getText().trim();
				if (ma.isEmpty() || ma.length() > 100) {
					loi.setText("Nhập serial từ 1 đến 100 ký tự.");
					return;
				}
				if (ketQua.stream().anyMatch(ma::equalsIgnoreCase)) {
					loi.setText("Serial này đã có trong dòng sản phẩm.");
					oSerial.selectAll();
					return;
				}
				ketQua.add(ma);
				if (ketQua.size() == soLuong) {
					xong[0] = true;
					hop.dispose();
					return;
				}
				tienDo.setText("Đã nhập " + ketQua.size() + "/" + soLuong + " serial");
				loi.setText(" ");
				oSerial.setText("");
				oSerial.requestFocusInWindow();
			};
			ghiNhan.addActionListener(e -> docMa.run());
			oSerial.addActionListener(e -> docMa.run());
			SwingUtilities.invokeLater(oSerial::requestFocusInWindow);
			hop.setVisible(true);
			return xong[0] ? List.copyOf(ketQua) : null;
		}

		private static JDialog taoHopXacNhan(Component cha, String tieuDe, JPanel noiDung, JButton xacNhan, JButton huy) {
			JDialog hop = new JDialog(SwingUtilities.getWindowAncestor(cha), tieuDe,
					Dialog.ModalityType.APPLICATION_MODAL);
			hop.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
			nut.add(huy);
			nut.add(xacNhan);
			huy.addActionListener(e -> hop.dispose());
			hop.add(noiDung, BorderLayout.CENTER);
			hop.add(nut, BorderLayout.SOUTH);
			hop.getRootPane().setDefaultButton(xacNhan);
			hop.getRootPane().registerKeyboardAction(e -> hop.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
					JComponent.WHEN_IN_FOCUSED_WINDOW);
			hop.pack();
			CuaSoHoaDon.datCoHopThoai(hop, cha, Math.max(510, hop.getWidth()), hop.getHeight(), true);
			return hop;
		}

		private void sauKhiThem() {
			sanPham.setText("");
			veLai();
			sanPham.requestFocusInWindow();
		}

		private void timKhachHang() {
			khachHang = null;
			String q = khach.getText().trim();
			try {
				if (!q.isEmpty()) {
					khachHang = nghiepVu.timKhachHang(q);
					if (khachHang == null)
						bao("Không tìm thấy khách hàng. Tiếp tục với khách lẻ.");
				}
			} catch (Exception ex) {
				bao(ex.getMessage());
			}
			veLai();
		}

        private void chonUuDai() {
            if (gio.isEmpty()) {
                bao("Thêm sản phẩm vào giỏ trước khi chọn ưu đãi.");
                return;
            }
            capNhatTien(this::moChonUuDai);
        }

        private void moChonUuDai() {
            if (!isShowing() || duLieuUuDai == null) return;
            HoaDon hd=duLieuHoaDon();
            ChonUuDaiDialog dialog=new ChonUuDaiDialog(this,uuDaiController,hd,duLieuUuDai,phuongAn);
            dialog.setVisible(true);
            DTO.PhuongAnUuDai chon=dialog.getKetQua();
            if(chon!=null){tuDongUuDai=false;maUuDaiSanPham=chon.maTheoSanPham();uuDai=chon.theoHoaDon();veLai();}
        }

		private void doiSoLuong(int i, int sl) {
			DongBan d = gio.get(i);
			if (sl < 1 || sl > d.matHang().ton()) {
				bao("Số lượng phải từ 1 đến " + d.matHang().ton());
				return;
			}
			boolean datCoc = cheDoDatCoc.isSelected();
			if (!datCoc && sl < d.serial().size()) {
				String maBo = String.join(", ", d.serial().subList(sl, d.serial().size()));
				int chon = JOptionPane.showConfirmDialog(this, "Giảm số lượng sẽ bỏ serial: " + maBo,
						"Giảm số lượng", JOptionPane.OK_CANCEL_OPTION);
				if (chon != JOptionPane.OK_OPTION) return;
			}
			List<String> serial = sl < d.serial().size() || datCoc ? d.serial().stream().limit(sl).toList()
					: sl > d.soLuong() ? boSungSerial(d.matHang(), sl, d.serial()) : d.serial();
			if (serial == null)
				return;
			gio.set(i, new DongBan(d.matHang(), sl, serial));
			dongChon = i;
			veLai();
		}

		private void nhapSerial(int i) {
			DongBan dong = gio.get(i);
			List<String> serial = SuaSerialDialog.mo(this, dong.matHang().ten(), dong.matHang().ma(),
					dong.soLuong(), dong.serial());
			if (serial == null) return;
			gio.set(i, new DongBan(dong.matHang(), dong.soLuong(), serial));
			dongChon = i;
			veLai();
		}

		private void veLai() {
			capNhatNgayLap();
			thongTinKhach.setText(
					khachHang == null ? "Khách lẻ" : khachHang.getHoTen() + " · " + khachHang.getSoDienThoai());
			diemKhachHang.setVisible(khachHang != null);
			if (khachHang != null) {
				String hang = switch (khachHang.getHangThe()) {
				case DONG -> "Đồng";
				case BAC -> "Bạc";
				case VANG -> "Vàng";
				case KIMCUONG -> "Kim cương";
				};
				diemKhachHang.setText("Điểm tích lũy: " + khachHang.getDiemTichLuy() + "  ·  Hạng thẻ: " + hang);
			} else {
				diemKhachHang.setText("");
			}
			bang.removeAll();
			JPanel danhSach = doc(Color.WHITE);
			danhSach.add(dongGio(new Color(239, 241, 245), label("Sản phẩm", 16, true), label("Giá gồm VAT", 16, true),
					label("Số lượng", 16, true), label("Số Serial/IMEI", 16, true), label("Tiền hàng", 16, true),
					label("Xóa", 15, true)));
			for (int i = 0; i < gio.size(); i++) {
				final int row = i;
				DongBan d = gio.get(i);
				Color nen = i == dongChon ? VANG_NHAT : Color.WHITE;
				JLabel ten = label(d.matHang().ten(), 16, true);
				ten.setToolTipText(d.matHang().ma() + " · " + d.matHang().ten());
				ten.addMouseListener(new java.awt.event.MouseAdapter() {
					@Override
					public void mouseClicked(java.awt.event.MouseEvent e) {
						dongChon = row;
						veLai();
					}
				});
				JPanel sl = new JPanel(new GridLayout(1, 3));
				sl.setOpaque(false);
				JButton tru = nut("−", false);
				JButton cong = nut("+", false);
				JTextField so = new JTextField(Integer.toString(d.soLuong()));
				so.setHorizontalAlignment(SwingConstants.CENTER);
				so.setFont(new Font("Segoe UI", Font.BOLD, 16));
				so.setToolTipText("Nhập số lượng và nhấn Enter để cập nhật");
				so.getAccessibleContext().setAccessibleName("Số lượng " + d.matHang().ten());
				tru.addActionListener(e -> doiSoLuong(row, d.soLuong() - 1));
				cong.addActionListener(e -> doiSoLuong(row, d.soLuong() + 1));
				so.addActionListener(e -> {
					try {
						int moi = Integer.parseInt(so.getText().strip());
						if (moi != d.soLuong()) doiSoLuong(row, moi);
					} catch (NumberFormatException ex) {
						bao("Số lượng phải là số nguyên.");
					} finally {
						so.setText(Integer.toString(d.soLuong()));
					}
				});
				sl.add(tru);
				sl.add(so);
				sl.add(cong);
				JComponent serial = label("Không yêu cầu", 15, false);
				if (d.matHang().quanLySerial() && cheDoDatCoc.isSelected()) {
					serial = label("Nhập khi giao hàng", 15, false);
				} else if (d.matHang().quanLySerial()) {
					JButton serialBtn = nut(d.soLuong() == 1 && d.serial().size() == 1 ? d.serial().get(0)
							: "Serial " + d.serial().size() + "/" + d.soLuong(), false);
					serialBtn.addActionListener(e -> nhapSerial(row));
					serial = serialBtn;
				}
				JButton xoa = nut("", false);
				xoa.setIcon(new IconNet(true));
				xoa.setToolTipText("Xóa dòng sản phẩm");
				xoa.getAccessibleContext().setAccessibleName("Xóa " + d.matHang().ten());
				xoa.addActionListener(e -> {
					gio.remove(row);
					dongChon = -1;
					veLai();
				});
				JPanel sanPhamTrongGio = doc(nen);
				sanPhamTrongGio.setOpaque(false);
				sanPhamTrongGio.add(ten);
				JLabel ma = label(d.matHang().ma(), 13, false);
				ma.setForeground(new Color(85, 92, 105));
				sanPhamTrongGio.add(ma);
				JLabel vatDong = label("VAT " + d.matHang().thueSuat().stripTrailingZeros().toPlainString()
						+ "%: " + tien(HoaDonController.tachVat(tienDong(d), d.matHang().thueSuat())), 13, false);
				vatDong.setForeground(new Color(85, 92, 105));
				sanPhamTrongGio.add(vatDong);
				danhSach.add(dongGio(nen, sanPhamTrongGio,
						label(tien(d.matHang().giaGomVat()), 15, row == dongChon), sl,
						serial, label(tien(tienDong(d)), 16, true), xoa));
			}
			bang.add(danhSach, BorderLayout.NORTH);
			bang.revalidate();
			bang.repaint();
			capNhatTien();
		}

		private void capNhatNgayLap() {
			thongTinLap.setText(
					"Ngày lập dự kiến: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
							+ "     |     Nhân viên lập: " + tenNhanVien + " (" + maNhanVien + ")");
		}

        private void capNhatTien() {
            capNhatTien(null);
        }

        private void capNhatTien(Runnable khiDaTai) {
            final int phien=++phienTinh;
            if(workerUuDai!=null)workerUuDai.cancel(true);
            dangTinhUuDai=true;thanhToan.setEnabled(false);
            thongTinUuDai.setText("Đang kiểm tra ưu đãi...");
            final HoaDon hd=duLieuHoaDon();
            final KhachHang kh=khachHang;
            final boolean tuDong=tuDongUuDai;
            final java.util.Map<String,String> ma=java.util.Map.copyOf(maUuDaiSanPham);
            final String maHD=uuDai==null?null:uuDai.getMaUD();
            workerUuDai=new SwingWorker<DTO.PhuongAnUuDai,Void>(){
                DTO.DuLieuUuDai data;boolean chonLai;String thongBao;
                protected DTO.PhuongAnUuDai doInBackground()throws Exception {
                    data=nghiepVu.taiUuDai(kh);
                    try{return tinhPhuongAn(hd,data,tuDong,ma,maHD);}
                    catch(IllegalArgumentException ex){
                        if(tuDong)throw ex;
                        chonLai=true;thongBao="Lựa chọn cũ không còn hợp lệ: "+ex.getMessage();
                        return uuDaiController.timTotNhat(hd,data,LocalDateTime.now());
                    }
                }
                protected void done(){
                    if(phien!=phienTinh||isCancelled())return;
                    dangTinhUuDai=false;
                    try{
                        phuongAn=get();duLieuUuDai=data;
                        if(chonLai)tuDongUuDai=true;
                        uuDai=phuongAn.theoHoaDon();maUuDaiSanPham=phuongAn.maTheoSanPham();
                        uuDaiController.ganPhuongAn(hd,phuongAn);hienTien(hd);
                        StringBuilder text=new StringBuilder("<html>");
                        for(var d:hd.getDsChiTiet())if(d.getUuDaiSanPham()!=null)
                            text.append(anToan(d.getSanPham().getTenSP())).append(": ")
                                .append(anToan(d.getUuDaiSanPham().getTenUD())).append("<br>");
                        if(uuDai!=null)text.append(anToan(uuDai.getTenUD())).append("<br>");
                        text.append(tuDongUuDai?"Tự động: phương án tốt nhất":"Đang dùng lựa chọn của nhân viên");
                        text.append("</html>");thongTinUuDai.setText(text.toString());
                        if(thongBao!=null)canhBao.setText(thongBao);
                    }catch(Exception ex){
                        phuongAn=null;duLieuUuDai=data;tong=BigDecimal.ZERO;thanhToan.setEnabled(false);
                        Throwable e=ex instanceof java.util.concurrent.ExecutionException?ex.getCause():ex;
                        thongTinUuDai.setText(data==null?"Không tải được ưu đãi. Nhấn Áp dụng tốt nhất để thử lại."
                                :"Chưa xác định được phương án tốt nhất. Chọn Đổi ưu đãi để chọn thủ công.");
                        canhBao.setText(e.getMessage());
                    }
                    if (khiDaTai != null && duLieuUuDai != null) {
                        SwingUtilities.invokeLater(() -> {
                            if (phien == phienTinh && isShowing()) khiDaTai.run();
                        });
                    }
                }
            };workerUuDai.execute();
        }

        private String anToan(String s){return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
        private void hienTien(HoaDon hd){
            HoaDonController.TongKetChiTiet ket=tinhTienController.tongKetChiTiet(hd.getDsChiTiet());
            tong=ket.thanhToan();tomTat.removeAll();
            dongTien("Tổng tiền chưa VAT",tinhTienController.tongTienChuaVat(ket),false);
            dongTien("Tổng VAT (đã gồm trong giá)",ket.thue(),false);
            dongTien("Tổng cộng (đã gồm VAT)",ket.tienHang(),false);
            dongTien("Giảm sản phẩm",hd.tinhGiamSanPham().negate(),false);
            dongTien("Giảm hóa đơn",hd.tinhGiamHoaDon().negate(),false);
            tomTat.add(new JSeparator());dongTien("Tổng thanh toán",tong,true);
            tomTat.revalidate();tomTat.repaint();
            int thieu=gio.stream().filter(d->d.matHang().quanLySerial()).mapToInt(d->d.soLuong()-d.serial().size()).sum();
            boolean datCoc = cheDoDatCoc.isSelected();
            thanhToan.setText(datCoc ? "Nhận cọc" : "Thanh toán");
            if (datCoc) {
                canhBao.setText(khachHang == null ? "Chọn khách hàng để nhận cọc." : "Serial nhập khi giao hàng.");
            } else {
                canhBao.setText(thieu > 0 ? "Còn thiếu " + thieu + " serial/IMEI" : " ");
            }
            thanhToan.setEnabled(!gio.isEmpty() && (datCoc ? khachHang != null : thieu == 0));
        }

		private void thanhToan() { xuLyGioHang(cheDoDatCoc.isSelected()); }

		private void xuLyGioHang(boolean datCoc) {
			try {
				if(dangTinhUuDai||phuongAn==null)return;
				if (gio.isEmpty() || !thanhToan.isEnabled()) return;
				DuThao duThao = new DuThao(LocalDateTime.now(), maNhanVien,
						khachHang == null ? null : khachHang.getMaKH(),
						uuDai == null ? null : uuDai.getMaUD(), gio, tong, maUuDaiSanPham);
				String ma = datCoc ? nghiepVu.nhanDatCoc(duThao) : nghiepVu.thanhToan(duThao);
				if (ma == null)
					return;
				gio.clear();
				dongChon = -1;
				khachHang = null;
                uuDai = null;tuDongUuDai=true;maUuDaiSanPham=java.util.Map.of();
				khach.setText("");
				veLai();
				bao((datCoc ? "Đã nhận cọc cho " : "Đã lưu hóa đơn ") + ma);
			} catch (Exception ex) {
				bao(ex.getMessage());
			}
		}

		private BigDecimal tienDong(DongBan d) {
			return HoaDonController.tinhThanhTien(d.matHang().giaGomVat(), d.soLuong());
		}

		// Chuyển giỏ sang Entity. Controller kiểm tra điều kiện; Entity tính các khoản tiền.
		private HoaDon duLieuHoaDon() {
			HoaDon hd = new HoaDon(null, LocalDateTime.now(), null, null,
					BigDecimal.ZERO, BigDecimal.ZERO, null, khachHang, null, null);
			for (DongBan d : gio) {
				SanPham sp = new SanPham(d.matHang().ma(), d.matHang().ten(), BigDecimal.ZERO,
                    d.matHang().ton(), null, true, null,
                    d.matHang().maDanhMuc()==null?null:new Entity.DanhMucSanPham(d.matHang().maDanhMuc(),null,null,null,null),
                    null, d.matHang().quanLySerial());
				hd.themChiTiet(new ChiTietHoaDon(hd, sp, d.soLuong(), d.matHang().giaGomVat(),
						d.matHang().thueSuat()));
			}
			return hd;
		}

		private void dongTien(String ten, BigDecimal soTien, boolean dam) {
			JPanel p = new JPanel(new BorderLayout(8, 0));
			p.setOpaque(false);
			p.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
			p.add(label(ten, dam ? 17 : 15, dam));
			p.add(label(tien(soTien), dam ? 22 : 16, true), BorderLayout.EAST);
			tomTat.add(p);
		}

		private JPanel dongGio(Color nen, Component... cells) {
			JPanel p = new JPanel(new GridBagLayout());
			p.setBackground(nen);
			p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(225, 229, 234)));
			boolean laDongHang = cells[0] instanceof JPanel;
			int caoDong = laDongHang ? Math.max(88, cells[0].getPreferredSize().height + 12) : 48;
			p.setMaximumSize(new Dimension(Integer.MAX_VALUE, caoDong + 1));
			for (int i = 0; i < cells.length; i++) {
				JPanel o = new JPanel(new BorderLayout());
				o.setOpaque(false);
				o.setPreferredSize(new Dimension(COT[i] * 7, caoDong));
				o.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
				o.add(cells[i]);
				GridBagConstraints c = new GridBagConstraints();
				c.gridx = i;
				c.weightx = COT[i];
				c.fill = GridBagConstraints.BOTH;
				p.add(o, c);
			}
			return p;
		}

		private static JPanel gonTheoNoiDung(JPanel the) {
			JPanel khung = new JPanel(new BorderLayout()) {
				@Override
				public Dimension getMaximumSize() {
					return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
				}
			};
			khung.setOpaque(false);
			khung.add(the, BorderLayout.CENTER);
			return khung;
		}

		private static void themThe(JPanel cot, JPanel the) {
			the.setAlignmentX(Component.LEFT_ALIGNMENT);
			cot.add(the);
			cot.add(Box.createVerticalStrut(12));
		}

		private static JPanel doc(Color nen) {
			JPanel p = new JPanel();
			p.setBackground(nen);
			p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
			return p;
		}

		private static JPanel the() {
			JPanel p = new JPanel(new BorderLayout(8, 10));
			p.setBackground(Color.WHITE);
			p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
			return p;
		}

		private static JLabel label(String s, int size, boolean dam) {
			JLabel l = new JLabel(s);
			l.setFont(new Font("Segoe UI", dam ? Font.BOLD : Font.PLAIN, size));
			l.setForeground(Color.BLACK);
			return l;
		}

		private static JButton nut(String s, boolean chinh) {
			JButton b = chinh ? new JButton(s) {
				@Override
				protected void paintComponent(Graphics g) {
					Color nen = !isEnabled() ? new Color(239, 232, 202) : getModel().isPressed() ? VANG.darker() : VANG;
					g.setColor(nen);
					g.fillRect(0, 0, getWidth(), getHeight());
					super.paintComponent(g);
				}
			} : new JButton(s);
			if (chinh) {
				b.setContentAreaFilled(false);
				b.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
				b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			}
			b.setFont(new Font("Segoe UI", Font.BOLD, 15));
			b.setMargin(new Insets(5, 5, 5, 5));
			b.setBackground(chinh ? VANG : Color.WHITE);
			b.setForeground(Color.BLACK);
			b.setOpaque(!chinh);
			return b;
		}

		private static String tien(BigDecimal n) {
			return java.text.NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(n) + " VNĐ";
		}

		private void bao(String s) {
			JOptionPane.showMessageDialog(this, s == null ? "Thao tác thất bại." : s);
		}

		private record IconNet(boolean thungRac) implements Icon {
			@Override
			public int getIconWidth() {
				return 20;
			}

			@Override
			public int getIconHeight() {
				return 20;
			}

			@Override
			public void paintIcon(Component c, Graphics g, int x, int y) {
				Graphics2D a = (Graphics2D) g.create();
				a.translate(x, y);
				a.setColor(Color.BLACK);
				a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				if (thungRac) {
					a.drawRoundRect(5, 6, 10, 11, 2, 2);
					a.drawLine(3, 5, 17, 5);
					a.drawLine(8, 3, 12, 3);
					a.drawLine(8, 8, 8, 14);
					a.drawLine(11, 8, 11, 14);
				} else {
					for (int i : new int[] { 2, 5, 6, 9, 12, 14, 17 })
						a.drawLine(i, 4, i, 15);
				}
				a.dispose();
			}
		}
	}
}

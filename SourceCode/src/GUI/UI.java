
package GUI;

import java.awt.BorderLayout;
import java.awt.AWTEvent;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Dialog;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.awt.event.WindowEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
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
import Util.PhienDangNhap;

public class UI extends JFrame {
	private final java.util.List<TaoHoaDonUI.BanTam> hoaDonTamTrongPhien = new java.util.ArrayList<>();

	private static final String FONT_SCALED_PROPERTY = "ultramart.fontScaled";
	private static final String SCALE_LISTENER_PROPERTY = "ultramart.scaleListenerInstalled";
	private static boolean dialogScaleListenerInstalled;

	// ================= MÀU SẮC =================

	private final Color NEN_MENU = new Color(238, 240, 243);
	private final Color NEN_CHINH = new Color(247, 248, 250);
	private final Color VANG = new Color(255, 226, 122);
	private final Color HOVER = new Color(255, 235, 170);
	private final Color CHU = new Color(45, 45, 45);

	// ================= THÀNH PHẦN GIAO DIỆN =================

	private JPanel sidebar;
	private JPanel header;
	private final JPanel hangDauTrang = new JPanel(new CardLayout());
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

		Dimension manHinh = Toolkit.getDefaultToolkit().getScreenSize();
		setMinimumSize(new Dimension(Math.min(760,manHinh.width),Math.min(520,manHinh.height)));
		javax.swing.Timer doiCo = new javax.swing.Timer(120, e -> scaleComponentTree(getContentPane()));
		doiCo.setRepeats(false);
		addComponentListener(new java.awt.event.ComponentAdapter() {
			public void componentResized(java.awt.event.ComponentEvent e) { doiCo.restart(); }
		});
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLayout(new BorderLayout());

		getContentPane().setBackground(NEN_CHINH);

		taoSidebar();
		taoKhuVucChinh();

		add(sidebar, BorderLayout.WEST);
		add(contentPanel, BorderLayout.CENTER);

		caiDatPhongToCuaSo();

		setLocationRelativeTo(null);
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		setResizable(true);
	}

	/** Tăng cỡ chữ trên toàn cây giao diện, kể cả các trang được tạo sau đó. */
	static void apDungCaiThienHienThi(Component goc) {
		scaleComponentTree(goc);
		caiDatPhongToCuaSo();
	}

	/**
	 * Hộp thoại được phóng chữ và nới kích thước, không đổi chữ của màn hình gọi
	 * nó.
	 */
	static void caiDatPhongToCuaSo() {
		if (!dialogScaleListenerInstalled) {
			dialogScaleListenerInstalled = true;
			Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
				@Override
				public void eventDispatched(AWTEvent event) {
					if (!(event instanceof WindowEvent))
						return;
					WindowEvent windowEvent = (WindowEvent) event;
					if (windowEvent.getID() != WindowEvent.WINDOW_OPENED
							|| !(windowEvent.getWindow() instanceof Dialog))
						return;
					Dialog dialog = (Dialog) windowEvent.getWindow();
					if (dialog instanceof javax.swing.JDialog hop
							&& Boolean.TRUE.equals(hop.getRootPane().getClientProperty("ultramart.kichThuocRieng"))) {
						return;
					}
					SwingUtilities.invokeLater(() -> {
						scaleComponentTree(dialog);
						Dimension current = dialog.getSize();
						dialog.pack();
						Dimension packed = dialog.getSize();
						Component cha = dialog.getOwner() == null ? dialog : dialog.getOwner();
						Rectangle screen = CuaSoHoaDon.vungLamViec(cha);
						if (dialog instanceof javax.swing.JDialog hop
								&& (packed.width > screen.width || packed.height > screen.height)) {
							Container noiDung = hop.getContentPane();
							Dimension can = noiDung.getPreferredSize();
							hop.setContentPane(CuaSoHoaDon.cuonNoiDung(noiDung, can.width, can.height));
						}
						CuaSoHoaDon.gioiHanTrongManHinh(dialog, cha, screen,
								Math.max(current.width, packed.width), Math.max(current.height, packed.height));
					});
				}
			}, AWTEvent.WINDOW_EVENT_MASK);
		}
	}

	private static void scaleComponentTree(Component component) {
		if (component instanceof JComponent) {
			JComponent swingComponent = (JComponent) component;
			Font font = (Font) swingComponent.getClientProperty(FONT_SCALED_PROPERTY);
			if (font == null) {
				font = swingComponent.getFont();
				if (font != null) swingComponent.putClientProperty(FONT_SCALED_PROPERTY,font);
			}
			java.awt.Window owner = SwingUtilities.getWindowAncestor(component);
			if (font != null) {
				int w = owner == null ? 1280 : owner.getWidth();
				float scale = Math.max(0.95f,Math.min(1.2f,w / 1280f));
				int size = Math.max(12,Math.round(font.getSize2D()*scale));
				if (swingComponent.getFont().getSize()!=size) swingComponent.setFont(font.deriveFont((float)size));
			}
			if (swingComponent instanceof javax.swing.JButton nut && "Xem chi tiết".equalsIgnoreCase(nut.getText())
					&& !Boolean.TRUE.equals(nut.getClientProperty("ultramart.giuKieuNut"))) {
				nut.setUI(new javax.swing.plaf.basic.BasicButtonUI());
				nut.setBackground(new Color(255,226,122)); nut.setForeground(Color.BLACK);
				nut.setOpaque(true); nut.setContentAreaFilled(true);
			}
		}

		if (component instanceof Container) {
			Container container = (Container) component;
			if (container instanceof JComponent) {
				JComponent swingContainer = (JComponent) container;
				if (!Boolean.TRUE.equals(swingContainer.getClientProperty(SCALE_LISTENER_PROPERTY))) {
					swingContainer.putClientProperty(SCALE_LISTENER_PROPERTY, Boolean.TRUE);
					container.addContainerListener(new ContainerAdapter() {
						@Override
						public void componentAdded(ContainerEvent event) {
							scaleComponentTree(event.getChild());
							container.revalidate();
							container.repaint();
						}
					});
				}
			}
			for (Component child : container.getComponents()) {
				scaleComponentTree(child);
			}
		}
	}

	// ================= ĐỌC ẢNH =================

	private ImageIcon docAnh(String tenAnh) {

		if (tenAnh == null || tenAnh.isEmpty()) {
			return null;
		}

		File duongDan = new File(tenAnh);
		if (duongDan.isAbsolute() && duongDan.isFile()) {
			return new ImageIcon(duongDan.getAbsolutePath());
		}

		// Tìm thư mục images từ thư mục chạy và các thư mục cha. Điều này giữ icon
		// hoạt động khi IDE chạy ứng dụng với working directory khác thư mục project.
		File thuMuc = new File(System.getProperty("user.dir", "."));
		for (int i = 0; thuMuc != null && i < 8; i++, thuMuc = thuMuc.getParentFile()) {
			File file = new File(new File(thuMuc, "images"), tenAnh);
			if (file.isFile()) {
				return new ImageIcon(file.getAbsolutePath());
			}
			File sourceCode = new File(new File(thuMuc, "SourceCode/images"), tenAnh);
			if (sourceCode.isFile()) {
				return new ImageIcon(sourceCode.getAbsolutePath());
			}
		}

		try {
			thuMuc = new File(getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
			if (thuMuc.isFile())
				thuMuc = thuMuc.getParentFile();
			for (int i = 0; thuMuc != null && i < 5; i++, thuMuc = thuMuc.getParentFile()) {
				File file = new File(new File(thuMuc, "images"), tenAnh);
				if (file.isFile())
					return new ImageIcon(file.getAbsolutePath());
			}
		} catch (Exception ignored) {
			// Tiếp tục thử ảnh đóng gói trong classpath bên dưới.
		}

		URL url = getClass().getResource(tenAnh.startsWith("/") ? tenAnh : "/images/" + tenAnh);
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

		double tyLe = Math.min((double) rongToiDa / rongGoc, (double) caoToiDa / caoGoc);

		int rongMoi = Math.max(1, (int) (rongGoc * tyLe));
		int caoMoi = Math.max(1, (int) (caoGoc * tyLe));

		Image image = icon.getImage().getScaledInstance(rongMoi, caoMoi, Image.SCALE_SMOOTH);

		return new ImageIcon(image);
	}

	// ================= SIDEBAR =================

	private void taoSidebar() {

		sidebar = new JPanel(new BorderLayout());

		
		sidebar.setMinimumSize(new Dimension(65, 0));
		sidebar.setBackground(NEN_MENU);

		// ---------- Logo ----------

		header = new JPanel(new BorderLayout());

		
		header.setBackground(NEN_MENU);

		ImageIcon logoIcon = doiKichThuocAnh("logo.png", 120, 95);

		if (logoIcon != null) {

			logo = new JLabel(logoIcon);

		} else {

			logo = new JLabel("<html><center>" + "<font color='#FF8C00' size='6'><b>U</b></font>"
					+ "<br><b>Ultramart</b>" + "</center></html>", SwingConstants.CENTER);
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
		taoMenu("▣", "giohang.png", "Nhà cung cấp");
		taoMenu("▤", "hoadon.png", "Hóa đơn");
		JButton quickInvoice = taoNutMenu("", "", "Tạo hóa đơn");
		quickInvoice.setText("Tạo hóa đơn");
		quickInvoice.setIcon(GiaoDienChung.iconDauCong(18));
		quickInvoice.setIconTextGap(12);
		quickInvoice.setToolTipText("Mở màn hình tạo hóa đơn mới");
		quickInvoice.addActionListener(event -> {
			moLapHoaDonNhanh();
			chonMenu(quickInvoice);
		});
		if (PhienDangNhap.duocMoTrang("Lập hóa đơn")) menuPanel.add(quickInvoice);
		taoMenu("♙", "nhanvien.png", "Nhân viên");
		taoMenu("◷", "calam.png", "Ca làm");
		taoMenu("◔", "thongke.png", "Báo cáo");
		taoMenu("%", "voucher.png", "Ưu đãi");
		taoMenu("♟", "khachhang.png", "Khách hàng");
		taoMenu("↔", "doitra.png", "Đổi Trả");

		chonMenu((JButton) menuPanel.getComponent(0));

		// ---------- Menu phía dưới ----------

		bottomPanel = new JPanel(new BorderLayout());
		bottomPanel.setBackground(NEN_MENU);
		bottomPanel.setBorder(new EmptyBorder(6, 7, 8, 7));

		javax.swing.JPopupMenu menuTaiKhoan = new javax.swing.JPopupMenu();
		javax.swing.JMenuItem btnHuongDan = taoMucTaiKhoan("Hướng dẫn", "huongdan.png");
		javax.swing.JMenuItem btnThongTin = taoMucTaiKhoan("Thông tin ứng dụng", "xemchitiet.png");
		javax.swing.JMenuItem btnDoiMatKhau = taoMucTaiKhoan("Đổi mật khẩu", "doimk.png");
		javax.swing.JMenuItem btnDangXuat = taoMucTaiKhoan("Đăng xuất", "dangxuat.png");
		btnDangXuat.setForeground(new Color(161, 44, 38));
		menuTaiKhoan.add(btnHuongDan);
		menuTaiKhoan.add(btnThongTin);
		menuTaiKhoan.add(btnDoiMatKhau);
		menuTaiKhoan.addSeparator();
		menuTaiKhoan.add(btnDangXuat);

		JButton nutTaiKhoan = taoNutTaiKhoan(menuTaiKhoan);
		String nhanDayDu = nutTaiKhoan.getText();
		bottomPanel.add(nutTaiKhoan, BorderLayout.CENTER);

		// ---------- Hướng dẫn ----------

		btnHuongDan.addActionListener(e -> moHuongDan());
		btnThongTin.addActionListener(e -> moThongTinUngDung());

		// ---------- Đổi mật khẩu ----------

		btnDoiMatKhau.addActionListener(e -> xuLyDoiMatKhau());

		// ---------- Đăng xuất ----------

		btnDangXuat.addActionListener(e -> {

			int luaChon = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn đăng xuất?", "Xác nhận đăng xuất",
					JOptionPane.YES_NO_OPTION);

			if (luaChon == JOptionPane.YES_OPTION) {

				new DangNhapController().dangXuat();

				dispose();

				new DangNhapGUI().setVisible(true);
			}
		});

		sidebar.add(header, BorderLayout.NORTH);
		javax.swing.JScrollPane cuonMenu = new javax.swing.JScrollPane(menuPanel,
				javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
				javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		cuonMenu.setBorder(null);
		cuonMenu.getVerticalScrollBar().setUnitIncrement(20);
		sidebar.add(cuonMenu, BorderLayout.CENTER);
		sidebar.add(bottomPanel, BorderLayout.SOUTH);

		// Đo theo nhãn tài khoản và các nút, kể cả khi danh sách cần cuộn.
		int rongNoiDung = Math.max(bottomPanel.getPreferredSize().width, header.getPreferredSize().width);
		for (Component item : menuPanel.getComponents()) {
			JButton button = (JButton) item;
			rongNoiDung = Math.max(rongNoiDung, button.getUI().getPreferredSize(button).width
					+ cuonMenu.getVerticalScrollBar().getPreferredSize().width);
		}
		final int rongMacDinh = rongNoiDung + 6;
		final int[] rongMo = {rongMacDinh};
		sidebar.setPreferredSize(new Dimension(rongMacDinh, 0));
		header.setPreferredSize(new Dimension(rongMacDinh, 105));
		JPanel mepKeo = new JPanel();
		mepKeo.setBackground(NEN_MENU);
		mepKeo.setPreferredSize(new Dimension(6, 0));
		mepKeo.setCursor(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR));
		mepKeo.setToolTipText("Kéo để chỉnh chiều rộng · Nhấp đúp để vừa nội dung");
		sidebar.add(mepKeo, BorderLayout.EAST);
		MouseAdapter keo = new MouseAdapter() {
			private int viTriDau, rongBanDau;

			@Override public void mousePressed(MouseEvent e) {
				viTriDau = e.getXOnScreen();
				rongBanDau = sidebar.getWidth();
			}

			@Override public void mouseDragged(MouseEvent e) {
				if (thuGon) return;
				int rong = rongBanDau + e.getXOnScreen() - viTriDau;
				rongMo[0] = Math.max(rongMacDinh, Math.min(rong, getContentPane().getWidth() / 2));
				sidebar.setPreferredSize(new Dimension(rongMo[0], 0));
				sidebar.revalidate();
			}

			@Override public void mouseClicked(MouseEvent e) {
				if (!thuGon && e.getClickCount() == 2) {
					rongMo[0] = rongMacDinh;
					sidebar.setPreferredSize(new Dimension(rongMacDinh, 0));
					sidebar.revalidate();
				}
			}
		};
		mepKeo.addMouseListener(keo);
		mepKeo.addMouseMotionListener(keo);

		// ---------- Sự kiện thu gọn menu ----------

		btnThuGon.addActionListener(e -> {

			thuGon = !thuGon;

			int rong = thuGon ? 65 : rongMo[0];
			mepKeo.setVisible(!thuGon);

			sidebar.setPreferredSize(new Dimension(rong, 0));
			header.setPreferredSize(new Dimension(rong, 105));

			logo.setVisible(!thuGon);

			capNhatMenuThuGon(menuPanel, rong);
			menuTaiKhoan.setVisible(false);
			nutTaiKhoan.setText(thuGon ? "" : nhanDayDu);
			nutTaiKhoan.setHorizontalAlignment(thuGon ? SwingConstants.CENTER : SwingConstants.LEFT);

			sidebar.revalidate();
			sidebar.repaint();

			revalidate();
		});
	}

	private void moThongTinUngDung() {
		javax.swing.JDialog hopThoai = new javax.swing.JDialog(this, "Thông tin ứng dụng",
				Dialog.ModalityType.APPLICATION_MODAL);
		hopThoai.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
		JPanel noiDung = new JPanel(new BorderLayout(0, 18));
		noiDung.setBackground(Color.WHITE);
		noiDung.setBorder(new EmptyBorder(22, 24, 18, 24));

		JPanel dauTrang = new JPanel(new BorderLayout(16, 0));
		dauTrang.setOpaque(false);
		ImageIcon bieuTuong = doiKichThuocAnh("logo.png", 110, 80);
		if (bieuTuong != null) dauTrang.add(new JLabel(bieuTuong), BorderLayout.WEST);
		JPanel gioiThieu = new JPanel();
		gioiThieu.setOpaque(false);
		gioiThieu.setLayout(new BoxLayout(gioiThieu, BoxLayout.Y_AXIS));
		JLabel ten = new JLabel("UltraMart");
		ten.setFont(ten.getFont().deriveFont(Font.BOLD, 29f));
		ten.setForeground(new Color(194, 68, 0));
		gioiThieu.add(ten);
		gioiThieu.add(new JLabel("Hệ thống quản lý siêu thị điện máy"));
		gioiThieu.add(Box.createVerticalStrut(7));
		gioiThieu.add(new JLabel("<html>Hỗ trợ bán hàng, đặt cọc, đổi trả<br>và theo dõi hoạt động cửa hàng.</html>"));
		dauTrang.add(gioiThieu, BorderLayout.CENTER);
		noiDung.add(dauTrang, BorderLayout.NORTH);

		JPanel thongTin = new JPanel(new BorderLayout(0, 10));
		thongTin.setOpaque(false);
		thongTin.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(221, 226, 232)),
				new EmptyBorder(14, 0, 14, 0)));
		JPanel doAn = new JPanel(new GridLayout(0, 2, 8, 8));
		doAn.setOpaque(false);
		doAn.add(new JLabel("Phiên bản"));
		doAn.add(new JLabel("1.0.0"));
		doAn.add(new JLabel("Nhóm phát triển"));
		doAn.add(new JLabel("Nhóm 04 · DHKTPM20A"));
		doAn.add(new JLabel("Môn học"));
		doAn.add(new JLabel("Phát triển ứng dụng"));
		thongTin.add(doAn, BorderLayout.NORTH);
		thongTin.add(new JLabel("<html><b>Thành viên</b><br>Phạm Nguyễn Vĩnh Thụy<br>"
				+ "Phạm Thị My<br>Đào Thị Thanh Loan<br>Trần Huỳnh Trân</html>"), BorderLayout.CENTER);
		noiDung.add(thongTin, BorderLayout.CENTER);

		JPanel thaoTac = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));
		thaoTac.setOpaque(false);
		JButton huongDan = new JButton("Hướng dẫn sử dụng");
		huongDan.addActionListener(e -> moHuongDan());
		JButton chiTiet = new JButton("Chi tiết hệ thống");
		chiTiet.addActionListener(e -> JOptionPane.showMessageDialog(hopThoai,
				"Java đang chạy: " + System.getProperty("java.version")
						+ "\nHệ điều hành: " + System.getProperty("os.name")
						+ "\nGiao diện: Java Swing\nCơ sở dữ liệu: Microsoft SQL Server",
				"Chi tiết hệ thống", JOptionPane.INFORMATION_MESSAGE));
		JButton dong = new JButton("Đóng");
		GiaoDienChung.apDungNutVang(dong);
		dong.addActionListener(e -> hopThoai.dispose());
		thaoTac.add(huongDan);
		thaoTac.add(chiTiet);
		thaoTac.add(dong);
		noiDung.add(thaoTac, BorderLayout.SOUTH);
		hopThoai.setContentPane(noiDung);
		hopThoai.getRootPane().setDefaultButton(dong);
		hopThoai.getRootPane().registerKeyboardAction(e -> hopThoai.dispose(),
				javax.swing.KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
		hopThoai.pack();
		hopThoai.setLocationRelativeTo(this);
		hopThoai.setVisible(true);
	}

	private void moHuongDan() {
		Path tepTuongDoi = Path.of("HuongDan_UltraMart", "index.html");
		try {
			Path tep = tepTuongDoi.toAbsolutePath();
			if (!Files.isRegularFile(tep)) {
				Path viTriChuongTrinh = Path.of(UI.class.getProtectionDomain().getCodeSource().getLocation().toURI());
				// Eclipse chạy từ bin. Khi đóng gói, thư mục hướng dẫn có thể đặt cạnh tệp JAR.
				tep = viTriChuongTrinh.resolveSibling(tepTuongDoi);
			}
			if (!Files.isRegularFile(tep)) {
				JOptionPane.showMessageDialog(this, "Hãy đặt thư mục HuongDan_UltraMart cạnh thư mục src hoặc cạnh tệp JAR.",
						"Thiếu tệp hướng dẫn", JOptionPane.WARNING_MESSAGE);
				return;
			}
			if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
				JOptionPane.showMessageDialog(this, "Mở tệp hướng dẫn trong trình duyệt:\n" + tep,
						"Hướng dẫn sử dụng", JOptionPane.INFORMATION_MESSAGE);
				return;
			}
			Desktop.getDesktop().browse(tep.toUri());
		} catch (IOException | URISyntaxException | SecurityException ex) {
			JOptionPane.showMessageDialog(this, "Không mở được trang hướng dẫn. " + ex.getMessage(),
					"Hướng dẫn sử dụng", JOptionPane.WARNING_MESSAGE);
		}
	}

	private javax.swing.JMenuItem taoMucTaiKhoan(String ten, String tepAnh) {
		javax.swing.JMenuItem muc = new javax.swing.JMenuItem(ten, doiKichThuocAnh(tepAnh, 18, 18));
		muc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
		muc.setIconTextGap(9);
		muc.setBorder(new EmptyBorder(8, 10, 8, 16));
		return muc;
	}

	private JButton taoNutTaiKhoan(javax.swing.JPopupMenu menuTaiKhoan) {
		TaiKhoan taiKhoan = PhienDangNhap.getTaiKhoan();
		String ten = taiKhoan != null && taiKhoan.getNhanVien() != null
				? taiKhoan.getNhanVien().getHoTen() : "Chưa đăng nhập";
		String vaiTro = taiKhoan != null && taiKhoan.getVaiTro() != null
				? taiKhoan.getVaiTro().getTenHienThi() : "";
		String thongTin = vaiTro.isEmpty() ? ten : ten + " · " + vaiTro;
		String nhan = "<html><div style='width:78px'><b>" + thoatHtml(ten)
				+ "</b><br><span style='color:#606775'>" + thoatHtml(vaiTro) + "</span></div></html>";
		ImageIcon avatar = doiKichThuocAnh("user.png", 23, 23);
		JButton nut = new JButton(nhan, avatar);
		if (avatar == null) {
			nut.setIcon(javax.swing.UIManager.getIcon("FileView.computerIcon"));
		}
		nut.setUI(new javax.swing.plaf.basic.BasicButtonUI());
		nut.setHorizontalAlignment(SwingConstants.LEFT);
		nut.setIconTextGap(7);
		nut.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		nut.setBackground(Color.WHITE);
		nut.setForeground(new Color(36, 42, 50));
		nut.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(212, 217, 224)),
				new EmptyBorder(6, 7, 6, 7)));
		nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		nut.setToolTipText(thongTin);
		nut.getAccessibleContext().setAccessibleName("Menu tài khoản · " + thongTin);
		nut.addActionListener(e -> {
			if (menuTaiKhoan.isVisible()) {
				menuTaiKhoan.setVisible(false);
			} else {
				menuTaiKhoan.show(nut, 0, -menuTaiKhoan.getPreferredSize().height - 4);
			}
		});
		return nut;
	}

	private static String thoatHtml(String text) {
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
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

		int ketQua = JOptionPane.showConfirmDialog(this, form, "Đổi mật khẩu", JOptionPane.OK_CANCEL_OPTION);

		if (ketQua != JOptionPane.OK_OPTION) {
			return;
		}

		String mkCu = new String(matKhauCu.getPassword());
		String mkMoi = new String(matKhauMoi.getPassword());
		String nhapLai = new String(xacNhan.getPassword());

		if (mkMoi.length() < 8) {

			JOptionPane.showMessageDialog(this, "Mật khẩu mới phải có ít nhất 8 ký tự.", "Lỗi",
					JOptionPane.ERROR_MESSAGE);

			return;
		}

		if (!mkMoi.equals(nhapLai)) {

			JOptionPane.showMessageDialog(this, "Mật khẩu mới nhập lại không khớp.", "Lỗi", JOptionPane.ERROR_MESSAGE);

			return;
		}

		try {

			boolean thanhCong = new DangNhapController().doiMatKhau(mkCu, mkMoi);

			if (thanhCong) {

				JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công.");

			} else {

				JOptionPane.showMessageDialog(this, "Mật khẩu hiện tại không đúng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
			}

		} catch (Exception ex) {

			JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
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

			btn.setHorizontalAlignment(thuGon ? SwingConstants.CENTER : SwingConstants.LEFT);

			btn.setBorder(new EmptyBorder(0, thuGon ? 0 : 25, 0, 5));

			btn.setPreferredSize(new Dimension(rong, 39));
			btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
		}
	}

	// ================= TẠO MENU =================

	private void taoMenu(String kyTuDuPhong, String tenAnh, String ten) {

		if (!PhienDangNhap.duocMoTrang(ten)) return;
		JButton btn = taoNutMenu(kyTuDuPhong, tenAnh, ten);

		btn.addActionListener(e -> {

			if (hienThiManHinh(ten)) {
				chonMenu(btn);
			}
		});

		menuPanel.add(btn);
	}

	// ================= TẠO NÚT MENU =================

	private JButton taoNutMenu(String kyTuDuPhong, String tenAnh, String ten) {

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
					Color hoverColor = (Color) btn.getClientProperty("menuHoverColor");
					btn.setBackground(hoverColor == null ? HOVER : hoverColor);
				}
			}

			@Override
			public void mouseExited(MouseEvent e) {

				if (btn != menuDangChon) {
					btn.setBackground(menuNormalColor(btn));
				}
			}
		});

		return btn;
	}

	// ================= CHỌN MENU =================

	private void chonMenu(JButton btn) {

		if (menuDangChon != null) {
			menuDangChon.setBackground(menuNormalColor(menuDangChon));
		}

		menuDangChon = btn;

		menuDangChon.setBackground(VANG);
	}

	private Color menuNormalColor(JButton button) {
		Color normalColor = (Color) button.getClientProperty("menuNormalColor");
		return normalColor == null ? NEN_MENU : normalColor;
	}

	// ================= KHU VỰC CHÍNH =================

	private void taoKhuVucChinh() {

		contentPanel = new JPanel(new BorderLayout(0, 0));

		contentPanel.setBackground(NEN_CHINH);

		// Giảm khoảng trống viền để tăng diện tích nội dung
		contentPanel.setBorder(new EmptyBorder(6, 18, 12, 18));

		hangDauTrang.setOpaque(false);
		contentPanel.add(hangDauTrang, BorderLayout.NORTH);

		// ---------- Khu vực nội dung chính ----------

		mainContent = new JPanel(new CardLayout());

		mainContent.setOpaque(false);
		mainContent.setBorder(BorderFactory.createEmptyBorder());

		// Trang chủ tổng quan
		themTrang(taoTrangChu(), "Trang chủ");

		cacTrangDaTao.add("Trang chủ");
		hienTheTrang("Trang chủ");

		// Màn hình chưa triển khai
		placeholder = new JLabel("", SwingConstants.CENTER);

		placeholder.setFont(new Font("Arial", Font.PLAIN, 18));

		mainContent.add(placeholder, "Khác");

		

		/*
		 * KHÔNG BỌC mainContent BẰNG JScrollPane. CardLayout sẽ tự mở rộng màn hình con
		 * theo vùng hiển thị.
		 */
		contentPanel.add(mainContent, BorderLayout.CENTER);
	}

	private void themTrang(JPanel trang, String tenTrang) {
		themDauTrang(trang, tenTrang);
		mainContent.add(trang, tenTrang);
	}

	private void themDauTrang(JPanel trang, String tenTrang) {
		boolean coTimKiemChinh = switch (tenTrang) {
			case "Nhân viên", "Sản phẩm", "Ca làm", "Khách hàng", "Ưu đãi", "Đổi Trả" -> true;
			default -> false;
		};
		JComponent timKiem = coTimKiemChinh ? timThanhTimKiem(trang) : null;
		if (timKiem == null)
			return;
		Container noiCu = timKiem.getParent();
		noiCu.remove(timKiem);
		noiCu.revalidate();
		JPanel dauTrang = new JPanel(new BorderLayout());
		dauTrang.setOpaque(false);
		dauTrang.setName(tenTrang);
		java.awt.Insets leTrang = trang.getInsets();
		dauTrang.setBorder(new EmptyBorder(0, leTrang.left, 0, leTrang.right));
		dauTrang.add(timKiem, BorderLayout.CENTER);
		hangDauTrang.add(dauTrang, tenTrang);
	}

	private JComponent timThanhTimKiem(Container noiDung) {
		for (Component con : noiDung.getComponents()) {
			if (con instanceof JComponent o && Boolean.TRUE.equals(o.getClientProperty("ultramart.thanhTimKiem")))
				return o;
			if (con instanceof Container khuVuc) {
				JComponent timThay = timThanhTimKiem(khuVuc);
				if (timThay != null) return timThay;
			}
		}
		return null;
	}

	private void hienTheTrang(String tenTrang) {
		((CardLayout) mainContent.getLayout()).show(mainContent, tenTrang);
		boolean hienDauTrang = java.util.Arrays.stream(hangDauTrang.getComponents())
				.anyMatch(dauTrang -> tenTrang.equals(dauTrang.getName()));
		hangDauTrang.setVisible(hienDauTrang);
		if (hienDauTrang) {
			((CardLayout) hangDauTrang.getLayout()).show(hangDauTrang, tenTrang);
		}
		contentPanel.revalidate();
		contentPanel.repaint();
	}

	private void xoaDauTrang(String tenTrang) {
		for (Component dauTrang : hangDauTrang.getComponents()) {
			if (tenTrang.equals(dauTrang.getName())) {
				hangDauTrang.remove(dauTrang);
				return;
			}
		}
	}

	// ================= CHUYỂN MÀN HÌNH =================

	private boolean hienThiManHinh(String ten) {
		String tenTrang = ten == null ? "" : ten.trim();

		if (!PhienDangNhap.duocMoTrang(tenTrang)) {
			JOptionPane.showMessageDialog(this, "Tài khoản không có quyền mở chức năng này.", "Không đủ quyền",
					JOptionPane.WARNING_MESSAGE);
			return false;
		}

		try {
			boolean daCoTrang = cacTrangDaTao.contains(tenTrang);
			if (!daCoTrang) {
				JPanel trang = taoTrangChucNang(tenTrang);
				if (trang == null) {
					placeholder.setText("Màn hình " + tenTrang + " chưa được triển khai.");
					hienTheTrang("Khác");
					return true;
				}
				if ("Nhân viên".equals(tenTrang) || "Ca làm".equals(tenTrang) || "Báo cáo".equals(tenTrang)) {
					apDungCaiThienHienThi(trang);
				}
				themTrang(trang, tenTrang);
				cacTrangDaTao.add(tenTrang);
			}

			hienTheTrang(tenTrang);
			if (daCoTrang) taiLaiTrangDangMo();
			mainContent.revalidate();
			mainContent.repaint();
			return true;
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Không mở được màn hình " + tenTrang + ":\n" + ex.getMessage(),
					"Lỗi tải giao diện", JOptionPane.ERROR_MESSAGE);
			return false;
		}
	}

	private void moLapHoaDonNhanh() {
		if (!Util.PhienDangNhap.coQuyen("HOA_DON_TAO")) {
			JOptionPane.showMessageDialog(this, "Tài khoản không có quyền lập hóa đơn.", "Không đủ quyền",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		String tenTrang = "Lập hóa đơn";
		boolean daCoTrang = cacTrangDaTao.contains(tenTrang);
		if (!daCoTrang) {
			themTrang(new TaoHoaDonUI(true, hoaDonTamTrongPhien), tenTrang);
			cacTrangDaTao.add(tenTrang);
		}
		hienTheTrang(tenTrang);
		if (daCoTrang) taiLaiTrangDangMo();
		mainContent.revalidate();
		mainContent.repaint();
	}

	private void taiLaiTrangDangMo() {
		for (Component trang : mainContent.getComponents()) {
			if (!trang.isVisible()) continue;
			if (trang instanceof TaoHoaDonUI hoaDon) hoaDon.taiLaiKhiMoTrang();
			else if (trang instanceof TrangChuPanel trangChu) trangChu.taiDuLieu();
			else if (trang instanceof GiaoDienQuanLyUuDai uuDai) uuDai.taiDanhSach();
			else if (trang instanceof GiaoDienQuanLySanPham sanPham) sanPham.taiSanPhamTheoTuKhoa();
			else if (trang instanceof DanhMucNhaCungCapUI danhMuc) danhMuc.taiDanhSach();
			else if (trang instanceof NhanVienPanel nhanVien) nhanVien.taiDanhSach();
			else if (trang instanceof ThongKePanel baoCao) baoCao.taiBaoCao();
			else if (trang instanceof KhachHangUI khachHang) khachHang.taiDanhSach();
			else if (trang instanceof DoiTraUI doiTra) doiTra.loadHistoryIfValid();
			return;
		}
	}

	private JPanel taoTrangChucNang(String tenTrang) {
		switch (tenTrang) {
		case "Trang chủ":
			return taoTrangChu();
		case "Sản phẩm":
			return new GiaoDienQuanLySanPham();
		case "Nhà cung cấp":
			return new DanhMucNhaCungCapUI(false, this::lamMoiTrangSanPham);
		case "Hóa đơn":
			return new TaoHoaDonUI(false, hoaDonTamTrongPhien);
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
			return new DoiTraUI(PhienDangNhap.getNhanVien());
		default:
			return null;
		}
	}

	private JPanel taoTrangChu() {
		boolean quanLy = PhienDangNhap.coQuyenQuanLy();
		if (!quanLy) {
			boolean banHang = PhienDangNhap.coQuyen("HOA_DON_TAO");
			return new TrangChuPanel(banHang ? this::moLapHoaDonNhanh : null,
				banHang ? () -> {
					moLapHoaDonNhanh();
					for (Component c : mainContent.getComponents())
						if (c.isVisible() && c instanceof TaoHoaDonUI hd) hd.moBanTamTuTrangChu();
				} : () -> moTrangTuTrangChu("Khách hàng"),
				banHang ? null : () -> {
					if (moTrangTuTrangChu("Đổi Trả") instanceof DoiTraUI dt)
						dt.new TaoPhieuDialog().setVisible(true);
				});
		}
		return new TrangChuPanel(this::moLapHoaDonNhanh, quanLy ? this::moBaoCaoHomNay : null, this::moHoaDonHomNay,
				this::moChiTietHoaDonTuTrangChu, quanLy ? this::moSanPhamTuTrangChu : null);
	}

	private Component moTrangTuTrangChu(String tenTrang) {
		if (!hienThiManHinh(tenTrang))
			return null;
		for (Component nut : menuPanel.getComponents()) {
			if (nut instanceof JButton button && tenTrang.equals(button.getClientProperty("ten"))) {
				chonMenu(button);
				break;
			}
		}
		for (Component trang : mainContent.getComponents()) {
			if (trang.isVisible())
				return trang;
		}
		return null;
	}

	private void moBaoCaoHomNay() {
		if (moTrangTuTrangChu("Báo cáo") instanceof ThongKePanel baoCao) {
			baoCao.xemHomNay();
		}
	}

	private void moHoaDonHomNay() {
		if (moTrangTuTrangChu("Hóa đơn") instanceof TaoHoaDonUI hoaDon) {
			hoaDon.xemDanhSachHomNay();
		}
	}

	private void moChiTietHoaDonTuTrangChu(String maHD) {
		if (moTrangTuTrangChu("Hóa đơn") instanceof TaoHoaDonUI hoaDon) {
			hoaDon.xemChiTietTuTrangChu(maHD);
		}
	}

	private void moSanPhamTuTrangChu(String maSP) {
		if (moTrangTuTrangChu("Sản phẩm") instanceof GiaoDienQuanLySanPham sanPham) {
			sanPham.timTheoMaTuTrangChu(maSP);
		}
	}

	private void lamMoiTrangSanPham() {
		for (Component trang : mainContent.getComponents()) {
			if (trang instanceof GiaoDienQuanLySanPham) {
				mainContent.remove(trang);
				xoaDauTrang("Sản phẩm");
				cacTrangDaTao.remove("Sản phẩm");
				return;
			}
		}
	}

	// ================= CHẠY CHƯƠNG TRÌNH =================

	public static void main(String[] args) {

		SwingUtilities.invokeLater(() -> {

			try {

				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

			} catch (Exception e) {

				e.printStackTrace();
			}

			GiaoDienChung.apDungMauChon();

			new DangNhapGUI().setVisible(true);
		});
	}
}

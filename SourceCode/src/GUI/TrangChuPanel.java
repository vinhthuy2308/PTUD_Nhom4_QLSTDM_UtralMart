package GUI;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

/** Màn hình tổng quan nhanh cho trang chủ UltraMart. */
public class TrangChuPanel extends JPanel {
	private static final Color NEN = new Color(247, 248, 250);
	private static final Color CHU = new Color(42, 46, 52);
	private static final Color CHU_PHU = new Color(111, 119, 129);
	private static final Color VIEN = new Color(229, 233, 238);
	private static final Color CAM = new Color(255, 112, 31);
	private static final Color XANH = new Color(49, 181, 207);
	private static final Color LA = new Color(116, 205, 52);
	private static final Color VANG = new Color(255, 210, 77);

	private final JLabel doanhThu = new JLabel("Đang tải...");
	private final JLabel donMoi = new JLabel("—");
	private final JLabel sanPhamBan = new JLabel("—");
	private final JLabel canhBaoTon = new JLabel("—");
	private final JPanel danhSachDon = new JPanel();
	private final JPanel danhSachTon = new JPanel();
	private final JPanel danhSachTop = new JPanel();
	private final NumberFormat tienTe = NumberFormat.getNumberInstance(Locale.US);
	private final Runnable moLapHoaDonNhanh;
	private final Runnable moBaoCaoHomNay;
	private final Runnable moHoaDonHomNay;
	private final Consumer<String> moChiTietHoaDon;
	private final Consumer<String> timSanPham;
	private final Controller.ThongKeController controller;
	private final boolean theoNhanVien;
	private final Runnable thaoTacPhu;
	private final Runnable taoPhieu;

	public TrangChuPanel() {
		this(() -> {
		});
	}

	public TrangChuPanel(Runnable moLapHoaDonNhanh) {
		this(moLapHoaDonNhanh, null, null, null, null);
	}

	TrangChuPanel(Runnable moLapHoaDonNhanh, Runnable moBaoCaoHomNay, Runnable moHoaDonHomNay,
			Consumer<String> moChiTietHoaDon, Consumer<String> timSanPham) {
		this(moLapHoaDonNhanh, moBaoCaoHomNay, moHoaDonHomNay, moChiTietHoaDon, timSanPham,
				new Controller.ThongKeController());
	}

	TrangChuPanel(Runnable moLapHoaDonNhanh, Runnable moBaoCaoHomNay, Runnable moHoaDonHomNay,
			Consumer<String> moChiTietHoaDon, Consumer<String> timSanPham, Controller.ThongKeController controller) {
		this(moLapHoaDonNhanh, moBaoCaoHomNay, moHoaDonHomNay, moChiTietHoaDon, timSanPham, controller,
				false, null, null);
	}

	TrangChuPanel(Runnable moLapHoaDonNhanh, Runnable thaoTacPhu, Runnable taoPhieu) {
		this(moLapHoaDonNhanh, null, null, null, null, new Controller.ThongKeController(),
				true, thaoTacPhu, taoPhieu);
	}

	private TrangChuPanel(Runnable moLapHoaDonNhanh, Runnable moBaoCaoHomNay, Runnable moHoaDonHomNay,
			Consumer<String> moChiTietHoaDon, Consumer<String> timSanPham, Controller.ThongKeController controller,
			boolean theoNhanVien, Runnable thaoTacPhu, Runnable taoPhieu) {
		this.moLapHoaDonNhanh = moLapHoaDonNhanh;
		this.theoNhanVien = theoNhanVien;
		this.thaoTacPhu = thaoTacPhu;
		this.taoPhieu = taoPhieu;
		this.moBaoCaoHomNay = moBaoCaoHomNay;
		this.moHoaDonHomNay = moHoaDonHomNay;
		this.moChiTietHoaDon = moChiTietHoaDon;
		this.timSanPham = timSanPham;
		this.controller = controller;
		tienTe.setMinimumFractionDigits(0);
		tienTe.setMaximumFractionDigits(0);
		setLayout(new BorderLayout());
		setBackground(NEN);

		JPanel noiDung = new JPanel();
		noiDung.setLayout(new javax.swing.BoxLayout(noiDung, javax.swing.BoxLayout.Y_AXIS));
		noiDung.setBackground(NEN);
		noiDung.setBorder(new EmptyBorder(8, 2, 12, 2));
		noiDung.add(taoTieuDe());
		noiDung.add(Box.gap(16));
		noiDung.add(taoThongKe());
		noiDung.add(Box.gap(14));
		noiDung.add(taoKhuVucChiTiet());
		noiDung.add(Box.gap(8));

		JScrollPane cuon = new JScrollPane(noiDung);
		cuon.setBorder(null);
		cuon.setOpaque(false);
		cuon.getViewport().setOpaque(false);
		cuon.getVerticalScrollBar().setUnitIncrement(16);
		add(cuon, BorderLayout.CENTER);
		taiDuLieu();
	}

	private JPanel taoTieuDe() {
		JPanel p = new JPanel(new BorderLayout(12, 0));
		p.setOpaque(false);
		JLabel tieuDe = new JLabel("Tổng quan");
		tieuDe.setFont(new Font("Arial", Font.BOLD, 24));
		tieuDe.setForeground(CHU);
		JLabel ngay = new JLabel(
				LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", new Locale("vi", "VN"))));
		ngay.setFont(new Font("Arial", Font.PLAIN, 13));
		ngay.setForeground(CHU_PHU);
		JButton lamMoi = new JButton("Làm mới");
		lamMoi.setFont(new Font("Arial", Font.PLAIN, 12));
		lamMoi.setFocusPainted(false);
		lamMoi.addActionListener(e -> taiDuLieu());
		JButton lapNhanh = new JButton("Tạo hóa đơn", GiaoDienChung.iconDauCong(20)) {
			@Override public Dimension getPreferredSize() {
				Dimension tuNhien = super.getPreferredSize();
				return new Dimension(Math.max(180, tuNhien.width), Math.max(44, tuNhien.height));
			}
		};
		lapNhanh.setIconTextGap(9);
		lapNhanh.setFont(new Font("Arial", Font.BOLD, 15));
		lapNhanh.setForeground(Color.BLACK);
		lapNhanh.setBackground(new Color(255, 216, 82));
		lapNhanh.setUI(new javax.swing.plaf.basic.BasicButtonUI());
		lapNhanh.setOpaque(true);
		lapNhanh.setContentAreaFilled(true);
		lapNhanh.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(196, 151, 20), 2), new EmptyBorder(9, 16, 9, 16)));
		lapNhanh.setFocusPainted(false);
		lapNhanh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		lapNhanh.setToolTipText("Bắt đầu lập hóa đơn mới");
		Runnable taoMoi = taoPhieu == null ? moLapHoaDonNhanh : taoPhieu;
		if (taoPhieu != null) {
			lapNhanh.setText("Tạo phiếu đổi trả");
			lapNhanh.setToolTipText("Mở màn hình tạo phiếu đổi trả");
		}
		if (taoMoi != null) lapNhanh.addActionListener(e -> taoMoi.run());
		JPanel phai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		phai.setOpaque(false);
		phai.add(ngay);
		if (taoMoi != null) phai.add(lapNhanh);
		if (thaoTacPhu != null) {
			JButton nutPhu = new JButton(taoPhieu == null ? "Mở hóa đơn tạm" : "Tra cứu khách hàng");
			nutPhu.addActionListener(e -> thaoTacPhu.run());
			phai.add(nutPhu);
		}
		phai.add(lamMoi);
		p.add(tieuDe, BorderLayout.WEST);
		p.add(phai, BorderLayout.EAST);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
		return p;
	}

	private JPanel taoThongKe() {
		JPanel p = new JPanel(new GridLayout(1, 3, 12, 0));
		p.setOpaque(false);
		p.setPreferredSize(new Dimension(700, 90));
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
		p.add(taoTheSo("Doanh thu hôm nay", doanhThu, CAM, moBaoCaoHomNay, "Xem báo cáo hôm nay"));
		p.add(taoTheSo("Đơn hàng hôm nay", donMoi, XANH, moHoaDonHomNay, "Mở danh sách hóa đơn hôm nay"));
		p.add(taoTheSo("Sản phẩm đã bán", sanPhamBan, LA, moBaoCaoHomNay, "Xem số sản phẩm đã bán hôm nay"));
		// Số cảnh báo tồn kho hiển thị cùng khu vực chi tiết bên dưới, tránh lặp hai ô.
		return p;
	}

	private JButton taoTheSo(String nhan, JLabel giaTri, Color mau, Runnable thaoTac, String goiY) {
		JButton the = new JButton();
		the.getAccessibleContext().setAccessibleName(nhan);
		ganThaoTac(the, thaoTac, goiY, Color.WHITE);
		the.setLayout(new BorderLayout(10, 4));
		the.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 5, 0, 0, mau),
				new EmptyBorder(12, 12, 12, 12)));
		JLabel t = new JLabel(nhan);
		t.setFont(new Font("Arial", Font.PLAIN, 13));
		t.setForeground(CHU_PHU);
		giaTri.setFont(new Font("Arial", Font.BOLD, 22));
		giaTri.setForeground(CHU);
		the.add(t, BorderLayout.NORTH);
		the.add(giaTri, BorderLayout.CENTER);
		return the;
	}

	private void ganThaoTac(JButton nut, Runnable thaoTac, String goiY, Color nen) {
		nut.setUI(new javax.swing.plaf.basic.BasicButtonUI());
		nut.setOpaque(true);
		nut.setContentAreaFilled(true);
		nut.setBackground(nen);
		nut.setEnabled(thaoTac != null);
		if (thaoTac == null)
			return;
		nut.setToolTipText(goiY);
		nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		nut.setRolloverEnabled(true);
		nut.getModel().addChangeListener(
				e -> nut.setBackground(nut.getModel().isRollover() ? GiaoDienChung.MENU_HOVER : nen));
		nut.addActionListener(e -> thaoTac.run());
	}

	private JPanel taoKhuVucChiTiet() {
		JPanel p = new JPanel(new GridLayout(1, 3, 12, 0));
		p.setOpaque(false);
		String tieuDe = "5 hóa đơn mới nhất hôm nay";
		if (theoNhanVien)
			tieuDe = taoPhieu == null ? "5 hóa đơn của bạn mới nhất hôm nay"
					: "5 phiếu đổi trả của bạn mới nhất hôm nay";
		p.add(taoTheDanhSach(tieuDe, danhSachDon));
		p.add(taoTheDanhSach("Cảnh báo tồn kho", danhSachTon));
		p.add(taoTheDanhSach("Top 5 sản phẩm bán chạy tháng này", danhSachTop));
		return p;
	}

	private JPanel taoTheDanhSach(String tieuDe, JPanel danhSach) {
		JPanel the = new RoundedPanel(22, Color.WHITE, VIEN);
		the.setLayout(new BorderLayout(0, 12));
		the.setBorder(new EmptyBorder(16, 16, 16, 16));
		JLabel t = new JLabel(tieuDe);
		t.setFont(new Font("Arial", Font.BOLD, 18));
		t.setForeground(CHU);
		danhSach.setLayout(new javax.swing.BoxLayout(danhSach, javax.swing.BoxLayout.Y_AXIS));
		danhSach.setOpaque(false);
		the.add(t, BorderLayout.NORTH);
		the.add(danhSach, BorderLayout.CENTER);
		return the;
	}

	void taiDuLieu() {
		if (theoNhanVien) taiHoatDongNhanVien();
		new SwingWorker<Controller.ThongKeController.TrangChuDuLieu, Void>() {
			@Override
			protected Controller.ThongKeController.TrangChuDuLieu doInBackground() throws Exception {
				return controller.layDuLieuTrangChu();
			}

			@Override
			protected void done() {
				try {
					Controller.ThongKeController.TrangChuDuLieu duLieu = get();
					doanhThu.setText(tienTe.format(duLieu.doanhThu) + " đ");
					donMoi.setText(String.valueOf(duLieu.soDon));
					sanPhamBan.setText(String.valueOf(duLieu.soSanPhamBan));
					canhBaoTon.setText(String.valueOf(duLieu.sanPhamSapHet.size()));
					if (!theoNhanVien) hienDanhSach(danhSachDon, duLieu.donHang, false);
					hienDanhSach(danhSachTon, duLieu.sanPhamSapHet, true);
					hienDanhSach(danhSachTop, duLieu.sanPhamBanChay, false);
				} catch (Exception ex) {
					doanhThu.setText("—");
					donMoi.setText("—");
					sanPhamBan.setText("—");
					canhBaoTon.setText("—");
					if (!theoNhanVien) hienDanhSach(danhSachDon, List.of("Không tải được đơn hàng"), false);
					hienDanhSach(danhSachTon, List.of("Không tải được tồn kho"), true);
					hienDanhSach(danhSachTop, List.of("Không tải được sản phẩm"), false);
				}
				revalidate();
				repaint();
			}
		}.execute();
	}

	private SwingWorker<List<DAO.TrangChuNhanVienDAO.Dong>, Void> hoatDongWorker;

	private void taiHoatDongNhanVien() {
		if (hoatDongWorker != null) hoatDongWorker.cancel(true);
		var nhanVien = Util.PhienDangNhap.getNhanVien();
		if (nhanVien == null) return;
		hoatDongWorker = new SwingWorker<>() {
			@Override protected List<DAO.TrangChuNhanVienDAO.Dong> doInBackground() throws Exception {
				return new DAO.TrangChuNhanVienDAO().layNamDongGanNhat(nhanVien.getMaNV(), taoPhieu == null);
			}
			@Override protected void done() {
				if (isCancelled() || hoatDongWorker != this || Util.PhienDangNhap.getNhanVien() != nhanVien) return;
				danhSachDon.removeAll();
				try {
					var rows = get();
					var fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
					if (rows.isEmpty()) danhSachDon.add(new JLabel(taoPhieu == null
							? "Hôm nay bạn chưa lập hóa đơn." : "Hôm nay bạn chưa lập phiếu đổi trả."));
					for (var row : rows) {
						JLabel label = new JLabel("<html><b>" + anToan(row.ma()) + "</b><br>"
								+ row.ngay().format(fmt) + " · " + anToan(row.lienQuan()) + "</html>");
						label.setBorder(new EmptyBorder(8, 9, 8, 9));
						danhSachDon.add(label);
					}
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
				} catch (java.util.concurrent.ExecutionException ex) {
					danhSachDon.add(new JLabel("Không tải được hoạt động gần đây."));
				}
				danhSachDon.revalidate();
				danhSachDon.repaint();
			}
		};
		hoatDongWorker.execute();
	}

	private void hienDanhSach(JPanel noiNhan, List<?> cacDong, boolean tonKho) {
		noiNhan.removeAll();
		if (cacDong.isEmpty()) {
			String thongBao = tonKho ? "Không có sản phẩm cần cảnh báo"
					: noiNhan == danhSachDon ? "Hôm nay chưa có hóa đơn" : "Chưa có dữ liệu";
			JLabel rong = new JLabel(thongBao);
			rong.setFont(new Font("Arial", Font.PLAIN, 12));
			rong.setForeground(CHU_PHU);
			noiNhan.add(rong);
		}
		for (Object item : cacDong) {
			if (!(item instanceof Controller.ThongKeController.DongTrangChu dong)) {
				noiNhan.add(new JLabel(String.valueOf(item)));
				continue;
			}
			boolean laHoaDon = noiNhan == danhSachDon;
			Consumer<String> thaoTac = laHoaDon ? moChiTietHoaDon : timSanPham;
			JButton hang = new JButton();
			Color nen = tonKho ? (dong.giaTri <= 2 ? new Color(255, 231, 232) : new Color(255, 243, 199)) : Color.WHITE;
			ganThaoTac(hang, thaoTac == null ? null : () -> thaoTac.accept(dong.ma),
					(laHoaDon ? "Xem hóa đơn " : "Tìm sản phẩm ") + dong.ma, nen);
			hang.setHorizontalAlignment(SwingConstants.LEFT);
			hang.setFont(new Font("Arial", Font.PLAIN, 14));
			hang.setForeground(CHU);
			hang.setBorder(new EmptyBorder(8, 9, 8, 9));
			if (tonKho) {
				hang.setText("<html><b>" + anToan(dong.ma) + "</b> &nbsp; " + anToan(dong.ten)
						+ " <span style='color:#e05252'> · còn " + (int) dong.giaTri + " cái</span></html>");
			} else if (laHoaDon) {
				hang.setText("<html><b>" + anToan(dong.ma) + "</b><br><span style='color:#6f7781'>" + anToan(dong.ten)
						+ " · " + anToan(dong.phu) + "</span><br>" + tienTe.format(dong.giaTri) + " đ</html>");
			} else {
				hang.setText("<html><b>" + anToan(dong.ma) + "</b> &nbsp; " + anToan(dong.ten)
						+ " <span style='color:#6f7781'> · " + (int) dong.giaTri + " sản phẩm</span></html>");
			}
			hang.setAlignmentX(LEFT_ALIGNMENT);
			hang.setMaximumSize(new Dimension(Integer.MAX_VALUE, hang.getPreferredSize().height));
			noiNhan.add(hang);
			noiNhan.add(Box.gap(5));
		}
		noiNhan.revalidate();
		noiNhan.repaint();
	}

	private String anToan(String giaTri) {
		if (giaTri == null)
			return "";
		return giaTri.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	private static final class RoundedPanel extends JPanel {
		private final int radius;
		private final Color fill;
		private final Color line;

		RoundedPanel(int radius, Color fill, Color line) {
			this.radius = radius;
			this.fill = fill;
			this.line = line;
			setOpaque(false);
		}

		@Override
		protected void paintComponent(java.awt.Graphics g) {
			java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
			g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(fill);
			g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
			g2.setColor(line);
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
			g2.dispose();
			super.paintComponent(g);
		}
	}

	private static final class Box {
		static JPanel gap(int height) {
			JPanel p = new JPanel();
			p.setOpaque(false);
			p.setPreferredSize(new Dimension(1, height));
			p.setMinimumSize(new Dimension(1, height));
			p.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
			return p;
		}
	}
}

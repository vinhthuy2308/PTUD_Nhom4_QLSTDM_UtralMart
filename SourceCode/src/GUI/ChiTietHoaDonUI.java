
package GUI;

import Entity.ChiTietHoaDon;
import Entity.HoaDon;
import javax.swing.SwingUtilities;
import Controller.HoaDonController;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class ChiTietHoaDonUI extends JPanel {

	private final String maHD;
	private HoaDon hoaDon;

	private JTable tblChiTiet;
	private DefaultTableModel model;

	private JLabel lblMaHD;
	private JLabel lblTrangThai;
	private JLabel lblHanCoc;
	private JLabel lblTienCoc;
	private JLabel lblSoDuCoc;
	private JLabel nhanSoDuCoc;
	private JPanel pnlTongKet;
	private JButton btnIn;
	private JButton btnXuLyCoc;
	private JLabel lblSoSanPham;
	private JLabel lblTongTienHang;
	private JLabel lblTienChuaVat;
	private JLabel lblTongThue;
	private JLabel lblTongChietKhau;
	private JLabel lblTongThanhToan;

	private final Controller.HoaDonController controller = new Controller.HoaDonController();
	private final Runnable quayLai;
	private final Runnable xuLyCoc;

	private final NumberFormat dinhDangTien = NumberFormat.getNumberInstance(Locale.US);

	public ChiTietHoaDonUI(String maHD, Runnable quayLai) {
		this(maHD, quayLai, null);
	}

	public ChiTietHoaDonUI(String maHD, Runnable quayLai, Runnable xuLyCoc) {
		this.maHD = maHD;
		this.quayLai = quayLai;
		this.xuLyCoc = xuLyCoc;
		dinhDangTien.setMinimumFractionDigits(0);
		dinhDangTien.setMaximumFractionDigits(2);
		setBackground(new Color(247, 249, 252));
		setLayout(new BorderLayout(12, 12));

		taoGiaoDien();
		loadChiTietHoaDon();
	}

	// Tạo giao diện
	private void taoGiaoDien() {
		JPanel pnlHeader = new JPanel();
		pnlHeader.setOpaque(false);
		pnlHeader.setLayout(new javax.swing.BoxLayout(pnlHeader, javax.swing.BoxLayout.Y_AXIS));
		pnlHeader.setBorder(BorderFactory.createEmptyBorder(16, 20, 4, 20));
		JLabel lblTieuDe = new JLabel("Chi tiết hóa đơn");
		lblTieuDe.setFont(new Font("Arial", Font.BOLD, 23));
		lblTieuDe.setForeground(new Color(35, 73, 112));
		JLabel lblMoTa = new JLabel("Sản phẩm, thuế và các khoản thanh toán của hóa đơn");
		lblMoTa.setFont(new Font("Arial", Font.PLAIN, 12));
		lblMoTa.setForeground(new Color(108, 116, 126));
		pnlHeader.add(lblTieuDe);
		pnlHeader.add(Box.createVerticalStrut(4));
		pnlHeader.add(lblMoTa);
		add(pnlHeader, BorderLayout.NORTH);

		// Thông tin hóa đơn
		JPanel pnlThongTin = new JPanel(new GridLayout(0, 2, 12, 8));
		pnlThongTin.setBackground(Color.WHITE);

		pnlThongTin
				.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(218, 226, 234)),
						BorderFactory.createEmptyBorder(12, 14, 12, 14)));

		lblMaHD = new JLabel("Mã hóa đơn: " + maHD);
		lblSoSanPham = new JLabel("Số dòng sản phẩm: 0");
		lblMaHD.setFont(new Font("Arial", Font.BOLD, 14));
		lblMaHD.setForeground(new Color(35, 73, 112));
		lblSoSanPham.setFont(new Font("Arial", Font.PLAIN, 13));
		lblSoSanPham.setForeground(new Color(91, 101, 113));

		pnlThongTin.add(lblMaHD);
		pnlThongTin.add(lblSoSanPham);
		lblTrangThai = new JLabel();
		lblTrangThai.setFont(new Font("Segoe UI", Font.BOLD, 15));
		lblHanCoc = new JLabel();
		pnlThongTin.add(lblTrangThai);
		pnlThongTin.add(lblHanCoc);

		// Bảng chi tiết hóa đơn
		String[] columns = { "STT", "Mã sản phẩm", "Số lượng", "Đơn giá (VNĐ)", "Thành tiền (VNĐ)", "Thuế (%)",
				"Tiền thuế (VNĐ)", "Chiết khấu (VNĐ)", "Thanh toán (VNĐ)" };

		model = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		tblChiTiet = new JTable(model) {
			@Override public boolean getScrollableTracksViewportWidth() {
				if (!(getParent() instanceof javax.swing.JViewport khung)) return false;
				int rong = 0;
				for (int cot = 0; cot < getColumnCount(); cot++)
					rong += getColumnModel().getColumn(cot).getPreferredWidth();
				return khung.getWidth() >= rong;
			}
		};
		tblChiTiet.setRowHeight(28);
		tblChiTiet.setFont(new Font("Arial", Font.PLAIN, 14));
		tblChiTiet.setFillsViewportHeight(true);
		tblChiTiet.setShowVerticalLines(false);
		tblChiTiet.setGridColor(new Color(232, 235, 239));
		tblChiTiet.setSelectionBackground(GiaoDienChung.SELECTION);
		tblChiTiet.setSelectionForeground(GiaoDienChung.TEXT);
		tblChiTiet.setAutoCreateRowSorter(true);

		tblChiTiet.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
		tblChiTiet.getTableHeader().setBackground(new Color(239, 243, 247));
		tblChiTiet.getTableHeader().setForeground(new Color(48, 61, 75));
		tblChiTiet.getTableHeader().setReorderingAllowed(false);
		tblChiTiet.setIntercellSpacing(new java.awt.Dimension(0, 1));

		tblChiTiet.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 36));

		tblChiTiet.setPreferredScrollableViewportSize(new java.awt.Dimension(680, 210));
		JScrollPane scroll = new JScrollPane(tblChiTiet);
		scroll.getViewport().setBackground(Color.WHITE);

		scroll.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(218, 226, 234)),
				"Danh sách sản phẩm"));

		JPanel pnlCenter = new JPanel(new BorderLayout(10, 10));

		pnlCenter.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

		pnlCenter.add(pnlThongTin, BorderLayout.NORTH);
		pnlCenter.add(scroll, BorderLayout.CENTER);

		add(pnlCenter, BorderLayout.CENTER);

		// Tổng kết hóa đơn
		pnlTongKet = new JPanel(new GridLayout(0, 2, 10, 8));

		pnlTongKet.setBackground(Color.WHITE);
		pnlTongKet
				.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(218, 226, 234)),
						BorderFactory.createEmptyBorder(12, 16, 12, 16)));

		lblTongTienHang = new JLabel("0 VNĐ");
		lblTienChuaVat = new JLabel("0 VNĐ");
		lblTongThue = new JLabel("0 VNĐ");
		lblTongChietKhau = new JLabel("0 VNĐ");
		lblTongThanhToan = new JLabel("0 VNĐ");

		JLabel lblNhomTienHang = new JLabel("Tổng cộng (đã gồm VAT):");
		JLabel lblNhomThue = new JLabel("Tổng VAT (đã gồm trong giá):");
		JLabel lblNhomChietKhau = new JLabel("Tổng chiết khấu:");
		JLabel lblNhomThanhToan = new JLabel("Tổng thanh toán:");
		for (JLabel label : new JLabel[] { lblNhomTienHang, lblNhomThue, lblNhomChietKhau, lblNhomThanhToan }) {
			label.setFont(new Font("Arial", Font.PLAIN, 13));
			label.setForeground(new Color(87, 96, 106));
		}
		pnlTongKet.add(new JLabel("Tổng tiền chưa VAT:"));
		pnlTongKet.add(lblTienChuaVat);
		pnlTongKet.add(lblNhomTienHang);
		pnlTongKet.add(lblTongTienHang);

		pnlTongKet.add(lblNhomThue);
		pnlTongKet.add(lblTongThue);

		pnlTongKet.add(lblNhomChietKhau);
		pnlTongKet.add(lblTongChietKhau);

		pnlTongKet.add(lblNhomThanhToan);

		lblTongThanhToan.setFont(new Font("Arial", Font.BOLD, 18));

		lblTongTienHang.setFont(new Font("Arial", Font.PLAIN, 13));
		lblTongThue.setFont(new Font("Arial", Font.PLAIN, 13));
		lblTongChietKhau.setFont(new Font("Arial", Font.PLAIN, 13));
		lblTongThanhToan.setForeground(new Color(21, 101, 66));
		lblTongThanhToan.setHorizontalAlignment(SwingConstants.RIGHT);
		lblTongThanhToan.setOpaque(true);
		lblTongThanhToan.setBackground(new Color(232, 246, 238));
		lblTongThanhToan.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
		pnlTongKet.add(lblTongThanhToan);

		// Nút đóng
		JButton btnDong = new JButton("Đóng");
		btnDong.setFont(new Font("Arial", Font.BOLD, 13));
		btnDong.setBackground(new Color(35, 108, 170));
		btnDong.setForeground(Color.WHITE);
		btnDong.setFocusPainted(false);
		btnDong.setBorderPainted(false);
		btnDong.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
		btnDong.addActionListener(e -> quayLai.run());

		btnIn = new JButton("In hóa đơn");
		btnIn.setEnabled(false);
		GiaoDienChung.apDungNutVang(btnIn);
		btnIn.addActionListener(e -> {
			if (hoaDon == null || hoaDon.getDsChiTiet().isEmpty()) {
				JOptionPane.showMessageDialog(this, "Chưa có dữ liệu hóa đơn để in.");
				return;
			}
			new InHoaDonUI(SwingUtilities.getWindowAncestor(this), hoaDon).setVisible(true);
		});

		JPanel pnlNut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		pnlNut.setBackground(getBackground());

		btnXuLyCoc = new JButton("Xử lý đặt cọc");
		GiaoDienChung.apDungNutVang(btnXuLyCoc);
		btnXuLyCoc.setVisible(false);
		btnXuLyCoc.addActionListener(e -> {
			if (xuLyCoc != null) xuLyCoc.run();
		});
		pnlNut.add(btnXuLyCoc);
		pnlNut.add(btnIn);
		pnlNut.add(btnDong);

		JPanel pnlBottom = new JPanel(new BorderLayout(10, 10));
		pnlBottom.setBackground(getBackground());

		pnlBottom.setBorder(BorderFactory.createEmptyBorder(0, 15, 10, 15));

		pnlBottom.add(pnlTongKet, BorderLayout.CENTER);
		pnlBottom.add(pnlNut, BorderLayout.SOUTH);

		add(pnlBottom, BorderLayout.SOUTH);
		JPanel cuaSoChiTiet = new JPanel(new BorderLayout(12, 12));
		cuaSoChiTiet.setBackground(getBackground());
		cuaSoChiTiet.add(pnlHeader, BorderLayout.NORTH);
		cuaSoChiTiet.add(pnlCenter, BorderLayout.CENTER);
		cuaSoChiTiet.add(pnlBottom, BorderLayout.SOUTH);
		add(CuaSoHoaDon.cuonNoiDung(cuaSoChiTiet, 525, 0), BorderLayout.CENTER);
	}

	private void loadChiTietHoaDon() {
		model.setRowCount(0);

		try {
			hoaDon = controller.layHoaDon(maHD);
			if (hoaDon != null) {
				hienThongTinDatCoc();
				lblTrangThai.setText("Trạng thái: " + hoaDon.getTrangThai());
			}
			List<ChiTietHoaDon> dsChiTiet = hoaDon == null ? List.of() : hoaDon.getDsChiTiet();

			if (dsChiTiet == null || dsChiTiet.isEmpty()) {
				lblSoSanPham.setText("Số dòng sản phẩm: 0");

				JOptionPane.showMessageDialog(this, "Hóa đơn chưa có chi tiết hoặc không tìm thấy dữ liệu.",
						"Thông báo", JOptionPane.INFORMATION_MESSAGE);

				return;
			}

			String cachGia = hoaDon.isGiaDaGomVat() ? "đã gồm VAT" : "chưa VAT - hóa đơn cũ";
			tblChiTiet.getColumnModel().getColumn(3).setHeaderValue("Đơn giá (" + cachGia + ")");
			tblChiTiet.getColumnModel().getColumn(4).setHeaderValue("Thành tiền (" + cachGia + ")");
			tblChiTiet.getTableHeader().repaint();
			int stt = 1;

			for (ChiTietHoaDon ct : dsChiTiet) {
				model.addRow(new Object[] { stt++, ct.getSanPham().getMaSP(), ct.getSoLuong(),
						dinhDangTien(ct.getDonGia()), dinhDangTien(ct.getThanhTien()),
						dinhDangTien(ct.getPhanTramThue()) + "%", dinhDangTien(ct.getTienThue()),
						dinhDangTien(ct.getTienChietKhau()), dinhDangTien(HoaDonController.tinhTienDongDaLuu(ct)) });

			}

			Controller.HoaDonController.TongKetChiTiet tongKet = controller.tongKetChiTiet(dsChiTiet);

			lblSoSanPham.setText("Số dòng sản phẩm: " + dsChiTiet.size());

			lblTongTienHang.setText(dinhDangTien(tongKet.tienHang()) + " VNĐ");
			lblTienChuaVat.setText(dinhDangTien(controller.tongTienChuaVat(tongKet)) + " VNĐ");

			lblTongThue.setText(dinhDangTien(tongKet.thue()) + " VNĐ");

			lblTongChietKhau.setText(dinhDangTien(tongKet.chietKhau()) + " VNĐ");

			lblTongThanhToan.setText(dinhDangTien(tongKet.thanhToan()) + " VNĐ");
			btnIn.setEnabled(hoaDon.getTienDatCoc() == null || hoaDon.getTienDatCoc().signum() == 0
					|| "Đã thanh toán".equals(hoaDon.getTrangThai()));
			canCotChiTiet();

		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Không thể tải chi tiết hóa đơn.\nChi tiết lỗi: " + ex.getMessage(),
					"Lỗi", JOptionPane.ERROR_MESSAGE);

			ex.printStackTrace();
		}
	}

	private void hienThongTinDatCoc() throws java.sql.SQLException {
		java.math.BigDecimal daCoc = hoaDon.getTienDatCoc();
		if (daCoc == null || daCoc.signum() <= 0) return;
		boolean coHanCoc = false;
		try {
			var coc = controller.xemDatCoc(maHD);
			hoaDon = coc.hoaDon();
			coHanCoc = true;
			lblHanCoc.setText("Hạn giữ hàng: " + coc.hanGiuHang()
					.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
		} catch (java.sql.SQLException ex) {
			if (!"Không tìm thấy đơn đặt cọc.".equals(ex.getMessage())) throw ex;
			lblHanCoc.setText("Hóa đơn cũ chưa có hạn giữ hàng");
		}
		String trangThai = hoaDon.getTrangThai();
		boolean daThanhToan = "Đã thanh toán".equals(trangThai);
		boolean choHoan = "Quá hạn – chờ hoàn cọc".equals(trangThai);
		boolean daHoan = "Đã hủy – đã hoàn cọc".equals(trangThai);
		btnXuLyCoc.setVisible(xuLyCoc != null && coHanCoc && ("Đã đặt cọc".equals(trangThai) || choHoan));

		lblTienCoc = new JLabel(dinhDangTien(daCoc) + " VNĐ");
		java.math.BigDecimal soDu;
		if (choHoan || daHoan) {
			nhanSoDuCoc = new JLabel(daHoan ? "Đã hoàn cọc:" : "Chờ hoàn cọc:");
			soDu = daCoc;
		} else {
			nhanSoDuCoc = new JLabel("Còn phải thu:");
			soDu = daThanhToan ? java.math.BigDecimal.ZERO
					: hoaDon.getTongTien().subtract(daCoc).max(java.math.BigDecimal.ZERO);
		}
		lblSoDuCoc = new JLabel(dinhDangTien(soDu) + " VNĐ");
		lblSoDuCoc.setFont(new Font("Segoe UI", Font.BOLD, 16));
		pnlTongKet.add(new JLabel("Tiền đã nhận cọc:"));
		pnlTongKet.add(lblTienCoc);
		pnlTongKet.add(nhanSoDuCoc);
		pnlTongKet.add(lblSoDuCoc);
		lblTrangThai.setOpaque(true);
		lblTrangThai.setBackground(daThanhToan ? new Color(232, 246, 238) : new Color(255, 237, 174));
		lblTrangThai.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
	}

	private void canCotChiTiet() {
		var fontTieuDe = tblChiTiet.getTableHeader().getFontMetrics(tblChiTiet.getTableHeader().getFont());
		var fontDong = tblChiTiet.getFontMetrics(tblChiTiet.getFont());
		for (int cot = 0; cot < tblChiTiet.getColumnCount(); cot++) {
			var cotHienThi = tblChiTiet.getColumnModel().getColumn(cot);
			int rong = fontTieuDe.stringWidth(String.valueOf(cotHienThi.getHeaderValue())) + 32;
			for (int dong = 0; dong < tblChiTiet.getRowCount(); dong++)
				rong = Math.max(rong, fontDong.stringWidth(String.valueOf(tblChiTiet.getValueAt(dong, cot))) + 24);
			cotHienThi.setPreferredWidth(rong);
		}
		tblChiTiet.revalidate();
	}

	// Định dạng tiền Việt Nam
	private String dinhDangTien(java.math.BigDecimal tien) {
		return dinhDangTien.format(tien);
	}
}

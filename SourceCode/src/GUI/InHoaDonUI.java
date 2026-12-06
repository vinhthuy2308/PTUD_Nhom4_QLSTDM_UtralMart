package GUI;

import Controller.HoaDonController;
import Entity.ChiTietHoaDon;
import Entity.HoaDon;
import java.awt.*;
import java.awt.print.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.print.PrintService;
import javax.swing.*;

public final class InHoaDonUI extends JDialog {
	private static final double MM = 72.0 / 25.4;
	private static final double RONG_GIAY = 80 * MM;
	private static final double LE = 4 * MM;
	private static final int RONG_IN = (int) (RONG_GIAY - 2 * LE);
	private static final double ZOOM = 1.65;
	private static final Font CHU = new Font("SansSerif", Font.PLAIN, 9);
	private static final Font DAM = CHU.deriveFont(Font.BOLD);
	private final NumberFormat tienTe = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
	private final HoaDon hoaDon;
	private final int caoNoiDung;
	private final double caoGiay;
	private final JComboBox<PrintService> mayIn = new JComboBox<>(PrinterJob.lookupPrintServices());
	private final JSpinner banSao = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
	private final JButton in = new JButton("In hóa đơn");
	private final JButton dong = new JButton("Đóng");

	public InHoaDonUI(Window cha, HoaDon hoaDon) {
		super(cha, "Xem trước hóa đơn " + hoaDon.getMaHD(), Dialog.ModalityType.APPLICATION_MODAL);
		this.hoaDon = hoaDon;
		Graphics2D g = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_RGB)
				.createGraphics();
		try {
			caoNoiDung = veHoaDon(g);
		} finally {
			g.dispose();
		}
		caoGiay = Math.max(70 * MM, caoNoiDung + 2 * LE);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setLayout(new BorderLayout());

		JPanel nenXem = new JPanel(new GridBagLayout());
		nenXem.setBackground(new Color(222, 225, 230));
		JPanel giay = new JPanel() {
			@Override
			protected void paintComponent(Graphics graphics) {
				super.paintComponent(graphics);
				Graphics2D g = (Graphics2D) graphics.create();
				try {
					g.scale(ZOOM, ZOOM);
					g.translate(LE, LE);
					veHoaDon(g);
				} finally {
					g.dispose();
				}
			}
		};
		giay.setBackground(Color.WHITE);
		giay.setBorder(BorderFactory.createLineBorder(new Color(195, 198, 204)));
		giay.setPreferredSize(new Dimension((int) Math.ceil(RONG_GIAY * ZOOM), (int) Math.ceil(caoGiay * ZOOM)));
		GridBagConstraints c = new GridBagConstraints();
		c.weightx = 1;
		c.weighty = 1;
		c.anchor = GridBagConstraints.NORTH;
		c.insets = new Insets(18, 18, 18, 18);
		nenXem.add(giay, c);
		JScrollPane scroll = new JScrollPane(nenXem);
		scroll.setBorder(null);
		scroll.getVerticalScrollBar().setUnitIncrement(18);
		add(scroll, BorderLayout.CENTER);

		JPanel phai = new JPanel(new BorderLayout(0, 16));
		phai.setPreferredSize(new Dimension(315, 0));
		phai.setBackground(Color.WHITE);
		phai.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
		JLabel tieuDe = new JLabel("In hóa đơn");
		tieuDe.setFont(new Font("Segoe UI", Font.BOLD, 24));
		phai.add(tieuDe, BorderLayout.NORTH);

		JPanel tuyChon = new JPanel(new GridLayout(0, 1, 0, 8));
		tuyChon.setOpaque(false);
		tuyChon.add(new JLabel("Máy in đích"));
		mayIn.setRenderer(new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
					boolean focus) {
				return super.getListCellRendererComponent(list,
						value instanceof PrintService service ? service.getName() : "Chưa có máy in", index, selected,
						focus);
			}
		});
		PrintService macDinh = javax.print.PrintServiceLookup.lookupDefaultPrintService();
		if (macDinh != null)
			mayIn.setSelectedItem(macDinh);
		tuyChon.add(mayIn);
		tuyChon.add(new JLabel("Số bản in"));
		tuyChon.add(banSao);
		tuyChon.add(new JLabel("Khổ giấy: Cuộn 80 mm · Khổ dọc"));
		tuyChon.add(new JLabel("Trang: 1 · Toàn bộ hóa đơn"));
		JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.add(tuyChon, BorderLayout.NORTH);
		phai.add(top, BorderLayout.CENTER);

		JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		nut.setOpaque(false);
		in.setBackground(new Color(255, 226, 122));
		in.setFont(new Font("Segoe UI", Font.BOLD, 15));
		in.setEnabled(mayIn.getItemCount() > 0);
		in.addActionListener(e -> inHoaDon());
		dong.addActionListener(e -> dispose());
		nut.add(dong);
		nut.add(in);
		phai.add(nut, BorderLayout.SOUTH);
		add(phai, BorderLayout.EAST);
		setMinimumSize(new Dimension(760, 520));
		setSize(980, 730);
		setLocationRelativeTo(cha);
	}

	private void inHoaDon() {
		PrintService dich = (PrintService) mayIn.getSelectedItem();
		if (dich == null)
			return;
		try {
			banSao.commitEdit();
		} catch (java.text.ParseException ex) {
			JOptionPane.showMessageDialog(this, "Nhập số bản in từ 1 đến 20.");
			return;
		}
		int soBan = (Integer) banSao.getValue();
		in.setEnabled(false);
		dong.setEnabled(false);
		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		new SwingWorker<Void, Void>() {
			@Override
			protected Void doInBackground() throws PrinterException {
				PrinterJob job = PrinterJob.getPrinterJob();
				job.setPrintService(dich);
				job.setJobName("UltraMart " + hoaDon.getMaHD());
				job.setCopies(soBan);

				Paper paper = new Paper();
				paper.setSize(RONG_GIAY, caoGiay);
				paper.setImageableArea(LE, LE, RONG_IN, caoNoiDung);
				PageFormat trang = new PageFormat();
				trang.setPaper(paper);
				trang.setOrientation(PageFormat.PORTRAIT);
				PageFormat kiemTra = job.validatePage(trang);
				if (kiemTra.getImageableWidth() + 0.5 < RONG_IN || kiemTra.getImageableHeight() + 0.5 < caoNoiDung) {
					throw new PrinterException(
							"Vùng in của máy không đủ cho mẫu cuộn 80 mm. Kiểm tra khổ giấy và lề trong driver.");
				}
				Book mauIn = new Book();
				mauIn.append((graphics, format, pageIndex) -> {
					if (pageIndex != 0)
						return Printable.NO_SUCH_PAGE;
					Graphics2D g = (Graphics2D) graphics.create();
					try {
						g.translate(format.getImageableX(), format.getImageableY());
						veHoaDon(g);
					} finally {
						g.dispose();
					}
					return Printable.PAGE_EXISTS;
				}, kiemTra);
				job.setPageable(mauIn);
				job.print();
				return null;
			}

			@Override
			protected void done() {
				try {
					get();
					JOptionPane.showMessageDialog(InHoaDonUI.this, "Đã gửi hóa đơn đến máy in.");
				} catch (Exception ex) {
					Throwable loi = ex.getCause() == null ? ex : ex.getCause();
					JOptionPane.showMessageDialog(InHoaDonUI.this, loi.getMessage(), "Không in được",
							JOptionPane.ERROR_MESSAGE);
				} finally {
					in.setEnabled(true);
					dong.setEnabled(true);
					setDefaultCloseOperation(DISPOSE_ON_CLOSE);
				}
			}
		}.execute();
	}

	private int veHoaDon(Graphics2D g) {
		g.setColor(Color.BLACK);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
		int y = dong(g, "UltraMart", 0, CHU.deriveFont(Font.BOLD, 20), true);
		y = dong(g, "Số 12 Nguyễn Văn Bảo, P. Hạnh Thông, Thành phố Hồ Chí Minh", y + 3, CHU, true);
		y = dong(g, "Điện thoại: 028 1234 5678", y, CHU, true);
		y = dong(g, "HÓA ĐƠN BÁN HÀNG", y + 3, CHU.deriveFont(Font.BOLD, 12), true);
		y = dong(g, "Số HĐ: " + hoaDon.getMaHD(), y, DAM, true);
		if (hoaDon.getNgayLap() != null) {
			y = dong(g, "Ngày lập: " + hoaDon.getNgayLap().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), y,
					CHU, true);
		}
		if (hoaDon.getNhanVienLap() != null && hoaDon.getNhanVienLap().getMaNV() != null) {
			y = dong(g,
					"Nhân viên: " + hoaDon.getNhanVienLap().getHoTen() + " (" + hoaDon.getNhanVienLap().getMaNV() + ")",
					y + 5, CHU, false);
		}
		y = dong(g, "Khách hàng: " + (hoaDon.getKhachHang() == null ? "Khách lẻ" : hoaDon.getKhachHang().getHoTen()), y,
				CHU, false);
		if (hoaDon.getKhachHang() != null) {
			y = dong(g, "SĐT: " + hoaDon.getKhachHang().getSoDienThoai(), y, CHU, false);
		}
		y = ke(g, y);
		y = dong(g, hoaDon.isGiaDaGomVat() ? "Đơn giá và thành tiền đã gồm VAT" : "Hóa đơn cũ: đơn giá, thành tiền chưa VAT", y, CHU, false);
		y = baCot(g, "Đơn giá", "SL", "Thành tiền", y, DAM);
		y = ke(g, y);
		HoaDonController controller = new HoaDonController();
		HoaDonController.TongKetChiTiet ket = controller.tongKetChiTiet(hoaDon.getDsChiTiet());
		for (ChiTietHoaDon ct : hoaDon.getDsChiTiet()) {
			String ten = ct.getSanPham().getTenSP();
			y = dong(g, ten == null ? ct.getSanPham().getMaSP() : ten, y, DAM, false);
			y = baCot(g, tien(ct.getDonGia()), String.valueOf(ct.getSoLuong()),
					tien(ct.getThanhTien()), y, CHU);
			y = mucTien(g, "  VAT " + ct.getPhanTramThue().stripTrailingZeros().toPlainString() + "%", ct.getTienThue(), y, CHU);
			if (ct.getUuDaiSanPham() != null) {
                y = dong(g, "Ưu đãi SP: " + ct.getUuDaiSanPham().getTenUD(), y, CHU, false);
                y = mucTien(g, "  Giảm sản phẩm", ct.tinhGiamSanPham().negate(), y, CHU);
            }
            for (String serial : ct.getDsSerial()) {
				y = dong(g, "Serial/IMEI: " + serial, y, CHU, false);
			}
			y += 3;
		}
		y = ke(g, y);
		y = mucTien(g, "Tổng tiền chưa VAT", controller.tongTienChuaVat(ket), y, CHU);
		y = mucTien(g, "Tổng VAT", ket.thue(), y, CHU);
		if (controller.tongThueTheoMuc(hoaDon.getDsChiTiet()).size() > 1)
			for (var muc : controller.tongThueTheoMuc(hoaDon.getDsChiTiet()).entrySet())
				y = mucTien(g, "  VAT " + muc.getKey().toPlainString() + "%", muc.getValue(), y, CHU);
		y = mucTien(g, "Tổng cộng (đã gồm VAT)", ket.tienHang(), y, CHU);
		if (hoaDon.getUuDai() != null) {
			String ten = hoaDon.getUuDai().getTenUD();
			y = dong(g, "Ưu đãi: " + hoaDon.getUuDai().getMaUD() + (ten == null ? "" : " - " + ten), y, CHU, false);
		}
		y = mucTien(g, "Giảm sản phẩm", hoaDon.tinhGiamSanPham().negate(), y, CHU);
        y = mucTien(g, "Giảm toàn hóa đơn", hoaDon.tinhGiamHoaDon().negate(), y, CHU);
        y = mucTien(g, "Tổng giảm giá", ket.chietKhau().negate(), y, CHU);
		y = mucTien(g, "TỔNG THANH TOÁN", hoaDon.getTongTien(), y + 3, DAM);
		y = dong(g, "Bằng chữ: " + Util.TienBangChu.doc(hoaDon.getTongTien()), y + 3, CHU, false);
		boolean daThanhToan = Util.TrangThaiHoaDon.daThanhToan(hoaDon.getTrangThai());
		if (!daThanhToan && hoaDon.getTrangThai() != null) {
			y = dong(g, "Trạng thái: " + hoaDon.getTrangThai(), y, DAM, false);
		}
		if (hoaDon.getTienDatCoc() != null && hoaDon.getTienDatCoc().signum() > 0) {
			y = mucTien(g, "Tiền đặt cọc", hoaDon.getTienDatCoc(), y, CHU);
			y = mucTien(g, "Còn phải thanh toán", controller.tienConLaiSauCoc(hoaDon), y, CHU);
		}
		if (hoaDon.getPhuongThucTT() != null) {
			y = dong(g, "Thanh toán: " + hoaDon.getPhuongThucTT(), y, CHU, false);
		}
		if (daThanhToan && "Tiền mặt".equals(hoaDon.getPhuongThucTT())) {
			y = mucTien(g, "Tiền khách đưa", hoaDon.getTienKhachTra(), y, CHU);
			y = mucTien(g, "Tiền thừa", controller.tienThua(hoaDon), y, CHU);
		}
		return dong(g, "Cảm ơn và hẹn gặp lại!", y + 9, DAM, true) + 4;
	}

	private int dong(Graphics2D g, String text, int y, Font font, boolean giua) {
		g.setFont(font);
		FontMetrics m = g.getFontMetrics();
		String con = text.trim();
		while (!con.isEmpty()) {
			int n = con.length();
			while (n > 1 && m.stringWidth(con.substring(0, n)) > RONG_IN)
				n--;
			if (n < con.length()) {
				int space = con.lastIndexOf(' ', n - 1);
				if (space > 0)
					n = space;
			}
			String dong = con.substring(0, n);
			g.drawString(dong, giua ? (RONG_IN - m.stringWidth(dong)) / 2 : 0, y + m.getAscent());
			y += m.getHeight();
			con = con.substring(n).stripLeading();
		}
		return y;
	}

	private int baCot(Graphics2D g, String trai, String giua, String phai, int y, Font font) {
		g.setFont(font);
		FontMetrics m = g.getFontMetrics();
		int moc = y + m.getAscent();
		int xPhai = RONG_IN - m.stringWidth(phai);
		int xGiua = RONG_IN / 2;
		if (m.stringWidth(trai) + 4 > xGiua || xGiua + m.stringWidth(giua) + 4 > xPhai) {
			return dong(g, trai + " × " + giua + "  |  " + phai, y, font, false);
		}
		g.drawString(trai, 0, moc);
		g.drawString(giua, xGiua, moc);
		g.drawString(phai, xPhai, moc);
		return y + m.getHeight();
	}

	private int mucTien(Graphics2D g, String nhan, BigDecimal soTien, int y, Font font) {
		g.setFont(font);
		FontMetrics m = g.getFontMetrics();
		String so = tien(soTien);
		int x = RONG_IN - m.stringWidth(so);
		if (m.stringWidth(nhan) + 6 > x)
			return dong(g, nhan + ": " + so, y, font, false);
		g.drawString(nhan, 0, y + m.getAscent());
		g.drawString(so, x, y + m.getAscent());
		return y + m.getHeight();
	}

	private int ke(Graphics2D g, int y) {
		g.drawLine(0, y + 3, RONG_IN - 1, y + 3);
		return y + 7;
	}

	private String tien(BigDecimal value) {
		return tienTe.format(value) + " đ";
	}
}

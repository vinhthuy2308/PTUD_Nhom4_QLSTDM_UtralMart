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
	private static final double ZOOM = 1.9;
	private static final Font CHU = new Font("SansSerif", Font.PLAIN, 11);
	private static final Font DAM = CHU.deriveFont(Font.BOLD);
	private final NumberFormat tienTe = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"));
	private final HoaDon hoaDon;
	private final Entity.PhieuDoiTra phieu;
	private final Entity.KhachHang khach;
	private final java.util.Map<String, java.util.List<String>> serialTra, serialGiao;
	private final String maChungTu, tenChungTu;
	private final int caoNoiDung;
	private final double caoGiay;
	private final java.util.List<Integer> mocNgatTrang = new java.util.ArrayList<>();
	private boolean dangDoChieuCao = true;
	private final JComboBox<PrintService> mayIn = new JComboBox<>(PrinterJob.lookupPrintServices());
	private final JSpinner banSao = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
	private final JButton in = new JButton("In hóa đơn");
	private final JButton dong = new JButton("Đóng");

	public InHoaDonUI(Window cha, HoaDon hoaDon) {
		this(cha, hoaDon, null, null, java.util.Map.of(), java.util.Map.of());
	}

	public InHoaDonUI(Window cha, Entity.PhieuDoiTra phieu, Entity.KhachHang khach,
			java.util.Map<String, java.util.List<String>> serialTra,
			java.util.Map<String, java.util.List<String>> serialGiao) {
		this(cha, null, phieu, khach, serialTra, serialGiao);
	}

	private InHoaDonUI(Window cha, HoaDon hoaDon, Entity.PhieuDoiTra phieu, Entity.KhachHang khach,
			java.util.Map<String, java.util.List<String>> serialTra,
			java.util.Map<String, java.util.List<String>> serialGiao) {
		super(cha, Dialog.ModalityType.APPLICATION_MODAL);
		this.hoaDon = hoaDon;
		this.phieu = phieu;
		this.khach = khach;
		this.serialTra = serialTra;
		this.serialGiao = serialGiao;
		maChungTu = phieu == null ? hoaDon.getMaHD() : phieu.getMaPhieu();
		tenChungTu = phieu == null ? "hóa đơn" : "phiếu đổi trả";
		setTitle("Xem trước " + tenChungTu + " " + maChungTu);
		in.setText(phieu == null ? "In hóa đơn" : "In phiếu");
		Graphics2D g = new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_RGB)
				.createGraphics();
		try {
			caoNoiDung = veHoaDon(g);
		} finally {
			g.dispose();
		}
		dangDoChieuCao = false;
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
		scroll.getVerticalScrollBar().setUnitIncrement(44);
		scroll.setPreferredSize(new Dimension(510, 640));
		add(scroll, BorderLayout.CENTER);

		JPanel phai = new JPanel(new BorderLayout(0, 16));
		phai.setPreferredSize(new Dimension(315, 0));
		phai.setBackground(Color.WHITE);
		phai.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
		JLabel tieuDe = new JLabel("In " + tenChungTu);
		tieuDe.setFont(new Font("Segoe UI", Font.BOLD, 24));
		phai.add(tieuDe, BorderLayout.NORTH);

		JPanel tuyChon = new JPanel(new GridLayout(0, 1, 0, 8));
		tuyChon.setOpaque(false);
		Font chuTuyChon = tieuDe.getFont().deriveFont(Font.PLAIN, 16f);
		Font chuNhan = chuTuyChon.deriveFont(Font.BOLD);
		JLabel nhanMayIn = new JLabel("Máy in đích");
		nhanMayIn.setFont(chuNhan);
		nhanMayIn.setLabelFor(mayIn);
		tuyChon.add(nhanMayIn);
		mayIn.setFont(chuTuyChon);
		mayIn.setRenderer(new DefaultListCellRenderer() {
			@Override
			public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
					boolean focus) {
				super.getListCellRendererComponent(list,
						value instanceof PrintService service ? service.getName() : "Chưa có máy in", index, selected,
						focus);
				setFont(chuTuyChon);
				return this;
			}
		});
		PrintService macDinh = javax.print.PrintServiceLookup.lookupDefaultPrintService();
		if (macDinh != null)
			mayIn.setSelectedItem(macDinh);
		tuyChon.add(mayIn);
		JLabel nhanBanSao = new JLabel("Số bản in");
		nhanBanSao.setFont(chuNhan);
		nhanBanSao.setLabelFor(banSao);
		tuyChon.add(nhanBanSao);
		banSao.setFont(chuTuyChon);
		if (banSao.getEditor() instanceof JSpinner.DefaultEditor editor)
			editor.getTextField().setFont(chuTuyChon);
		tuyChon.add(banSao);
		JLabel khoGiay = new JLabel("Khổ giấy: Cuộn 80 mm · Khổ dọc");
		khoGiay.setFont(chuTuyChon);
		tuyChon.add(khoGiay);
		JLabel ghiChu = new JLabel();
		ghiChu.setFont(chuTuyChon);
		tuyChon.add(ghiChu);
		Runnable capNhatMayIn = () -> {
			boolean laPdf = laMicrosoftPrintToPdf((PrintService) mayIn.getSelectedItem());
			banSao.setEnabled(!laPdf);
			ghiChu.setText(laPdf ? "<html>Xuất tệp PDF với tên chứng từ<br>được điền sẵn.</html>"
					: "<html>Tự chia trang theo vùng in<br>của máy đã chọn.</html>");
		};
		mayIn.addActionListener(e -> capNhatMayIn.run());
		capNhatMayIn.run();
		JPanel top = new JPanel(new BorderLayout());
		top.setOpaque(false);
		top.add(tuyChon, BorderLayout.NORTH);
		phai.add(top, BorderLayout.CENTER);

		JPanel nut = new JPanel(new GridLayout(0, 1, 0, 8));
		nut.setOpaque(false);
		in.setBackground(new Color(255, 226, 122));
		in.setFont(chuNhan);
		dong.setFont(chuNhan);
		in.setEnabled(mayIn.getItemCount() > 0);
		in.addActionListener(e -> inHoaDon());
		dong.addActionListener(e -> dispose());
		nut.add(in);
		nut.add(dong);
		phai.add(nut, BorderLayout.SOUTH);
		add(phai, BorderLayout.EAST);
		setMinimumSize(new Dimension(370, 320));
		CuaSoHoaDon.datCoHopThoai(this, cha, 980, 730, false);
	}

	private void inHoaDon() {
		PrintService dich = (PrintService) mayIn.getSelectedItem();
		if (dich == null)
			return;
		if (laMicrosoftPrintToPdf(dich)) {
			luuHoaDonPdf();
			return;
		}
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
				job.setJobName("UltraMart " + maChungTu);
				job.setCopies(soBan);

				Paper paper = new Paper();
				paper.setSize(RONG_GIAY, caoGiay);
				paper.setImageableArea(LE, LE, RONG_IN, caoNoiDung);
				PageFormat trang = new PageFormat();
				trang.setPaper(paper);
				trang.setOrientation(PageFormat.PORTRAIT);
				PageFormat kiemTra = job.validatePage(trang);
				if (kiemTra.getImageableWidth() <= 0 || kiemTra.getImageableHeight() <= 0)
					kiemTra = job.validatePage(job.defaultPage());
				double tiLe = Math.min(1, kiemTra.getImageableWidth() / RONG_IN);
				if (tiLe <= 0 || kiemTra.getImageableHeight() <= 0)
					throw new PrinterException("Máy in chưa trả về vùng in hợp lệ. Vui lòng kiểm tra khổ giấy.");
				var cacTrang = chiaTrang((int) Math.floor(kiemTra.getImageableHeight() / tiLe));
				Book mauIn = new Book();
				mauIn.append((graphics, format, pageIndex) -> {
					if (pageIndex < 0 || pageIndex >= cacTrang.size())
						return Printable.NO_SUCH_PAGE;
					DoanIn doan = cacTrang.get(pageIndex);
					var anh = ketXuatTrang(doan, false);
					Graphics2D g = (Graphics2D) graphics.create();
					try {
						g.translate(format.getImageableX(), format.getImageableY());
						g.clip(new Rectangle(0, 0, (int) Math.ceil(format.getImageableWidth()),
								(int) Math.ceil(format.getImageableHeight())));
						g.scale(tiLe, tiLe);
						g.drawImage(anh, 0, 0, RONG_IN, doan.cao(), null);
					} finally {
						g.dispose();
					}
					return Printable.PAGE_EXISTS;
				}, kiemTra, cacTrang.size());
				job.setPageable(mauIn);
				job.print();
				return null;
			}

			@Override
			protected void done() {
				try {
					get();
					JOptionPane.showMessageDialog(InHoaDonUI.this, "Đã gửi " + tenChungTu + " đến máy in.");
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

	private record DoanIn(int dau, int cuoi) {
		int cao() {
			return cuoi - dau;
		}
	}

	private java.util.List<DoanIn> chiaTrang(int caoMoiTrang) throws PrinterException {
		var ketQua = new java.util.ArrayList<DoanIn>();
		int dau = 0;
		int i = 0;
		while (dau < caoNoiDung) {
			int cuoi = dau;
			while (i < mocNgatTrang.size() && mocNgatTrang.get(i) - dau <= caoMoiTrang) {
				cuoi = mocNgatTrang.get(i++);
			}
			if (caoNoiDung - dau <= caoMoiTrang)
				cuoi = caoNoiDung;
			if (cuoi <= dau)
				throw new PrinterException("Vùng in quá thấp để in trọn một dòng hóa đơn.");
			ketQua.add(new DoanIn(dau, cuoi));
			dau = cuoi;
		}
		return ketQua;
	}

	private java.awt.image.BufferedImage ketXuatTrang(DoanIn doan, boolean coLe) {
		int heSo = 3;
		int rong = coLe ? (int) Math.round(RONG_GIAY) : RONG_IN;
		int le = coLe ? (int) Math.ceil(LE) : 0;
		var anh = new java.awt.image.BufferedImage(rong * heSo, (doan.cao() + 2 * le) * heSo,
				java.awt.image.BufferedImage.TYPE_INT_RGB);
		Graphics2D g = anh.createGraphics();
		try {
			g.setColor(Color.WHITE);
			g.fillRect(0, 0, anh.getWidth(), anh.getHeight());
			g.scale(heSo, heSo);
			g.translate(le, le);
			g.clipRect(0, 0, RONG_IN, doan.cao());
			g.translate(0, -doan.dau());
			veHoaDon(g);
		} finally {
			g.dispose();
		}
		return anh;
	}

	private boolean laMicrosoftPrintToPdf(PrintService mayInDich) {
		return mayInDich != null && "Microsoft Print to PDF".equalsIgnoreCase(mayInDich.getName().strip());
	}

	private void luuHoaDonPdf() {
		JFileChooser chon = new JFileChooser();
		chon.setDialogTitle("Lưu " + tenChungTu + " dưới dạng PDF");
		chon.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Tệp PDF (*.pdf)", "pdf"));
		String ma = maChungTu.replaceAll("[^a-zA-Z0-9_-]", "_");
		chon.setSelectedFile(new java.io.File((phieu == null ? "HoaDon_" : "PhieuDoiTra_") + ma + ".pdf"));
		if (chon.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
			return;
		var tepChon = chon.getSelectedFile().toPath();
		var dich = tepChon.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".pdf") ? tepChon
				: tepChon.resolveSibling(tepChon.getFileName() + ".pdf");
		if (java.nio.file.Files.exists(dich)
				&& JOptionPane.showConfirmDialog(this, "Tệp đã tồn tại. Bạn muốn thay thế tệp này?", "Lưu hóa đơn",
						JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
			return;
		in.setEnabled(false);
		mayIn.setEnabled(false);
		new SwingWorker<Void, Void>() {
			@Override
			protected Void doInBackground() throws Exception {
				var cacTrang = chiaTrang(780);
				var tam = java.nio.file.Files.createTempFile(dich.toAbsolutePath().getParent(), "ultramart-", ".tmp");
				try {
					try (var output = java.nio.file.Files.newOutputStream(tam)) {
						PdfHoaDon.ghi(output, cacTrang.size(), (int) Math.round(RONG_GIAY),
								i -> ketXuatTrang(cacTrang.get(i), true));
					}
					java.nio.file.Files.move(tam, dich, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
				} finally {
					java.nio.file.Files.deleteIfExists(tam);
				}
				return null;
			}

			@Override
			protected void done() {
				in.setEnabled(true);
				mayIn.setEnabled(true);
				try {
					get();
					JOptionPane.showMessageDialog(InHoaDonUI.this, "Đã lưu " + dich.getFileName());
				} catch (Exception ex) {
					Throwable loi = ex.getCause() == null ? ex : ex.getCause();
					JOptionPane.showMessageDialog(InHoaDonUI.this, loi.getMessage(), "Không lưu được PDF",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		}.execute();
	}

	private void danhDauDong(int y) {
		if (dangDoChieuCao)
			mocNgatTrang.add(y);
	}

	private int veHoaDon(Graphics2D g) {
		g.setColor(Color.BLACK);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
		int y = dong(g, "UltraMart", 0, CHU.deriveFont(Font.BOLD, 20), true);
		y = dong(g, "Số 12 Nguyễn Văn Bảo, P. Hạnh Thông, Thành phố Hồ Chí Minh", y + 3, CHU, true);
		y = dong(g, "Điện thoại: 028 1234 5678", y, CHU, true);
		if (phieu != null)
			return vePhieuDoiTra(g, y);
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
		y = dong(g, hoaDon.isGiaDaGomVat() ? "Đơn giá và thành tiền đã gồm VAT"
				: "Hóa đơn cũ: đơn giá, thành tiền chưa VAT", y, CHU, false);
		y = baCot(g, "Đơn giá", "SL", "Thành tiền", y, DAM);
		y = ke(g, y);
		HoaDonController controller = new HoaDonController();
		HoaDonController.TongKetChiTiet ket = controller.tongKetChiTiet(hoaDon.getDsChiTiet());
		for (ChiTietHoaDon ct : hoaDon.getDsChiTiet()) {
			String ten = ct.getSanPham().getTenSP();
			y = dong(g, ten == null ? ct.getSanPham().getMaSP() : ten, y, DAM, false);
			y = baCot(g, tien(ct.getDonGia()), String.valueOf(ct.getSoLuong()), tien(ct.getThanhTien()), y, CHU);
			y = mucTien(g, "  VAT " + ct.getPhanTramThue().stripTrailingZeros().toPlainString() + "%", ct.getTienThue(),
					y, CHU);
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

	private int vePhieuDoiTra(Graphics2D g, int y) {
		y = dong(g, "PHIẾU ĐỔI TRẢ HÀNG", y + 6, DAM, true);
		y = dong(g, phieu.getMaPhieu(), y, DAM, true);
		y = dong(g, "Hóa đơn gốc: " + phieu.getHoaDon().getMaHD(), y + 6, CHU, false);
		y = dong(g, "Ngày xử lý: " + phieu.getNgayLap().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")), y, CHU,
				false);
		y = dong(g, "Khách hàng: " + (khach == null ? "Khách lẻ" : khach.getHoTen()), y, CHU, false);
		y = dong(g, "Nhân viên: " + phieu.getNhanVienLap().getHoTen(), y, CHU, false);
		y = dong(g, "Lý do: " + phieu.getLyDo(), y, CHU, false);
		for (var loai : Entity.HINHTHUCDOITRA.values()) {
			var ds = phieu.getDanhSachChiTiet().stream().filter(ct -> ct.getHinhThuc() == loai).toList();
			if (ds.isEmpty())
				continue;
			boolean tra = loai == Entity.HINHTHUCDOITRA.TRA_HANG;
			g.drawLine(0, y + 5, RONG_IN, y + 5);
			y = dong(g, tra ? "HÀNG KHÁCH TRẢ" : "HÀNG GIAO THAY THẾ", y + 9, DAM, false);
			for (var ct : ds) {
				String ma = ct.getSanPham().getMaSP();
				y = dong(g, ct.getSanPham().getTenSP(), y + 3, DAM, false);
				y = dong(g, ma + " · SL " + ct.getSoLuong(), y, CHU, false);
				for (String serial : (tra ? serialTra : serialGiao).getOrDefault(ma, java.util.List.of()))
					y = dong(g, (tra ? "Serial nhận: " : "Serial giao: ") + serial, y, CHU, false);
			}
		}
		g.drawLine(0, y + 5, RONG_IN, y + 5);
		y = mucTien(g, "Giá trị hàng trả", phieu.getTongTienHangTra(), y + 9, CHU);
		y = mucTien(g, "Giá trị hàng giao", phieu.getTongTienHangNhan(), y, CHU);
		y = mucTien(g, "Phí đổi trả", phieu.getPhiDoiTra(), y, CHU);
		if (phieu.getTongTienHoan().signum() > 0)
			y = mucTien(g, "HOÀN KHÁCH", phieu.getTongTienHoan(), y + 4, DAM);
		else if (phieu.getTienKhachTraThem().signum() > 0)
			y = mucTien(g, "THU THÊM", phieu.getTienKhachTraThem(), y + 4, DAM);
		else
			y = dong(g, "KHÔNG PHÁT SINH CHÊNH LỆCH", y + 4, DAM, true);
		return dong(g, "Giữ phiếu cùng hóa đơn gốc để tra cứu.", y + 9, CHU, true) + 4;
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
			danhDauDong(y);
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
		danhDauDong(y + m.getHeight());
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
		danhDauDong(y + m.getHeight());
		return y + m.getHeight();
	}

	private int ke(Graphics2D g, int y) {
		g.drawLine(0, y + 3, RONG_IN - 1, y + 3);
		danhDauDong(y + 7);
		return y + 7;
	}

	private String tien(BigDecimal value) {
		return tienTe.format(value) + " VNĐ";
	}
}

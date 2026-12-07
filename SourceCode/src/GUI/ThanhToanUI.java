
package GUI;

import Entity.HoaDon;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.function.BiFunction;
import java.math.BigDecimal;
import java.math.RoundingMode;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class ThanhToanUI extends JPanel {

	private final BigDecimal tongTien;
	private final BiFunction<String, BigDecimal, Boolean> xuLyThanhToan;
	private final Runnable quayLai;

	// Cấu hình ngân hàng
	private static final String BANK_ID = "970436";
	private static final String TEN_NGAN_HANG = "Vietcombank";
	private static final String SO_TAI_KHOAN = "0123456789";
	private static final String TEN_TAI_KHOAN = "CONG TY ULTRAMART";

	private final DecimalFormat dinhDangTien = new DecimalFormat("#,##0.##", new DecimalFormatSymbols(Locale.US));

	private final Color NEN = new Color(245, 246, 248);
	private final Color VANG = new Color(255, 205, 65);
	private final Color CHU = new Color(45, 50, 55);
	private final Color XANH = new Color(35, 145, 90);
	private final Color DO = new Color(210, 65, 55);

	// Tiền mặt
	private JTextField txtTienKhachDua;
	private JLabel lblTienThua;
	private JLabel lblTrangThaiTienMat;

	// Chuyển khoản
	private JLabel lblQR;
	private JLabel lblTrangThaiChuyenKhoan;

	private String maHoaDon;

	private CardLayout cardLayout;
	private JPanel cardPanel;

	private String phuongThuc = "TIEN_MAT";

	private ImageIcon layAnh(String tenAnh, int width, int height) {

		java.io.File file = new java.io.File("images/" + tenAnh);

		if (!file.exists()) {
			System.out.println("Không tìm thấy ảnh: " + file.getAbsolutePath());
			return null;
		}

		ImageIcon icon = new ImageIcon(file.getAbsolutePath());

		Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);

		return new ImageIcon(img);
	}

	public ThanhToanUI(BigDecimal tongTien, BiFunction<String, BigDecimal, Boolean> xuLyThanhToan, Runnable quayLai) {
		this.tongTien = tongTien;
		this.xuLyThanhToan = xuLyThanhToan;
		this.quayLai = quayLai;

		khoiTaoGiaoDien();
	}

	// ================= GIAO DIỆN CHÍNH =================

	private void khoiTaoGiaoDien() {

		setLayout(new BorderLayout());

		JPanel root = new JPanel(new BorderLayout(15, 15));
		root.setBackground(NEN);
		root.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

		// Header
		JLabel title = new JLabel("THANH TOÁN ĐƠN HÀNG");
		title.setFont(new Font("Arial", Font.BOLD, 23));
		title.setForeground(CHU);

		JLabel subtitle = new JLabel("ULTRAMART - HỆ THỐNG THANH TOÁN POS");
		subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
		subtitle.setForeground(Color.GRAY);

		JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
		header.setOpaque(false);
		header.add(title);
		header.add(subtitle);

		// Tổng tiền
		JPanel totalPanel = new JPanel(new BorderLayout());
		totalPanel.setBackground(Color.WHITE);
		totalPanel
				.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225, 225, 225)),
						BorderFactory.createEmptyBorder(12, 18, 12, 18)));

		JLabel lblTongTitle = new JLabel("TỔNG THANH TOÁN");
		lblTongTitle.setFont(new Font("Arial", Font.BOLD, 13));
		lblTongTitle.setForeground(Color.GRAY);

		JLabel lblTongTien = new JLabel(dinhDangTien.format(tongTien) + " VNĐ");
		lblTongTien.setFont(new Font("Arial", Font.BOLD, 28));
		lblTongTien.setForeground(DO);

		totalPanel.add(lblTongTitle, BorderLayout.WEST);
		totalPanel.add(lblTongTien, BorderLayout.EAST);

		// Chọn phương thức
		JPanel methodPanel = new JPanel(new GridLayout(1, 2, 10, 0));
		methodPanel.setOpaque(false);

		JButton btnTienMat = new JButton("TIỀN MẶT");
		JButton btnChuyenKhoan = new JButton("CHUYỂN KHOẢN");

		btnTienMat.setIcon(layAnh("tienmat.png", 35, 35));
		btnChuyenKhoan.setIcon(layAnh("nganhang.png", 35, 35));

		btnTienMat.setHorizontalTextPosition(SwingConstants.RIGHT);
		btnChuyenKhoan.setHorizontalTextPosition(SwingConstants.RIGHT);

		btnTienMat.setIconTextGap(10);
		btnChuyenKhoan.setIconTextGap(10);

		styleMethodButton(btnTienMat, true);
		styleMethodButton(btnChuyenKhoan, false);

		btnTienMat.addActionListener(e -> {
			phuongThuc = "TIEN_MAT";
			cardLayout.show(cardPanel, "TIEN_MAT");

			styleMethodButton(btnTienMat, true);
			styleMethodButton(btnChuyenKhoan, false);
		});

		btnChuyenKhoan.addActionListener(e -> {
			phuongThuc = "CHUYEN_KHOAN";
			cardLayout.show(cardPanel, "CHUYEN_KHOAN");

			styleMethodButton(btnTienMat, false);
			styleMethodButton(btnChuyenKhoan, true);

			if (lblQR.getIcon() == null) {
				taoMaQR();
			}
		});

		methodPanel.add(btnTienMat);
		methodPanel.add(btnChuyenKhoan);

		// Card nội dung
		cardLayout = new CardLayout();
		cardPanel = new JPanel(cardLayout);
		cardPanel.setOpaque(false);

		cardPanel.add(taoPanelTienMat(), "TIEN_MAT");
		cardPanel.add(taoPanelChuyenKhoan(), "CHUYEN_KHOAN");

		// Footer
		JPanel footer = new JPanel(new BorderLayout());
		footer.setOpaque(false);

		JButton btnHuy = new JButton("HỦY");
		btnHuy.setFont(new Font("Arial", Font.BOLD, 14));
		btnHuy.setPreferredSize(new Dimension(110, 46));
		btnHuy.addActionListener(e -> quayLai.run());

		JButton btnXacNhan = new JButton("XÁC NHẬN THANH TOÁN");
		btnXacNhan.setFont(new Font("Arial", Font.BOLD, 15));
		btnXacNhan.setPreferredSize(new Dimension(230, 46));
		btnXacNhan.setBackground(VANG);
		btnXacNhan.setForeground(CHU);
		btnXacNhan.setFocusPainted(false);
		btnXacNhan.setBorderPainted(false);
		btnXacNhan.addActionListener(e -> xacNhan());

		footer.add(btnHuy, BorderLayout.WEST);
		footer.add(btnXacNhan, BorderLayout.EAST);

		JPanel center = new JPanel(new BorderLayout(12, 12));
		center.setOpaque(false);
		center.add(totalPanel, BorderLayout.NORTH);
		center.add(methodPanel, BorderLayout.CENTER);

		JPanel main = new JPanel(new BorderLayout(0, 12));
		main.setOpaque(false);
		main.add(center, BorderLayout.NORTH);
		main.add(cardPanel, BorderLayout.CENTER);

		root.add(header, BorderLayout.NORTH);
		root.add(main, BorderLayout.CENTER);
		root.add(footer, BorderLayout.SOUTH);

		add(root, BorderLayout.CENTER);
	}

	private void styleMethodButton(JButton btn, boolean selected) {

		btn.setFont(new Font("Arial", Font.BOLD, 14));
		btn.setPreferredSize(new Dimension(0, 45));
		btn.setFocusPainted(false);

		btn.setBackground(selected ? VANG : Color.WHITE);
		btn.setForeground(CHU);
		btn.setBorder(BorderFactory.createLineBorder(selected ? VANG : new Color(220, 220, 220), 2));
	}

	// ================= PANEL TIỀN MẶT =================

	private JPanel taoPanelTienMat() {

		JPanel panel = CuaSoHoaDon.luoiCoGian(2, 12, 650);
		panel.setOpaque(false);

		// Thông tin tiền mặt
		JPanel info = taoCard();

		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

		JLabel lblTitle = taoLabel("THÔNG TIN TIỀN MẶT", 16, true);
		JLabel lblNhap = taoLabel("Tiền khách đưa (VNĐ)", 14, true);

		txtTienKhachDua = new JTextField(dinhDangTien.format(tongTien));
		ganBoLocTien(txtTienKhachDua, () -> true);

		txtTienKhachDua.setFont(new Font("Arial", Font.BOLD, 27));
		txtTienKhachDua.setHorizontalAlignment(SwingConstants.RIGHT);
		txtTienKhachDua.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));

		JLabel lblThua = taoLabel("TIỀN THỪA / CÒN THIẾU", 13, true);

		lblTienThua = taoLabel("0 VNĐ", 24, true);
		lblTienThua.setForeground(XANH);

		lblTrangThaiTienMat = taoLabel("Đã đủ tiền thanh toán", 12, true);
		lblTrangThaiTienMat.setForeground(XANH);

		info.add(lblTitle);
		info.add(Box.createVerticalStrut(35));
		info.add(lblNhap);
		info.add(Box.createVerticalStrut(10));
		info.add(txtTienKhachDua);
		info.add(Box.createVerticalStrut(15));

		// Tiền gợi ý khách trả
		info.add(taoLabel("TIỀN GỢI Ý KHÁCH TRẢ", 13, true));
		info.add(Box.createVerticalStrut(8));
		info.add(taoPanelTienGoiY());

		info.add(Box.createVerticalStrut(20));
		info.add(lblThua);
		info.add(Box.createVerticalStrut(10));
		info.add(lblTienThua);
		info.add(Box.createVerticalStrut(10));
		info.add(lblTrangThaiTienMat);

		txtTienKhachDua.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) {
				capNhatTienThua();
			}

			public void removeUpdate(DocumentEvent e) {
				capNhatTienThua();
			}

			public void changedUpdate(DocumentEvent e) {
				capNhatTienThua();
			}
		});

		// Bàn phím số
		JPanel keypadCard = taoCard();
		keypadCard.setLayout(new BorderLayout(0, 12));

		JLabel lblKeypad = taoLabel("BÀN PHÍM SỐ", 15, true);

		JPanel keypad = new JPanel(new GridLayout(4, 3, 10, 10));
		keypad.setOpaque(false);

		String[] phim = { "7", "8", "9", "4", "5", "6", "1", "2", "3", "C", "0", "⌫" };

		for (String p : phim) {

			JButton btn = new JButton(p);
			if ("⌫".equals(p)) {
				btn.setText("");
				btn.setToolTipText("Xóa chữ số cuối");
				btn.getAccessibleContext().setAccessibleName("Xóa chữ số cuối");
				btn.setIcon(new javax.swing.Icon() {
					public int getIconWidth() { return 26; }
					public int getIconHeight() { return 20; }
					public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
						var pen = (java.awt.Graphics2D) g.create();
						pen.translate(x,y);
						pen.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
						pen.setColor(c.getForeground());
						pen.setStroke(new java.awt.BasicStroke(2));
						pen.drawPolygon(new int[]{2,9,24,24,9},new int[]{10,3,3,17,17},5);
						pen.drawLine(12,7,18,13);
						pen.drawLine(18,7,12,13);
						pen.dispose();
					}
				});
			}
			btn.setFont(new Font("Arial", Font.BOLD, 22));
			btn.setFocusPainted(false);
			btn.setBackground(Color.WHITE);
			btn.setPreferredSize(new Dimension(80, 65));

			btn.addActionListener(e -> xuLyPhim(p));
			keypad.add(btn);
		}

		keypadCard.add(lblKeypad, BorderLayout.NORTH);
		keypadCard.add(keypad, BorderLayout.CENTER);

		panel.add(info);
		panel.add(keypadCard);

		capNhatTienThua();

		return panel;
	}

	private JPanel taoPanelTienGoiY() {

		JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
		panel.setOpaque(false);

		// Các mức tiền gợi ý
		long[] mucTien = { 10000, 20000, 50000, 100000 };

		java.util.LinkedHashSet<Long> danhSach = new java.util.LinkedHashSet<>();

		for (long buoc : mucTien) {

			long tienGoiY = tongTien.divide(BigDecimal.valueOf(buoc), 0, RoundingMode.CEILING).longValueExact() * buoc;

			danhSach.add(tienGoiY);
		}

		for (long tien : danhSach) {

			JButton btn = new JButton(dinhDangTien.format(tien) + " VNĐ");

			btn.setFont(new Font("Arial", Font.BOLD, 13));
			btn.setBackground(new Color(255, 245, 215));
			btn.setForeground(CHU);
			btn.setFocusPainted(false);
			btn.setBorder(BorderFactory.createLineBorder(VANG));

			btn.addActionListener(e -> {
				txtTienKhachDua.setText(String.valueOf(tien));
				txtTienKhachDua.requestFocusInWindow();
			});

			panel.add(btn);
		}

		return panel;
	}
	// ================= PANEL CHUYỂN KHOẢN =================

	private JPanel taoPanelChuyenKhoan() {

		JPanel panel = CuaSoHoaDon.luoiCoGian(2, 12, 650);
		panel.setOpaque(false);

		// QR
		JPanel qrCard = taoCard();
		qrCard.setLayout(new BorderLayout(10, 10));

		JLabel qrTitle = taoLabel("QUÉT MÃ QR THANH TOÁN", 15, true);
		qrTitle.setHorizontalAlignment(SwingConstants.CENTER);

		lblQR = new JLabel(layAnh("qr.png", 280, 280), SwingConstants.CENTER);
		lblQR.setFont(new Font("Arial", Font.PLAIN, 13));

		JLabel qrNote = taoLabel("Sử dụng ứng dụng ngân hàng để quét mã", 12, false);
		qrNote.setHorizontalAlignment(SwingConstants.CENTER);

		qrCard.add(qrTitle, BorderLayout.NORTH);
		qrCard.add(lblQR, BorderLayout.CENTER);
		qrCard.add(qrNote, BorderLayout.SOUTH);

		// Thông tin ngân hàng
		JPanel bankCard = taoCard();
		bankCard.setLayout(new BoxLayout(bankCard, BoxLayout.Y_AXIS));

		JLabel bankTitle = taoLabel("THÔNG TIN TÀI KHOẢN", 15, true);

		bankCard.add(bankTitle);
		bankCard.add(Box.createVerticalStrut(25));

		themThongTin(bankCard, "Ngân hàng", TEN_NGAN_HANG);
		themThongTin(bankCard, "Số tài khoản", SO_TAI_KHOAN);
		themThongTin(bankCard, "Chủ tài khoản", TEN_TAI_KHOAN);

		JLabel lblAmount = taoLabel("SỐ TIỀN CẦN CHUYỂN", 13, true);
		JLabel lblAmountValue = taoLabel(dinhDangTien.format(tongTien) + " VNĐ", 24, true);
		lblAmountValue.setForeground(DO);

		bankCard.add(Box.createVerticalStrut(15));
		bankCard.add(lblAmount);
		bankCard.add(Box.createVerticalStrut(8));
		bankCard.add(lblAmountValue);

		themThongTin(bankCard, "Nội dung", "ULTRAMART");

		JButton btnCopy = new JButton("SAO CHÉP SỐ TÀI KHOẢN");
		btnCopy.setAlignmentX(Component.LEFT_ALIGNMENT);
		btnCopy.addActionListener(e -> {
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(SO_TAI_KHOAN), null);

			JOptionPane.showMessageDialog(this, "Đã sao chép số tài khoản!");
		});

		bankCard.add(Box.createVerticalStrut(15));
		bankCard.add(btnCopy);

		lblTrangThaiChuyenKhoan = taoLabel("● ĐANG CHỜ KHÁCH CHUYỂN KHOẢN", 12, true);
		lblTrangThaiChuyenKhoan.setForeground(new Color(200, 140, 20));

		bankCard.add(Box.createVerticalStrut(20));
		bankCard.add(lblTrangThaiChuyenKhoan);

		panel.add(qrCard);
		panel.add(bankCard);

		return panel;
	}

	private JPanel taoCard() {

		JPanel panel = new JPanel();
		panel.setBackground(Color.WHITE);
		panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225, 225, 225)),
				BorderFactory.createEmptyBorder(18, 18, 18, 18)));

		return panel;
	}

	private JLabel taoLabel(String text, int size, boolean bold) {

		JLabel label = new JLabel(text);
		label.setFont(new Font("Arial", bold ? Font.BOLD : Font.PLAIN, size));
		label.setForeground(CHU);

		return label;
	}

	private void themThongTin(JPanel panel, String title, String value) {

		panel.add(Box.createVerticalStrut(13));
		panel.add(taoLabel(title, 12, false));
		panel.add(Box.createVerticalStrut(5));
		panel.add(taoLabel(value, 15, true));
	}

	// ================= BÀN PHÍM SỐ =================

	private void xuLyPhim(String phim) {

		String hienTai = txtTienKhachDua.getText().replace(",", "");

		if (phim.equals("C")) {
			txtTienKhachDua.setText("");

		} else if (phim.equals("⌫")) {

			if (!hienTai.isEmpty()) {
				txtTienKhachDua.setText(hienTai.substring(0, hienTai.length() - 1));
			}

		} else {
			txtTienKhachDua.setText(hienTai + phim);
		}

		txtTienKhachDua.requestFocusInWindow();
	}

	static void ganBoLocTien(JTextField oNhap, java.util.function.BooleanSupplier nhomHangNghin) {
		((AbstractDocument) oNhap.getDocument()).setDocumentFilter(new BoLocTienMat(oNhap, nhomHangNghin));
		oNhap.setText(oNhap.getText());
	}

	static BigDecimal docSoTien(String text) {
		return new BigDecimal(text.replace(",", "").strip());
	}

	private static final class BoLocTienMat extends DocumentFilter {
		private final JTextField oNhap;
		private final java.util.function.BooleanSupplier nhomHangNghin;

		BoLocTienMat(JTextField oNhap, java.util.function.BooleanSupplier nhomHangNghin) {
			this.oNhap = oNhap;
			this.nhomHangNghin = nhomHangNghin;
		}

		@Override
		public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
				throws BadLocationException {
			replace(fb, offset, 0, text, attr);
		}

		@Override
		public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
			replace(fb, offset, length, "", null);
		}

		@Override
		public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attr)
				throws BadLocationException {
			String cu = fb.getDocument().getText(0, fb.getDocument().getLength());
			if (text != null && text.equals(oNhap.getClientProperty("hint")) && offset == 0 && length == cu.length()) {
				fb.replace(0, cu.length(), text, attr);
				return;
			}
			String soCu = cu.replace(",", "");
			int dau = cu.substring(0, offset).replace(",", "").length();
			int cuoi = cu.substring(0, offset + length).replace(",", "").length();
			String chen = text == null ? "" : text.replace(",", "").trim();

			// Backspace/Delete cạnh dấu phẩy sẽ xóa chữ số kế bên dấu.
			if (length == 1 && chen.isEmpty() && cu.charAt(offset) == ','
					&& oNhap.getSelectionStart() == oNhap.getSelectionEnd()) {
				if (oNhap.getCaretPosition() > offset)
					dau--;
				else
					cuoi++;
			}

			String soMoi = soCu.substring(0, dau) + chen + soCu.substring(cuoi);
			if (!soMoi.isEmpty() && !soMoi.matches("[0-9]{1,16}(\\.[0-9]{0,2})?"))
				return;
			int dauCham = soMoi.indexOf('.');
			String phanNguyen = dauCham < 0 ? soMoi : soMoi.substring(0, dauCham);
			String phanLe = dauCham < 0 ? "" : soMoi.substring(dauCham);
			String hienThi = nhomHangNghin.getAsBoolean()
					? phanNguyen.replaceAll("(?<=\\d)(?=(?:\\d{3})+$)", ",") + phanLe : soMoi;

			int soKyTuTruocConTro = dau + chen.length();
			int viTri = 0;
			for (int dem = 0; dem < soKyTuTruocConTro && viTri < hienThi.length(); viTri++) {
				if (hienThi.charAt(viTri) != ',')
					dem++;
			}
			fb.replace(0, cu.length(), hienThi, attr);
			int viTriMoi = viTri;
			SwingUtilities.invokeLater(() -> {
				if (hienThi.equals(oNhap.getText())) {
					oNhap.setCaretPosition(viTriMoi);
				}
			});
		}
	}

	private BigDecimal layTienKhachDua() {
		String s = txtTienKhachDua.getText().replace(",", "").trim();
		if (!s.matches("[0-9]{1,16}(\\.[0-9]{1,2})?"))
			return BigDecimal.valueOf(-1);
		return docSoTien(s);
	}

	private void capNhatTienThua() {

		BigDecimal tienDua = layTienKhachDua();

		if (tienDua.compareTo(tongTien) >= 0) {

			lblTienThua.setText(dinhDangTien.format(HoaDon.tinhTienThua(tienDua, tongTien)) + " VNĐ");

			lblTienThua.setForeground(XANH);
			lblTrangThaiTienMat.setText("Đã đủ tiền thanh toán");
			lblTrangThaiTienMat.setForeground(XANH);

		} else {

			lblTienThua.setText(
					"Còn thiếu: " + dinhDangTien.format(HoaDon.tinhTienThua(tienDua.max(BigDecimal.ZERO), tongTien).negate()) + " VNĐ");

			lblTienThua.setForeground(DO);
			lblTrangThaiTienMat.setText("Chưa đủ tiền thanh toán");
			lblTrangThaiTienMat.setForeground(DO);
		}
	}

	// ================= TẠO MÃ QR =================

	private void taoMaQR() {

		try {
			String urlQR = "https://img.vietqr.io/image/" + BANK_ID + "-" + SO_TAI_KHOAN + "-compact2.png?amount="
					+ tongTien.stripTrailingZeros().toPlainString() + "&addInfo="
					+ URLEncoder.encode("ULTRAMART", StandardCharsets.UTF_8) + "&accountName="
					+ URLEncoder.encode(TEN_TAI_KHOAN, StandardCharsets.UTF_8);

			SwingWorker<Image, Void> worker = new SwingWorker<Image, Void>() {

				@Override
				protected Image doInBackground() throws Exception {

					BufferedImage image = ImageIO.read(new URL(urlQR));

					if (image == null) {
						throw new Exception("Không tải được QR");
					}

					return image.getScaledInstance(280, 280, Image.SCALE_SMOOTH);
				}

				@Override
				protected void done() {

					try {
						lblQR.setText("");
						lblQR.setIcon(new ImageIcon(get()));

					} catch (Exception e) {
						lblQR.setIcon(null);
						lblQR.setText(
								"<html><center>Không tải được mã QR" + "<br>Kiểm tra kết nối Internet</center></html>");
					}
				}
			};

			worker.execute();

		} catch (Exception e) {
			lblQR.setText("Không thể tạo mã QR");
		}
	}

	// ================= XÁC NHẬN THANH TOÁN =================

	private void xacNhan() {

		if (phuongThuc.equals("TIEN_MAT")) {

			BigDecimal tienDua = layTienKhachDua();

			if (tienDua.compareTo(tongTien) < 0) {
				JOptionPane.showMessageDialog(this, "Số tiền khách đưa chưa đủ!", "Thông báo",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			int chon = JOptionPane.showConfirmDialog(this,
					"Tổng thanh toán: " + dinhDangTien.format(tongTien) + " VNĐ\n" + "Khách đưa: "
							+ dinhDangTien.format(tienDua) + " VNĐ\n" + "Tiền thừa: "
							+ dinhDangTien.format(HoaDon.tinhTienThua(tienDua, tongTien)) + " VNĐ\n\nXác nhận hoàn tất thanh toán?",
					"Xác nhận thanh toán", JOptionPane.YES_NO_OPTION);

			if (chon != JOptionPane.YES_OPTION)
				return;

		} else {

			int chon = JOptionPane.showConfirmDialog(this,
					"Bạn đã kiểm tra tài khoản ngân hàng và xác nhận " + "đã nhận đủ " + dinhDangTien.format(tongTien)
							+ " VNĐ chưa?\n\n" + "Xác nhận hoàn tất thanh toán?",
					"Xác nhận chuyển khoản", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

			if (chon != JOptionPane.YES_OPTION)
				return;
		}

		// Dùng chung callback lưu hóa đơn
		String giaTriPhuongThuc = phuongThuc.equals("TIEN_MAT") ? "Tiền mặt" : "Ngân hàng";
		if (xuLyThanhToan != null && Boolean.TRUE.equals(
				xuLyThanhToan.apply(giaTriPhuongThuc, phuongThuc.equals("TIEN_MAT") ? layTienKhachDua() : tongTien))) {
			quayLai.run();
		}
	}
}

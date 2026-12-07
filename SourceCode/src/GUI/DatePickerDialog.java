package GUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Small reusable calendar for date fields, with Monday as the first weekday.
 */
public final class DatePickerDialog {
	private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(java.time.format.ResolverStyle.STRICT);

	private DatePickerDialog() {
	}

	public static String dinhDang(LocalDate date) {
		return date.format(DISPLAY_FORMAT);
	}

	/**
	 * Đọc định dạng dd/MM/yyyy; vẫn nhận ISO cũ để các dữ liệu đã nhập không bị
	 * mất.
	 */
	public static LocalDate docNgay(String value) {
		try {
			return LocalDate.parse(value.trim(), DISPLAY_FORMAT);
		} catch (Exception ignored) {
			return LocalDate.parse(value.trim());
		}
	}

	static void tuChenGachNgay(JTextField oNgay) {
		var vanBan = (javax.swing.text.AbstractDocument) oNgay.getDocument();
		vanBan.setDocumentFilter(new javax.swing.text.DocumentFilter() {
			@Override
			public void insertString(FilterBypass boQua, int viTri, String nhap,
					javax.swing.text.AttributeSet thuocTinh) throws javax.swing.text.BadLocationException {
				replace(boQua, viTri, 0, nhap, thuocTinh);
			}

			@Override
			public void replace(FilterBypass boQua, int viTri, int doDai, String nhap,
					javax.swing.text.AttributeSet thuocTinh) throws javax.swing.text.BadLocationException {
				var taiLieu = boQua.getDocument();
				if (nhap != null && nhap.length() == 1 && viTri + doDai == taiLieu.getLength()) {
					String phanTruoc = taiLieu.getText(0, viTri);
					if ("/.-".contains(nhap)) {
						if (phanTruoc.endsWith("/")) return;
						nhap = "/";
					} else if (nhap.matches("[0-9]")) {
						String sauKhiNhap = phanTruoc + nhap;
						if (sauKhiNhap.matches("[0-9]{2}|[0-9]{1,2}/[0-9]{2}")) {
							nhap += "/";
						}
					}
				}
				boQua.replace(viTri, doDai, nhap, thuocTinh);
			}

			@Override
			public void remove(FilterBypass boQua, int viTri, int doDai)
					throws javax.swing.text.BadLocationException {
				var taiLieu = boQua.getDocument();
				if (doDai == 1 && viTri > 0 && viTri == taiLieu.getLength() - 1
						&& "/".equals(taiLieu.getText(viTri, 1))) {
					boQua.remove(viTri - 1, 2);
				} else {
					boQua.remove(viTri, doDai);
				}
			}
		});
	}

	static LocalDate docNgayLoc(String giaTri, String ten) {
		if (giaTri == null || giaTri.isBlank()) return null;
		String nhap = giaTri.strip();
		String chuan = nhap.replaceAll("\\s*[/.-]\\s*", "/");
		if (chuan.matches("[0-9]{8}"))
			chuan = chuan.substring(0, 2) + "/" + chuan.substring(2, 4) + "/" + chuan.substring(4);
		if (!chuan.matches("[0-9]{1,2}/[0-9]{1,2}/[0-9]{4}"))
			throw new IllegalArgumentException(ten + ": nhập ngày, tháng và năm. Ví dụ 2/3/2026.");
		String[] phan = chuan.split("/");
		int ngay = Integer.parseInt(phan[0]);
		int thang = Integer.parseInt(phan[1]);
		int nam = Integer.parseInt(phan[2]);
		if (ngay < 1 || ngay > 31 || thang < 1 || thang > 12 || nam < 1 || nam > 9998)
			throw new IllegalArgumentException(ten + ": ngày 01–31, tháng 01–12, năm 0001–9998.");
		java.time.YearMonth ky = java.time.YearMonth.of(nam, thang);
		LocalDate hopLe = ky.atDay(Math.min(ngay, ky.lengthOfMonth()));
		return hopLe;
	}

	static LocalDate chuanHoaNgayLoc(JTextField oNgay, String ten, java.util.function.Consumer<String> thongBao) {
		String nhap = oNgay.getText().strip();
		LocalDate ngay = docNgayLoc(nhap, ten);
		if (ngay == null) return null;
		String chuan = dinhDang(ngay);
		String soDau = nhap.split("\\s*[/.-]\\s*", 2)[0];
		int ngayNhap = Integer.parseInt(soDau.substring(0, Math.min(2, soDau.length())));
		if (!chuan.equals(nhap)) oNgay.setText(chuan);
		if (ngayNhap != ngay.getDayOfMonth())
			thongBao.accept(ten + " " + nhap + " không tồn tại. Đã chỉnh về " + chuan + ".");
		return ngay;
	}

	static LocalDate mocNgayLoc(JTextField oNgay) {
		try {
			return docNgayLoc(oNgay.getText(), "");
		} catch (IllegalArgumentException ex) {
			return null;
		}
	}

	public static JButton taoNutChonNgay(Component parent, JTextField field) {
		return taoNutChonNgay(parent, field, () -> {
		});
	}

	public static JButton taoNutChonNgay(Component parent, JTextField field, Runnable onChanged) {
		return taoNutChonNgay(parent, field, onChanged, false);
	}

	public static JButton taoNutChonNgay(Component parent, JTextField field, Runnable onChanged,
			boolean confirmSelection) {
		return taoNutChonNgay(parent, field, onChanged, confirmSelection, date -> true);
	}

	private static JButton taoNutChonNgay(Component parent, JTextField field, Runnable onChanged,
			boolean confirmSelection, java.util.function.Predicate<LocalDate> ngayHopLe) {
		JButton button = new JButton(new CalendarIcon());
		button.setToolTipText("Chọn ngày từ lịch");
		button.setPreferredSize(new Dimension(24, 26));
		button.setMargin(new Insets(0, 0, 0, 0));
		button.setBackground(Color.WHITE);
		button.setBorder(BorderFactory.createLineBorder(new Color(215, 220, 226)));
		button.setFocusPainted(false);
		button.addActionListener(event -> hienThi(parent, field, onChanged, confirmSelection, ngayHopLe));
		return button;
	}

	public static JPanel taoONgay(Component parent, JTextField field) {
		return taoONgay(parent, field, () -> {
		});
	}

	public static JPanel taoONgay(Component parent, JTextField field, Runnable onChanged) {
		return taoONgay(parent, field, onChanged, false);
	}

	public static JPanel taoONgay(Component parent, JTextField field, Runnable onChanged, boolean confirmSelection) {
		return taoONgay(parent, field, onChanged, confirmSelection, date -> true);
	}

	public static JPanel taoONgay(Component parent, JTextField field, Runnable onChanged,
			boolean confirmSelection, java.util.function.Predicate<LocalDate> ngayHopLe) {
		JPanel row = new JPanel(new BorderLayout(3, 0));
		row.setOpaque(false);
		row.add(field, BorderLayout.CENTER);
		row.add(taoNutChonNgay(parent, field, onChanged, confirmSelection, ngayHopLe), BorderLayout.EAST);
		return row;
	}

	private static void hienThi(Component parent, JTextField field, Runnable onChanged, boolean confirmSelection,
			java.util.function.Predicate<LocalDate> ngayHopLe) {
		LocalDate initial = LocalDate.now();
		try {
			initial = docNgay(field.getText());
		} catch (Exception ignored) {
		}
		Window owner = SwingUtilities.getWindowAncestor(parent);
		JDialog dialog = new JDialog(owner, "Chọn ngày", Dialog.ModalityType.APPLICATION_MODAL);
		dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		dialog.setResizable(false);

		YearMonth[] month = { YearMonth.from(initial) };
		LocalDate[] pendingSelection = { initial };
		JPanel content = new JPanel(new BorderLayout(8, 8));
		content.setBorder(new EmptyBorder(12, 12, 12, 12));

		JPanel heading = new JPanel(new BorderLayout(8, 0));
		JButton previous = new JButton("‹");
		JButton next = new JButton("›");
		JComboBox<String> months = new JComboBox<>();
		for (int m = 1; m <= 12; m++) months.addItem("Tháng " + m);
		JComboBox<Integer> years = new JComboBox<>();
		for (int y = Math.min(1900, initial.getYear()); y <= Math.max(initial.getYear(), LocalDate.now().getYear() + 20); y++)
			years.addItem(y);
		JPanel selectors = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
		selectors.add(months);
		selectors.add(new JLabel("Năm"));
		selectors.add(years);
		heading.add(previous, BorderLayout.WEST);
		heading.add(selectors, BorderLayout.CENTER);
		heading.add(next, BorderLayout.EAST);

		JLabel ghiChu = new JLabel(" ");
		JPanel days = new JPanel(new GridLayout(7, 7, 3, 3));
		Runnable[] refresh = new Runnable[1];
		boolean[] syncing = {false};
		refresh[0] = () -> {
			syncing[0] = true;
			if (month[0].getYear() < years.getItemAt(0)) years.insertItemAt(month[0].getYear(), 0);
			if (month[0].getYear() > years.getItemAt(years.getItemCount()-1)) years.addItem(month[0].getYear());
			months.setSelectedIndex(month[0].getMonthValue()-1);
			years.setSelectedItem(month[0].getYear());
			syncing[0] = false;
			days.removeAll();
			for (DayOfWeek weekday : DayOfWeek.values()) {
				JLabel label = new JLabel(weekday.getDisplayName(TextStyle.SHORT, new Locale("vi")),
						SwingConstants.CENTER);
				label.setForeground(new Color(95, 100, 108));
				days.add(label);
			}
			LocalDate firstDay = month[0].atDay(1);
			int offset = firstDay.getDayOfWeek().getValue() - 1;
			for (int i = 0; i < offset; i++)
				days.add(new JLabel(""));
			for (int day = 1; day <= month[0].lengthOfMonth(); day++) {
				LocalDate date = month[0].atDay(day);
				JButton choice = new JButton(String.valueOf(day));
				choice.setPreferredSize(new Dimension(42, 36));
				choice.setMargin(new Insets(2, 2, 2, 2));
				choice.putClientProperty("ngayLich", date);
				toMauNgay(choice, date.equals(pendingSelection[0]));
				choice.setEnabled(ngayHopLe.test(date));
				choice.addActionListener(event -> {
					if (confirmSelection) {
						pendingSelection[0] = date;
						ghiChu.setText(" ");
						for (Component o : days.getComponents()) {
							if (o instanceof JButton nut)
								toMauNgay(nut, date.equals(nut.getClientProperty("ngayLich")));
						}
					} else {
						chotNgay(dialog, field, date, onChanged);
					}
				});
				if (confirmSelection) {
					choice.addMouseListener(new java.awt.event.MouseAdapter() {
						@Override public void mouseClicked(java.awt.event.MouseEvent e) {
							if (choice.isEnabled() && SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2)
								chotNgay(dialog, field, date, onChanged);
						}
					});
				}
				days.add(choice);
			}
			while (days.getComponentCount() < 49)
				days.add(new JLabel(""));
			days.revalidate();
			days.repaint();
		};

		java.awt.event.ActionListener jump = event -> {
			if (syncing[0]) return;
			YearMonth target = YearMonth.of((Integer) years.getSelectedItem(), months.getSelectedIndex() + 1);
			int day = pendingSelection[0].getDayOfMonth();
			month[0] = target;
			pendingSelection[0] = target.atDay(Math.min(day, target.lengthOfMonth()));
			ghiChu.setText(day == pendingSelection[0].getDayOfMonth() ? " " : "Đã chọn " + dinhDang(pendingSelection[0]) + ".");
			refresh[0].run();
		};
		months.addActionListener(jump);
		years.addActionListener(jump);

		previous.addActionListener(event -> {
			int ngayCu = pendingSelection[0].getDayOfMonth();
			doiThang(month, pendingSelection, -1);
			ghiChu.setText(ngayCu == pendingSelection[0].getDayOfMonth() ? " "
					: "Tháng không có ngày " + ngayCu + ". Đã chọn " + dinhDang(pendingSelection[0]) + ".");
			refresh[0].run();
		});
		next.addActionListener(event -> {
			int ngayCu = pendingSelection[0].getDayOfMonth();
			doiThang(month, pendingSelection, 1);
			ghiChu.setText(ngayCu == pendingSelection[0].getDayOfMonth() ? " "
					: "Tháng không có ngày " + ngayCu + ". Đã chọn " + dinhDang(pendingSelection[0]) + ".");
			refresh[0].run();
		});

		JButton today = new JButton("Hôm nay");
		today.setEnabled(ngayHopLe.test(LocalDate.now()));
		JButton cancel = new JButton("Hủy");
		JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		footer.add(today);
		footer.add(cancel);
		JButton ok = new JButton("OK");
		if (confirmSelection)
			footer.add(ok);
		today.addActionListener(event -> {
			LocalDate currentDate = LocalDate.now();
			if (confirmSelection) {
				month[0] = YearMonth.from(currentDate);
				pendingSelection[0] = currentDate;
				ghiChu.setText(" ");
				refresh[0].run();
			} else {
				field.setText(dinhDang(currentDate));
				onChanged.run();
				dialog.dispose();
			}
		});
		cancel.addActionListener(event -> dialog.dispose());
		ok.addActionListener(event -> {
			if (ngayHopLe.test(pendingSelection[0])) chotNgay(dialog, field, pendingSelection[0], onChanged);
			else ghiChu.setText("Ngày đã chọn nằm ngoài khoảng ngày hợp lệ.");
		});

		content.add(heading, BorderLayout.NORTH);
		content.add(days, BorderLayout.CENTER);
		JPanel phanDuoi = new JPanel(new BorderLayout(0, 5));
		phanDuoi.add(ghiChu, BorderLayout.NORTH);
		phanDuoi.add(footer, BorderLayout.SOUTH);
		content.add(phanDuoi, BorderLayout.SOUTH);
		dialog.setContentPane(content);
		refresh[0].run();
		dialog.pack();
		dialog.setLocationRelativeTo(parent);
		dialog.setVisible(true);
	}

	private static void chotNgay(JDialog hop, JTextField oNgay, LocalDate ngay, Runnable khiChon) {
		oNgay.setText(dinhDang(ngay));
		hop.dispose();
		khiChon.run();
	}

	private static void toMauNgay(JButton nut, boolean dangChon) {
		nut.setUI(new javax.swing.plaf.basic.BasicButtonUI());
		nut.setOpaque(true);
		nut.setContentAreaFilled(true);
		nut.setBackground(dangChon ? new Color(255, 211, 76) : Color.WHITE);
		nut.setForeground(Color.BLACK);
		nut.setFont(nut.getFont().deriveFont(dangChon ? Font.BOLD : Font.PLAIN));
		nut.setBorder(BorderFactory.createLineBorder(
				dangChon ? new Color(156, 107, 0) : new Color(221, 225, 230), dangChon ? 2 : 1));
	}

	private static void doiThang(YearMonth[] month, LocalDate[] selection, int difference) {
		YearMonth nextMonth = month[0].plusMonths(difference);
		int day = Math.min(selection[0].getDayOfMonth(), nextMonth.lengthOfMonth());
		month[0] = nextMonth;
		selection[0] = nextMonth.atDay(day);
	}

	private static final class CalendarIcon implements Icon {
		@Override
		public int getIconWidth() {
			return 16;
		}

		@Override
		public int getIconHeight() {
			return 16;
		}

		@Override
		public void paintIcon(Component component, Graphics graphics, int x, int y) {
			Graphics2D g = (Graphics2D) graphics.create();
			g.translate(x, y);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setColor(new Color(70, 78, 88));
			g.setStroke(new BasicStroke(1.4f));
			g.drawRoundRect(2, 3, 12, 11, 2, 2);
			g.drawLine(2, 6, 14, 6);
			g.drawLine(5, 1, 5, 5);
			g.drawLine(11, 1, 11, 5);
			g.fillRect(5, 8, 2, 2);
			g.fillRect(9, 8, 2, 2);
			g.dispose();
		}
	}
}

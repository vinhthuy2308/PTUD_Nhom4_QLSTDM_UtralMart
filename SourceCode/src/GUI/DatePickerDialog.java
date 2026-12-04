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
	private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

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

	public static JButton taoNutChonNgay(Component parent, JTextField field) {
		return taoNutChonNgay(parent, field, () -> {
		});
	}

	public static JButton taoNutChonNgay(Component parent, JTextField field, Runnable onChanged) {
		return taoNutChonNgay(parent, field, onChanged, false);
	}

	public static JButton taoNutChonNgay(Component parent, JTextField field, Runnable onChanged,
			boolean confirmSelection) {
		JButton button = new JButton(new CalendarIcon());
		button.setToolTipText("Chọn ngày từ lịch");
		button.setPreferredSize(new Dimension(24, 26));
		button.setMargin(new Insets(0, 0, 0, 0));
		button.setBackground(Color.WHITE);
		button.setBorder(BorderFactory.createLineBorder(new Color(215, 220, 226)));
		button.setFocusPainted(false);
		button.addActionListener(event -> hienThi(parent, field, onChanged, confirmSelection));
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
		JPanel row = new JPanel(new BorderLayout(3, 0));
		row.setOpaque(false);
		row.add(field, BorderLayout.CENTER);
		row.add(taoNutChonNgay(parent, field, onChanged, confirmSelection), BorderLayout.EAST);
		return row;
	}

	private static void hienThi(Component parent, JTextField field, Runnable onChanged, boolean confirmSelection) {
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
		JLabel monthName = new JLabel("", SwingConstants.CENTER);
		monthName.setFont(new Font("Arial", Font.BOLD, 14));
		heading.add(previous, BorderLayout.WEST);
		heading.add(monthName, BorderLayout.CENTER);
		heading.add(next, BorderLayout.EAST);

		JPanel days = new JPanel(new GridLayout(7, 7, 3, 3));
		Runnable[] refresh = new Runnable[1];
		refresh[0] = () -> {
			monthName.setText(
					month[0].getMonth().getDisplayName(TextStyle.FULL, new Locale("vi")) + " " + month[0].getYear());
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
				choice.setMargin(new Insets(2, 2, 2, 2));
				if (date.equals(pendingSelection[0]))
					choice.setBackground(new Color(255, 224, 130));
				choice.addActionListener(event -> {
					if (confirmSelection) {
						pendingSelection[0] = date;
						refresh[0].run();
					} else {
						field.setText(dinhDang(date));
						onChanged.run();
						dialog.dispose();
					}
				});
				days.add(choice);
			}
			while (days.getComponentCount() < 49)
				days.add(new JLabel(""));
			days.revalidate();
			days.repaint();
		};

		previous.addActionListener(event -> {
			doiThang(month, pendingSelection, -1);
			refresh[0].run();
		});
		next.addActionListener(event -> {
			doiThang(month, pendingSelection, 1);
			refresh[0].run();
		});

		JButton today = new JButton("Hôm nay");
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
				refresh[0].run();
			} else {
				field.setText(dinhDang(currentDate));
				onChanged.run();
				dialog.dispose();
			}
		});
		cancel.addActionListener(event -> dialog.dispose());
		ok.addActionListener(event -> {
			field.setText(dinhDang(pendingSelection[0]));
			onChanged.run();
			dialog.dispose();
		});

		content.add(heading, BorderLayout.NORTH);
		content.add(days, BorderLayout.CENTER);
		content.add(footer, BorderLayout.SOUTH);
		dialog.setContentPane(content);
		refresh[0].run();
		dialog.pack();
		dialog.setLocationRelativeTo(parent);
		dialog.setVisible(true);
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

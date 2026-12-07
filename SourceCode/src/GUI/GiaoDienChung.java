package GUI;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicButtonUI;

/** Các màu và trạng thái chọn dùng chung trong ứng dụng. */
public final class GiaoDienChung {
	private GiaoDienChung() {
	}

	public static final Color BACKGROUND = new Color(247, 248, 250);
	public static final Color TEXT = new Color(43, 47, 53);
	public static final Color MUTED = new Color(100, 108, 120);
	public static final Color PRIMARY = new Color(255, 216, 82);
	public static final Color PRIMARY_HOVER = new Color(255, 226, 122);
	public static final Color TABLE_HEADER = new Color(255, 244, 202);
	public static final Color MENU_SELECTED = new Color(255, 226, 122);
	public static final Color MENU_HOVER = new Color(255, 239, 185);
	public static final Color SURFACE_MUTED = new Color(238, 240, 243);
	public static final Color ROW_ALTERNATE = new Color(246, 247, 249);
	public static final Color SELECTION = new Color(255, 239, 185);
	public static final Color BORDER = new Color(218, 222, 228);
	public static final Color ACCENT_DARK = new Color(113, 80, 0);
	public static final Color ERROR = new Color(178, 63, 48);

	/** Icon dấu cộng đơn giản, không phụ thuộc ký tự/font hoặc tệp ảnh. */
	public static Icon iconDauCong(int size) {
		return new Icon() {
			@Override
			public int getIconWidth() {
				return size;
			}

			@Override
			public int getIconHeight() {
				return size;
			}

			@Override
			public void paintIcon(Component component, Graphics graphics, int x, int y) {
				Graphics2D g = (Graphics2D) graphics.create();
				int padding = Math.max(3, size / 4);
				int center = size / 2;
				g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g.setColor(component.isEnabled() ? component.getForeground() : Color.GRAY);
				g.setStroke(new BasicStroke(Math.max(2f, size / 7f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.drawLine(x + center, y + padding, x + center, y + size - padding);
				g.drawLine(x + padding, y + center, x + size - padding, y + center);
				g.dispose();
			}
		};
	}

	/** Nút chính vàng đặc, không phụ thuộc kiểu vẽ mặc định của hệ điều hành. */
	public static void apDungNutVang(AbstractButton button) {
		button.setUI(new BasicButtonUI());
		button.setBackground(PRIMARY);
		button.setForeground(TEXT);
		button.setOpaque(true);
		button.setContentAreaFilled(true);
		button.setFocusPainted(false);
		button.setRolloverEnabled(false);
	}

	/** Áp dụng màu chọn thống nhất cho bảng, danh sách, cây và menu Swing. */
	public static void apDungMauChon() {
		UIManager.put("Table.selectionBackground", SELECTION);
		UIManager.put("Table.selectionForeground", TEXT);
		UIManager.put("List.selectionBackground", SELECTION);
		UIManager.put("List.selectionForeground", TEXT);
		UIManager.put("Tree.selectionBackground", SELECTION);
		UIManager.put("Tree.selectionForeground", TEXT);
		UIManager.put("Menu.selectionBackground", SELECTION);
		UIManager.put("Menu.selectionForeground", TEXT);
		UIManager.put("MenuItem.selectionBackground", SELECTION);
		UIManager.put("MenuItem.selectionForeground", TEXT);
	}

}

package GUI;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

/** Dùng chung giao diện thanh tìm kiếm cho các màn hình nghiệp vụ. */
public final class ThanhTimKiem {
	private ThanhTimKiem() {
	}

	public static JPanel tao(JTextField field, String goiY, Runnable khiTim) {
		JPanel row = new JPanel(new BorderLayout(8, 0));
		row.setOpaque(false);

		field.setToolTipText(goiY);
		field.setFont(new Font("Arial", Font.PLAIN, 15));
		field.setPreferredSize(new Dimension(0, 44));
		field.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(215, 220, 226)),
				BorderFactory.createEmptyBorder(0, 14, 0, 10)));

		SearchInput input = new SearchInput(field, goiY);

		JButton button = new JButton(new SearchIcon());
		button.setToolTipText("Tìm kiếm");
		button.setPreferredSize(new Dimension(48, 44));
		button.setBackground(Color.WHITE);
		button.setFocusPainted(false);
		button.setBorder(new LineBorder(new Color(215, 220, 226)));
		button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		button.addActionListener(event -> khiTim.run());
		field.addActionListener(event -> khiTim.run());

		row.add(input, BorderLayout.CENTER);
		row.add(button, BorderLayout.EAST);
		row.setPreferredSize(new Dimension(380, 44));
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
		row.putClientProperty("ultramart.thanhTimKiem", Boolean.TRUE);
		return row;
	}

	private static final class SearchInput extends JPanel {
		private final JTextField field;
		private final JLabel prompt;

		SearchInput(JTextField field, String text) {
			this.field = field;
			this.prompt = new JLabel(text);
			setLayout(null);
			setOpaque(false);
			prompt.setFont(field.getFont());
			prompt.setForeground(new Color(125, 130, 138));
			prompt.setFocusable(false);
			add(field);
			add(prompt);
			capNhatGoiY();
			field.getDocument().addDocumentListener(new DocumentListener() {
				private void update() {
					capNhatGoiY();
				}

				@Override
				public void insertUpdate(DocumentEvent event) {
					update();
				}

				@Override
				public void removeUpdate(DocumentEvent event) {
					update();
				}

				@Override
				public void changedUpdate(DocumentEvent event) {
					update();
				}
			});
			field.addFocusListener(new java.awt.event.FocusAdapter() {
				@Override
				public void focusGained(java.awt.event.FocusEvent event) {
					capNhatGoiY();
				}

				@Override
				public void focusLost(java.awt.event.FocusEvent event) {
					capNhatGoiY();
				}
			});
			prompt.addMouseListener(new java.awt.event.MouseAdapter() {
				@Override
				public void mousePressed(java.awt.event.MouseEvent event) {
					field.requestFocusInWindow();
				}
			});
		}

		private void capNhatGoiY() {
			prompt.setVisible(field.getText().isEmpty() && !field.isFocusOwner());
		}

		@Override
		public Dimension getPreferredSize() {
			return new Dimension(380, 44);
		}

		@Override
		public Dimension getMaximumSize() {
			return new Dimension(Integer.MAX_VALUE, 44);
		}

		@Override
		public void doLayout() {
			field.setBounds(0, 0, getWidth(), getHeight());
			prompt.setBounds(15, 0, Math.max(0, getWidth() - 20), getHeight());
		}
	}

	private static final class SearchIcon implements Icon {
		@Override
		public int getIconWidth() {
			return 18;
		}

		@Override
		public int getIconHeight() {
			return 18;
		}

		@Override
		public void paintIcon(Component component, Graphics graphics, int x, int y) {
			Graphics2D g = (Graphics2D) graphics.create();
			g.translate(x, y);
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setColor(new Color(48, 57, 66));
			g.setStroke(new BasicStroke(1.8f));
			g.drawOval(2, 2, 10, 10);
			g.drawLine(11, 11, 16, 16);
			g.dispose();
		}
	}
}

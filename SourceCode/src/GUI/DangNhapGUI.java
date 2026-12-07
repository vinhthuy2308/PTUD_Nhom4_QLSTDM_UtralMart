package GUI;

import Controller.DangNhapController;
import Entity.TaiKhoan;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Path2D;
import java.io.File;

/** Màn hình đăng nhập theo mẫu UltraMart. */
public class DangNhapGUI extends JFrame {
	private static final Color ORANGE = new Color(255, 125, 22);
	private static final Color PALE = new Color(255, 248, 225);
	private final RoundedTextField txtTaiKhoan = new RoundedTextField();
	private final JPasswordField txtMatKhau = new JPasswordField();
	private RoundedPanel panelMatKhau;
	private final JLabel loiTaiKhoan = loiLabel();
	private final JLabel loiMatKhau = loiLabel();
	private boolean daChamTaiKhoan;
	private boolean daChamMatKhau;
	private final DangNhapController controller = new DangNhapController();
	private JButton btnDangNhap;

	public DangNhapGUI() {
		setTitle("Đăng nhập - UltraMart");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setSize(840, 590);
		setMinimumSize(new Dimension(780, 550));
		setLocationRelativeTo(null);
		JPanel root = new JPanel(new GridLayout(1, 2));
		root.setBackground(Color.WHITE);
		root.add(taoThuongHieu());
		root.add(taoForm());
		setContentPane(root);
		UI.caiDatPhongToCuaSo();
		getRootPane().setDefaultButton(btnDangNhap);
	}

	private JPanel taoThuongHieu() {
		JPanel panel = new JPanel();
		panel.setBackground(PALE);
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBorder(new EmptyBorder(35, 24, 35, 24));
		panel.add(Box.createVerticalGlue());
		File file = new File("images", "logo.png");
		if (file.isFile()) {
			ImageIcon source = new ImageIcon(file.getAbsolutePath());
			Image scaledLogo = source.getImage().getScaledInstance(270, 220, Image.SCALE_SMOOTH);
			JLabel logo = new JLabel(new ImageIcon(scaledLogo));
			logo.setAlignmentX(Component.CENTER_ALIGNMENT);
			panel.add(logo);
		} else {
			JLabel logo = new JLabel("🛒 UltraMart");
			logo.setFont(new Font("Arial", Font.BOLD, 38));
			logo.setForeground(ORANGE);
			logo.setAlignmentX(Component.CENTER_ALIGNMENT);
			panel.add(logo);
		}
		panel.add(Box.createVerticalStrut(20));
		JLabel sloganTop = new JLabel("Ultraman giải cứu thế giới");
		sloganTop.setFont(new Font("Arial", Font.BOLD, 16));
		sloganTop.setForeground(ORANGE);
		sloganTop.setAlignmentX(Component.CENTER_ALIGNMENT);
		panel.add(sloganTop);
		panel.add(Box.createVerticalStrut(3));
		JLabel sloganBottom = new JLabel("Ultramart giải cứu ngôi nhà của bạn");
		sloganBottom.setFont(new Font("Arial", Font.BOLD, 16));
		sloganBottom.setForeground(ORANGE);
		sloganBottom.setAlignmentX(Component.CENTER_ALIGNMENT);
		panel.add(sloganBottom);
		panel.add(Box.createVerticalGlue());
		return panel;
	}

	private JPanel taoForm() {
		JPanel outer = new JPanel(new GridBagLayout());
		outer.setBackground(Color.WHITE);
		JPanel form = new JPanel(new GridBagLayout());
		form.setBackground(Color.WHITE);
		form.setBorder(new EmptyBorder(28, 34, 28, 34));
		form.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

		GridBagConstraints c = new GridBagConstraints();
		c.gridx = 0;
		c.gridwidth = 1;
		c.weightx = 1;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.anchor = GridBagConstraints.WEST;

		JLabel title = new JLabel("ĐĂNG NHẬP");
		title.setFont(new Font("Arial", Font.BOLD, 29));
		title.setHorizontalAlignment(SwingConstants.CENTER);
		c.gridy = 0;
		c.anchor = GridBagConstraints.CENTER;
		c.insets = new Insets(0, 0, 28, 0);
		form.add(title, c);

		JLabel usernameLabel = label("Tên đăng nhập");
		c.gridy = 1;
		c.anchor = GridBagConstraints.WEST;
		c.insets = new Insets(0, 2, 5, 0);
		form.add(usernameLabel, c);

		styleField(txtTaiKhoan);
		c.gridy = 2;
		c.insets = new Insets(0, 0, 0, 0);
		form.add(txtTaiKhoan, c);

		c.gridy = 3;
		c.insets = new Insets(2, 0, 0, 0);
		form.add(loiTaiKhoan, c);

		JLabel passwordLabel = label("Mật khẩu");
		c.gridy = 4;
		c.insets = new Insets(14, 2, 5, 0);
		form.add(passwordLabel, c);

		RoundedPanel password = new RoundedPanel(new BorderLayout(6, 0));
		panelMatKhau = password;
		password.setBackground(new Color(255, 188, 96));
		password.setBorder(new EmptyBorder(0, 13, 0, 8));
		password.setPreferredSize(new Dimension(343, 44));
		password.setMinimumSize(new Dimension(180, 44));
		password.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
		txtMatKhau.setFont(new Font("Arial", Font.PLAIN, 16));
		txtMatKhau.setBorder(null);
		txtMatKhau.setOpaque(false);
		Icon eyeOpen = new EyeIcon(false);
		Icon eyeClosed = new EyeIcon(true);
		JToggleButton show = new JToggleButton(eyeOpen);
		show.setSelectedIcon(eyeClosed);
		show.setPreferredSize(new Dimension(34, 40));
		show.setToolTipText("Hiện/ẩn mật khẩu");
		show.setBorderPainted(false);
		show.setContentAreaFilled(false);
		show.setFocusPainted(false);
		show.addActionListener(event -> {
			txtMatKhau.setEchoChar(show.isSelected() ? (char) 0 : '•');
		});
		password.add(txtMatKhau, BorderLayout.CENTER);
		password.add(show, BorderLayout.EAST);
		c.gridy = 5;
		c.insets = new Insets(0, 0, 0, 0);
		form.add(password, c);

		c.gridy = 6;
		c.insets = new Insets(2, 0, 0, 0);
		form.add(loiMatKhau, c);

		c.gridy = 7;
		c.insets = new Insets(0, 0, 0, 0);
		btnDangNhap = new JButton("Đăng nhập");
		btnDangNhap.setFont(new Font("Arial", Font.BOLD, 23));
		btnDangNhap.setForeground(Color.WHITE);
		btnDangNhap.setBackground(ORANGE);
		btnDangNhap.setOpaque(true);
		btnDangNhap.setBorderPainted(false);
		btnDangNhap.setFocusPainted(false);
		btnDangNhap.setPreferredSize(new Dimension(164, 46));
		btnDangNhap.setMinimumSize(new Dimension(164, 46));
		btnDangNhap.setMaximumSize(new Dimension(164, 46));
		btnDangNhap.addActionListener(e -> dangNhap());
		c.fill = GridBagConstraints.NONE;
		c.anchor = GridBagConstraints.CENTER;
		c.insets = new Insets(34, 0, 0, 0);
		form.add(btnDangNhap, c);

		JButton quenMatKhau = new JButton("Quên mật khẩu?");
		quenMatKhau.setFont(new Font("Arial", Font.PLAIN, 14));
		quenMatKhau.setForeground(new Color(35, 108, 170));
		quenMatKhau.setBorderPainted(false);
		quenMatKhau.setContentAreaFilled(false);
		quenMatKhau.setFocusPainted(false);
		quenMatKhau.addActionListener(e -> quenMatKhau());
		c.gridy = 8;
		c.insets = new Insets(10, 0, 0, 0);
		form.add(quenMatKhau, c);

		txtTaiKhoan.getDocument().addDocumentListener(listener(() -> {
			if (!daChamTaiKhoan)
				return;
			String error = txtTaiKhoan.getText().trim().isEmpty() ? "Vui lòng nhập tên đăng nhập." : "";
			capNhatLoiDangNhap(txtTaiKhoan, loiTaiKhoan, error);
		}));
		txtMatKhau.getDocument().addDocumentListener(listener(() -> {
			if (!daChamMatKhau)
				return;
			String error = txtMatKhau.getPassword().length == 0 ? "Vui lòng nhập mật khẩu." : "";
			capNhatLoiDangNhap(txtMatKhau, loiMatKhau, error);
		}));
		txtTaiKhoan.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusLost(java.awt.event.FocusEvent event) {
				daChamTaiKhoan = true;
				String error = txtTaiKhoan.getText().trim().isEmpty() ? "Vui lòng nhập tên đăng nhập." : "";
				capNhatLoiDangNhap(txtTaiKhoan, loiTaiKhoan, error);
			}
		});
		txtMatKhau.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusLost(java.awt.event.FocusEvent event) {
				daChamMatKhau = true;
				String error = txtMatKhau.getPassword().length == 0 ? "Vui lòng nhập mật khẩu." : "";
				capNhatLoiDangNhap(txtMatKhau, loiMatKhau, error);
			}
		});
		GridBagConstraints formConstraints = new GridBagConstraints();
		formConstraints.gridx = 0;
		formConstraints.gridy = 0;
		formConstraints.fill = GridBagConstraints.HORIZONTAL;
		formConstraints.weightx = 1;
		formConstraints.weighty = 1;
		formConstraints.insets = new Insets(0, 8, 0, 8);
		outer.add(form, formConstraints);
		return outer;
	}

	private JLabel label(String text) {
		JLabel label = new JLabel(text);
		label.setFont(new Font("Arial", Font.PLAIN, 16));
		label.setHorizontalAlignment(SwingConstants.LEFT);
		label.setBorder(new EmptyBorder(0, 0, 5, 0));
		return label;
	}

	private void styleField(JTextField field) {
		field.setFont(new Font("Arial", Font.PLAIN, 16));
		field.setBackground(new Color(255, 188, 96));
		field.setOpaque(false);
		field.setBorder(new EmptyBorder(0, 14, 0, 14));
		field.setMinimumSize(new Dimension(180, 44));
		field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
		field.setPreferredSize(new Dimension(343, 44));
	}

	private JLabel note(String text) {
		JLabel label = new JLabel(text);
		label.setFont(new Font("Arial", Font.PLAIN, 10));
		label.setForeground(new Color(105, 110, 118));
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		label.setHorizontalAlignment(SwingConstants.LEFT);
		label.setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getPreferredSize().height));
		return label;
	}

	private static JLabel loiLabel() {
		JLabel label = new JLabel(" ");
		label.setFont(new Font("Arial", Font.BOLD, 10));
		label.setForeground(new Color(205, 35, 45));
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		label.setHorizontalAlignment(SwingConstants.LEFT);
		label.setMaximumSize(new Dimension(Integer.MAX_VALUE, label.getPreferredSize().height));
		return label;
	}

	private javax.swing.event.DocumentListener listener(Runnable update) {
		return new javax.swing.event.DocumentListener() {
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				update.run();
			}

			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				update.run();
			}

			public void changedUpdate(javax.swing.event.DocumentEvent e) {
				update.run();
			}
		};
	}

	private void capNhatLoiDangNhap(JComponent field, JLabel label, String message) {
		label.setText(message.isEmpty() ? " " : message);
		if (field == txtTaiKhoan) {
			txtTaiKhoan.setError(!message.isEmpty());
		} else {
			panelMatKhau.setError(!message.isEmpty());
		}
	}

	private static class RoundedTextField extends JTextField {
		private boolean error;

		void setError(boolean error) {
			this.error = error;
			repaint();
		}

		@Override
		protected void paintComponent(Graphics graphics) {
			Graphics2D g2 = (Graphics2D) graphics.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(getBackground());
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), 46, 46);
			if (error) {
				g2.setColor(new Color(205, 35, 45));
				g2.setStroke(new BasicStroke(2f));
				g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 44, 44);
			}
			g2.dispose();
			super.paintComponent(graphics);
		}
	}

	private static class RoundedPanel extends JPanel {
		private boolean error;

		RoundedPanel(LayoutManager layout) {
			super(layout);
			setOpaque(false);
		}

		void setError(boolean error) {
			this.error = error;
			repaint();
		}

		@Override
		protected void paintComponent(Graphics graphics) {
			Graphics2D g2 = (Graphics2D) graphics.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(getBackground());
			g2.fillRoundRect(0, 0, getWidth(), getHeight(), 46, 46);
			if (error) {
				g2.setColor(new Color(205, 35, 45));
				g2.setStroke(new BasicStroke(2f));
				g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 44, 44);
			}
			g2.dispose();
			super.paintComponent(graphics);
		}
	}

	/** Font-independent eye icon for the password visibility toggle. */
	private static class EyeIcon implements Icon {
		private final boolean crossedOut;

		EyeIcon(boolean crossedOut) {
			this.crossedOut = crossedOut;
		}

		@Override
		public int getIconWidth() {
			return 24;
		}

		@Override
		public int getIconHeight() {
			return 24;
		}

		@Override
		public void paintIcon(Component component, Graphics graphics, int x, int y) {
			Graphics2D g2 = (Graphics2D) graphics.create();
			g2.translate(x, y);
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(new Color(35, 35, 35));
			g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

			Path2D eye = new Path2D.Double();
			eye.moveTo(2.5, 12);
			eye.curveTo(7, 5.5, 17, 5.5, 21.5, 12);
			eye.curveTo(17, 18.5, 7, 18.5, 2.5, 12);
			g2.draw(eye);
			g2.drawOval(9, 9, 6, 6);
			g2.fillOval(11, 11, 2, 2);

			if (crossedOut) {
				g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g2.drawLine(4, 20, 20, 4);
			}
			g2.dispose();
		}
	}

	private void dangNhap() {
		String username = txtTaiKhoan.getText().trim();
		char[] password = txtMatKhau.getPassword();
		daChamTaiKhoan = true;
		daChamMatKhau = true;

		boolean missingRequiredField = false;
		if (username.isEmpty()) {
			capNhatLoiDangNhap(txtTaiKhoan, loiTaiKhoan, "Vui lòng nhập tên đăng nhập.");
			missingRequiredField = true;
		}
		if (password.length == 0) {
			capNhatLoiDangNhap(txtMatKhau, loiMatKhau, "Vui lòng nhập mật khẩu.");
			missingRequiredField = true;
		}
		if (missingRequiredField)
			return;

		try {
			controller.dangNhap(username, new String(password));
			UI frame = new UI();
			frame.setVisible(true);
			dispose();
		} catch (IllegalArgumentException ex) {
			capNhatLoiDangNhap(txtMatKhau, loiMatKhau,
					"Tài khoản hoặc mật khẩu không đúng, hoặc tài khoản đã bị khóa.");
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Không đăng nhập được", JOptionPane.ERROR_MESSAGE);
		} finally {
			java.util.Arrays.fill(password, '\0');
		}
	}

	private void quenMatKhau() {
		JTextField username = new JTextField(txtTaiKhoan.getText().trim(), 22);
		JTextField maNV = new JTextField(22);
		JTextField phone = new JTextField(22);
		JTextField email = new JTextField(22);
		JPasswordField password = new JPasswordField(22);
		JPasswordField confirm = new JPasswordField(22);
		JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
		form.add(new JLabel("Tên đăng nhập"));
		form.add(username);
		form.add(new JLabel("Mã nhân viên"));
		form.add(maNV);
		form.add(new JLabel("SĐT đã đăng ký"));
		form.add(phone);
		form.add(new JLabel("Email đã đăng ký"));
		form.add(email);
		form.add(new JLabel("Mật khẩu mới"));
		form.add(password);
		form.add(new JLabel("Nhập lại mật khẩu"));
		form.add(confirm);
		Object[] luaChon = { "Đặt lại mật khẩu", "Hủy" };
		try {
			while (JOptionPane.showOptionDialog(this, form, "Quên mật khẩu", JOptionPane.DEFAULT_OPTION,
					JOptionPane.PLAIN_MESSAGE, null, luaChon, luaChon[0]) == 0) {
				char[] raw = password.getPassword();
				char[] nhapLai = confirm.getPassword();
				try {
					boolean updated = controller.quenMatKhau(username.getText(), maNV.getText(), phone.getText(),
							email.getText(), raw, nhapLai);
					if (updated) {
						txtTaiKhoan.setText(username.getText().trim());
						txtMatKhau.setText("");
						JOptionPane.showMessageDialog(this, "Đã đặt lại mật khẩu. Hãy đăng nhập bằng mật khẩu mới.");
						txtMatKhau.requestFocusInWindow();
						return;
					}
					JOptionPane.showMessageDialog(this, "Thông tin không khớp hoặc tài khoản không đủ điều kiện.",
							"Chưa đặt lại được mật khẩu", JOptionPane.WARNING_MESSAGE);
				} catch (IllegalArgumentException ex) {
					JOptionPane.showMessageDialog(this, ex.getMessage(), "Kiểm tra dữ liệu nhập",
							JOptionPane.WARNING_MESSAGE);
				} catch (java.sql.SQLException ex) {
					JOptionPane.showMessageDialog(this, "Không cập nhật được mật khẩu. Kiểm tra kết nối SQL Server.",
							"Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
					return;
				} finally {
					java.util.Arrays.fill(raw, '\0');
					java.util.Arrays.fill(nhapLai, '\0');
					password.setText("");
					confirm.setText("");
				}
			}
		} finally {
			password.setText("");
			confirm.setText("");
		}
	}
}

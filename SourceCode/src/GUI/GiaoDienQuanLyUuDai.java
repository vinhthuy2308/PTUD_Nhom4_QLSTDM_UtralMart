package GUI;

import Controller.UuDaiController;
import Entity.UuDai;
import Entity.LoaiUuDai;
import Entity.TrangThaiUuDai;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.sql.Timestamp;
import java.text.*;
import java.util.*;
import java.util.List;
import java.time.LocalDate;
import java.time.ZoneId;

/** Màn hình tra cứu, lọc và tạo mới ưu đãi. */
public class GiaoDienQuanLyUuDai extends JPanel {
	private final Color ink = new Color(38, 43, 50), muted = new Color(105, 113, 125), green = new Color(255, 226, 122),
			pale = new Color(216, 245, 249);

	private final UuDaiController controller = new UuDaiController();
	private final JTextField search = new JTextField();
	private JCheckBox[] statusChecks, kindChecks, timeChecks;
	private boolean boQuaBoLocTimKiem;

	private final DefaultTableModel model = new DefaultTableModel(
			new String[] { "Mã", "Tên chương trình", "Loại", "Giá trị", "Điều kiện", "Thời gian", "Trạng thái" }, 0) {
		public boolean isCellEditable(int r, int c) {
			return false;
		}
	};

	private List<UuDai> all = new ArrayList<UuDai>();
	private JTable table;

	public GiaoDienQuanLyUuDai() {
		setOpaque(false);
		setBorder(new EmptyBorder(24, 16, 12, 16));
		setLayout(new BorderLayout(0, 16));
		if (!Util.PhienDangNhap.coQuyenQuanLy()) {
			add(new JLabel("Chức năng này chỉ dành cho quản lý."), BorderLayout.CENTER);
			return;
		}
		add(taoBoLoc(), BorderLayout.NORTH);
		add(taoBangKetQua(), BorderLayout.CENTER);
		taiDanhSach();
	}

	private JPanel taoBoLoc() {
		JPanel p = new JPanel(new BorderLayout(0, 9));
		p.setOpaque(true);
		p.setBackground(Color.WHITE);
		p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(224, 228, 233)),
				new EmptyBorder(10, 12, 10, 12)));

		search.setToolTipText("Tìm theo mã ưu đãi hoặc tên ưu đãi");
		search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			public void insertUpdate(javax.swing.event.DocumentEvent e) {
				apDungBoLoc();
			}

			public void removeUpdate(javax.swing.event.DocumentEvent e) {
				apDungBoLoc();
			}

			public void changedUpdate(javax.swing.event.DocumentEvent e) {
				apDungBoLoc();
			}
		});

		JPanel searchRow = ThanhTimKiem.tao(search, "Tìm theo mã ưu đãi hoặc tên ưu đãi", this::apDungBoLoc);

		JPanel grid = new JPanel(new GridLayout(1, 3, 25, 0));
		grid.setOpaque(false);

		statusChecks = taoNhomBoLoc("Trạng thái",
				new String[] { "Đang áp dụng", "Tạm ngưng", "Hết hạn", "Chưa bắt đầu", "Hết lượt" });
		kindChecks = taoNhomBoLoc("Loại ưu đãi", new String[] { "Giảm giá %", "Giảm tiền" });
		timeChecks = taoNhomBoLoc("Thời gian", new String[] { "Đang diễn ra", "Sắp diễn ra" });
		statusChecks[0].setSelected(true);

		grid.add(taoKhungLuaChon("Trạng thái", statusChecks));
		grid.add(taoKhungLuaChon("Loại ưu đãi", kindChecks));
		grid.add(taoKhungLuaChon("Thời gian", timeChecks));

		p.add(searchRow, BorderLayout.NORTH);
		p.add(grid, BorderLayout.CENTER);

		JPanel actions = new JPanel(new BorderLayout(10, 0));
		actions.setOpaque(false);
		JLabel hint = new JLabel("Lọc danh sách ưu đãi");
		hint.setForeground(muted);
		actions.add(hint, BorderLayout.WEST);

		JButton clear = taoNut("Xóa lọc", new Color(238, 240, 243), muted);
		clear.addActionListener(e -> {
			search.setText("");
			xoaDanhDau(statusChecks);
			xoaDanhDau(kindChecks);
			xoaDanhDau(timeChecks);
			apDungBoLoc();
		});
		JPanel clearActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		clearActions.setOpaque(false);
		clearActions.add(clear);
		actions.add(clearActions, BorderLayout.EAST);

		p.add(actions, BorderLayout.SOUTH);
		return p;
	}

	private ImageIcon layIconTimKiem() {
		java.io.File folder = new java.io.File(System.getProperty("user.dir", "."));
		for (int i = 0; folder != null && i < 8; i++, folder = folder.getParentFile()) {
			java.io.File image = new java.io.File(new java.io.File(folder, "images"), "search.png");
			if (image.isFile()) {
				ImageIcon icon = new ImageIcon(image.getAbsolutePath());
				if (icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
					return new ImageIcon(icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
				}
			}
		}
		java.net.URL resource = getClass().getResource("/images/search.png");
		if (resource != null) {
			ImageIcon icon = new ImageIcon(resource);
			if (icon.getIconWidth() > 0 && icon.getIconHeight() > 0) {
				return new ImageIcon(icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
			}
		}
		return null;
	}

	private JCheckBox[] taoNhomBoLoc(String label, String[] options) {
		JCheckBox[] boxes = new JCheckBox[options.length];

		for (int i = 0; i < options.length; i++) {
			JCheckBox box = new JCheckBox(options[i]);

			box.setOpaque(false);
			box.setFont(new Font("Arial", Font.PLAIN, 14));
			box.setForeground(new Color(0, 0, 0));
			box.setFocusable(false);

			box.setForeground(Color.BLACK);

			box.addItemListener(e -> {
				SwingUtilities.invokeLater(() -> {
					box.setForeground(Color.BLACK);
					box.repaint();
				});
			});

			box.addActionListener(e -> apDungBoLoc());

			boxes[i] = box;
		}

		return boxes;
	}

	private JPanel taoKhungLuaChon(String label, JCheckBox[] boxes) {
		JPanel p = new JPanel();
		p.setOpaque(false);
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

		JLabel l = new JLabel(label);
		l.setFont(new Font("Arial", 1, 14));
		l.setForeground(muted);
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		p.add(l);

		for (JCheckBox b : boxes) {
			b.setAlignmentX(Component.LEFT_ALIGNMENT);
			p.add(b);
		}

		return p;
	}

	private void xoaDanhDau(JCheckBox[] boxes) {
		for (JCheckBox b : boxes)
			b.setSelected(false);
	}

	private boolean duocChon(JCheckBox[] boxes, String value) {
		for (JCheckBox b : boxes)
			if (b.isSelected() && b.getText().equals(value))
				return true;

		return false;
	}

	private boolean coLuaChonNao(JCheckBox[] boxes) {
		for (JCheckBox b : boxes)
			if (b.isSelected())
				return true;

		return false;
	}

	private JPanel taoBangKetQua() {
		JPanel p = new JPanel(new BorderLayout(0, 16));
		p.setOpaque(false);

		JPanel title = new JPanel(new BorderLayout());
		title.setOpaque(false);

		JLabel h = new JLabel("Quản lý ưu đãi");
		h.setFont(new Font("Arial", 1, 28));
		h.setForeground(ink);
		title.add(h, BorderLayout.WEST);

		JButton add = taoNut("＋ Tạo ưu đãi mới", green, ink);
		add.setFont(new Font("Dialog", Font.BOLD, 16));
		GiaoDienChung.apDungNutVang(add);
		add.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(221, 177, 38)),
				new EmptyBorder(10, 18, 10, 18)));
//        add.setFont(new Font("Arial", 1, 16));
		add.addActionListener(e -> taoUuDai());
		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		actions.setOpaque(false);
		JButton view = taoNut("Xem chi tiết", new Color(238, 240, 243), ink);
		JButton edit = taoNut("Sửa", new Color(238, 240, 243), ink);
		view.addActionListener(e -> hienChiTietUuDaiDangChon());
		edit.addActionListener(e -> suaUuDaiDangChon());
		actions.add(view);
		actions.add(edit);
		actions.add(add);
		title.add(actions, BorderLayout.EAST);

		p.add(title, BorderLayout.NORTH);

		table = new JTable(model);
		table.setRowHeight(50);
		table.setFont(new Font("Arial", 0, 14));
		table.setShowVerticalLines(false);
		table.setFillsViewportHeight(true);
		table.getTableHeader().setFont(new Font("Arial", 1, 14));
		table.getTableHeader().setBackground(pale);
		table.getTableHeader().setPreferredSize(new Dimension(0, 43));

		table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
				super.getTableCellRendererComponent(t, v, s, f, r, c);
				setBorder(new EmptyBorder(0, 8, 0, 8));
				if (s) {
					// Màu nền khi click chọn hàng
					setBackground(GiaoDienChung.SELECTION);
					setForeground(GiaoDienChung.TEXT);
				} else {
					// Màu nền bình thường
					setBackground(r % 2 == 0 ? Color.WHITE : new Color(238, 240, 243));
					setForeground(Color.BLACK);
				}

				return this;
			}
		});

		table.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
					int row = table.rowAtPoint(e.getPoint());
					if (row >= 0) {
						table.setRowSelectionInterval(row, row);
						hienChiTietUuDaiDangChon();
					}
				}
			}
		});

		p.add(new JScrollPane(table), BorderLayout.CENTER);
		return p;
	}

	private JButton taoNut(String text, Color color, Color fg) {
		JButton b = new JButton(text);
		b.setBackground(color);
		b.setForeground(fg);
		b.setFocusPainted(false);
		b.setBorder(new EmptyBorder(10, 18, 10, 18));
		b.setFont(new Font("Arial", 1, 14));
		return b;
	}

	private UuDai layUuDaiDangChon() {
		if (table == null || table.getSelectedRow() < 0) {
			JOptionPane.showMessageDialog(this, "Chọn một ưu đãi trong bảng trước.", "Chưa chọn ưu đãi",
					JOptionPane.INFORMATION_MESSAGE);
			return null;
		}
		int row = table.convertRowIndexToModel(table.getSelectedRow());
		String ma = String.valueOf(model.getValueAt(row, 0));
		for (UuDai offer : all)
			if (offer.getMaUD().equals(ma))
				return offer;
		return null;
	}

	private void hienChiTietUuDaiDangChon() {
		UuDai u = layUuDaiDangChon();
		if (u == null)
			return;
		String info = "Mã ưu đãi: " + u.getMaUD() + "\nTên chương trình: " + u.getTenUD() + "\nLoại: " + layLoaiUuDai(u)
				+ "\nGiá trị: " + u.getGiaTri() + "\nĐiều kiện: " + (u.getMoTa() == null ? "—" : u.getMoTa())
				+ "\nThời gian: " + dinhDangThoiGian(u) + "\nSố lượng: " + u.getTongSoLuong() + "\nTrạng thái: "
				+ layTrangThaiUuDai(u, new Date());
		JTextArea details = new JTextArea(info, 9, 38);
		details.setEditable(false);
		details.setOpaque(false);
		details.setFont(new Font("Arial", Font.PLAIN, 14));
		JOptionPane.showMessageDialog(this, details, "Chi tiết ưu đãi", JOptionPane.INFORMATION_MESSAGE);
	}

	private void suaUuDaiDangChon() {
		UuDai u = layUuDaiDangChon();
		if (u != null)
			moFormUuDai(u);
	}

	private void taiDanhSach() {
		try {
			all = controller.getAll();
			apDungBoLoc();
		} catch (Exception ex) {
			model.setRowCount(0);
			model.addRow(new Object[] { "", "Không kết nối được CSDL", "", "", "", "", "" });
		}
	}

	public void datNoiDungTimKiem(String text) {
		search.setText(text == null ? "" : text);
		timKiemTatCa();
	}

	private void timKiemTatCa() {
		boQuaBoLocTimKiem = true;
		xoaDanhDau(statusChecks);
		xoaDanhDau(kindChecks);
		xoaDanhDau(timeChecks);
		hienThiDanhSach();
	}

	private void apDungBoLoc() {
		boQuaBoLocTimKiem = false;
		hienThiDanhSach();
	}

	private void hienThiDanhSach() {
		model.setRowCount(0);
		String q = search.getText().trim().toLowerCase(Locale.ROOT);
		Date now = new Date();

		for (UuDai u : all) {
			String st = layTrangThaiUuDai(u, now), k = layLoaiUuDai(u);

			if (!boQuaBoLocTimKiem && coLuaChonNao(statusChecks) && !duocChon(statusChecks, st))
				continue;

			if (!boQuaBoLocTimKiem && coLuaChonNao(kindChecks) && !duocChon(kindChecks, k))
				continue;

			boolean ongoing = controller.dangTrongThoiGian(u, doiGio(now));
			boolean upcoming = doiGio(now).isBefore(u.getNgayBD());

			if (!boQuaBoLocTimKiem && coLuaChonNao(timeChecks) && !((duocChon(timeChecks, "Đang diễn ra") && ongoing)
					|| (duocChon(timeChecks, "Sắp diễn ra") && upcoming)))
				continue;

			if (!q.isEmpty() && !u.getMaUD().toLowerCase(Locale.ROOT).contains(q)
					&& !u.getTenUD().toLowerCase(Locale.ROOT).contains(q))
				continue;

			model.addRow(
					new Object[] { u.getMaUD(), u.getTenUD(), k, u.getGiaTri(), u.getMoTa(), dinhDangThoiGian(u), st });
		}
	}

	private String layLoaiUuDai(UuDai u) {
		return u.getLoaiUuDai() == LoaiUuDai.GIAM_PHAN_TRAM ? "Giảm giá %" : "Giảm tiền";
	}

	private String layTrangThaiUuDai(UuDai u, Date now) {
		return controller.trangThaiHienThi(u, doiGio(now));
	}

	private String dinhDangThoiGian(UuDai u) {
		DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM");
		return u.getNgayBD().format(f) + "–" + u.getNgayKT().minusSeconds(1).format(f);
	}

	private LocalDateTime doiGio(Date ngay) {
		return LocalDateTime.ofInstant(ngay.toInstant(), ZoneId.systemDefault());
	}

	private Date doiDate(LocalDate ngay) {
		return Date.from(ngay.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}

	private class NgayPicker extends JPanel {
		private final JTextField hienThi = new JTextField();
		private final SimpleDateFormat dinhDang = new SimpleDateFormat("dd/MM/yyyy");
		private Date ngay;
		private Runnable callback;

		NgayPicker(Date ngayBanDau) {
			super(new BorderLayout(4, 0));
			hienThi.setEditable(true);
			hienThi.setFocusable(true);
			hienThi.setText(ngayBanDau == null ? "" : dinhDang.format(ngayBanDau));
			ngay = ngayBanDau;
			hienThi.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
				private void update() {
					ngay = parseDate(hienThi.getText());
					if (callback != null && ngay != null)
						callback.run();
				}

				public void insertUpdate(javax.swing.event.DocumentEvent e) {
					update();
				}

				public void removeUpdate(javax.swing.event.DocumentEvent e) {
					update();
				}

				public void changedUpdate(javax.swing.event.DocumentEvent e) {
					update();
				}
			});
			JButton moLich = new JButton("▦");
			moLich.setToolTipText("Chọn ngày trên lịch");
			moLich.addActionListener(e -> moLich());
			add(hienThi, BorderLayout.CENTER);
			add(moLich, BorderLayout.EAST);
		}

		Date getDate() {
			return parseDate(hienThi.getText());
		}

		private Date parseDate(String value) {
			try {
				dinhDang.setLenient(false);
				ParsePosition pos = new ParsePosition(0);
				Date parsed = dinhDang.parse(value.trim(), pos);
				return parsed != null && pos.getIndex() == value.trim().length() ? parsed : null;
			} catch (Exception ex) {
				return null;
			}
		}

		void onDateChanged(Runnable r) {
			callback = r;
		}

		private void datNgay(Date value) {
			Calendar c = Calendar.getInstance();
			c.setTime(value);
			c.set(Calendar.HOUR_OF_DAY, 0);
			c.set(Calendar.MINUTE, 0);
			c.set(Calendar.SECOND, 0);
			c.set(Calendar.MILLISECOND, 0);
			ngay = c.getTime();
			hienThi.setText(dinhDang.format(ngay));
			if (callback != null)
				callback.run();
		}

		private void moLich() {
			Calendar view = Calendar.getInstance();
			if (ngay != null)
				view.setTime(ngay);
			JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Chọn ngày",
					java.awt.Dialog.ModalityType.APPLICATION_MODAL);
			JPanel body = new JPanel(new BorderLayout(4, 6));
			JPanel head = new JPanel(new BorderLayout());
			JLabel month = new JLabel("", SwingConstants.CENTER);
			JButton prev = new JButton("‹"), next = new JButton("›");
			head.add(prev, BorderLayout.WEST);
			head.add(month, BorderLayout.CENTER);
			head.add(next, BorderLayout.EAST);
			JPanel days = new JPanel(new GridLayout(7, 7, 2, 2));
			body.add(head, BorderLayout.NORTH);
			body.add(days, BorderLayout.CENTER);
			Runnable render = () -> {
				month.setText(new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(view.getTime()));
				days.removeAll();
				for (String d : new String[] { "CN", "T2", "T3", "T4", "T5", "T6", "T7" })
					days.add(new JLabel(d, SwingConstants.CENTER));
				Calendar first = (Calendar) view.clone();
				first.set(Calendar.DAY_OF_MONTH, 1);
				int offset = first.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
				int count = first.getActualMaximum(Calendar.DAY_OF_MONTH);
				for (int i = 0; i < 42; i++) {
					int day = i - offset + 1;
					if (day < 1 || day > count) {
						days.add(new JLabel(""));
						continue;
					}
					JButton b = new JButton(String.valueOf(day));
					b.addActionListener(ev -> {
						Calendar selected = (Calendar) view.clone();
						selected.set(Calendar.DAY_OF_MONTH, day);
						datNgay(selected.getTime());
						dialog.dispose();
					});
					days.add(b);
				}
				days.revalidate();
				days.repaint();
			};
			prev.addActionListener(e -> {
				view.add(Calendar.MONTH, -1);
				render.run();
			});
			next.addActionListener(e -> {
				view.add(Calendar.MONTH, 1);
				render.run();
			});
			render.run();
			dialog.setContentPane(body);
			dialog.pack();
			dialog.setLocationRelativeTo(this);
			dialog.setVisible(true);
		}
	}

	private void taoUuDai() {
		moFormUuDai(null);
	}

	private void moFormUuDai(UuDai cu) {
		boolean sua = cu != null;
		final String maHienThi;
		try {
			maHienThi = sua ? cu.getMaUD() : controller.taoMaMoi();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Không cấp được mã ưu đãi", JOptionPane.ERROR_MESSAGE);
			return;
		}
		JTextField ma = new JTextField(maHienThi);
		ma.setEditable(false);
		ma.setToolTipText(sua ? "Mã ưu đãi đã lưu" : "Mã xem trước; hệ thống cấp mã chính thức khi lưu.");
		JTextField ten = new JTextField(sua ? cu.getTenUD() : "");
		JComboBox<LoaiUuDai> loai = new JComboBox<>(LoaiUuDai.values());
		JTextField giaTri = new JTextField(sua ? cu.getGiaTri().toPlainString() : "");
		JTextField moTa = new JTextField(sua ? cu.getMoTa() : "");
		JTextField toiThieu = new JTextField(sua ? cu.getGiaTriHoaDonToiThieu().toPlainString() : "0");
		JCheckBox thanhVien = new JCheckBox("Chỉ khách đã đăng ký", sua && cu.isChiDanhChoThanhVien());
		JTextField soLuot = new JTextField(sua ? String.valueOf(cu.getTongSoLuong()) : "100");
		JComboBox<TrangThaiUuDai> trangThai = new JComboBox<>(TrangThaiUuDai.values());
		NgayPicker bd = new NgayPicker(doiDate(sua ? cu.getNgayBD().toLocalDate() : LocalDate.now()));
		NgayPicker kt = new NgayPicker(
				doiDate(sua ? cu.getNgayKT().minusSeconds(1).toLocalDate() : LocalDate.now().plusDays(30)));
		if (sua) {
			loai.setSelectedItem(cu.getLoaiUuDai());
			trangThai.setSelectedItem(cu.getTrangThai());
		}
		JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
		String[] nhan = { "Mã ưu đãi", "Tên chương trình", "Loại", "Giá trị (% hoặc đồng)", "Tổng tối thiểu gồm VAT",
				"Đối tượng", "Ngày bắt đầu", "Áp dụng hết ngày", "Tổng lượt", "Trạng thái", "Mô tả" };
		Component[] oNhap = { ma, ten, loai, giaTri, toiThieu, thanhVien, bd, kt, soLuot, trangThai, moTa };
		for (int i = 0; i < nhan.length; i++) {
			form.add(new JLabel(nhan[i]));
			form.add(oNhap[i]);
		}
		while (JOptionPane.showConfirmDialog(this, form, sua ? "Sửa ưu đãi" : "Tạo ưu đãi",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
			try {
				if (bd.getDate() == null || kt.getDate() == null) {
					throw new IllegalArgumentException("Chọn ngày bắt đầu và ngày cuối áp dụng.");
				}
				LocalDate ngayDau = doiGio(bd.getDate()).toLocalDate();
				LocalDate ngayCuoi = doiGio(kt.getDate()).toLocalDate();
				LocalDateTime batDau = sua && ngayDau.equals(cu.getNgayBD().toLocalDate()) ? cu.getNgayBD()
						: ngayDau.atStartOfDay();
				LocalDateTime ketThuc = sua && ngayCuoi.equals(cu.getNgayKT().minusSeconds(1).toLocalDate())
						? cu.getNgayKT()
						: ngayCuoi.plusDays(1).atStartOfDay();
				UuDai u = new UuDai(ma.getText().trim(), ten.getText().trim(), (LoaiUuDai) loai.getSelectedItem(),
						new java.math.BigDecimal(giaTri.getText().trim()), batDau, ketThuc,
						new java.math.BigDecimal(toiThieu.getText().trim()), thanhVien.isSelected(),
						Integer.parseInt(soLuot.getText().trim()), sua ? cu.getSoLuotDaDung() : 0,
						(TrangThaiUuDai) trangThai.getSelectedItem(), moTa.getText().trim());
				if (sua) {
					controller.capNhat(u);
				} else {
					UuDai daLuu = controller.themUuDai(u);
					JOptionPane.showMessageDialog(this, "Đã tạo ưu đãi " + daLuu.getMaUD());
				}
				taiDanhSach();
				return;
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "Không lưu được ưu đãi",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}
}

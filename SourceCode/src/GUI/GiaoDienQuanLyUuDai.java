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
	private JCheckBox[] statusChecks, kindChecks;
	private JCheckBox[] scopeChecks, audienceChecks;
	private boolean daTai, dangTai;
	private final JLabel hint = new JLabel();

	private final DefaultTableModel model = new DefaultTableModel(new String[] { "Mã", "Tên chương trình",
			"Phạm vi / Loại", "Giá trị", "Điều kiện", "Thời gian", "Trạng thái" }, 0) {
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

		JPanel grid = new JPanel(new GridLayout(1, 4, 10, 0));
		grid.setOpaque(false);

		statusChecks = taoNhomBoLoc("Trạng thái",
				new String[] { "Đang áp dụng", "Tạm ngưng", "Hết hạn", "Chưa bắt đầu", "Hết lượt" });
		kindChecks = taoNhomBoLoc("Loại ưu đãi", new String[] { "Giảm giá %", "Giảm tiền" });
		scopeChecks = taoNhomBoLoc("Phạm vi",
				Arrays.stream(Entity.PhamViUuDai.values()).map(Object::toString).toArray(String[]::new));
		audienceChecks = taoNhomBoLoc("Khách áp dụng",
				new String[] { "Mọi khách hàng", "Tất cả thành viên", "Theo hạng thẻ" });

		grid.add(taoKhungLuaChon("Trạng thái", statusChecks));
		grid.add(taoKhungLuaChon("Loại ưu đãi", kindChecks));

		grid.add(taoKhungLuaChon("Phạm vi", scopeChecks));
		grid.add(taoKhungLuaChon("Khách áp dụng", audienceChecks));
		p.add(searchRow, BorderLayout.NORTH);
		p.add(grid, BorderLayout.CENTER);

		JPanel actions = new JPanel(new BorderLayout(10, 0));
		actions.setOpaque(false);
		hint.setText("Nhập mã, tên hoặc chọn điều kiện để xem ưu đãi.");
		hint.setForeground(muted);
		actions.add(hint, BorderLayout.WEST);

		JButton clear = taoNut("Xóa lọc", new Color(238, 240, 243), muted);
		clear.addActionListener(e -> {
			xoaTatCaBoLoc();
			search.setText("");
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
			box.setBackground(Color.WHITE);
			box.setFont(new Font("Arial", Font.PLAIN, 16));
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
		l.setFont(new Font("Arial", 1, 16));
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
		JButton taiLai = taoNut("Tải lại", Color.WHITE, ink);
		taiLai.addActionListener(e -> taiDanhSach());
		actions.add(taiLai);
		actions.add(view);
		actions.add(edit);
		actions.add(add);
		title.add(actions, BorderLayout.EAST);

		p.add(title, BorderLayout.NORTH);

		table = new JTable(model);
		table.setRowHeight(50);
		table.setFont(new Font("Arial", 0, 16));
		table.setShowVerticalLines(false);
		table.setFillsViewportHeight(true);
		table.getTableHeader().setFont(new Font("Arial", 1, 16));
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
		b.setFont(new Font("Arial", 1, 16));
		if (color.equals(green))
			GiaoDienChung.apDungNutVang(b);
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
		if (u != null)
			new FormUuDai(u, true).setVisible(true);
	}

	private void suaUuDaiDangChon() {
		UuDai u = layUuDaiDangChon();
		if (u != null)
			moFormUuDai(u);
	}

	private int lanTai;

	private void baoLoi(Exception ex) {
		Throwable e = ex instanceof java.util.concurrent.ExecutionException ? ex.getCause() : ex;
		JOptionPane.showMessageDialog(this, e.getMessage(), "Chưa thực hiện được", JOptionPane.ERROR_MESSAGE);
	}

	void taiDanhSach() {
		daTai = false;
		dangTai = false;
		++lanTai;
		if (statusChecks != null)
			apDungBoLoc();
	}

	private void taiKhiCan() {
		dangTai = true;
		hint.setText("Đang tải ưu đãi…");
		int lan = ++lanTai;
		new SwingWorker<List<UuDai>, Void>() {
			protected List<UuDai> doInBackground() throws Exception {
				return controller.getAll();
			}

			protected void done() {
				if (lan != lanTai)
					return;
				dangTai = false;
				try {
					all = get();
					daTai = true;
					apDungBoLoc();
				} catch (Exception ex) {
					hint.setText("Chưa tải được ưu đãi. Bấm Tải lại để thử lại.");
					baoLoi(ex);
				}
			}
		}.execute();
	}

	private String tomTatDieuKien(UuDai u) {
		return "Từ " + u.getGiaTriHoaDonToiThieu().toPlainString() + "đ; SL ≥ " + u.getSoLuongToiThieu()
				+ (u.getHangTheApDung().isEmpty() ? (u.isChiDanhChoThanhVien() ? "; Thành viên" : "; Mọi khách")
						: "; Hạng " + u.getHangTheApDung())
				+ (u.isChoKetHop() ? "; Cho kết hợp" : "; Không kết hợp");
	}

	public void datNoiDungTimKiem(String text) {
		if (statusChecks == null)
			return;
		xoaTatCaBoLoc();
		search.setText(text == null ? "" : text);
		apDungBoLoc();
	}

	private void xoaTatCaBoLoc() {
		for (JCheckBox[] group : new JCheckBox[][] { statusChecks, kindChecks, scopeChecks, audienceChecks })
			xoaDanhDau(group);
	}

	private void apDungBoLoc() {
		if (search.getText().isBlank() && !coLuaChonNao(statusChecks) && !coLuaChonNao(kindChecks)
				&& !coLuaChonNao(scopeChecks) && !coLuaChonNao(audienceChecks)) {
			model.setRowCount(0);
			hint.setText("Nhập mã, tên hoặc chọn điều kiện để xem ưu đãi.");
			return;
		}
		if (!daTai) {
			if (!dangTai)
				taiKhiCan();
			return;
		}
		hienThiDanhSach();
		hint.setText(model.getRowCount() + " ưu đãi phù hợp");
	}

	private void hienThiDanhSach() {
		model.setRowCount(0);
		String q = search.getText().trim().toLowerCase(Locale.ROOT);
		Date now = new Date();

		for (UuDai u : all) {
			String st = layTrangThaiUuDai(u, now), k = layLoaiUuDai(u);

			if (coLuaChonNao(statusChecks) && !duocChon(statusChecks, st))
				continue;

			if (coLuaChonNao(kindChecks) && !duocChon(kindChecks, k))
				continue;

			if (coLuaChonNao(scopeChecks) && !duocChon(scopeChecks, u.getPhamVi().toString()))
				continue;
			String audience = doiTuong(u);
			if (coLuaChonNao(audienceChecks) && !duocChon(audienceChecks, audience))
				continue;

			if (!q.isEmpty() && !u.getMaUD().toLowerCase(Locale.ROOT).contains(q)
					&& !u.getTenUD().toLowerCase(Locale.ROOT).contains(q))
				continue;

			model.addRow(new Object[] { u.getMaUD(), u.getTenUD(), u.getPhamVi() + " / " + k, u.getGiaTri(),
					tomTatDieuKien(u), dinhDangThoiGian(u), st });
		}
	}

	private static String doiTuong(UuDai u) {
		if (!u.getHangTheApDung().isEmpty())
			return "Theo hạng thẻ";
		return u.isChiDanhChoThanhVien() ? "Tất cả thành viên" : "Mọi khách hàng";
	}

	private String layLoaiUuDai(UuDai u) {
		return u.getLoaiUuDai() == LoaiUuDai.GIAM_PHAN_TRAM ? "Giảm giá %" : "Giảm tiền";
	}

	private String layTrangThaiUuDai(UuDai u, Date now) {
		return controller.trangThaiHienThi(u, doiGio(now));
	}

	private String dinhDangThoiGian(UuDai u) {
		DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy");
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
		new FormUuDai(cu, false).setVisible(true);
	}

	/** Form là nơi thu thập dữ liệu, không tính giảm giá hoặc viết SQL. */
	private final class FormUuDai extends JDialog {
		private final UuDai cu;
		private final boolean chiXem;
		private final JTextField ma = new JTextField("Cấp tự động khi lưu"), ten = new JTextField();
		private final JTextField giaTri = new JTextField("10"), tran = new JTextField("0"),
				toiThieu = new JTextField("0");
		private final JTextField sl = new JTextField("1"), tongLuot = new JTextField("100"),
				luotKhach = new JTextField("0");
		private final JTextArea moTa = new JTextArea(3, 18);
		private final JComboBox<Entity.PhamViUuDai> phamVi = new JComboBox<>(Entity.PhamViUuDai.values());
		private final JComboBox<LoaiUuDai> loai = new JComboBox<>(LoaiUuDai.values());
		private final JComboBox<TrangThaiUuDai> trangThai = new JComboBox<>(TrangThaiUuDai.values());
		private final JComboBox<String> doiTuong = new JComboBox<>(
				new String[] { "Mọi khách hàng", "Tất cả thành viên", "Theo hạng thẻ" });
		private final JCheckBox ketHop = new JCheckBox("Cho kết hợp ưu đãi sản phẩm với ưu đãi hóa đơn");
		private final JCheckBox voHan = new JCheckBox("Không giới hạn tổng lượt");
		private final Map<Entity.HANGTHE, JCheckBox> hang = new LinkedHashMap<>();
		private final List<Entity.SanPham> sanPhamDaChon = new ArrayList<>();
		private final DefaultTableModel dsChon = new DefaultTableModel(new String[] { "Mã SP", "Tên sản phẩm" }, 0) {
			public boolean isCellEditable(int r, int c) {
				return false;
			}
		};
		private final Map<Entity.DanhMucSanPham, JCheckBox> danhMucDaChon = new LinkedHashMap<>();
		private final JPanel danhMucPanel = new JPanel();
		private final JPanel phamViPanel = new JPanel(new CardLayout());
		private final OThoiGian batDau = new OThoiGian(LocalDate.now().atStartOfDay());
		private final OThoiGian ketThuc = new OThoiGian(LocalDate.now().plusDays(31).atStartOfDay());
		private final JButton luu = taoNut("Lưu ưu đãi", green, Color.BLACK);
		private boolean daTaiDanhMuc;
		private int lanTim;

		FormUuDai(UuDai cu, boolean chiXem) {
			super(SwingUtilities.getWindowAncestor(GiaoDienQuanLyUuDai.this),
					chiXem ? "Chi tiết ưu đãi" : cu == null ? "Tạo ưu đãi" : "Sửa ưu đãi",
					Dialog.ModalityType.APPLICATION_MODAL);
			this.cu = cu;
			this.chiXem = chiXem;
			setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			ma.setEditable(false);
			moTa.setLineWrap(true);
			moTa.setWrapStyleWord(true);
			JPanel content = new JPanel(new BorderLayout(12, 12));
			content.setBackground(Color.WHITE);
			content.setBorder(new EmptyBorder(18, 20, 18, 20));
			JLabel title = new JLabel(getTitle());
			title.setFont(new Font("Segoe UI", Font.BOLD, 26));
			content.add(title, BorderLayout.NORTH);
			JPanel noiDung = new JPanel();
			noiDung.setBackground(Color.WHITE);
			noiDung.setLayout(new BoxLayout(noiDung, BoxLayout.Y_AXIS));
			JPanel thongTin = new JPanel(new GridLayout(1, 2, 18, 0));
			thongTin.setOpaque(false);
			JPanel chung = form();
			them(chung, "Mã ưu đãi (tự động)", ma);
			them(chung, "Tên chương trình *", ten);
			them(chung, "Trạng thái", trangThai);
			them(chung, "Bắt đầu *", batDau);
			them(chung, "Ngừng áp dụng từ *", ketThuc);
			them(chung, "Mô tả", new JScrollPane(moTa));
			JPanel mucGiam = form();
			ThanhToanUI.ganBoLocTien(giaTri, () -> loai.getSelectedItem() == LoaiUuDai.GIAM_TIEN);
			ThanhToanUI.ganBoLocTien(tran, () -> true);
			ThanhToanUI.ganBoLocTien(toiThieu, () -> true);
			them(mucGiam, "Cách giảm giá", loai);
			them(mucGiam, "Mức giảm (% hoặc đồng) *", giaTri);
			JLabel nhanTran = them(mucGiam, "Số tiền giảm cao nhất (đ)", tran);
			them(mucGiam, "Cần mua từ (đ)", toiThieu);
			Runnable hienTran = () -> {
				boolean theoPhanTram = loai.getSelectedItem() == LoaiUuDai.GIAM_PHAN_TRAM;
				nhanTran.setVisible(theoPhanTram);
				tran.setVisible(theoPhanTram);
				mucGiam.revalidate();
				mucGiam.repaint();
			};
			loai.addActionListener(e -> {
				giaTri.setText(giaTri.getText());
				hienTran.run();
			});
			them(mucGiam, "Cần mua ít nhất (sản phẩm)", sl);
			tran.setToolTipText(
					"Nhập 0 nếu không giới hạn tiền giảm. Với ưu đãi sản phẩm, giới hạn tính trên mỗi dòng.");
			toiThieu.setToolTipText(
					"Nhập 0 nếu không yêu cầu mức mua. Chỉ tính tiền hàng nằm trong phạm vi chương trình.");
			sl.setToolTipText("Tổng số sản phẩm thuộc phạm vi chương trình cần mua để được giảm giá.");
			thongTin.add(chung);
			thongTin.add(mucGiam);
			noiDung.add(thongTin);
			JPanel apDung = new JPanel(new BorderLayout(8, 8));
			apDung.setBackground(Color.WHITE);
			apDung.setBorder(new EmptyBorder(4, 12, 10, 12));
			JPanel dau = form();
			them(dau, "Áp dụng cho", phamVi);
			apDung.add(dau, BorderLayout.NORTH);
			JPanel toanHoaDon = new JPanel();
			toanHoaDon.setBackground(Color.WHITE);
			toanHoaDon.setPreferredSize(new Dimension(0, 12));
			phamViPanel.add(toanHoaDon, "HOA_DON");
			phamViPanel.setBackground(Color.WHITE);
			phamViPanel.add(khungSanPham(), "SAN_PHAM");
			danhMucPanel.setLayout(new BoxLayout(danhMucPanel, BoxLayout.Y_AXIS));
			danhMucPanel.setBackground(Color.WHITE);
			danhMucPanel.setBorder(new EmptyBorder(8, 10, 8, 10));
			JPanel dm = new JPanel(new BorderLayout(0, 8));
			dm.setBackground(Color.WHITE);
			dm.add(new JLabel("Tích chọn các danh mục được áp dụng"), BorderLayout.NORTH);
			JScrollPane cuonDanhMuc = new JScrollPane(danhMucPanel);
			cuonDanhMuc.getViewport().setBackground(Color.WHITE);
			cuonDanhMuc.getVerticalScrollBar().setUnitIncrement(32);
			dm.add(cuonDanhMuc);
			phamViPanel.add(dm, "DANH_MUC");
			apDung.add(phamViPanel);
			noiDung.add(apDung);
			JPanel dieuKien = form();
			them(dieuKien, "Khách hàng áp dụng", doiTuong);
			JPanel ht = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
			ht.setOpaque(false);
			for (Entity.HANGTHE h : Entity.HANGTHE.values()) {
				JCheckBox b = new JCheckBox(tenHang(h));
				hang.put(h, b);
				ht.add(b);
			}
			them(dieuKien, "Hạng thẻ áp dụng *", ht);
			Component nhanHang = dieuKien.getComponent(dieuKien.getComponentCount() - 2);
			Runnable hienHang = () -> {
				boolean theoHang = doiTuong.getSelectedIndex() == 2;
				nhanHang.setVisible(theoHang);
				ht.setVisible(theoHang);
				dieuKien.revalidate();
			};
			doiTuong.addActionListener(e -> hienHang.run());
			hienHang.run();
			JPanel luot = new JPanel(new BorderLayout(12, 0));
			luot.setOpaque(false);
			luot.add(tongLuot);
			luot.add(voHan, BorderLayout.EAST);
			them(dieuKien, "Tổng số lượt được dùng", luot);
			them(dieuKien, "Mỗi khách dùng tối đa (lượt)", luotKhach);
			luotKhach.setToolTipText("Nhập 0 nếu không giới hạn số lượt mỗi khách.");
			them(dieuKien, "Kết hợp ưu đãi", ketHop);
			noiDung.add(dieuKien);
			JPanel khungCuon = new JPanel(new BorderLayout());
			khungCuon.setBackground(Color.WHITE);
			khungCuon.add(noiDung, BorderLayout.NORTH);
			JScrollPane cuon = new JScrollPane(khungCuon);
			cuon.setBorder(null);
			cuon.getViewport().setBackground(Color.WHITE);
			cuon.getVerticalScrollBar().setUnitIncrement(22);
			cuon.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
			content.add(cuon, BorderLayout.CENTER);
			JButton dong = taoNut("Đóng", Color.WHITE, Color.BLACK);
			dong.addActionListener(e -> dispose());
			JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
			buttons.setOpaque(false);
			buttons.add(dong);
			if (!chiXem) {
				GiaoDienChung.apDungNutVang(luu);
				buttons.add(luu);
				luu.addActionListener(e -> luu());
			}
			content.add(buttons, BorderLayout.SOUTH);
			setContentPane(content);
			phamVi.addActionListener(e -> capNhatPhamVi());
			voHan.addActionListener(e -> tongLuot.setEnabled(!voHan.isSelected()));
			if (cu != null) {
				ma.setText(cu.getMaUD());
				ten.setText(cu.getTenUD());
				loai.setSelectedItem(cu.getLoaiUuDai());
				trangThai.setSelectedItem(cu.getTrangThai());
				phamVi.setSelectedItem(cu.getPhamVi());
				giaTri.setText(cu.getGiaTri().toPlainString());
				tran.setText(cu.getGiamToiDa().toPlainString());
				toiThieu.setText(cu.getGiaTriHoaDonToiThieu().toPlainString());
				sl.setText("" + cu.getSoLuongToiThieu());
				tongLuot.setText("" + cu.getTongSoLuong());
				luotKhach.setText("" + cu.getLuotToiDaMoiKhach());
				doiTuong.setSelectedItem(doiTuong(cu));
				ketHop.setSelected(cu.isChoKetHop());
				voHan.setSelected(cu.isKhongGioiHanLuot());
				cu.getHangTheApDung().forEach(h -> hang.get(h).setSelected(true));
				moTa.setText(cu.getMoTa());
				batDau.dat(cu.getNgayBD());
				ketThuc.dat(cu.getNgayKT());
				sanPhamDaChon.addAll(cu.getSanPhamApDung());
				veSanPham();
			}
			hienTran.run();
			tongLuot.setEnabled(!voHan.isSelected());
			phongChu(content);
			if (chiXem)
				khoaNhap(noiDung);
			capNhatPhamVi();
			getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
					JComponent.WHEN_IN_FOCUSED_WINDOW);
			GraphicsConfiguration gc = getOwner().getGraphicsConfiguration();
			Rectangle area = gc.getBounds();
			Insets margin = Toolkit.getDefaultToolkit().getScreenInsets(gc);
			int width = area.width - margin.left - margin.right;
			int height = area.height - margin.top - margin.bottom;
			Dimension natural = noiDung.getPreferredSize();
			Insets padding = content.getInsets();
			int preferredWidth = natural.width + padding.left + padding.right
					+ cuon.getVerticalScrollBar().getPreferredSize().width + 16;
			int preferredHeight = natural.height + title.getPreferredSize().height + buttons.getPreferredSize().height
					+ padding.top + padding.bottom + 72;
			setSize(Math.min(preferredWidth, width * 95 / 100), Math.min(preferredHeight, height * 92 / 100));
			setLocationRelativeTo(GiaoDienQuanLyUuDai.this);
			int left = area.x + margin.left, top = area.y + margin.top;
			setLocation(Math.max(left, Math.min(getX(), left + width - getWidth())),
					Math.max(top, Math.min(getY(), top + height - getHeight())));
			if (cu == null) {
				ma.setText("Đang lấy mã ưu đãi...");
				new SwingWorker<String, Void>() {
					protected String doInBackground() throws Exception {
						return controller.taoMaMoi();
					}

					protected void done() {
						if (formDaDong)
							return;
						try {
							ma.setText(get());
							ma.setToolTipText("Mã xem trước; mã chính thức được cấp lại khi lưu để tránh trùng.");
						} catch (Exception ex) {
							ma.setText("Cấp tự động khi lưu");
							ma.setToolTipText("Chưa lấy được mã xem trước. Hệ thống sẽ cấp mã khi lưu.");
						}
					}
				}.execute();
			}
			addWindowListener(new java.awt.event.WindowAdapter() {
				public void windowClosed(java.awt.event.WindowEvent e) {
					formDaDong = true;
					++lanTim;
					if (henTim != null)
						henTim.stop();
					if (workerTim != null)
						workerTim.cancel(true);
				}
			});
			new SwingWorker<List<Entity.DanhMucSanPham>, Void>() {
				protected List<Entity.DanhMucSanPham> doInBackground() throws Exception {
					return controller.layDanhMuc();
				}

				protected void done() {
					try {
						if (formDaDong)
							return;
						for (var d : get()) {
							JCheckBox b = new JCheckBox(d.getMaDM() + " · " + d.getTenDM());
							b.setFont(new Font("Segoe UI", Font.PLAIN, 17));
							b.setOpaque(false);
							b.setBackground(Color.WHITE);
							b.setForeground(Color.BLACK);
							b.setBorder(new EmptyBorder(6, 4, 6, 4));
							b.setEnabled(!chiXem);
							b.setSelected(cu != null
									&& cu.getDanhMucApDung().stream().anyMatch(x -> x.getMaDM().equals(d.getMaDM())));
							danhMucDaChon.put(d, b);
							danhMucPanel.add(b);
						}
						daTaiDanhMuc = true;
						danhMucPanel.revalidate();
						danhMucPanel.repaint();
					} catch (Exception ex) {
						baoLoi(ex);
					}
				}
			}.execute();
		}

		private boolean formDaDong;
		private javax.swing.Timer henTim;
		private SwingWorker<List<Entity.SanPham>, Void> workerTim;

		private void capNhatPhamVi() {
			Entity.PhamViUuDai pv = (Entity.PhamViUuDai) phamVi.getSelectedItem();
			((CardLayout) phamViPanel.getLayout()).show(phamViPanel, pv.name());
			phamViPanel.setPreferredSize(new Dimension(0,
					pv == Entity.PhamViUuDai.SAN_PHAM ? 310 : pv == Entity.PhamViUuDai.DANH_MUC ? 190 : 12));
			phamViPanel.revalidate();
			phamViPanel.repaint();
			toiThieu.setToolTipText(pv == Entity.PhamViUuDai.HOA_DON
					? "Tiền hóa đơn sau giảm sản phẩm phải đạt mức này. Nhập 0 nếu không yêu cầu."
					: "Chỉ tính tiền hàng thuộc các sản phẩm hoặc danh mục đã chọn. Nhập 0 nếu không yêu cầu.");
		}

		private List<Entity.DanhMucSanPham> layDanhMucDaChon() {
			return danhMucDaChon.entrySet().stream().filter(e -> e.getValue().isSelected()).map(Map.Entry::getKey)
					.toList();
		}

		private JPanel khungSanPham() {
			JPanel p = new JPanel(new BorderLayout(8, 8));
			p.setBackground(Color.WHITE);
			JTextField tim = new JTextField();
			tim.setToolTipText("Nhập mã hoặc tên, kết quả tự hiện khi gõ.");
			JLabel trangThaiTim = new JLabel("Nhập mã hoặc tên sản phẩm để tìm.");
			JPanel dau = new JPanel(new BorderLayout(0, 6));
			dau.setOpaque(false);
			dau.add(tim, BorderLayout.CENTER);
			dau.add(trangThaiTim, BorderLayout.SOUTH);
			p.add(dau, BorderLayout.NORTH);
			DefaultListModel<Entity.SanPham> ketQua = new DefaultListModel<>();
			JList<Entity.SanPham> list = new JList<>(ketQua);
			list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
			list.setSelectionBackground(green);
			list.setSelectionForeground(Color.BLACK);
			list.setFixedCellHeight(34);
			list.setCellRenderer(new DefaultListCellRenderer() {
				public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean chon,
						boolean focus) {
					JLabel c = (JLabel) super.getListCellRendererComponent(l, v, i, chon, focus);
					Entity.SanPham sp = (Entity.SanPham) v;
					c.setText(sp.getMaSP() + " · " + sp.getTenSP() + " · Tồn " + sp.getSoLuongTon());
					c.setFont(new Font("Segoe UI", chon ? Font.BOLD : Font.PLAIN, 17));
					return c;
				}
			});
			JTable table = new JTable(dsChon);
			table.setRowHeight(34);
			table.setSelectionBackground(green);
			table.setSelectionForeground(Color.BLACK);
			JScrollPane selectedPane = new JScrollPane(table);
			selectedPane.setBorder(BorderFactory.createTitledBorder("Sản phẩm đã chọn"));
			p.add(selectedPane, BorderLayout.CENTER);
			if (chiXem) {
				p.remove(dau);
				return p;
			}
			JScrollPane resultsPane = new JScrollPane(list);
			resultsPane.setPreferredSize(new Dimension(0, 83));
			dau.add(resultsPane, BorderLayout.SOUTH);
			JPanel input = new JPanel(new BorderLayout(0, 3));
			input.add(tim, BorderLayout.NORTH);
			input.add(trangThaiTim, BorderLayout.SOUTH);
			dau.add(input, BorderLayout.CENTER);
			resultsPane.setVisible(false);
			JButton them = taoNut("Thêm đã chọn", green, Color.BLACK),
					xoa = taoNut("Bỏ sản phẩm", Color.WHITE, Color.BLACK);
			them.setEnabled(false);
			list.addListSelectionListener(e -> them.setEnabled(!list.isSelectionEmpty()));
			JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
			actions.setOpaque(false);
			actions.add(them);
			actions.add(xoa);
			p.add(actions, BorderLayout.SOUTH);
			Runnable tra = () -> {
				henTim.stop();
				String q = tim.getText().trim();
				final int lan = ++lanTim;
				if (workerTim != null)
					workerTim.cancel(true);
				ketQua.clear();
				if (q.isEmpty() || chiXem || formDaDong) {
					trangThaiTim.setText("Nhập mã hoặc tên sản phẩm để tìm.");
					return;
				}
				trangThaiTim.setText("Đang tìm sản phẩm...");
				workerTim = new SwingWorker<List<Entity.SanPham>, Void>() {
					protected List<Entity.SanPham> doInBackground() throws Exception {
						return controller.timSanPhamApDung(q);
					}

					protected void done() {
						if (lan != lanTim || isCancelled() || formDaDong || !q.equals(tim.getText().trim()))
							return;
						try {
							List<Entity.SanPham> ds = get();
							ketQua.clear();
							for (var sp : ds)
								ketQua.addElement(sp);
							resultsPane.setVisible(!ds.isEmpty());
							dau.revalidate();
							trangThaiTim.setText(ds.isEmpty() ? "Không tìm thấy sản phẩm."
									: ds.size() + " kết quả"
											+ (ds.size() == 100 ? " đầu tiên. Nhập cụ thể hơn để thu hẹp."
													: ". Chọn sản phẩm rồi bấm Thêm đã chọn."));
						} catch (Exception ex) {
							trangThaiTim.setText("Chưa tìm được sản phẩm. Thử nhập lại.");
							baoLoi(ex);
						}
					}
				};
				workerTim.execute();
			};
			henTim = new javax.swing.Timer(200, e -> tra.run());
			henTim.setRepeats(false);
			tim.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
				private void doi() {
					resultsPane.setVisible(false);
					dau.revalidate();
					++lanTim;
					if (workerTim != null)
						workerTim.cancel(true);
					ketQua.clear();
					if (tim.getText().isBlank()) {
						henTim.stop();
						trangThaiTim.setText("Nhập mã hoặc tên sản phẩm để tìm.");
					} else {
						trangThaiTim.setText("Đang tìm sản phẩm...");
						henTim.restart();
					}
				}

				public void insertUpdate(javax.swing.event.DocumentEvent e) {
					doi();
				}

				public void removeUpdate(javax.swing.event.DocumentEvent e) {
					doi();
				}

				public void changedUpdate(javax.swing.event.DocumentEvent e) {
					doi();
				}
			});
			tim.addActionListener(e -> tra.run());
			Runnable themDaChon = () -> {
				for (var sp : list.getSelectedValuesList())
					if (sanPhamDaChon.stream().noneMatch(d -> d.getMaSP().equals(sp.getMaSP())))
						sanPhamDaChon.add(sp);
				veSanPham();
			};
			them.addActionListener(e -> themDaChon.run());
			list.addMouseListener(new java.awt.event.MouseAdapter() {
				public void mouseClicked(java.awt.event.MouseEvent e) {
					if (!chiXem && e.getClickCount() == 2)
						themDaChon.run();
				}
			});
			xoa.addActionListener(e -> {
				int[] rows = table.getSelectedRows();
				for (int i = rows.length - 1; i >= 0; i--)
					sanPhamDaChon.remove(rows[i]);
				veSanPham();
			});
			return p;
		}

		private void veSanPham() {
			dsChon.setRowCount(0);
			for (var s : sanPhamDaChon)
				dsChon.addRow(new Object[] { s.getMaSP(), s.getTenSP() });
		}

		private void luu() {
			final UuDai u;
			try {
				var pv = (Entity.PhamViUuDai) phamVi.getSelectedItem();
				if (pv == Entity.PhamViUuDai.DANH_MUC && !daTaiDanhMuc)
					throw new IllegalArgumentException("Đang tải danh mục, vui lòng chờ.");
				u = new UuDai(cu == null ? null : cu.getMaUD(), ten.getText().trim(),
						(LoaiUuDai) loai.getSelectedItem(), ThanhToanUI.docSoTien(giaTri.getText()),
						batDau.doc(), ketThuc.doc(), ThanhToanUI.docSoTien(toiThieu.getText()),
						doiTuong.getSelectedIndex() != 0, Integer.parseInt(tongLuot.getText().trim()),
						cu == null ? 0 : cu.getSoLuotDaDung(), (TrangThaiUuDai) trangThai.getSelectedItem(),
						moTa.getText().trim());
				Set<Entity.HANGTHE> hs = new HashSet<>();
				if (doiTuong.getSelectedIndex() == 2) {
					hang.forEach((h, b) -> {
						if (b.isSelected())
							hs.add(h);
					});
					if (hs.isEmpty())
						throw new IllegalArgumentException("Vui lòng chọn ít nhất một hạng thẻ.");
				}
				java.math.BigDecimal giamToiDa = u.getLoaiUuDai() == LoaiUuDai.GIAM_PHAN_TRAM
						? ThanhToanUI.docSoTien(tran.getText())
						: java.math.BigDecimal.ZERO;
				u.cauHinh(pv, giamToiDa, Integer.parseInt(sl.getText().trim()),
						Integer.parseInt(luotKhach.getText().trim()), ketHop.isSelected(), voHan.isSelected(),
						pv == Entity.PhamViUuDai.SAN_PHAM ? sanPhamDaChon : List.of(),
						pv == Entity.PhamViUuDai.DANH_MUC ? layDanhMucDaChon() : List.of(), hs);
			} catch (Exception ex) {
				baoLoi(ex);
				return;
			}
			luu.setEnabled(false);
			new SwingWorker<UuDai, Void>() {
				protected UuDai doInBackground() throws Exception {
					if (cu == null)
						return controller.themUuDai(u);
					controller.capNhat(u);
					return u;
				}

				protected void done() {
					luu.setEnabled(true);
					try {
						UuDai daLuu = get();
						dispose();
						taiDanhSach();
						JOptionPane.showMessageDialog(GiaoDienQuanLyUuDai.this, "Đã lưu " + daLuu.getMaUD());
					} catch (Exception ex) {
						baoLoi(ex);
					}
				}
			}.execute();
		}

		private JPanel form() {
			JPanel p = new JPanel(new GridBagLayout());
			p.setBorder(new EmptyBorder(12, 12, 12, 12));
			p.setBackground(Color.WHITE);
			return p;
		}

		private JLabel them(JPanel p, String nhan, Component control) {
			int row = p.getComponentCount() / 2;
			GridBagConstraints c = new GridBagConstraints();
			c.gridy = row;
			c.gridx = 0;
			c.anchor = GridBagConstraints.NORTHWEST;
			JLabel label = new JLabel(nhan);
			c.insets = new Insets(8, 5, 8, 14);
			p.add(label, c);
			c.gridx = 1;
			c.weightx = 1;
			c.fill = GridBagConstraints.HORIZONTAL;
			p.add(control, c);
			return label;
		}

		private void phongChu(Component c) {
			c.setFont(new Font("Segoe UI", c instanceof JLabel || c instanceof JButton ? Font.BOLD : Font.PLAIN, 17));
			if (c instanceof JCheckBox b) {
				b.setOpaque(false);
				b.setBackground(Color.WHITE);
				b.setForeground(Color.BLACK);
				b.setFocusPainted(false);
			}
			if (c instanceof Container p)
				for (Component child : p.getComponents())
					phongChu(child);
		}

		private void khoaNhap(Component c) {
			if (c instanceof JTextField t)
				t.setEditable(false);
			else if (c instanceof JTextArea t)
				t.setEditable(false);
			else if (c instanceof JComboBox<?> || c instanceof JCheckBox || c instanceof JButton
					|| c instanceof JList<?>)
				c.setEnabled(false);
			if (c instanceof Container p)
				for (Component child : p.getComponents())
					khoaNhap(child);
		}

		private String tenHang(Entity.HANGTHE h) {
			return switch (h) {
			case DONG -> "Đồng";
			case BAC -> "Bạc";
			case VANG -> "Vàng";
			case KIMCUONG -> "Kim cương";
			};
		}

		private class OThoiGian extends JPanel {
			final JTextField ngay = new JTextField(10), gio = new JTextField(8);

			OThoiGian(LocalDateTime luc) {
				super(new BorderLayout(8, 0));
				add(DatePickerDialog.taoONgay(FormUuDai.this, ngay));
				add(gio, BorderLayout.EAST);
				dat(luc);
			}

			void dat(LocalDateTime luc) {
				ngay.setText(luc.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
				gio.setText(luc.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
			}

			LocalDateTime doc() {
				var df = DateTimeFormatter.ofPattern("dd/MM/uuuu")
						.withResolverStyle(java.time.format.ResolverStyle.STRICT);
				return LocalDateTime.of(LocalDate.parse(ngay.getText().trim(), df),
						java.time.LocalTime.parse(gio.getText().trim()));
			}
		}
	}
}

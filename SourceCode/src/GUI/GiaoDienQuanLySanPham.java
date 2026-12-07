package GUI;

import Controller.SanPhamController;
import Entity.DanhMucSanPham;
import Entity.SanPham;
import Entity.Thue;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;
import java.util.List;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Màn hình quản lý sản phẩm: tra cứu, lọc trạng thái/danh mục và thêm sản phẩm.
 */
public class GiaoDienQuanLySanPham extends JPanel {
	private final Color ink = new Color(38, 43, 50), muted = new Color(105, 113, 125),
			yellow = new Color(255, 226, 122), pale = new Color(216, 245, 249), bg = new Color(247, 248, 250);

	private final SanPhamController controller = new SanPhamController();
	private final JTextField search = new JTextField();
	private final JCheckBox selling = new JCheckBox("Đang kinh doanh", true),
			stopped = new JCheckBox("Ngừng kinh doanh"),
			lowStock = new JCheckBox("Sắp hết hàng (còn 1–5)"),
			outOfStock = new JCheckBox("Hết hàng (tồn 0)");

	private final JComboBox<String> category = new JComboBox<String>();
	private final javax.swing.Timer searchTimer = new javax.swing.Timer(300, e -> taiSanPhamTheoTuKhoa());

	private final DefaultTableModel model = new DefaultTableModel(
			new String[] { "Mã SP", "Tên sản phẩm", "Danh mục", "Giá bán", "Giá vốn", "Tồn kho", "Trạng thái" },
			0) {
		public boolean isCellEditable(int r, int c) {
			return false;
		}
	};

	private final JTable table = new JTable(model) {
		@Override
		public boolean getScrollableTracksViewportWidth() {
			if (!(getParent() instanceof JViewport viewport)) return false;
			int rongNoiDung = 0;
			for (int i = 0; i < getColumnCount(); i++) {
				rongNoiDung += getColumnModel().getColumn(i).getPreferredWidth();
			}
			return rongNoiDung <= viewport.getWidth();
		}
	};
	private List<SanPham> all = new ArrayList<SanPham>();
	private List<String[]> cats = new ArrayList<String[]>();

	public GiaoDienQuanLySanPham() {
		setOpaque(false);
		setLayout(new BorderLayout(0, 12));
		setBorder(new EmptyBorder(24, 18, 10, 18));
		if (!Util.PhienDangNhap.coQuyenQuanLy()) {
			add(new JLabel("Chức năng này chỉ dành cho quản lý."), BorderLayout.CENTER);
			return;
		}
		add(taoBoLoc(), BorderLayout.NORTH);
		add(taoBangKetQua(), BorderLayout.CENTER);
		taiDanhSach();
	}

	private JPanel taoBoLoc() {
		JPanel p = new JPanel(new BorderLayout(0, 10));
		p.setOpaque(true);
		p.setBackground(Color.WHITE);
		p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(224, 228, 233)),
				new EmptyBorder(10, 12, 10, 12)));

		JPanel head = new JPanel(new BorderLayout(15, 0));
		head.setOpaque(false);

		search.setToolTipText("Tìm theo mã sản phẩm hoặc tên sản phẩm");
		searchTimer.setRepeats(false);
		search.getDocument().addDocumentListener(new DocumentListener() {
			private void schedule() {
				searchTimer.restart();
			}

			public void insertUpdate(DocumentEvent e) {
				schedule();
			}

			public void removeUpdate(DocumentEvent e) {
				schedule();
			}

			public void changedUpdate(DocumentEvent e) {
				schedule();
			}
		});
		head.add(ThanhTimKiem.tao(search, "Tìm theo mã hoặc tên sản phẩm", this::timKiemSanPham), BorderLayout.CENTER);

		JPanel taoBoLoc = new JPanel(new GridBagLayout());
		taoBoLoc.setOpaque(false);

		GridBagConstraints c = new GridBagConstraints();
		c.anchor = GridBagConstraints.NORTHWEST;
		c.insets = new Insets(0, 8, 3, 24);
		c.gridx = 0;
		c.gridy = 0;

		JLabel title = new JLabel("Bộ lọc");
		title.setFont(new Font("Arial", 1, 20));
		title.setForeground(ink);
		taoBoLoc.add(title, c);

		c.gridy++;
		JLabel status = new JLabel("Trạng thái");
		status.setFont(new Font("Arial", 1, 14));
		status.setForeground(muted);
		taoBoLoc.add(status, c);

		for (JCheckBox box : new JCheckBox[] { selling, stopped, lowStock, outOfStock }) {
			c.gridy++;
			box.setOpaque(false);
			box.setFont(new Font("Arial", 0, 15));
			box.addActionListener(e -> apDungBoLoc());
			taoBoLoc.add(box, c);
		}

		c.gridx = 1;
		c.gridy = 1;
		JLabel catTitle = new JLabel("Danh mục");
		catTitle.setFont(new Font("Arial", 1, 14));
		catTitle.setForeground(muted);
		taoBoLoc.add(catTitle, c);

		c.gridy++;
		category.setPreferredSize(new Dimension(220, 34));
		category.addActionListener(e -> apDungBoLoc());
		taoBoLoc.add(category, c);

		p.add(head, BorderLayout.NORTH);
		JPanel filterHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		filterHolder.setOpaque(false);
		filterHolder.add(taoBoLoc);
		p.add(filterHolder, BorderLayout.CENTER);

		JPanel row = new JPanel(new BorderLayout(10, 0));
		row.setOpaque(false);

		JLabel applied = new JLabel("Lọc sản phẩm theo trạng thái và danh mục");
		applied.setForeground(muted);
		row.add(applied, BorderLayout.WEST);

		JButton clear = taoNut("Xóa lọc", new Color(238, 240, 243), muted);
		clear.addActionListener(e -> {
			search.setText("");
			selling.setSelected(false);
			stopped.setSelected(false);
			lowStock.setSelected(false);
			outOfStock.setSelected(false);
			category.setSelectedIndex(0);
			apDungBoLoc();
		});
		JPanel clearActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		clearActions.setOpaque(false);
		clearActions.add(clear);
		row.add(clearActions, BorderLayout.EAST);

		p.add(row, BorderLayout.SOUTH);
		return p;
	}

	private JPanel taoBangKetQua() {
		JPanel p = new JPanel(new BorderLayout(0, 12));
		p.setOpaque(false);

		JPanel title = new JPanel(new BorderLayout());
		title.setOpaque(false);

		JLabel h = new JLabel("Quản lý sản phẩm");
		h.setFont(new Font("Arial", 1, 27));
		h.setForeground(ink);
		title.add(h, BorderLayout.WEST);

		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		actions.setOpaque(false);
		Color mauNutPhu = new Color(238, 240, 243);

		JButton manageCategories = taoNut("Quản lý danh mục", mauNutPhu, ink);
		manageCategories.addActionListener(e -> moQuanLyDanhMuc());
		actions.add(manageCategories);

		JButton view = taoNut("Xem chi tiết", mauNutPhu, ink);
		view.putClientProperty("ultramart.giuKieuNut", Boolean.TRUE);
		view.addActionListener(e -> xemSanPhamDangChon());
		actions.add(view);

		JButton edit = taoNut("Sửa sản phẩm", mauNutPhu, ink);
		edit.addActionListener(e -> suaSanPhamDangChon());
		actions.add(edit);

		JButton add = taoNut("＋Thêm sản phẩm", yellow, ink);
		add.setFont(new Font("Dialog", Font.BOLD, 16));
		add.setRolloverEnabled(false);
		add.setUI(new javax.swing.plaf.basic.BasicButtonUI());
		add.setOpaque(true);
		add.setContentAreaFilled(true);
		add.setBackground(yellow);
		add.setForeground(ink);
		add.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(196, 151, 20), 1),
				new EmptyBorder(9, 18, 9, 18)));
		add.addActionListener(e -> themSanPham());
		actions.add(add);
		title.add(actions, BorderLayout.EAST);

		p.add(title, BorderLayout.NORTH);

		table.setRowHeight(44);
		table.setFont(new Font("Arial", 0, 14));
		table.setForeground(ink);
		table.setShowVerticalLines(false);
		table.setGridColor(Color.WHITE);
		table.setFillsViewportHeight(true);
		table.getTableHeader().setFont(new Font("Arial", 1, 14));
		table.getTableHeader().setBackground(pale);
		table.getTableHeader().setForeground(ink);
		table.getTableHeader().setPreferredSize(new Dimension(0, 42));
		table.setDefaultRenderer(Object.class, new BoVeDongXenKe());
		javax.swing.Timer henCanCot = new javax.swing.Timer(0, e -> canCotSanPham());
		henCanCot.setRepeats(false);
		model.addTableModelListener(e -> henCanCot.restart());
		canCotSanPham();
		p.add(new JScrollPane(table), BorderLayout.CENTER);

		table.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 2
						&& table.rowAtPoint(e.getPoint()) >= 0) {
					xemSanPhamDangChon();
				}
			}
		});

		return p;
	}

	///////////////////////////////////////////////////

	private void canCotSanPham() {
		for (int cot = 0; cot < table.getColumnCount(); cot++) {
			FontMetrics fontTieuDe = table.getTableHeader().getFontMetrics(table.getTableHeader().getFont());
			FontMetrics fontDong = table.getFontMetrics(table.getFont());
			int rong = fontTieuDe.stringWidth(table.getColumnName(cot)) + 24;
			for (int dong = 0; dong < table.getRowCount(); dong++) {
				Object giaTri = table.getValueAt(dong, cot);
				if (giaTri != null) {
					rong = Math.max(rong, fontDong.stringWidth(giaTri.toString()) + 24);
				}
			}
			table.getColumnModel().getColumn(cot).setPreferredWidth(rong);
		}
	}

	private void xemSanPhamDangChon() {
		int dong = table.getSelectedRow();
		if (dong < 0) {
			JOptionPane.showMessageDialog(this, "Chọn sản phẩm cần xem trong bảng.");
			return;
		}
		String ma = String.valueOf(model.getValueAt(table.convertRowIndexToModel(dong), 0));
		all.stream().filter(sp -> ma.equals(sp.getMaSP())).findFirst().ifPresent(this::hienChiTietSanPham);
	}

	private JButton taoNut(String text, Color color, Color foreground) {
		JButton b = new JButton(text);
		b.setBackground(color);
		b.setForeground(foreground);
		b.setFocusPainted(false);
		b.setBorder(new EmptyBorder(9, 18, 9, 18));
		b.setFont(new Font("Arial", 1, 14));
		return b;
	}

	private void taiDanhSach() {
		try {
			all = controller.timKiem(search.getText().trim());
			cats = controller.getDanhMuc();
			category.removeAllItems();
			category.addItem("Chọn danh mục");
			category.addItem("Tất cả danh mục");

			for (String[] d : cats)
				category.addItem(d[1]);

			apDungBoLoc();
		} catch (Exception ex) {
			model.setRowCount(0);
			model.addRow(new Object[] { "", "Không kết nối được CSDL", "Kiểm tra SQL Server / cấu hình kết nối", "", "",
					"", "", "" });
		}
	}

	void taiSanPhamTheoTuKhoa() {
		String tuKhoa = search.getText().trim();
		if (tuKhoa.isEmpty() && category.getSelectedIndex() <= 0 && !lowStock.isSelected() && !outOfStock.isSelected()) {
			model.setRowCount(0);
			return;
		}
		// Tìm kiếm khi chưa chọn danh mục thì tìm trên tất cả danh mục.
		if (!tuKhoa.isEmpty() && category.getSelectedIndex() <= 0 && category.getItemCount() > 1) {
			category.setSelectedIndex(1);
		}
		try {
			all = controller.timKiem(tuKhoa);
			apDungBoLoc();
		} catch (Exception ex) {
			all = new ArrayList<SanPham>();
			model.setRowCount(0);
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể tìm sản phẩm", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void timKiemSanPham() {
		searchTimer.stop();
		taiSanPhamTheoTuKhoa();
	}

	private ImageIcon layIconTimKiem() {
		File thuMuc = new File(System.getProperty("user.dir", "."));
		for (int i = 0; thuMuc != null && i < 8; i++, thuMuc = thuMuc.getParentFile()) {
			File image = new File(new File(thuMuc, "images"), "search.png");
			if (image.isFile()) {
				ImageIcon source = new ImageIcon(image.getAbsolutePath());
				if (source.getIconWidth() > 0 && source.getIconHeight() > 0) {
					Image scaled = source.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
					return new ImageIcon(scaled);
				}
			}
		}
		java.net.URL resource = getClass().getResource("/images/search.png");
		if (resource != null) {
			ImageIcon source = new ImageIcon(resource);
			if (source.getIconWidth() > 0 && source.getIconHeight() > 0) {
				Image scaled = source.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
				return new ImageIcon(scaled);
			}
		}
		return null;
	}

	public void datNoiDungTimKiem(String text) {
		search.setText(text == null ? "" : text);
		apDungBoLoc();
	}

	void timTheoMaTuTrangChu(String maSP) {
		if (category.getItemCount() < 2)
			return;
		selling.setSelected(true);
		stopped.setSelected(true);
		lowStock.setSelected(false);
		outOfStock.setSelected(false);
		category.setSelectedIndex(1);
		search.setText(maSP);
		timKiemSanPham();
		for (int dong = 0; dong < model.getRowCount(); dong++) {
			if (maSP.equals(model.getValueAt(dong, 0))) {
				int viTri = table.convertRowIndexToView(dong);
				if (viTri >= 0) {
					table.setRowSelectionInterval(viTri, viTri);
					table.scrollRectToVisible(table.getCellRect(viTri, 0, true));
				}
				break;
			}
		}
	}

	private void apDungBoLoc() {
		model.setRowCount(0);
		// Chỉ hiện sản phẩm sau khi người dùng chọn một danh mục cụ thể.
		if (category.getSelectedIndex() <= 0 && !lowStock.isSelected() && !outOfStock.isSelected()) {
			return;
		}
		String q = search.getText().trim().toLowerCase(Locale.ROOT);
		int selectedCategory = category.getSelectedIndex();
		String cat = selectedCategory > 1 && selectedCategory - 2 < cats.size() ? cats.get(selectedCategory - 2)[0]
				: null;
		NumberFormat nf = NumberFormat.getInstance(Locale.US);
		nf.setMinimumFractionDigits(0);
		nf.setMaximumFractionDigits(0);

		for (SanPham s : all) {
			boolean isOut = s.getSoLuongTon() <= 0, isLow = !isOut && s.getSoLuongTon() <= 5,
					isSelling = s.isTrangThaiSanPham(), isStopped = !s.isTrangThaiSanPham();

			if ((lowStock.isSelected() || outOfStock.isSelected())
					&& !(lowStock.isSelected() && isLow || outOfStock.isSelected() && isOut))
				continue;
			boolean any = selling.isSelected() || stopped.isSelected();

			if (any && !((selling.isSelected() && isSelling) || (stopped.isSelected() && isStopped)))
				continue;

			if (cat != null && !cat.equals(s.getMaDM()))
				continue;

			if (!q.isEmpty() && !s.getMaSP().toLowerCase(Locale.ROOT).contains(q)
					&& !s.getTenSP().toLowerCase(Locale.ROOT).contains(q))
				continue;

			String status = isStopped ? "Ngừng kinh doanh" : isOut ? "Hết hàng" : isLow ? "Sắp hết hàng" : "Đang kinh doanh";
			model.addRow(new Object[] { s.getMaSP(), s.getTenSP(), s.getTenDanhMuc(), dinhDangTien(nf, s.getGiaBan()),
					dinhDangTien(nf, s.getDonGiaNhap()), s.getSoLuongTon(), status });
		}
	}

	private String dinhDangTien(NumberFormat f, BigDecimal n) {
		return n == null ? "—" : f.format(n);
	}

	private void hienChiTietSanPham(SanPham sp) {
		JLabel anh = taoKhungAnhSanPham();
		hienAnhSanPham(anh, timAnhSanPham(sp));

		JPanel form = new JPanel(new GridBagLayout());
		themDongSanPham(form, "Danh mục", oChiTiet(sp.getTenDanhMuc()));
		themDongSanPham(form, "Thuế theo danh mục", new JLabel(thongTinThue(sp)));
		themDongSanPham(form, "Mã sản phẩm", oChiTiet(sp.getMaSP()));
		themDongSanPham(form, "Tên sản phẩm", oChiTiet(sp.getTenSP()));
		themDongSanPham(form, "Nhà cung cấp",
				oChiTiet(sp.getNhaCungCap() == null ? null : sp.getNhaCungCap().getTenNCC()));
		themDongSanPham(form, "Giá nhập", oChiTiet(tienSanPham(sp.getDonGiaNhap())));
		themDongSanPham(form, "Giá bán (đã gồm VAT)", nhanGiaBan(tienSanPham(sp.getGiaBan())));
		themDongSanPham(form, "Số lượng tồn", oChiTiet(String.valueOf(sp.getSoLuongTon())));
		themDongSanPham(form, "Thông số kỹ thuật", new JScrollPane(oThongSo(sp.getThongSoKyThuat(), false)));
		themDongSanPham(form, "Trạng thái",
				new JLabel(sp.isTrangThaiSanPham() ? "Đang kinh doanh" : "Ngừng kinh doanh"));
		themDongSanPham(form, "Serial/IMEI", new JLabel(sp.isQuanLySerial() ? "Có quản lý" : "Không yêu cầu"));

		JPanel noiDung = taoNoiDungSanPham(anh, null, form);
		moCuaSoSanPham(noiDung, "Xem sản phẩm", new String[]{"Đóng"});
	}

	private int moCuaSoSanPham(JPanel noiDung, String tieuDe, String[] nut) {
		Dimension coForm = noiDung.getPreferredSize();
		JScrollPane cuon = CuaSoHoaDon.cuonNoiDung(noiDung,
				430, 0);
		cuon.setPreferredSize(coForm);

		JOptionPane luaChon = new JOptionPane(cuon, JOptionPane.PLAIN_MESSAGE,
				JOptionPane.DEFAULT_OPTION, null, nut, nut[0]);
		JDialog hop = luaChon.createDialog(this, tieuDe);
		CuaSoHoaDon.datCoHopThoai(hop, this, 0, 0, false);
		try {
			hop.setVisible(true);
			return nut[0].equals(luaChon.getValue()) ? 0 : JOptionPane.CLOSED_OPTION;
		} finally {
			hop.dispose();
		}
	}

	private JPanel taoNoiDungSanPham(JLabel anh, JButton chonAnh, JPanel form) {
		JPanel cotAnh = new JPanel(new BorderLayout(0, 9));
		cotAnh.setOpaque(false);
		cotAnh.add(anh, BorderLayout.CENTER);
		if (chonAnh != null)
			cotAnh.add(chonAnh, BorderLayout.SOUTH);

		JPanel noiDung = new JPanel(new GridBagLayout());
		noiDung.setBorder(new EmptyBorder(12, 14, 12, 14));
		datCoChuSanPham(cotAnh);
		datCoChuSanPham(form);
		int nguongXepDoc = cotAnh.getPreferredSize().width + form.getPreferredSize().width + 48;
		boolean[] dangXepDoc = {CuaSoHoaDon.vungLamViec(this).width < nguongXepDoc + 36};
		xepFormSanPham(noiDung, cotAnh, form, dangXepDoc[0]);
		noiDung.addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override public void componentResized(java.awt.event.ComponentEvent e) {
				boolean xepDoc = noiDung.getWidth() < nguongXepDoc;
				if (xepDoc != dangXepDoc[0]) {
					dangXepDoc[0] = xepDoc;
					xepFormSanPham(noiDung, cotAnh, form, xepDoc);
					noiDung.revalidate();
					noiDung.repaint();
				}
			}
		});
		return noiDung;
	}

	private void xepFormSanPham(JPanel noiDung, JPanel cotAnh, JPanel form, boolean xepDoc) {
		GridBagLayout boCuc = (GridBagLayout) noiDung.getLayout();
		GridBagConstraints anh = new GridBagConstraints();
		anh.gridx = 0;
		anh.gridy = 0;
		anh.anchor = GridBagConstraints.FIRST_LINE_START;
		anh.insets = xepDoc ? new Insets(0, 0, 16, 0) : new Insets(0, 0, 0, 20);

		GridBagConstraints truong = new GridBagConstraints();
		truong.gridx = xepDoc ? 0 : 1;
		truong.gridy = xepDoc ? 1 : 0;
		truong.anchor = GridBagConstraints.FIRST_LINE_START;
		truong.weightx = 1;
		truong.weighty = 1;
		truong.fill = GridBagConstraints.HORIZONTAL;
		if (cotAnh.getParent() == noiDung) {
			boCuc.setConstraints(cotAnh, anh);
			boCuc.setConstraints(form, truong);
		} else {
			noiDung.add(cotAnh, anh);
			noiDung.add(form, truong);
		}
	}

	private void datCoChuSanPham(Component thanhPhan) {
		if (thanhPhan instanceof JLabel || thanhPhan instanceof javax.swing.text.JTextComponent
				|| thanhPhan instanceof JComboBox<?> || thanhPhan instanceof AbstractButton) {
			Font font = thanhPhan.getFont();
			if (font != null) {
				thanhPhan.setFont(new Font("Segoe UI", font.getStyle(), Math.max(16, font.getSize())));
			}
		}
		if (thanhPhan instanceof Container nhom) {
			for (Component con : nhom.getComponents()) datCoChuSanPham(con);
		}
	}

	private void themDongSanPham(JPanel form, String ten, JComponent oNhap) {
		GridBagConstraints viTri = new GridBagConstraints();
		viTri.gridx = 0;
		viTri.gridy = form.getComponentCount() / 2;
		viTri.anchor = GridBagConstraints.LINE_START;
		viTri.insets = new Insets(3, 0, 3, 14);
		JLabel nhan = new JLabel(ten);
		nhan.setFont(nhan.getFont().deriveFont(Font.BOLD, 14f));
		form.add(nhan, viTri);
		viTri.gridx = 1;
		viTri.weightx = 1;
		viTri.fill = GridBagConstraints.HORIZONTAL;
		viTri.insets = new Insets(3, 0, 3, 0);
		form.add(oNhap, viTri);
	}

	private JTextField oChiTiet(String text) {
		JTextField field = new JTextField(text == null || text.isBlank() ? "—" : text, 25);
		field.setEditable(false);
		return field;
	}

	private JTextArea oThongSo(String text, boolean choSua) {
		JTextArea oNhap = new JTextArea(text == null ? "" : text, 2, 25);
		oNhap.setLineWrap(true);
		oNhap.setWrapStyleWord(true);
		oNhap.setEditable(choSua);
		return oNhap;
	}

	private JLabel nhanGiaBan(String text) {
		JLabel nhan = new JLabel(text);
		nhan.setFont(nhan.getFont().deriveFont(Font.BOLD, 16f));
		nhan.setForeground(GiaoDienChung.ACCENT_DARK);
		return nhan;
	}

	private String tienSanPham(BigDecimal value) {
		return value == null ? "—"
				: NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(value) + " đ";
	}

	private JLabel taoKhungAnhSanPham() {
		JLabel anh = new JLabel("Chưa có ảnh", SwingConstants.CENTER);
		anh.setOpaque(true);
		anh.setBackground(Color.WHITE);
		anh.setPreferredSize(new Dimension(250, 285));
		anh.setBorder(BorderFactory.createLineBorder(GiaoDienChung.BORDER));
		return anh;
	}

	private boolean hienAnhSanPham(JLabel khung, File file) {
		khung.setIcon(null);
		khung.setText("Chưa có ảnh");
		if (file == null)
			return false;

		ImageIcon anh = new ImageIcon(file.getAbsolutePath());
		if (anh.getIconWidth() <= 0 || anh.getIconHeight() <= 0) {
			khung.setText("Không đọc được ảnh");
			return false;
		}
		double tyLe = Math.min(228d / anh.getIconWidth(), 266d / anh.getIconHeight());
		Image scaled = anh.getImage().getScaledInstance(Math.max(1, (int) (anh.getIconWidth() * tyLe)),
				Math.max(1, (int) (anh.getIconHeight() * tyLe)), Image.SCALE_SMOOTH);
		khung.setText("");
		khung.setIcon(new ImageIcon(scaled));
		return true;
	}

	private String thongTinThue(SanPham s) {
		if (s.getMaThue() == null || s.getMaThue().trim().isEmpty())
			return "Chưa gán thuế";
		String rate = s.getPhanTramThue() == null ? "?" : s.getPhanTramThue().stripTrailingZeros().toPlainString();
		return s.getMaThue() + " - " + s.getTenThue() + " (" + rate + "%)";
	}

	private String thongTinThue(String[] category) {
		if (category.length < 5 || category[2] == null)
			return "Danh mục chưa gán thuế";
		return category[2] + " - " + category[3] + " (" + category[4] + "%)";
	}

	private void moQuanLyDanhMuc() {
		Window cha = SwingUtilities.getWindowAncestor(this);
		JDialog dialog = new JDialog(cha, "Quản lý danh mục", Dialog.ModalityType.APPLICATION_MODAL);
		dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		DanhMucNhaCungCapUI noiDung = new DanhMucNhaCungCapUI(true, this::taiDanhSach);

		JButton ganThue = new JButton("Gán thuế hàng loạt");
		ganThue.addActionListener(e -> {
			quanLyDanhMucVaThue(dialog);
			noiDung.taiDanhSach();
		});
		JButton dong = new JButton("Đóng");
		dong.addActionListener(e -> dialog.dispose());
		JPanel thanhNut = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
		thanhNut.add(ganThue);
		thanhNut.add(dong);

		dialog.add(noiDung, BorderLayout.CENTER);
		dialog.add(thanhNut, BorderLayout.SOUTH);
		dialog.setSize(860, 520);
		dialog.setLocationRelativeTo(this);
		dialog.setVisible(true);
	}

	private void quanLyDanhMucVaThue(Component cha) {
		try {
			cats = controller.getDanhMuc();
			List<Thue> taxes = controller.getThueApDung();
			if (taxes.isEmpty())
				throw new IllegalStateException("CSDL chưa có mức thuế 8% hoặc 10%.");
			List<ThueLuaChon> taxOptions = new ArrayList<ThueLuaChon>();
			for (Thue t : taxes)
				taxOptions.add(new ThueLuaChon(t.getMaThue(), t.getTenThue(), t.getPhanTram()));
			String[] columns = { "Mã danh mục", "Tên danh mục", "Chọn thuế từ CSDL" };
			DefaultTableModel taxModel = new DefaultTableModel(columns, 0) {
				public boolean isCellEditable(int row, int column) {
					return column == 2;
				}
			};
			for (String[] d : cats) {
				ThueLuaChon selected = null;
				for (ThueLuaChon option : taxOptions) {
					if (d[2] != null && d[2].equals(option.maThue)) {
						selected = option;
						break;
					}
				}
				if (selected == null && d[4] != null) {
					BigDecimal currentRate = new BigDecimal(d[4]);
					for (ThueLuaChon option : taxOptions)
						if (currentRate.compareTo(option.phanTram) == 0) {
							selected = option;
							break;
						}
				}
				taxModel.addRow(new Object[] { d[0], d[1], selected });
			}
			JTable taxTable = new JTable(taxModel);
			JComboBox<ThueLuaChon> taxChoices = new JComboBox<ThueLuaChon>();
			for (ThueLuaChon option : taxOptions)
				taxChoices.addItem(option);
			taxTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(taxChoices));
			taxTable.setRowHeight(30);
			taxTable.getColumnModel().getColumn(0).setPreferredWidth(100);
			taxTable.getColumnModel().getColumn(1).setPreferredWidth(150);
			taxTable.getColumnModel().getColumn(2).setPreferredWidth(330);
			JPanel content = new JPanel(new BorderLayout(0, 8));
			content.add(new JLabel("Chọn thuế có sẵn trong CSDL cho từng danh mục (mã, tên và phần trăm thuế)."),
					BorderLayout.NORTH);
			content.add(new JScrollPane(taxTable), BorderLayout.CENTER);
			content.setPreferredSize(new Dimension(700, Math.min(360, 90 + cats.size() * 32)));
			int choice = JOptionPane.showConfirmDialog(cha, content, "Quản lý danh mục và thuế",
					JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
			if (choice != JOptionPane.OK_OPTION)
				return;
			if (taxTable.isEditing())
				taxTable.getCellEditor().stopCellEditing();

			Map<String, String> updatedTaxes = new LinkedHashMap<String, String>();
			for (int i = 0; i < cats.size(); i++) {
				String[] d = cats.get(i);
				ThueLuaChon selected = (ThueLuaChon) taxModel.getValueAt(i, 2);
				if (selected != null && !selected.maThue.equals(d[2]))
					updatedTaxes.put(d[0], selected.maThue);
			}
			for (Map.Entry<String, String> update : updatedTaxes.entrySet())
				controller.ganThueChoDanhMuc(update.getKey(), update.getValue());
			taiDanhSach();
			JOptionPane.showMessageDialog(cha, "Đã cập nhật mức thuế.");
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(cha, ex.getMessage(), "Không thể quản lý danh mục",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private static class ThueLuaChon {
		private final String maThue;
		private final String tenThue;
		private final BigDecimal phanTram;

		private ThueLuaChon(String maThue, String tenThue, BigDecimal phanTram) {
			this.maThue = maThue;
			this.tenThue = tenThue;
			this.phanTram = phanTram;
		}

		public String toString() {
			String rate = phanTram == null ? "?" : phanTram.stripTrailingZeros().toPlainString();
			return maThue + " | " + tenThue + " (" + rate + "%)";
		}
	}

	private void suaSanPhamDangChon() {
		int selectedRow = table.getSelectedRow();
		if (selectedRow < 0) {
			JOptionPane.showMessageDialog(this, "Chọn sản phẩm cần sửa trong bảng.", "Chưa chọn sản phẩm",
					JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		String maSP = String.valueOf(model.getValueAt(table.convertRowIndexToModel(selectedRow), 0));
		SanPham sp = all.stream().filter(item -> maSP.equals(item.getMaSP())).findFirst().orElse(null);
		if (sp == null)
			return;

		try {
			List<DanhMucSanPham> danhMuc = controller.layDanhSachDanhMuc();
			List<String[]> suppliers = controller.getNhaCungCap(sp.getMaNCC());
			JComboBox<DanhMucSanPham> catBox = new JComboBox<>();
			for (DanhMucSanPham dm : danhMuc)
				catBox.addItem(dm);
			DefaultListCellRenderer catRenderer = new DefaultListCellRenderer();
			catBox.setRenderer((list, value, index, selected, focus) -> catRenderer.getListCellRendererComponent(list,
					value == null ? "Chọn danh mục" : value.getMaDM() + " | " + value.getTenDM(), index, selected,
					focus));
			catBox.setSelectedItem(
					danhMuc.stream().filter(dm -> dm.getMaDM().equals(sp.getMaDM())).findFirst().orElse(null));

			JComboBox<String> supBox = new JComboBox<>();
			int selectedSupplier = -1;
			for (int i = 0; i < suppliers.size(); i++) {
				String[] ncc = suppliers.get(i);
				supBox.addItem(ncc[0] + " | " + ncc[1]);
				if (ncc[0].equals(sp.getMaNCC()))
					selectedSupplier = i;
			}
			supBox.setSelectedIndex(selectedSupplier);

			JTextField ten = new JTextField(sp.getTenSP(), 25);
			JTextField giaNhap = new JTextField(sp.getDonGiaNhap() == null ? "" : sp.getDonGiaNhap().toPlainString(),
					25);
			ThanhToanUI.ganBoLocTien(giaNhap, () -> true);
			JTextField ton = new JTextField(String.valueOf(sp.getSoLuongTon()), 25);
			JTextArea thongSo = oThongSo(sp.getThongSoKyThuat(), true);
			JCheckBox trangThai = new JCheckBox("Đang kinh doanh", sp.isTrangThaiSanPham());
			JCheckBox serial = new JCheckBox("Quản lý theo Serial/IMEI", sp.isQuanLySerial());
			JLabel thue = new JLabel();
			JLabel giaHienTai = nhanGiaBan(tienSanPham(sp.getGiaBan()));
			JLabel giaKhiLuu = nhanGiaBan("—");
			Runnable capNhatGia = () -> {
				DanhMucSanPham dm = (DanhMucSanPham) catBox.getSelectedItem();
				capNhatGiaBanDuKien(giaKhiLuu, giaNhap.getText(), dm);
			};
			themKiemTraTrucTiep(giaNhap, capNhatGia);
			Runnable doiDanhMuc = () -> {
				DanhMucSanPham dm = (DanhMucSanPham) catBox.getSelectedItem();
				Thue mucThue = dm == null ? null : dm.getThue();
				thue.setText(mucThue == null || mucThue.getPhanTram() == null ? "Chưa gán thuế"
						: mucThue.getPhanTram().stripTrailingZeros().toPlainString() + "%");
				capNhatGia.run();
			};
			catBox.addActionListener(e -> doiDanhMuc.run());
			doiDanhMuc.run();

			JLabel anh = taoKhungAnhSanPham();
			File anhHienTai = timAnhSanPham(sp);
			hienAnhSanPham(anh, anhHienTai);
			File[] anhChon = new File[1];
			JButton chonAnh = taoNut("Chọn ảnh...", new Color(238, 240, 243), ink);
			chonAnh.addActionListener(e -> {
				JFileChooser chooser = new JFileChooser();
				chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Ảnh PNG, JPG, JPEG, GIF",
						"png", "jpg", "jpeg", "gif"));
				if (chooser.showOpenDialog(anh) != JFileChooser.APPROVE_OPTION)
					return;
				File file = chooser.getSelectedFile();
				if (hienAnhSanPham(anh, file)) {
					anhChon[0] = file;
				} else {
					hienAnhSanPham(anh, anhChon[0] == null ? anhHienTai : anhChon[0]);
					JOptionPane.showMessageDialog(anh, "Không đọc được tệp ảnh này.");
				}
			});

			JPanel form = new JPanel(new GridBagLayout());
			themDongSanPham(form, "Danh mục *", catBox);
			themDongSanPham(form, "Thuế theo danh mục", thue);
			themDongSanPham(form, "Mã sản phẩm", oChiTiet(maSP));
			themDongSanPham(form, "Tên sản phẩm *", ten);
			themDongSanPham(form, "Nhà cung cấp *", supBox);
			themDongSanPham(form, "Giá nhập *", giaNhap);
			themDongSanPham(form, "Số lượng tồn *", ton);
			themDongSanPham(form, "Thông số kỹ thuật", new JScrollPane(thongSo));
			themDongSanPham(form, "Trạng thái", trangThai);
			themDongSanPham(form, "Serial/IMEI", serial);
			themDongSanPham(form, "Giá bán hiện tại (đã gồm VAT)", giaHienTai);
			themDongSanPham(form, "Giá bán khi lưu (đã gồm VAT)", giaKhiLuu);

			JPanel noiDung = taoNoiDungSanPham(anh, chonAnh, form);
			String[] nut = { "Lưu thay đổi", "Hủy" };
			while (moCuaSoSanPham(noiDung, "Sửa sản phẩm", nut) == 0) {
				try {
					DanhMucSanPham dm = (DanhMucSanPham) catBox.getSelectedItem();
					int viTriNcc = supBox.getSelectedIndex();
					if (dm == null || viTriNcc < 0 || ten.getText().isBlank()) {
						throw new IllegalArgumentException("Vui lòng nhập tên và chọn danh mục, nhà cung cấp.");
					}
					SanPham updated = new SanPham(maSP, ten.getText().trim(), docGiaNhap(giaNhap.getText()),
							Integer.parseInt(ton.getText().trim()), thongSo.getText().trim(), trangThai.isSelected(),
							sp.getDuongDanAnh(), dm, controller.layNhaCungCap(suppliers.get(viTriNcc)[0]),
							serial.isSelected());
					if (!controller.capNhat(updated)) {
						throw new IllegalStateException("Không lưu được sản phẩm.");
					}
					String thongBao = "Đã cập nhật sản phẩm.";
					if (anhChon[0] != null) {
						try {
							String path = controller.luuAnhSanPham(anhChon[0], maSP);
							if (!controller.capNhatDuongDanAnh(maSP, path)) {
								throw new IllegalStateException("Không cập nhật được đường dẫn ảnh.");
							}
						} catch (Exception ex) {
							thongBao += "\nẢnh chưa được cập nhật: " + ex.getMessage();
						}
					}
					JOptionPane.showMessageDialog(this, thongBao);
					taiDanhSach();
					return;
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(this, "Giá nhập phải là số và số lượng tồn phải là số nguyên.",
							"Dữ liệu chưa hợp lệ", JOptionPane.WARNING_MESSAGE);
				} catch (Exception ex) {
					JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể sửa sản phẩm",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể mở cửa sổ sửa sản phẩm",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	private void capNhatGiaBanDuKien(JLabel nhan, String giaNhap, DanhMucSanPham danhMuc) {
		if (danhMuc == null || giaNhap.isBlank()) {
			nhan.setText("—");
			return;
		}
		try {
			nhan.setText(tienSanPham(controller.tinhGiaBanTheoDanhMuc(docGiaNhap(giaNhap), danhMuc)));
		} catch (IllegalArgumentException ex) {
			nhan.setText(ex instanceof NumberFormatException ? "Giá nhập không hợp lệ" : ex.getMessage());
		}
	}

	private BigDecimal docGiaNhap(String text) {
		BigDecimal giaNhap = ThanhToanUI.docSoTien(text);
		if (giaNhap.signum() <= 0)
			throw new IllegalArgumentException("Giá nhập phải lớn hơn 0.");
		return giaNhap;
	}

	private File timAnhSanPham(SanPham sp) {
		String path = sp.getDuongDanAnh();
		File anhDaLuu = path == null || path.isBlank() ? null : new File(path);
		if (anhDaLuu != null && anhDaLuu.isFile())
			return anhDaLuu;
		File thuMuc = new File(System.getProperty("user.dir", "."));
		for (int i = 0; thuMuc != null && i < 8; i++, thuMuc = thuMuc.getParentFile()) {
			File images = new File(thuMuc, "images");
			if (anhDaLuu != null) {
				File theoDuongDan = new File(thuMuc, path);
				if (!anhDaLuu.isAbsolute() && theoDuongDan.isFile())
					return theoDuongDan;
				File theoTen = new File(new File(images, "products"), anhDaLuu.getName());
				if (theoTen.isFile())
					return theoTen;
			}
			if (sp.getTenSP() != null) {
				File anhMau = new File(new File(images, "anhSP"), sp.getTenSP() + ".png");
				if (anhMau.isFile())
					return anhMau;
			}
		}
		return null;
	}

	private JPanel kemLoi(JComponent truong, JLabel loi) {
		JPanel nhom = new JPanel(new BorderLayout(0, 2));
		nhom.setOpaque(false);
		nhom.add(truong, BorderLayout.CENTER);
		nhom.add(loi, BorderLayout.SOUTH);
		return nhom;
	}

	private void themSanPham() {
		try {
			JComboBox<String> catsBox = new JComboBox<String>();
			for (String[] d : cats)
				catsBox.addItem(d[0] + " | " + d[1]);
			List<String[]> suppliers = controller.getNhaCungCap(null);
			JComboBox<String> supBox = new JComboBox<String>();
			for (String[] n : suppliers)
				supBox.addItem(n[0] + " | " + n[1]);

			JTextField code = new JTextField("Chọn danh mục để sinh mã");
			code.setEditable(false);
			JTextField name = taoOCoGoiY("Nhập tên sản phẩm");
			JTextField cost = taoOCoGoiY("Ví dụ: 2500000");
			ThanhToanUI.ganBoLocTien(cost, () -> true);
			JTextField qty = taoOCoGoiY("Nhập số lượng tồn (từ 0 trở lên)");
			JTextArea spec = oThongSo("", true);
			JLabel taxInfo = new JLabel("Chọn danh mục để xem thuế áp dụng");
			JLabel nameError = taoNhanLoi(), costError = taoNhanLoi(), qtyError = taoNhanLoi(),
					codeError = taoNhanLoi();
			JLabel imageLabel = taoKhungAnhSanPham();
			JLabel giaDuKien = nhanGiaBan("—");
			DanhMucSanPham[] danhMucChon = new DanhMucSanPham[1];
			final File[] selectedImage = new File[1];
			JButton chooseImage = taoNut("Chọn ảnh...", new Color(238, 240, 243), ink);
			chooseImage.addActionListener(e -> {
				JFileChooser chooser = new JFileChooser();
				chooser.setDialogTitle("Chọn ảnh sản phẩm");
				if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
					File anhMoi = chooser.getSelectedFile();
					if (hienAnhSanPham(imageLabel, anhMoi)) {
						selectedImage[0] = anhMoi;
					} else {
						hienAnhSanPham(imageLabel, selectedImage[0]);
						JOptionPane.showMessageDialog(imageLabel, "Không đọc được tệp ảnh này.");
					}
				}
			});

			JPanel form = new JPanel(new GridBagLayout());
			JCheckBox active = new JCheckBox("Đang kinh doanh", true);
			themDongSanPham(form, "Danh mục *", catsBox);
			themDongSanPham(form, "Thuế theo danh mục", taxInfo);
			themDongSanPham(form, "Mã sản phẩm", kemLoi(code, codeError));
			themDongSanPham(form, "Tên sản phẩm *", kemLoi(name, nameError));
			themDongSanPham(form, "Nhà cung cấp *", supBox);
			themDongSanPham(form, "Giá nhập *", kemLoi(cost, costError));
			themDongSanPham(form, "Số lượng tồn *", kemLoi(qty, qtyError));
			themDongSanPham(form, "Thông số kỹ thuật", new JScrollPane(spec));
			themDongSanPham(form, "Trạng thái", active);
			JCheckBox serial = new JCheckBox("Quản lý theo Serial/IMEI");
			themDongSanPham(form, "Serial/IMEI", serial);
			themDongSanPham(form, "Giá bán khi lưu (đã gồm VAT)", giaDuKien);
			JPanel noiDung = taoNoiDungSanPham(imageLabel, chooseImage, form);

			catsBox.setSelectedIndex(-1);
			supBox.setSelectedIndex(-1);
			code.setEnabled(false);
			name.setEnabled(false);
			cost.setEnabled(false);
			qty.setEnabled(false);
			spec.setEnabled(false);
			supBox.setEnabled(false);
			active.setEnabled(false);
			serial.setEnabled(false);
			chooseImage.setEnabled(false);
			catsBox.addActionListener(e -> {
				boolean selected = catsBox.getSelectedIndex() >= 0;
				danhMucChon[0] = null;
				code.setEnabled(selected);
				name.setEnabled(selected);
				cost.setEnabled(selected);
				qty.setEnabled(selected);
				spec.setEnabled(selected);
				supBox.setEnabled(selected);
				active.setEnabled(selected);
				serial.setEnabled(selected);
				chooseImage.setEnabled(selected);
				if (selected) {
					try {
						String[] selectedCategory = cats.get(catsBox.getSelectedIndex());
						String maDM = selectedCategory[0];
						taxInfo.setText(thongTinThue(selectedCategory));
						code.setText(phatSinhMaSanPhamTheoDanhMuc(maDM));
						danhMucChon[0] = controller.layDanhMuc(maDM);
						codeError.setText(" ");
					} catch (Exception ex) {
						code.setText("");
						codeError.setText("Không sinh được mã: " + ex.getMessage());
					}
				} else {
					taxInfo.setText("Chọn danh mục để xem thuế áp dụng");
				}
				capNhatGiaBanDuKien(giaDuKien, cost.getText(), danhMucChon[0]);
			});

			Runnable validate = () -> {
				String n = layGiaTriNhap(name, "Nhập tên sản phẩm");
				String c = layGiaTriNhap(cost, "Ví dụ: 2500000");
				String q = layGiaTriNhap(qty, "Nhập số lượng tồn (từ 0 trở lên)");
				nameError.setText(n.trim().isEmpty() ? "Tên sản phẩm không được để trống." : " ");
				try {
					if (c.isEmpty())
						throw new NumberFormatException();
					docGiaNhap(c);
					costError.setText(" ");
				} catch (Exception ex) {
					costError.setText(c.isEmpty() ? "Nhập giá nhập lớn hơn 0." : "Giá nhập phải là số lớn hơn 0.");
				}
				try {
					if (q.isEmpty())
						throw new NumberFormatException();
					if (Integer.parseInt(q) < 0)
						throw new NumberFormatException();
					qtyError.setText(" ");
				} catch (Exception ex) {
					qtyError.setText(
							q.isEmpty() ? "Nhập số nguyên từ 0 trở lên." : "Số lượng phải là số nguyên từ 0 trở lên.");
				}
			};
			themKiemTraTrucTiep(name, validate);
			themKiemTraTrucTiep(cost, validate);
			themKiemTraTrucTiep(cost, () -> capNhatGiaBanDuKien(giaDuKien, cost.getText(), danhMucChon[0]));
			themKiemTraTrucTiep(qty, validate);

			if (cats.isEmpty() || suppliers.isEmpty())
				throw new IllegalStateException("Cần có danh mục và nhà cung cấp trong CSDL trước khi thêm sản phẩm.");

			String[] nut = {"Lưu sản phẩm", "Hủy"};
			while (moCuaSoSanPham(noiDung, "Thêm sản phẩm", nut) == 0) {
				validate.run();
				if (danhMucChon[0] == null || code.getText().isBlank() || supBox.getSelectedIndex() < 0
						|| !nameError.getText().isBlank() && !nameError.getText().equals(" ")
						|| !costError.getText().isBlank() && !costError.getText().equals(" ")
						|| !qtyError.getText().isBlank() && !qtyError.getText().equals(" ")) {
					JOptionPane.showMessageDialog(this, "Vui lòng sửa các thông tin đang báo lỗi.", "Dữ liệu chưa hợp lệ",
							JOptionPane.WARNING_MESSAGE);
					continue;
				}

				String dm = catsBox.getSelectedItem().toString(), ncc = supBox.getSelectedItem().toString();
				String ma = code.getText().trim();
				////////////////////////////////
				SanPham s = new SanPham(ma, layGiaTriNhap(name, "Nhập tên sản phẩm").trim(),
						docGiaNhap(layGiaTriNhap(cost, "Ví dụ: 2500000")),
						Integer.parseInt(layGiaTriNhap(qty, "Nhập số lượng tồn (từ 0 trở lên)")),
						spec.getText().trim(), active.isSelected(), null,
						controller.layDanhMuc(dm.split(" \\|")[0]), controller.layNhaCungCap(ncc.split(" \\|")[0]), serial.isSelected());

				if (selectedImage[0] != null) {
					String imagePath = controller.luuAnhSanPham(selectedImage[0], ma);
					s.setDuongDanAnh(imagePath);
				}

				controller.themSanPham(s);
				/////////////////////////////
				String message = "Đã thêm sản phẩm. Giá bán được tính theo tỷ lệ lợi nhuận danh mục.";

				JOptionPane.showMessageDialog(this, message);
				taiDanhSach();
				return;
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể thêm sản phẩm", JOptionPane.ERROR_MESSAGE);
		}
	}

	private JTextField taoOCoGoiY(String hint) {
		JTextField field = new JTextField(hint);
		field.setForeground(new Color(145, 95, 48));
		field.putClientProperty("hint", hint);
		field.addFocusListener(new java.awt.event.FocusAdapter() {
			public void focusGained(java.awt.event.FocusEvent e) {
				if (field.getText().equals(hint)) {
					field.setText("");
					field.setForeground(ink);
				}
			}

			public void focusLost(java.awt.event.FocusEvent e) {
				if (field.getText().isBlank()) {
					field.setText(hint);
					field.setForeground(new Color(145, 95, 48));
				}
			}
		});
		return field;
	}

	private String layGiaTriNhap(JTextField field, String hint) {
		return field.getText().equals(hint) ? "" : field.getText();
	}

	private JLabel taoNhanLoi() {
		JLabel label = new JLabel(" ");
		label.setForeground(new Color(178, 63, 48));
		label.setFont(new Font("Arial", Font.PLAIN, 11));
		return label;
	}

	private void themKiemTraTrucTiep(JTextField field, Runnable validation) {
		field.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) {
				validation.run();
			}

			public void removeUpdate(DocumentEvent e) {
				validation.run();
			}

			public void changedUpdate(DocumentEvent e) {
				validation.run();
			}
		});
	}

	private String phatSinhMaSanPhamTheoDanhMuc(String maDM) throws Exception {
		Map<String, String> prefixes = new HashMap<String, String>();
		prefixes.put("DM001", "TL");
		prefixes.put("DM002", "MG");
		prefixes.put("DM003", "GD");
		prefixes.put("DM004", "ML");
		prefixes.put("DM005", "DT");
		prefixes.put("DM006", "PK");
		String prefix = prefixes.get(maDM);
		if (prefix == null) {
			String normalized = maDM.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
			prefix = (normalized + "XX").substring(0, 2);
		}
		int max = 0;
		for (SanPham product : all) {
			String code = product.getMaSP();
			if (code != null && code.startsWith(prefix) && code.length() > 2) {
				try {
					max = Math.max(max, Integer.parseInt(code.substring(2)));
				} catch (NumberFormatException ignored) {
				}
			}
		}
		return prefix + String.format(Locale.ROOT, "%05d", max + 1);
	}

	private static class BoVeDongXenKe extends DefaultTableCellRenderer {
		public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
			super.getTableCellRendererComponent(t, v, s, f, r, c);
			setBorder(new EmptyBorder(0, 8, 0, 8));
			setBackground(r % 2 == 0 ? Color.WHITE : new Color(238, 240, 243));

			if (s) {
				setBackground(t.getSelectionBackground());
				// Nếu ô đang được chọn thì dùng màu nền chọn của bảng
			} else {
				setBackground(r % 2 == 0 ? Color.WHITE : new Color(238, 240, 243));
				// Nếu chưa chọn thì dùng màu nền xen kẽ
			}

			setForeground(Color.BLACK);
			// Luôn giữ màu chữ đen, kể cả khi chọn dòng

			return this;
		}
	}
}

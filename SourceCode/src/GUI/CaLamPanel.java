package GUI;

import Controller.CaLamController;
import Controller.NhanVienController;
import Entity.NhanVien;
import Entity.MauCaLam;
import Entity.PhanCongCaTruc;
import Entity.VaiTro;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.BooleanSupplier;

/** Lịch phân ca theo tuần, có tìm kiếm và lọc nhân viên. */
public class CaLamPanel extends JPanel {
	private static final Color INK = new Color(45, 52, 60);
	private static final Color CYAN = new Color(218, 246, 250);
	private static final Color GREEN = new Color(226, 247, 217);
	private static final Color PURPLE = new Color(235, 229, 250);
	private static final String SEARCH_PROMPT = "Tìm theo mã hoặc tên nhân viên";
	private final CaLamController controller = new CaLamController();
	private final NhanVienController nhanVienController = new NhanVienController();
	private final JTextField search = new JTextField(16);
	private final JTextField weekDate = new JTextField(
			DatePickerDialog.dinhDang(LocalDate.now().with(DayOfWeek.MONDAY)), 10);
	private final JCheckBox roleManager = new JCheckBox("Quản lý");
	private final JCheckBox roleSales = new JCheckBox("Bán hàng");
	private final JCheckBox roleCare = new JCheckBox("Chăm sóc");
	private final JCheckBox statusWorking = new JCheckBox("Đang làm", true);
	private final JCheckBox statusResigned = new JCheckBox("Đã nghỉ");
	private final DefaultTableModel model = new DefaultTableModel(new Object[] { "Ca làm · Thời gian", "Thứ Hai",
			"Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ nhật" }, 0) {
		@Override
		public boolean isCellEditable(int row, int column) {
			return false;
		}
	};
	private final JTable table = new JTable(model);
	private boolean searchPromptActive = true;
	private List<NhanVien> employees = new ArrayList<>();
	private List<MauCaLam> shifts = new ArrayList<>();
	private List<PhanCongCaTruc> assignmentsForWeek = new ArrayList<>();
	private final Map<LocalDate, List<PhanCongCaTruc>> weekCache = new HashMap<>();
	private LocalDate weekLoaded = null;
	private boolean baseDataLoaded;
	private SwingWorker<DuLieuCaLam, Void> baseDataWorker;
	private SwingWorker<List<PhanCongCaTruc>, Void> weekDataWorker;
	private LocalDate weekStart = LocalDate.now().with(DayOfWeek.MONDAY);
	private final DateTimeFormatter dayFormat = DateTimeFormatter.ofPattern("dd/MM");

	public CaLamPanel() {
		setLayout(new BorderLayout(0, 10));
		setBackground(new Color(247, 248, 250));
		setBorder(new EmptyBorder(8, 8, 8, 8));
		add(taoHeader(), BorderLayout.NORTH);
		styleTable();
		JScrollPane scroll = new JScrollPane(table);
		scroll.getViewport().addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override
			public void componentResized(java.awt.event.ComponentEvent event) {
				SwingUtilities.invokeLater(CaLamPanel.this::canChieuCaoLich);
			}
		});
		scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 229, 234)));
		add(scroll, BorderLayout.CENTER);
		add(taoLegend(), BorderLayout.SOUTH);
		search.setText(SEARCH_PROMPT);
		search.setForeground(new Color(125, 130, 138));
		search.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent event) {
				taiLich();
			}

			@Override
			public void removeUpdate(DocumentEvent event) {
				taiLich();
			}

			@Override
			public void changedUpdate(DocumentEvent event) {
				taiLich();
			}
		});
		for (JCheckBox filter : new JCheckBox[] { roleManager, roleSales, roleCare, statusWorking, statusResigned }) {
			filter.setForeground(INK);
			filter.setOpaque(false);
			filter.addActionListener(event -> taiLich());
		}
		search.addFocusListener(new java.awt.event.FocusAdapter() {
			@Override
			public void focusGained(java.awt.event.FocusEvent event) {
				if (searchPromptActive) {
					search.setText("");
					search.setForeground(INK);
					searchPromptActive = false;
				}
			}

			@Override
			public void focusLost(java.awt.event.FocusEvent event) {
				if (search.getText().trim().isEmpty()) {
					searchPromptActive = true;
					search.setText(SEARCH_PROMPT);
					search.setForeground(new Color(125, 130, 138));
				}
			}
		});
		table.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent event) {
				if (event.getClickCount() == 2)
					moTuyChonPhanCa(event);
			}
		});
		// Đọc dữ liệu mới khi trang Ca làm được mở lại trong CardLayout.
		addHierarchyListener(event -> {
			if ((event.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
				lamMoiDuLieu(null);
			}
		});
	}

	private JPanel taoHeader() {
		JPanel root = new JPanel();
		root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
		root.setOpaque(false);
		search.setToolTipText(SEARCH_PROMPT);
		JPanel searchRow = ThanhTimKiem.tao(search, SEARCH_PROMPT, this::taiLich);

		JPanel heading = new JPanel(new BorderLayout());
		heading.setOpaque(false);
		JLabel title = new JLabel("Phân công ca làm");
		title.setFont(new Font("Arial", Font.BOLD, 24));
		title.setForeground(INK);
		heading.add(title, BorderLayout.WEST);
		JLabel subtitle = new JLabel("Lịch tuần · Thứ Hai đến Chủ nhật");
		subtitle.setFont(new Font("Arial", Font.PLAIN, 14));
		subtitle.setForeground(new Color(95, 102, 112));
		heading.add(subtitle, BorderLayout.EAST);
		addHeaderRow(root, heading, 0);

		JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
		filters.setOpaque(false);
		filters.add(taoNhomLoc("Vai trò", roleManager, roleSales, roleCare));
		filters.add(taoNhomLoc("Trạng thái", statusWorking, statusResigned));
		JButton clearFilters = new JButton("Xóa lọc");
		clearFilters.setToolTipText("Xóa từ khóa và bộ lọc nhân viên");
		clearFilters.addActionListener(event -> xoaBoLoc());

		JPanel filterFooter = new JPanel(new BorderLayout(10, 0));
		filterFooter.setOpaque(false);
		JLabel filterHint = new JLabel("Lọc lịch theo nhân viên, vai trò và trạng thái");
		filterHint.setFont(new Font("Arial", Font.PLAIN, 14));
		filterHint.setForeground(new Color(105, 110, 118));
		filterFooter.add(filterHint, BorderLayout.WEST);
		JPanel clearActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		clearActions.setOpaque(false);
		clearActions.add(clearFilters);
		filterFooter.add(clearActions, BorderLayout.EAST);

		JPanel filterCard = new JPanel(new BorderLayout(0, 7));
		filterCard.setOpaque(true);
		filterCard.setBackground(Color.WHITE);
		filterCard.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(224, 228, 233)), new EmptyBorder(14, 12, 14, 12)));
		filterCard.add(searchRow, BorderLayout.NORTH);
		filterCard.add(filters, BorderLayout.CENTER);
		filterCard.add(filterFooter, BorderLayout.SOUTH);

		JPanel week = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		week.setOpaque(false);
		JButton prev = new JButton("‹");
		JButton next = new JButton("›");
		JButton today = new JButton("Tuần này");
		JButton assign = new JButton("＋ Phân ca");
		GiaoDienChung.apDungNutVang(assign);
		assign.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(221, 177, 38)),
				new EmptyBorder(7, 12, 7, 12)));
		assign.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		week.add(prev);
		JLabel weekLabel = new JLabel("Tuần bắt đầu:");
		weekLabel.setForeground(INK);
		week.add(weekLabel);
		week.add(validatedInput(weekDate, "Ngày đầu tuần, dd/MM/yyyy.", errorLabel(),
				() -> validateDate(weekDate.getText())));
		week.add(next);
		week.add(today);
		week.add(assign);
		addHeaderRow(root, filterCard, 8);
		addHeaderRow(root, week, 5);

		prev.addActionListener(event -> chuyenTuan(-1));
		next.addActionListener(event -> chuyenTuan(1));
		today.addActionListener(event -> {
			weekStart = LocalDate.now().with(DayOfWeek.MONDAY);
			weekDate.setText(DatePickerDialog.dinhDang(weekStart));
			taiLich();
		});
		weekDate.addActionListener(event -> doiNgay());
		assign.addActionListener(event -> hienFormPhanCa());
		return root;
	}

	private JPanel taoNhomLoc(String title, JCheckBox... checks) {
		JPanel group = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 1));
		group.setOpaque(false);
		javax.swing.border.TitledBorder border = BorderFactory.createTitledBorder(title);
		border.setTitleColor(INK);
		border.setTitleFont(new Font("Arial", Font.BOLD, 14));
		group.setBorder(BorderFactory.createCompoundBorder(border, new EmptyBorder(4, 5, 6, 5)));
		for (JCheckBox check : checks) {
			check.setFont(new Font("Arial", Font.PLAIN, 14));
			group.add(check);
		}
		return group;
	}

	private void xoaBoLoc() {
		searchPromptActive = true;
		search.setText(SEARCH_PROMPT);
		search.setForeground(new Color(125, 130, 138));
		roleManager.setSelected(false);
		roleSales.setSelected(false);
		roleCare.setSelected(false);
		statusWorking.setSelected(false);
		statusResigned.setSelected(false);
		taiLich();
	}

	private void addHeaderRow(JPanel parent, JComponent row, int topGap) {
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height + 8));
		if (topGap > 0)
			parent.add(Box.createVerticalStrut(topGap));
		parent.add(row);
	}

	private JPanel taoLegend() {
		JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
		legend.setOpaque(false);
		legend.add(new JLabel("Chú thích"));
		legend.add(chip("Ca sáng", CYAN));
		legend.add(chip("Ca chiều", GREEN));
		legend.add(chip("Ca tối", PURPLE));
		legend.add(chip("Nghỉ / chưa phân ca", new Color(238, 240, 243)));
		legend.add(new JLabel("Bấm đúp vào ô để thêm hoặc sửa nhân viên trực"));
		return legend;
	}

	private JLabel chip(String text, Color color) {
		JLabel label = new JLabel("  " + text + "  ");
		label.setOpaque(true);
		label.setBackground(color);
		label.setBorder(new EmptyBorder(4, 4, 4, 4));
		return label;
	}

	private void styleTable() {
		table.setRowHeight(84);
		table.setFont(new Font("Arial", Font.PLAIN, 14));
		table.setSelectionBackground(GiaoDienChung.SELECTION);
		table.setSelectionForeground(GiaoDienChung.TEXT);
		table.setShowVerticalLines(false);
		table.setGridColor(new Color(235, 238, 241));
		table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
		table.getTableHeader().setBackground(CYAN);
		table.getTableHeader().setForeground(INK);
		table.setDefaultRenderer(Object.class, new ShiftRenderer());
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
		table.setFillsViewportHeight(true);
		table.getTableHeader().setResizingAllowed(false);
		table.getTableHeader().setReorderingAllowed(false);
		for (int column = 0; column < table.getColumnCount(); column++) {
			table.getColumnModel().getColumn(column).setPreferredWidth(150);
		}
	}

	/** Làm mới dữ liệu, bỏ kết quả tải cũ và chỉ mở form sau khi tải thành công. */
	private void lamMoiDuLieu(Runnable sauKhiTai) {
		if (baseDataWorker != null && !baseDataWorker.isDone())
			baseDataWorker.cancel(true);
		baseDataWorker = null;
		if (weekDataWorker != null && !weekDataWorker.isDone())
			weekDataWorker.cancel(true);
		weekDataWorker = null;
		baseDataLoaded = false;
		weekCache.clear();
		weekLoaded = null;
		assignmentsForWeek = new ArrayList<>();
		napDuLieu(sauKhiTai);
	}

	private void napDuLieu(Runnable sauKhiTai) {
		if (baseDataWorker != null && !baseDataWorker.isDone())
			return;
		model.setRowCount(0);
		model.addRow(new Object[] { "Đang tải lịch...", "", "", "", "", "", "", "" });
		baseDataWorker = new SwingWorker<DuLieuCaLam, Void>() {
			@Override
			protected DuLieuCaLam doInBackground() throws Exception {
				return new DuLieuCaLam(nhanVienController.getAll(), controller.getMauCa());
			}

			@Override
			protected void done() {
				// Tác vụ đã bị thay thế không được ghi dữ liệu cũ lên giao diện.
				if (this != baseDataWorker || isCancelled())
					return;
				try {
					DuLieuCaLam data = get();
					employees = data.employees;
					shifts = data.shifts;
					baseDataLoaded = true;
					taiLich();
					if (sauKhiTai != null && CaLamPanel.this.isShowing())
						sauKhiTai.run();
				} catch (Exception ex) {
					model.setRowCount(0);
					baoLoi(ex instanceof java.util.concurrent.ExecutionException && ex.getCause() instanceof Exception
							? (Exception) ex.getCause()
							: ex);
				}
			}
		};
		baseDataWorker.execute();
	}

	private void chuyenTuan(int amount) {
		try {
			weekStart = chuanHoaNgayCa(weekDate, "Ngày đầu tuần").with(DayOfWeek.MONDAY).plusWeeks(amount);
		} catch (IllegalArgumentException ex) {
			baoLoi(ex);
			return;
		}
		weekDate.setText(DatePickerDialog.dinhDang(weekStart));
		taiLich();
	}

	private void doiNgay() {
		try {
			weekStart = chuanHoaNgayCa(weekDate, "Ngày đầu tuần").with(DayOfWeek.MONDAY);
			weekDate.setText(DatePickerDialog.dinhDang(weekStart));
			taiLich();
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Ngày không hợp lệ", JOptionPane.WARNING_MESSAGE);
		}
	}

	private void taiLich() {
		try {
			weekStart = DatePickerDialog.docNgay(weekDate.getText()).with(DayOfWeek.MONDAY);
			capNhatTieuDeNgay();
			if (!baseDataLoaded)
				return;
			if (weekCache.containsKey(weekStart)) {
				assignmentsForWeek = weekCache.get(weekStart);
				weekLoaded = weekStart;
				hienThiLichTuan();
				return;
			}
			if (weekDataWorker != null && !weekDataWorker.isDone())
				return;

			LocalDate requestedWeek = weekStart;
			model.setRowCount(0);
			model.addRow(new Object[] { "Đang tải lịch tuần...", "", "", "", "", "", "", "" });
			weekDataWorker = new SwingWorker<List<PhanCongCaTruc>, Void>() {
				@Override
				protected List<PhanCongCaTruc> doInBackground() throws Exception {
					List<PhanCongCaTruc> result = new ArrayList<>();
					for (int dayIndex = 0; dayIndex < 7; dayIndex++) {
						result.addAll(controller.getTheoNgay(requestedWeek.plusDays(dayIndex)));
					}
					return result;
				}

				@Override
				protected void done() {
					if (this != weekDataWorker || isCancelled())
						return;
					try {
						assignmentsForWeek = get();
						weekLoaded = requestedWeek;
						weekCache.put(requestedWeek, assignmentsForWeek);
						if (!weekStart.equals(requestedWeek))
							taiLich();
						else
							hienThiLichTuan();
					} catch (Exception ex) {
						if (weekStart.equals(requestedWeek)) {
							model.setRowCount(0);
							baoLoi(ex instanceof java.util.concurrent.ExecutionException
									&& ex.getCause() instanceof Exception ? (Exception) ex.getCause() : ex);
						} else
							taiLich();
					}
				}
			};
			weekDataWorker.execute();
		} catch (Exception ex) {
			baoLoi(ex);
		}
	}

	private void capNhatTieuDeNgay() {
		String[] tenThu = { "Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ nhật" };
		table.getColumnModel().getColumn(0).setHeaderValue("Ca làm · Thời gian");
		for (int dayIndex = 0; dayIndex < 7; dayIndex++) {
			table.getColumnModel().getColumn(dayIndex + 1)
					.setHeaderValue(tenThu[dayIndex] + " " + weekStart.plusDays(dayIndex).format(dayFormat));
		}
		table.getTableHeader().repaint();
	}

	private void hienThiLichTuan() {
		model.setRowCount(0);
		String query = searchPromptActive ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
		Set<String> nhanVienPhuHop = new HashSet<>();
		for (NhanVien employee : employees) {
			if (!phuHop(employee))
				continue;
			boolean matchesSearch = query.isEmpty() || chuoiChua(employee.getMaNV(), query)
					|| chuoiChua(employee.getHoTen(), query);
			if (matchesSearch)
				nhanVienPhuHop.add(employee.getMaNV());
		}

		Map<String, Map<LocalDate, List<String>>> assignments = new HashMap<>();
		for (PhanCongCaTruc assignment : assignmentsForWeek) {
			LocalDate day = assignment.getNgayTruc();
			String maNV = assignment.getNhanVien().getMaNV();
			String maCa = assignment.getCaLam().getMauCaLam().getMaLoaiCa();
			if (!nhanVienPhuHop.contains(maNV))
				continue;
			String ten = maNV + " · " + assignment.getNhanVien().getHoTen();
			assignments.computeIfAbsent(maCa, key -> new HashMap<>()).computeIfAbsent(day, key -> new ArrayList<>())
					.add(ten);
		}

		shifts.sort(Comparator.comparing(MauCaLam::getGioBatDau));
		for (MauCaLam shift : shifts) {
			Object[] row = new Object[8];
			row[0] = tenCaLich(shift) + "\n" + shift.getGioBatDau().format(DateTimeFormatter.ofPattern("HH:mm")) + " - "
					+ shift.getGioKetThuc().format(DateTimeFormatter.ofPattern("HH:mm"));
			for (int dayIndex = 0; dayIndex < 7; dayIndex++) {
				LocalDate day = weekStart.plusDays(dayIndex);
				List<String> labels = assignments.getOrDefault(shift.getMaLoaiCa(), Collections.emptyMap())
						.getOrDefault(day, Collections.emptyList());
				row[dayIndex + 1] = String.join("\n", labels);
			}
			model.addRow(row);
		}
		SwingUtilities.invokeLater(this::canChieuCaoLich);
		table.getTableHeader().repaint();
	}

	private void canChieuCaoLich() {
		if (!(table.getParent() instanceof JViewport viewport))
			return;
		int rows = table.getRowCount();
		if (rows == 0 || viewport.getHeight() == 0 || table.getWidth() == 0)
			return;
		int available = viewport.getExtentSize().height;
		for (int row = 0; row < rows; row++) {
			int height = available / rows + (row < available % rows ? 1 : 0);
			for (int column = 0; column < table.getColumnCount(); column++) {
				JLabel label = (JLabel) table.prepareRenderer(table.getCellRenderer(row, column), row, column);
				javax.swing.text.View html = (javax.swing.text.View) label
						.getClientProperty(javax.swing.plaf.basic.BasicHTML.propertyKey);
				if (html == null)
					continue;
				Insets insets = label.getInsets();
				int width = table.getCellRect(row, column, false).width - insets.left - insets.right;
				html.setSize(Math.max(1, width), 0);
				int needed = (int) Math.ceil(html.getPreferredSpan(javax.swing.text.View.Y_AXIS));
				height = Math.max(height, needed + insets.top + insets.bottom + table.getRowMargin() + 1);
			}
			if (table.getRowHeight(row) != height)
				table.setRowHeight(row, height);
		}
	}

	private void taiLaiTuanSauThayDoi() {
		if (weekDataWorker != null && !weekDataWorker.isDone())
			weekDataWorker.cancel(true);
		weekDataWorker = null;
		weekCache.remove(weekStart);
		weekLoaded = null;
		assignmentsForWeek = new ArrayList<>();
		taiLich();
	}

	private static class DuLieuCaLam {
		final List<NhanVien> employees;
		final List<MauCaLam> shifts;

		DuLieuCaLam(List<NhanVien> employees, List<MauCaLam> shifts) {
			this.employees = employees;
			this.shifts = shifts;
		}
	}

	private boolean chuoiChua(String value, String query) {
		return value != null && value.toLowerCase(Locale.ROOT).contains(query);
	}

	private void moTuyChonPhanCa(java.awt.event.MouseEvent event) {
		int row = table.rowAtPoint(event.getPoint());
		int column = table.columnAtPoint(event.getPoint());
		if (row < 0 || row >= shifts.size() || column < 1)
			return;

		MauCaLam shiftForCell = shifts.get(row);
		LocalDate ngay = weekStart.plusDays(column - 1);
		try {
			List<PhanCongCaTruc> selectedAssignments = new ArrayList<>();
			for (PhanCongCaTruc assignment : assignmentsForWeek) {
				if (assignment.getNgayTruc().equals(ngay)
						&& assignment.getCaLam().getMauCaLam().getMaLoaiCa().equals(shiftForCell.getMaLoaiCa())) {
					selectedAssignments.add(assignment);
				}
			}
			if (selectedAssignments.isEmpty()) {
				hienFormPhanCa(shiftForCell, ngay);
				return;
			}

			PhanCongCaTruc selected = selectedAssignments.get(0);
			if (selectedAssignments.size() > 1) {
				int choice = showAssignmentChooser(selectedAssignments);
				if (choice == -2) {
					hienFormPhanCa(shiftForCell, ngay);
					return;
				}
				if (choice < 0)
					return;
				selected = selectedAssignments.get(choice);
			}

			int action = showAssignmentActions(selected, shiftForCell);
			if (action == 0)
				hienFormSuaPhanCa(selected);
			else if (action == 1)
				xoaPhanCa(selected);
			else if (action == 2)
				hienFormPhanCa(shiftForCell, ngay);
		} catch (Exception ex) {
			baoLoi(ex);
		}
	}

	/** Bộ chọn có chiều rộng ổn định để tên nhân viên không bị cắt. */
	private int showAssignmentChooser(List<PhanCongCaTruc> choices) {
		JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Nhiều nhân viên được phân ca",
				Dialog.ModalityType.APPLICATION_MODAL);
		dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		dialog.setResizable(false);

		JComboBox<String> employeeChoice = new JComboBox<>();
		for (PhanCongCaTruc assignment : choices) {
			NhanVien employee = assignment.getNhanVien();
			employeeChoice.addItem(employee.getMaNV() + " · " + employee.getHoTen());
		}
		employeeChoice.setPrototypeDisplayValue("NV000000 · Nguyễn Văn AAAAAAAAAAAAA");
		employeeChoice.setPreferredSize(new Dimension(480, 34));

		JPanel fields = new JPanel(new GridLayout(0, 1, 0, 8));
		fields.add(new JLabel("Chọn nhân viên trong ca:"));
		fields.add(employeeChoice);
		fields.setBorder(new EmptyBorder(18, 20, 8, 20));

		int[] result = { -1 };
		JButton choose = new JButton("Chọn");
		JButton addEmployee = new JButton("Thêm nhân viên");
		JButton close = new JButton("Đóng");
		choose.addActionListener(event -> {
			result[0] = employeeChoice.getSelectedIndex();
			dialog.dispose();
		});
		addEmployee.addActionListener(event -> {
			result[0] = -2;
			dialog.dispose();
		});
		close.addActionListener(event -> dialog.dispose());

		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
		actions.add(choose);
		actions.add(addEmployee);
		actions.add(close);

		JPanel content = new JPanel(new BorderLayout(8, 8));
		content.add(fields, BorderLayout.CENTER);
		content.add(actions, BorderLayout.SOUTH);
		dialog.setContentPane(content);
		dialog.getRootPane().setDefaultButton(choose);
		dialog.pack();
		dialog.setMinimumSize(new Dimension(560, dialog.getHeight()));
		dialog.setLocationRelativeTo(this);
		dialog.setVisible(true);
		return result[0];
	}

	/** Các nút được chia thành hai hàng để không bị tràn khỏi cửa sổ. */
	private int showAssignmentActions(PhanCongCaTruc assignment, MauCaLam shift) {
		JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Lịch phân ca",
				Dialog.ModalityType.APPLICATION_MODAL);
		dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		dialog.setResizable(false);

		NhanVien employee = assignment.getNhanVien();
		JTextArea details = new JTextArea("Nhân viên: " + employee.getMaNV() + " · " + employee.getHoTen() + "\nCa: "
				+ tenCaLich(shift) + "\nNgày: " + assignment.getNgayTruc());
		details.setEditable(false);
		details.setFocusable(false);
		details.setLineWrap(true);
		details.setWrapStyleWord(true);
		details.setOpaque(false);
		details.setFont(UIManager.getFont("Label.font"));
		details.setBorder(new EmptyBorder(16, 18, 8, 18));
		details.setPreferredSize(new Dimension(500, 100));

		int[] result = { -1 };
		String[] labels = { "Sửa nhân viên / ca", "Xóa phân ca", "Thêm nhân viên", "Đóng" };
		JPanel actions = new JPanel(new GridLayout(2, 2, 10, 8));
		actions.setBorder(new EmptyBorder(4, 18, 16, 18));
		for (int i = 0; i < labels.length; i++) {
			final int action = i;
			JButton button = new JButton(labels[i]);
			button.setPreferredSize(new Dimension(210, 40));
			button.addActionListener(event -> {
				result[0] = action;
				dialog.dispose();
			});
			actions.add(button);
		}

		JPanel content = new JPanel(new BorderLayout(8, 8));
		content.add(details, BorderLayout.CENTER);
		content.add(actions, BorderLayout.SOUTH);
		dialog.setContentPane(content);
		dialog.pack();
		dialog.setMinimumSize(new Dimension(520, dialog.getHeight()));
		dialog.setLocationRelativeTo(this);
		dialog.setVisible(true);
		return result[0];
	}

	private void hienFormSuaPhanCa(PhanCongCaTruc assignment) {
		lamMoiDuLieu(() -> hienFormSuaPhanCaDaNap(assignment));
	}

	private void hienFormSuaPhanCaDaNap(PhanCongCaTruc assignment) {
		try {
			shifts.sort(Comparator.comparing(MauCaLam::getGioBatDau));
			TruongNhapNhanVien employee = new TruongNhapNhanVien(assignment.getNhanVien());
			JComboBox<MauCaLam> shift = new JComboBox<>();
			for (MauCaLam item : shifts)
				shift.addItem(item);
			selectShift(shift, assignment.getCaLam().getMauCaLam().getMaLoaiCa());

			JTextField date = new JTextField(DatePickerDialog.dinhDang(assignment.getNgayTruc()), 10);
			JLabel dateError = errorLabel();
			JPanel form = taoFormPhanCa(employee, shift, date, dateError, "Chọn ca đã tạo.");

			boolean confirmed = showValidatedDialog("Sửa phân ca", form, () -> {
				String message = kiemTraNgayTruc(date);
				showError(date, dateError, message);
				String employeeMessage = employee.validateSelection();
				employee.setError(employeeMessage);
				return message.isEmpty() && employeeMessage.isEmpty();
			});
			if (!confirmed)
				return;

			NhanVien selectedEmployee = employee.getSelectedEmployee();
			MauCaLam selectedShift = (MauCaLam) shift.getSelectedItem();
			if (selectedEmployee == null || selectedShift == null) {
				throw new IllegalArgumentException("Chọn nhân viên và ca làm.");
			}
			controller.capNhatPhanCa(assignment.getMaPhanCong(), selectedEmployee.getMaNV(),
					selectedShift.getMaLoaiCa(), DatePickerDialog.docNgay(date.getText()));
			taiLaiTuanSauThayDoi();
		} catch (Exception ex) {
			baoLoi(ex);
		}
	}

	private void selectShift(JComboBox<MauCaLam> combo, String maLoaiCa) {
		for (int i = 0; i < combo.getItemCount(); i++) {
			if (combo.getItemAt(i).getMaLoaiCa().equals(maLoaiCa)) {
				combo.setSelectedIndex(i);
				return;
			}
		}
	}

	private void xoaPhanCa(PhanCongCaTruc assignment) {
		int answer = JOptionPane.showConfirmDialog(this,
				"Xóa phân ca của " + assignment.getNhanVien().getHoTen() + " ngày " + assignment.getNgayTruc() + "?",
				"Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (answer != JOptionPane.YES_OPTION)
			return;
		try {
			controller.xoaPhanCa(assignment.getMaPhanCong());
			taiLaiTuanSauThayDoi();
		} catch (Exception ex) {
			baoLoi(ex);
		}
	}

	private boolean phuHop(NhanVien nv) {
		boolean roleFilterActive = roleManager.isSelected() || roleSales.isSelected() || roleCare.isSelected();
		String employeeRole = vaiTro(nv);
		boolean roleMatches = (roleManager.isSelected() && "Quản lý".equals(employeeRole))
				|| (roleSales.isSelected() && "Bán hàng".equals(employeeRole))
				|| (roleCare.isSelected() && "Chăm sóc".equals(employeeRole));
		if (roleFilterActive && !roleMatches) {
			return false;
		}
		boolean statusFilterActive = statusWorking.isSelected() || statusResigned.isSelected();
		boolean statusMatches = (statusWorking.isSelected() && nv.isDangLam())
				|| (statusResigned.isSelected() && !nv.isDangLam());
		return !statusFilterActive || statusMatches;
	}

	private String vaiTro(NhanVien nv) {
		VaiTro roleValue = nv.getTaiKhoan() == null ? VaiTro.NHAN_VIEN : nv.getTaiKhoan().getVaiTro();
		if (roleValue == VaiTro.QUAN_LY)
			return "Quản lý";
		if (roleValue == VaiTro.CSKH)
			return "Chăm sóc";
		return "Bán hàng";
	}

	private String tenCaLich(MauCaLam ca) {
		String name = ca.getTenCa() == null ? "" : ca.getTenCa().toLowerCase(Locale.ROOT);
		if (name.contains("sáng"))
			return "Ca sáng";
		if (name.contains("chiều"))
			return "Ca chiều";
		if (name.contains("tối") || name.contains("đêm"))
			return "Ca tối";
		if (ca.getGioBatDau().isBefore(LocalTime.NOON))
			return "Ca sáng";
		if (ca.getGioBatDau().isBefore(LocalTime.of(17, 0)))
			return "Ca chiều";
		return "Ca tối";
	}

	private void hienFormPhanCa() {
		hienFormPhanCa(null, weekStart);
	}

	private void hienFormPhanCa(MauCaLam caMacDinh, LocalDate ngayMacDinh) {
		lamMoiDuLieu(() -> hienFormPhanCaDaNap(caMacDinh, ngayMacDinh));
	}

	private void hienFormPhanCaDaNap(MauCaLam caMacDinh, LocalDate ngayMacDinh) {
		try {
			if (!baseDataLoaded) {
				JOptionPane.showMessageDialog(this, "Đang tải dữ liệu nhân viên và ca làm, vui lòng thử lại sau.");
				return;
			}
			shifts.sort(Comparator.comparing(MauCaLam::getGioBatDau));
			if (shifts.isEmpty()) {
				throw new IllegalStateException("Chưa có mẫu ca làm A, B, C trong cơ sở dữ liệu.");
			}

			TruongNhapNhanVien employee = new TruongNhapNhanVien(null);
			JComboBox<MauCaLam> shift = new JComboBox<>();
			for (MauCaLam item : shifts)
				shift.addItem(item);
			if (caMacDinh != null)
				selectShift(shift, caMacDinh.getMaLoaiCa());
			JTextField date = new JTextField(DatePickerDialog.dinhDang(ngayMacDinh == null ? weekStart : ngayMacDinh),
					10);
			JLabel dateError = errorLabel();

			JPanel form = taoFormPhanCa(employee, shift, date, dateError, "Chọn ca đã được tạo.");

			boolean confirmed = showValidatedDialog("Phân công ca", form, () -> {
				String dateMessage = kiemTraNgayTruc(date);
				showError(date, dateError, dateMessage);
				String employeeMessage = employee.validateSelection();
				employee.setError(employeeMessage);
				return dateMessage.isEmpty() && employeeMessage.isEmpty();
			});
			if (!confirmed)
				return;

			NhanVien selectedEmployee = employee.getSelectedEmployee();
			MauCaLam selectedShift = (MauCaLam) shift.getSelectedItem();
			if (selectedEmployee == null || selectedShift == null) {
				throw new IllegalArgumentException("Chọn nhân viên và ca làm.");
			}
			controller.phanCong(selectedEmployee.getMaNV(), selectedShift.getMaLoaiCa(),
					DatePickerDialog.docNgay(date.getText()));
			taiLaiTuanSauThayDoi();
		} catch (Exception ex) {
			baoLoi(ex);
		}
	}

	/** Giữ form mở khi dữ liệu sai để người dùng thấy lỗi ngay dưới ô nhập. */
	private boolean showValidatedDialog(String title, JPanel form, BooleanSupplier validator) {
		JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), title,
				Dialog.ModalityType.APPLICATION_MODAL);
		dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		dialog.setResizable(false);

		JButton save = new JButton("Lưu");
		JButton cancel = new JButton("Hủy");
		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		actions.add(cancel);
		actions.add(save);

		JPanel content = new JPanel(new BorderLayout(8, 10));
		content.setBorder(new EmptyBorder(12, 14, 10, 14));
		content.add(form, BorderLayout.CENTER);
		content.add(actions, BorderLayout.SOUTH);
		dialog.setContentPane(content);

		boolean[] confirmed = { false };
		save.addActionListener(event -> {
			if (validator.getAsBoolean()) {
				confirmed[0] = true;
				dialog.dispose();
			}
		});
		cancel.addActionListener(event -> dialog.dispose());
		dialog.getRootPane().setDefaultButton(save);
		dialog.pack();
		dialog.setLocationRelativeTo(this);
		dialog.setVisible(true);
		return confirmed[0];
	}

	private JPanel comboHelp(JComboBox<?> combo, String hint) {
		JPanel group = new JPanel();
		group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
		group.setOpaque(false);
		group.add(combo);
		group.add(noteLabel(hint));
		return group;
	}

	private JPanel taoFormPhanCa(TruongNhapNhanVien employee, JComboBox<MauCaLam> shift, JTextField date,
			JLabel dateError, String shiftHint) {
		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
		form.setBorder(new EmptyBorder(8, 8, 8, 8));

		addFormRow(form, 0, "Mã hoặc tên nhân viên", employee);
		addFormRow(form, 1, "Ca làm", comboHelp(shift, shiftHint));
		addFormRow(form, 2, "Ngày trực",
				validatedInput(date, "Định dạng dd/MM/yyyy.", dateError, () -> validateDate(date.getText())));
		return form;
	}

	private void addFormRow(JPanel form, int row, String text, JComponent input) {
		GridBagConstraints label = new GridBagConstraints();
		label.gridx = 0;
		label.gridy = row * 2;
		label.weightx = 1;
		label.fill = GridBagConstraints.HORIZONTAL;
		label.anchor = GridBagConstraints.WEST;
		label.insets = new Insets(row == 0 ? 2 : 14, 2, 4, 2);

		GridBagConstraints field = new GridBagConstraints();
		field.gridx = 0;
		field.gridy = row * 2 + 1;
		field.weightx = 1;
		field.fill = GridBagConstraints.HORIZONTAL;
		field.anchor = GridBagConstraints.NORTHWEST;
		field.insets = new Insets(0, 2, 0, 2);

		form.add(new JLabel(text), label);
		form.add(input, field);
	}

	private class TruongNhapNhanVien extends JPanel {
		private final JTextField field = new JTextField(18);
		private final DefaultListModel<NhanVien> suggestionModel = new DefaultListModel<>();
		private final JList<NhanVien> suggestions = new JList<>(suggestionModel);
		private final JScrollPane suggestionScroll = new JScrollPane(suggestions);
		private final CardLayout suggestionLayout = new CardLayout();
		private final JPanel suggestionArea = new JPanel(suggestionLayout);
		private final JLabel selectionError = errorLabel();
		private boolean dangChonGoiY;
		private String maNhanVienDaChon;

		TruongNhapNhanVien(NhanVien nhanVienMacDinh) {
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setOpaque(false);
			if (nhanVienMacDinh != null) {
				maNhanVienDaChon = nhanVienMacDinh.getMaNV();
				field.setText(hienThiNhanVien(nhanVienMacDinh));
			}
			field.setPreferredSize(new Dimension(420, 34));
			field.setMaximumSize(new Dimension(520, 34));
			field.setToolTipText("Nhập mã hoặc tên, sau đó bấm chọn nhân viên trong danh sách gợi ý.");
			field.setAlignmentX(Component.LEFT_ALIGNMENT);
			add(field);

			suggestions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
			suggestions.setVisibleRowCount(3);
			suggestions.setFixedCellHeight(26);
			suggestions.setPreferredSize(new Dimension(400, 3 * 26));
			suggestions.setCellRenderer(new DefaultListCellRenderer() {
				@Override
				public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
						boolean focus) {
					JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
					if (value instanceof NhanVien) {
						NhanVien employee = (NhanVien) value;
						label.setText(employee.getMaNV() + " · " + employee.getHoTen());
					}
					return label;
				}
			});
			suggestionScroll.setBorder(BorderFactory.createLineBorder(new Color(215, 220, 226)));
			suggestionScroll.setPreferredSize(new Dimension(420, 92));
			suggestionScroll.setMinimumSize(new Dimension(420, 92));
			suggestionScroll.getViewport().setPreferredSize(new Dimension(400, 3 * 26));
			suggestionArea.setPreferredSize(new Dimension(420, 92));
			suggestionArea.setMinimumSize(new Dimension(420, 92));
			suggestionArea.setMaximumSize(new Dimension(520, 92));
			suggestionArea.setAlignmentX(Component.LEFT_ALIGNMENT);
			suggestionArea.setOpaque(false);
			JLabel emptySuggestions = new JLabel(" ");
			emptySuggestions.setPreferredSize(new Dimension(420, 92));
			suggestionArea.add(emptySuggestions, "empty");
			suggestionArea.add(suggestionScroll, "suggestions");
			add(noteLabel("Nhập mã hoặc tên nhân viên đang làm; bấm vào gợi ý để chọn."));
			add(suggestionArea);
			suggestionLayout.show(suggestionArea, "empty");
			add(selectionError);

			field.getDocument().addDocumentListener(new DocumentListener() {
				private void updateSuggestions() {
					if (dangChonGoiY)
						return;
					maNhanVienDaChon = null;
					setError("");
					String query = field.getText().trim().toLowerCase(Locale.ROOT);
					suggestionModel.clear();
					if (!query.isEmpty()) {
						for (NhanVien employee : employees) {
							if (!employee.isDangLam())
								continue;
							boolean matches = chuoiChua(employee.getMaNV(), query)
									|| chuoiChua(employee.getHoTen(), query);
							if (!matches)
								continue;
							suggestionModel.addElement(employee);
							if (suggestionModel.size() >= 8)
								break;
						}
					}
					suggestions.setPreferredSize(
							new Dimension(400, Math.max(3, suggestionModel.size()) * suggestions.getFixedCellHeight()));
					suggestionLayout.show(suggestionArea, suggestionModel.isEmpty() ? "empty" : "suggestions");
					setSuggestionsVisible(!suggestionModel.isEmpty());
					revalidate();
					repaint();
				}

				@Override
				public void insertUpdate(DocumentEvent event) {
					updateSuggestions();
				}

				@Override
				public void removeUpdate(DocumentEvent event) {
					updateSuggestions();
				}

				@Override
				public void changedUpdate(DocumentEvent event) {
					updateSuggestions();
				}
			});

			suggestions.addMouseListener(new java.awt.event.MouseAdapter() {
				@Override
				public void mouseClicked(java.awt.event.MouseEvent event) {
					int index = suggestions.locationToIndex(event.getPoint());
					if (index < 0 || index >= suggestionModel.size())
						return;
					Rectangle bounds = suggestions.getCellBounds(index, index);
					if (bounds == null || !bounds.contains(event.getPoint()))
						return;
					NhanVien selected = suggestionModel.getElementAt(index);
					dangChonGoiY = true;
					field.setText(hienThiNhanVien(selected));
					maNhanVienDaChon = selected.getMaNV();
					dangChonGoiY = false;
					field.setToolTipText(selected.getMaNV() + " · " + selected.getHoTen());
					suggestionModel.clear();
					suggestionLayout.show(suggestionArea, "empty");
					setSuggestionsVisible(false);
					revalidate();
					repaint();
					field.requestFocusInWindow();
					field.setCaretPosition(field.getText().length());
				}
			});
		}

		private void setSuggestionsVisible(boolean visible) {
			suggestionLayout.show(suggestionArea, visible ? "suggestions" : "empty");
		}

		private String hienThiNhanVien(NhanVien employee) {
			return employee.getMaNV() + " · " + employee.getHoTen();
		}

		NhanVien getSelectedEmployee() {
			if (maNhanVienDaChon == null) {
				throw new IllegalArgumentException(
						"Hãy nhập mã hoặc tên rồi bấm chọn nhân viên trong danh sách gợi ý.");
			}
			for (NhanVien employee : employees) {
				if (maNhanVienDaChon.equals(employee.getMaNV())) {
					if (!employee.isDangLam())
						throw new IllegalArgumentException("Nhân viên đã nghỉ, vui lòng chọn nhân viên đang làm.");
					return employee;
				}
			}
			throw new IllegalArgumentException("Không tìm thấy nhân viên đã chọn; hãy chọn lại từ danh sách gợi ý.");
		}

		String validateSelection() {
			try {
				getSelectedEmployee();
				return "";
			} catch (IllegalArgumentException ex) {
				return ex.getMessage();
			}
		}

		void setError(String message) {
			selectionError.setText(message == null || message.isEmpty() ? " " : message);
		}

	}

	private JPanel validatedInput(JTextField field, String hint, JLabel error, Supplier<String> validator) {
		JPanel group = new JPanel();
		group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
		group.setOpaque(false);
		boolean laONgay = hint.contains("dd/MM/yyyy");
		if (laONgay)
			DatePickerDialog.tuChenGachNgay(field);
		JComponent input = laONgay ? DatePickerDialog.taoONgay(this, field, field == weekDate ? this::doiNgay : () -> {
		}) : field;
		input.setAlignmentX(Component.LEFT_ALIGNMENT);
		group.add(input);
		group.add(noteLabel(hint));
		group.add(error);
		field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			private void update() {
				showError(field, error, validator.get());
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
		return group;
	}

	private JLabel noteLabel(String text) {
		JLabel label = new JLabel(text);
		label.setFont(new Font("Arial", Font.PLAIN, 12));
		label.setForeground(new Color(105, 110, 118));
		return label;
	}

	private JLabel errorLabel() {
		JLabel label = new JLabel(" ");
		label.setFont(new Font("Arial", Font.BOLD, 12));
		label.setForeground(new Color(205, 35, 45));
		return label;
	}

	private String validateDate(String value) {
		try {
			String ten = "Ngày";
			return DatePickerDialog.docNgayLoc(value, ten) == null ? "Vui lòng nhập ngày." : "";
		} catch (IllegalArgumentException ex) {
			return ex.getMessage();
		}
	}

	private LocalDate chuanHoaNgayCa(JTextField oNgay, String ten) {
		LocalDate ngay = DatePickerDialog.chuanHoaNgayLoc(oNgay, ten, thongBao -> JOptionPane.showMessageDialog(this,
				thongBao, "Đã điều chỉnh ngày", JOptionPane.INFORMATION_MESSAGE));
		if (ngay == null)
			throw new IllegalArgumentException("Vui lòng nhập " + ten + ".");
		return ngay;
	}

	private String kiemTraNgayTruc(JTextField oNgay) {
		try {
			LocalDate ngay = chuanHoaNgayCa(oNgay, "Ngày trực");
			return ngay.isBefore(LocalDate.now()) ? "Ngày trực không được trước hôm nay." : "";
		} catch (IllegalArgumentException ex) {
			return ex.getMessage();
		}
	}

	private void showError(JComponent field, JLabel label, String message) {
		label.setText(message == null || message.isEmpty() ? " " : message);
		field.setBorder(message == null || message.isEmpty() ? UIManager.getBorder("TextField.border")
				: BorderFactory.createLineBorder(new Color(205, 35, 45)));
	}

	private void baoLoi(Exception ex) {
		JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
	}

	private class ShiftRenderer extends DefaultTableCellRenderer {
		@Override
		public Component getTableCellRendererComponent(JTable source, Object value, boolean selected, boolean focus,
				int row, int column) {
			JLabel cell = (JLabel) super.getTableCellRendererComponent(source, value, selected, focus, row, column);
			cell.setHorizontalAlignment(SwingConstants.LEFT);
			cell.setVerticalAlignment(SwingConstants.TOP);
			cell.setBorder(new EmptyBorder(6, 6, 6, 6));
			cell.setForeground(INK);
			cell.setFont(source.getFont());

			String shiftName = String.valueOf(source.getValueAt(row, 0)).toLowerCase(Locale.ROOT);
			if (column == 0) {
				String[] parts = String.valueOf(value).split("\\n", 2);
				String tenCa = parts[0].replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
				String gio = parts.length > 1 ? parts[1].replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
						: "";
				cell.setText("<html><b>" + tenCa + "</b><br>" + gio + "</html>");
				if (!selected)
					cell.setBackground(Color.WHITE);
			} else {
				String text = value == null ? "" : value.toString();
				if (text.isEmpty()) {
					cell.setText("");
				} else {
					String safeText = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n",
							"</b><br><b>");
					cell.setHorizontalAlignment(SwingConstants.LEFT);
					cell.setFont(source.getFont().deriveFont(Font.BOLD));
					cell.setText("<html><b>" + safeText + "</b></html>");
				}
				if (!selected) {
					if (shiftName.contains("sáng"))
						cell.setBackground(CYAN);
					else if (shiftName.contains("chiều"))
						cell.setBackground(GREEN);
					else
						cell.setBackground(PURPLE);
				}
			}
			return cell;
		}
	}
}

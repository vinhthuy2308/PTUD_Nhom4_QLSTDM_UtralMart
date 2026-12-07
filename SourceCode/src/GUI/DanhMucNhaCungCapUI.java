package GUI;

import Controller.DanhMucNhaCungCapController;
import Entity.DanhMucSanPham;
import Entity.NhaCungCap;
import Entity.Thue;

import java.awt.*;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class DanhMucNhaCungCapUI extends JPanel {
	private static final Font CHU = new Font("Arial", Font.PLAIN, 15);
	private static final Font CHU_DAM = CHU.deriveFont(Font.BOLD);
	private final DanhMucNhaCungCapController controller = new DanhMucNhaCungCapController();
	private final boolean danhMuc;
	private final Runnable sauKhiThayDoi;
	private final DefaultTableModel model;
	private final JTable bang;
	private final TableRowSorter<DefaultTableModel> sorter;
	private final JTextField timKiem = new JTextField(25);
	private final JButton sua = taoNut("Sửa", true);

	public DanhMucNhaCungCapUI(boolean danhMuc, Runnable sauKhiThayDoi) {
		this.danhMuc = danhMuc;
		this.sauKhiThayDoi = sauKhiThayDoi;
		setLayout(new BorderLayout(0, 16));
		setBorder(new EmptyBorder(18, 14, 14, 14));
		setBackground(GiaoDienChung.BACKGROUND);

		JLabel tieuDe = new JLabel(danhMuc ? "Quản lý danh mục" : "Quản lý nhà cung cấp");
		tieuDe.setFont(CHU_DAM.deriveFont(26f));
		tieuDe.setForeground(GiaoDienChung.TEXT);
		JButton them = taoNut(danhMuc ? "Thêm danh mục" : "Thêm nhà cung cấp", true);
		them.setIcon(GiaoDienChung.iconDauCong(18));
		them.setIconTextGap(8);
		JButton taiLai = taoNut("Tải lại", false);

		JPanel thaoTac = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		thaoTac.setOpaque(false);
		if (!danhMuc)
			thaoTac.add(taiLai);
		thaoTac.add(sua);
		thaoTac.add(them);
		JPanel heading = new JPanel(new BorderLayout(10, 10));
		heading.setOpaque(false);
		heading.add(tieuDe, BorderLayout.WEST);
		heading.add(thaoTac, BorderLayout.EAST);

		JLabel nhanTim = new JLabel(danhMuc ? "Tìm theo mã hoặc tên" : "Tìm theo mã, tên hoặc số điện thoại");
		nhanTim.setFont(CHU_DAM);
		timKiem.setFont(CHU);
		timKiem.setPreferredSize(new Dimension(300, 40));
		JPanel tim = new JPanel(new BorderLayout(12, 0));
		tim.setBackground(Color.WHITE);
		tim.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(GiaoDienChung.BORDER),
				new EmptyBorder(12, 14, 12, 14)));
		if (!danhMuc) {
			locTrangThai.setSelectedItem("Đang hợp tác");
			tim.add(locTrangThai, BorderLayout.EAST);
			locTrangThai.addActionListener(e -> loc());
		}
		tim.add(nhanTim, BorderLayout.WEST);
		tim.add(timKiem, BorderLayout.CENTER);
		JPanel thanhTren = new JPanel(new BorderLayout(0, 14));
		thanhTren.setOpaque(false);
		thanhTren.add(heading, BorderLayout.NORTH);
		thanhTren.add(tim, BorderLayout.CENTER);
		add(thanhTren, BorderLayout.NORTH);

		String[] cot = danhMuc ? new String[] { "Mã", "Tên danh mục", "Lợi nhuận (%)", "Mô tả", "Thuế" }
				: new String[] { "Mã NCC", "Tên nhà cung cấp", "Số điện thoại", "Địa chỉ", "Trạng thái" };
		model = new DefaultTableModel(cot, 0) {
			@Override
			public boolean isCellEditable(int row, int col) {
				return false;
			}
		};
		bang = new JTable(model) {
			@Override
			public boolean getScrollableTracksViewportWidth() {
				if (danhMuc)
					return super.getScrollableTracksViewportWidth();
				if (!(getParent() instanceof JViewport khung))
					return false;
				int rongCanThiet = 0;
				for (int cot = 0; cot < getColumnCount(); cot++) {
					rongCanThiet += getColumnModel().getColumn(cot).getPreferredWidth();
				}
				return rongCanThiet <= khung.getWidth();
			}
		};
		bang.setFont(CHU);
		bang.setRowHeight(44);
		bang.setFillsViewportHeight(true);
		bang.setShowVerticalLines(false);
		bang.setGridColor(GiaoDienChung.BORDER);
		bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		bang.setSelectionBackground(GiaoDienChung.SELECTION);
		bang.setSelectionForeground(Color.BLACK);
		bang.getTableHeader().setReorderingAllowed(false);
		DefaultTableCellRenderer header = new DefaultTableCellRenderer();
		header.setOpaque(true);
		header.setBackground(GiaoDienChung.TABLE_HEADER);
		header.setForeground(GiaoDienChung.TEXT);
		header.setFont(CHU_DAM);
		header.setBorder(new EmptyBorder(12, 10, 12, 10));
		if (!danhMuc) {
			header.setFont(CHU_DAM.deriveFont(16f));
			header.setBorder(new EmptyBorder(10, 14, 10, 14));
			bang.getTableHeader().setPreferredSize(new Dimension(0, 46));
		}
		for (int i = 0; i < bang.getColumnCount(); i++) {
			bang.getColumnModel().getColumn(i).setHeaderRenderer(header);
		}
		bang.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus,
					int row, int column) {
				Object hienThi = value instanceof Thue thue ? tenThue(thue) : value;
				super.getTableCellRendererComponent(table, hienThi, selected, focus, row, column);
				setFont(selected ? CHU_DAM : CHU);
				setForeground(selected ? Color.BLACK : GiaoDienChung.TEXT);
				setBackground(
						selected ? GiaoDienChung.SELECTION : row % 2 == 0 ? Color.WHITE : GiaoDienChung.ROW_ALTERNATE);
				setBorder(new EmptyBorder(8, 10, 8, 10));
				return this;
			}
		});
		if (danhMuc) {
			bang.getColumnModel().getColumn(0).setPreferredWidth(100);
			bang.getColumnModel().getColumn(1).setPreferredWidth(300);
		} else {
			canCotNhaCungCap();
		}
		sorter = new TableRowSorter<>(model);
		bang.setRowSorter(sorter);
		JScrollPane cuon = new JScrollPane(bang);
		cuon.setBorder(BorderFactory.createLineBorder(GiaoDienChung.BORDER));
		cuon.getViewport().setBackground(Color.WHITE);
		add(cuon, BorderLayout.CENTER);

		them.addActionListener(e -> moForm(-1));
		sua.addActionListener(e -> moForm(dongDaChon()));
		taiLai.addActionListener(e -> taiDanhSach());
		bang.getSelectionModel().addListSelectionListener(e -> capNhatNut());
		timKiem.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				loc();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				loc();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				loc();
			}
		});
		capNhatNut();
		loc();
		taiDanhSach();
	}

	private static JButton taoNut(String ten, boolean chinh) {
		JButton nut = new JButton(ten);
		nut.setFont(CHU_DAM);
		nut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		nut.setFocusPainted(false);
		if (chinh) {
			GiaoDienChung.apDungNutVang(nut);
		} else {
			nut.setUI(new javax.swing.plaf.basic.BasicButtonUI());
			nut.setBackground(GiaoDienChung.SURFACE_MUTED);
			nut.setForeground(GiaoDienChung.TEXT);
			nut.setOpaque(true);
			nut.setContentAreaFilled(true);
		}
		nut.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(chinh ? new Color(196, 151, 20) : GiaoDienChung.BORDER),
				new EmptyBorder(10, 17, 10, 17)));
		return nut;
	}

	private final JComboBox<String> locTrangThai = new JComboBox<>(
			new String[] { "Tất cả trạng thái", "Đang hợp tác", "Ngừng hợp tác" });

	private void loc() {
		String tuKhoa = timKiem.getText().trim();
		RowFilter<DefaultTableModel, Integer> maHoacTen = RowFilter.regexFilter("(?iu)" + Pattern.quote(tuKhoa), 0, 1);
		String soCanTim = tuKhoa.matches("[+0-9 ().-]+") ? tuKhoa.replaceAll("[^0-9]", "") : "";
		sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
			@Override
			public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> dong) {
				if (!danhMuc && locTrangThai.getSelectedIndex() > 0
						&& !dong.getStringValue(4).equals(locTrangThai.getSelectedItem()))
					return false;
				if (tuKhoa.isEmpty() || maHoacTen.include(dong))
					return true;
				return !danhMuc && !soCanTim.isEmpty()
						&& dong.getStringValue(2).replaceAll("[^0-9]", "").contains(soCanTim);
			}
		});
		capNhatNut();
	}

	private void canCotNhaCungCap() {
		int[] rongToiThieu = { 105, 170, 135, 170, 145 };
		FontMetrics chuTieuDe = bang.getFontMetrics(CHU_DAM.deriveFont(16f));
		FontMetrics chuDong = bang.getFontMetrics(CHU_DAM);
		for (int cot = 0; cot < model.getColumnCount(); cot++) {
			int rong = Math.max(rongToiThieu[cot], chuTieuDe.stringWidth(model.getColumnName(cot)) + 36);
			for (int dong = 0; dong < model.getRowCount(); dong++) {
				Object noiDung = model.getValueAt(dong, cot);
				if (noiDung != null) {
					rong = Math.max(rong, chuDong.stringWidth(noiDung.toString()) + 26);
				}
			}
			bang.getColumnModel().getColumn(cot).setPreferredWidth(rong);
		}
		bang.revalidate();
	}

	void taiDanhSach() {
		try {
			if (danhMuc) {
				var danhSach = controller.layDanhMuc();
				model.setRowCount(0);
				for (DanhMucSanPham dm : danhSach) {
					model.addRow(new Object[] { dm.getMaDM(), dm.getTenDM(), dm.getTyLeLoiNhuan(), dm.getMoTa(),
							dm.getThue() });
				}
			} else {
				var danhSach = controller.layNhaCungCap();
				model.setRowCount(0);
				for (NhaCungCap ncc : danhSach) {
					model.addRow(new Object[] { ncc.getMaNCC(), ncc.getTenNCC(), ncc.getSoDienThoai(), ncc.getDiaChi(),
							ncc.isDangHopTac() ? "Đang hợp tác" : "Ngừng hợp tác" });
				}
				canCotNhaCungCap();
			}
			capNhatNut();
		} catch (Exception ex) {
			hienLoi(ex);
		}
	}

	private int dongDaChon() {
		int dong = bang.getSelectedRow();
		return dong < 0 ? -1 : bang.convertRowIndexToModel(dong);
	}

	private void capNhatNut() {
		boolean daChon = dongDaChon() >= 0;
		sua.setEnabled(daChon);
	}

	private void themTruong(JPanel form, String nhan, JComponent oNhap) {
		GridBagConstraints label = new GridBagConstraints();
		label.gridx = 0;
		label.gridy = form.getComponentCount() / 2;
		label.anchor = GridBagConstraints.LINE_START;
		label.insets = new Insets(6, 0, 6, 16);
		JLabel ten = new JLabel(nhan);
		ten.setFont(CHU_DAM);
		form.add(ten, label);

		GridBagConstraints field = new GridBagConstraints();
		field.gridx = 1;
		field.gridy = label.gridy;
		field.weightx = 1;
		field.fill = GridBagConstraints.HORIZONTAL;
		field.insets = new Insets(6, 0, 6, 0);
		oNhap.setFont(CHU);
		oNhap.setPreferredSize(new Dimension(320, 38));
		form.add(oNhap, field);
	}

	private void moForm(int dong) {
		boolean dangSua = dong >= 0;
		String maHienThi = giaTri(dong, 0);
		if (!dangSua) {
			try {
				maHienThi = danhMuc ? controller.taoMaDanhMuc() : controller.taoMaNhaCungCap();
			} catch (Exception ex) {
				hienLoi(ex);
				return;
			}
		}
		JTextField ma = new JTextField(maHienThi, 26);
		JTextField ten = new JTextField(giaTri(dong, 1), 26);
		JTextField cot3 = new JTextField(giaTri(dong, 2), 26);
		JTextField cot4 = new JTextField(giaTri(dong, 3), 26);
		ma.setEditable(false);
		if (!ma.isEditable()) {
			ma.setBackground(GiaoDienChung.SURFACE_MUTED);
			ma.setToolTipText(!dangSua ? "Mã xem trước; hệ thống cấp mã chính thức khi lưu." : "Mã đã lưu");
		}

		JPanel form = new JPanel(new GridBagLayout());
		form.setBackground(Color.WHITE);
		form.setBorder(new EmptyBorder(8, 20, 8, 20));
		themTruong(form, danhMuc ? "Mã danh mục" : "Mã nhà cung cấp", ma);
		themTruong(form, "Tên *", ten);
		themTruong(form, danhMuc ? "Tỷ lệ lợi nhuận (%) *" : "Số điện thoại", cot3);
		themTruong(form, danhMuc ? "Mô tả" : "Địa chỉ", cot4);
		JComboBox<String> trangThai = new JComboBox<>(new String[] { "Đang hợp tác", "Ngừng hợp tác" });
		if (!danhMuc) {
			if (dangSua)
				trangThai.setSelectedItem(giaTri(dong, 4));
			trangThai.setEnabled(dangSua);
			themTruong(form, "Trạng thái", trangThai);
		}
		JComboBox<Thue> thue = new JComboBox<>();
		if (danhMuc) {
			try {
				for (Thue muc : controller.layMucThue())
					thue.addItem(muc);
			} catch (Exception ex) {
				hienLoi(ex);
				return;
			}
			thue.setSelectedIndex(-1);
			if (dangSua && model.getValueAt(dong, 4) instanceof Thue mucHienTai) {
				for (int i = 0; i < thue.getItemCount(); i++) {
					if (mucHienTai.getMaThue().equals(thue.getItemAt(i).getMaThue())) {
						thue.setSelectedIndex(i);
						break;
					}
				}
			}
			DefaultListCellRenderer renderer = new DefaultListCellRenderer();
			thue.setRenderer((list, value, index, selected, focus) -> renderer.getListCellRendererComponent(list,
					value == null ? "Chọn mức thuế" : tenThue(value), index, selected, focus));
			themTruong(form, "Mức thuế *", thue);
		}

		String tieuDe = (dangSua ? "Sửa " : "Thêm ") + (danhMuc ? "danh mục" : "nhà cung cấp");
		JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), tieuDe,
				Dialog.ModalityType.APPLICATION_MODAL);
		dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
		JPanel content = new JPanel(new BorderLayout(0, 12));
		content.setBackground(Color.WHITE);
		content.setBorder(new EmptyBorder(18, 0, 10, 0));
		JLabel heading = new JLabel(tieuDe);
		heading.setFont(CHU_DAM.deriveFont(22f));
		heading.setBorder(new EmptyBorder(0, 20, 0, 20));
		content.add(heading, BorderLayout.NORTH);
		content.add(form, BorderLayout.CENTER);
		JButton luu = taoNut(dangSua ? "Lưu thay đổi" : "Lưu", true);
		JButton huy = taoNut("Hủy", false);
		JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
		footer.setBackground(Color.WHITE);
		footer.add(huy);
		footer.add(luu);
		content.add(footer, BorderLayout.SOUTH);
		huy.addActionListener(e -> dialog.dispose());
		luu.addActionListener(e -> {
			try {
				String maDaLuu = ma.getText();
				if (danhMuc) {
					maDaLuu = controller.luuDanhMuc(dangSua, ma.getText(), ten.getText(), cot3.getText(),
							cot4.getText(), (Thue) thue.getSelectedItem());
				} else {
					NhaCungCap daLuu = controller.luuNhaCungCap(dangSua, ma.getText(), ten.getText(), cot3.getText(),
							cot4.getText(), trangThai.getSelectedIndex() == 0);
					maDaLuu = daLuu.getMaNCC();
				}
				dialog.dispose();
				sauKhiLuu();
				if (!dangSua) {
					JOptionPane.showMessageDialog(this,
							(danhMuc ? "Đã thêm danh mục " : "Đã thêm nhà cung cấp ") + maDaLuu);
				}
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Không lưu được", JOptionPane.ERROR_MESSAGE);
			}
		});
		dialog.setContentPane(content);
		dialog.getRootPane().setDefaultButton(luu);
		dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(), KeyStroke.getKeyStroke("ESCAPE"),
				JComponent.WHEN_IN_FOCUSED_WINDOW);
		dialog.pack();
		dialog.setMinimumSize(new Dimension(590, dialog.getHeight()));
		dialog.setLocationRelativeTo(this);
		dialog.setVisible(true);
	}

	private void sauKhiLuu() {
		sauKhiThayDoi.run();
		taiDanhSach();
	}

	private String giaTri(int dong, int cot) {
		Object value = dong < 0 ? null : model.getValueAt(dong, cot);
		return value == null ? "" : value.toString();
	}

	private static String tenThue(Thue thue) {
		return thue.getTenThue() + (thue.getPhanTram() == null ? ""
				: " (" + thue.getPhanTram().stripTrailingZeros().toPlainString() + "%)");
	}

	private void hienLoi(Exception ex) {
		JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thực hiện được", JOptionPane.ERROR_MESSAGE);
	}
}

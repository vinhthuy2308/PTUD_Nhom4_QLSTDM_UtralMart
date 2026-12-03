package GUI;

import Controller.CaLamController;
import Controller.NhanVienController;
import Entity.CaLam;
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
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"Mã NV", "Họ tên", "Vai trò", "T2", "T3", "T4", "T5", "T6", "T7"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private boolean searchPromptActive = true;
    private List<NhanVien> employees = new ArrayList<>();
    private List<MauCaLam> shifts = new ArrayList<>();
    private LocalDate weekStart = LocalDate.now().with(DayOfWeek.MONDAY);
    private final DateTimeFormatter dayFormat = DateTimeFormatter.ofPattern("dd/MM");

    public CaLamPanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(new Color(247, 248, 250));
        setBorder(new EmptyBorder(8, 8, 8, 8));
        add(taoHeader(), BorderLayout.NORTH);
        styleTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 229, 234)));
        add(scroll, BorderLayout.CENTER);
        add(taoLegend(), BorderLayout.SOUTH);
        search.setText(SEARCH_PROMPT);
        search.setForeground(new Color(125, 130, 138));
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent event) { taiLich(); }
            @Override public void removeUpdate(DocumentEvent event) { taiLich(); }
            @Override public void changedUpdate(DocumentEvent event) { taiLich(); }
        });
        for (JCheckBox filter : new JCheckBox[]{roleManager, roleSales, roleCare, statusWorking, statusResigned}) {
            filter.setForeground(INK);
            filter.setOpaque(false);
            filter.addActionListener(event -> taiLich());
        }
        search.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent event) {
                if (searchPromptActive) {
                    search.setText("");
                    search.setForeground(INK);
                    searchPromptActive = false;
                }
            }
            @Override public void focusLost(java.awt.event.FocusEvent event) {
                if (search.getText().trim().isEmpty()) {
                    searchPromptActive = true;
                    search.setText(SEARCH_PROMPT);
                    search.setForeground(new Color(125, 130, 138));
                }
            }
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                if (event.getClickCount() == 2) moTuyChonPhanCa(event);
            }
        });
        napDuLieu();
    }

    private JPanel taoHeader() {
        JPanel root = new JPanel();
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setOpaque(false);
        search.setToolTipText(SEARCH_PROMPT);
        JPanel searchRow = ThanhTimKiem.tao(search, SEARCH_PROMPT, this::taiLich);
        addHeaderRow(root, searchRow, 0);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Phân công ca làm");
        title.setFont(new Font("Arial", Font.BOLD, 21));
        title.setForeground(INK);
        heading.add(title, BorderLayout.WEST);
        JLabel subtitle = new JLabel("Lịch tuần · Thứ Hai đến Thứ Bảy");
        subtitle.setForeground(new Color(95, 102, 112));
        heading.add(subtitle, BorderLayout.EAST);
        addHeaderRow(root, heading, 12);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);
        filters.add(taoNhomLoc("Vai trò", roleManager, roleSales, roleCare));
        filters.add(taoNhomLoc("Trạng thái", statusWorking, statusResigned));

        JPanel week = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        week.setOpaque(false);
        JButton prev = new JButton("‹");
        JButton next = new JButton("›");
        JButton today = new JButton("Tuần này");
        JButton assign = new JButton("＋ Phân ca");
        assign.setForeground(Color.WHITE);
        assign.setBackground(new Color(105, 200, 35));
        assign.setOpaque(true);
        assign.setBorderPainted(false);
        assign.setFocusPainted(false);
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
        addHeaderRow(root, filters, 7);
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
        group.setBorder(border);
        for (JCheckBox check : checks) group.add(check);
        return group;
    }

    private void addHeaderRow(JPanel parent, JComponent row, int topGap) {
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        if (topGap > 0) parent.add(Box.createVerticalStrut(topGap));
        parent.add(row);
    }

    private JPanel taoLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        legend.setOpaque(false);
        legend.add(new JLabel("Chú thích"));
        legend.add(chip("Ca sáng", CYAN));
        legend.add(chip("Ca chiều", GREEN));
        legend.add(chip("Nghỉ / chưa phân ca", new Color(238, 240, 243)));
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
        table.setRowHeight(45);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(235, 238, 241));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(CYAN);
        table.getTableHeader().setForeground(INK);
        table.setDefaultRenderer(Object.class, new ShiftRenderer());
    }

    private void napDuLieu() {
        try { employees = nhanVienController.getAll(); shifts = controller.getMauCa(); taiLich(); }
        catch (Exception ex) { baoLoi(ex); }
    }

    private void chuyenTuan(int amount) {
        try {
            weekStart = DatePickerDialog.docNgay(weekDate.getText())
                    .with(DayOfWeek.MONDAY)
                    .plusWeeks(amount);
        } catch (Exception ex) {
            weekStart = weekStart.plusWeeks(amount);
        }
        weekDate.setText(DatePickerDialog.dinhDang(weekStart)); taiLich();
    }

    private void doiNgay() {
        try {
            weekStart = DatePickerDialog.docNgay(weekDate.getText()).with(DayOfWeek.MONDAY);
            weekDate.setText(DatePickerDialog.dinhDang(weekStart));
            taiLich();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ngày phải theo dạng dd/MM/yyyy.",
                    "Ngày không hợp lệ", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void taiLich() {
        try {
            weekStart = DatePickerDialog.docNgay(weekDate.getText()).with(DayOfWeek.MONDAY);
            model.setRowCount(0);
            String[] headers = {"Mã NV", "Họ tên", "Vai trò", "T2 " + weekStart.format(dayFormat), "T3 " + weekStart.plusDays(1).format(dayFormat),
                    "T4 " + weekStart.plusDays(2).format(dayFormat), "T5 " + weekStart.plusDays(3).format(dayFormat),
                    "T6 " + weekStart.plusDays(4).format(dayFormat), "T7 " + weekStart.plusDays(5).format(dayFormat)};
            for (int i=0; i<headers.length; i++) table.getColumnModel().getColumn(i).setHeaderValue(headers[i]);
            Map<String, Map<LocalDate, List<String>>> assignments = new HashMap<>();
            for (int dayIndex = 0; dayIndex < 6; dayIndex++) {
                LocalDate day = weekStart.plusDays(dayIndex);
                for (PhanCongCaTruc assignment : controller.getTheoNgay(day)) {
                    String shiftName = tenCaHienThi(assignment.getCaLam());
                    assignments.computeIfAbsent(assignment.getNhanVien().getMaNV(), key -> new HashMap<>())
                            .computeIfAbsent(day, key -> new ArrayList<>())
                            .add(shiftName);
                }
            }
            String query = searchPromptActive ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
            for (NhanVien employee : employees) {
                if (!phuHop(employee)) continue;
                boolean matchesSearch = query.isEmpty()
                        || employee.getMaNV().toLowerCase(Locale.ROOT).contains(query)
                        || employee.getHoTen().toLowerCase(Locale.ROOT).contains(query);
                if (!matchesSearch) continue;

                Object[] row = new Object[9];
                row[0] = employee.getMaNV();
                row[1] = employee.getHoTen();
                row[2] = vaiTro(employee);
                for (int dayIndex = 0; dayIndex < 6; dayIndex++) {
                    LocalDate day = weekStart.plusDays(dayIndex);
                    List<String> labels = assignments.getOrDefault(employee.getMaNV(), Collections.emptyMap())
                            .getOrDefault(day, Collections.emptyList());
                    row[dayIndex + 3] = labels.isEmpty()
                            ? "Nghỉ / chưa phân ca"
                            : String.join(", ", labels);
                }
                model.addRow(row);
            }
            table.getTableHeader().repaint();
        } catch (Exception ex) { baoLoi(ex); }
    }

    private void moTuyChonPhanCa(java.awt.event.MouseEvent event) {
        int row = table.rowAtPoint(event.getPoint());
        int column = table.columnAtPoint(event.getPoint());
        if (row < 0 || column < 3) return;

        String maNV = String.valueOf(model.getValueAt(row, 0));
        LocalDate ngay = weekStart.plusDays(column - 3);
        try {
            List<PhanCongCaTruc> selectedAssignments = new ArrayList<>();
            for (PhanCongCaTruc assignment : controller.getTheoNgay(ngay)) {
                if (assignment.getNhanVien().getMaNV().equals(maNV)) {
                    selectedAssignments.add(assignment);
                }
            }
            if (selectedAssignments.isEmpty()) return;

            PhanCongCaTruc selected = selectedAssignments.get(0);
            if (selectedAssignments.size() > 1) {
                Object[] choices = selectedAssignments.stream()
                        .map(item -> item.getCaLam().getTenCa())
                        .toArray();
                Object choice = JOptionPane.showInputDialog(this,
                        "Chọn ca cần chỉnh sửa:", "Nhiều ca trong ngày",
                        JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
                if (choice == null) return;
                for (PhanCongCaTruc item : selectedAssignments) {
                    if (item.getCaLam().getTenCa().equals(choice)) {
                        selected = item;
                        break;
                    }
                }
            }

            Object[] actions = {"Sửa phân ca", "Xóa phân ca", "Đóng"};
            int action = JOptionPane.showOptionDialog(this,
                    "Nhân viên: " + selected.getNhanVien().getHoTen()
                            + "\nCa: " + selected.getCaLam().getTenCa()
                            + "\nNgày: " + selected.getNgayTruc(),
                    "Thông tin phân ca", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, actions, actions[0]);
            if (action == 0) hienFormSuaPhanCa(selected);
            else if (action == 1) xoaPhanCa(selected);
        } catch (Exception ex) {
            baoLoi(ex);
        }
    }

    private void hienFormSuaPhanCa(PhanCongCaTruc assignment) {
        try {
            employees = nhanVienController.getAll();
            shifts = controller.getMauCa();
            JComboBox<NhanVien> employee = new JComboBox<>();
            for (NhanVien item : employees) {
                if (item.isDangLam()) employee.addItem(item);
            }
            JComboBox<MauCaLam> shift = new JComboBox<>();
            for (MauCaLam item : shifts) shift.addItem(item);
            selectEmployee(employee, assignment.getNhanVien().getMaNV());
            selectShift(shift, assignment.getCaLam().getMaLoaiCa());

            JTextField date = new JTextField(DatePickerDialog.dinhDang(assignment.getNgayTruc()), 10);
            JLabel dateError = errorLabel();
            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Nhân viên"));
            form.add(comboHelp(employee, "Chỉ nhân viên đang làm được chọn."));
            form.add(new JLabel("Ca làm"));
            form.add(comboHelp(shift, "Chọn ca đã tạo."));
            form.add(new JLabel("Ngày trực"));
            form.add(validatedInput(date, "Định dạng dd/MM/yyyy.", dateError,
                    () -> validateDate(date.getText())));

            boolean confirmed = showValidatedDialog("Sửa phân ca", form, () -> {
                String message = validateDate(date.getText());
                showError(date, dateError, message);
                return message.isEmpty();
            });
            if (!confirmed) return;

            NhanVien selectedEmployee = (NhanVien) employee.getSelectedItem();
            MauCaLam selectedShift = (MauCaLam) shift.getSelectedItem();
            if (selectedEmployee == null || selectedShift == null) {
                throw new IllegalArgumentException("Chọn nhân viên và ca làm.");
            }
            controller.capNhatPhanCa(assignment.getMaPhanCong(),
                    selectedEmployee.getMaNV(), selectedShift.getMaLoaiCa(),
                    DatePickerDialog.docNgay(date.getText()));
            taiLich();
        } catch (Exception ex) {
            baoLoi(ex);
        }
    }

    private void selectEmployee(JComboBox<NhanVien> combo, String maNV) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getMaNV().equals(maNV)) {
                combo.setSelectedIndex(i);
                return;
            }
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
                "Xóa phân ca của " + assignment.getNhanVien().getHoTen()
                        + " ngày " + assignment.getNgayTruc() + "?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            controller.xoaPhanCa(assignment.getMaPhanCong());
            taiLich();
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
        VaiTro roleValue = nv.getTaiKhoan() == null
                ? VaiTro.NHAN_VIEN
                : nv.getTaiKhoan().getVaiTro();
        if (roleValue == VaiTro.QUAN_LY) return "Quản lý";
        if (roleValue == VaiTro.CSKH) return "Chăm sóc";
        return "Bán hàng";
    }

    private String tenCaHienThi(CaLam ca) {
        String name = ca.getTenCa() == null ? "Ca" : ca.getTenCa();
        String normalizedName = name.toLowerCase(Locale.ROOT);
        if (normalizedName.contains("sáng") || ca.getGioBatDau().isBefore(LocalTime.NOON)) {
            return "Sáng";
        }
        if (normalizedName.contains("chiều")) return "Chiều";
        return name;
    }

    private void hienFormPhanCa() {
        try {
            if (employees.isEmpty()) employees = nhanVienController.getAll();
            if (shifts.isEmpty()) shifts = controller.getMauCa();
            if (shifts.isEmpty()) {
                throw new IllegalStateException("Chưa có mẫu ca làm A, B, C trong cơ sở dữ liệu.");
            }

            JComboBox<NhanVien> employee = new JComboBox<>();
            for (NhanVien item : employees) {
                if (item.isDangLam()) employee.addItem(item);
            }
            JComboBox<MauCaLam> shift = new JComboBox<>();
            for (MauCaLam item : shifts) shift.addItem(item);
            JTextField date = new JTextField(DatePickerDialog.dinhDang(weekStart), 10);
            JLabel dateError = errorLabel();

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Nhân viên"));
            form.add(comboHelp(employee, "Chỉ nhân viên đang làm được chọn."));
            form.add(new JLabel("Ca làm"));
            form.add(comboHelp(shift, "Chọn ca đã được tạo."));
            form.add(new JLabel("Ngày trực"));
            form.add(validatedInput(date, "Định dạng dd/MM/yyyy.", dateError,
                    () -> validateDate(date.getText())));

            boolean confirmed = showValidatedDialog("Phân công ca", form, () -> {
                String dateMessage = validateDate(date.getText());
                showError(date, dateError, dateMessage);
                return dateMessage.isEmpty();
            });
            if (!confirmed) return;

            NhanVien selectedEmployee = (NhanVien) employee.getSelectedItem();
            MauCaLam selectedShift = (MauCaLam) shift.getSelectedItem();
            if (selectedEmployee == null || selectedShift == null) {
                throw new IllegalArgumentException("Chọn nhân viên và ca làm.");
            }
            controller.phanCong(selectedEmployee.getMaNV(), selectedShift.getMaLoaiCa(),
                    DatePickerDialog.docNgay(date.getText()));
            taiLich();
        } catch (Exception ex) {
            baoLoi(ex);
        }
    }

    /** Giữ form mở khi dữ liệu sai để người dùng thấy lỗi ngay dưới ô nhập. */
    private boolean showValidatedDialog(String title, JPanel form, BooleanSupplier validator) {
        JDialog dialog = new JDialog(
                SwingUtilities.getWindowAncestor(this), title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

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

        boolean[] confirmed = {false};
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

    private JPanel validatedInput(JTextField field, String hint, JLabel error, Supplier<String> validator) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);
        JComponent input = hint.contains("dd/MM/yyyy")
                ? DatePickerDialog.taoONgay(this, field, field == weekDate ? this::doiNgay : () -> { })
                : field;
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.add(input);
        group.add(noteLabel(hint));
        group.add(error);
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void update() { showError(field, error, validator.get()); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
        });
        return group;
    }

    private JLabel noteLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 10));
        label.setForeground(new Color(105, 110, 118));
        return label;
    }

    private JLabel errorLabel() {
        JLabel label = new JLabel(" ");
        label.setFont(new Font("Arial", Font.BOLD, 10));
        label.setForeground(new Color(205, 35, 45));
        return label;
    }

    private String validateDate(String value) {
        try {
            DatePickerDialog.docNgay(value);
            return "";
        } catch (Exception ex) {
            return "Nhập ngày theo dạng dd/MM/yyyy.";
        }
    }

    private void showError(JComponent field, JLabel label, String message) {
        label.setText(message == null || message.isEmpty() ? " " : message);
        field.setBorder(message == null || message.isEmpty()
                ? UIManager.getBorder("TextField.border")
                : BorderFactory.createLineBorder(new Color(205, 35, 45)));
    }
    private void baoLoi(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private class ShiftRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable source, Object value, boolean selected, boolean focus, int row, int column) {
            JLabel cell = (JLabel) super.getTableCellRendererComponent(
                    source, value, selected, focus, row, column);
            cell.setHorizontalAlignment(column >= 3 ? SwingConstants.CENTER : SwingConstants.LEFT);
            cell.setBorder(new EmptyBorder(3, 6, 3, 6));
            cell.setForeground(INK);

            if (!selected && column >= 3) {
                String shiftName = value == null ? "" : value.toString();
                if (shiftName.contains("Sáng")) cell.setBackground(CYAN);
                else if (shiftName.contains("Chiều")) cell.setBackground(GREEN);
                else cell.setBackground(new Color(242, 244, 247));
            } else if (!selected) {
                cell.setBackground(row % 2 == 0 ? Color.WHITE : new Color(246, 247, 249));
            }
            return cell;
        }
    }
}

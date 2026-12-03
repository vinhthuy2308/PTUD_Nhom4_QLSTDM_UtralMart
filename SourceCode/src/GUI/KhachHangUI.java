package GUI;

import Controller.KhachHangController;
import Entity.HANGTHE;
import Entity.KhachHang;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.*;
import javax.swing.table.*;

/** JPanel gắn vào vùng nội dung của UI hiện có; không tạo lại sidebar. */
public class KhachHangUI extends JPanel {
    private static final Color BG = GiaoDienChung.BACKGROUND;
    private static final Color INK = GiaoDienChung.TEXT;
    private static final Color MUTED = GiaoDienChung.MUTED;
    private static final Color GREEN = GiaoDienChung.PRIMARY;
    private static final Color BLUE = GiaoDienChung.TABLE_HEADER;
    private static final Color LINE = GiaoDienChung.BORDER;

    private final KhachHangController controller;
    private final JTextField search = input(25);
    private final JCheckBox[] ranks = { check("Đồng"), check("Bạc"), check("Vàng"), check("Kim cương") };
    private final JCheckBox[] ranges = { check("0–100 điểm"), check("101–300 điểm"), check("Trên 300 điểm") };
    private final HANGTHE[] rankValues = { HANGTHE.DONG, HANGTHE.BAC, HANGTHE.VANG, HANGTHE.KIMCUONG };
    private final Set<HANGTHE> appliedRanks = EnumSet.noneOf(HANGTHE.class);
    private final Set<Integer> appliedRanges = new HashSet<>();
    private final JLabel filterStatus = label("Đang áp dụng: 0 điều kiện lọc", 13, false);
    private final JLabel resultStatus = label("Đang tải khách hàng…", 13, false);
    private final JButton apply = button("Áp dụng", true), clear = button("Xóa lọc", false);
    private final JButton add = button("+  Thêm khách hàng", true), reload = button("Tải lại", false);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Mã KH", "Họ tên", "Địa chỉ", "Hạng thẻ", "Điểm", "Số điện thoại", "Thao tác"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return col == 6; }
        @Override public Class<?> getColumnClass(int col) { return col == 4 ? Integer.class : Object.class; }
    };
    private final JTable table = new JTable(model);
    private List<KhachHang> all = new ArrayList<>(), visible = new ArrayList<>();
    private boolean busy;

    public KhachHangUI() { this(new KhachHangController()); }

    // Cho phép truyền Controller giả để xem trước/kiểm tra mà không cần SQL.
    public KhachHangUI(KhachHangController controller) {
        this.controller = Objects.requireNonNull(controller);
        setLayout(new BorderLayout(0, 22)); setBackground(BG);
        setBorder(new EmptyBorder(12, 10, 12, 10));
        add(buildTop(), BorderLayout.NORTH);
        add(buildList(), BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });
        apply.addActionListener(e -> applyFilters());
        clear.addActionListener(e -> clearFilters());
        reload.addActionListener(e -> taiDanhSach());
        add.addActionListener(e -> openForm(null));
        taiDanhSach();
    }

    private JPanel buildTop() {
        JPanel p = transparent(new BorderLayout(0, 20));
        JPanel searchRow = transparent(new BorderLayout(12, 0));
        searchRow.add(label("Tìm khách hàng", 14, true), BorderLayout.WEST);
        searchRow.add(search, BorderLayout.CENTER); searchRow.add(reload, BorderLayout.EAST);
        search.setToolTipText("Tìm theo mã, tên hoặc SĐT; hỗ trợ tên không dấu");
        search.getAccessibleContext().setAccessibleName("Tìm theo mã, tên hoặc số điện thoại");
        p.add(searchRow, BorderLayout.NORTH);

        JPanel filters = transparent(new BorderLayout(0, 12));
        filters.add(label("Bộ lọc", 21, true), BorderLayout.NORTH);
        JPanel groups = transparent(new GridLayout(1, 3, 22, 0));
        groups.add(checkGroup("Hạng thẻ", ranks));
        groups.add(checkGroup("Điểm tích lũy", ranges));
        JPanel hint = transparent(new BorderLayout(0, 8));
        hint.add(label("Thông tin thành viên", 13, true), BorderLayout.NORTH);
        JTextArea note = new JTextArea("Điểm được cộng khi thanh toán.\nHạng thẻ tự cập nhật theo điểm.\n\nChọn nhiều mục để mở rộng kết quả.");
        note.setEditable(false); note.setFocusable(false); note.setOpaque(false);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 13)); note.setForeground(MUTED);
        note.setLineWrap(true); note.setWrapStyleWord(true); hint.add(note, BorderLayout.CENTER);
        groups.add(hint); filters.add(groups, BorderLayout.CENTER);
        JPanel footer = transparent(new BorderLayout(12, 0)); filterStatus.setForeground(MUTED);
        footer.add(filterStatus, BorderLayout.CENTER);
        JPanel actions = transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0)); actions.add(clear); actions.add(apply);
        footer.add(actions, BorderLayout.EAST); filters.add(footer, BorderLayout.SOUTH);
        p.add(filters, BorderLayout.CENTER); return p;
    }

    private JPanel buildList() {
        JPanel p = transparent(new BorderLayout(0, 16));
        JPanel heading = transparent(new BorderLayout(12, 0));
        heading.add(label("Quản lý khách hàng", 27, true), BorderLayout.CENTER);
        heading.add(add, BorderLayout.EAST); p.add(heading, BorderLayout.NORTH);

        table.setFont(new Font("Segoe UI", Font.PLAIN, 13)); table.setRowHeight(56);
        table.setAutoCreateRowSorter(true); table.setFillsViewportHeight(true);
        table.setShowGrid(false); table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(GiaoDienChung.SELECTION); table.setSelectionForeground(INK);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 48));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBackground(BLUE); setForeground(INK); setFont(new Font("Segoe UI", Font.BOLD, 13));
                setBorder(new EmptyBorder(0, 10, 0, 10)); return this;
            }
        });
        DefaultTableCellRenderer rows = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(s ? t.getSelectionBackground() : r % 2 == 0 ? Color.WHITE : GiaoDienChung.ROW_ALTERNATE);
                setForeground(INK); setHorizontalAlignment(c == 4 ? RIGHT : LEFT); return this;
            }
        };
        table.setDefaultRenderer(Object.class, rows); table.setDefaultRenderer(Integer.class, rows);
        int[] widths = {125, 180, 230, 105, 65, 135, 90};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getColumnModel().getColumn(6).setCellRenderer(new DetailRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new DetailEditor());
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (!busy && e.getClickCount() == 2 && row >= 0) showRow(row);
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(LINE)); scroll.getViewport().setBackground(Color.WHITE);
        p.add(scroll, BorderLayout.CENTER); resultStatus.setForeground(MUTED); p.add(resultStatus, BorderLayout.SOUTH);
        return p;
    }

    public void taiDanhSach() {
        if (busy) return;
        resultStatus.setText("Đang tải khách hàng…");
        runTask(this, controller::layDanhSach, list -> { all = list; filter(); }, () -> {});
    }

    private void applyFilters() {
        appliedRanks.clear(); appliedRanges.clear();
        for (int i = 0; i < ranks.length; i++) if (ranks[i].isSelected()) appliedRanks.add(rankValues[i]);
        for (int i = 0; i < ranges.length; i++) if (ranges[i].isSelected()) appliedRanges.add(i);
        filter();
    }

    private void clearFilters() {
        for (JCheckBox c : ranks) c.setSelected(false);
        for (JCheckBox c : ranges) c.setSelected(false);
        appliedRanks.clear(); appliedRanges.clear(); search.setText(""); filter();
    }

    private void filter() {
        String q = normalize(search.getText());
        if (table.isEditing()) table.getCellEditor().cancelCellEditing();
        visible = new ArrayList<>(); model.setRowCount(0);
        for (KhachHang kh : all) {
            String text = normalize(kh.getMaKH() + " " + kh.getHoTen() + " " + kh.getSoDienThoai());
            if (!text.contains(q)) continue;
            if (!appliedRanks.isEmpty() && !appliedRanks.contains(kh.getHangThe())) continue;
            int diem = kh.getDiemTichLuy(), range = diem <= 100 ? 0 : diem <= 300 ? 1 : 2;
            if (!appliedRanges.isEmpty() && !appliedRanges.contains(range)) continue;
            visible.add(kh);
            model.addRow(new Object[]{kh.getMaKH(), kh.getHoTen(), kh.getDiaChi(), rankName(kh.getHangThe()),
                    kh.getDiemTichLuy(), kh.getSoDienThoai(), "Chi tiết"});
        }
        filterStatus.setText("Đang áp dụng: " + (appliedRanks.size() + appliedRanges.size()) + " điều kiện lọc");
        resultStatus.setText("Hiển thị " + visible.size() + " / " + all.size() + " khách hàng"
                + (visible.isEmpty() ? " · Không có kết quả phù hợp" : " · Chọn Chi tiết để xem hoặc cập nhật"));
    }

    private void showRow(int viewRow) {
        if (busy) return;
        int row = table.convertRowIndexToModel(viewRow);
        if (row >= 0 && row < visible.size()) openForm(visible.get(row));
    }

    private void openForm(KhachHang old) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                old == null ? "Thêm khách hàng" : "Chi tiết khách hàng", Dialog.ModalityType.APPLICATION_MODAL);
        JPanel content = new JPanel(new BorderLayout(0, 18)); content.setBackground(Color.WHITE);
        content.setBorder(new EmptyBorder(24, 24, 24, 24));
        content.add(label(old == null ? "Khách hàng mới" : "Thông tin khách hàng", 24, true), BorderLayout.NORTH);
        JPanel form = transparent(new GridLayout(0, 2, 15, 13));
        JTextField id = input(22), name = input(22), phone = input(22), address = input(22);
        id.setEditable(false);
        id.setText("");
        id.setToolTipText("Mã lấy từ dữ liệu sau khi nhập SĐT; ví dụ KH33440006");
        if (old != null) {
            id.setText(old.getMaKH()); id.setEditable(false); name.setText(old.getHoTen());
            phone.setText(old.getSoDienThoai()); address.setText(old.getDiaChi());
        }
        addField(form, "Mã khách hàng", id); addField(form, "Họ và tên *", name);
        addField(form, "Số điện thoại *", phone); addField(form, "Địa chỉ *", address);
        addField(form, "Điểm tích lũy", label(old == null ? "0" : String.valueOf(old.getDiemTichLuy()), 14, true));
        addField(form, "Hạng thẻ", label(old == null ? "Đồng" : rankName(old.getHangThe()), 14, true));
        content.add(form, BorderLayout.CENTER);
        JPanel footer = transparent(new BorderLayout(0, 12));
        JLabel note = label(old == null
                ? "Nhập số điện thoại để lấy mã khách hàng từ dữ liệu."
                : "Mã giữ nguyên; điểm và hạng được cập nhật khi thanh toán.", 12, false);
        note.setForeground(MUTED); footer.add(note, BorderLayout.NORTH);
        JPanel actions = transparent(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton cancel = button("Đóng", false), save = button(old == null ? "Lưu khách hàng" : "Lưu thay đổi", true);
        cancel.addActionListener(e -> dialog.dispose()); actions.add(cancel); actions.add(save); footer.add(actions, BorderLayout.SOUTH);
        if (old == null) ganTaoMaKhachHang(dialog, id, phone, save, note);
        save.addActionListener(e -> {
            String ma = id.getText(), ten = name.getText(), sdt = phone.getText(), dc = address.getText();
            id.setEnabled(false); name.setEnabled(false); phone.setEnabled(false); address.setEnabled(false);
            save.setEnabled(false); cancel.setEnabled(false); dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
            runTask(dialog, () -> {
                if (old == null) return controller.themKhachHang(ten, sdt, dc).getMaKH();
                if (!controller.capNhatKhachHang(ma, ten, sdt, dc))
                    throw new IllegalArgumentException("Khách hàng không còn tồn tại. Hãy tải lại danh sách.");
                return ma;
            }, maDaLuu -> {
                id.setText(maDaLuu);
                dialog.dispose(); search.setText("");
                for (JCheckBox c : ranks) c.setSelected(false);
                for (JCheckBox c : ranges) c.setSelected(false);
                appliedRanks.clear(); appliedRanges.clear(); taiDanhSach();
                JOptionPane.showMessageDialog(this, "Đã lưu khách hàng " + maDaLuu + ".");
            }, () -> {
                id.setEnabled(true); name.setEnabled(true); phone.setEnabled(true); address.setEnabled(true);
                save.setEnabled(true); cancel.setEnabled(true); dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            });
        });
        content.add(footer, BorderLayout.SOUTH); dialog.setContentPane(content); dialog.pack();
        dialog.setResizable(false); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
    }

    // Đọc mã từ SQL sau khi SĐT hợp lệ; bỏ qua kết quả cũ nếu người dùng đổi SĐT.
    private void ganTaoMaKhachHang(JDialog dialog, JTextField id, JTextField phone,
            JButton save, JLabel note) {
        save.setEnabled(false);
        final int[] version = {0};
        javax.swing.Timer timer = new javax.swing.Timer(300, null);
        timer.setRepeats(false);
        timer.addActionListener(e -> {
            final String sdt = phone.getText().trim();
            final int requestVersion = version[0];
            new SwingWorker<String, Void>() {
                @Override protected String doInBackground() throws Exception {
                    return controller.taoMaKhachHang(sdt);
                }
                @Override protected void done() {
                    if (requestVersion != version[0] || !dialog.isDisplayable()
                            || !phone.isEnabled()) return;
                    try {
                        id.setText(get());
                        save.setEnabled(true);
                        note.setText("Khách hàng mới có 0 điểm và thẻ Đồng.");
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        note.setText("Thao tác bị gián đoạn. Vui lòng nhập lại SĐT.");
                    } catch (ExecutionException ex) {
                        Throwable cause = ex.getCause();
                        cause.printStackTrace();
                        note.setText(cause instanceof IllegalArgumentException ? cause.getMessage()
                                : "Không lấy được mã. Kiểm tra kết nối rồi nhập lại SĐT.");
                    }
                }
            }.execute();
        });
        phone.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                version[0]++; timer.stop(); id.setText(""); save.setEnabled(false);
                if (phone.getText().trim().matches("0[0-9]{9}")) {
                    note.setText("Đang lấy mã khách hàng từ dữ liệu…");
                    timer.restart();
                } else {
                    note.setText("Nhập SĐT gồm 10 chữ số, bắt đầu bằng 0 để lấy mã.");
                }
            }
            public void insertUpdate(DocumentEvent e) { update(); }
            public void removeUpdate(DocumentEvent e) { update(); }
            public void changedUpdate(DocumentEvent e) { update(); }
        });
        dialog.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { version[0]++; timer.stop(); }
        });
    }

    // SwingWorker giúp truy vấn SQL không làm đứng giao diện.
    private <T> void runTask(Component owner, Callable<T> task, Consumer<T> done, Runnable finish) {
        setBusy(true);
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return task.call(); }
            @Override protected void done() {
                setBusy(false); finish.run();
                try { done.accept(get()); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); error(owner, "Thao tác bị gián đoạn."); }
                catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    if (cause instanceof IllegalArgumentException) error(owner, cause.getMessage());
                    else {
                        cause.printStackTrace();
                        error(owner, cause instanceof SQLException
                                ? "Không truy cập được dữ liệu. Kiểm tra kết nối, mã hoặc SĐT bị trùng."
                                : "Chưa xử lý được dữ liệu. Xem Console để biết chi tiết lỗi.");
                    }
                    resultStatus.setText("Thao tác chưa thành công · Có thể thử lại bằng nút Tải lại");
                }
            }
        }.execute();
    }

    private void setBusy(boolean value) {
        busy = value;
        search.setEnabled(!value); table.setEnabled(!value); add.setEnabled(!value);
        reload.setEnabled(!value); apply.setEnabled(!value); clear.setEnabled(!value);
        for (JCheckBox c : ranks) c.setEnabled(!value);
        for (JCheckBox c : ranges) c.setEnabled(!value);
        setCursor(Cursor.getPredefinedCursor(value ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private class DetailEditor extends AbstractCellEditor implements TableCellEditor {
        private final JButton detail = detailButton();
        private int selectedRow;
        DetailEditor() {
            detail.addActionListener(e -> { int row = selectedRow; fireEditingStopped(); showRow(row); });
        }
        @Override public Object getCellEditorValue() { return "Chi tiết"; }
        @Override public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int row, int col) {
            selectedRow = row; return detail;
        }
    }
    private static class DetailRenderer implements TableCellRenderer {
        private final JButton detail = detailButton();
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int row, int col) {
            detail.setEnabled(t.isEnabled());
            detail.setBackground(s ? t.getSelectionBackground() : row % 2 == 0 ? Color.WHITE : GiaoDienChung.ROW_ALTERNATE);
            return detail;
        }
    }
    private static JButton detailButton() {
        JButton b = button("Chi tiết", false); b.setForeground(new Color(67, 88, 220));
        b.setBorderPainted(false); return b;
    }
    private static void addField(JPanel p, String title, JComponent field) { p.add(label(title, 13, true)); p.add(field); }
    private static JPanel transparent(LayoutManager layout) { JPanel p = new JPanel(layout); p.setOpaque(false); return p; }
    private static JPanel checkGroup(String title, JCheckBox[] values) {
        JPanel p = transparent(new BorderLayout(0, 8)); p.add(label(title, 13, true), BorderLayout.NORTH);
        JPanel list = transparent(new GridLayout(0, 1, 0, 4)); for (JCheckBox c : values) list.add(c);
        JPanel align = transparent(new BorderLayout()); align.add(list, BorderLayout.NORTH); p.add(align, BorderLayout.CENTER); return p;
    }
    private static JCheckBox check(String text) {
        JCheckBox c = new JCheckBox(text); c.setOpaque(false); c.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c.setForeground(INK); c.setFocusPainted(false); return c;
    }
    private static JLabel label(String text, int size, boolean bold) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size)); l.setForeground(INK); return l;
    }
    private static JTextField input(int columns) {
        JTextField t = new JTextField(columns); t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        t.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(9, 12, 9, 12))); return t;
    }
    private static JButton button(String title, boolean primary) {
        JButton b = new JButton(title); b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(primary ? GREEN : GiaoDienChung.ROW_ALTERNATE); b.setForeground(INK);
        b.setBorder(new EmptyBorder(11, 18, 11, 18)); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
    private static String rankName(HANGTHE rank) {
        switch (rank) {
            case BAC: return "Bạc";
            case VANG: return "Vàng";
            case KIMCUONG: return "Kim cương";
            default: return "Đồng";
        }
    }
    private static String normalize(String text) {
        return Normalizer.normalize(text == null ? "" : text.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT);
    }
    private static void error(Component owner, String message) {
        JOptionPane.showMessageDialog(owner, message, "Chưa thực hiện được", JOptionPane.WARNING_MESSAGE);
    }

    // Chạy riêng để kiểm tra màn hình với SQL thật.
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("UltraMart - Quản lý khách hàng");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new KhachHangUI()); frame.setSize(1120, 780);
            frame.setMinimumSize(new Dimension(950, 720)); frame.setLocationRelativeTo(null); frame.setVisible(true);
        });
    }
}

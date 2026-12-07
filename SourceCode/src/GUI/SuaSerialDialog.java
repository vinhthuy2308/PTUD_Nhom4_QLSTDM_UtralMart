package GUI;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

final class SuaSerialDialog extends JDialog {
    private static final Color MUC = new Color(35, 44, 55);
    private static final Color PHU = new Color(89, 104, 125);
    private static final Color VIEN = new Color(219, 226, 236);
    private static final Color VANG = new Color(255, 223, 117);

    private final int soLuong;
    private final Map<Integer, String> maTheoDong = new HashMap<>();
    private final JTextField nhap = new JTextField(24);
    private final JLabel tienDo = nhan("", 18, true, MUC);
    private final JLabel thongBao = nhan(" ", 14, false, new Color(119, 82, 32));
    private final JButton them = nut("Thêm", true);
    private final JButton xacNhan = nut("Xác nhận", true);
    private final AbstractTableModel model;
    private final JTable bang;
    private int dangSua = -1;
    private boolean loiNhap;
    private List<String> ketQua;

    static List<String> mo(Component cha, String tenHang, String maHang, int soLuong, List<String> daNhap) {
        SuaSerialDialog hop = new SuaSerialDialog(cha, tenHang, maHang, soLuong, daNhap);
        hop.setVisible(true);
        return hop.ketQua;
    }

    private SuaSerialDialog(Component cha, String tenHang, String maHang, int soLuong, List<String> daNhap) {
        super(SwingUtilities.getWindowAncestor(cha), "Nhập Serial / IMEI", Dialog.ModalityType.APPLICATION_MODAL);
        this.soLuong = soLuong;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        for (int i = 0; i < Math.min(soLuong, daNhap.size()); i++) maTheoDong.put(i, daNhap.get(i));

        model = new AbstractTableModel() {
            @Override public int getRowCount() { return soLuong; }
            @Override public int getColumnCount() { return 4; }
            @Override public Object getValueAt(int dong, int cot) {
                String ma = maTheoDong.get(dong);
                return switch (cot) {
                    case 0 -> String.format(Locale.ROOT, "%02d", dong + 1);
                    case 1 -> ma == null ? "Chưa nhập" : ma;
                    case 2 -> ma == null ? "" : "Sửa";
                    default -> ma == null ? "" : "Xóa";
                };
            }
        };
        bang = new JTable(model) {
            @Override public String getToolTipText(MouseEvent e) {
                int dong = rowAtPoint(e.getPoint());
                return dong < 0 ? null : maTheoDong.get(dong);
            }
        };
        bang.setTableHeader(null);
        bang.setRowHeight(39);
        bang.setShowVerticalLines(false);
        bang.setGridColor(VIEN);
        bang.setSelectionBackground(new Color(255, 247, 219));
        bang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bang.setFillsViewportHeight(true);
        bang.getColumnModel().getColumn(0).setMaxWidth(56);
        bang.getColumnModel().getColumn(2).setMaxWidth(72);
        bang.getColumnModel().getColumn(3).setMaxWidth(72);
        bang.getColumnModel().getColumn(2).setPreferredWidth(72);
        bang.getColumnModel().getColumn(3).setPreferredWidth(72);
        bang.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean chon,
                    boolean focus, int dong, int cot) {
                super.getTableCellRendererComponent(t, v, chon, false, dong, cot);
                setFont(new Font("Segoe UI", cot == 1 && maTheoDong.containsKey(dong) ? Font.BOLD : Font.PLAIN, 16));
                setForeground(cot == 3 ? new Color(171, 49, 38) : cot == 0 ? PHU : MUC);
                setHorizontalAlignment(cot >= 2 ? CENTER : LEFT);
                setBorder(new EmptyBorder(0, 12, 0, 8));
                return this;
            }
        });
        bang.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int dong = bang.rowAtPoint(e.getPoint());
                int cot = bang.columnAtPoint(e.getPoint());
                if (dong < 0 || !SwingUtilities.isLeftMouseButton(e)) return;
                if (cot == 3) xoaDong(dong);
                else if (cot == 2 || (cot == 1 && e.getClickCount() == 2)) suaDong(dong);
            }
        });
        ganPhim(bang, "F2", "suaSerial", () -> suaDong(bang.getSelectedRow()));
        ganPhim(bang, "DELETE", "xoaSerial", () -> xoaDong(bang.getSelectedRow()));
        var manHinh = CuaSoHoaDon.vungLamViec(cha);
        bang.setPreferredScrollableViewportSize(new Dimension(742,
                (int) Math.min(Math.max(100L, (long) soLuong * bang.getRowHeight() + 2), manHinh.height)));
        JScrollPane cuon = new JScrollPane(bang);
        cuon.setBorder(BorderFactory.createLineBorder(VIEN));
        cuon.getVerticalScrollBar().setUnitIncrement(39);

        JPanel goc = new JPanel(new BorderLayout(0, 15));
        goc.setBackground(Color.WHITE);
        goc.setBorder(new EmptyBorder(22, 24, 18, 24));
        JPanel dau = new JPanel(new BorderLayout(0, 12));
        dau.setOpaque(false);
        JPanel tieuDe = new JPanel(new BorderLayout(0, 5));
        tieuDe.setOpaque(false);
        tieuDe.add(nhan("Nhập Serial / IMEI", 29, true, MUC), BorderLayout.NORTH);
        tieuDe.add(nhan(tenHang + " · " + maHang + " · Số lượng " + soLuong, 16, false, PHU), BorderLayout.CENTER);
        dau.add(tieuDe, BorderLayout.NORTH);

        JPanel nhapSerial = new JPanel(new BorderLayout(10, 7));
        nhapSerial.setBackground(new Color(255, 245, 214));
        nhapSerial.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(233, 199, 107)), new EmptyBorder(10, 14, 10, 14)));
        nhapSerial.add(nhan("Quét mã hoặc nhập serial rồi nhấn Enter", 17, true, MUC), BorderLayout.NORTH);
        nhap.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        nhap.setToolTipText("Nhập Serial / IMEI");
        nhap.getAccessibleContext().setAccessibleName("Nhập Serial / IMEI");
        nhap.setPreferredSize(new Dimension(400, 34));
        them.setPreferredSize(new Dimension(118, 34));
        nhapSerial.add(nhap, BorderLayout.CENTER);
        nhapSerial.add(them, BorderLayout.EAST);
        dau.add(nhapSerial, BorderLayout.CENTER);
        dau.add(tienDo, BorderLayout.SOUTH);
        goc.add(dau, BorderLayout.NORTH);
        goc.add(cuon, BorderLayout.CENTER);

        JPanel chan = new JPanel(new BorderLayout(12, 0));
        chan.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        JButton huy = nut("Hủy", false);
        buttons.add(huy);
        buttons.add(xacNhan);
        chan.add(thongBao, BorderLayout.CENTER);
        chan.add(buttons, BorderLayout.EAST);
        goc.add(chan, BorderLayout.SOUTH);
        setContentPane(goc);

        them.addActionListener(e -> ghiNhan());
        nhap.addActionListener(e -> ghiNhan());
        JPopupMenu menuNhap = new JPopupMenu();
        JMenuItem dan = new JMenuItem("Dán nhiều mã (mỗi dòng một mã)");
        dan.addActionListener(e -> danTuClipboard());
        menuNhap.add(dan);
        nhap.setComponentPopupMenu(menuNhap);
        ganPhim(nhap, "ctrl shift V", "danSerial", this::danTuClipboard);
        huy.addActionListener(e -> dispose());
        xacNhan.addActionListener(e -> {
            if (maTheoDong.size() != soLuong || dangSua >= 0 || !nhap.getText().isBlank()) return;
            List<String> serial = new ArrayList<>(soLuong);
            for (int i = 0; i < soLuong; i++) serial.add(maTheoDong.get(i));
            ketQua = List.copyOf(serial);
            dispose();
        });
        nhap.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { capNhat(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { capNhat(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { capNhat(); }
        });
        getRootPane().registerKeyboardAction(e -> dispose(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        capNhat();
        CuaSoHoaDon.datCoHopThoai(this, cha, 0, 0, false);
        SwingUtilities.invokeLater(nhap::requestFocusInWindow);
    }

    private void suaDong(int dong) {
        if (dong < 0) return;
        dangSua = dong;
        loiNhap = false;
        nhap.setText(maTheoDong.getOrDefault(dong, ""));
        nhap.selectAll();
        nhap.requestFocusInWindow();
        capNhat();
    }

    private void xoaDong(int dong) {
        if (dong < 0 || maTheoDong.remove(dong) == null) return;
        if (dangSua == dong) {
            dangSua = -1;
            nhap.setText("");
        }
        loiNhap = false;
        model.fireTableRowsUpdated(dong, dong);
        capNhat();
    }

    private void ghiNhan() {
        String ma = nhap.getText().strip();
        int dong = dangSua >= 0 ? dangSua : dongTrong();
        if (ma.isEmpty() || ma.length() > 100) {
            bao("Nhập serial từ 1 đến 100 ký tự.");
        } else if (dong >= soLuong) {
            bao("Đã đủ số lượng. Bấm Sửa để thay mã.");
        } else if (maTheoDong.entrySet().stream()
                .anyMatch(muc -> muc.getKey() != dong && ma.equalsIgnoreCase(muc.getValue()))) {
            bao("Serial này đã được nhập.");
        } else {
            maTheoDong.put(dong, ma);
            dangSua = -1;
            loiNhap = false;
            nhap.setText("");
            model.fireTableRowsUpdated(dong, dong);
            bang.scrollRectToVisible(bang.getCellRect(dong, 1, true));
            capNhat();
        }
        nhap.requestFocusInWindow();
    }

    private int dongTrong() {
        int dong = 0;
        while (maTheoDong.containsKey(dong)) dong++;
        return dong;
    }

    private void danTuClipboard() {
        try {
            String text = (String) Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
            List<String> ds = text.lines().map(String::strip).filter(ma -> !ma.isEmpty()).toList();
            if (ds.isEmpty() || ds.size() > soLuong - maTheoDong.size()) {
                bao("Số mã dán phải vừa với các dòng còn trống.");
                return;
            }
            HashSet<String> daCo = new HashSet<>();
            for (String ma : maTheoDong.values()) daCo.add(ma.toUpperCase(Locale.ROOT));
            for (String ma : ds) {
                if (ma.length() > 100 || !daCo.add(ma.toUpperCase(Locale.ROOT))) {
                    bao("Danh sách dán có mã trùng hoặc dài quá 100 ký tự.");
                    return;
                }
            }
            int dong = dongTrong();
            for (String ma : ds) {
                while (maTheoDong.containsKey(dong)) dong++;
                maTheoDong.put(dong++, ma);
            }
            dangSua = -1;
            loiNhap = false;
            nhap.setText("");
            model.fireTableDataChanged();
            capNhat();
        } catch (Exception e) {
            bao("Không đọc được văn bản trong bộ nhớ tạm.");
        }
    }

    private void capNhat() {
        int thieu = soLuong - maTheoDong.size();
        tienDo.setText("Đã nhập " + maTheoDong.size() + "/" + soLuong + " serial");
        them.setText(dangSua < 0 ? "Thêm" : "Lưu sửa");
        boolean choLuu = thieu == 0 && dangSua < 0 && nhap.getText().isBlank();
        xacNhan.setEnabled(choLuu);
        xacNhan.setBackground(choLuu ? VANG : new Color(232, 236, 241));
        if (!loiNhap)
            thongBao.setText(dangSua >= 0 ? "Đang sửa serial của thiết bị " + (dangSua + 1) + "."
                    : thieu == 0 ? " " : "Còn thiếu " + thieu + " serial để xác nhận.");
    }

    private void bao(String text) {
        loiNhap = true;
        thongBao.setText(text);
    }

    private static void ganPhim(JComponent c, String phim, String ten, Runnable viec) {
        c.getInputMap().put(KeyStroke.getKeyStroke(phim), ten);
        c.getActionMap().put(ten, new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { viec.run(); }
        });
    }

    private static JLabel nhan(String text, int co, boolean dam, Color mau) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", dam ? Font.BOLD : Font.PLAIN, co));
        l.setForeground(mau);
        return l;
    }

    private static JButton nut(String text, boolean chinh) {
        JButton nut = new JButton(text);
        nut.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        nut.setFont(new Font("Segoe UI", Font.BOLD, 16));
        nut.setBackground(chinh ? VANG : Color.WHITE);
        nut.setForeground(MUC);
        nut.setOpaque(true);
        nut.setFocusPainted(false);
        nut.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(VIEN),
                new EmptyBorder(8, 18, 8, 18)));
        return nut;
    }
}
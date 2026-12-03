package GUI;

import Controller.UuDaiController; 
import Entity.UuDai; 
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
    private final Color ink = new Color(38, 43, 50), 
                        muted = new Color(105, 113, 125), 
                        green = new Color(255, 226, 122),
                        pale = new Color(216, 245, 249);
                        
    private final UuDaiController controller = new UuDaiController(); 
    private final JTextField search = new JTextField(); 
    private JCheckBox[] statusChecks, kindChecks, timeChecks; 
    
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Mã", "Tên chương trình", "Loại", "Giá trị", "Điều kiện", "Thời gian", "Trạng thái"}, 0
    ) {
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
        p.setOpaque(false);
        
        search.setPreferredSize(new Dimension(440, 42));
        search.setFont(new Font("Arial", 0, 15));
        search.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(218, 222, 228)),
            new EmptyBorder(0, 14, 0, 10)
        ));
        search.setToolTipText("Tìm theo mã, tên ưu đãi");
        search.addActionListener(e -> apDungBoLoc());
        search.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { apDungBoLoc(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { apDungBoLoc(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { apDungBoLoc(); }
        });
        
        JPanel grid = new JPanel(new GridLayout(1, 3, 25, 0));
        grid.setOpaque(false);
        
        statusChecks = taoNhomBoLoc("Trạng thái", new String[]{"Đang áp dụng", "Tạm ngưng", "Hết hạn", "Chưa bắt đầu"});
        kindChecks = taoNhomBoLoc("Loại ưu đãi", new String[]{"Giảm giá %", "Giảm tiền", "Mua tặng"});
        timeChecks = taoNhomBoLoc("Thời gian", new String[]{"Đang diễn ra", "Sắp diễn ra"});
        
        grid.add(taoKhungLuaChon("Trạng thái", statusChecks));
        grid.add(taoKhungLuaChon("Loại ưu đãi", kindChecks));
        grid.add(taoKhungLuaChon("Thời gian", timeChecks));
        
        p.add(grid, BorderLayout.CENTER);
        
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        actions.add(new JLabel("Lọc danh sách ưu đãi"));
        
        JButton clear = taoNut("Xóa lọc", new Color(238, 240, 243), muted);
        clear.addActionListener(e -> {
            search.setText("");
            xoaDanhDau(statusChecks);
            xoaDanhDau(kindChecks);
            xoaDanhDau(timeChecks);
            apDungBoLoc();
        });
        actions.add(clear);
        
        p.add(actions, BorderLayout.SOUTH);
        return p;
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
        add.setRolloverEnabled(false);
        add.setOpaque(true);
//        add.setFont(new Font("Arial", 1, 16));
        add.addActionListener(e -> taoUuDai());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);
        JButton view = taoNut("Xem chi tiết", new Color(238,240,243), ink);
        JButton edit = taoNut("Sửa", new Color(238,240,243), ink);
        view.addActionListener(e -> hienChiTietUuDaiDangChon());
        edit.addActionListener(e -> suaUuDaiDangChon());
        actions.add(view); actions.add(edit); actions.add(add);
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
        	public Component getTableCellRendererComponent(
        			JTable t, Object v, boolean s, boolean f, int r, int c) {
        		super.getTableCellRendererComponent(t, v, s, f, r, c);
        		setBorder(new EmptyBorder(0, 8, 0, 8));
        		if (s) {
        			// Màu nền khi click chọn hàng
        			setBackground(new Color(255, 226, 122));
        			setForeground(Color.BLACK);
        		} else {
        			// Màu nền bình thường
        			setBackground(r % 2 == 0
        					? Color.WHITE
        					: new Color(238, 240, 243));
        			setForeground(Color.BLACK);
        		}

        		return this;
        	}
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0) { table.setRowSelectionInterval(row, row); hienChiTietUuDaiDangChon(); }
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
            JOptionPane.showMessageDialog(this, "Chọn một ưu đãi trong bảng trước.", "Chưa chọn ưu đãi", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        String ma = String.valueOf(model.getValueAt(row, 0));
        for (UuDai offer : all) if (offer.getMaUD().equals(ma)) return offer;
        return null;
    }

    private void hienChiTietUuDaiDangChon() {
        UuDai u = layUuDaiDangChon();
        if (u == null) return;
        String info = "Mã ưu đãi: " + u.getMaUD()
            + "\nTên chương trình: " + u.getTenUD()
            + "\nLoại: " + layLoaiUuDai(u)
            + "\nGiá trị: " + u.getGiaTri()
            + "\nĐiều kiện: " + (u.getMoTa() == null ? "—" : u.getMoTa())
            + "\nThời gian: " + dinhDangThoiGian(u)
            + "\nSố lượng: " + u.getTongSoLuong()
            + "\nTrạng thái: " + layTrangThaiUuDai(u, new Date());
        JTextArea details = new JTextArea(info, 9, 38);
        details.setEditable(false); details.setOpaque(false);
        details.setFont(new Font("Arial", Font.PLAIN, 14));
        JOptionPane.showMessageDialog(this, details, "Chi tiết ưu đãi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void suaUuDaiDangChon() {
        UuDai u = layUuDaiDangChon();
        if (u == null) return;

        JTextField name = new JTextField(u.getTenUD());
        JComboBox<String> type = new JComboBox<>(
            new String[]{"Giảm giá %", "Giảm tiền", "Mua tặng"}
        );
        type.setSelectedItem(layLoaiUuDai(u));

        String originalValue = u.getGiaTri() == null ? "" : u.getGiaTri();
        if ("Mua tặng".equals(layLoaiUuDai(u))) {
            originalValue = originalValue.replaceFirst("(?i)^Mua tặng\\s*", "");
        }

        JTextField value = new JTextField(originalValue.replace("%", ""));
        JTextField condition = new JTextField(
            u.getMoTa() == null ? "" : u.getMoTa()
        );

        NgayPicker start = new NgayPicker(u.getNgayBD());
        NgayPicker end = new NgayPicker(u.getNgayKT());
        JTextField count = new JTextField(String.valueOf(u.getTongSoLuong()));

        JComboBox<String> status = new JComboBox<>(new String[]{
            "Đang áp dụng", "Tạm ngưng", "Hết hạn", "Chưa bắt đầu"
        });
        status.setSelectedItem(layTrangThaiUuDai(u, new Date()));

        capNhatLuaChonTrangThai(start, end, status, false);
        khoaTrangThaiKhongHopLe(status);
        start.onDateChanged(
            () -> capNhatLuaChonTrangThai(start, end, status, true)
        );
        end.onDateChanged(
            () -> capNhatLuaChonTrangThai(start, end, status, true)
        );

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
        form.add(new JLabel("Mã ưu đãi"));
        form.add(new JLabel(u.getMaUD()));
        form.add(new JLabel("Tên chương trình *"));
        form.add(name);
        form.add(new JLabel("Loại ưu đãi"));
        form.add(type);
        form.add(new JLabel("Giá trị *"));
        form.add(value);
        form.add(new JLabel("Điều kiện / mô tả"));
        form.add(condition);
        form.add(new JLabel("Ngày bắt đầu (dd/MM/yyyy)"));
        form.add(start);
        form.add(new JLabel("Ngày kết thúc (dd/MM/yyyy)"));
        form.add(end);
        form.add(new JLabel("Số lượng"));
        form.add(count);
        form.add(new JLabel("Trạng thái"));
        form.add(status);

        int result = JOptionPane.showConfirmDialog(
            this,
            form,
            "Sửa ưu đãi",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) return;

        try {
            String selectedType = String.valueOf(type.getSelectedItem());
            String input = value.getText().trim();

            if (name.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                    "Vui lòng nhập tên chương trình."
                );
            }
            if (input.isEmpty()) {
                throw new IllegalArgumentException(
                    "Vui lòng nhập giá trị ưu đãi."
                );
            }

            String storedValue = input;
            java.math.BigDecimal discount = null;

            if ("Mua tặng".equals(selectedType)) {
                storedValue = "Mua tặng " + input;
            } else if ("Giảm giá %".equals(selectedType)) {
                discount = new java.math.BigDecimal(input.replace("%", ""));
                storedValue = input.replace("%", "");
            }

            String selectedStatus = String.valueOf(status.getSelectedItem());
            Date[] dates = ngayHopLe(start, end);

            UuDai updated = new UuDai(
                u.getMaUD(),
                name.getText().trim(),
                new Timestamp(dates[0].getTime()),
                new Timestamp(dates[1].getTime() + 86399000L),
                storedValue,
                condition.getText().trim(),
                Integer.parseInt(count.getText().trim()),
                toDatabaseStatus(selectedStatus),
                discount
            );

            controller.capNhat(updated);

            all = controller.getAll();
            UuDai saved = null;
            for (UuDai item : all) {
                if (u.getMaUD().equals(item.getMaUD())) {
                    saved = item;
                    break;
                }
            }

            if (saved == null
                    || !toDatabaseStatus(selectedStatus).equals(saved.getTrangThai())) {
                throw new java.sql.SQLException(
                    "CSDL chưa xác nhận trạng thái mới của ưu đãi."
                );
            }

            xoaDanhDau(statusChecks);
            apDungBoLoc();

            JOptionPane.showMessageDialog(
                this,
                "Đã cập nhật ưu đãi. Trạng thái: " + selectedStatus
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Không thể cập nhật ưu đãi",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void taiDanhSach() {
        try {
            all = controller.getAll();
            apDungBoLoc();
        } catch (Exception ex) {
            model.setRowCount(0);
            model.addRow(new Object[]{"", "Không kết nối được CSDL", "", "", "", "", ""});
        }
    }
    
    public void datNoiDungTimKiem(String text) {
        search.setText(text == null ? "" : text);
        apDungBoLoc();
    }
    
    private void apDungBoLoc() {
        model.setRowCount(0);
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        Date now = new Date();
        
        for (UuDai u : all) {
            String st = layTrangThaiUuDai(u, now), k = layLoaiUuDai(u);
            
            if (coLuaChonNao(statusChecks) && !duocChon(statusChecks, st)) 
                continue;
                
            if (coLuaChonNao(kindChecks) && !duocChon(kindChecks, k)) 
                continue;
                
            boolean ongoing = u.getNgayBD() != null && u.getNgayKT() != null && !now.before(u.getNgayBD()) && !now.after(u.getNgayKT());
            boolean upcoming = u.getNgayBD() != null && now.before(u.getNgayBD());
            
            if (coLuaChonNao(timeChecks) && !((duocChon(timeChecks, "Đang diễn ra") && ongoing) || (duocChon(timeChecks, "Sắp diễn ra") && upcoming))) 
                continue;
                
            if (!q.isEmpty() && !u.getMaUD().toLowerCase(Locale.ROOT).contains(q) && !u.getTenUD().toLowerCase(Locale.ROOT).contains(q)) 
                continue;
                
            model.addRow(new Object[]{u.getMaUD(), u.getTenUD(), k, u.getGiaTri(), u.getMoTa(), dinhDangThoiGian(u), st});
        }
    }
    
    private String layLoaiUuDai(UuDai u) {
        String v = u.getGiaTri() == null ? "" : u.getGiaTri().toLowerCase(Locale.ROOT);
        
        // Nó đang quét xem trong "Giá trị" có chữ "tặng" hay "mua" không để kết luận là "Mua tặng"
        if (v.contains("tặng") || v.contains("mua")) 
            return "Mua tặng";
            
        if (v.contains("%") || (u.getChietKhau() != null && u.getChietKhau().signum() > 0)) 
            return "Giảm giá %";
            
        return "Giảm tiền";
    }
    
//    private String layLoaiUuDai(UuDai u) {
//        String v = u.getGiaTri() == null ? "" : u.getGiaTri().toLowerCase(Locale.ROOT);
//        
//        if (v.contains("tặng") || v.contains("mua")) 
//            return "Mua tặng";
//            
//        if (v.contains("%") || (u.getChietKhau() != null && u.getChietKhau().signum() > 0)) 
//            return "Giảm giá %";
//            
//        return "Giảm tiền";
//    } 
    

    private String toDatabaseStatus(String label) {
        if ("Đang áp dụng".equals(label)) return "ACTIVE";
        if ("Tạm ngưng".equals(label)) return "PAUSED";
        if ("Hết hạn".equals(label)) return "EXPIRED";
        if ("Chưa bắt đầu".equals(label)) return "SCHEDULED";
        return label;
    }

    private String layTrangThaiUuDai(UuDai u, Date now) {
        String raw = u.getTrangThai() == null ? "" : u.getTrangThai().trim();
        if ("ACTIVE".equalsIgnoreCase(raw) || "Đang áp dụng".equalsIgnoreCase(raw)) return "Đang áp dụng";
        if ("PAUSED".equalsIgnoreCase(raw) || "Tạm ngưng".equalsIgnoreCase(raw)
                || "Tạm dừng".equalsIgnoreCase(raw) || "0".equals(raw)) return "Tạm ngưng";
        if ("EXPIRED".equalsIgnoreCase(raw) || "Hết hạn".equalsIgnoreCase(raw)) return "Hết hạn";
        if ("SCHEDULED".equalsIgnoreCase(raw) || "Chưa bắt đầu".equalsIgnoreCase(raw)) return "Chưa bắt đầu";
        if (u.getNgayBD() != null && now.before(u.getNgayBD())) return "Chưa bắt đầu";
        if (u.getNgayKT() != null && now.after(u.getNgayKT())) return "Hết hạn";
        return "Đang áp dụng";
    }

    private String dinhDangThoiGian(UuDai u) {
        SimpleDateFormat f = new SimpleDateFormat("dd/MM");
        return u.getNgayBD() == null || u.getNgayKT() == null ? "—" : f.format(u.getNgayBD()) + "–" + f.format(u.getNgayKT());
    }

    private void capNhatLuaChonTrangThai(NgayPicker start, NgayPicker end,
            JComboBox<String> status, boolean tuDongChon) {
        if (start.getDate() == null || end.getDate() == null) return;
        LocalDate homNay = LocalDate.now();
        boolean chuaBatDau = start.getDate() != null
                && start.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate().isAfter(homNay);
        boolean hetHan = end.getDate() != null
                && end.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate().isBefore(homNay);
        status.putClientProperty("ngayChuaBatDau", chuaBatDau);
        status.putClientProperty("ngayHetHan", hetHan);
        if (tuDongChon || !trangThaiHopLe(status)) {
            status.putClientProperty("capNhatTrangThai", Boolean.TRUE);
            status.setSelectedItem(chuaBatDau ? "Chưa bắt đầu" : (hetHan ? "Hết hạn" : "Đang áp dụng"));
            status.putClientProperty("capNhatTrangThai", Boolean.FALSE);
        }
    }

    private boolean trangThaiHopLe(JComboBox<String> status) {
        String value = String.valueOf(status.getSelectedItem());
        boolean chuaBatDau = Boolean.TRUE.equals(status.getClientProperty("ngayChuaBatDau"));
        boolean hetHan = Boolean.TRUE.equals(status.getClientProperty("ngayHetHan"));
        return !(chuaBatDau && "Đang áp dụng".equals(value))
                && !(hetHan && "Đang áp dụng".equals(value))
                && !(!chuaBatDau && "Chưa bắt đầu".equals(value));
    }

    private void khoaTrangThaiKhongHopLe(JComboBox<String> status) {
        status.addActionListener(e -> {
            if (Boolean.TRUE.equals(status.getClientProperty("capNhatTrangThai")) || trangThaiHopLe(status)) return;
            boolean future = Boolean.TRUE.equals(status.getClientProperty("ngayChuaBatDau"));
            boolean past = Boolean.TRUE.equals(status.getClientProperty("ngayHetHan"));
            status.putClientProperty("capNhatTrangThai", Boolean.TRUE);
            status.setSelectedItem(future ? "Chưa bắt đầu" : (past ? "Hết hạn" : "Đang áp dụng"));
            status.putClientProperty("capNhatTrangThai", Boolean.FALSE);
            JOptionPane.showMessageDialog(this, "Trạng thái không phù hợp với thời gian ưu đãi.", "Trạng thái không hợp lệ", JOptionPane.WARNING_MESSAGE);
        });
    }

    private Date[] ngayHopLe(NgayPicker start, NgayPicker end) throws ParseException {
        Date bd = start.getDate(), kt = end.getDate();
        if (bd == null || kt == null) throw new ParseException("Ngày không hợp lệ. Vui lòng chọn lịch hoặc nhập ngày theo dạng dd/MM/yyyy.", 0);
        if (kt.before(bd)) throw new ParseException("Ngày kết thúc không hợp lệ: phải bằng hoặc sau ngày bắt đầu.", 0);
        return new Date[]{bd, kt};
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
                    if (callback != null && ngay != null) callback.run();
                }
                public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
            });
            JButton moLich = new JButton("▦");
            moLich.setToolTipText("Chọn ngày trên lịch");
            moLich.addActionListener(e -> moLich());
            add(hienThi, BorderLayout.CENTER);
            add(moLich, BorderLayout.EAST);
        }

        Date getDate() { return parseDate(hienThi.getText()); }
        private Date parseDate(String value) {
            try {
                dinhDang.setLenient(false);
                ParsePosition pos = new ParsePosition(0);
                Date parsed = dinhDang.parse(value.trim(), pos);
                return parsed != null && pos.getIndex() == value.trim().length() ? parsed : null;
            } catch (Exception ex) { return null; }
        }
        void onDateChanged(Runnable r) { callback = r; }

        private void datNgay(Date value) {
            Calendar c = Calendar.getInstance();
            c.setTime(value);
            c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0);
            c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
            ngay = c.getTime();
            hienThi.setText(dinhDang.format(ngay));
            if (callback != null) callback.run();
        }

        private void moLich() {
            Calendar view = Calendar.getInstance();
            if (ngay != null) view.setTime(ngay);
            JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Chọn ngày", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
            JPanel body = new JPanel(new BorderLayout(4, 6));
            JPanel head = new JPanel(new BorderLayout());
            JLabel month = new JLabel("", SwingConstants.CENTER);
            JButton prev = new JButton("‹"), next = new JButton("›");
            head.add(prev, BorderLayout.WEST); head.add(month, BorderLayout.CENTER); head.add(next, BorderLayout.EAST);
            JPanel days = new JPanel(new GridLayout(7, 7, 2, 2));
            body.add(head, BorderLayout.NORTH); body.add(days, BorderLayout.CENTER);
            Runnable render = () -> {
                month.setText(new SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(view.getTime()));
                days.removeAll();
                for (String d : new String[]{"CN", "T2", "T3", "T4", "T5", "T6", "T7"}) days.add(new JLabel(d, SwingConstants.CENTER));
                Calendar first = (Calendar) view.clone(); first.set(Calendar.DAY_OF_MONTH, 1);
                int offset = first.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY;
                int count = first.getActualMaximum(Calendar.DAY_OF_MONTH);
                for (int i = 0; i < 42; i++) {
                    int day = i - offset + 1;
                    if (day < 1 || day > count) { days.add(new JLabel("")); continue; }
                    JButton b = new JButton(String.valueOf(day));
                    b.addActionListener(ev -> {
                        Calendar selected = (Calendar) view.clone(); selected.set(Calendar.DAY_OF_MONTH, day);
                        datNgay(selected.getTime()); dialog.dispose();
                    });
                    days.add(b);
                }
                days.revalidate(); days.repaint();
            };
            prev.addActionListener(e -> { view.add(Calendar.MONTH, -1); render.run(); });
            next.addActionListener(e -> { view.add(Calendar.MONTH, 1); render.run(); });
            render.run();
            dialog.setContentPane(body); dialog.pack(); dialog.setLocationRelativeTo(this); dialog.setVisible(true);
        }
    }
    
    private void taoUuDai() {
        try {
            String ma = controller.phatSinhMaUD();

            JTextField name = new JTextField();
            JTextField value = new JTextField();
            JTextField condition = new JTextField();
            JTextField count = new JTextField("100");

            Calendar defaultStart = Calendar.getInstance();
            Calendar defaultEnd = (Calendar) defaultStart.clone();
            defaultEnd.add(Calendar.DAY_OF_MONTH, 30);

            NgayPicker start = new NgayPicker(defaultStart.getTime());
            NgayPicker end = new NgayPicker(defaultEnd.getTime());

            JComboBox<String> type = new JComboBox<>(
                new String[]{"Giảm giá %", "Giảm tiền", "Mua tặng"}
            );
            JComboBox<String> status = new JComboBox<>(new String[]{
                "Đang áp dụng", "Tạm ngưng", "Hết hạn", "Chưa bắt đầu"
            });

            capNhatLuaChonTrangThai(start, end, status, true);
            khoaTrangThaiKhongHopLe(status);
            start.onDateChanged(
                () -> capNhatLuaChonTrangThai(start, end, status, true)
            );
            end.onDateChanged(
                () -> capNhatLuaChonTrangThai(start, end, status, true)
            );

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 7));
            form.add(new JLabel("Mã ưu đãi"));
            form.add(new JLabel(ma));
            form.add(new JLabel("Tên chương trình"));
            form.add(name);
            form.add(new JLabel("Loại"));
            form.add(type);
            form.add(new JLabel("Giá trị"));
            form.add(value);
            form.add(new JLabel("Điều kiện"));
            form.add(condition);
            form.add(new JLabel("Ngày bắt đầu (dd/MM/yyyy)"));
            form.add(start);
            form.add(new JLabel("Ngày kết thúc (dd/MM/yyyy)"));
            form.add(end);
            form.add(new JLabel("Số lượng"));
            form.add(count);
            form.add(new JLabel("Trạng thái"));
            form.add(status);

            int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Tạo ưu đãi",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );
            if (result != JOptionPane.OK_OPTION) return;

            String selectedType = String.valueOf(type.getSelectedItem());
            String input = value.getText().trim();

            if (name.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                    "Vui lòng nhập tên chương trình."
                );
            }
            if (input.isEmpty()) {
                throw new IllegalArgumentException(
                    "Vui lòng nhập giá trị ưu đãi."
                );
            }

            String storedValue = input;
            java.math.BigDecimal discount = null;

            if ("Mua tặng".equals(selectedType)) {
                storedValue = "Mua tặng " + input;
            } else if ("Giảm giá %".equals(selectedType)) {
                discount = new java.math.BigDecimal(input.replace("%", ""));
                storedValue = input.replace("%", "") ;
            }

            Date[] dates = ngayHopLe(start, end);
            Timestamp bd = new Timestamp(dates[0].getTime());
            Timestamp kt = new Timestamp(dates[1].getTime() + 86399000L);

            UuDai u = new UuDai(
                ma,
                name.getText().trim(),
                bd,
                kt,
                storedValue,
                condition.getText().trim(),
                Integer.parseInt(count.getText().trim()),
                toDatabaseStatus(String.valueOf(status.getSelectedItem())),
                discount
            );

            controller.themUuDai(u);
            JOptionPane.showMessageDialog(this, "Đã tạo ưu đãi.");
            taiDanhSach();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Không thể tạo ưu đãi",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

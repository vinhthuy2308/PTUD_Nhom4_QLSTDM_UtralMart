package GUI;

import Controller.SanPhamController; 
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

/** Màn hình quản lý sản phẩm: tra cứu, lọc trạng thái/danh mục và thêm sản phẩm. */
public class GiaoDienQuanLySanPham extends JPanel {
    private final Color ink = new Color(38, 43, 50), 
                        muted = new Color(105, 113, 125), 
                        yellow = new Color(255, 226, 122), 
                        pale = new Color(216, 245, 249), 
                        bg = new Color(247, 248, 250); 
                        
    private final SanPhamController controller = new SanPhamController(); 
    private final JTextField search = new JTextField(); 
    private final JCheckBox selling = new JCheckBox("Đang kinh doanh", true),
                          stopped = new JCheckBox("Ngừng kinh doanh");
                          
    private final JComboBox<String> category = new JComboBox<String>(); 
    
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"Mã SP", "Tên sản phẩm", "Danh mục", "Giá bán", "Giá vốn", "Tồn kho", "Trạng thái", ""}, 0
    ) {
        public boolean isCellEditable(int r, int c) {
            return c == 7;
        }
    };
    
    private final JTable table = new JTable(model); 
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
        p.setOpaque(false);
        
        JPanel head = new JPanel(new BorderLayout(15, 0));
        head.setOpaque(false);
        
        search.setFont(new Font("Arial", 0, 15));
        search.setPreferredSize(new Dimension(440, 42));
        search.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(218, 222, 228)),
            new EmptyBorder(0, 14, 0, 10)
        ));
        search.setToolTipText("Tìm theo mã, tên sản phẩm");
        search.addActionListener(e -> apDungBoLoc());
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { apDungBoLoc(); }
            public void removeUpdate(DocumentEvent e) { apDungBoLoc(); }
            public void changedUpdate(DocumentEvent e) { apDungBoLoc(); }
        });
        head.add(search, BorderLayout.CENTER);
        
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
        
        for (JCheckBox box : new JCheckBox[]{selling, stopped}) {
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
        
        p.add(taoBoLoc, BorderLayout.CENTER);
        
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setOpaque(false);
        
        JLabel applied = new JLabel("Lọc sản phẩm theo trạng thái và danh mục");
        applied.setForeground(muted);
        row.add(applied);
        
        JButton clear = taoNut("Xóa lọc", new Color(238, 240, 243), muted);
        clear.addActionListener(e -> {
            search.setText("");
            selling.setSelected(false);
            stopped.setSelected(false);
            category.setSelectedIndex(0);
            apDungBoLoc();
        });
        row.add(clear);
        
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
        JButton manageCategories = taoNut("Quản lý danh mục", new Color(238, 240, 243), ink);
        manageCategories.addActionListener(e -> quanLyDanhMucVaThue());
        actions.add(manageCategories);
        JButton edit = taoNut("Sửa sản phẩm", new Color(238, 240, 243), ink);
        edit.addActionListener(e -> suaSanPhamDangChon());
        actions.add(edit);
        JButton add = taoNut("＋Thêm sản phẩm", yellow, ink);
        add.setFont(new Font("Dialog", Font.BOLD, 16));
        add.setRolloverEnabled(false);
        add.setOpaque(true);
//        add.setFont(new Font("Arial", 1, 16));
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
        table.getColumnModel().getColumn(7).setCellRenderer((t, v, s, f, r, c) -> taoNhanLienKet());
        table.getColumnModel().getColumn(7).setCellEditor(new BoChinhSuaNutXemSanPham());

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        
     // Bấm đúp vào dòng sản phẩm để xem chi tiết
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2
                        && javax.swing.SwingUtilities.isLeftMouseButton(e)) {

                    int viewRow = table.rowAtPoint(e.getPoint());

                    if (viewRow != -1) {
                        int row = table.convertRowIndexToModel(viewRow);
                        String maSP = model.getValueAt(row, 0).toString();

                        for (SanPham s : all) {
                            if (s.getMaSP().equals(maSP)) {
                                hienChiTietSanPham(s);
                                break;
                            }
                        }
                    }
                }
            }
        });
        
        return p;
    }
    
    ///////////////////////////////////////////////////
    
    
    private JLabel taoNhanLienKet() {
        JLabel l = new JLabel("Xem", SwingConstants.CENTER);
        l.setForeground(new Color(35, 76, 255));
        return l;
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
            all = controller.getAll();
            cats = controller.getDanhMuc();
            category.removeAllItems();
            category.addItem("Tất cả danh mục");
            
            for (String[] d : cats) 
                category.addItem(d[1]);
                
            apDungBoLoc();
        } catch (Exception ex) {
            model.setRowCount(0);
            model.addRow(new Object[]{"", "Không kết nối được CSDL", "Kiểm tra SQL Server / cấu hình kết nối", "", "", "", "", ""});
        }
    }
    
    public void datNoiDungTimKiem(String text) {
        search.setText(text == null ? "" : text);
        apDungBoLoc();
    }
    
    private void apDungBoLoc() {
        model.setRowCount(0);
        String q = search.getText().trim().toLowerCase(Locale.ROOT);
        String cat = category.getSelectedIndex() > 0 && category.getSelectedIndex() - 1 < cats.size() ? cats.get(category.getSelectedIndex() - 1)[0] : null;
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        
        for (SanPham s : all) {
            boolean isOut = s.getSoLuongTon() <= 0,
                    isLow = !isOut && s.getSoLuongTon() <= 3,
                    isSelling = s.isTrangThaiSanPham(),
                    isStopped = !s.isTrangThaiSanPham();
                    
            boolean any = selling.isSelected() || stopped.isSelected();
            
            if (any && !((selling.isSelected() && isSelling) || (stopped.isSelected() && isStopped)))
                continue;
                
            if (cat != null && !cat.equals(s.getMaDM())) 
                continue;
                
            if (!q.isEmpty() && !s.getMaSP().toLowerCase(Locale.ROOT).contains(q) && !s.getTenSP().toLowerCase(Locale.ROOT).contains(q)) 
                continue;
                
            String status = isStopped ? "Ngừng kinh doanh" : isOut ? "Hết hàng" : isLow ? "Sắp hết" : "Đang kinh doanh";
            model.addRow(new Object[]{s.getMaSP(), s.getTenSP(), s.getTenDanhMuc(), dinhDangTien(nf, s.getGiaBan()), dinhDangTien(nf, s.getDonGiaNhap()), s.getSoLuongTon(), status, "Xem"});
        }
    }
    
    private String dinhDangTien(NumberFormat f, BigDecimal n) {
        return n == null ? "—" : f.format(n);
    } 
    
    private void hienChiTietSanPham(SanPham s) {
        JPanel detail = new JPanel(new BorderLayout(18, 10));
        JLabel photo = new JLabel("Chưa có ảnh sản phẩm", SwingConstants.CENTER);
        photo.setPreferredSize(new Dimension(270, 220));
        photo.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230)));
        File imageFile = timAnhSanPham(s);
        if (imageFile != null) {
            ImageIcon source = new ImageIcon(imageFile.getAbsolutePath());
            Image scaled = source.getImage().getScaledInstance(260, 210, Image.SCALE_SMOOTH);
            photo.setText("");
            photo.setIcon(new ImageIcon(scaled));
        }
        JTextArea info = new JTextArea("Mã sản phẩm: " + s.getMaSP()
            + "\nTên sản phẩm: " + s.getTenSP()
            + "\nDanh mục: " + s.getTenDanhMuc()
            + "\nThuế: " + thongTinThue(s)
            + "\nGiá bán: " + s.getGiaBan()
            + "\nGiá nhập: " + s.getDonGiaNhap()
            + "\nTồn kho: " + s.getSoLuongTon()
            + "\nThông số kỹ thuật: " + (s.getThongSoKyThuat() == null ? "—" : s.getThongSoKyThuat()));
        info.setEditable(false);
        info.setOpaque(false);
        info.setFont(new Font("Arial", Font.PLAIN, 14));
        detail.add(photo, BorderLayout.WEST);
        detail.add(info, BorderLayout.CENTER);
        JButton choosePhoto = taoNut("Chọn / đổi ảnh sản phẩm", new Color(238,240,243), ink);
        
        choosePhoto.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Chọn ảnh cho " + s.getTenSP());

            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    String imagePath = luuAnhSanPham(
                        chooser.getSelectedFile(),
                        s.getMaSP()
                    );

                    controller.capNhatDuongDanAnh(s.getMaSP(), imagePath);
                    s.setDuongDanAnh(imagePath);

                    File savedImageFile = new File(imagePath);
                    ImageIcon source = new ImageIcon(savedImageFile.getAbsolutePath());
                    photo.setText("");
                    photo.setIcon(new ImageIcon(
                        source.getImage().getScaledInstance(
                            260, 210, Image.SCALE_SMOOTH
                        )
                    ));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Không lưu được ảnh",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });
        detail.add(choosePhoto, BorderLayout.SOUTH);
        JOptionPane.showMessageDialog(this, detail, "Chi tiết sản phẩm", JOptionPane.INFORMATION_MESSAGE);
    }

    private String thongTinThue(SanPham s) {
        if (s.getMaThue() == null || s.getMaThue().trim().isEmpty()) return "Chưa gán thuế";
        String rate = s.getPhanTramThue() == null ? "?" : s.getPhanTramThue().stripTrailingZeros().toPlainString();
        return s.getMaThue() + " - " + s.getTenThue() + " (" + rate + "%)";
    }

    private String thongTinThue(String[] category) {
        if (category.length < 5 || category[2] == null) return "Danh mục chưa gán thuế";
        return category[2] + " - " + category[3] + " (" + category[4] + "%)";
    }

    private void quanLyDanhMucVaThue() {
        try {
            cats = controller.getDanhMuc();
            List<Thue> taxes = controller.getThueApDung();
            if (taxes.isEmpty()) throw new IllegalStateException("CSDL chưa có mức thuế 8% hoặc 10%.");
            List<ThueLuaChon> taxOptions = new ArrayList<ThueLuaChon>();
            for (Thue t : taxes) taxOptions.add(new ThueLuaChon(t.getMaThue(), t.getTenThue(), t.getPhanTram()));
            String[] columns = {"Mã danh mục", "Tên danh mục", "Chọn thuế từ CSDL"};
            DefaultTableModel taxModel = new DefaultTableModel(columns, 0) {
                public boolean isCellEditable(int row, int column) { return column == 2; }
            };
            for (String[] d : cats) {
                ThueLuaChon selected = null;
                for (ThueLuaChon option : taxOptions) {
                    if (d[2] != null && d[2].equals(option.maThue)) { selected = option; break; }
                }
                if (selected == null && d[4] != null) {
                    BigDecimal currentRate = new BigDecimal(d[4]);
                    for (ThueLuaChon option : taxOptions)
                        if (currentRate.compareTo(option.phanTram) == 0) { selected = option; break; }
                }
                taxModel.addRow(new Object[]{d[0], d[1], selected});
            }
            JTable taxTable = new JTable(taxModel);
            JComboBox<ThueLuaChon> taxChoices = new JComboBox<ThueLuaChon>();
            for (ThueLuaChon option : taxOptions) taxChoices.addItem(option);
            taxTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(taxChoices));
            taxTable.setRowHeight(30);
            taxTable.getColumnModel().getColumn(0).setPreferredWidth(100);
            taxTable.getColumnModel().getColumn(1).setPreferredWidth(150);
            taxTable.getColumnModel().getColumn(2).setPreferredWidth(330);
            JPanel content = new JPanel(new BorderLayout(0, 8));
            content.add(new JLabel("Chọn thuế có sẵn trong CSDL cho từng danh mục (mã, tên và phần trăm thuế)."), BorderLayout.NORTH);
            content.add(new JScrollPane(taxTable), BorderLayout.CENTER);
            content.setPreferredSize(new Dimension(700, Math.min(360, 90 + cats.size() * 32)));
            int choice = JOptionPane.showConfirmDialog(this, content, "Quản lý danh mục và thuế",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) return;
            if (taxTable.isEditing()) taxTable.getCellEditor().stopCellEditing();

            Map<String, String> updatedTaxes = new LinkedHashMap<String, String>();
            for (int i = 0; i < cats.size(); i++) {
                String[] d = cats.get(i);
                ThueLuaChon selected = (ThueLuaChon) taxModel.getValueAt(i, 2);
                if (selected != null && !selected.maThue.equals(d[2])) updatedTaxes.put(d[0], selected.maThue);
            }
            for (Map.Entry<String, String> update : updatedTaxes.entrySet())
                controller.ganThueChoDanhMuc(update.getKey(), update.getValue());
            taiDanhSach();
            JOptionPane.showMessageDialog(this, "Đã cập nhật mức thuế.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể quản lý danh mục", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Chọn sản phẩm cần sửa trong bảng.", "Chưa chọn sản phẩm", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int row = table.convertRowIndexToModel(selectedRow);
        String maSP = String.valueOf(model.getValueAt(row, 0));
        SanPham current = null;
        for (SanPham product : all) if (maSP.equals(product.getMaSP())) { current = product; break; }
        if (current == null) return;
        try {
            List<String[]> suppliers = controller.getNhaCungCap();
            JComboBox<String> catBox = new JComboBox<String>();
            int selectedCategory = -1;
            for (int i = 0; i < cats.size(); i++) {
                String[] d = cats.get(i);
                catBox.addItem(d[0] + " | " + d[1]);
                if (d[0].equals(current.getMaDM())) selectedCategory = i;
            }
            JComboBox<String> supBox = new JComboBox<String>();
            int selectedSupplier = -1;
            for (int i = 0; i < suppliers.size(); i++) {
                String[] n = suppliers.get(i);
                supBox.addItem(n[0] + " | " + n[1]);
                if (n[0].equals(current.getMaNCC())) selectedSupplier = i;
            }
            catBox.setSelectedIndex(selectedCategory);
            supBox.setSelectedIndex(selectedSupplier);
            JTextField name = new JTextField(current.getTenSP());
            JTextField cost = new JTextField(current.getDonGiaNhap().toPlainString());
            JTextField qty = new JTextField(String.valueOf(current.getSoLuongTon()));
            JTextField spec = new JTextField(current.getThongSoKyThuat() == null ? "" : current.getThongSoKyThuat());
            JCheckBox active = new JCheckBox("Đang kinh doanh", current.isTrangThaiSanPham());
            JLabel taxInfo = new JLabel(catBox.getSelectedIndex() < 0 ? "Danh mục chưa gán thuế" : thongTinThue(cats.get(catBox.getSelectedIndex())));
            catBox.addActionListener(e -> {
                int index = catBox.getSelectedIndex();
                taxInfo.setText(index < 0 ? "Danh mục chưa gán thuế" : thongTinThue(cats.get(index)));
            });
            JPanel form = new JPanel(new GridLayout(0, 2, 8, 6));
            form.add(new JLabel("Mã sản phẩm")); form.add(new JLabel(current.getMaSP()));
            form.add(new JLabel("Tên sản phẩm *")); form.add(name);
            form.add(new JLabel("Danh mục *")); form.add(catBox);
            form.add(new JLabel("Thuế theo danh mục")); form.add(taxInfo);
            form.add(new JLabel("Giá nhập *")); form.add(cost);
            form.add(new JLabel("Số lượng tồn *")); form.add(qty);
            form.add(new JLabel("Nhà cung cấp *")); form.add(supBox);
            form.add(new JLabel("Thông số kỹ thuật")); form.add(spec);
            form.add(new JLabel("Trạng thái")); form.add(active);
            if (JOptionPane.showConfirmDialog(this, form, "Sửa sản phẩm", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
            if (catBox.getSelectedIndex() < 0 || supBox.getSelectedIndex() < 0 || name.getText().trim().isEmpty())
                throw new IllegalArgumentException("Vui lòng nhập tên và chọn danh mục, nhà cung cấp.");
            BigDecimal inputCost = new BigDecimal(cost.getText().trim());
            int stock = Integer.parseInt(qty.getText().trim());
            SanPham updated = new SanPham(current.getMaSP(), name.getText().trim(), inputCost, stock,
                    spec.getText().trim(), active.isSelected(), null,
                    cats.get(catBox.getSelectedIndex())[0], suppliers.get(supBox.getSelectedIndex())[0]);
            updated.setDuongDanAnh(current.getDuongDanAnh());
            controller.capNhat(updated);
            JOptionPane.showMessageDialog(this, "Đã cập nhật sản phẩm và thuế theo danh mục.");
            taiDanhSach();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Không thể sửa sản phẩm", JOptionPane.ERROR_MESSAGE);
        }
    }

    private File timAnhSanPham(SanPham s) {
        if (s.getDuongDanAnh() == null
                || s.getDuongDanAnh().trim().isEmpty()) {
            return null;
        }

        File image = new File(s.getDuongDanAnh());

        return image.isFile() ? image : null;
    }
    
    private void themSanPham() {
        try {
            JComboBox<String> catsBox = new JComboBox<String>();
            for (String[] d : cats) 
                catsBox.addItem(d[0] + " | " + d[1]);
            List<String[]> suppliers = controller.getNhaCungCap();
            JComboBox<String> supBox = new JComboBox<String>();
            for (String[] n : suppliers) 
                supBox.addItem(n[0] + " | " + n[1]);

            JTextField code = new JTextField("Chọn danh mục để sinh mã");
            code.setEditable(false);
            JTextField name = taoOCoGoiY("Nhập tên sản phẩm");
            JTextField cost = taoOCoGoiY("Ví dụ: 2500000");
            JTextField qty = taoOCoGoiY("Nhập số lượng tồn (từ 0 trở lên)");
            JTextField spec = taoOCoGoiY("Nhập thông số kỹ thuật");
            JLabel taxInfo = new JLabel("Chọn danh mục để xem thuế áp dụng");
            JLabel nameError = taoNhanLoi(), costError = taoNhanLoi(), qtyError = taoNhanLoi(), codeError = taoNhanLoi();
            JLabel imageLabel = new JLabel("Chưa chọn ảnh");
            final File[] selectedImage = new File[1];
            JButton chooseImage = taoNut("Chọn ảnh...", new Color(238,240,243), ink);
            chooseImage.addActionListener(e -> {
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Chọn ảnh sản phẩm");
                if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    selectedImage[0] = chooser.getSelectedFile();
                    imageLabel.setText(selectedImage[0].getName());
                }
            });

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 5));
            form.add(new JLabel("Danh mục * (chọn trước)")); form.add(catsBox);
            form.add(new JLabel("Thuế theo danh mục")); form.add(taxInfo);
            form.add(new JLabel("Mã sản phẩm (tự sinh)")); form.add(code);
            form.add(new JLabel("Tên sản phẩm *")); form.add(name);
            form.add(new JLabel("")); form.add(nameError);
            form.add(new JLabel("Giá nhập *")); form.add(cost);
            form.add(new JLabel("")); form.add(costError);
            form.add(new JLabel("Số lượng tồn *")); form.add(qty);
            form.add(new JLabel("")); form.add(qtyError);
            form.add(new JLabel("Nhà cung cấp *")); form.add(supBox);
            form.add(new JLabel("Thông số kỹ thuật")); form.add(spec);
            form.add(new JLabel("Ảnh sản phẩm"));
            JPanel imagePicker = new JPanel(new BorderLayout(8,0));
            imagePicker.add(chooseImage, BorderLayout.WEST); imagePicker.add(imageLabel, BorderLayout.CENTER);
            form.add(imagePicker);
            JCheckBox active = new JCheckBox("Đang kinh doanh", true);
            form.add(new JLabel("Trạng thái"));
            form.add(active);

            catsBox.setSelectedIndex(-1);
            supBox.setSelectedIndex(-1);
            code.setEnabled(false); name.setEnabled(false); cost.setEnabled(false); qty.setEnabled(false);
            spec.setEnabled(false); supBox.setEnabled(false); active.setEnabled(false); chooseImage.setEnabled(false);
            catsBox.addActionListener(e -> {
                boolean selected = catsBox.getSelectedIndex() >= 0;
                code.setEnabled(selected); name.setEnabled(selected); cost.setEnabled(selected); qty.setEnabled(selected);
                spec.setEnabled(selected); supBox.setEnabled(selected); active.setEnabled(selected); chooseImage.setEnabled(selected);
                if (selected) {
                    try {
                        String[] selectedCategory = cats.get(catsBox.getSelectedIndex());
                        String maDM = selectedCategory[0];
                        taxInfo.setText(thongTinThue(selectedCategory));
                        code.setText(phatSinhMaSanPhamTheoDanhMuc(maDM));
                        codeError.setText(" ");
                    } catch (Exception ex) { code.setText(""); codeError.setText("Không sinh được mã: " + ex.getMessage()); }
                } else {
                    taxInfo.setText("Chọn danh mục để xem thuế áp dụng");
                }
            });

            Runnable validate = () -> {
                String n = layGiaTriNhap(name, "Nhập tên sản phẩm");
                String c = layGiaTriNhap(cost, "Ví dụ: 2500000");
                String q = layGiaTriNhap(qty, "Nhập số lượng tồn (từ 0 trở lên)");
                nameError.setText(n.trim().isEmpty() ? "Tên sản phẩm không được để trống." : " ");
                try { if (c.isEmpty()) throw new NumberFormatException(); if (new BigDecimal(c).signum() <= 0) throw new NumberFormatException(); costError.setText(" "); }
                catch (Exception ex) { costError.setText(c.isEmpty() ? "Nhập giá nhập lớn hơn 0." : "Giá nhập phải là số lớn hơn 0."); }
                try { if (q.isEmpty()) throw new NumberFormatException(); if (Integer.parseInt(q) < 0) throw new NumberFormatException(); qtyError.setText(" "); }
                catch (Exception ex) { qtyError.setText(q.isEmpty() ? "Nhập số nguyên từ 0 trở lên." : "Số lượng phải là số nguyên từ 0 trở lên."); }
            };
            themKiemTraTrucTiep(name, validate); themKiemTraTrucTiep(cost, validate); themKiemTraTrucTiep(qty, validate);

            if (cats.isEmpty() || suppliers.isEmpty()) 
                throw new IllegalStateException("Cần có danh mục và nhà cung cấp trong CSDL trước khi thêm sản phẩm.");

            if (JOptionPane.showConfirmDialog(this, form, "Thêm sản phẩm", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION)
                return;

            validate.run();
            if (catsBox.getSelectedIndex() < 0 || supBox.getSelectedIndex() < 0
                    || !nameError.getText().isBlank() && !nameError.getText().equals(" ")
                    || !costError.getText().isBlank() && !costError.getText().equals(" ")
                    || !qtyError.getText().isBlank() && !qtyError.getText().equals(" ")) {
                JOptionPane.showMessageDialog(this, "Vui lòng sửa các thông tin đang báo lỗi.", "Dữ liệu chưa hợp lệ", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String dm = catsBox.getSelectedItem().toString(), ncc = supBox.getSelectedItem().toString();
            String ma = code.getText().trim();
            ////////////////////////////////
            SanPham s = new SanPham(
            	    ma,
            	    layGiaTriNhap(name, "Nhập tên sản phẩm").trim(),
            	    new BigDecimal(layGiaTriNhap(cost, "Ví dụ: 2500000")),
            	    Integer.parseInt(layGiaTriNhap(qty, "Nhập số lượng tồn (từ 0 trở lên)")),
            	    layGiaTriNhap(spec, "Nhập thông số kỹ thuật").trim(),
            	    active.isSelected(),
            	    null,
            	    dm.split(" \\|")[0],
            	    ncc.split(" \\|")[0]
            	);

            	if (selectedImage[0] != null) {
            	    String imagePath = luuAnhSanPham(selectedImage[0], ma);
            	    s.setDuongDanAnh(imagePath);
            	}

            	controller.themSanPham(s);
            	/////////////////////////////
            String message = "Đã thêm sản phẩm. Giá bán được tính theo tỷ lệ lợi nhuận danh mục.";
            if (selectedImage[0] != null) {
                try { luuAnhSanPham(selectedImage[0], ma); }
                catch (Exception imageError) { message += "\nKhông lưu được ảnh: " + imageError.getMessage(); }
            }
            JOptionPane.showMessageDialog(this, message);
            taiDanhSach();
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
                if (field.getText().equals(hint)) { field.setText(""); field.setForeground(ink); }
            }
            public void focusLost(java.awt.event.FocusEvent e) {
                if (field.getText().isBlank()) { field.setText(hint); field.setForeground(new Color(145,95,48)); }
            }
        });
        return field;
    }

    private String layGiaTriNhap(JTextField field, String hint) { return field.getText().equals(hint) ? "" : field.getText(); }

    private JLabel taoNhanLoi() { JLabel label = new JLabel(" "); label.setForeground(new Color(178,63,48)); label.setFont(new Font("Arial",Font.PLAIN,11)); return label; }

    private void themKiemTraTrucTiep(JTextField field, Runnable validation) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { validation.run(); }
            public void removeUpdate(DocumentEvent e) { validation.run(); }
            public void changedUpdate(DocumentEvent e) { validation.run(); }
        });
    }

    private String phatSinhMaSanPhamTheoDanhMuc(String maDM) throws Exception {
        Map<String,String> prefixes = new HashMap<String,String>();
        prefixes.put("DM001","TL"); prefixes.put("DM002","MG"); prefixes.put("DM003","GD");
        prefixes.put("DM004","ML"); prefixes.put("DM005","DT"); prefixes.put("DM006","PK");
        String prefix = prefixes.get(maDM);
        if (prefix == null) {
            String normalized = maDM.replaceAll("[^A-Za-z0-9]", "").toUpperCase(Locale.ROOT);
            prefix = (normalized + "XX").substring(0, 2);
        }
        int max = 0;
        for (SanPham product : controller.getAll()) {
            String code = product.getMaSP();
            if (code != null && code.startsWith(prefix) && code.length() > 2) {
                try { max = Math.max(max, Integer.parseInt(code.substring(2))); } catch (NumberFormatException ignored) { }
            }
        }
        return prefix + String.format(Locale.ROOT, "%05d", max + 1);
    }

    private String luuAnhSanPham(File source, String maSP) throws Exception {
        String extension = source.getName().lastIndexOf('.') >= 0
            ? source.getName().substring(source.getName().lastIndexOf('.'))
            : ".png";

        File folder = new File("images", "products");

        if (!folder.exists() && !folder.mkdirs()) {
            throw new IllegalStateException(
                "Không tạo được thư mục ảnh sản phẩm."
            );
        }

        File destination = new File(folder, maSP + extension);

        Files.copy(
            source.toPath(),
            destination.toPath(),
            StandardCopyOption.REPLACE_EXISTING
        );

        return "images/products/" + maSP + extension;
    }
    
    private class BoChinhSuaNutXemSanPham extends AbstractCellEditor implements TableCellEditor { 
        public Object getCellEditorValue() {
            return "Xem";
        } 
        
        public Component getTableCellEditorComponent(JTable t, Object value, boolean selected, int row, int column) {
            int i = t.convertRowIndexToModel(row);
            if (i >= 0 && i < all.size()) 
                hienChiTietSanPham(all.get(i));
                
            SwingUtilities.invokeLater(() -> fireEditingStopped());
            return new JLabel("Xem");
        }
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
                setBackground(r % 2 == 0
                        ? Color.WHITE
                        : new Color(238, 240, 243));
                // Nếu chưa chọn thì dùng màu nền xen kẽ
            }

            setForeground(Color.BLACK);
            // Luôn giữ màu chữ đen, kể cả khi chọn dòng
            
            return this;
        }
    }
}


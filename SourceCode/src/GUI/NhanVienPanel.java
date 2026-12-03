package GUI;

import Controller.NhanVienController;
import Entity.NhanVien;
import Entity.TaiKhoan;
import Entity.ThongTinTaiKhoanMoi;
import Entity.VaiTro;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Employee list, account creation, and checkbox filters in one screen. */
public class NhanVienPanel extends JPanel {
    private static final Color BACKGROUND = new Color(247, 248, 250);
    private static final Color CYAN_HEADER = new Color(215, 244, 248);
    private static final Color GREEN = new Color(101, 211, 42);
    private static final Color TEXT = new Color(45, 45, 45);
    private static final String SEARCH_PROMPT = "Tìm mã, tên, SĐT, email hoặc tài khoản";
    private boolean searchPromptActive = true;

    private final NhanVienController controller = new NhanVienController();
    private final JTextField timKiem = new JTextField(24);
    private final JCheckBox locQuanLy = new JCheckBox("Quản lý");
    private final JCheckBox locBanHang = new JCheckBox("Bán hàng");
    private final JCheckBox locCSKH = new JCheckBox("Chăm sóc");
    private final JCheckBox locDangLam = new JCheckBox("Đang làm", true);
    private final JCheckBox locDaNghi = new JCheckBox("Đã nghỉ");
    private final JLabel thongTinLoc = new JLabel("Đang áp dụng: Trạng thái Đang làm");

    private final JTextField ma = new JTextField(12);
    private final JTextField hoTen = new JTextField(16);
    private final JTextField ngaySinh = new JTextField("01/01/2000", 10);
    private final JTextField sdt = new JTextField(12);
    private final JTextField email = new JTextField(18);
    private final JTextField diaChi = new JTextField(18);
    private final JTextField ngayVaoLam = new JTextField(DatePickerDialog.dinhDang(LocalDate.now()), 10);
    private final JTextField username = new JTextField(14);
    private final JPasswordField password = new JPasswordField(14);
    private final JComboBox<VaiTro> vaiTro = new JComboBox<>(VaiTro.values());
    private final Map<JComponent, JLabel> loiTheoTruong = new IdentityHashMap<>();

    private final JPanel formCard = new JPanel(new BorderLayout(8, 8));
    private final JLabel formTitle = new JLabel("Thông tin nhân viên và tài khoản");
    private final JButton btnLuu = new JButton("Lưu nhân viên");
    private final JButton btnCapNhat = new JButton("Cập nhật");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Mã NV", "Họ tên", "Tên tài khoản", "Vai trò", "SĐT", "Trạng thái", "Chi tiết"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);

    private List<NhanVien> danhSachDangHienThi = new ArrayList<>();
    private NhanVien nhanVienDangSua;
    private boolean dangThemMoi;

    public NhanVienPanel() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(8, 4, 8, 4));
        setBackground(BACKGROUND);

        timKiem.setText(SEARCH_PROMPT);
        timKiem.setForeground(new Color(125, 130, 138));
        timKiem.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent event) {
                if (searchPromptActive) {
                    timKiem.setText("");
                    timKiem.setForeground(TEXT);
                    searchPromptActive = false;
                }
            }
            @Override public void focusLost(java.awt.event.FocusEvent event) {
                if (timKiem.getText().trim().isEmpty()) {
                    searchPromptActive = true;
                    timKiem.setText(SEARCH_PROMPT);
                    timKiem.setForeground(new Color(125, 130, 138));
                }
            }
        });
        locQuanLy.setForeground(TEXT);
        locBanHang.setForeground(TEXT);
        locCSKH.setForeground(TEXT);
        locDangLam.setForeground(TEXT);
        locDaNghi.setForeground(TEXT);

        add(taoKhuVucBoLoc(), BorderLayout.NORTH);
        add(taoKhuVucDanhSach(), BorderLayout.CENTER);

        ma.setEditable(false);
        username.setEditable(false);
        password.setEditable(false);
        caiDatBang();
        caiDatSuKien();
        xoaForm();
        taiDanhSach();
    }

    private JPanel taoKhuVucBoLoc() {
        JPanel khuVuc = new JPanel(new BorderLayout(0, 10));
        khuVuc.setOpaque(false);

        JPanel hangTimKiem = ThanhTimKiem.tao(timKiem,
                "Tìm mã, tên, SĐT, email hoặc tài khoản", this::apDungBoLoc);

        JPanel boLoc = new JPanel(new BorderLayout(8, 6));
        boLoc.setOpaque(false);
        JLabel tieuDe = new JLabel("Bộ lọc");
        tieuDe.setFont(new Font("Arial", Font.BOLD, 16));
        JPanel nhomLoc = new JPanel(new GridLayout(1, 2, 20, 0));
        nhomLoc.setOpaque(false);
        nhomLoc.add(taoNhomTich("Vai trò", locQuanLy, locBanHang, locCSKH));
        nhomLoc.add(taoNhomTich("Trạng thái", locDangLam, locDaNghi));

        JPanel hanhDongLoc = new JPanel(new BorderLayout());
        hanhDongLoc.setOpaque(false);
        thongTinLoc.setFont(new Font("Arial", Font.PLAIN, 11));
        hanhDongLoc.add(thongTinLoc, BorderLayout.WEST);
        JPanel nutLoc = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nutLoc.setOpaque(false);
        JButton btnXoaLoc = new JButton("Xóa lọc");
        JButton btnApDung = new JButton("Áp dụng");
        btnApDung.setBackground(GREEN);
        btnApDung.setForeground(Color.WHITE);
        btnApDung.setOpaque(true);
        btnApDung.setBorderPainted(false);
        btnApDung.setFocusPainted(false);
        btnApDung.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nutLoc.add(btnXoaLoc);
        nutLoc.add(btnApDung);
        hanhDongLoc.add(nutLoc, BorderLayout.EAST);

        boLoc.add(tieuDe, BorderLayout.NORTH);
        boLoc.add(nhomLoc, BorderLayout.CENTER);
        boLoc.add(hanhDongLoc, BorderLayout.SOUTH);
        khuVuc.add(hangTimKiem, BorderLayout.NORTH);
        khuVuc.add(boLoc, BorderLayout.CENTER);

        btnApDung.addActionListener(e -> apDungBoLoc());
        btnXoaLoc.addActionListener(e -> {
            searchPromptActive = true;
            timKiem.setText(SEARCH_PROMPT);
            timKiem.setForeground(new Color(125, 130, 138));
            locQuanLy.setSelected(false);
            locBanHang.setSelected(false);
            locCSKH.setSelected(false);
            locDangLam.setSelected(true);
            locDaNghi.setSelected(true);
            apDungBoLoc();
        });
        return khuVuc;
    }

    private JPanel taoNhomTich(String ten, JCheckBox... checks) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        panel.setOpaque(false);
        javax.swing.border.TitledBorder border = BorderFactory.createTitledBorder(ten);
        border.setTitleColor(TEXT);
        panel.setBorder(border);
        for (JCheckBox check : checks) {
            check.setOpaque(false);
            panel.add(check);
        }
        return panel;
    }

    private JPanel taoKhuVucDanhSach() {
        JPanel khuVuc = new JPanel(new BorderLayout(0, 10));
        khuVuc.setOpaque(false);

        JPanel tieuDe = new JPanel(new BorderLayout());
        tieuDe.setOpaque(false);
        JLabel nhan = new JLabel("Quản lý nhân viên");
        nhan.setForeground(TEXT);
        nhan.setFont(new Font("Arial", Font.BOLD, 20));
        JButton btnThem = new JButton("＋ Thêm nhân viên");
        btnThem.setBackground(GREEN);
        btnThem.setForeground(Color.WHITE);
        btnThem.setOpaque(true);
        btnThem.setBorderPainted(false);
        btnThem.setFocusPainted(false);
        btnThem.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tieuDe.add(nhan, BorderLayout.WEST);
        tieuDe.add(btnThem, BorderLayout.EAST);

        taoForm();
        JScrollPane bangCuon = new JScrollPane(table);
        bangCuon.setBorder(BorderFactory.createEmptyBorder());
        bangCuon.getViewport().setBackground(Color.WHITE);

        JPanel noiDung = new JPanel(new BorderLayout(0, 9));
        noiDung.setOpaque(false);
        noiDung.add(tieuDe, BorderLayout.NORTH);
        noiDung.add(formCard, BorderLayout.CENTER);
        khuVuc.add(noiDung, BorderLayout.NORTH);
        khuVuc.add(bangCuon, BorderLayout.CENTER);

        btnThem.addActionListener(e -> hienFormThem());
        return khuVuc;
    }

    private void taoForm() {
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                new EmptyBorder(10, 12, 10, 12)));
        formCard.setBackground(Color.WHITE);

        JPanel fields = new JPanel(new GridLayout(0, 3, 8, 7));
        fields.setOpaque(false);
        addField(fields, "Mã NV", ma,
                "Tự sinh theo năm vào làm khi lưu.", null);
        addField(fields, "Họ tên", hoTen,
                "*",
                () -> required(hoTen.getText(), "Vui lòng nhập họ tên."));
        addField(fields, "Ngày sinh", ngaySinh,
                "Định dạng dd/MM/yyyy; nhân viên từ 18 tuổi.",
                () -> validateNgaySinh(ngaySinh));
        addField(fields, "Điện thoại", sdt,
                "Bắt buộc; 10 số, bắt đầu bằng 0 và không trùng.",
                this::validateDienThoai);
        addField(fields, "Email", email,
                "Bắt buộc; đúng dạng email và không trùng.",
                this::validateEmail);
        addField(fields, "Địa chỉ", diaChi, "Không bắt buộc.", null);
        addField(fields, "Ngày vào làm", ngayVaoLam,
                "Định dạng dd/MM/yyyy; không được ở tương lai.",
                this::validateNgayVaoLam);
        addField(fields, "Tên tài khoản", username,
                "Tự sinh theo mã nhân viên khi lưu.", null);
        addField(fields, "Mật khẩu", password,
                "Tự sinh theo tên đăng nhập + @123 khi lưu.", null);
        addField(fields, "Vai trò", vaiTro,
                "Chọn quyền truy cập của nhân viên.", null);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton btnHuy = new JButton("Đóng");
        btnLuu.setBackground(GREEN);
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setFocusPainted(false);
        actions.add(btnHuy);
        actions.add(btnCapNhat);
        actions.add(btnLuu);

        JPanel noiDung = new JPanel(new BorderLayout(0, 8));
        noiDung.setOpaque(false);
        formTitle.setFont(new Font("Arial", Font.BOLD, 14));
        noiDung.add(formTitle, BorderLayout.NORTH);
        noiDung.add(fields, BorderLayout.CENTER);
        noiDung.add(actions, BorderLayout.SOUTH);
        formCard.add(noiDung, BorderLayout.CENTER);
        formCard.setVisible(false);

        btnLuu.addActionListener(e -> them());
        btnCapNhat.addActionListener(e -> capNhat());
        btnHuy.addActionListener(e -> dongForm());
    }

    private void addField(JPanel panel, String title, JComponent field, String hint, Supplier<String> validator) {
        JPanel group = new JPanel();
        group.setOpaque(false);
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(title);
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 27));
        JComponent fieldControl = field;
        if (field == ngaySinh || field == ngayVaoLam) {
            fieldControl = DatePickerDialog.taoONgay(this, (JTextField) field);
            fieldControl.setAlignmentX(Component.LEFT_ALIGNMENT);
            fieldControl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        }

        JLabel note = new JLabel(" ");
        note.setFont(new Font("Arial", Font.PLAIN, 10));
        note.setForeground(new Color(105, 110, 118));
        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel error = new JLabel(" ");
        error.setFont(new Font("Arial", Font.BOLD, 10));
        error.setForeground(new Color(205, 35, 45));
        error.setAlignmentX(Component.LEFT_ALIGNMENT);
        loiTheoTruong.put(field, error);

        group.add(label);
        group.add(Box.createVerticalStrut(2));
        group.add(fieldControl);
        group.add(note);
        group.add(error);
        panel.add(group);

        if (validator != null) {
            note.setText(wrapLabel(hint));
            JTextField textField = (JTextField) field;
            textField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                private void validateNow() { capNhatLoi(field, validator.get()); }
                public void insertUpdate(javax.swing.event.DocumentEvent e) { validateNow(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { validateNow(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { validateNow(); }
            });
            field.addFocusListener(new java.awt.event.FocusAdapter() {
                @Override public void focusLost(java.awt.event.FocusEvent e) {
                    capNhatLoi(field, validator.get());
                    if (field == sdt || field == email) kiemTraTrungLap(false);
                }
            });
        } else {
            note.setText(wrapLabel(hint));
        }
    }

    private String required(String value, String message) {
        return value == null || value.trim().isEmpty() ? message : "";
    }

    private String validateNgaySinh(JTextField field) {
        try {
            LocalDate date = DatePickerDialog.docNgay(field.getText());
            if (date.isAfter(LocalDate.now())) return "Ngày sinh không được ở tương lai.";
            if (java.time.Period.between(date, LocalDate.now()).getYears() < 18) return "Nhân viên phải từ 18 tuổi.";
            return "";
        } catch (Exception ex) { return "Nhập ngày theo dạng dd/MM/yyyy."; }
    }

    private String validateNgayVaoLam() {
        try {
            LocalDate date = DatePickerDialog.docNgay(ngayVaoLam.getText());
            return date.isAfter(LocalDate.now()) ? "Ngày vào làm không được ở tương lai." : "";
        } catch (Exception ex) { return "Nhập ngày theo dạng dd/MM/yyyy."; }
    }

    private String validateDienThoai() {
        String value = sdt.getText().trim();
        if (value.isEmpty()) return "Vui lòng nhập số điện thoại.";
        return value.matches("0[0-9]{9}") ? "" : "Số điện thoại phải có 10 số và bắt đầu bằng 0.";
    }

    private String validateEmail() {
        String value = email.getText().trim();
        if (value.isEmpty()) return "Vui lòng nhập email.";
        return value.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$") ? "" : "Email chưa đúng định dạng.";
    }

    private void capNhatLoi(JComponent field, String message) {
        JLabel error = loiTheoTruong.get(field);
        if (error == null) return;
        error.setText(message == null || message.isEmpty() ? " " : wrapLabel(message));
        error.setToolTipText(message);
        field.setBorder(message == null || message.isEmpty()
                ? UIManager.getBorder("TextField.border")
                : BorderFactory.createLineBorder(new Color(205, 35, 45)));
    }

    private String wrapLabel(String text) {
        return "<html><body style='width:210px'>" + text + "</body></html>";
    }

    private boolean kiemTraForm() {
        boolean valid = true;
        Map<JComponent, Supplier<String>> validators = new IdentityHashMap<>();
        validators.put(hoTen, () -> required(hoTen.getText(), "Vui lòng nhập họ tên."));
        validators.put(ngaySinh, () -> validateNgaySinh(ngaySinh));
        validators.put(sdt, this::validateDienThoai);
        validators.put(email, this::validateEmail);
        validators.put(ngayVaoLam, this::validateNgayVaoLam);
        for (Map.Entry<JComponent, Supplier<String>> entry : validators.entrySet()) {
            String message = entry.getValue().get();
            capNhatLoi(entry.getKey(), message);
            if (!message.isEmpty()) valid = false;
        }
        if (!kiemTraTrungLap(true)) valid = false;
        return valid;
    }

    /** Kiểm tra trùng SĐT/email khi rời ô hoặc trước khi lưu để hiện lỗi ngay dưới trường. */
    private boolean kiemTraTrungLap(boolean force) {
        String phoneError = validateDienThoai();
        String emailError = validateEmail();
        if (!phoneError.isEmpty() || !emailError.isEmpty()) return true;
        try {
            boolean duplicate = dangThemMoi
                    ? controller.kiemTraTrung(sdt.getText().trim(), email.getText().trim())
                    : nhanVienDangSua != null && controller.kiemTraTrung(
                            sdt.getText().trim(), email.getText().trim(), nhanVienDangSua.getMaNV());
            if (duplicate) {
                String message = "Số điện thoại hoặc email đã được nhân viên khác sử dụng.";
                capNhatLoi(sdt, message);
                capNhatLoi(email, message);
                return false;
            }
            return true;
        } catch (Exception ex) {
            String message = "Chưa kiểm tra được trùng lặp. Hãy kiểm tra kết nối cơ sở dữ liệu.";
            capNhatLoi(sdt, message);
            capNhatLoi(email, message);
            return !force;
        }
    }

    private void caiDatBang() {
        table.setRowHeight(34);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(CYAN_HEADER);
        table.getTableHeader().setForeground(TEXT);
        table.setGridColor(new Color(235, 238, 241));
        table.setShowVerticalLines(false);
        DefaultTableCellRenderer chiTiet = new DefaultTableCellRenderer();
        chiTiet.setHorizontalAlignment(SwingConstants.CENTER);
        chiTiet.setForeground(new Color(45, 95, 220));
        table.getColumnModel().getColumn(6).setCellRenderer(chiTiet);
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(95);
        table.getColumnModel().getColumn(5).setPreferredWidth(85);
        table.getColumnModel().getColumn(6).setPreferredWidth(60);
    }

    private void caiDatSuKien() {
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent event) {
                int row = table.rowAtPoint(event.getPoint());
                int column = table.columnAtPoint(event.getPoint());
                if (row >= 0 && column == 6) hienFormChiTiet(row);
            }
        });
    }

    private void apDungBoLoc() {
        try {
            List<NhanVien> all = controller.getAll();
            danhSachDangHienThi = new ArrayList<>();
            String query = searchPromptActive ? "" : timKiem.getText().trim().toLowerCase(Locale.ROOT);
            boolean coLocVaiTro = locQuanLy.isSelected() || locBanHang.isSelected() || locCSKH.isSelected();
            boolean coLocTrangThai = locDangLam.isSelected() || locDaNghi.isSelected();

            for (NhanVien nv : all) {
                TaiKhoan tk = nv.getTaiKhoan();
                VaiTro role = tk == null ? null : tk.getVaiTro();
                if (coLocVaiTro && !vaiTroDuocChon(role)) continue;
                if (coLocTrangThai && !((nv.isDangLam() && locDangLam.isSelected())
                        || (!nv.isDangLam() && locDaNghi.isSelected()))) continue;
                if (!query.isEmpty() && !khopTuKhoa(nv, tk, query)) continue;
                danhSachDangHienThi.add(nv);
            }

            model.setRowCount(0);
            for (NhanVien nv : danhSachDangHienThi) {
                TaiKhoan tk = nv.getTaiKhoan();
                model.addRow(new Object[]{nv.getMaNV(), nv.getHoTen(),
                        tk == null ? "" : tk.getTenDangNhap(), tenVaiTro(tk), nv.getSoDienThoai(),
                        nv.isDangLam() ? "Đang làm" : "Đã nghỉ", "Chi tiết"});
            }
            capNhatThongTinLoc(query);
        } catch (Exception ex) {
            baoLoi(ex);
        }
    }

    private boolean vaiTroDuocChon(VaiTro role) {
        return (role == VaiTro.QUAN_LY && locQuanLy.isSelected())
                || (role == VaiTro.NHAN_VIEN && locBanHang.isSelected())
                || (role == VaiTro.CSKH && locCSKH.isSelected());
    }

    private String tenVaiTro(TaiKhoan tk) {
        if (tk == null || tk.getVaiTro() == null) return "";
        return tk.getVaiTro() == VaiTro.CSKH ? "Chăm sóc" : tk.getVaiTro().getTenHienThi();
    }

    private boolean khopTuKhoa(NhanVien nv, TaiKhoan tk, String query) {
        return chua(nv.getMaNV(), query) || chua(nv.getHoTen(), query) || chua(nv.getSoDienThoai(), query)
                || chua(nv.getEmail(), query) || (tk != null && chua(tk.getTenDangNhap(), query));
    }

    private boolean chua(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private void capNhatThongTinLoc(String query) {
        List<String> active = new ArrayList<>();
        List<String> roles = new ArrayList<>();
        if (locQuanLy.isSelected()) roles.add("Quản lý");
        if (locBanHang.isSelected()) roles.add("Bán hàng");
        if (locCSKH.isSelected()) roles.add("Chăm sóc");
        if (!roles.isEmpty()) active.add("Vai trò: " + String.join(", ", roles));

        if (locDangLam.isSelected() && locDaNghi.isSelected()) {
            active.add("Trạng thái: Đang làm, Đã nghỉ");
        } else if (locDangLam.isSelected()) {
            active.add("Trạng thái: Đang làm");
        } else if (locDaNghi.isSelected()) {
            active.add("Trạng thái: Đã nghỉ");
        }
        if (!query.isEmpty()) active.add("Từ khóa: " + query);

        String values = active.isEmpty() ? "Tất cả nhân viên" : String.join(" · ", active);
        thongTinLoc.setText("<html><b>Đang áp dụng:</b> " + values + "</html>");
    }

    private void taiDanhSach() { apDungBoLoc(); }

    private void hienFormThem() {
        dangThemMoi = true;
        nhanVienDangSua = null;
        resetFormFields();
        formTitle.setText("Thêm nhân viên và tài khoản");
        btnLuu.setVisible(true);
        btnCapNhat.setVisible(false);
        formCard.setVisible(true);
        revalidate();
    }

    private void hienFormChiTiet(int row) {
        if (row < 0 || row >= danhSachDangHienThi.size()) return;
        try {
            nhanVienDangSua = danhSachDangHienThi.get(row);
            dangThemMoi = false;
            napForm(nhanVienDangSua);
            formTitle.setText("Chi tiết nhân viên và tài khoản");
            btnLuu.setVisible(false);
            btnCapNhat.setVisible(true);
            formCard.setVisible(true);
            revalidate();
            repaint();
        } catch (Exception ex) {
            baoLoi(ex);
        }
    }

    private NhanVien docForm(boolean isNew) {
        NhanVien nv = new NhanVien();
        if (!isNew && nhanVienDangSua != null) {
            nv.setMaNV(nhanVienDangSua.getMaNV());
            nv.setDangLam(nhanVienDangSua.isDangLam());
        }
        nv.setHoTen(hoTen.getText());
        nv.setNgaySinh(DatePickerDialog.docNgay(ngaySinh.getText()));
        nv.setDiaChi(diaChi.getText());
        nv.setNgayVaoLam(DatePickerDialog.docNgay(ngayVaoLam.getText()));
        nv.setSoDienThoai(sdt.getText());
        nv.setEmail(email.getText());
        if (!isNew && nhanVienDangSua != null && nhanVienDangSua.getTaiKhoan() != null) {
            nv.setTaiKhoan(new TaiKhoan(username.getText(), "********", nv,
                    (VaiTro) vaiTro.getSelectedItem(), "Hoạt động"));
        }
        return nv;
    }

    private void them() {
        try {
            if (!kiemTraForm()) return;
            NhanVien nv = docForm(true);
            ThongTinTaiKhoanMoi creds = controller.themNhanVien(nv, (VaiTro) vaiTro.getSelectedItem());
            JTextArea details = new JTextArea("Đã thêm nhân viên thành công.\n\nMã nhân viên: "
                    + creds.getMaNV() + "\nTên đăng nhập: " + creds.getTenDangNhap()
                    + "\nMật khẩu khởi tạo: " + creds.getMatKhau()
                    + "\n\nHãy lưu lại mật khẩu này; hệ thống chỉ hiển thị một lần.", 6, 42);
            details.setEditable(false);
            details.setLineWrap(true);
            details.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(this, details, "Thông tin đăng nhập mới", JOptionPane.INFORMATION_MESSAGE);
            dongForm();
            taiDanhSach();
        } catch (Exception ex) {
            baoLoi(ex);
        }
    }

    private void capNhat() {
        try {
            if (!kiemTraForm()) return;
            NhanVien nv = docForm(false);
            if (controller.capNhat(nv)) {
                JOptionPane.showMessageDialog(this, "Đã cập nhật nhân viên.");
                dongForm();
                taiDanhSach();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy nhân viên để cập nhật.");
            }
        } catch (Exception ex) {
            baoLoi(ex);
        }
    }

    private void napForm(NhanVien nv) {
        ma.setText(nv.getMaNV());
        hoTen.setText(nv.getHoTen());
        ngaySinh.setText(DatePickerDialog.dinhDang(nv.getNgaySinh()));
        sdt.setText(nv.getSoDienThoai());
        email.setText(nv.getEmail());
        diaChi.setText(nv.getDiaChi());
        ngayVaoLam.setText(DatePickerDialog.dinhDang(nv.getNgayVaoLam()));
        TaiKhoan tk = nv.getTaiKhoan();
        username.setText(tk == null ? "Chưa có tài khoản" : tk.getTenDangNhap());
        password.setText("Không hiển thị");
        if (tk != null) vaiTro.setSelectedItem(tk.getVaiTro());
    }

    private void resetFormFields() {
        ma.setText("Tự sinh khi lưu");
        hoTen.setText("");
        ngaySinh.setText("01/01/2000");
        sdt.setText("");
        email.setText("");
        diaChi.setText("");
        ngayVaoLam.setText(DatePickerDialog.dinhDang(LocalDate.now()));
        username.setText("Tự sinh theo mã NV");
        password.setText("Tự sinh khi lưu");
        vaiTro.setSelectedItem(VaiTro.NHAN_VIEN);
    }

    private void xoaForm() {
        resetFormFields();
        formCard.setVisible(false);
        nhanVienDangSua = null;
    }

    private void dongForm() {
        xoaForm();
        revalidate();
        repaint();
    }

    private void baoLoi(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
}

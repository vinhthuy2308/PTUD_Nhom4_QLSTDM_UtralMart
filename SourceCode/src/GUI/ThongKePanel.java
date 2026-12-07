package GUI;

import Controller.ThongKeController;
import DTO.SanPhamBanChay;
import DTO.ThongKeTongQuan;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.nio.file.Paths;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Dashboard thống kê doanh thu, hóa đơn và sản phẩm bán chạy. */
public class ThongKePanel extends JPanel {
    private static final Color INK = new Color(45, 52, 60);
    private static final Color BLUE = new Color(106, 170, 242);
    private static final Color YELLOW = new Color(255, 218, 105);
    private static final Color ERROR_COLOR = new Color(205, 35, 45);
    private static final String SEARCH_PROMPT = "Tìm mã hoặc tên sản phẩm";

    private final ThongKeController controller = new ThongKeController();
    private final JTextField timSanPham = new JTextField();
    private boolean searchPromptActive = true;
    private final List<Object[]> topProductRows = new ArrayList<>();
    private final JTextField tuNgay = new JTextField(
            DatePickerDialog.dinhDang(LocalDate.now().withDayOfMonth(1)), 10);
    private final JTextField denNgay = new JTextField(DatePickerDialog.dinhDang(LocalDate.now()), 10);
    private final JLabel loiTuNgay = taoNhanLoi();
    private final JLabel loiDenNgay = taoNhanLoi();
    private final JCheckBox kyTheoNgay = new JCheckBox("Theo ngày", true);
    private final JCheckBox kyTheoThang = new JCheckBox("Theo tháng");

    private final JLabel doanhThu = new JLabel("—");
    private final JLabel soHoaDon = new JLabel("—");
    private final JLabel soSanPham = new JLabel("—");
    private final JLabel soDonHuy = new JLabel("—");
    private final NumberFormat dinhDangTien = NumberFormat.getNumberInstance(Locale.US);

    private final ChartPanel bieuDoDoanhThu = new ChartPanel(false);
    private final ChartPanel bieuDoDanhMuc = new ChartPanel(true);
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"#", "Mã SP", "Sản phẩm bán chạy", "Số lượng", "Doanh thu"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final DateTimeFormatter nhanNgayNgan = DateTimeFormatter.ofPattern("d/M");

    public ThongKePanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(247, 248, 250));
        setBorder(new EmptyBorder(5, 5, 5, 5));
        dinhDangTien.setMinimumFractionDigits(0);
        dinhDangTien.setMaximumFractionDigits(0);

        JPanel trang = new JPanel();
        trang.setLayout(new BoxLayout(trang, BoxLayout.Y_AXIS));
        trang.setBackground(new Color(247, 248, 250));
        trang.setAlignmentX(Component.LEFT_ALIGNMENT);
        trang.add(taoDauTrang());
        trang.add(Box.createVerticalStrut(10));
        trang.add(taoTheTongQuan());
        trang.add(Box.createVerticalStrut(12));
        trang.add(taoBieuDo());
        trang.add(Box.createVerticalStrut(12));
        trang.add(taoBangSanPham());

        // UI chứa màn hình này trong thanh cuộn ngoài dùng chung với Nhân viên và Ca làm.
        add(trang, BorderLayout.CENTER);
        taiBaoCao();
    }

    private JPanel taoDauTrang() {
        JPanel khuVuc = new JPanel();
        khuVuc.setLayout(new BoxLayout(khuVuc, BoxLayout.Y_AXIS));
        khuVuc.setOpaque(true);
        khuVuc.setBackground(Color.WHITE);
        khuVuc.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 228, 233)),
                new EmptyBorder(10, 12, 10, 12)));
        khuVuc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        khuVuc.setAlignmentX(Component.LEFT_ALIGNMENT);

        timSanPham.setText(SEARCH_PROMPT);
        timSanPham.setForeground(new Color(125, 130, 138));
        JPanel hangTimKiem = ThanhTimKiem.tao(timSanPham, SEARCH_PROMPT, this::apDungTimKiemSanPham);
        hangTimKiem.setAlignmentX(Component.LEFT_ALIGNMENT);
        khuVuc.add(hangTimKiem);
        khuVuc.add(Box.createVerticalStrut(8));
        timSanPham.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent event) {
                if (searchPromptActive) {
                    timSanPham.setText("");
                    timSanPham.setForeground(INK);
                    searchPromptActive = false;
                }
            }
            @Override public void focusLost(java.awt.event.FocusEvent event) {
                if (timSanPham.getText().trim().isEmpty()) {
                    searchPromptActive = true;
                    timSanPham.setText(SEARCH_PROMPT);
                    timSanPham.setForeground(new Color(125, 130, 138));
                    apDungTimKiemSanPham();
                }
            }
        });

        JPanel dongTieuDe = new JPanel(new BorderLayout());
        dongTieuDe.setOpaque(false);
        dongTieuDe.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel tieuDe = new JLabel("Báo cáo & thống kê");
        tieuDe.setFont(new Font("Arial", Font.BOLD, 21));
        tieuDe.setForeground(INK);
        dongTieuDe.add(tieuDe, BorderLayout.WEST);
        khuVuc.add(dongTieuDe);
        khuVuc.add(Box.createVerticalStrut(7));

        JPanel boLoc = new JPanel(new BorderLayout(0, 6));
        boLoc.setOpaque(false);
        boLoc.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        fields.setOpaque(false);
        fields.add(taoTruongNgay("Từ ngày", tuNgay, loiTuNgay));
        fields.add(taoTruongNgay("Đến ngày", denNgay, loiDenNgay));
        ButtonGroup nhomKy = new ButtonGroup();
        nhomKy.add(kyTheoNgay);
        nhomKy.add(kyTheoThang);
        kyTheoNgay.setOpaque(false);
        kyTheoThang.setOpaque(false);
        kyTheoNgay.setForeground(INK);
        kyTheoThang.setForeground(INK);
        fields.add(new JLabel("Nhóm theo:"));
        fields.add(kyTheoNgay);
        fields.add(kyTheoThang);

        JButton capNhat = new JButton("↻ Cập nhật");
        capNhat.setForeground(Color.WHITE);
        capNhat.setBackground(new Color(255, 126, 22));
        capNhat.setOpaque(true);
        capNhat.setBorderPainted(false);
        JButton xuat = new JButton("Xuất CSV");
        JButton xoaLoc = new JButton("Xóa lọc");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(xoaLoc);
        actions.add(capNhat);
        actions.add(xuat);
        boLoc.add(fields, BorderLayout.CENTER);
        boLoc.add(actions, BorderLayout.SOUTH);
        khuVuc.add(boLoc);

        capNhat.addActionListener(event -> taiBaoCao());
        xoaLoc.addActionListener(event -> {
            LocalDate today = LocalDate.now();
            searchPromptActive = true;
            timSanPham.setText(SEARCH_PROMPT);
            timSanPham.setForeground(new Color(125, 130, 138));
            tuNgay.setText(DatePickerDialog.dinhDang(today.withDayOfMonth(1)));
            denNgay.setText(DatePickerDialog.dinhDang(today));
            kyTheoNgay.setSelected(true);
            taiBaoCao();
            apDungTimKiemSanPham();
        });
        tuNgay.addActionListener(event -> taiBaoCao());
        denNgay.addActionListener(event -> taiBaoCao());
        kyTheoNgay.addActionListener(event -> taiBaoCao());
        kyTheoThang.addActionListener(event -> taiBaoCao());
        xuat.addActionListener(event -> xuatCSV());

        tuNgay.getDocument().addDocumentListener(boLangNgheNgay());
        denNgay.getDocument().addDocumentListener(boLangNgheNgay());
        return khuVuc;
    }

    /** Ô ngày có hướng dẫn định dạng và lỗi kiểm tra ngay dưới ô nhập. */
    private JPanel taoTruongNgay(String tieuDe, JTextField truong, JLabel loi) {
        JPanel nhom = new JPanel();
        nhom.setLayout(new BoxLayout(nhom, BoxLayout.Y_AXIS));
        nhom.setOpaque(false);
        JPanel dong = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        dong.setOpaque(false);
        JLabel nhan = new JLabel(tieuDe + ":");
        nhan.setForeground(INK);
        dong.add(nhan);
        DatePickerDialog.tuChenGachNgay(truong);
        dong.add(DatePickerDialog.taoONgay(this, truong, this::taiBaoCao, true, date -> {
            boolean laTuNgay = truong == tuNgay;
            LocalDate moc = DatePickerDialog.mocNgayLoc(laTuNgay ? denNgay : tuNgay);
            return !date.isAfter(LocalDate.now()) &&
                    (moc == null || (laTuNgay ? !date.isAfter(moc) : !date.isBefore(moc)));
        }));
        truong.setToolTipText("Định dạng dd/MM/yyyy");
        nhom.add(dong);
        nhom.add(loi);
        return nhom;
    }

    private javax.swing.event.DocumentListener boLangNgheNgay() {
        return new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent event) { capNhatLoiNgay(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent event) { capNhatLoiNgay(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent event) { capNhatLoiNgay(); }
        };
    }

    /** Kiểm tra định dạng, ngày bắt đầu tương lai và thứ tự của hai mốc ngày. */
    private boolean kiemTraKhoangNgay() {
        String loiBatDau = kiemTraDinhDangNgay(tuNgay, "Từ ngày");
        String loiKetThuc = kiemTraDinhDangNgay(denNgay, "Đến ngày");
        LocalDate ngayBatDau = DatePickerDialog.mocNgayLoc(tuNgay);
        LocalDate ngayKetThuc = DatePickerDialog.mocNgayLoc(denNgay);

        if (ngayBatDau != null && ngayBatDau.isAfter(LocalDate.now())) {
            loiBatDau = "Từ ngày không được sau hôm nay.";
        }
        if (ngayKetThuc != null && ngayKetThuc.isAfter(LocalDate.now())) {
            loiKetThuc = "Đến ngày không được sau hôm nay.";
        }
        if (loiBatDau.isEmpty() && loiKetThuc.isEmpty() && ngayKetThuc.isBefore(ngayBatDau)) {
            loiKetThuc = "Đến ngày phải bằng hoặc sau Từ ngày.";
        }

        capNhatLoiNgay(tuNgay, loiTuNgay, loiBatDau);
        capNhatLoiNgay(denNgay, loiDenNgay, loiKetThuc);
        return loiBatDau.isEmpty() && loiKetThuc.isEmpty();
    }

    private String kiemTraDinhDangNgay(JTextField oNgay, String ten) {
        if (oNgay.getText().isBlank()) return "Vui lòng nhập " + ten + ".";
        try {
            DatePickerDialog.docNgayLoc(oNgay.getText(), ten);
            return "";
        } catch (IllegalArgumentException ex) {
            return ex.getMessage();
        }
    }

    private LocalDate chuanHoaNgay(JTextField oNgay, String ten) {
        return DatePickerDialog.chuanHoaNgayLoc(oNgay, ten, thongBao ->
                JOptionPane.showMessageDialog(this, thongBao, "Đã điều chỉnh ngày", JOptionPane.INFORMATION_MESSAGE));
    }

    private void capNhatLoiNgay() {
        kiemTraKhoangNgay();
    }

    private void capNhatLoiNgay(JTextField truong, JLabel nhanLoi, String noiDung) {
        nhanLoi.setText(noiDung.isEmpty() ? " " : noiDung);
        truong.setBorder(noiDung.isEmpty()
                ? UIManager.getBorder("TextField.border")
                : BorderFactory.createLineBorder(ERROR_COLOR));
    }

    private static JLabel taoNhanLoi() {
        JLabel nhan = new JLabel(" ");
        nhan.setFont(new Font("Arial", Font.BOLD, 9));
        nhan.setForeground(ERROR_COLOR);
        return nhan;
    }

    private JPanel taoTheTongQuan() {
        JPanel hang = new JPanel(new GridLayout(1, 4, 9, 0));
        hang.setOpaque(false);
        hang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));
        hang.setAlignmentX(Component.LEFT_ALIGNMENT);
        hang.add(taoThe("Doanh thu", doanhThu, BLUE));
        hang.add(taoThe("Số hóa đơn", soHoaDon, new Color(114, 210, 225)));
        hang.add(taoThe("Sản phẩm bán", soSanPham, YELLOW));
        hang.add(taoThe("Đơn hủy", soDonHuy, new Color(235, 237, 240)));
        return hang;
    }

    private JPanel taoThe(String tieuDe, JLabel giaTri, Color mauDiem) {
        JPanel the = new JPanel(new BorderLayout(4, 5));
        the.setBackground(Color.WHITE);
        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 230, 235)),
                new EmptyBorder(9, 11, 8, 11)));

        JLabel nhan = new JLabel(tieuDe);
        nhan.setForeground(new Color(105, 111, 119));
        giaTri.setFont(new Font("Arial", Font.BOLD, 17));
        giaTri.setForeground(INK);
        the.add(nhan, BorderLayout.NORTH);
        the.add(giaTri, BorderLayout.CENTER);

        JPanel diemMau = new JPanel();
        diemMau.setBackground(mauDiem);
        diemMau.setPreferredSize(new Dimension(5, 1));
        the.add(diemMau, BorderLayout.WEST);
        return the;
    }

    private JPanel taoBieuDo() {
        JPanel hang = new JPanel(new GridLayout(1, 2, 10, 10)) {
            private boolean xepDoc() { return getWidth()>0 && getWidth()<850; }
            @Override public void doLayout() {
                GridLayout layout = (GridLayout)getLayout();
                layout.setRows(xepDoc()?2:1);
                layout.setColumns(xepDoc()?1:2);
                super.doLayout();
            }
            @Override public Dimension getPreferredSize() {
                int cao=Math.max(bieuDoDoanhThu.getPreferredSize().height,bieuDoDanhMuc.getPreferredSize().height)+46;
                return new Dimension(400,xepDoc()?cao*2+10:cao);
            }
            @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE,getPreferredSize().height); }
        };
        hang.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentResized(java.awt.event.ComponentEvent e) { hang.revalidate(); }
        });
        hang.setOpaque(false);
        hang.setAlignmentX(Component.LEFT_ALIGNMENT);

        Border chartBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 230, 235)),
                new EmptyBorder(8, 10, 8, 10));
        for (ChartPanel bieuDo : new ChartPanel[]{bieuDoDoanhThu, bieuDoDanhMuc}) {
            JScrollPane cuon = new JScrollPane(bieuDo);
            cuon.setBorder(chartBorder);
            cuon.getViewport().setBackground(Color.WHITE);
            cuon.getHorizontalScrollBar().setUnitIncrement(120);
            cuon.getVerticalScrollBar().setUnitIncrement(40);
            hang.add(cuon);
        }
        return hang;
    }

    private JPanel taoBangSanPham() {
        JPanel khung = new JPanel(new BorderLayout(0, 7));
        khung.setBackground(Color.WHITE);
        khung.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 230, 235)),
                new EmptyBorder(10, 12, 10, 12)));
        khung.setMaximumSize(new Dimension(Integer.MAX_VALUE, 190));
        khung.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tieuDe = new JLabel("Top 5 sản phẩm bán chạy");
        tieuDe.setFont(new Font("Arial", Font.BOLD, 14));
        tieuDe.setForeground(INK);
        khung.add(tieuDe, BorderLayout.NORTH);

        JTable bang = new JTable(model);
        bang.setRowHeight(27);
        Runnable canCot = () -> {
            FontMetrics fm = bang.getFontMetrics(bang.getFont());
            for (int col=0; col<bang.getColumnCount(); col++) {
                int w=fm.stringWidth(bang.getColumnName(col))+24;
                for (int row=0;row<bang.getRowCount();row++)
                    w=Math.max(w,fm.stringWidth(String.valueOf(bang.getValueAt(row,col)))+24);
                bang.getColumnModel().getColumn(col).setPreferredWidth(w);
            }
        };
        model.addTableModelListener(e -> javax.swing.SwingUtilities.invokeLater(canCot));
        canCot.run();
        bang.setShowVerticalLines(false);
        bang.getTableHeader().setBackground(new Color(241, 245, 248));
        khung.add(new JScrollPane(bang), BorderLayout.CENTER);
        return khung;
    }

    void xemHomNay() {
        String homNay = DatePickerDialog.dinhDang(LocalDate.now());
        tuNgay.setText(homNay);
        denNgay.setText(homNay);
        kyTheoNgay.setSelected(true);
        taiBaoCao();
    }

    /** Tải thẻ tổng quan, hai biểu đồ và danh sách sản phẩm theo ngày đang chọn. */
    void taiBaoCao() {
        if (!kiemTraKhoangNgay()) return;
        try {
            LocalDate batDau = chuanHoaNgay(tuNgay, "Từ ngày");
            LocalDate ketThuc = chuanHoaNgay(denNgay, "Đến ngày");
            boolean theoThang = kyTheoThang.isSelected();

            ThongKeTongQuan tongQuan = controller.thongKe(batDau, ketThuc);
            doanhThu.setText(dinhDangTien.format(tongQuan.getDoanhThu()) + " đ");
            soHoaDon.setText(String.valueOf(tongQuan.getSoHoaDon()));
            soSanPham.setText(String.valueOf(tongQuan.getTongSanPhamBan()));
            soDonHuy.setText(String.valueOf(tongQuan.getSoHoaDonHuy()));

            Map<LocalDate, BigDecimal> doanhThuTheoKy = new LinkedHashMap<>();
            for (Map.Entry<Date, BigDecimal> dong : controller.doanhThuTheoKy(batDau, ketThuc, theoThang).entrySet()) {
                doanhThuTheoKy.put(dong.getKey().toLocalDate(), dong.getValue());
            }
            bieuDoDoanhThu.setSeries(doanhThuTheoKy, theoThang);
            bieuDoDanhMuc.setCategories(controller.doanhThuTheoDanhMuc(batDau, ketThuc));

            topProductRows.clear();
            int thuTu = 1;
            for (SanPhamBanChay sanPham : controller.topSanPham(batDau, ketThuc)) {
                topProductRows.add(new Object[]{thuTu++, sanPham.getMaSP(), sanPham.getTenSP(),
                        sanPham.getSoLuongBan() + " cái", dinhDangTien.format(sanPham.getDoanhThu()) + " đ"});
            }
            apDungTimKiemSanPham();
        } catch (Exception ex) {
            baoLoi(ex.getMessage() == null ? "Không tải được báo cáo." : ex.getMessage());
        }
    }

    private void apDungTimKiemSanPham() {
        String query = searchPromptActive ? ""
                : timSanPham.getText().trim().toLowerCase(Locale.ROOT);
        model.setRowCount(0);
        for (Object[] row : topProductRows) {
            String maSP = String.valueOf(row[1]).toLowerCase(Locale.ROOT);
            String tenSP = String.valueOf(row[2]).toLowerCase(Locale.ROOT);
            if (query.isEmpty() || maSP.contains(query) || tenSP.contains(query)) {
                model.addRow(row);
            }
        }
    }

    private void xuatCSV() {
        if (!kiemTraKhoangNgay()) return;
        JFileChooser chonTep = new JFileChooser();
        chonTep.setSelectedFile(new java.io.File("ThongKe_UltraMart.csv"));
        if (chonTep.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try {
            LocalDate batDau = chuanHoaNgay(tuNgay, "Từ ngày");
            LocalDate ketThuc = chuanHoaNgay(denNgay, "Đến ngày");
            controller.xuatCSV(Paths.get(chonTep.getSelectedFile().getAbsolutePath()), batDau, ketThuc);
            JOptionPane.showMessageDialog(this, "Đã xuất báo cáo.");
        } catch (Exception ex) {
            baoLoi(ex.getMessage());
        }
    }

    private void baoLoi(String noiDung) {
        JOptionPane.showMessageDialog(this, noiDung, "Lỗi thống kê", JOptionPane.ERROR_MESSAGE);
    }

    /** Hiển thị giá trị đầy đủ và tỷ trọng, có thể cuộn khi nhiều ngày hoặc danh mục. */
    private class ChartPanel extends JPanel implements Scrollable {
        private final boolean laBieuDoTron;
        private Map<LocalDate, BigDecimal> doanhThuTheoNgay = new LinkedHashMap<>();
        private Map<String, BigDecimal> doanhThuTheoDanhMuc = new LinkedHashMap<>();
        private final Map<Shape, String> goiY = new LinkedHashMap<>();
        private final NumberFormat tyLe = NumberFormat.getPercentInstance(Locale.forLanguageTag("vi-VN"));
        private boolean theoThang;
        private final Color[] mauBieuDo = {
                BLUE, YELLOW, new Color(164, 170, 180), new Color(111, 202, 45),
                new Color(114, 210, 225), new Color(239, 151, 111)
        };

        ChartPanel(boolean laBieuDoTron) {
            this.laBieuDoTron = laBieuDoTron;
            setBackground(Color.WHITE);
            setFont(new Font("Arial", Font.PLAIN, 13));
            tyLe.setMinimumFractionDigits(1);
            tyLe.setMaximumFractionDigits(1);
            setToolTipText("");
        }

        void setSeries(Map<LocalDate, BigDecimal> series, boolean theoThang) {
            this.doanhThuTheoNgay = new LinkedHashMap<>(series);
            this.theoThang = theoThang;
            revalidate();
            repaint();
        }

        void setCategories(Map<String, BigDecimal> categories) {
            this.doanhThuTheoDanhMuc = new LinkedHashMap<>(categories);
            revalidate();
            repaint();
        }

        private String tien(BigDecimal value) {
            return dinhDangTien.format(value) + " đ";
        }

        private String phanTram(BigDecimal value, BigDecimal tong) {
            return tyLe.format(tong.signum() <= 0 ? BigDecimal.ZERO
                    : value.divide(tong, 8, java.math.RoundingMode.HALF_UP));
        }

        private int rongMoiCot() {
            FontMetrics fm = getFontMetrics(getFont().deriveFont(Font.BOLD));
            int rong = fm.stringWidth("100,0%") + 24;
            for (BigDecimal soTien : doanhThuTheoNgay.values()) {
                rong = Math.max(rong, fm.stringWidth(tien(soTien)) + 22);
            }
            return rong;
        }

        @Override public Dimension getPreferredSize() {
            if (!laBieuDoTron) {
                return new Dimension(Math.max(430, 105 + doanhThuTheoNgay.size() * rongMoiCot()), 280);
            }
            FontMetrics fm = getFontMetrics(getFont().deriveFont(Font.BOLD));
            int chuThich = 250;
            for (var muc : doanhThuTheoDanhMuc.entrySet()) {
                chuThich = Math.max(chuThich, fm.stringWidth(muc.getKey() + " · 100,0%") + 30);
                chuThich = Math.max(chuThich, fm.stringWidth(tien(muc.getValue())) + 30);
            }
            return new Dimension(215 + chuThich, Math.max(280, 92 + doanhThuTheoDanhMuc.size() * 48));
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D canvas = (Graphics2D) graphics.create();
            try {
                goiY.clear();
                canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                canvas.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                canvas.setColor(INK);
                canvas.setFont(getFont().deriveFont(Font.BOLD, getFont().getSize2D() + 2));
                canvas.drawString(laBieuDoTron ? "Cơ cấu doanh thu"
                        : theoThang ? "Doanh thu theo tháng" : "Doanh thu theo ngày", 14, 24);
                canvas.setFont(getFont());
                canvas.setColor(new Color(105, 111, 119));
                canvas.drawString(laBieuDoTron ? "Tỷ trọng theo danh mục" : "Tỷ trọng mỗi cột trong tổng kỳ", 14, 44);
                if (laBieuDoTron) veBieuDoTron(canvas);
                else veBieuDoCot(canvas);
            } finally {
                canvas.dispose();
            }
        }

        private void veBieuDoCot(Graphics2D canvas) {
            BigDecimal tong = doanhThuTheoNgay.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            if (tong.signum() <= 0) {
                canvas.drawString("Chưa có doanh thu trong khoảng ngày này", 14, 100);
                return;
            }
            int left = 75, right = 16, top = 100, bottom = getHeight() - 38;
            int cao = Math.max(1, bottom - top);
            BigDecimal max = doanhThuTheoNgay.values().stream().max(BigDecimal::compareTo).orElse(BigDecimal.ONE);
            canvas.setFont(getFont().deriveFont(11f));
            for (int i = 0; i <= 4; i++) {
                int y = bottom - cao * i / 4;
                canvas.setColor(new Color(233, 236, 240));
                canvas.drawLine(left, y, getWidth() - right, y);
                BigDecimal moc = max.multiply(BigDecimal.valueOf(i)).divide(BigDecimal.valueOf(4));
                canvas.setColor(new Color(105, 111, 119));
                canvas.drawString(tienTruc(moc), 8, y + 4);
            }
            int slot = (getWidth() - left - right) / doanhThuTheoNgay.size();
            int barWidth = Math.min(52, slot / 2);
            int index = 0;
            for (var diem : doanhThuTheoNgay.entrySet()) {
                int center = left + index * slot + slot / 2;
                int barHeight = (int) Math.round(cao * diem.getValue().doubleValue() / max.doubleValue());
                int y = bottom - barHeight;
                canvas.setColor(BLUE);
                canvas.fillRoundRect(center - barWidth / 2, y, barWidth, barHeight, 6, 6);

                canvas.setColor(INK);
                canvas.setFont(getFont().deriveFont(Font.BOLD));
                veChuGiua(canvas, tien(diem.getValue()), center, y - 26);
                canvas.setFont(getFont());
                canvas.setColor(new Color(90, 97, 108));
                veChuGiua(canvas, phanTram(diem.getValue(), tong), center, y - 8);
                String ngay = diem.getKey().format(theoThang
                        ? DateTimeFormatter.ofPattern("MM/yyyy") : DateTimeFormatter.ofPattern("dd/MM"));
                veChuGiua(canvas, ngay, center, bottom + 23);
                goiY.put(new Rectangle(left + index * slot, 60, slot, getHeight() - 60),
                        diem.getKey().format(DateTimeFormatter.ofPattern(theoThang ? "MM/yyyy" : "dd/MM/yyyy"))
                                + " · " + tien(diem.getValue()) + " · " + phanTram(diem.getValue(), tong));
                index++;
            }
        }

        private String tienTruc(BigDecimal value) {
            BigDecimal donVi = value.abs().compareTo(BigDecimal.valueOf(1_000_000_000L)) >= 0
                    ? BigDecimal.valueOf(1_000_000_000L) : BigDecimal.valueOf(1_000_000);
            String hauTo = donVi.longValue() == 1_000_000 ? " tr" : " tỷ";
            if (value.abs().compareTo(BigDecimal.valueOf(1_000_000)) < 0) {
                return dinhDangTien.format(value);
            }
            return value.divide(donVi, 1, java.math.RoundingMode.HALF_UP)
                    .stripTrailingZeros().toPlainString() + hauTo;
        }

        private void veBieuDoTron(Graphics2D canvas) {
            BigDecimal tong = doanhThuTheoDanhMuc.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            if (tong.signum() <= 0) {
                canvas.drawString("Chưa có doanh thu trong khoảng ngày này", 14, 100);
                return;
            }
            int x = 14, y = 73, size = 175, index = 0;
            double daVe = 0;
            BigDecimal daCong = BigDecimal.ZERO;
            for (var muc : doanhThuTheoDanhMuc.entrySet()) {
                Color mau = mauDanhMuc(index);
                daCong = daCong.add(muc.getValue());
                double denGoc = 360d * daCong.doubleValue() / tong.doubleValue();
                double goc = denGoc - daVe;
                var mien = new java.awt.geom.Arc2D.Double(x, y, size, size, daVe, goc, java.awt.geom.Arc2D.PIE);
                canvas.setColor(mau);
                canvas.fill(mien);
                canvas.setColor(Color.WHITE);
                canvas.draw(mien);
                goiY.put(mien, muc.getKey() + " · " + tien(muc.getValue()) + " · " + phanTram(muc.getValue(), tong));
                if (goc >= 28.8) {
                    double giua = Math.toRadians(daVe + goc / 2);
                    int centerX = (int) (x + size / 2d + Math.cos(giua) * size * .31);
                    int centerY = (int) (y + size / 2d - Math.sin(giua) * size * .31);
                    canvas.setColor(INK);
                    canvas.setFont(getFont().deriveFont(Font.BOLD));
                    veChuGiua(canvas, phanTram(muc.getValue(), tong), centerX, centerY + 5);
                }

                int legendX = 211, legendY = 80 + index * 48;
                canvas.setColor(mau);
                canvas.fillRoundRect(legendX, legendY - 10, 12, 12, 3, 3);
                canvas.setColor(INK);
                canvas.setFont(getFont().deriveFont(Font.BOLD));
                canvas.drawString(muc.getKey() + " · " + phanTram(muc.getValue(), tong), legendX + 20, legendY);
                canvas.setFont(getFont());
                canvas.drawString(tien(muc.getValue()), legendX + 20, legendY + 19);
                goiY.put(new Rectangle(legendX, legendY - 16, getWidth() - legendX, 44),
                        muc.getKey() + " · " + tien(muc.getValue()) + " · " + phanTram(muc.getValue(), tong));
                daVe = denGoc;
                index++;
            }
            canvas.setFont(getFont().deriveFont(Font.BOLD));
            canvas.setColor(INK);
            canvas.drawString("Tổng " + tien(tong), 14, Math.max(273, 66 + doanhThuTheoDanhMuc.size() * 48));
        }

        private Color mauDanhMuc(int index) {
            return index < mauBieuDo.length ? mauBieuDo[index]
                    : Color.getHSBColor((float) ((index * .61803398875) % 1), .48f, .87f);
        }

        private void veChuGiua(Graphics2D canvas, String text, int x, int y) {
            canvas.drawString(text, x - canvas.getFontMetrics().stringWidth(text) / 2, y);
        }

        @Override public String getToolTipText(java.awt.event.MouseEvent event) {
            for (var vung : goiY.entrySet()) {
                if (vung.getKey().contains(event.getPoint())) return vung.getValue();
            }
            return null;
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return new Dimension(500, 280); }
        @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return 40; }
        @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return orientation == SwingConstants.HORIZONTAL ? visible.width : visible.height;
        }
        @Override public boolean getScrollableTracksViewportWidth() {
            return getParent() instanceof JViewport viewport && viewport.getWidth() >= getPreferredSize().width;
        }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport viewport && viewport.getHeight() >= getPreferredSize().height;
        }
    }
}

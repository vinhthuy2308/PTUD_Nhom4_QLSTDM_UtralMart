package GUI;

import Controller.ThongKeController;
import Entity.SanPhamBanChay;
import Entity.ThongKeTongQuan;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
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
        khuVuc.setOpaque(false);
        khuVuc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));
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

        JPanel boLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        boLoc.setOpaque(false);
        boLoc.setAlignmentX(Component.LEFT_ALIGNMENT);
        boLoc.add(taoTruongNgay("Từ ngày", tuNgay, loiTuNgay));
        boLoc.add(taoTruongNgay("Đến ngày", denNgay, loiDenNgay));
        ButtonGroup nhomKy = new ButtonGroup();
        nhomKy.add(kyTheoNgay);
        nhomKy.add(kyTheoThang);
        kyTheoNgay.setOpaque(false);
        kyTheoThang.setOpaque(false);
        kyTheoNgay.setForeground(INK);
        kyTheoThang.setForeground(INK);
        boLoc.add(new JLabel("Nhóm theo:"));
        boLoc.add(kyTheoNgay);
        boLoc.add(kyTheoThang);

        JButton capNhat = new JButton("↻ Cập nhật");
        capNhat.setForeground(Color.WHITE);
        capNhat.setBackground(new Color(255, 126, 22));
        capNhat.setOpaque(true);
        capNhat.setBorderPainted(false);
        JButton xuat = new JButton("Xuất CSV");
        boLoc.add(capNhat);
        boLoc.add(xuat);
        khuVuc.add(boLoc);

        capNhat.addActionListener(event -> taiBaoCao());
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
        dong.add(DatePickerDialog.taoONgay(this, truong, this::taiBaoCao));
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

    /** Kiểm tra định dạng, ngày tương lai và thứ tự của hai mốc ngày. */
    private boolean kiemTraKhoangNgay() {
        String loiBatDau = kiemTraDinhDangNgay(tuNgay.getText());
        String loiKetThuc = kiemTraDinhDangNgay(denNgay.getText());
        LocalDate ngayBatDau = docNgay(tuNgay.getText());
        LocalDate ngayKetThuc = docNgay(denNgay.getText());

        if (ngayBatDau != null && ngayBatDau.isAfter(LocalDate.now())) {
            loiBatDau = "Ngày bắt đầu không được ở tương lai.";
        }
        if (ngayKetThuc != null && ngayKetThuc.isAfter(LocalDate.now())) {
            loiKetThuc = "Ngày kết thúc không được ở tương lai.";
        }
        if (ngayBatDau != null && ngayKetThuc != null && ngayKetThuc.isBefore(ngayBatDau)) {
            loiKetThuc = "Ngày kết thúc phải từ ngày bắt đầu trở đi.";
        }

        capNhatLoiNgay(tuNgay, loiTuNgay, loiBatDau);
        capNhatLoiNgay(denNgay, loiDenNgay, loiKetThuc);
        return loiBatDau.isEmpty() && loiKetThuc.isEmpty();
    }

    private String kiemTraDinhDangNgay(String giaTri) {
        return docNgay(giaTri) == null ? "Nhập ngày theo dạng dd/MM/yyyy." : "";
    }

    private LocalDate docNgay(String giaTri) {
        try { return DatePickerDialog.docNgay(giaTri); }
        catch (Exception ignored) { return null; }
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
        JPanel hang = new JPanel(new GridLayout(1, 2, 10, 0));
        hang.setOpaque(false);
        // Chiều rộng theo khung hiện tại để biểu đồ không tràn khỏi cửa sổ.
        hang.setPreferredSize(new Dimension(0, 235));
        hang.setMaximumSize(new Dimension(Integer.MAX_VALUE, 235));
        hang.setAlignmentX(Component.LEFT_ALIGNMENT);

        Border chartBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 230, 235)),
                new EmptyBorder(8, 10, 8, 10));
        bieuDoDoanhThu.setBorder(chartBorder);
        bieuDoDanhMuc.setBorder(chartBorder);
        hang.add(bieuDoDoanhThu);
        hang.add(bieuDoDanhMuc);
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

        JLabel tieuDe = new JLabel("Top sản phẩm bán chạy");
        tieuDe.setFont(new Font("Arial", Font.BOLD, 14));
        tieuDe.setForeground(INK);
        khung.add(tieuDe, BorderLayout.NORTH);

        JTable bang = new JTable(model);
        bang.setRowHeight(27);
        bang.setShowVerticalLines(false);
        bang.getTableHeader().setBackground(new Color(241, 245, 248));
        khung.add(new JScrollPane(bang), BorderLayout.CENTER);
        return khung;
    }

    /** Tải thẻ tổng quan, hai biểu đồ và danh sách sản phẩm theo ngày đang chọn. */
    private void taiBaoCao() {
        if (!kiemTraKhoangNgay()) return;
        try {
            LocalDate batDau = DatePickerDialog.docNgay(tuNgay.getText());
            LocalDate ketThuc = DatePickerDialog.docNgay(denNgay.getText());
            boolean theoThang = kyTheoThang.isSelected();

            ThongKeTongQuan tongQuan = controller.thongKe(batDau, ketThuc);
            doanhThu.setText(tongQuan.getDoanhThu().toPlainString() + " đ");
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
                        sanPham.getSoLuongBan() + " cái", sanPham.getDoanhThu().toPlainString() + " đ"});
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
            LocalDate batDau = DatePickerDialog.docNgay(tuNgay.getText());
            LocalDate ketThuc = DatePickerDialog.docNgay(denNgay.getText());
            controller.xuatCSV(Paths.get(chonTep.getSelectedFile().getAbsolutePath()), batDau, ketThuc);
            JOptionPane.showMessageDialog(this, "Đã xuất báo cáo.");
        } catch (Exception ex) {
            baoLoi(ex.getMessage());
        }
    }

    private void baoLoi(String noiDung) {
        JOptionPane.showMessageDialog(this, noiDung, "Lỗi thống kê", JOptionPane.ERROR_MESSAGE);
    }

    /** Vẽ biểu đồ đơn giản bằng Java2D, không cần cài thêm thư viện. */
    private class ChartPanel extends JPanel {
        private final boolean laBieuDoTron;
        private Map<LocalDate, BigDecimal> doanhThuTheoNgay = new LinkedHashMap<>();
        private Map<String, BigDecimal> doanhThuTheoDanhMuc = new LinkedHashMap<>();
        private boolean theoThang;
        private final Color[] mauBieuDo = {
                BLUE, YELLOW, new Color(164, 170, 180), new Color(111, 202, 45),
                new Color(114, 210, 225), new Color(239, 151, 111)
        };

        ChartPanel(boolean laBieuDoTron) {
            this.laBieuDoTron = laBieuDoTron;
            setBackground(Color.WHITE);
        }

        void setSeries(Map<LocalDate, BigDecimal> series, boolean theoThang) {
            this.doanhThuTheoNgay = series;
            this.theoThang = theoThang;
            repaint();
        }

        void setCategories(Map<String, BigDecimal> categories) {
            this.doanhThuTheoDanhMuc = categories;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D canvas = (Graphics2D) graphics.create();
            canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            canvas.setColor(INK);
            canvas.setFont(new Font("Arial", Font.BOLD, 14));

            String tieuDe = laBieuDoTron
                    ? "Cơ cấu doanh thu"
                    : (theoThang ? "Doanh thu theo tháng" : "Doanh thu theo ngày");
            canvas.drawString(tieuDe, 12, 21);
            if (laBieuDoTron) veBieuDoTron(canvas);
            else veBieuDoCot(canvas);
            canvas.dispose();
        }

        private void veBieuDoCot(Graphics2D canvas) {
            int width = getWidth();
            int height = getHeight();
            int left = 38;
            int right = 12;
            int top = 39;
            int bottom = 31;
            canvas.setColor(new Color(185, 190, 197));
            canvas.drawLine(left, top, left, height - bottom);
            canvas.drawLine(left, height - bottom, width - right, height - bottom);

            if (doanhThuTheoNgay.isEmpty()) {
                canvas.setColor(Color.GRAY);
                canvas.drawString("Không có dữ liệu trong khoảng ngày này", left + 7, height / 2);
                return;
            }

            BigDecimal lonNhat = doanhThuTheoNgay.values().stream()
                    .max(BigDecimal::compareTo).orElse(BigDecimal.ONE);
            if (lonNhat.signum() == 0) lonNhat = BigDecimal.ONE;

            int slot = Math.max(1, (width - left - right) / doanhThuTheoNgay.size());
            int barWidth = Math.max(5, Math.min(20, slot / 2));
            int index = 0;
            for (Map.Entry<LocalDate, BigDecimal> diem : doanhThuTheoNgay.entrySet()) {
                int barHeight = (int) ((height - top - bottom - 4)
                        * diem.getValue().doubleValue() / lonNhat.doubleValue());
                int x = left + index * slot + (slot - barWidth) / 2;
                int y = height - bottom - barHeight;
                canvas.setColor(BLUE);
                canvas.fillRoundRect(x, y, barWidth, barHeight, 4, 4);

                if (doanhThuTheoNgay.size() <= 12 || index % Math.max(1, doanhThuTheoNgay.size() / 8) == 0) {
                    String nhan = theoThang
                            ? diem.getKey().format(DateTimeFormatter.ofPattern("M/yy"))
                            : diem.getKey().format(nhanNgayNgan);
                    canvas.setColor(new Color(95, 100, 108));
                    canvas.setFont(new Font("Arial", Font.PLAIN, 10));
                    canvas.drawString(nhan, x - 3, height - bottom + 14);
                }
                index++;
            }
        }

        private void veBieuDoTron(Graphics2D canvas) {
            int width = getWidth();
            int height = getHeight();
            if (doanhThuTheoDanhMuc.isEmpty()) {
                canvas.setColor(Color.GRAY);
                canvas.drawString("Chưa có dữ liệu doanh thu", 18, height / 2);
                return;
            }

            BigDecimal tong = doanhThuTheoDanhMuc.values().stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (tong.signum() <= 0) return;

            int size = Math.max(85, Math.min(height - 58, width / 2 - 12));
            int x = 12;
            int y = 37;
            int startAngle = 0;
            int index = 0;
            for (Map.Entry<String, BigDecimal> muc : doanhThuTheoDanhMuc.entrySet()) {
                int angle = (int) Math.round(360.0 * muc.getValue().doubleValue() / tong.doubleValue());
                canvas.setColor(mauBieuDo[index % mauBieuDo.length]);
                canvas.fillArc(x, y, size, size, startAngle, angle);
                startAngle += angle;
                index++;
            }

            int legendX = x + size + 12;
            int legendY = y + 12;
            index = 0;
            canvas.setFont(new Font("Arial", Font.PLAIN, 10));
            for (Map.Entry<String, BigDecimal> muc : doanhThuTheoDanhMuc.entrySet()) {
                if (index >= mauBieuDo.length) {
                    canvas.setColor(INK);
                    canvas.drawString("…", legendX, legendY);
                    break;
                }
                canvas.setColor(mauBieuDo[index % mauBieuDo.length]);
                canvas.fillRect(legendX, legendY - 8, 9, 9);
                canvas.setColor(INK);
                String ten = muc.getKey();
                if (ten.length() > 15) ten = ten.substring(0, 14) + "…";
                int phanTram = (int) Math.round(100.0 * muc.getValue().doubleValue() / tong.doubleValue());
                canvas.drawString(ten + " " + phanTram + "%", legendX + 13, legendY);
                legendY += 18;
                index++;
            }
        }
    }
}

package GUI;

import ConnectDB.Connect;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

/** Màn hình tổng quan nhanh cho trang chủ UltraMart. */
public class TrangChuPanel extends JPanel {
    private static final Color NEN = new Color(247, 248, 250);
    private static final Color CHU = new Color(42, 46, 52);
    private static final Color CHU_PHU = new Color(111, 119, 129);
    private static final Color VIEN = new Color(229, 233, 238);
    private static final Color CAM = new Color(255, 112, 31);
    private static final Color XANH = new Color(49, 181, 207);
    private static final Color LA = new Color(116, 205, 52);
    private static final Color VANG = new Color(255, 210, 77);

    private final JLabel doanhThu = new JLabel("Đang tải...");
    private final JLabel donMoi = new JLabel("—");
    private final JLabel sanPhamBan = new JLabel("—");
    private final JLabel canhBaoTon = new JLabel("—");
    private final JPanel danhSachDon = new JPanel();
    private final JPanel danhSachTon = new JPanel();
    private final JPanel danhSachTop = new JPanel();
    private final JLabel trangThai = new JLabel(" ");
    private final NumberFormat tienTe = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    public TrangChuPanel() {
        setLayout(new BorderLayout());
        setBackground(NEN);

        JPanel noiDung = new JPanel();
        noiDung.setLayout(new javax.swing.BoxLayout(noiDung, javax.swing.BoxLayout.Y_AXIS));
        noiDung.setBackground(NEN);
        noiDung.setBorder(new EmptyBorder(8, 2, 12, 2));
        noiDung.add(taoTieuDe());
        noiDung.add(Box.gap(16));
        noiDung.add(taoThongKe());
        noiDung.add(Box.gap(14));
        noiDung.add(taoKhuVucChiTiet());
        noiDung.add(Box.gap(8));
        noiDung.add(trangThai);

        JScrollPane cuon = new JScrollPane(noiDung);
        cuon.setBorder(null);
        cuon.setOpaque(false);
        cuon.getViewport().setOpaque(false);
        cuon.getVerticalScrollBar().setUnitIncrement(16);
        add(cuon, BorderLayout.CENTER);
        taiDuLieu();
    }

    private JPanel taoTieuDe() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        JLabel tieuDe = new JLabel("Tổng quan");
        tieuDe.setFont(new Font("Arial", Font.BOLD, 24));
        tieuDe.setForeground(CHU);
        JLabel ngay = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd/MM/yyyy", new Locale("vi", "VN"))));
        ngay.setFont(new Font("Arial", Font.PLAIN, 13));
        ngay.setForeground(CHU_PHU);
        JButton lamMoi = new JButton("Làm mới");
        lamMoi.setFont(new Font("Arial", Font.PLAIN, 12));
        lamMoi.setFocusPainted(false);
        lamMoi.addActionListener(e -> taiDuLieu());
        JPanel phai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        phai.setOpaque(false);
        phai.add(ngay);
        phai.add(lamMoi);
        p.add(tieuDe, BorderLayout.WEST);
        p.add(phai, BorderLayout.EAST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        return p;
    }

    private JPanel taoThongKe() {
        JPanel p = new JPanel(new GridLayout(1, 4, 12, 0));
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(700, 90));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        p.add(taoTheSo("Doanh thu hôm nay", doanhThu, CAM));
        p.add(taoTheSo("Đơn hàng hôm nay", donMoi, XANH));
        p.add(taoTheSo("Sản phẩm đã bán", sanPhamBan, LA));
        p.add(taoTheSo("Sản phẩm sắp hết", canhBaoTon, VANG));
        return p;
    }

    private JPanel taoTheSo(String nhan, JLabel giaTri, Color mau) {
        JPanel the = new RoundedPanel(16, Color.WHITE, VIEN);
        the.setLayout(new BorderLayout(10, 4));
        the.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, mau),
                new EmptyBorder(12, 12, 12, 12)));
        JLabel t = new JLabel(nhan);
        t.setFont(new Font("Arial", Font.PLAIN, 13));
        t.setForeground(CHU_PHU);
        giaTri.setFont(new Font("Arial", Font.BOLD, 22));
        giaTri.setForeground(CHU);
        the.add(t, BorderLayout.NORTH);
        the.add(giaTri, BorderLayout.CENTER);
        return the;
    }

    private JPanel taoKhuVucChiTiet() {
        JPanel p = new JPanel(new GridLayout(1, 3, 12, 0));
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(700, 320));
        p.setMinimumSize(new Dimension(600, 300));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));
        p.add(taoTheDanhSach("Đơn hàng mới nhất", danhSachDon));
        p.add(taoTheDanhSach("Cảnh báo tồn kho", danhSachTon));
        p.add(taoTheDanhSach("Sản phẩm bán chạy", danhSachTop));
        return p;
    }

    private JPanel taoTheDanhSach(String tieuDe, JPanel danhSach) {
        JPanel the = new RoundedPanel(22, Color.WHITE, VIEN);
        the.setLayout(new BorderLayout(0, 12));
        the.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel t = new JLabel(tieuDe);
        t.setFont(new Font("Arial", Font.BOLD, 16));
        t.setForeground(CHU);
        danhSach.setLayout(new javax.swing.BoxLayout(danhSach, javax.swing.BoxLayout.Y_AXIS));
        danhSach.setOpaque(false);
        the.add(t, BorderLayout.NORTH);
        the.add(danhSach, BorderLayout.CENTER);
        return the;
    }

    private void taiDuLieu() {
        trangThai.setText("Đang cập nhật dữ liệu...");
        new SwingWorker<DuLieuTongQuan, Void>() {
            @Override protected DuLieuTongQuan doInBackground() throws Exception {
                return docDuLieu();
            }
            @Override protected void done() {
                try {
                    DuLieuTongQuan duLieu = get();
                    doanhThu.setText(tienTe.format(duLieu.doanhThu) + " đ");
                    donMoi.setText(String.valueOf(duLieu.soDon));
                    sanPhamBan.setText(String.valueOf(duLieu.soSanPhamBan));
                    canhBaoTon.setText(String.valueOf(duLieu.sanPhamSapHet.size()));
                    hienDanhSach(danhSachDon, duLieu.donHang, false);
                    hienDanhSach(danhSachTon, duLieu.sanPhamSapHet, true);
                    hienDanhSach(danhSachTop, duLieu.sanPhamBanChay, false);
                    trangThai.setText("Dữ liệu được cập nhật theo cơ sở dữ liệu hiện tại.");
                } catch (Exception ex) {
                    doanhThu.setText("—");
                    donMoi.setText("—");
                    sanPhamBan.setText("—");
                    canhBaoTon.setText("—");
                    hienDanhSach(danhSachDon, List.of("Không tải được đơn hàng"), false);
                    hienDanhSach(danhSachTon, List.of("Không tải được tồn kho"), true);
                    hienDanhSach(danhSachTop, List.of("Không tải được sản phẩm"), false);
                    trangThai.setText("Không kết nối được dữ liệu. Kiểm tra kết nối cơ sở dữ liệu rồi chọn Làm mới.");
                }
                revalidate();
                repaint();
            }
        }.execute();
    }

    private DuLieuTongQuan docDuLieu() throws SQLException {
        LocalDate homNay = LocalDate.now();
        DuLieuTongQuan data = new DuLieuTongQuan();
        String sqlTong = "SELECT COALESCE((SELECT SUM(COALESCE(h.tongTien,0)) FROM HoaDon h "
                + "WHERE h.ngayLap>=? AND h.ngayLap<? AND h.trangThai=N'Đã thanh toán'),0), "
                + "(SELECT COUNT(*) FROM HoaDon h WHERE h.ngayLap>=? AND h.ngayLap<?), "
                + "COALESCE((SELECT SUM(c.soLuong) FROM HoaDon h JOIN ChiTietHoaDon c ON c.maHD=h.maHD "
                + "WHERE h.ngayLap>=? AND h.ngayLap<? AND h.trangThai=N'Đã thanh toán'),0)";
        try (Connection con = Connect.moKetNoiMoi();
             PreparedStatement ps = con.prepareStatement(sqlTong)) {
            ps.setDate(1, java.sql.Date.valueOf(homNay));
            ps.setDate(2, java.sql.Date.valueOf(homNay.plusDays(1)));
            ps.setDate(3, java.sql.Date.valueOf(homNay));
            ps.setDate(4, java.sql.Date.valueOf(homNay.plusDays(1)));
            ps.setDate(5, java.sql.Date.valueOf(homNay));
            ps.setDate(6, java.sql.Date.valueOf(homNay.plusDays(1)));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    data.doanhThu = rs.getBigDecimal(1).doubleValue();
                    data.soDon = rs.getInt(2);
                    data.soSanPhamBan = rs.getInt(3);
                }
            }
            docDonHang(con, data);
            docSanPhamSapHet(con, data);
            docSanPhamBanChay(con, data);
        }
        return data;
    }

    private void docDonHang(Connection con, DuLieuTongQuan data) throws SQLException {
        String sql = "SELECT TOP 5 h.maHD, COALESCE(k.hoTen,N'Khách lẻ'), COALESCE(h.tongTien,0), h.ngayLap "
                + "FROM HoaDon h LEFT JOIN KhachHang k ON k.maKH=h.maKH ORDER BY h.ngayLap DESC";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.sql.Timestamp ngay = rs.getTimestamp(4);
                String gio = ngay == null ? "" : ngay.toLocalDateTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                data.donHang.add(new DongDuLieu(rs.getString(1), rs.getString(2), rs.getDouble(3), gio));
            }
        }
    }

    private void docSanPhamSapHet(Connection con, DuLieuTongQuan data) throws SQLException {
        String sql = "SELECT TOP 5 maSP, tenSP, soLuongTon FROM SanPham WHERE soLuongTon<=5 ORDER BY soLuongTon, tenSP";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) data.sanPhamSapHet.add(new DongDuLieu(rs.getString(1), rs.getString(2), rs.getInt(3), ""));
        }
    }

    private void docSanPhamBanChay(Connection con, DuLieuTongQuan data) throws SQLException {
        String sql = "SELECT TOP 5 s.maSP, s.tenSP, SUM(c.soLuong) AS daBan "
                + "FROM HoaDon h JOIN ChiTietHoaDon c ON c.maHD=h.maHD JOIN SanPham s ON s.maSP=c.maSP "
                + "WHERE h.trangThai=N'Đã thanh toán' "
                + "GROUP BY s.maSP,s.tenSP ORDER BY SUM(c.soLuong) DESC,s.tenSP";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) data.sanPhamBanChay.add(new DongDuLieu(rs.getString(1), rs.getString(2), rs.getInt(3), ""));
        }
    }

    private void hienDanhSach(JPanel noiNhan, List<?> cacDong, boolean tonKho) {
        noiNhan.removeAll();
        if (cacDong.isEmpty()) {
            JLabel rong = new JLabel(tonKho ? "Không có sản phẩm cần cảnh báo" : "Chưa có dữ liệu hôm nay");
            rong.setFont(new Font("Arial", Font.PLAIN, 12));
            rong.setForeground(CHU_PHU);
            noiNhan.add(rong);
        }
        for (Object item : cacDong) {
            if (!(item instanceof DongDuLieu)) continue;
            DongDuLieu dong = (DongDuLieu) item;
            JLabel hang = new JLabel();
            hang.setFont(new Font("Arial", Font.PLAIN, 12));
            hang.setForeground(CHU);
            hang.setBorder(new EmptyBorder(8, 9, 8, 9));
            if (tonKho) {
                hang.setText("<html><b>" + anToan(dong.ma) + "</b> &nbsp; " + anToan(dong.ten)
                        + " <span style='color:#e05252'> · còn " + (int) dong.giaTri + " cái</span></html>");
                hang.setOpaque(true);
                hang.setBackground(dong.giaTri <= 2 ? new Color(255, 231, 232) : new Color(255, 243, 199));
            } else if (noiNhan == danhSachDon) {
                hang.setText("<html><b>" + anToan(dong.ma) + "</b><br><span style='color:#6f7781'>" + anToan(dong.ten)
                        + " · " + anToan(dong.phu) + "</span><br>" + tienTe.format(dong.giaTri) + " đ</html>");
            } else {
                hang.setText("<html><b>" + anToan(dong.ma) + "</b> &nbsp; " + anToan(dong.ten)
                        + " <span style='color:#6f7781'> · " + (int) dong.giaTri + " sản phẩm</span></html>");
            }
            hang.setAlignmentX(LEFT_ALIGNMENT);
            noiNhan.add(hang);
            noiNhan.add(Box.gap(5));
        }
        noiNhan.revalidate();
        noiNhan.repaint();
    }

    private String anToan(String giaTri) {
        if (giaTri == null) return "";
        return giaTri.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static final class DuLieuTongQuan {
        double doanhThu;
        int soDon;
        int soSanPhamBan;
        final List<DongDuLieu> donHang = new ArrayList<>();
        final List<DongDuLieu> sanPhamSapHet = new ArrayList<>();
        final List<DongDuLieu> sanPhamBanChay = new ArrayList<>();
    }

    private static final class DongDuLieu {
        final String ma;
        final String ten;
        final double giaTri;
        final String phu;
        DongDuLieu(String ma, String ten, double giaTri, String phu) {
            this.ma = ma; this.ten = ten; this.giaTri = giaTri; this.phu = phu;
        }
    }

    private static final class RoundedPanel extends JPanel {
        private final int radius;
        private final Color fill;
        private final Color line;
        RoundedPanel(int radius, Color fill, Color line) {
            this.radius = radius; this.fill = fill; this.line = line;
            setOpaque(false);
        }
        @Override protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(line);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class Box {
        static JPanel gap(int height) {
            JPanel p = new JPanel();
            p.setOpaque(false);
            p.setPreferredSize(new Dimension(1, height));
            p.setMinimumSize(new Dimension(1, height));
            p.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
            return p;
        }
    }
}

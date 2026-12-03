
package GUI;

import DAO.ChiTietHoaDonDAO;
import Entity.ChiTietHoaDon;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

public class ChiTietHoaDonUI extends JPanel {

    private final String maHD;

    private JTable tblChiTiet;
    private DefaultTableModel model;

    private JLabel lblMaHD;
    private JLabel lblSoSanPham;
    private JLabel lblTongTienHang;
    private JLabel lblTongThue;
    private JLabel lblTongChietKhau;
    private JLabel lblTongThanhToan;

    private final ChiTietHoaDonDAO dao = new ChiTietHoaDonDAO();
    private final Runnable quayLai;

    private final NumberFormat dinhDangTien =
            NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    public ChiTietHoaDonUI(String maHD, Runnable quayLai) {
        this.maHD = maHD;
        this.quayLai = quayLai;
        setBackground(new Color(247, 249, 252));
        setLayout(new BorderLayout(12, 12));

        taoGiaoDien();
        loadChiTietHoaDon();
    }

    // Tạo giao diện
    private void taoGiaoDien() {
        JPanel pnlHeader = new JPanel();
        pnlHeader.setOpaque(false);
        pnlHeader.setLayout(new javax.swing.BoxLayout(pnlHeader, javax.swing.BoxLayout.Y_AXIS));
        pnlHeader.setBorder(BorderFactory.createEmptyBorder(16, 20, 4, 20));
        JLabel lblTieuDe = new JLabel("Chi tiết hóa đơn");
        lblTieuDe.setFont(new Font("Arial", Font.BOLD, 23));
        lblTieuDe.setForeground(new Color(35, 73, 112));
        JLabel lblMoTa = new JLabel("Sản phẩm, thuế và các khoản thanh toán của hóa đơn");
        lblMoTa.setFont(new Font("Arial", Font.PLAIN, 12));
        lblMoTa.setForeground(new Color(108, 116, 126));
        pnlHeader.add(lblTieuDe);
        pnlHeader.add(Box.createVerticalStrut(4));
        pnlHeader.add(lblMoTa);
        add(pnlHeader, BorderLayout.NORTH);

        // Thông tin hóa đơn
        JPanel pnlThongTin = new JPanel(new GridLayout(1, 2, 12, 8));
        pnlThongTin.setBackground(Color.WHITE);

        pnlThongTin.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(218, 226, 234)),
                        BorderFactory.createEmptyBorder(12, 14, 12, 14))
        );

        lblMaHD = new JLabel("Mã hóa đơn: " + maHD);
        lblSoSanPham = new JLabel("Số dòng sản phẩm: 0");
        lblMaHD.setFont(new Font("Arial", Font.BOLD, 14));
        lblMaHD.setForeground(new Color(35, 73, 112));
        lblSoSanPham.setFont(new Font("Arial", Font.PLAIN, 13));
        lblSoSanPham.setForeground(new Color(91, 101, 113));

        pnlThongTin.add(lblMaHD);
        pnlThongTin.add(lblSoSanPham);

        // Bảng chi tiết hóa đơn
        String[] columns = {
            "STT",
            "Mã sản phẩm",
            "Số lượng",
            "Đơn giá (VNĐ)",
            "Thành tiền (VNĐ)",
            "Thuế (%)",
            "Tiền thuế (VNĐ)",
            "Chiết khấu (VNĐ)",
            "Thanh toán (VNĐ)"
        };

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblChiTiet = new JTable(model);
        tblChiTiet.setRowHeight(28);
        tblChiTiet.setFont(new Font("Arial", Font.PLAIN, 12));
        tblChiTiet.setFillsViewportHeight(true);
        tblChiTiet.setShowVerticalLines(false);
        tblChiTiet.setGridColor(new Color(232, 235, 239));
        tblChiTiet.setSelectionBackground(new Color(230, 240, 249));
        tblChiTiet.setAutoCreateRowSorter(true);

        tblChiTiet.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );
        tblChiTiet.getTableHeader().setBackground(new Color(239, 243, 247));
        tblChiTiet.getTableHeader().setForeground(new Color(48, 61, 75));
        tblChiTiet.getTableHeader().setReorderingAllowed(false);
        tblChiTiet.setIntercellSpacing(new java.awt.Dimension(0, 1));

        tblChiTiet.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        int[] doRong = {
            45, 110, 75, 120, 135, 75, 125, 130, 145
        };

        for (int i = 0; i < doRong.length; i++) {
            tblChiTiet.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(doRong[i]);
        }

        JScrollPane scroll = new JScrollPane(tblChiTiet);
        scroll.getViewport().setBackground(Color.WHITE);

        scroll.setBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(218, 226, 234)),
                        "Danh sách sản phẩm")
        );

        JPanel pnlCenter = new JPanel(
                new BorderLayout(10, 10)
        );

        pnlCenter.setBorder(
                BorderFactory.createEmptyBorder(0, 15, 0, 15)
        );

        pnlCenter.add(pnlThongTin, BorderLayout.NORTH);
        pnlCenter.add(scroll, BorderLayout.CENTER);

        add(pnlCenter, BorderLayout.CENTER);

        // Tổng kết hóa đơn
        JPanel pnlTongKet = new JPanel(
                new GridLayout(4, 2, 10, 8)
        );

        pnlTongKet.setBackground(Color.WHITE);
        pnlTongKet.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 226, 234)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));

        lblTongTienHang = new JLabel("0 VNĐ");
        lblTongThue = new JLabel("0 VNĐ");
        lblTongChietKhau = new JLabel("0 VNĐ");
        lblTongThanhToan = new JLabel("0 VNĐ");

        JLabel lblNhomTienHang = new JLabel("Tổng tiền hàng:");
        JLabel lblNhomThue = new JLabel("Tổng tiền thuế:");
        JLabel lblNhomChietKhau = new JLabel("Tổng chiết khấu:");
        JLabel lblNhomThanhToan = new JLabel("Tổng thanh toán:");
        for (JLabel label : new JLabel[] { lblNhomTienHang, lblNhomThue, lblNhomChietKhau, lblNhomThanhToan }) {
            label.setFont(new Font("Arial", Font.PLAIN, 13));
            label.setForeground(new Color(87, 96, 106));
        }
        pnlTongKet.add(lblNhomTienHang);
        pnlTongKet.add(lblTongTienHang);

        pnlTongKet.add(lblNhomThue);
        pnlTongKet.add(lblTongThue);

        pnlTongKet.add(lblNhomChietKhau);
        pnlTongKet.add(lblTongChietKhau);

        pnlTongKet.add(lblNhomThanhToan);

        lblTongThanhToan.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        lblTongTienHang.setFont(new Font("Arial", Font.PLAIN, 13));
        lblTongThue.setFont(new Font("Arial", Font.PLAIN, 13));
        lblTongChietKhau.setFont(new Font("Arial", Font.PLAIN, 13));
        lblTongThanhToan.setForeground(new Color(21, 101, 66));
        lblTongThanhToan.setHorizontalAlignment(SwingConstants.RIGHT);
        lblTongThanhToan.setOpaque(true);
        lblTongThanhToan.setBackground(new Color(232, 246, 238));
        lblTongThanhToan.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        pnlTongKet.add(lblTongThanhToan);

        // Nút đóng
        JButton btnDong = new JButton("Đóng");
        btnDong.setFont(new Font("Arial", Font.BOLD, 13));
        btnDong.setBackground(new Color(35, 108, 170));
        btnDong.setForeground(Color.WHITE);
        btnDong.setFocusPainted(false);
        btnDong.setBorderPainted(false);
        btnDong.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnDong.addActionListener(e -> quayLai.run());

        JPanel pnlNut = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );
        pnlNut.setBackground(getBackground());

        pnlNut.add(btnDong);

        JPanel pnlBottom = new JPanel(
                new BorderLayout(10, 10)
        );
        pnlBottom.setBackground(getBackground());

        pnlBottom.setBorder(
                BorderFactory.createEmptyBorder(0, 15, 10, 15)
        );

        pnlBottom.add(pnlTongKet, BorderLayout.CENTER);
        pnlBottom.add(pnlNut, BorderLayout.SOUTH);

        add(pnlBottom, BorderLayout.SOUTH);
    }

    // Đọc chi tiết hóa đơn từ DAO
    private void loadChiTietHoaDon() {
        model.setRowCount(0);

        try {
            List<ChiTietHoaDon> dsChiTiet = dao.getByMaHD(maHD);

            if (dsChiTiet == null || dsChiTiet.isEmpty()) {
                lblSoSanPham.setText("Số dòng sản phẩm: 0");

                JOptionPane.showMessageDialog(
                        this,
                        "Hóa đơn chưa có chi tiết hoặc không tìm thấy dữ liệu.",
                        "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE
                );

                return;
            }

            double tongTienHang = 0;
            double tongThue = 0;
            double tongChietKhau = 0;
            double tongThanhToan = 0;

            int stt = 1;

            for (ChiTietHoaDon ct : dsChiTiet) {
                model.addRow(new Object[]{
                    stt++,
                    ct.getMaSP(),
                    ct.getSoLuong(),
                    dinhDangTien(ct.getDonGia()),
                    dinhDangTien(ct.getThanhTien()),
                    dinhDangTien(ct.getPhanTramThue()) + "%",
                    dinhDangTien(ct.getTienThue()),
                    dinhDangTien(ct.getTienChietKhau()),
                    dinhDangTien(ct.getThanhToan())
                });

                tongTienHang += ct.getThanhTien();
                tongThue += ct.getTienThue();
                tongChietKhau += ct.getTienChietKhau();
                tongThanhToan += ct.getThanhToan();
            }

            lblSoSanPham.setText(
                    "Số dòng sản phẩm: " + dsChiTiet.size()
            );

            lblTongTienHang.setText(
                    dinhDangTien(tongTienHang) + " VNĐ"
            );

            lblTongThue.setText(
                    dinhDangTien(tongThue) + " VNĐ"
            );

            lblTongChietKhau.setText(
                    dinhDangTien(tongChietKhau) + " VNĐ"
            );

            lblTongThanhToan.setText(
                    dinhDangTien(tongThanhToan) + " VNĐ"
            );

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Không thể tải chi tiết hóa đơn.\nChi tiết lỗi: "
                            + ex.getMessage(),
                    "Lỗi",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();
        }
    }

    // Định dạng tiền Việt Nam
    private String dinhDangTien(double tien) {
        return dinhDangTien.format(tien);
    }
}

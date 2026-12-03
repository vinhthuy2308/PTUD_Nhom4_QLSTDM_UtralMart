package DAO;


import Entity.HoaDon;
import Entity.ChiTietHoaDon;
import Entity.HoaDonHienThi;
import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ConnectDB.Connect;

public class HoaDonDAO {

    /** Lấy danh sách hóa đơn theo từ khóa, trạng thái, phương thức và khoảng ngày. */
    public List<HoaDonHienThi> layDanhSachHoaDon(
            String tuKhoa, List<String> trangThai, List<String> phuongThuc,
            LocalDate tuNgay, LocalDate denNgay) throws SQLException {

        if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
            throw new IllegalArgumentException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        }

        StringBuilder sql = new StringBuilder("""
            SELECT h.maHD, h.ngayLap, COALESCE(k.hoTen, N'Khách lẻ'),
                   COALESCE(d.tongTruocGiam, h.tongTien, 0),
                   CASE WHEN d.tongTruocGiam IS NULL THEN 0
                        WHEN d.tongTruocGiam - h.tongTien > COALESCE(d.giamTheoDong, 0)
                             THEN d.tongTruocGiam - h.tongTien
                        ELSE COALESCE(d.giamTheoDong, 0) END,
                   COALESCE(h.tongTien, 0),
                   CASE WHEN h.phuongThucTT = N'Chuyển khoản' THEN N'Ngân hàng'
                        ELSE COALESCE(h.phuongThucTT, N'—') END,
                   COALESCE(h.trangThai, N'—')
            FROM HoaDon h
            LEFT JOIN KhachHang k ON h.maKH = k.maKH
            LEFT JOIN (
                SELECT maHD,
                       SUM(COALESCE(thanhTien, soLuong * donGia) + COALESCE(tienThue, 0)) AS tongTruocGiam,
                       SUM(COALESCE(tienChietKhau, 0)) AS giamTheoDong
                FROM ChiTietHoaDon GROUP BY maHD
            ) d ON h.maHD = d.maHD
            WHERE (h.maHD LIKE ? OR k.hoTen LIKE ?)
            """);

        List<Object> thamSo = new ArrayList<>();
        String tuKhoaTim = tuKhoa == null ? "" : tuKhoa.trim();
        thamSo.add("%" + tuKhoaTim + "%");
        thamSo.add("%" + tuKhoaTim + "%");

        if (trangThai != null && !trangThai.isEmpty()) {
            sql.append(" AND h.trangThai IN (").append(placeholders(trangThai.size())).append(")");
            thamSo.addAll(trangThai);
        }
        if (phuongThuc != null && !phuongThuc.isEmpty()) {
            sql.append(" AND h.phuongThucTT IN (").append(placeholders(phuongThuc.size())).append(")");
            thamSo.addAll(phuongThuc);
        }
        if (tuNgay != null) {
            sql.append(" AND h.ngayLap >= ?");
            thamSo.add(java.sql.Date.valueOf(tuNgay));
        }
        if (denNgay != null) {
            sql.append(" AND h.ngayLap < DATEADD(day, 1, ?)");
            thamSo.add(java.sql.Date.valueOf(denNgay));
        }
        sql.append(" ORDER BY h.ngayLap DESC");

        List<HoaDonHienThi> ketQua = new ArrayList<>();
        try (Connection conn = Connect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < thamSo.size(); i++) {
                ps.setObject(i + 1, thamSo.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Timestamp ngayLap = rs.getTimestamp(2);
                    ketQua.add(new HoaDonHienThi(
                            rs.getString(1),
                            ngayLap == null ? null : ngayLap.toLocalDateTime(),
                            rs.getString(3), rs.getDouble(4), rs.getDouble(5),
                            rs.getDouble(6), rs.getString(7), rs.getString(8)));
                }
            }
        }
        return ketQua;
    }

    private String placeholders(int soLuong) {
        return String.join(",", Collections.nCopies(soLuong, "?"));
    }

    public boolean themHoaDon(HoaDon hd) {
        if (hd == null || hd.kiemTraHopLe() != null) return false;

        String sqlHD = """
            INSERT INTO HoaDon
            (maHD, ngayLap, phuongThucTT, trangThai, tongTien,
             tienKhachTra, tienDatCoc, maNV, maKH, maUD)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        String sqlCT = """
            INSERT INTO ChiTietHoaDon
            (maHD, maSP, soLuong, donGia, thanhTien,
             phanTramThue, tienThue, tienChietKhau)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        Connection conn = null;

        try {
            conn = Connect.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psHD = conn.prepareStatement(sqlHD)) {
                psHD.setString(1, hd.getMaHD());
                if (hd.getNgayLap() == null) {
                    psHD.setNull(2, java.sql.Types.TIMESTAMP);
                } else {
                    psHD.setTimestamp(2, java.sql.Timestamp.valueOf(hd.getNgayLap()));
                }
                psHD.setString(3, hd.getPhuongThucTT());
                psHD.setString(4, hd.getTrangThai());
                psHD.setDouble(5, hd.getTongTien());
                psHD.setDouble(6, hd.getTienKhachTra());
                psHD.setDouble(7, hd.getTienDatCoc());
                psHD.setString(8, hd.getMaNV());
                psHD.setString(9, hd.getMaKH());

                if (hd.getMaUD() == null || hd.getMaUD().isBlank()) {
                    psHD.setNull(10, java.sql.Types.VARCHAR);
                } else {
                    psHD.setString(10, hd.getMaUD());
                }

                psHD.executeUpdate();
            }

            try (PreparedStatement psCT = conn.prepareStatement(sqlCT)) {
                for (ChiTietHoaDon ct : hd.getDsChiTiet()) {
                    psCT.setString(1, hd.getMaHD());
                    psCT.setString(2, ct.getMaSP());
                    psCT.setInt(3, ct.getSoLuong());
                    psCT.setDouble(4, ct.getDonGia());
                    psCT.setDouble(5, ct.getThanhTien());
                    psCT.setDouble(6, ct.getPhanTramThue());
                    psCT.setDouble(7, ct.getTienThue());
                    psCT.setDouble(8, ct.getTienChietKhau());
                    psCT.addBatch();
                }
                psCT.executeBatch();
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;

        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public boolean capNhatThanhToan(
            String maHD, String phuongThucTT, double tienKhachTra) {

        if (maHD == null || maHD.isBlank() || !laSoTienHopLe(tienKhachTra)
                || phuongThucTT == null || phuongThucTT.isBlank()) {
            return false;
        }

        String sql = """
            UPDATE HoaDon
            SET phuongThucTT = ?,
                trangThai = N'Đã thanh toán',
                tienKhachTra = ?
            WHERE maHD = ?
            """;

        try (Connection conn = Connect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phuongThucTT);
            ps.setDouble(2, tienKhachTra);
            ps.setString(3, maHD);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean laSoTienHopLe(double giaTri) {
        return Double.isFinite(giaTri) && giaTri >= 0;
    }

}

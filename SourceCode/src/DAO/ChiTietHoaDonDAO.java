
package DAO;

import Entity.ChiTietHoaDon;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ConnectDB.Connect;

public class ChiTietHoaDonDAO {

    // Lấy danh sách chi tiết theo mã hóa đơn
    public List<ChiTietHoaDon> getByMaHD(String maHD) {
        List<ChiTietHoaDon> dsChiTiet = new ArrayList<>();

        String sql = """
            SELECT maHD, maSP, soLuong, donGia, thanhTien,
                   phanTramThue, tienThue, tienChietKhau
            FROM ChiTietHoaDon
            WHERE maHD = ?
            ORDER BY maSP
            """;

        try (Connection conn = Connect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maHD);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChiTietHoaDon ct = new ChiTietHoaDon();

                    ct.setMaHD(rs.getString("maHD"));
                    ct.setMaSP(rs.getString("maSP"));
                    ct.setSoLuong(rs.getInt("soLuong"));
                    ct.setDonGia(rs.getDouble("donGia"));
                    ct.setThanhTien(rs.getDouble("thanhTien"));
                    ct.setPhanTramThue(rs.getDouble("phanTramThue"));
                    ct.setTienThue(rs.getDouble("tienThue"));
                    ct.setTienChietKhau(rs.getDouble("tienChietKhau"));

                    dsChiTiet.add(ct);
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi lấy chi tiết hóa đơn: " + e.getMessage());
        }

        return dsChiTiet;
    }

    // Thêm chi tiết hóa đơn
    public boolean them(ChiTietHoaDon ct) {
        if (ct == null || ct.kiemTraHopLe() != null) return false;

        String sql = """
            INSERT INTO ChiTietHoaDon
                (maHD, maSP, soLuong, donGia, thanhTien,
                 phanTramThue, tienThue, tienChietKhau)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = Connect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ct.getMaHD());
            ps.setString(2, ct.getMaSP());
            ps.setInt(3, ct.getSoLuong());
            ps.setDouble(4, ct.getDonGia());
            ps.setDouble(5, ct.getThanhTien());
            ps.setDouble(6, ct.getPhanTramThue());
            ps.setDouble(7, ct.getTienThue());
            ps.setDouble(8, ct.getTienChietKhau());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi thêm chi tiết hóa đơn: " + e.getMessage());
            return false;
        }
    }

    // Cập nhật chi tiết hóa đơn
    public boolean capNhat(ChiTietHoaDon ct) {
        if (ct == null || ct.kiemTraHopLe() != null) return false;

        String sql = """
            UPDATE ChiTietHoaDon
            SET soLuong = ?,
                donGia = ?,
                thanhTien = ?,
                phanTramThue = ?,
                tienThue = ?,
                tienChietKhau = ?
            WHERE maHD = ? AND maSP = ?
            """;

        try (Connection conn = Connect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, ct.getSoLuong());
            ps.setDouble(2, ct.getDonGia());
            ps.setDouble(3, ct.getThanhTien());
            ps.setDouble(4, ct.getPhanTramThue());
            ps.setDouble(5, ct.getTienThue());
            ps.setDouble(6, ct.getTienChietKhau());
            ps.setString(7, ct.getMaHD());
            ps.setString(8, ct.getMaSP());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi cập nhật chi tiết hóa đơn: " + e.getMessage());
            return false;
        }
    }

    // Xóa một sản phẩm khỏi chi tiết hóa đơn
    public boolean xoa(String maHD, String maSP) {
        String sql = """
            DELETE FROM ChiTietHoaDon
            WHERE maHD = ? AND maSP = ?
            """;

        try (Connection conn = Connect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, maHD);
            ps.setString(2, maSP);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Lỗi xóa chi tiết hóa đơn: " + e.getMessage());
            return false;
        }
    }
}

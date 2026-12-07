package DAO;

import ConnectDB.Connect;
import Util.PhienDangNhap;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class TrangChuNhanVienDAO {
	public record Dong(String ma, LocalDateTime ngay, String lienQuan) {
	}

	public List<Dong> layNamDongGanNhat(String maNV, boolean banHang) throws SQLException {
		PhienDangNhap.yeuCau(banHang ? "HOA_DON_TAO" : "DOI_TRA");
		if (!maNV.equals(PhienDangNhap.getNhanVien().getMaNV()))
			throw new SecurityException("Chỉ xem được hoạt động của nhân viên đang đăng nhập.");
		String sql = banHang ? """
				SELECT TOP (5) h.maHD, h.ngayLap, COALESCE(k.hoTen, N'Khách lẻ')
				FROM dbo.HoaDon h LEFT JOIN dbo.KhachHang k ON k.maKH=h.maKH
				WHERE h.maNV=? AND h.ngayLap >= ? AND h.ngayLap < ?
				ORDER BY h.ngayLap DESC,h.maHD DESC
				""" : """
				SELECT TOP (5) maPhieu, ngayLap, maHD FROM dbo.PhieuDoiTra
				WHERE maNV=? AND ngayLap >= ? AND ngayLap < ?
				ORDER BY ngayLap DESC, maPhieu DESC
				""";
		List<Dong> rows = new ArrayList<>();
		LocalDate homNay = LocalDate.now();
		try (Connection con = Connect.moKetNoiMoi(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, maNV);
			ps.setTimestamp(2, Timestamp.valueOf(homNay.atStartOfDay()));
			ps.setTimestamp(3, Timestamp.valueOf(homNay.plusDays(1).atStartOfDay()));
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next())
					rows.add(new Dong(rs.getString(1), rs.getTimestamp(2).toLocalDateTime(), rs.getString(3)));
			}
		}
		return rows;
	}
}

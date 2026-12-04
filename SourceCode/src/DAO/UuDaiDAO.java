package DAO;

import ConnectDB.Connect;
import Entity.LoaiUuDai;
import Entity.TrangThaiUuDai;
import Entity.UuDai;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;

public class UuDaiDAO {
	private static final String COT = "maUD, tenUD, loaiUuDai, giaTri, ngayBD, ngayKT, "
			+ "giaTriHoaDonToiThieu, chiDanhChoThanhVien, tongSoLuong, soLuotDaDung, trangThai, moTa";

	private UuDai docDong(ResultSet rs) throws SQLException {
		try {
			return new UuDai(rs.getString("maUD"), rs.getString("tenUD"), LoaiUuDai.valueOf(rs.getString("loaiUuDai")),
					rs.getBigDecimal("giaTri"), rs.getTimestamp("ngayBD").toLocalDateTime(),
					rs.getTimestamp("ngayKT").toLocalDateTime(), rs.getBigDecimal("giaTriHoaDonToiThieu"),
					rs.getBoolean("chiDanhChoThanhVien"), rs.getInt("tongSoLuong"), rs.getInt("soLuotDaDung"),
					TrangThaiUuDai.valueOf(rs.getString("trangThai")), rs.getString("moTa"));
		} catch (IllegalArgumentException | NullPointerException ex) {
			throw new SQLException("Dữ liệu ưu đãi không khớp cấu trúc SQL mới.", ex);
		}
	}

	public List<UuDai> getAll() throws SQLException {
		return timTheoTen("");
	}

	public List<UuDai> timTheoTen(String tuKhoa) throws SQLException {
		String mau = "%" + tuKhoa.replace("[", "[[]").replace("%", "[%]").replace("_", "[_]") + "%";
		String sql = "SELECT " + COT + " FROM dbo.UuDai WHERE maUD LIKE ? OR tenUD LIKE ? ORDER BY ngayBD DESC, maUD";
		List<UuDai> result = new ArrayList<>();
		try (Connection con = Connect.moKetNoiMoi(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setNString(1, mau);
			ps.setNString(2, mau);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					result.add(docDong(rs));
				}
			}
		}
		return result;
	}

	public UuDai timTheoMa(String ma) throws SQLException {
		try (Connection con = Connect.moKetNoiMoi()) {
			return docTheoMa(con, ma, false);
		}
	}

	// Khóa bản ghi trong giao dịch hóa đơn để kiểm tra điều kiện trước khi lưu.
	public UuDai timTheoMaDeLuu(Connection con, String ma) throws SQLException {
		yeuCauGiaoDich(con);
		return docTheoMa(con, ma, true);
	}

	private UuDai docTheoMa(Connection con, String ma, boolean khoa) throws SQLException {
		String sql = "SELECT " + COT + " FROM dbo.UuDai " + (khoa ? "WITH (UPDLOCK, HOLDLOCK) " : "")
				+ "WHERE maUD = ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, ma);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? docDong(rs) : null;
			}
		}
	}

	/** Mã xem trước trên form; mã chính thức được cấp lại trong giao dịch lưu. */
	public String taoMaMoi() throws SQLException {
		try (Connection con = Connect.moKetNoiMoi()) {
			return maTiepTheo(con, LocalDate.now().getYear(), false);
		}
	}

	private String maTiepTheo(Connection con, int nam, boolean khoa) throws SQLException {
		String tienTo = "UD" + nam;
		String sql = "SELECT COALESCE(MAX(TRY_CONVERT(INT, RIGHT(maUD, 3))), 0) FROM dbo.UuDai "
				+ (khoa ? "WITH (UPDLOCK, HOLDLOCK) " : "") + "WHERE maUD LIKE ?";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, tienTo + "[0-9][0-9][0-9]");
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next())
					throw new SQLException("Không đọc được số thứ tự ưu đãi.");
				int soTiepTheo = rs.getInt(1) + 1;
				if (soTiepTheo > 999) {
					throw new SQLException("Đã hết số thứ tự ưu đãi 3 chữ số trong năm.");
				}
				return tienTo + String.format(Locale.ROOT, "%03d", soTiepTheo);
			}
		}
	}

	public UuDai them(UuDai u) throws SQLException {
		String sql = "INSERT INTO dbo.UuDai (tenUD, loaiUuDai, giaTri, ngayBD, ngayKT, "
				+ "giaTriHoaDonToiThieu, chiDanhChoThanhVien, tongSoLuong, trangThai, moTa, maUD, soLuotDaDung) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)";
		try (Connection con = Connect.moKetNoiMoi()) {
			con.setAutoCommit(false);
			try {
				String ma = maTiepTheo(con, LocalDate.now().getYear(), true);
				UuDai daLuu = new UuDai(ma, u.getTenUD(), u.getLoaiUuDai(), u.getGiaTri(), u.getNgayBD(), u.getNgayKT(),
						u.getGiaTriHoaDonToiThieu(), u.isChiDanhChoThanhVien(), u.getTongSoLuong(), 0, u.getTrangThai(),
						u.getMoTa());
				try (PreparedStatement ps = con.prepareStatement(sql)) {
					ganThongTin(ps, daLuu);
					if (ps.executeUpdate() != 1)
						throw new SQLException("Không thêm được ưu đãi.");
				}
				con.commit();
				return daLuu;
			} catch (SQLException | RuntimeException ex) {
				try {
					con.rollback();
				} catch (SQLException rollbackError) {
					ex.addSuppressed(rollbackError);
				}
				throw ex;
			}
		}
	}

	public boolean capNhat(UuDai u) throws SQLException {
		// Không ghi đè bộ đếm bằng dữ liệu cũ đang nằm trên form.
		String sql = "UPDATE dbo.UuDai SET tenUD=?, loaiUuDai=?, giaTri=?, ngayBD=?, ngayKT=?, "
				+ "giaTriHoaDonToiThieu=?, chiDanhChoThanhVien=?, tongSoLuong=?, trangThai=?, moTa=? "
				+ "WHERE maUD=? AND soLuotDaDung <= ?";
		try (Connection con = Connect.moKetNoiMoi(); PreparedStatement ps = con.prepareStatement(sql)) {
			ganThongTin(ps, u);
			ps.setInt(12, u.getTongSoLuong());
			return ps.executeUpdate() == 1;
		}
	}

	private void ganThongTin(PreparedStatement ps, UuDai u) throws SQLException {
		ps.setNString(1, u.getTenUD().trim());
		ps.setString(2, u.getLoaiUuDai().name());
		ps.setBigDecimal(3, u.getGiaTri());
		ps.setTimestamp(4, Timestamp.valueOf(u.getNgayBD()));
		ps.setTimestamp(5, Timestamp.valueOf(u.getNgayKT()));
		ps.setBigDecimal(6, u.getGiaTriHoaDonToiThieu());
		ps.setBoolean(7, u.isChiDanhChoThanhVien());
		ps.setInt(8, u.getTongSoLuong());
		ps.setString(9, u.getTrangThai().name());
		ps.setNString(10, u.getMoTa());
		ps.setString(11, u.getMaUD());
	}

	// Gọi đúng một lần trong transaction tạo hóa đơn, sau khi đọc khóa và tính lại.
	// DAO này không commit/rollback hoặc đóng Connection do bên lưu hóa đơn truyền
	// vào.
	public void ghiNhanMotLuot(Connection con, UuDai u, BigDecimal tongGomVat, String maKH) throws SQLException {
		yeuCauGiaoDich(con);
		String sql = """
				UPDATE dbo.UuDai SET soLuotDaDung = soLuotDaDung + 1
				WHERE maUD = ? AND trangThai = 'HOAT_DONG'
				  AND ngayBD <= SYSDATETIME() AND ngayKT > SYSDATETIME()
				  AND soLuotDaDung < tongSoLuong
				  AND giaTriHoaDonToiThieu <= ?
				  AND (chiDanhChoThanhVien = 0 OR EXISTS
				       (SELECT 1 FROM dbo.KhachHang WHERE maKH = ?))
				  AND loaiUuDai = ? AND giaTri = ?
				""";
		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, u.getMaUD());
			ps.setBigDecimal(2, tongGomVat);
			ps.setString(3, maKH);
			ps.setString(4, u.getLoaiUuDai().name());
			ps.setBigDecimal(5, u.getGiaTri());
			if (ps.executeUpdate() != 1) {
				throw new SQLException("Ưu đãi đã thay đổi, hết lượt hoặc không còn đủ điều kiện.");
			}
		}
	}

	private void yeuCauGiaoDich(Connection con) throws SQLException {
		if (con == null || con.isClosed() || con.getAutoCommit()) {
			throw new SQLException("Phải dùng Connection của transaction lưu hóa đơn.");
		}
	}
}

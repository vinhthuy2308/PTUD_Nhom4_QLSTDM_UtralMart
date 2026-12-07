package DAO;

import ConnectDB.Connect;
import Entity.DanhMucSanPham;
import Entity.NhaCungCap;
import Entity.SanPham;
import Entity.Thue;

import java.sql.*;
import java.util.*;

public class SanPhamDAO {
	private static final String SELECT_SAN_PHAM = "SELECT s.maSP, s.tenSP, s.donGiaNhap, s.soLuongTon, "
			+ "s.thongSoKyThuat, s.trangThaiSanPham, s.giaBan, " + "s.maDM, s.maNCC, s.duongDanAnh, s.quanLySerial, "
			+ "dm.tenDM, dm.tyLeLoiNhuan, dm.moTa, " + "t.maThue, t.tenThue, t.phanTram, "
			+ "ncc.tenNCC, ncc.soDienThoai, ncc.diaChi " + "FROM dbo.SanPham s "
			+ "LEFT JOIN dbo.DanhMucSanPham dm ON dm.maDM = s.maDM " + "LEFT JOIN dbo.Thue t ON t.maThue = dm.maThue "
			+ "LEFT JOIN dbo.NhaCungCap ncc ON ncc.maNCC = s.maNCC ";

	private SanPham docSanPham(ResultSet rs) throws SQLException {
		String maThue = rs.getString("maThue");
		Thue thue = maThue == null ? null : new Thue(maThue, rs.getString("tenThue"), rs.getBigDecimal("phanTram"));

		String maDM = rs.getString("maDM");
		DanhMucSanPham danhMuc = maDM == null ? null
				: new DanhMucSanPham(maDM, rs.getString("tenDM"), rs.getBigDecimal("tyLeLoiNhuan"),
						rs.getString("moTa"), thue);

		String maNCC = rs.getString("maNCC");
		NhaCungCap nhaCungCap = maNCC == null ? null
				: new NhaCungCap(maNCC, rs.getString("tenNCC"), rs.getString("soDienThoai"), rs.getString("diaChi"));

		return new SanPham(rs.getString("maSP"), rs.getString("tenSP"), rs.getBigDecimal("donGiaNhap"),
				rs.getInt("soLuongTon"), rs.getString("thongSoKyThuat"), rs.getBoolean("trangThaiSanPham"),
				rs.getString("duongDanAnh"), danhMuc, nhaCungCap,
				rs.getBoolean("quanLySerial"));
	}

	public List<SanPham> getAll() throws SQLException {
		return truyVan(SELECT_SAN_PHAM + "ORDER BY s.maSP");
	}

	public SanPham timTheoMa(String maSP) throws SQLException {
		List<SanPham> ketQua = truyVan(SELECT_SAN_PHAM + "WHERE s.maSP = ?", maSP);
		return ketQua.isEmpty() ? null : ketQua.get(0);
	}

	public List<SanPham> timTheoTen(String tuKhoa) throws SQLException {
		String mauTim = "%" + tuKhoa + "%";
		return truyVan(SELECT_SAN_PHAM + "WHERE s.tenSP LIKE ? OR s.maSP LIKE ? ORDER BY s.maSP", mauTim, mauTim);
	}

	public List<SanPham> timTheoDanhMuc(String maDM) throws SQLException {
		return truyVan(SELECT_SAN_PHAM + "WHERE s.maDM = ? ORDER BY s.maSP", maDM);
	}

	private List<SanPham> truyVan(String sql, String... thamSo) throws SQLException {
		List<SanPham> danhSach = new ArrayList<>();

		try (PreparedStatement ps = Connect.layKetNoi().prepareStatement(sql)) {
			for (int i = 0; i < thamSo.length; i++) {
				ps.setNString(i + 1, thamSo[i]);
			}

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					danhSach.add(docSanPham(rs));
				}
			}
		}

		return danhSach;
	}

	public String phatSinhMaSP() throws SQLException {
		String sql = "SELECT MAX(TRY_CONVERT(INT, SUBSTRING(maSP, 3, 20))) " + "FROM dbo.SanPham WHERE maSP LIKE 'SP%'";

		try (Statement st = Connect.layKetNoi().createStatement(); ResultSet rs = st.executeQuery(sql)) {
			int soTiepTheo = rs.next() ? rs.getInt(1) + 1 : 1;
			return String.format(Locale.ROOT, "SP%05d", soTiepTheo);
		}
	}

	public boolean kiemTraTrung(String maSP, String tenSP) throws SQLException {
		String sql = "SELECT COUNT(*) FROM dbo.SanPham WHERE maSP = ? OR tenSP = ?";

		try (PreparedStatement ps = Connect.layKetNoi().prepareStatement(sql)) {
			ps.setString(1, maSP);
			ps.setNString(2, tenSP);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() && rs.getInt(1) > 0;
			}
		}
	}

	public boolean them(SanPham sanPham) throws SQLException {
		String sql = "INSERT INTO dbo.SanPham " + "(tenSP, donGiaNhap, soLuongTon, thongSoKyThuat, "
				+ "trangThaiSanPham, giaBan, maDM, maNCC, duongDanAnh, quanLySerial, maSP) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		try (PreparedStatement ps = Connect.layKetNoi().prepareStatement(sql)) {
			ganThamSoLuu(ps, sanPham);
			return ps.executeUpdate() == 1;
		}
	}

	public boolean capNhat(SanPham sanPham) throws SQLException {
		String sql = "UPDATE dbo.SanPham " + "SET tenSP = ?, donGiaNhap = ?, soLuongTon = ?, "
				+ "thongSoKyThuat = ?, trangThaiSanPham = ?, giaBan = ?, "
				+ "maDM = ?, maNCC = ?, duongDanAnh = ?, quanLySerial = ? WHERE maSP = ?";

		try (PreparedStatement ps = Connect.layKetNoi().prepareStatement(sql)) {
			ganThamSoLuu(ps, sanPham);
			return ps.executeUpdate() == 1;
		}
	}

	private void ganThamSoLuu(PreparedStatement ps, SanPham sanPham) throws SQLException {
		ps.setNString(1, sanPham.getTenSP());
		ps.setBigDecimal(2, sanPham.getDonGiaNhap());
		ps.setInt(3, sanPham.getSoLuongTon());
		ps.setNString(4, sanPham.getThongSoKyThuat());
		ps.setBoolean(5, sanPham.isTrangThaiSanPham());
		ps.setBigDecimal(6, sanPham.getGiaBan());
		ps.setString(7, sanPham.getMaDM());
		ps.setString(8, sanPham.getMaNCC());
		ps.setNString(9, sanPham.getDuongDanAnh());
		ps.setBoolean(10, sanPham.isQuanLySerial());
		ps.setString(11, sanPham.getMaSP());
	}

	public boolean kiemTraTon(String maSP, int soLuong) throws SQLException {
		String sql = "SELECT soLuongTon FROM dbo.SanPham WHERE maSP = ?";

		try (PreparedStatement ps = Connect.layKetNoi().prepareStatement(sql)) {
			ps.setString(1, maSP);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() && rs.getInt("soLuongTon") >= soLuong;
			}
		}
	}

	public boolean giamTonKho(String maSP, int soLuong) throws SQLException {
		return capNhatTon(maSP, soLuong, false);
	}

	public boolean tangTonKho(String maSP, int soLuong) throws SQLException {
		return capNhatTon(maSP, soLuong, true);
	}

	private boolean capNhatTon(String maSP, int soLuong, boolean tang) throws SQLException {
		if (soLuong <= 0) {
			throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
		}

		String sql = tang ? "UPDATE dbo.SanPham SET soLuongTon = soLuongTon + ? WHERE maSP = ?"
				: "UPDATE dbo.SanPham SET soLuongTon = soLuongTon - ? " + "WHERE maSP = ? AND soLuongTon >= ?";

		try (PreparedStatement ps = Connect.layKetNoi().prepareStatement(sql)) {
			ps.setInt(1, soLuong);
			ps.setString(2, maSP);

			if (!tang) {
				ps.setInt(3, soLuong);
			}

			return ps.executeUpdate() == 1;
		}
	}

	public List<String[]> getDanhMuc() throws SQLException {
		String sql = "SELECT dm.maDM, dm.tenDM, t.maThue, t.tenThue, t.phanTram " + "FROM dbo.DanhMucSanPham dm "
				+ "LEFT JOIN dbo.Thue t ON t.maThue = dm.maThue " + "ORDER BY dm.tenDM";

		List<String[]> danhSach = new ArrayList<>();
		try (Statement st = Connect.layKetNoi().createStatement(); ResultSet rs = st.executeQuery(sql)) {
			while (rs.next()) {
				danhSach.add(new String[] { rs.getString("maDM"), rs.getString("tenDM"), rs.getString("maThue"),
						rs.getString("tenThue"), rs.getString("phanTram") });
			}
		}

		return danhSach;
	}

	public List<String[]> getNhaCungCap() throws SQLException {
		String sql = "SELECT maNCC, tenNCC FROM dbo.NhaCungCap ORDER BY tenNCC";

		List<String[]> danhSach = new ArrayList<>();
		try (Statement st = Connect.layKetNoi().createStatement(); ResultSet rs = st.executeQuery(sql)) {
			while (rs.next()) {
				danhSach.add(new String[] { rs.getString("maNCC"), rs.getString("tenNCC") });
			}
		}

		return danhSach;
	}

	public boolean capNhatDuongDanAnh(String maSP, String duongDanAnh) throws SQLException {
		String sql = "UPDATE dbo.SanPham SET duongDanAnh = ? WHERE maSP = ?";

		try (PreparedStatement ps = Connect.layKetNoi().prepareStatement(sql)) {
			ps.setNString(1, duongDanAnh);
			ps.setString(2, maSP);
			return ps.executeUpdate() == 1;
		}
	}

	// Tìm theo mã, tên, danh mục và trạng thái.
	// Trả tối đa 101 dòng để GUI biết có kết quả vượt giới hạn 100.
	public List<SanPham> timTheoDieuKien(String tuKhoa, String maDM, Boolean trangThai) throws SQLException {

		String q = tuKhoa == null ? "" : tuKhoa.trim();

		if (q.isEmpty() && maDM == null && trangThai == null) {
			return List.of();
		}

		StringBuilder sql = new StringBuilder(SELECT_SAN_PHAM.replaceFirst("SELECT ", "SELECT TOP (101) "));
		sql.append("WHERE 1 = 1 ");

		if (!q.isEmpty()) {
			sql.append("AND (CHARINDEX(?, s.maSP) > 0 " + "OR CHARINDEX(?, s.tenSP) > 0) ");
		}

		if (maDM != null) {
			sql.append("AND s.maDM = ? ");
		}

		if (trangThai != null) {
			sql.append("AND COALESCE(s.trangThaiSanPham, 0) = ? ");
		}

		sql.append("ORDER BY s.maSP");

		List<SanPham> ketQua = new ArrayList<>();

		try (Connection con = Connect.moKetNoiMoi(); PreparedStatement ps = con.prepareStatement(sql.toString())) {

			ps.setQueryTimeout(10);
			int viTri = 1;

			if (!q.isEmpty()) {
				ps.setString(viTri++, q);
				ps.setNString(viTri++, q);
			}

			if (maDM != null) {
				ps.setString(viTri++, maDM);
			}

			if (trangThai != null) {
				ps.setBoolean(viTri, trangThai);
			}

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					ketQua.add(docSanPham(rs));
				}
			}
		}

		return ketQua;
	}

	// Sinh mã dự kiến theo tiền tố, ví dụ MG00007.
	public String phatSinhMaSPTheoTienTo(String tienTo) throws SQLException {
		String sql = "SELECT COALESCE(MAX(TRY_CONVERT(INT, " + "SUBSTRING(maSP, 3, 50))), 0) "
				+ "FROM dbo.SanPham WHERE maSP LIKE ?";

		try (Connection con = Connect.moKetNoiMoi(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, tienTo + "%");

			try (ResultSet rs = ps.executeQuery()) {
				rs.next();
				int soTiepTheo = rs.getInt(1) + 1;
				return tienTo + String.format(Locale.ROOT, "%05d", soTiepTheo);
			}
		}
	}
}

package DAO;

import ConnectDB.Connect;
import Entity.DanhMucSanPham;
import Entity.Thue;

import java.sql.*;
import java.util.*;
//import java.math.BigDecimal;

public class DanhMucSanPhamDAO {
	private static final String SELECT_DANH_MUC = "SELECT dm.maDM, dm.tenDM, dm.tyLeLoiNhuan, dm.moTa, "
			+ "t.maThue, t.tenThue, t.phanTram " + "FROM dbo.DanhMucSanPham dm "
			+ "LEFT JOIN dbo.Thue t ON t.maThue = dm.maThue ";

	public List<DanhMucSanPham> getAll() throws SQLException {
		String sql = SELECT_DANH_MUC + "ORDER BY dm.tenDM";
		List<DanhMucSanPham> danhSach = new ArrayList<DanhMucSanPham>();

		try (Connection con = Connect.moKetNoiMoi();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				danhSach.add(docDanhMuc(rs));
			}
		}

		return danhSach;
	}

	public DanhMucSanPham timTheoMa(String maDM) throws SQLException {
		String sql = SELECT_DANH_MUC + "WHERE dm.maDM = ?";

		try (Connection con = Connect.moKetNoiMoi(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, maDM);

			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? docDanhMuc(rs) : null;
			}
		}
	}

	public String xemTruocMa() throws SQLException {
		try (Connection con = Connect.moKetNoiMoi()) {
			return maKeTiep(con);
		}
	}

	private String maKeTiep(Connection con) throws SQLException {
		String sql = "SELECT MAX(TRY_CONVERT(bigint, SUBSTRING(maDM, 3, 50))) "
				+ "FROM dbo.DanhMucSanPham WITH (UPDLOCK, HOLDLOCK) "
				+ "WHERE maDM LIKE 'DM[0-9]%' AND SUBSTRING(maDM, 3, 50) NOT LIKE '%[^0-9]%'";
		try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			rs.next();
			return String.format(Locale.ROOT, "DM%03d", Math.addExact(rs.getLong(1), 1L));
		}
	}

	public String themTuDong(DanhMucSanPham dm) throws SQLException {
		try (Connection con = Connect.moKetNoiMoi()) {
			con.setAutoCommit(false);
			try {
				String ma = maKeTiep(con);
				if (!chen(con, ma, dm)) throw new SQLException("Chưa lưu được danh mục.");
				con.commit();
				return ma;
			} catch (SQLException | RuntimeException ex) {
				con.rollback();
				throw ex;
			}
		}
	}

	public boolean them(DanhMucSanPham danhMuc) throws SQLException {
		try (Connection con = Connect.moKetNoiMoi()) {
			return chen(con, danhMuc.getMaDM(), danhMuc);
		}
	}

	private boolean chen(Connection con, String ma, DanhMucSanPham danhMuc) throws SQLException {
		String sql = "INSERT INTO dbo.DanhMucSanPham " + "(maDM, tenDM, tyLeLoiNhuan, moTa, maThue) "
				+ "VALUES (?, ?, ?, ?, ?)";

		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, ma);
			ps.setNString(2, danhMuc.getTenDM());
			ps.setBigDecimal(3, danhMuc.getTyLeLoiNhuan());
			ps.setNString(4, danhMuc.getMoTa());

			Thue thue = danhMuc.getThue();
			if (thue == null) {
				ps.setNull(5, Types.VARCHAR);
			} else {
				ps.setString(5, thue.getMaThue());
			}

			return ps.executeUpdate() == 1;
		}
	}

	public boolean capNhat(DanhMucSanPham danhMuc) throws SQLException {
		String sql = "UPDATE dbo.DanhMucSanPham SET tenDM=?, tyLeLoiNhuan=?, moTa=?, maThue=? WHERE maDM=?";
		try (Connection con = Connect.moKetNoiMoi(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setNString(1, danhMuc.getTenDM());
			ps.setBigDecimal(2, danhMuc.getTyLeLoiNhuan());
			ps.setNString(3, danhMuc.getMoTa());
			ps.setString(4, danhMuc.getThue() == null ? null : danhMuc.getThue().getMaThue());
			ps.setString(5, danhMuc.getMaDM());
			return ps.executeUpdate() == 1;
		}
	}

	public boolean xoa(String maDM) throws SQLException {
		try (Connection con = Connect.moKetNoiMoi();
				PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.DanhMucSanPham WHERE maDM=?")) {
			ps.setString(1, maDM);
			return ps.executeUpdate() == 1;
		}
	}

	private DanhMucSanPham docDanhMuc(ResultSet rs) throws SQLException {
		String maThue = rs.getString("maThue");
		Thue thue = null;

		if (maThue != null) {
			thue = new Thue(maThue, rs.getString("tenThue"), rs.getBigDecimal("phanTram"));
		}

		return new DanhMucSanPham(rs.getString("maDM"), rs.getString("tenDM"), rs.getBigDecimal("tyLeLoiNhuan"),
				rs.getString("moTa"), thue);
	}
}

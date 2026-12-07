package DAO;

import ConnectDB.Connect;
import Entity.NhaCungCap;
import java.sql.*;
import java.util.*;

public class NhaCungCapDAO {
	public String taoMaMoi() throws SQLException {
		try (Connection con = Connect.moKetNoiMoi()) {
			return maTiepTheo(con, false);
		}
	}

	private String maTiepTheo(Connection con, boolean khoa) throws SQLException {
		String sql = "SELECT COALESCE(MAX(TRY_CONVERT(INT, SUBSTRING(maNCC, 4, 47))), 0) " + "FROM dbo.NhaCungCap "
				+ (khoa ? "WITH (UPDLOCK, HOLDLOCK) " : "") + "WHERE maNCC LIKE 'NCC[0-9]%' "
				+ "AND SUBSTRING(maNCC, 4, 47) NOT LIKE '%[^0-9]%'";
		try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
			if (!rs.next())
				throw new SQLException("Không đọc được số thứ tự nhà cung cấp.");
			int hienTai = rs.getInt(1);
			if (hienTai == Integer.MAX_VALUE)
				throw new SQLException("Đã hết phạm vi số thứ tự nhà cung cấp.");
			return "NCC" + String.format(Locale.ROOT, "%03d", hienTai + 1);
		}
	}

	public NhaCungCap themTuDong(NhaCungCap duLieu) throws SQLException {
		String sql = "INSERT INTO dbo.NhaCungCap(maNCC,tenNCC,soDienThoai,diaChi) VALUES(?,?,?,?)";
		try (Connection con = Connect.moKetNoiMoi()) {
			con.setAutoCommit(false);
			try {
				String ma = maTiepTheo(con, true);
				NhaCungCap daLuu = new NhaCungCap(ma, duLieu.getTenNCC(), duLieu.getSoDienThoai(), duLieu.getDiaChi());
				try (PreparedStatement ps = con.prepareStatement(sql)) {
					ps.setString(1, ma);
					ps.setNString(2, daLuu.getTenNCC());
					ps.setString(3, daLuu.getSoDienThoai());
					ps.setNString(4, daLuu.getDiaChi());
					if (ps.executeUpdate() != 1)
						throw new SQLException("Không thêm được nhà cung cấp.");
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

	public List<NhaCungCap> getAll() throws SQLException {
		List<NhaCungCap> a = new ArrayList<NhaCungCap>();

		try (Connection con = Connect.moKetNoiMoi();
				Statement s = con.createStatement();
				ResultSet r = s
						.executeQuery("SELECT maNCC,tenNCC,soDienThoai,diaChi,dangHopTac FROM NhaCungCap ORDER BY tenNCC")) {
			while (r.next()) {
				NhaCungCap n = new NhaCungCap(r.getString(1), r.getString(2), r.getString(3), r.getString(4));
				n.setDangHopTac(r.getBoolean("dangHopTac"));
				a.add(n);
			}
		}

		return a;
	}

	public NhaCungCap timTheoMa(String ma) throws SQLException {
		for (NhaCungCap n : getAll())
			if (n.getMaNCC().equals(ma))
				return n;

		return null;
	}

	public boolean them(NhaCungCap n) throws SQLException {
		try (Connection con = Connect.moKetNoiMoi();
				PreparedStatement p = con
						.prepareStatement("INSERT INTO NhaCungCap(maNCC,tenNCC,soDienThoai,diaChi) VALUES(?,?,?,?)")) {
			p.setString(1, n.getMaNCC());
			p.setString(2, n.getTenNCC());
			p.setString(3, n.getSoDienThoai());
			p.setString(4, n.getDiaChi());

			return p.executeUpdate() == 1;
		}
	}

	public boolean capNhat(NhaCungCap n) throws SQLException {
		String sql = "UPDATE dbo.NhaCungCap SET tenNCC=?, soDienThoai=?, diaChi=?, dangHopTac=? WHERE maNCC=?";
		try (Connection con = Connect.moKetNoiMoi(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setNString(1, n.getTenNCC());
			ps.setString(2, n.getSoDienThoai());
			ps.setNString(3, n.getDiaChi());
			ps.setBoolean(4, n.isDangHopTac());
			ps.setString(5, n.getMaNCC());
			return ps.executeUpdate() == 1;
		}
	}

	public boolean xoa(String maNCC) throws SQLException {
		try (Connection con = Connect.moKetNoiMoi();
				PreparedStatement ps = con.prepareStatement("DELETE FROM dbo.NhaCungCap WHERE maNCC=?")) {
			ps.setString(1, maNCC);
			return ps.executeUpdate() == 1;
		}
	}
}

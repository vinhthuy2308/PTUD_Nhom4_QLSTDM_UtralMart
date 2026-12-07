package DAO;

import ConnectDB.Connect;
import Entity.ChiTietHoaDon;
import Entity.HoaDon;
import Entity.SanPham;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ChiTietHoaDonDAO {

	private static final String SQL_DOC = """
			SELECT ct.maSP, sp.tenSP, ct.soLuong, ct.donGia,
			       ct.phanTramThue, ct.thanhTien,
			       ct.tienThue, ct.tienChietKhau, h.giaDaGomVat, h.thueSauChietKhau,
                   ct.maUuDaiSanPham,ct.tenUuDaiSanPham,ct.loaiUuDaiSanPham,ct.giaTriUuDaiSanPham,ct.giamToiDaUuDaiSanPham
			FROM dbo.ChiTietHoaDon ct
			JOIN dbo.HoaDon h ON h.maHD = ct.maHD
			JOIN dbo.SanPham sp ON sp.maSP = ct.maSP
			WHERE ct.maHD = ?
			ORDER BY ct.thuTuDong, ct.maSP
			""";

	private static final String SQL_THEM = """
			INSERT INTO dbo.ChiTietHoaDon
			    (maHD, maSP, soLuong, donGia, thanhTien,
			     phanTramThue, tienThue, tienChietKhau, thuTuDong,
                 maUuDaiSanPham,tenUuDaiSanPham,loaiUuDaiSanPham,giaTriUuDaiSanPham,giamToiDaUuDaiSanPham)
			VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
			""";

	// Màn hình xem chi tiết gọi hàm này khi chỉ có mã hóa đơn.
	public List<ChiTietHoaDon> getByMaHD(String maHD) throws SQLException {
        HoaDon hd=new HoaDonDAO().timTheoMa(maHD);
        return hd==null?java.util.List.of():hd.getDsChiTiet();
    }

	// Dùng khi DAO đã có hóa đơn cha và cần nạp danh sách dòng hàng.
	void docChiTiet(Connection con, HoaDon hoaDon) throws SQLException {
        java.util.Map<String, BigDecimal[]> doiChieu = new java.util.HashMap<>();
		try (PreparedStatement ps = con.prepareStatement(SQL_DOC)) {
			ps.setString(1, hoaDon.getMaHD());

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					hoaDon.setGiaDaGomVat(rs.getBoolean("giaDaGomVat"));
                    hoaDon.setThueSauChietKhau(rs.getBoolean("thueSauChietKhau"));
					SanPham sanPham = new SanPham();
					sanPham.setMaSP(rs.getString("maSP"));
					sanPham.setTenSP(rs.getString("tenSP"));

					Entity.UuDai ud = null;
                    if (rs.getString("maUuDaiSanPham") != null) {
                        ud = new Entity.UuDai(); ud.setMaUD(rs.getString("maUuDaiSanPham"));
                        ud.setTenUD(rs.getString("tenUuDaiSanPham"));
                        ud.setLoaiUuDai(Entity.LoaiUuDai.valueOf(rs.getString("loaiUuDaiSanPham")));
                        ud.setGiaTri(rs.getBigDecimal("giaTriUuDaiSanPham"));
                        ud.cauHinh(Entity.PhamViUuDai.SAN_PHAM,docSo(rs,"giamToiDaUuDaiSanPham"),1,0,
                                false,false,List.of(),List.of(),java.util.Set.of());
                    }
                    ChiTietHoaDon chiTiet = new ChiTietHoaDon(hoaDon, sanPham, rs.getInt("soLuong"),
							docSo(rs, "donGia"), docSo(rs, "phanTramThue"), ud);

					hoaDon.themChiTiet(chiTiet);
                    doiChieu.put(sanPham.getMaSP(),new BigDecimal[]{docSo(rs,"thanhTien"),docSo(rs,"tienThue"),docSo(rs,"tienChietKhau")});
				}
			}
		}
        for(ChiTietHoaDon ct:hoaDon.getDsChiTiet()) {
            BigDecimal[] cu=doiChieu.get(ct.getSanPham().getMaSP());
            if(ct.getThanhTien().compareTo(cu[0])!=0 || ct.getTienThue().compareTo(cu[1])!=0
                    || ct.getTienChietKhau().compareTo(cu[2])!=0)
                throw new SQLException("Không tái lập được tiền lịch sử dòng " + ct.getSanPham().getMaSP());
        }
		Map<String, List<String>> serialTheoSanPham = new HashMap<>();
		try (PreparedStatement ps = con.prepareStatement("""
				SELECT maSP, soSerial FROM dbo.ChiTietHoaDonSerial
				WHERE maHD = ? ORDER BY maSP, soSerial
				""")) {
			ps.setString(1, hoaDon.getMaHD());
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					serialTheoSanPham.computeIfAbsent(rs.getString("maSP"), ma -> new ArrayList<>())
							.add(rs.getString("soSerial"));
				}
			}
		}
		for (ChiTietHoaDon ct : hoaDon.getDsChiTiet()) {
			ct.ganSerial(serialTheoSanPham.getOrDefault(ct.getSanPham().getMaSP(), List.of()));
		}
	}

	// HoaDonDAO truyền vào kết nối của giao dịch đang lưu hóa đơn.
	void them(Connection con, ChiTietHoaDon chiTiet) throws SQLException {
		try (PreparedStatement ps = con.prepareStatement(SQL_THEM)) {
			ps.setString(1, chiTiet.getHoaDon().getMaHD());
			ps.setString(2, chiTiet.getSanPham().getMaSP());
			ps.setInt(3, chiTiet.getSoLuong());
			ps.setBigDecimal(4, chiTiet.getDonGia());
			ps.setBigDecimal(5, chiTiet.getThanhTien());
			ps.setBigDecimal(6, chiTiet.getPhanTramThue());
			ps.setBigDecimal(7, chiTiet.getTienThue());
			ps.setBigDecimal(8, chiTiet.getTienChietKhau());
            ps.setInt(9, chiTiet.getHoaDon().getDsChiTiet().indexOf(chiTiet)+1);
            Entity.UuDai u=chiTiet.getUuDaiSanPham();
            ps.setString(10,u==null?null:u.getMaUD());ps.setNString(11,u==null?null:u.getTenUD());
            ps.setString(12,u==null?null:u.getLoaiUuDai().name());ps.setBigDecimal(13,u==null?null:u.getGiaTri());
            ps.setBigDecimal(14,u==null?BigDecimal.ZERO:u.getGiamToiDa());

			if (ps.executeUpdate() != 1) {
				throw new SQLException("Không lưu được dòng chi tiết hóa đơn.");
			}
		}
	}

	void luuSerial(Connection con, ChiTietHoaDon ct) throws SQLException {
		String maSP = ct.getSanPham().getMaSP();
		boolean batBuoc;
		try (PreparedStatement ps = con.prepareStatement("SELECT quanLySerial FROM dbo.SanPham WHERE maSP = ?")) {
			ps.setString(1, maSP);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next())
					throw new SQLException("Không tìm thấy sản phẩm " + maSP);
				batBuoc = rs.getBoolean(1);
			}
		}
		List<String> serial = ct.getDsSerial();
		if (serial.size() != (batBuoc ? ct.getSoLuong() : 0)) {
			throw new SQLException("Số serial không khớp yêu cầu của sản phẩm " + maSP);
		}
		if (serial.isEmpty())
			return;

		Set<String> daNhap = new HashSet<>();
		try (PreparedStatement ps = con
				.prepareStatement("INSERT INTO dbo.ChiTietHoaDonSerial(maHD, maSP, soSerial) VALUES (?, ?, ?)")) {
			for (String ma : serial) {
				String giaTri = ma.trim();
				if (giaTri.isEmpty() || giaTri.length() > 100 || !daNhap.add(giaTri.toUpperCase(Locale.ROOT))) {
					throw new SQLException("Serial không hợp lệ hoặc trùng trong dòng " + maSP);
				}
				ps.setString(1, ct.getHoaDon().getMaHD());
				ps.setString(2, maSP);
				ps.setNString(3, giaTri);
				ps.addBatch();
			}
			ps.executeBatch();
		}
	}

	private BigDecimal docSo(ResultSet rs, String tenCot) throws SQLException {
		BigDecimal giaTri = rs.getBigDecimal(tenCot);
		return giaTri == null ? BigDecimal.ZERO : giaTri;
	}
}
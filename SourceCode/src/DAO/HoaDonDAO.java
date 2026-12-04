package DAO;

import ConnectDB.Connect;
import DTO.HoaDonHienThi;
import Entity.ChiTietHoaDon;
import Entity.HoaDon;
import Entity.KhachHang;
import Entity.NhanVien;

import java.sql.Connection;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public class HoaDonDAO {

	private static final DateTimeFormatter DINH_DANG_NGAY_MA = DateTimeFormatter.ofPattern("ddMMyyyy", Locale.ROOT);

	private static final String SQL_THEM_HOA_DON = """
			INSERT INTO dbo.HoaDon
			    (maHD, ngayLap, phuongThucTT, trangThai, tongTien,
			     tienKhachTra, tienDatCoc, maNV, maKH, maUD, giaDaGomVat)
			VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
			""";

	private static final String SQL_TRU_TON = """
			UPDATE dbo.SanPham
			SET soLuongTon = soLuongTon - ?
			WHERE maSP = ?
			  AND trangThaiSanPham = 1
			  AND soLuongTon >= ?
			""";

	private final ChiTietHoaDonDAO chiTietHoaDonDAO = new ChiTietHoaDonDAO();
	private final KhachHangDAO khachHangDAO = new KhachHangDAO();

	public HoaDon timTheoMa(String maHD) throws SQLException {
		String sql = """
				SELECT h.maHD, h.ngayLap, h.phuongThucTT, h.trangThai, h.giaDaGomVat,
				       h.tongTien, h.tienKhachTra, h.tienDatCoc,
				       n.maNV, n.hoTen AS tenNhanVien,
				       k.maKH, k.hoTen AS tenKhachHang, k.soDienThoai,
				       h.maUD AS maUuDai, u.tenUD AS tenUuDai
				FROM dbo.HoaDon h
				LEFT JOIN dbo.NhanVien n ON n.maNV = h.maNV
				LEFT JOIN dbo.KhachHang k ON k.maKH = h.maKH
				LEFT JOIN dbo.UuDai u ON u.maUD = h.maUD
				WHERE h.maHD = ?
				""";
		try (Connection con = Connect.moKetNoiMoi()) {
			HoaDon hoaDon;
			try (PreparedStatement ps = con.prepareStatement(sql)) {
				ps.setString(1, maHD);
				try (ResultSet rs = ps.executeQuery()) {
					if (!rs.next())
						return null;
					Timestamp ngayLap = rs.getTimestamp("ngayLap");
					String maNV = rs.getString("maNV");
					NhanVien nhanVien = null;
					if (maNV != null) {
						nhanVien = new NhanVien();
						nhanVien.setMaNV(maNV);
						String tenNhanVien = rs.getString("tenNhanVien");
						nhanVien.setHoTen(tenNhanVien == null || tenNhanVien.isBlank() ? maNV : tenNhanVien);
					}
					KhachHang khachHang = null;
					if (rs.getString("maKH") != null) {
						khachHang = new KhachHang();
						khachHang.setMaKH(rs.getString("maKH"));
						khachHang.setHoTen(rs.getString("tenKhachHang"));
						khachHang.setSoDienThoai(rs.getString("soDienThoai"));
					}
					// Thông tin ưu đãi phục vụ in lại; không tính lại hóa đơn lịch sử.
					Entity.UuDai uuDai = null;
					if (rs.getString("maUuDai") != null) {
						uuDai = new Entity.UuDai();
						uuDai.setMaUD(rs.getString("maUuDai"));
						uuDai.setTenUD(rs.getString("tenUuDai"));
					}
					hoaDon = new HoaDon(rs.getString("maHD"), ngayLap == null ? null : ngayLap.toLocalDateTime(),
							rs.getString("phuongThucTT"), rs.getString("trangThai"), soTien(rs, "tongTien"),
							soTien(rs, "tienKhachTra"), soTien(rs, "tienDatCoc"), nhanVien, khachHang, uuDai, null);
					hoaDon.setGiaDaGomVat(rs.getBoolean("giaDaGomVat"));
				}
			}
			chiTietHoaDonDAO.docChiTiet(con, hoaDon);
			return hoaDon;
		}
	}

	private static BigDecimal soTien(ResultSet rs, String cot) throws SQLException {
		BigDecimal soTien = rs.getBigDecimal(cot);
		return soTien == null ? BigDecimal.ZERO : soTien;
	}

	public List<HoaDonHienThi> layDanhSachHoaDon(String tuKhoa, List<String> trangThai, List<String> phuongThuc,
			LocalDate tuNgay, LocalDate denNgay, String maNhanVien, LocalDateTime hienTai) throws SQLException {

		if (hienTai == null) {
			throw new IllegalArgumentException("Thiếu thời điểm xem hóa đơn.");
		}

		if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
			throw new IllegalArgumentException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
		}

		StringBuilder sql = new StringBuilder("""
				SELECT h.maHD, h.ngayLap,
				       COALESCE(k.hoTen, N'Khách lẻ') AS tenKhachHang,
				       COALESCE(d.tongTruocGiam, h.tongTien, 0) AS tongTruocGiam,
				       CASE
				           WHEN d.tongTruocGiam IS NULL THEN 0
				           WHEN d.tongTruocGiam - h.tongTien
				                   > COALESCE(d.giamTheoDong, 0)
				               THEN d.tongTruocGiam - h.tongTien
				           ELSE COALESCE(d.giamTheoDong, 0)
				       END AS tienUuDai,
				       COALESCE(h.tongTien, 0) AS thanhTien,
				       CASE WHEN h.phuongThucTT = N'Chuyển khoản'
				            THEN N'Ngân hàng'
				            ELSE COALESCE(h.phuongThucTT, N'—')
				       END AS phuongThucHienThi,
				       COALESCE(h.trangThai, N'—') AS trangThai
				FROM dbo.HoaDon h
				LEFT JOIN dbo.KhachHang k ON k.maKH = h.maKH
				LEFT JOIN (
				    SELECT ct.maHD,
				           SUM(COALESCE(ct.thanhTien, ct.soLuong * ct.donGia)
				               + CASE WHEN h2.giaDaGomVat = 1 THEN 0 ELSE COALESCE(ct.tienThue, 0) END) AS tongTruocGiam,
				           SUM(COALESCE(tienChietKhau, 0)) AS giamTheoDong
				    FROM dbo.ChiTietHoaDon ct
				    JOIN dbo.HoaDon h2 ON h2.maHD = ct.maHD
				    GROUP BY ct.maHD
				) d ON d.maHD = h.maHD
				WHERE (h.maHD LIKE ? OR k.hoTen LIKE ?)
				""");

		List<Object> thamSo = new ArrayList<>();
		String mauTim = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
		thamSo.add(mauTim);
		thamSo.add(mauTim);
		LocalDate homNay = hienTai.toLocalDate();
		// Nhân viên chỉ xem hóa đơn của mình trong ca hiện tại.
		// Quản lý dùng khoảng ngày đã chọn trên giao diện.
		if (maNhanVien != null) {
			sql.append(" AND h.ngayLap >= ? AND h.ngayLap < ? ");
			thamSo.add(Timestamp.valueOf(homNay.atStartOfDay()));
			thamSo.add(Timestamp.valueOf(homNay.plusDays(1).atStartOfDay()));
			sql.append("""
					AND h.maNV = ?
					AND EXISTS (
					    SELECT 1 FROM dbo.PhanCongCaTruc pc
					    JOIN dbo.CaLam c ON c.maCa = pc.maCa
					    WHERE pc.maNV = h.maNV AND pc.ngayTruc = ? AND c.ngay = pc.ngayTruc
					      AND CAST(? AS time) >= c.gioBatDau AND CAST(? AS time) < c.gioKetThuc
					      AND CAST(h.ngayLap AS time) >= c.gioBatDau
					      AND CAST(h.ngayLap AS time) < c.gioKetThuc
					)
					""");
			thamSo.add(maNhanVien);
			thamSo.add(java.sql.Date.valueOf(homNay));
			thamSo.add(Timestamp.valueOf(hienTai));
			thamSo.add(Timestamp.valueOf(hienTai));
		}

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
			thamSo.add(Timestamp.valueOf(tuNgay.atStartOfDay()));
		}

		if (denNgay != null) {
			sql.append(" AND h.ngayLap < ?");
			thamSo.add(Timestamp.valueOf(denNgay.plusDays(1).atStartOfDay()));
		}

		sql.append(" ORDER BY h.ngayLap DESC, h.maHD DESC");

		List<HoaDonHienThi> ketQua = new ArrayList<>();

		try (Connection con = Connect.moKetNoiMoi(); PreparedStatement ps = con.prepareStatement(sql.toString())) {

			for (int i = 0; i < thamSo.size(); i++) {
				Object giaTri = thamSo.get(i);
				if (giaTri instanceof String chuoi) {
					ps.setNString(i + 1, chuoi);
				} else {
					ps.setObject(i + 1, giaTri);
				}
			}

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Timestamp ngayLap = rs.getTimestamp("ngayLap");

					ketQua.add(new HoaDonHienThi(rs.getString("maHD"),
							ngayLap == null ? null : ngayLap.toLocalDateTime(), rs.getString("tenKhachHang"),
							rs.getDouble("tongTruocGiam"), rs.getDouble("tienUuDai"), rs.getDouble("thanhTien"),
							rs.getString("phuongThucHienThi"), rs.getString("trangThai")));
				}
			}
		}

		return ketQua;
	}

	private String placeholders(int soLuong) {
		return String.join(",", Collections.nCopies(soLuong, "?"));
	}

	public String luuHoaDonDaThanhToan(HoaDon hoaDon, BigDecimal tongXetDieuKienUuDai,
			Consumer<KhachHang> capNhatDiem) throws SQLException {
		if (hoaDon == null || hoaDon.getNgayLap() == null || hoaDon.getNhanVienLap() == null
				|| hoaDon.getNhanVienLap().getMaNV() == null || hoaDon.getDsChiTiet().isEmpty()) {
			throw new IllegalArgumentException("Thiếu thông tin hóa đơn.");
		}

		if (!"Đã thanh toán".equals(hoaDon.getTrangThai())) {
			throw new IllegalArgumentException("Cần xác nhận thanh toán trước khi lưu hóa đơn.");
		}

		String maCu = hoaDon.getMaHD();

		try (Connection con = Connect.moKetNoiMoi()) {
			con.setAutoCommit(false);

			try {
				String maHD = capMaHoaDon(con, hoaDon.getNgayLap());
				hoaDon.setMaHD(maHD);

				if (capNhatDiem != null) {
					khachHangDAO.capNhatDiemSauThanhToan(con, hoaDon.getKhachHang().getMaKH(), capNhatDiem);
				}

				if (hoaDon.getUuDai() != null) {
					String maKH = hoaDon.getKhachHang() == null ? null : hoaDon.getKhachHang().getMaKH();
					new UuDaiDAO().ghiNhanMotLuot(con, hoaDon.getUuDai(), tongXetDieuKienUuDai, maKH);
				}
				luuDauHoaDon(con, hoaDon);

				try (PreparedStatement psTon = con.prepareStatement(SQL_TRU_TON)) {
					for (ChiTietHoaDon chiTiet : hoaDon.getDsChiTiet()) {
						truTonKho(psTon, chiTiet);
						chiTietHoaDonDAO.them(con, chiTiet);
						chiTietHoaDonDAO.luuSerial(con, chiTiet);
					}
				}

				con.commit();
				return maHD;
			} catch (SQLException | RuntimeException ex) {
				try {
					con.rollback();
				} catch (SQLException loiRollback) {
					ex.addSuppressed(loiRollback);
				}

				hoaDon.setMaHD(maCu);
				throw ex;
			}
		}
	}

	private String capMaHoaDon(Connection con, LocalDateTime ngayLap) throws SQLException {
		String tienTo = "HD" + ngayLap.format(DINH_DANG_NGAY_MA);

		String sql = """
				SELECT COALESCE(MAX(TRY_CONVERT(INT, SUBSTRING(maHD, 11, 6))), 0)
				FROM dbo.HoaDon WITH (UPDLOCK, HOLDLOCK)
				WHERE maHD LIKE ? AND LEN(maHD) IN (14, 16)
				  AND SUBSTRING(maHD, 11, 6) NOT LIKE '%[^0-9]%'
				""";

		try (PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, tienTo + "%");

			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					throw new SQLException("Không đọc được số thứ tự hóa đơn.");
				}

				int soTiepTheo = rs.getInt(1) + 1;
				if (soTiepTheo > 999999) {
					throw new SQLException("Đã hết số thứ tự hóa đơn trong ngày.");
				}

				return tienTo + String.format(Locale.ROOT, "%06d", soTiepTheo);
			}
		}
	}

	private void luuDauHoaDon(Connection con, HoaDon hoaDon) throws SQLException {
		String maKH = hoaDon.getKhachHang() == null ? null : hoaDon.getKhachHang().getMaKH();
		String maUD = hoaDon.getUuDai() == null ? null : hoaDon.getUuDai().getMaUD();

		try (PreparedStatement ps = con.prepareStatement(SQL_THEM_HOA_DON)) {
			ps.setString(1, hoaDon.getMaHD());
			ps.setTimestamp(2, Timestamp.valueOf(hoaDon.getNgayLap()));
			ps.setNString(3, hoaDon.getPhuongThucTT());
			ps.setNString(4, hoaDon.getTrangThai());
			ps.setBigDecimal(5, hoaDon.getTongTien());
			ps.setBigDecimal(6, hoaDon.getTienKhachTra());
			ps.setBigDecimal(7, hoaDon.getTienDatCoc());
			ps.setString(8, hoaDon.getNhanVienLap().getMaNV());
			ps.setString(9, maKH);
			ps.setString(10, maUD);
			ps.setBoolean(11, hoaDon.isGiaDaGomVat());

			if (ps.executeUpdate() != 1) {
				throw new SQLException("Không lưu được đầu hóa đơn.");
			}
		}
	}

	private void truTonKho(PreparedStatement ps, ChiTietHoaDon chiTiet) throws SQLException {
		String maSP = chiTiet.getSanPham().getMaSP();
		int soLuong = chiTiet.getSoLuong();

		if (soLuong <= 0) {
			throw new IllegalArgumentException("Số lượng phải lớn hơn 0. Sản phẩm " + maSP);
		}

		ps.setInt(1, soLuong);
		ps.setString(2, maSP);
		ps.setInt(3, soLuong);

		if (ps.executeUpdate() != 1) {
			throw new SQLException("Sản phẩm " + maSP + " không đủ tồn kho, đã ngừng bán hoặc không tồn tại.");
		}
	}
}

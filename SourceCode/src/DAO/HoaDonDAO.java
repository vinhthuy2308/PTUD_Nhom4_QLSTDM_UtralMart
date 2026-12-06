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
			     tienKhachTra, tienDatCoc, maNV, maKH, maUD, giaDaGomVat, loaiUuDaiLucLap, giaTriUuDaiLucLap, thueSauChietKhau, giamToiDaUuDaiLucLap, tenUuDaiLucLap)
			VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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
        try (Connection con = Connect.moKetNoiMoi()) { return timTheoMa(con, maHD); }
    }

    /** Cùng connection của luồng đổi trả, không mở giao dịch đọc lồng nhau. */
    public HoaDon timTheoMa(Connection con, String maHD) throws SQLException {
        String sql = """
                SELECT h.*, n.hoTen AS tenNhanVien, k.hoTen AS tenKhachHang, k.soDienThoai,
                       u.tenUD AS tenUuDai
                FROM dbo.HoaDon h
                LEFT JOIN dbo.NhanVien n ON n.maNV=h.maNV
                LEFT JOIN dbo.KhachHang k ON k.maKH=h.maKH
                LEFT JOIN dbo.UuDai u ON u.maUD=h.maUD
                WHERE h.maHD=?
                """;
        HoaDon hd;
        BigDecimal tongDaLuu;
        try (PreparedStatement ps=con.prepareStatement(sql)) {
            ps.setString(1,maHD);
            try (ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) return null;
                NhanVien nv=null;
                if(rs.getString("maNV")!=null) {
                    nv=new NhanVien();nv.setMaNV(rs.getString("maNV"));
                    nv.setHoTen(rs.getString("tenNhanVien"));
                }
                KhachHang kh=null;
                if(rs.getString("maKH")!=null) {
                    kh=new KhachHang();kh.setMaKH(rs.getString("maKH"));
                    kh.setHoTen(rs.getString("tenKhachHang"));kh.setSoDienThoai(rs.getString("soDienThoai"));
                }
                Entity.UuDai ud=null;
                if(rs.getString("maUD")!=null) {
                    // Loại và giá trị là đầu vào chụp lúc lập, không lấy mức hiện tại của ưu đãi.
                    if(rs.getString("loaiUuDaiLucLap")==null || rs.getBigDecimal("giaTriUuDaiLucLap")==null)
                        throw new SQLException("Hóa đơn thiếu đầu vào ưu đãi lịch sử. Chạy SQL đi kèm bộ sửa.");
                    ud=new Entity.UuDai();ud.setMaUD(rs.getString("maUD"));ud.setTenUD(rs.getString("tenUuDaiLucLap") == null ? rs.getString("tenUuDai") : rs.getString("tenUuDaiLucLap"));
                    ud.setLoaiUuDai(Entity.LoaiUuDai.valueOf(rs.getString("loaiUuDaiLucLap")));
                    ud.setGiaTri(rs.getBigDecimal("giaTriUuDaiLucLap"));
                    ud.cauHinh(Entity.PhamViUuDai.HOA_DON, soTien(rs,"giamToiDaUuDaiLucLap"), 1, 0,
                            false, false, List.of(), List.of(), java.util.Set.of());
                }
                Timestamp ngay=rs.getTimestamp("ngayLap");
                hd=new HoaDon(rs.getString("maHD"),ngay==null?null:ngay.toLocalDateTime(),
                        rs.getString("phuongThucTT"),rs.getString("trangThai"),
                        soTien(rs,"tienKhachTra"),soTien(rs,"tienDatCoc"),nv,kh,ud,null,
                        rs.getBoolean("giaDaGomVat"),rs.getBoolean("thueSauChietKhau"));
                tongDaLuu=soTien(rs,"tongTien");
            }
        }
        chiTietHoaDonDAO.docChiTiet(con,hd);
        if(hd.getTongTien().compareTo(tongDaLuu)!=0)
            throw new SQLException("Đầu vào lịch sử không tái lập đúng tổng hóa đơn " + maHD + ". Không tự sửa tiền đã lưu.");
        return hd;
    }

	private static BigDecimal soTien(ResultSet rs, String cot) throws SQLException {
		BigDecimal soTien = rs.getBigDecimal(cot);
		return soTien == null ? BigDecimal.ZERO : soTien;
	}

	public List<HoaDonHienThi> layDanhSachHoaDon(String tuKhoa, List<String> trangThai, List<String> phuongThuc,
			LocalDate tuNgay, LocalDate denNgay, String maNhanVien, LocalDateTime hienTai) throws SQLException {
		xuLyCocHetHan();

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

	@FunctionalInterface
    public interface KiemTraTruocLuu { void kiemTra(Connection con) throws SQLException; }

    public String luuHoaDonDaThanhToan(HoaDon hoaDon, BigDecimal tongXetDieuKienUuDai,
			Consumer<KhachHang> capNhatDiem, KiemTraTruocLuu kiemTra) throws SQLException {
		if (hoaDon == null || hoaDon.getNgayLap() == null || hoaDon.getNhanVienLap() == null
				|| hoaDon.getNhanVienLap().getMaNV() == null || hoaDon.getDsChiTiet().isEmpty()) {
			throw new IllegalArgumentException("Thiếu thông tin hóa đơn.");
		}

		if (!"Đã thanh toán".equals(hoaDon.getTrangThai())) {
			throw new IllegalArgumentException("Cần xác nhận thanh toán trước khi lưu hóa đơn.");
		}

		xuLyCocHetHan();
		String maCu = hoaDon.getMaHD();

		try (Connection con = Connect.moKetNoiMoi()) {
			con.setAutoCommit(false);

			try {
				kiemTra.kiemTra(con);
                String maHD = capMaHoaDon(con, hoaDon.getNgayLap());
				hoaDon.setMaHD(maHD);

				if (capNhatDiem != null) {
					khachHangDAO.capNhatDiemSauThanhToan(con, hoaDon.getKhachHang().getMaKH(), capNhatDiem);
				}

                luuDauHoaDon(con, hoaDon);
                new UuDaiDAO().ghiNhanCacLuot(con, hoaDon);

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
		luuDauHoaDon(con, hoaDon, hoaDon.getPhuongThucTT(), hoaDon.getTrangThai(),
				hoaDon.getTienKhachTra(), hoaDon.getTienDatCoc());
	}

	private void luuDauHoaDon(Connection con, HoaDon hoaDon, String phuongThuc,
			String trangThai, BigDecimal tienKhachTra, BigDecimal tienDatCoc) throws SQLException {
		String maKH = hoaDon.getKhachHang() == null ? null : hoaDon.getKhachHang().getMaKH();
		String maUD = hoaDon.getUuDai() == null ? null : hoaDon.getUuDai().getMaUD();

		try (PreparedStatement ps = con.prepareStatement(SQL_THEM_HOA_DON)) {
			ps.setString(1, hoaDon.getMaHD());
			ps.setTimestamp(2, Timestamp.valueOf(hoaDon.getNgayLap()));
			ps.setNString(3, phuongThuc);
			ps.setNString(4, trangThai);
			ps.setBigDecimal(5, hoaDon.getTongTien());
			ps.setBigDecimal(6, tienKhachTra);
			ps.setBigDecimal(7, tienDatCoc);
			ps.setString(8, hoaDon.getNhanVienLap().getMaNV());
			ps.setString(9, maKH);
			ps.setString(10, maUD);
			ps.setBoolean(11, hoaDon.isGiaDaGomVat());
            ps.setString(12, hoaDon.getUuDai()==null?null:hoaDon.getUuDai().getLoaiUuDai().name());
            ps.setBigDecimal(13, hoaDon.getUuDai()==null?null:hoaDon.getUuDai().getGiaTri());
            ps.setBoolean(14, hoaDon.isThueSauChietKhau());
            ps.setBigDecimal(15, hoaDon.getUuDai()==null?BigDecimal.ZERO:hoaDon.getUuDai().getGiamToiDa());
            ps.setNString(16, hoaDon.getUuDai()==null?null:hoaDon.getUuDai().getTenUD());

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

	public record ThongTinCoc(HoaDon hoaDon, LocalDateTime hanGiuHang) { }

	public ThongTinCoc docDatCoc(String maHD) throws SQLException {
		xuLyCocHetHan();
		try (Connection con = Connect.moKetNoiMoi();
			 PreparedStatement ps = con.prepareStatement("SELECT hanGiuHang FROM dbo.HoaDon WHERE maHD=?")) {
			ps.setString(1, maHD);
			LocalDateTime han;
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next() || rs.getTimestamp(1) == null) throw new SQLException("Không tìm thấy đơn đặt cọc.");
				han = rs.getTimestamp(1).toLocalDateTime();
			}
			return new ThongTinCoc(timTheoMa(con, maHD), han);
		}
	}

	public ThongTinCoc nhanCoc(HoaDon hd, BigDecimal coc, String phuongThuc, String thamChieu,
			KiemTraTruocLuu kiemTra) throws SQLException {
		xuLyCocHetHan();
		try {
			return giaoDichCoc(con -> {
				kiemTra.kiemTra(con);
				hd.setMaHD(capMaHoaDon(con, hd.getNgayLap()));
				luuDauHoaDon(con, hd, phuongThuc, "Đã đặt cọc", BigDecimal.ZERO, coc);
				LocalDateTime han;
				try (PreparedStatement ps = con.prepareStatement("""
						UPDATE dbo.HoaDon SET hanGiuHang=DATEADD(day,3,SYSDATETIME())
						OUTPUT inserted.hanGiuHang WHERE maHD=?
						""")) {
					ps.setString(1, hd.getMaHD());
					try (ResultSet rs = ps.executeQuery()) {
						if (!rs.next()) throw new SQLException("Không lưu được hạn giữ hàng.");
						han = rs.getTimestamp(1).toLocalDateTime();
					}
				}
				new UuDaiDAO().ghiNhanCacLuot(con, hd);
				try (PreparedStatement ps = con.prepareStatement(SQL_TRU_TON)) {
					for (ChiTietHoaDon ct : hd.getDsChiTiet().stream()
							.sorted(java.util.Comparator.comparing(d -> d.getSanPham().getMaSP())).toList())
						truTonKho(ps, ct);
				}
				for (ChiTietHoaDon ct : hd.getDsChiTiet()) chiTietHoaDonDAO.them(con, ct);
				ghiGiaoDichCoc(con, hd.getMaHD(), "NHAN_COC", coc, phuongThuc, thamChieu, hd.getNhanVienLap().getMaNV());
				return new ThongTinCoc(timTheoMa(con, hd.getMaHD()), han);
			});
		} catch (SQLException | RuntimeException ex) {
			hd.setMaHD(null);
			throw ex;
		}
	}

	public HoaDon thuConLai(String maHD, String maNV, String phuongThuc, BigDecimal soTien,
			String thamChieu, java.util.Map<String, List<String>> serial,
			java.util.function.BiConsumer<KhachHang, Integer> capDiem) throws SQLException {
		xuLyCocHetHan();
		return giaoDichCoc(con -> {
			khoaDonCoc(con, maHD, "Đã đặt cọc");
			HoaDon hd = timTheoMa(con, maHD);
			BigDecimal conLai = hd.getTongTien().subtract(hd.getTienDatCoc());
			if (conLai.signum() <= 0 || soTien.compareTo(conLai) < 0)
				throw new SQLException("Số tiền khách đưa chưa đủ.");
			if ("Chuyển khoản".equals(phuongThuc) && soTien.compareTo(conLai) != 0)
				throw new SQLException("Số tiền chuyển khoản phải bằng số tiền còn lại.");
			for (ChiTietHoaDon ct : hd.getDsChiTiet()) {
				ct.ganSerial(serial.getOrDefault(ct.getSanPham().getMaSP(), List.of()));
				chiTietHoaDonDAO.luuSerial(con, ct);
			}
			try (PreparedStatement ps = con.prepareStatement("""
					UPDATE dbo.HoaDon SET trangThai=N'Đã thanh toán', phuongThucTT=?, tienKhachTra=?
					WHERE maHD=? AND hanGiuHang>SYSDATETIME()
					""")) {
				ps.setNString(1, phuongThuc);
				ps.setBigDecimal(2, soTien);
				ps.setString(3, maHD);
				if (ps.executeUpdate() != 1) throw new SQLException("Đã hết hạn giữ hàng.");
			}
			int diem = hd.tinhDiemThuong();
			if (diem > 0 && hd.getKhachHang() != null)
				khachHangDAO.capNhatDiemSauThanhToan(con, hd.getKhachHang().getMaKH(), kh -> capDiem.accept(kh, diem));
			ghiGiaoDichCoc(con, maHD, "THU_CON_LAI", conLai, phuongThuc, thamChieu, maNV);
			return timTheoMa(con, maHD);
		});
	}

	public void hoanCoc(String maHD, String maNV, String phuongThuc, String thamChieu) throws SQLException {
		xuLyCocHetHan();
		giaoDichCoc(con -> {
			khoaDonCoc(con, maHD, "Quá hạn – chờ hoàn cọc");
			HoaDon hd = timTheoMa(con, maHD);
			ghiGiaoDichCoc(con, maHD, "HOAN_COC", hd.getTienDatCoc(), phuongThuc, thamChieu, maNV);
			try (PreparedStatement ps = con.prepareStatement(
					"UPDATE dbo.HoaDon SET trangThai=N'Đã hủy – đã hoàn cọc' WHERE maHD=?")) {
				ps.setString(1, maHD);
				ps.executeUpdate();
			}
			return null;
		});
	}

	private void khoaDonCoc(Connection con, String maHD, String trangThai) throws SQLException {
		try (PreparedStatement ps = con.prepareStatement("""
				SELECT 1 FROM dbo.HoaDon WITH (UPDLOCK,HOLDLOCK)
				WHERE maHD=? AND trangThai=? AND hanGiuHang IS NOT NULL
				""")) {
			ps.setString(1, maHD);
			ps.setNString(2, trangThai);
			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) throw new SQLException("Đơn không còn ở trạng thái cần xử lý. Hãy tải lại.");
			}
		}
	}

	private void ghiGiaoDichCoc(Connection con, String maHD, String loai, BigDecimal tien,
			String phuongThuc, String thamChieu, String maNV) throws SQLException {
		try (PreparedStatement ps = con.prepareStatement("""
				INSERT dbo.GiaoDichDatCoc(maHD,loai,soTien,phuongThuc,thamChieu,maNV) VALUES (?,?,?,?,?,?)
				""")) {
			ps.setString(1, maHD);
			ps.setString(2, loai);
			ps.setBigDecimal(3, tien);
			ps.setNString(4, phuongThuc);
			ps.setNString(5, thamChieu);
			ps.setString(6, maNV);
			ps.executeUpdate();
		}
	}

	public void xuLyCocHetHan() throws SQLException {
		giaoDichCoc(con -> {
			try (PreparedStatement ps = con.prepareStatement("""
					SET NOCOUNT ON;
					DECLARE @hetHan TABLE (maHD VARCHAR(50) PRIMARY KEY);
					UPDATE dbo.HoaDon SET trangThai=N'Quá hạn – chờ hoàn cọc'
					OUTPUT inserted.maHD INTO @hetHan
					WHERE trangThai=N'Đã đặt cọc' AND hanGiuHang<=SYSDATETIME();
					UPDATE u SET soLuotDaDung=u.soLuotDaDung-x.soLuot
					FROM dbo.UuDai u JOIN (
						SELECT l.maUD, COUNT(*) AS soLuot FROM dbo.HoaDon_UuDai l
						JOIN @hetHan h ON h.maHD=l.maHD GROUP BY l.maUD
					) x ON x.maUD=u.maUD;
					DELETE l FROM dbo.HoaDon_UuDai l JOIN @hetHan h ON h.maHD=l.maHD;
					UPDATE s SET soLuongTon=s.soLuongTon+x.soLuong
					FROM dbo.SanPham s JOIN (
						SELECT d.maSP, SUM(d.soLuong) AS soLuong FROM dbo.ChiTietHoaDon d
						JOIN @hetHan h ON h.maHD=d.maHD GROUP BY d.maSP
					) x ON x.maSP=s.maSP;
					""")) {
				ps.execute();
			}
			return null;
		});
	}

	@FunctionalInterface
	private interface ThaoTacCoc<T> { T chay(Connection con) throws SQLException; }

	private <T> T giaoDichCoc(ThaoTacCoc<T> thaoTac) throws SQLException {
		try (Connection con = Connect.moKetNoiMoi()) {
			con.setAutoCommit(false);
			try {
				T ketQua = thaoTac.chay(con);
				con.commit();
				return ketQua;
			} catch (SQLException | RuntimeException ex) {
				try { con.rollback(); } catch (SQLException loi) { ex.addSuppressed(loi); }
				throw ex;
			}
		}
	}
}

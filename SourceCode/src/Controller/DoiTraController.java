package Controller;

import DAO.KhachHangDAO;
import DAO.PhieuDoiTraDAO;

import Entity.ChiTietDoiTra;
import Entity.ChiTietHoaDon;
import Entity.HINHTHUCDOITRA;
import Entity.HoaDon;
import Entity.KhachHang;
import Entity.NhanVien;
import Entity.PhieuDoiTra;
import Entity.SanPham;
import Entity.TaiKhoan;
import Entity.VaiTro;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class DoiTraController {

	private final PhieuDoiTraDAO phieuDAO;
	private final KhachHangDAO khachHangDAO;

	/*
	 * Báo cáo chỉ quy định rõ 7 ngày cho lỗi kỹ thuật. Thời hạn khách đổi ý để null
	 * nếu nhóm chưa quy định.
	 */
	private Integer soNgayDoiY;
	private final java.time.Clock clock;

	public DoiTraController() {
		this(new PhieuDoiTraDAO(), new KhachHangDAO(), java.time.Clock.systemDefaultZone());
	}

	public DoiTraController(PhieuDoiTraDAO phieuDAO, KhachHangDAO khachHangDAO, java.time.Clock clock) {
		this.phieuDAO = Objects.requireNonNull(phieuDAO);
		this.khachHangDAO = Objects.requireNonNull(khachHangDAO);
		this.clock = Objects.requireNonNull(clock);
	}

	public BigDecimal tinhTongTienHangTra(PhieuDoiTra phieu) {
		return tinhTong(phieu, HINHTHUCDOITRA.TRA_HANG);
	}

	public BigDecimal tinhTongTienHangNhan(PhieuDoiTra phieu) {
		return tinhTong(phieu, HINHTHUCDOITRA.DOI_HANG);
	}

	public BigDecimal tinhTienChenhLech(PhieuDoiTra phieu) {
		return tinhTongTienHangNhan(phieu).subtract(tinhTongTienHangTra(phieu)).add(phieu.getPhiDoiTra());
	}

	private BigDecimal tinhTong(PhieuDoiTra phieu, HINHTHUCDOITRA loai) {
		BigDecimal tong = BigDecimal.ZERO;
		if (phieu == null)
			return tong;
		for (ChiTietDoiTra chiTiet : phieu.getDanhSachChiTiet()) {
			if (chiTiet.getHinhThuc() == loai) {
				tong = tong.add(chiTiet.getThanhTien());
			}
		}
		return tong;
	}

	private void capNhatTongTien(PhieuDoiTra phieu) {
		BigDecimal tienTra = tinhTongTienHangTra(phieu);
		BigDecimal tienNhan = tinhTongTienHangNhan(phieu);
		BigDecimal chenhLech = tienNhan.subtract(tienTra).add(phieu.getPhiDoiTra());
		phieu.setTongTienHangTra(tienTra);
		phieu.setTongTienHangNhan(tienNhan);
		phieu.setTienChenhLech(chenhLech);
		phieu.setTongTienHoan(chenhLech.negate().max(BigDecimal.ZERO));
		phieu.setTienKhachTraThem(chenhLech.max(BigDecimal.ZERO));
	}

	public String layLoaiDoiTra(PhieuDoiTra phieu) {
		for (ChiTietDoiTra chiTiet : phieu.getDanhSachChiTiet()) {
			if (chiTiet.getHinhThuc() == HINHTHUCDOITRA.DOI_HANG)
				return "Đổi";
		}
		return "Trả";
	}

	public String layTenSanPham(PhieuDoiTra phieu) {
		Set<String> tenSanPham = new LinkedHashSet<>();
		for (ChiTietDoiTra chiTiet : phieu.getDanhSachChiTiet()) {
			if (chiTiet.getHinhThuc() == HINHTHUCDOITRA.TRA_HANG) {
				SanPham sanPham = chiTiet.getSanPham();
				tenSanPham.add(sanPham.getTenSP() == null ? sanPham.getMaSP() : sanPham.getTenSP());
			}
		}
		return String.join(", ", tenSanPham);
	}

	public void setSoNgayDoiY(Integer soNgayDoiY) {
		if (soNgayDoiY != null && soNgayDoiY <= 0) {
			throw new IllegalArgumentException("Thời hạn đổi ý phải lớn hơn 0.");
		}

		this.soNgayDoiY = soNgayDoiY;
	}

	// ================= TRA CỨU HÓA ĐƠN =================

	public HoaDon timHoaDon(String maHD) throws SQLException {
		if (maHD == null || maHD.trim().isEmpty()) {
			throw new IllegalArgumentException("Vui lòng nhập mã hóa đơn.");
		}

		HoaDon hoaDon = phieuDAO.timHoaDonGoc(maHD.trim().toUpperCase(Locale.ROOT));

		kiemTraHoaDon(hoaDon);

		return hoaDon;
	}

	private void kiemTraHoaDon(HoaDon hoaDon) {
		if (hoaDon == null) {
			throw new IllegalArgumentException("Không tìm thấy hóa đơn.");
		}

		if (hoaDon.getMaHD() == null || hoaDon.getMaHD().trim().isEmpty()) {

			throw new IllegalArgumentException("Hóa đơn không có mã hợp lệ.");
		}

		boolean daThanhToan = Util.TrangThaiHoaDon.daThanhToan(hoaDon.getTrangThai());

		if (!daThanhToan) {
			throw new IllegalArgumentException("Chỉ xử lý hóa đơn đã thanh toán.");
		}

		if (hoaDon.getNgayLap() == null || hoaDon.getNgayLap().isAfter(LocalDateTime.now(clock))) {

			throw new IllegalArgumentException("Ngày lập hóa đơn thiếu hoặc nằm trong tương lai: " + hoaDon.getNgayLap()
					+ ". Thời gian máy: " + LocalDateTime.now(clock));
		}

		if (hoaDon.getDsChiTiet() == null || hoaDon.getDsChiTiet().isEmpty()) {

			throw new IllegalArgumentException("Hóa đơn chưa có chi tiết sản phẩm.");
		}

		BigDecimal tongChiTiet = BigDecimal.ZERO;
		Set<String> cacMa = new HashSet<>();

		for (ChiTietHoaDon ct : hoaDon.getDsChiTiet()) {
			if (ct == null || ct.getSanPham() == null || ct.getSanPham().getMaSP() == null || ct.getSoLuong() <= 0) {

				throw new IllegalArgumentException("Chi tiết hóa đơn không hợp lệ.");
			}

			if (!cacMa.add(ct.getSanPham().getMaSP())) {
				throw new IllegalArgumentException("Hóa đơn có sản phẩm bị lặp.");
			}

			tongChiTiet = tongChiTiet.add(tinhTienThucTraCuaDong(ct));
		}

		BigDecimal tongHoaDon = hoaDon.getTongTien();

		if (tongHoaDon.subtract(tongChiTiet).abs().compareTo(new BigDecimal("0.01")) > 0) {

			throw new IllegalArgumentException("Tổng tiền hóa đơn không khớp " + "chi tiết sau thuế và chiết khấu.");
		}
	}

	// ================= THÔNG TIN KHÁCH HÀNG =================

	public KhachHang layKhachHang(HoaDon hoaDon) throws SQLException {

		if (hoaDon == null || maKhachHang(hoaDon) == null || maKhachHang(hoaDon).trim().isEmpty()) {

			return null; // Khách lẻ
		}

		return khachHangDAO.timTheoMa(maKhachHang(hoaDon));
	}

	// ================= XEM TRƯỚC PHIẾU =================

	/*
	 * loiKyThuat = true: Đổi cùng sản phẩm, cùng số lượng, miễn phí trong 7 ngày.
	 *
	 * loiKyThuat = false: Khách đổi ý, phí 10% giá trị hàng trả.
	 *
	 * Các dòng chọn được lấy từ sản phẩm đã tra cứu, không tạo SanPham chỉ có mỗi
	 * mã.
	 */
	public PhieuDoiTra xemTruoc(HoaDon hoaDon, NhanVien nhanVienLap, String lyDo, boolean loiKyThuat,
			List<ChiTietDoiTra> cacDongChon) throws SQLException {

		return xemTruoc(hoaDon, nhanVienLap, lyDo, loiKyThuat, cacDongChon, Map.of());
	}

	public PhieuDoiTra xemTruoc(HoaDon hoaDon, NhanVien nhanVienLap, String lyDo, boolean loiKyThuat,
			List<ChiTietDoiTra> cacDongChon, Map<String, List<String>> serialTheoSanPham) throws SQLException {

		if (hoaDon == null || hoaDon.getMaHD() == null) {
			throw new IllegalArgumentException("Tra cứu hóa đơn trước khi lập phiếu.");
		}

		// Đọc lại hóa đơn để không dùng giá/số lượng cũ trên GUI.
		HoaDon hoaDonGoc = timHoaDon(hoaDon.getMaHD());

		kiemTraNhanVienXuLy(nhanVienLap);
		kiemTraThoiHan(hoaDonGoc, loiKyThuat);

		if (cacDongChon == null || cacDongChon.isEmpty()) {
			throw new IllegalArgumentException("Chọn ít nhất một sản phẩm khách trả.");
		}

		Map<String, ChiTietHoaDon> chiTietGoc = new HashMap<>();

		for (ChiTietHoaDon ct : hoaDonGoc.getDsChiTiet()) {
			chiTietGoc.put(ct.getSanPham().getMaSP(), ct);
		}

		Map<String, Integer> soLuongTra = new HashMap<>();
		Map<String, Integer> soLuongNhan = new HashMap<>();
		Set<String> cacKhoaDong = new HashSet<>();

		// Kiểm tra các dòng trước khi tính tiền.
		for (ChiTietDoiTra dong : cacDongChon) {
			if (dong == null || dong.getSanPham() == null || dong.getSanPham().getMaSP() == null
					|| dong.getHinhThuc() == null || dong.getSoLuong() <= 0) {

				throw new IllegalArgumentException("Chi tiết đổi trả không hợp lệ.");
			}

			String maSP = dong.getSanPham().getMaSP();

			String khoaDong = maSP + "|" + dong.getHinhThuc().name();

			if (!cacKhoaDong.add(khoaDong)) {
				throw new IllegalArgumentException("Sản phẩm " + maSP + " bị lặp trong cùng hình thức.");
			}

			if (dong.getHinhThuc() == HINHTHUCDOITRA.TRA_HANG) {

				if (!chiTietGoc.containsKey(maSP)) {
					throw new IllegalArgumentException("Sản phẩm " + maSP + " không thuộc hóa đơn.");
				}

				List<String> serials = serialTheoSanPham.getOrDefault(maSP, List.of());
				List<String> soldSerials = phieuDAO.laySerialsTheoHoaDon(hoaDonGoc.getMaHD(), maSP);
				if (!soldSerials.isEmpty()) {
					if (serials.size() != dong.getSoLuong())
						throw new IllegalArgumentException("Nhập đủ serial đã bán của " + maSP + " cần trả.");
					if (new HashSet<>(serials).size() != serials.size() || !soldSerials.containsAll(serials))
						throw new IllegalArgumentException(
								"Serial không thuộc hàng hóa đơn này, bị trùng hoặc đã được trả: " + maSP);
				} else if (!serials.isEmpty()) {
					throw new IllegalArgumentException("Hóa đơn không có serial đã ghi nhận cho " + maSP);
				}
				soLuongTra.put(maSP, dong.getSoLuong());

			} else {
				soLuongNhan.put(maSP, dong.getSoLuong());
			}
		}

		if (soLuongTra.isEmpty()) {
			throw new IllegalArgumentException("Cần có ít nhất một sản phẩm khách trả.");
		}

		long tongTra = soLuongTra.values().stream().mapToLong(Integer::longValue).sum();

		long tongNhan = soLuongNhan.values().stream().mapToLong(Integer::longValue).sum();

		if (tongNhan > 0 && tongNhan != tongTra) {
			throw new IllegalArgumentException("Số lượng hàng thay thế phải bằng " + "số lượng hàng trả.");
		}

		if (loiKyThuat && !soLuongTra.equals(soLuongNhan)) {
			throw new IllegalArgumentException("Lỗi kỹ thuật: phải đổi cùng mã sản phẩm " + "và cùng số lượng.");
		}

		Map<String, Integer> daTra = laySoLuongDaTra(hoaDonGoc.getMaHD());

		for (Map.Entry<String, Integer> entry : soLuongTra.entrySet()) {

			String maSP = entry.getKey();

			int conLai = chiTietGoc.get(maSP).getSoLuong() - daTra.getOrDefault(maSP, 0);

			if (entry.getValue() > conLai) {
				throw new IllegalArgumentException("Sản phẩm " + maSP + " chỉ còn được trả " + conLai + " sản phẩm.");
			}
		}

		Map<String, BigDecimal> tienDaTra = layTienDaTra(hoaDonGoc.getMaHD());
		PhieuDoiTra phieu = new PhieuDoiTra();

		// Chưa gán mã. DAO sẽ cấp mã chính thức khi lưu.
		phieu.setHoaDon(hoaDonGoc);
		phieu.setNhanVienLap(nhanVienLap);
		phieu.setLyDo(lyDo);
		phieu.setLoiKyThuat(loiKyThuat);

		Map<String, BigDecimal> giaTriTra = new HashMap<>();
		for (Map.Entry<String, Integer> e : soLuongTra.entrySet()) {
			ChiTietHoaDon ct = chiTietGoc.get(e.getKey());
			giaTriTra.put(e.getKey(),
					Util.DoiTraTinhTien.tienTraLanNay(tinhTienThucTraCuaDong(ct), ct.getSoLuong(),
							daTra.getOrDefault(e.getKey(), 0), tienDaTra.getOrDefault(e.getKey(), BigDecimal.ZERO),
							e.getValue()));
		}

		for (ChiTietDoiTra dong : cacDongChon) {
			String maSP = dong.getSanPham().getMaSP();
			SanPham sanPham = timSanPham(maSP);
			if (sanPham == null)
				throw new IllegalArgumentException("Không tìm thấy sản phẩm " + maSP);
			BigDecimal thanhTien;
			BigDecimal donGia;
			if (dong.getHinhThuc() == HINHTHUCDOITRA.TRA_HANG || loiKyThuat) {
				thanhTien = giaTriTra.get(maSP);
				donGia = thanhTien.divide(BigDecimal.valueOf(dong.getSoLuong()), 2, RoundingMode.HALF_UP);
			} else {
				donGia = phieuDAO.layGiaThanhToanSanPham(maSP);
				thanhTien = donGia.multiply(BigDecimal.valueOf(dong.getSoLuong()));
			}
			if (dong.getHinhThuc() == HINHTHUCDOITRA.DOI_HANG
					&& (!sanPham.isTrangThaiSanPham() || sanPham.getSoLuongTon() < dong.getSoLuong()))
				throw new IllegalArgumentException("Không đủ hàng đang bán để đổi " + maSP);
			ChiTietDoiTra ct = new ChiTietDoiTra(dong.getSoLuong(), donGia, sanPham, dong.getHinhThuc());
			ct.setThanhTien(thanhTien);
			phieu.themChiTiet(ct);
		}

		BigDecimal tienTra = tinhTongTienHangTra(phieu);
		BigDecimal tienNhan = tinhTongTienHangNhan(phieu);
		BigDecimal phi = loiKyThuat ? BigDecimal.ZERO
				: tienTra.multiply(new BigDecimal("0.10")).setScale(2, RoundingMode.HALF_UP);
		phieu.setPhiDoiTra(phi);
		capNhatTongTien(phieu);

		return phieu;
	}

	// ================= LƯU PHIẾU =================

	public PhieuDoiTra luuPhieu(HoaDon hoaDon, NhanVien nhanVienLap, String lyDo, boolean loiKyThuat,
			List<ChiTietDoiTra> cacDongChon) throws SQLException {

		// Kiểm tra và tính lại trước khi lưu.
		PhieuDoiTra phieu = xemTruoc(hoaDon, nhanVienLap, lyDo, loiKyThuat, cacDongChon);

		// DAO kiểm tra lại số lượng và tồn kho trong giao dịch.
		return phieuDAO.them(phieu);
	}

	// ================= LỊCH SỬ VÀ TÌM KIẾM =================

	public List<PhieuDoiTra> layDanhSach() throws SQLException {

		List<PhieuDoiTra> danhSach = phieuDAO.layDanhSach();
		danhSach.forEach(this::boSungThanhTienLichSu);
		return danhSach;
	}

	public PhieuDoiTra timTheoMa(String maPhieu) throws SQLException {

		if (maPhieu == null || maPhieu.trim().isEmpty()) {
			throw new IllegalArgumentException("Nhập mã phiếu cần tìm.");
		}

		return boSungThanhTienLichSu(phieuDAO.timTheoMa(maPhieu.trim().toUpperCase(Locale.ROOT)));
	}

	public List<PhieuDoiTra> timKiem(String tuKhoa, LocalDate tuNgay, LocalDate denNgay) throws SQLException {

		if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {

			throw new IllegalArgumentException("Từ ngày phải trước hoặc bằng đến ngày.");
		}

		String q = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase(Locale.ROOT);

		List<PhieuDoiTra> ketQua = new ArrayList<>();

		// Tránh truy vấn lặp khách hàng có cùng mã.
		Map<String, String> soDienThoaiTheoKhach = new HashMap<>();

		for (PhieuDoiTra phieu : layDanhSach()) {
			LocalDate ngay = phieu.getNgayLap().toLocalDate();

			if (tuNgay != null && ngay.isBefore(tuNgay)) {
				continue;
			}

			if (denNgay != null && ngay.isAfter(denNgay)) {
				continue;
			}

			HoaDon hd = phieu.getHoaDon();
			String maKH = maKhachHang(hd);
			String sdt = "";

			if (maKH != null && !maKH.trim().isEmpty()) {
				if (!soDienThoaiTheoKhach.containsKey(maKH)) {
					KhachHang kh = khachHangDAO.timTheoMa(maKH);

					soDienThoaiTheoKhach.put(maKH,
							kh == null || kh.getSoDienThoai() == null ? "" : kh.getSoDienThoai());
				}

				sdt = soDienThoaiTheoKhach.get(maKH);
			}

			String noiDung = (phieu.getMaPhieu() + " " + hd.getMaHD() + " " + sdt).toLowerCase(Locale.ROOT);

			if (noiDung.contains(q)) {
				ketQua.add(phieu);
			}
		}

		return ketQua;
	}

	// ================= HÀM NGHIỆP VỤ HỖ TRỢ =================

	// Chỉ bổ sung cho bản ghi cũ chưa lưu thành tiền; tiền đã chốt được giữ nguyên.
	private PhieuDoiTra boSungThanhTienLichSu(PhieuDoiTra phieu) {
		if (phieu == null)
			return null;
		for (ChiTietDoiTra chiTiet : phieu.getDanhSachChiTiet()) {
			if (chiTiet.getThanhTien() == null) {
				chiTiet.setThanhTien(chiTiet.getDonGia().multiply(BigDecimal.valueOf(chiTiet.getSoLuong())).setScale(2,
						RoundingMode.HALF_UP));
			}
		}
		capNhatTongTien(phieu);
		return phieu;
	}

	private void kiemTraThoiHan(HoaDon hoaDon, boolean loiKyThuat) {

		LocalDateTime now = LocalDateTime.now(clock);

		if (loiKyThuat && now.isAfter(hoaDon.getNgayLap().plusDays(7))) {

			throw new IllegalArgumentException("Đổi miễn phí do lỗi kỹ thuật " + "chỉ áp dụng trong 7 ngày đầu.");
		}

		if (!loiKyThuat && soNgayDoiY != null && now.isAfter(hoaDon.getNgayLap().plusDays(soNgayDoiY))) {

			throw new IllegalArgumentException("Đã quá thời hạn đổi trả do đổi ý.");
		}
	}

	private void kiemTraNhanVienXuLy(NhanVien nhanVien) {
		if (nhanVien == null || nhanVien.getMaNV() == null || !nhanVien.isDangLam()) {

			throw new IllegalArgumentException("Nhân viên xử lý không hợp lệ.");
		}

		TaiKhoan tk = nhanVien.getTaiKhoan();

		if (tk == null || !tk.isHoatDong()) {
			throw new IllegalArgumentException("Tài khoản nhân viên không hoạt động.");
		}

		VaiTro vaiTro = tk.getVaiTro();
		if (vaiTro != VaiTro.CSKH && vaiTro != VaiTro.QUAN_LY) {
			throw new IllegalArgumentException("Chỉ nhân viên chăm sóc khách hàng và quản lý được lập phiếu đổi trả.");
		}
	}

	private Map<String, Integer> laySoLuongDaTra(String maHD) throws SQLException {

		Map<String, Integer> ketQua = new HashMap<>();

		for (PhieuDoiTra phieu : phieuDAO.layTheoHoaDon(maHD)) {
			if (!maHD.equals(phieu.getHoaDon().getMaHD())) {
				continue;
			}

			boolean coHangTra = false;
			boolean coHangNhan = false;

			for (ChiTietDoiTra dong : phieu.getDanhSachChiTiet()) {

				if (dong.getHinhThuc() == HINHTHUCDOITRA.TRA_HANG) {

					coHangTra = true;

					String maSP = dong.getSanPham().getMaSP();

					ketQua.merge(maSP, dong.getSoLuong(), Math::addExact);

				} else {
					coHangNhan = true;
				}
			}

			if (coHangNhan && !coHangTra) {
				throw new IllegalArgumentException(
						"Hóa đơn có phiếu đổi cũ thiếu dòng " + "hàng trả. Cần rà soát dữ liệu.");
			}
		}

		return ketQua;
	}

	private BigDecimal tinhTienThucTraCuaDong(ChiTietHoaDon ct) {

		BigDecimal thanhTien = ct.getThanhTien();
		BigDecimal thue = ct.getTienThue();
		BigDecimal chietKhau = ct.getTienChietKhau();

		BigDecimal thucTra = HoaDonController.tinhTienDongDaLuu(ct);

		if (thucTra.signum() < 0) {
			throw new IllegalArgumentException("Chi tiết hóa đơn có tiền thực trả âm.");
		}

		return thucTra;
	}

	private BigDecimal tinhDonGiaThucTra(ChiTietHoaDon ct) {
		return tinhTienThucTraCuaDong(ct).divide(BigDecimal.valueOf(ct.getSoLuong()), 2, RoundingMode.HALF_UP);
	}

	private BigDecimal tien(double value) {
		if (!Double.isFinite(value) || value < 0) {
			throw new IllegalArgumentException("Dữ liệu tiền trên hóa đơn không hợp lệ.");
		}

		return BigDecimal.valueOf(value);
	}

	public SanPham timSanPham(String maSP) throws SQLException {
		if (maSP == null || maSP.trim().isEmpty()) {
			throw new IllegalArgumentException("Vui lòng nhập mã sản phẩm.");
		}

		return phieuDAO.timSanPham(maSP.trim().toUpperCase(Locale.ROOT));
	}

	public Map<String, Integer> laySoLuongDaTraCuaHoaDon(String maHD) throws SQLException {
		return new HashMap<>(laySoLuongDaTra(maHD));
	}

	public List<String> laySerialsChuaTra(String maHD, String maSP) throws SQLException {
		return phieuDAO.laySerialsTheoHoaDon(maHD, maSP);
	}

	private Map<String, BigDecimal> layTienDaTra(String maHD) throws SQLException {
		Map<String, BigDecimal> ketQua = new HashMap<>();
		for (PhieuDoiTra p : phieuDAO.layTheoHoaDon(maHD)) {
			boSungThanhTienLichSu(p);
			for (ChiTietDoiTra ct : p.getDanhSachChiTiet()) {
				if (ct.getHinhThuc() == HINHTHUCDOITRA.TRA_HANG)
					ketQua.merge(ct.getSanPham().getMaSP(), ct.getThanhTien(), BigDecimal::add);
			}
		}
		return ketQua;
	}

	/**
	 * Lưu đúng giá trị người dùng vừa xác nhận; thay đổi giá/lịch sử thì yêu cầu
	 * xem lại.
	 */
	public PhieuDoiTra luuPhieuDaXem(HoaDon hd, NhanVien nv, String lyDo, boolean loiKyThuat, List<ChiTietDoiTra> dong,
			Map<String, List<String>> serialTheoSanPham, PhieuDoiTra daXem) throws SQLException {
		PhieuDoiTra moi = xemTruoc(hd, nv, lyDo, loiKyThuat, dong, serialTheoSanPham);
		if (daXem == null || moi.isLoiKyThuat() != daXem.isLoiKyThuat()
				|| moi.getPhiDoiTra().compareTo(daXem.getPhiDoiTra()) != 0
				|| !chuKyTien(moi).equals(chuKyTien(daXem))) {
			throw new IllegalArgumentException("Dữ liệu đã thay đổi sau khi xem trước. Hãy xem trước và xác nhận lại.");
		}
		return phieuDAO.them(moi, serialTheoSanPham);
	}

	private Map<String, String> chuKyTien(PhieuDoiTra p) {
		Map<String, String> kq = new TreeMap<>();
		for (ChiTietDoiTra ct : p.getDanhSachChiTiet())
			kq.put(ct.getSanPham().getMaSP() + "|" + ct.getHinhThuc().name(),
					ct.getSoLuong() + "|" + ct.getDonGia().toPlainString() + "|" + ct.getThanhTien().toPlainString());
		return kq;
	}

	public List<HoaDon> timHoaDonTheoTuKhoa(String tuKhoa) throws SQLException {
		if (tuKhoa == null || tuKhoa.trim().isEmpty())
			throw new IllegalArgumentException("Nhập mã hóa đơn hoặc SĐT của khách.");
		String q = tuKhoa.trim();
		String phone = q.replaceAll("[\\s().-]", "");
		if (phone.matches("0[0-9]{9}"))
			q = phone;
		else
			q = q.toUpperCase(Locale.ROOT);
		return phieuDAO.timHoaDonTheoTuKhoa(q);
	}

	public List<SanPham> timKiemSanPham(String tuKhoa) throws SQLException {
		String q = tuKhoa == null ? "" : tuKhoa.trim();
		if (q.length() > 100)
			throw new IllegalArgumentException("Từ khóa tìm sản phẩm tối đa 100 ký tự.");
		return phieuDAO.timKiemSanPham(q);
	}

	private static String maKhachHang(HoaDon hd) {
		return hd == null || hd.getKhachHang() == null ? null : hd.getKhachHang().getMaKH();
	}

	public BigDecimal giaThucTraMoiChiec(ChiTietHoaDon ct) {
		return HoaDonController.tinhTienDongDaLuu(ct).divide(BigDecimal.valueOf(ct.getSoLuong()), 2,
				RoundingMode.HALF_UP);
	}

	public BigDecimal giaBanGomVat(SanPham sp) {
		if (sp.getGiaBan() == null || sp.getPhanTramThue() == null) {
			throw new IllegalArgumentException("Thiếu giá hoặc thuế sản phẩm.");
		}
		return sp.getGiaBan(); // Giá thay thế đã gồm VAT, không cộng thuế lần nữa.
	}
}

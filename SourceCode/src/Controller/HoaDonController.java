package Controller;

import DAO.HoaDonDAO;
import Entity.ChiTietHoaDon;
import Entity.HoaDon;
import Entity.SanPham;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Collections;
import java.time.LocalDateTime;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class HoaDonController {

	private static final BigDecimal MOT_TRAM = BigDecimal.valueOf(100);
	private static final BigDecimal SO_TIEN_MOT_DIEM = BigDecimal.valueOf(100_000);
	private static final int SO_LE_TIEN = 0;

	private final HoaDonDAO hoaDonDAO;
	private final UuDaiController uuDaiController = new UuDaiController();

	public HoaDonController() {
		this(new HoaDonDAO());
	}

	public HoaDonController(HoaDonDAO hoaDonDAO) {
		this.hoaDonDAO = hoaDonDAO;
	}

	// Gọi trước khi mở cửa sổ thanh toán để lấy số tiền cần trả.
	public BigDecimal tinhTienHoaDon(HoaDon hoaDon) {
		if (hoaDon == null || hoaDon.getDsChiTiet().isEmpty()) {
			throw new IllegalArgumentException("Hóa đơn phải có ít nhất một sản phẩm.");
		}

		if (!laTrong(hoaDon.getMaHD()))
			throw new IllegalStateException("Không tính lại hóa đơn đã lưu.");
		hoaDon.setGiaDaGomVat(true);
		List<BigDecimal> tienHang = new ArrayList<>();
		BigDecimal tongHang = BigDecimal.ZERO;
		Set<String> cacMaSanPham = new HashSet<>();

		for (ChiTietHoaDon chiTiet : hoaDon.getDsChiTiet()) {
			String maSP = kiemTraDongHang(chiTiet);
			if (!cacMaSanPham.add(maSP)) {
				throw new IllegalArgumentException("Sản phẩm " + maSP + " xuất hiện nhiều dòng.");
			}
			BigDecimal thanhTien = lamTronTien(chiTiet.getDonGia().multiply(BigDecimal.valueOf(chiTiet.getSoLuong())));
			tienHang.add(thanhTien);
			tongHang = tongHang.add(thanhTien);

		}
		BigDecimal tongGiam = uuDaiController.tinhTienGiam(hoaDon.getUuDai(), tongHang, hoaDon.getKhachHang(),
				LocalDateTime.now());
		List<BigDecimal> giamTungDong = uuDaiController.phanBoTienGiam(tienHang, tongGiam);
		BigDecimal tongTien = BigDecimal.ZERO.setScale(SO_LE_TIEN);
		for (int i = 0; i < tienHang.size(); i++) {
			ChiTietHoaDon ct = hoaDon.getDsChiTiet().get(i);
			// Đơn giá đã gồm VAT: tách thuế, không cộng thuế vào tiền hàng.
			BigDecimal thue = tachVat(tienHang.get(i), ct.getPhanTramThue());
			ct.ghiNhanSoTien(tienHang.get(i), thue, giamTungDong.get(i));
			tongTien = tongTien.add(tinhTienDongDaLuu(ct));
		}

		if (tongTien.signum() < 0) {
			throw new IllegalArgumentException("Tổng tiền hóa đơn không được âm.");
		}

		hoaDon.setTongTien(tongTien);
		return tongTien;
	}

	/** Giá và thành tiền mới đã gồm VAT; dùng trực tiếp để xét điều kiện ưu đãi. */
	public BigDecimal tongTruocGiamGomVat(HoaDon hoaDon) {
		BigDecimal tong = BigDecimal.ZERO;
		for (ChiTietHoaDon ct : hoaDon.getDsChiTiet()) {
			kiemTraDongHang(ct);
			tong = tong.add(tinhThanhTien(ct.getDonGia(), ct.getSoLuong()));
		}
		return tong;
	}

	public static BigDecimal tinhThanhTien(BigDecimal donGiaGomVat, int soLuong) {
		if (donGiaGomVat == null || donGiaGomVat.signum() < 0 || soLuong <= 0)
			throw new IllegalArgumentException("Giá hoặc số lượng không hợp lệ.");
		return donGiaGomVat.multiply(BigDecimal.valueOf(soLuong)).setScale(0, RoundingMode.HALF_UP);
	}

	public static BigDecimal tachVat(BigDecimal thanhTienGomVat, BigDecimal phanTram) {
		if (thanhTienGomVat == null || thanhTienGomVat.signum() < 0 || phanTram == null
				|| phanTram.signum() < 0 || phanTram.compareTo(MOT_TRAM) > 0)
			throw new IllegalArgumentException("Tiền hàng hoặc thuế suất không hợp lệ.");
		return thanhTienGomVat.multiply(phanTram).divide(MOT_TRAM.add(phanTram), 0, RoundingMode.HALF_UP);
	}

	public BigDecimal tongTienChuaVat(TongKetChiTiet ket) {
		return ket.tienHang().subtract(ket.thue());
	}

	/** Số tiền cần trả sau cọc, trước khoản tiền thu ở lần thanh toán này. */
	public BigDecimal tienConLaiSauCoc(HoaDon hd) {
		BigDecimal coc = hd.getTienDatCoc() == null ? BigDecimal.ZERO : hd.getTienDatCoc();
		if (coc.signum() < 0 || coc.compareTo(hd.getTongTien()) > 0)
			throw new IllegalArgumentException("Tiền đặt cọc không hợp lệ.");
		return hd.getTongTien().subtract(coc);
	}

	public BigDecimal tienThua(HoaDon hd) {
		return hd.getTienKhachTra().subtract(tienConLaiSauCoc(hd));
	}

	/** Lấy đúng thuế suất và tiền thuế đã lưu, không lấy thuế hiện tại của danh mục. */
	public Map<BigDecimal, BigDecimal> tongThueTheoMuc(List<ChiTietHoaDon> ds) {
		Map<BigDecimal, BigDecimal> thue = new TreeMap<>();
		for (ChiTietHoaDon ct : ds)
			thue.merge(ct.getPhanTramThue().stripTrailingZeros(), ct.getTienThue(), BigDecimal::add);
		return Collections.unmodifiableMap(thue);
	}

	public HoaDon layHoaDon(String maHD) throws SQLException {
		if (laTrong(maHD))
			throw new IllegalArgumentException("Thiếu mã hóa đơn.");
		return hoaDonDAO.timTheoMa(maHD.trim());
	}

	public record TongKetChiTiet(BigDecimal tienHang, BigDecimal thue, BigDecimal chietKhau, BigDecimal thanhToan) {
	}

	public TongKetChiTiet tongKetChiTiet(List<ChiTietHoaDon> ds) {
		BigDecimal hang = BigDecimal.ZERO;
		BigDecimal thue = BigDecimal.ZERO;
		BigDecimal giam = BigDecimal.ZERO;
		for (ChiTietHoaDon ct : ds) {
			hang = hang.add(tienDongGomVatDaLuu(ct));
			thue = thue.add(ct.getTienThue());
			giam = giam.add(ct.getTienChietKhau());
		}
		return new TongKetChiTiet(hang, thue, giam, hang.subtract(giam));
	}

	// Không đoán kiểu giá từ con số. Đọc thuộc tính phiên bản của hóa đơn.
	public static BigDecimal tienDongGomVatDaLuu(ChiTietHoaDon ct) {
		if (ct.getHoaDon() == null)
			throw new IllegalArgumentException("Chi tiết thiếu hóa đơn để xác định kiểu giá.");
		return ct.getHoaDon().isGiaDaGomVat() ? ct.getThanhTien()
				: ct.getThanhTien().add(ct.getTienThue());
	}

	public static BigDecimal tinhTienDongDaLuu(ChiTietHoaDon ct) {
		return tienDongGomVatDaLuu(ct).subtract(ct.getTienChietKhau());
	}

	// GUI gọi sau khi nhân viên đã xác nhận thu tiền.
	public String xacNhanVaLuuHoaDon(HoaDon hoaDon, String phuongThucTT, BigDecimal tienKhachTra) throws SQLException {
		if (hoaDon == null || hoaDon.getNgayLap() == null || hoaDon.getNhanVienLap() == null
				|| laTrong(hoaDon.getNhanVienLap().getMaNV())) {
			throw new IllegalArgumentException("Thiếu ngày lập hoặc nhân viên lập hóa đơn.");
		}

		if (!laTrong(hoaDon.getMaHD())) {
			throw new IllegalStateException("Hóa đơn đã có mã. Hãy kiểm tra danh sách hóa đơn trước khi lưu lại.");
		}

		if (hoaDon.getTienDatCoc() != null && hoaDon.getTienDatCoc().signum() != 0) {
			throw new IllegalArgumentException("Luồng thanh toán này chưa hỗ trợ hóa đơn có đặt cọc.");
		}

		String phuongThuc = chuanHoaPhuongThuc(phuongThucTT);
		BigDecimal tongTien = tinhTienHoaDon(hoaDon);

		if (tienKhachTra == null || tienKhachTra.compareTo(tongTien) < 0
				|| tienKhachTra.stripTrailingZeros().scale() > 2
				|| tienKhachTra.compareTo(new BigDecimal("9999999999999999.99")) > 0) {
			throw new IllegalArgumentException("Số tiền khách trả chưa đủ.");
		}

		if ("Chuyển khoản".equals(phuongThuc) && tienKhachTra.compareTo(tongTien) != 0) {
			throw new IllegalArgumentException("Số tiền chuyển khoản phải bằng tổng tiền hóa đơn.");
		}

		int diemCong = hoaDon.getKhachHang() == null ? 0 : tinhDiemTichLuy(tongTien);
		hoaDon.ghiNhanThanhToan(phuongThuc, tienKhachTra);
		return hoaDonDAO.luuHoaDonDaThanhToan(hoaDon, tongTruocGiamGomVat(hoaDon),
				diemCong == 0 ? null : khachHang -> KhachHangController.capNhatDiemVaHangThe(khachHang, diemCong));
	}

	static int tinhDiemTichLuy(BigDecimal tongTien) {
		BigDecimal diem = tongTien.divideToIntegralValue(SO_TIEN_MOT_DIEM);
		if (diem.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) > 0) {
			throw new IllegalArgumentException("Điểm của hóa đơn vượt giới hạn cho phép.");
		}
		return diem.intValueExact();
	}

	private String kiemTraDongHang(ChiTietHoaDon chiTiet) {
		SanPham sanPham = chiTiet.getSanPham();

		if (sanPham == null || laTrong(sanPham.getMaSP())) {
			throw new IllegalArgumentException("Dòng hàng thiếu mã sản phẩm.");
		}

		if (chiTiet.getSoLuong() <= 0) {
			throw new IllegalArgumentException("Số lượng của " + sanPham.getMaSP() + " phải lớn hơn 0.");
		}

		if (chiTiet.getDonGia() == null || chiTiet.getDonGia().signum() < 0) {
			throw new IllegalArgumentException("Đơn giá của " + sanPham.getMaSP() + " không hợp lệ.");
		}

		kiemTraPhanTram(chiTiet.getPhanTramThue(), "Thuế của " + sanPham.getMaSP());

		return sanPham.getMaSP();
	}

	private void kiemTraPhanTram(BigDecimal tyLe, String ten) {
		if (tyLe == null || tyLe.signum() < 0 || tyLe.compareTo(MOT_TRAM) > 0) {
			throw new IllegalArgumentException(ten + " phải nằm trong khoảng từ 0 đến 100%.");
		}
	}

	private BigDecimal tinhTheoPhanTram(BigDecimal soTien, BigDecimal tyLe) {
		return lamTronTien(soTien.multiply(tyLe).movePointLeft(2));
	}

	private BigDecimal lamTronTien(BigDecimal soTien) {
		return soTien.setScale(SO_LE_TIEN, RoundingMode.HALF_UP);
	}

	private String chuanHoaPhuongThuc(String phuongThuc) {
		String giaTri = phuongThuc == null ? "" : phuongThuc.trim();

		if ("Tiền mặt".equalsIgnoreCase(giaTri)) {
			return "Tiền mặt";
		}

		if ("Chuyển khoản".equalsIgnoreCase(giaTri) || "Ngân hàng".equalsIgnoreCase(giaTri)) {
			return "Chuyển khoản";
		}

		throw new IllegalArgumentException("Vui lòng chọn Tiền mặt hoặc Chuyển khoản.");
	}

	private boolean laTrong(String giaTri) {
		return giaTri == null || giaTri.isBlank();
	}
}

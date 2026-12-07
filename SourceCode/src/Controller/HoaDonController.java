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
        if (hoaDon == null || hoaDon.getDsChiTiet().isEmpty())
            throw new IllegalArgumentException("Hóa đơn phải có ít nhất một sản phẩm.");
        if (!laTrong(hoaDon.getMaHD())) throw new IllegalStateException("Không tính lại hóa đơn đã lưu.");
        hoaDon.setGiaDaGomVat(true);
        Set<String> cacMa = new HashSet<>();
        for (ChiTietHoaDon ct : hoaDon.getDsChiTiet())
            if (!cacMa.add(kiemTraDongHang(ct))) throw new IllegalArgumentException("Sản phẩm trùng dòng.");
        if (hoaDon.getUuDai() != null && hoaDon.getUuDai().getPhamVi() != Entity.PhamViUuDai.HOA_DON)
            throw new IllegalArgumentException("Ưu đãi đầu hóa đơn phải có phạm vi toàn hóa đơn.");
        if (hoaDon.getUuDai() != null) {
            if (hoaDon.getUuDai().getGiaTri() == null)
                throw new IllegalArgumentException("Thiếu mức ưu đãi.");
        }
        hoaDon.setTongTien();
        return hoaDon.getTongTien();
    }

	/** Giá và thành tiền mới đã gồm VAT; dùng trực tiếp để xét điều kiện ưu đãi. */
	public BigDecimal tongTruocGiamGomVat(HoaDon hoaDon) {
        return hoaDon.tinhTongTienHang();
    }

	public static BigDecimal tinhThanhTien(BigDecimal gia, int sl) {
        return new ChiTietHoaDon(null, new SanPham(), sl, gia, BigDecimal.ZERO).tinhThanhTien();
    }

	public static BigDecimal tachVat(BigDecimal tien, BigDecimal phanTram) {
        return new ChiTietHoaDon(null, new SanPham(), 1, tien, phanTram).tinhTienThue();
    }

	public BigDecimal tongTienChuaVat(TongKetChiTiet ket) { return HoaDon.tinhTienChuaVat(ket.tienHang(),ket.thue()); }

	/** Số tiền cần trả sau cọc, trước khoản tiền thu ở lần thanh toán này. */
	public BigDecimal tienConLaiSauCoc(HoaDon hd) { return hd.tinhTienConLaiSauCoc(); }

	public BigDecimal tienThua(HoaDon hd) { return hd.tinhTienThua(); }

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
        return new TongKetChiTiet(HoaDon.tongHangCuaDanhSach(ds),HoaDon.tongThueCuaDanhSach(ds),
                HoaDon.tongGiamCuaDanhSach(ds),HoaDon.tongThanhToanCuaDanhSach(ds));
    }

	// Không đoán kiểu giá từ con số. Đọc thuộc tính phiên bản của hóa đơn.
	public static BigDecimal tienDongGomVatDaLuu(ChiTietHoaDon ct) { return ct.tinhTienGomVat(); }

	public static BigDecimal tinhTienDongDaLuu(ChiTietHoaDon ct) { return ct.tinhTienThucTra(); }

	// GUI gọi sau khi nhân viên đã xác nhận thu tiền.
	public String xacNhanVaLuuHoaDon(HoaDon hoaDon, String phuongThucTT, BigDecimal tienKhachTra) throws SQLException {
		Util.PhienDangNhap.yeuCau("HOA_DON_TAO");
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

		int diemCong = hoaDon.getKhachHang() == null ? 0 : hoaDon.tinhDiemThuong();
		hoaDon.ghiNhanThanhToan(phuongThuc, tienKhachTra);
		return hoaDonDAO.luuHoaDonDaThanhToan(hoaDon, tongTruocGiamGomVat(hoaDon),
				diemCong == 0 ? null : khachHang -> KhachHangController.capNhatDiemVaHangThe(khachHang, diemCong),
                con -> uuDaiController.kiemTraTruocLuu(con, hoaDon));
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

	public static BigDecimal cocToiThieu(BigDecimal tong) {
        return tong.multiply(new BigDecimal("0.20")).setScale(0, java.math.RoundingMode.CEILING);
    }

    public HoaDonDAO.ThongTinCoc nhanDatCoc(HoaDon hd, BigDecimal coc, String phuongThuc,
			String thamChieu) throws SQLException {
		Util.PhienDangNhap.yeuCau("HOA_DON_COC");
		if (hd == null || hd.getKhachHang() == null || laTrong(hd.getKhachHang().getMaKH()))
			throw new IllegalArgumentException("Hãy chọn khách hàng trước khi nhận cọc.");
		if (hd.getNhanVienLap() == null || laTrong(hd.getNhanVienLap().getMaNV()) || hd.getNgayLap() == null)
			throw new IllegalArgumentException("Thiếu nhân viên hoặc ngày lập.");
		BigDecimal tong = tinhTienHoaDon(hd);
		kiemTraTienCoc(coc);
		if (coc.compareTo(cocToiThieu(tong)) < 0 || coc.stripTrailingZeros().scale()>0)
            throw new IllegalArgumentException("Tiền cọc phải là số đồng nguyên và đạt tối thiểu 20% tổng đơn.");
        if (coc.compareTo(tong) >= 0)
			throw new IllegalArgumentException("Tiền cọc phải nhỏ hơn tổng thanh toán.");
		String pt = chuanHoaPhuongThuc(phuongThuc);
		String ref = chuanHoaThamChieu(pt, thamChieu);
		return hoaDonDAO.nhanCoc(hd, coc, pt, ref, con -> uuDaiController.kiemTraTruocLuu(con, hd));
	}

	public HoaDonDAO.ThongTinCoc xemDatCoc(String maHD) throws SQLException {
		return hoaDonDAO.docDatCoc(maHD);
	}

	public HoaDon thuTienDatCoc(String maHD, String maNV, String phuongThuc, BigDecimal soTien,
			String thamChieu, Map<String, List<String>> serial) throws SQLException {
		Util.PhienDangNhap.yeuCau("HOA_DON_COC");
		kiemTraTienCoc(soTien);
		String pt = chuanHoaPhuongThuc(phuongThuc);
		return hoaDonDAO.thuConLai(maHD, maNV, pt, soTien, chuanHoaThamChieu(pt, thamChieu), serial,
				(kh, diem) -> KhachHangController.capNhatDiemVaHangThe(kh, diem));
	}

	public void ghiNhanHoanCoc(String maHD, String maNV, String phuongThuc, String thamChieu) throws SQLException {
		Util.PhienDangNhap.yeuCau("HOA_DON_COC");
		String pt = chuanHoaPhuongThuc(phuongThuc);
		hoaDonDAO.hoanCoc(maHD, maNV, pt, chuanHoaThamChieu(pt, thamChieu));
	}

	private void kiemTraTienCoc(BigDecimal tien) {
		if (tien == null || tien.signum() <= 0 || tien.stripTrailingZeros().scale() > 2
				|| tien.compareTo(new BigDecimal("9999999999999999.99")) > 0)
			throw new IllegalArgumentException("Số tiền phải lớn hơn 0 và tối đa hai chữ số thập phân.");
	}

	private String chuanHoaThamChieu(String pt, String thamChieu) {
		String ma = thamChieu == null ? "" : thamChieu.strip();
		if (ma.length() > 100 || ("Chuyển khoản".equals(pt) && ma.isEmpty()))
			throw new IllegalArgumentException("Chuyển khoản cần mã tham chiếu, tối đa 100 ký tự.");
		return ma.isEmpty() ? null : ma;
	}
}

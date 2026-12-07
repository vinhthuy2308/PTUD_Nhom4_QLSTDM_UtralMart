package Entity;

import java.math.BigDecimal;

public class ChiTietDoiTra {

	private int soLuong;
	private BigDecimal donGia;
	private BigDecimal thanhTien;
	private BigDecimal thanhTienDaLuu;
	// Căn cứ trả hàng: dữ liệu gốc và lịch sử các lần trả trước, không phải kết quả
	// nhập tay.
	private ChiTietHoaDon chiTietGoc;
	private int soLuongDaTra;
	private BigDecimal tienDaTra;
	private SanPham sanPham;
	private HINHTHUCDOITRA hinhThuc;
	private PhieuDoiTra phieuDoiTra;

	// ================= CONSTRUCTOR =================

	public ChiTietDoiTra() {
		this.tienDaTra = BigDecimal.ZERO;
		this.soLuong = 1;
		this.donGia = BigDecimal.ZERO;
		this.hinhThuc = HINHTHUCDOITRA.TRA_HANG;
	}

	public ChiTietDoiTra(int soLuong, BigDecimal donGia, SanPham sanPham, HINHTHUCDOITRA hinhThuc) {
		this();

		setSoLuong(soLuong);
		setDonGia(donGia);
		setSanPham(sanPham);
		setHinhThuc(hinhThuc);
	}

	// Sao chép dòng chi tiết, chưa gắn vào phiếu.
	public ChiTietDoiTra(ChiTietDoiTra chiTiet) {
		this();
		if (chiTiet == null) {
			throw new IllegalArgumentException("Chi tiết cần sao chép không được null.");
		}

		setSoLuong(chiTiet.getSoLuong());
		setDonGia(chiTiet.getDonGia());
		setSanPham(chiTiet.getSanPham());
		setHinhThuc(chiTiet.getHinhThuc());
		this.chiTietGoc = chiTiet.chiTietGoc;
		this.soLuongDaTra = chiTiet.soLuongDaTra;
		this.tienDaTra = chiTiet.tienDaTra;
		this.thanhTienDaLuu = chiTiet.thanhTienDaLuu;
	}

	// ================= GETTER =================

	public int getSoLuong() {
		return soLuong;
	}

	public BigDecimal getDonGia() {
		return donGia;
	}

	public SanPham getSanPham() {
		return sanPham;
	}

	public HINHTHUCDOITRA getHinhThuc() {
		return hinhThuc;
	}

	public PhieuDoiTra getPhieuDoiTra() {
		return phieuDoiTra;
	}

	public BigDecimal getThanhTien() {
		setThanhTien();
		return thanhTien;
	}

	// ================= SETTER =================

	public void setSoLuong(int soLuong) {
		if (soLuong <= 0) {
			throw new IllegalArgumentException("Số lượng phải lớn hơn 0.");
		}

		this.soLuong = soLuong;
	}

	public void setDonGia(BigDecimal donGia) {
		if (donGia == null || donGia.signum() < 0) {
			throw new IllegalArgumentException("Đơn giá phải lớn hơn hoặc bằng 0.");
		}

		this.donGia = donGia;
	}

	public void setSanPham(SanPham sanPham) {
		if (sanPham == null || sanPham.getMaSP() == null || sanPham.getMaSP().trim().isEmpty()) {

			throw new IllegalArgumentException("Sản phẩm phải có mã hợp lệ.");
		}

		this.sanPham = sanPham;
	}

	public void setHinhThuc(HINHTHUCDOITRA hinhThuc) {
		if (hinhThuc == null) {
			throw new IllegalArgumentException("Hình thức đổi trả không được null.");
		}

		this.hinhThuc = hinhThuc;
	}

	/*
	 * Chỉ gọi thông qua PhieuDoiTra.themChiTiet(). Không cho chuyển một dòng đang
	 * thuộc phiếu khác.
	 */
	void ganPhieuDoiTra(PhieuDoiTra phieuDoiTra) {
		if (phieuDoiTra == null) {
			throw new IllegalArgumentException("Phiếu đổi trả không được null.");
		}

		if (this.phieuDoiTra != null && this.phieuDoiTra != phieuDoiTra) {

			throw new IllegalArgumentException("Chi tiết đã thuộc phiếu đổi trả khác.");
		}

		this.phieuDoiTra = phieuDoiTra;
	}

	void boGanPhieuDoiTra(PhieuDoiTra phieuDoiTra) {
		if (this.phieuDoiTra == phieuDoiTra) {
			this.phieuDoiTra = null;
		}
	}

	@Override
	public String toString() {
		return "ChiTietDoiTra{" + "maSP='" + (sanPham == null ? "" : sanPham.getMaSP()) + '\'' + ", soLuong=" + soLuong
				+ ", donGia=" + donGia + ", thanhTien=" + thanhTien + ", hinhThuc=" + hinhThuc + '}';
	}

	public void setCanCuTraHang(ChiTietHoaDon goc, int daTra, BigDecimal tienDaTra) {
		if (goc == null || daTra < 0 || tienDaTra == null || tienDaTra.signum() < 0)
			throw new IllegalArgumentException("Căn cứ trả hàng không hợp lệ.");
		this.chiTietGoc = goc;
		this.soLuongDaTra = daTra;
		this.tienDaTra = tienDaTra;
	}

	public void khoiPhucThanhTienDaLuu(BigDecimal giaTri) {
		thanhTienDaLuu = java.util.Objects.requireNonNull(giaTri);
	}

	public BigDecimal tinhThanhTien() {
		if (thanhTienDaLuu != null)
			return thanhTienDaLuu;
		if (chiTietGoc == null)
			return donGia.multiply(BigDecimal.valueOf(soLuong)).setScale(2, java.math.RoundingMode.HALF_UP);
		return tinhTienTraLanNay(chiTietGoc.tinhTienThucTra(), chiTietGoc.getSoLuong(), soLuongDaTra, tienDaTra,
				soLuong);
	}

	public static BigDecimal tinhTienTraLanNay(BigDecimal tongGoc, int soMua, int daTra, BigDecimal tienDaTra,
			int soLanNay) {
		if (tongGoc == null || tienDaTra == null || tongGoc.signum() < 0 || tienDaTra.signum() < 0 || soMua <= 0
				|| daTra < 0 || soLanNay <= 0 || (long) daTra + soLanNay > soMua)
			throw new IllegalArgumentException("Số lượng hoặc căn cứ tiền trả không hợp lệ.");
		BigDecimal tong = tongGoc.setScale(2, java.math.RoundingMode.HALF_UP);
		BigDecimal luyKe = tong.multiply(BigDecimal.valueOf((long) daTra + soLanNay)).divide(BigDecimal.valueOf(soMua),
				2, java.math.RoundingMode.HALF_UP);
		BigDecimal lanNay = luyKe.subtract(tienDaTra);
		if (lanNay.signum() < 0 || tienDaTra.compareTo(tong) > 0)
			throw new IllegalArgumentException("Lịch sử tiền trả không khớp hóa đơn.");
		return lanNay;
	}

	public void setThanhTien() {
		thanhTien = tinhThanhTien();
	}

}

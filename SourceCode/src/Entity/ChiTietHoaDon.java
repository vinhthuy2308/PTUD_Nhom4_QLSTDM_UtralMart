package Entity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class ChiTietHoaDon {
	private HoaDon hoaDon;
	private List<String> dsSerial = List.of();
	private SanPham sanPham;
	private int soLuong;

	private BigDecimal donGia = BigDecimal.ZERO;
	private BigDecimal phanTramThue = BigDecimal.ZERO;
	private BigDecimal thanhTien = BigDecimal.ZERO;
	private BigDecimal tienThue = BigDecimal.ZERO;
	private BigDecimal tienChietKhau = BigDecimal.ZERO;

	public ChiTietHoaDon() {
	}

	public ChiTietHoaDon(HoaDon hoaDon, SanPham sanPham, int soLuong, BigDecimal donGia, BigDecimal phanTramThue,
			BigDecimal thanhTien, BigDecimal tienThue, BigDecimal tienChietKhau) {
		this.hoaDon = hoaDon;
		this.sanPham = Objects.requireNonNull(sanPham, "Thiếu sản phẩm.");
		this.soLuong = soLuong;
		this.donGia = Objects.requireNonNull(donGia, "Thiếu đơn giá.");
		this.phanTramThue = Objects.requireNonNull(phanTramThue, "Thiếu phần trăm thuế.");
		ghiNhanSoTien(thanhTien, tienThue, tienChietKhau);
	}

	public List<String> getDsSerial() {
		return dsSerial;
	}

	public void ganSerial(List<String> serial) {
		dsSerial = List.copyOf(serial);
	}

	public HoaDon getHoaDon() {
		return hoaDon;
	}

	public SanPham getSanPham() {
		return sanPham;
	}

	public int getSoLuong() {
		return soLuong;
	}

	public BigDecimal getDonGia() {
		return donGia;
	}

	public BigDecimal getPhanTramThue() {
		return phanTramThue;
	}

	public BigDecimal getThanhTien() {
		return thanhTien;
	}

	public BigDecimal getTienThue() {
		return tienThue;
	}

	public BigDecimal getTienChietKhau() {
		return tienChietKhau;
	}

	// HoaDon gọi khi thêm dòng hàng vào danh sách chi tiết.
	void ganVaoHoaDon(HoaDon hoaDon) {
		Objects.requireNonNull(hoaDon, "Thiếu hóa đơn.");

		if (this.hoaDon != null && this.hoaDon != hoaDon) {
			throw new IllegalStateException("Chi tiết đã thuộc một hóa đơn khác.");
		}

		this.hoaDon = hoaDon;
	}

	// Nhận kết quả đã tính từ Controller hoặc đã đọc từ SQL.
	public void ghiNhanSoTien(BigDecimal thanhTien, BigDecimal tienThue, BigDecimal tienChietKhau) {
		Objects.requireNonNull(thanhTien, "Thiếu thành tiền.");
		Objects.requireNonNull(tienThue, "Thiếu tiền thuế.");
		Objects.requireNonNull(tienChietKhau, "Thiếu tiền chiết khấu.");

		this.thanhTien = thanhTien;
		this.tienThue = tienThue;
		this.tienChietKhau = tienChietKhau;
	}
}
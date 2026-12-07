package DTO;

import java.time.LocalDateTime;
import java.math.BigDecimal;

/** Dữ liệu chỉ dùng để hiển thị một dòng trong danh sách hóa đơn. */
public class HoaDonHienThi {
	private final String maHD;
	private final LocalDateTime ngayLap;
	private final String tenKhachHang;
	private final BigDecimal tongTruocGiam;
	private final BigDecimal tienUuDai;
	private final BigDecimal thanhTien;
	private final String phuongThucTT;
	private final String trangThai;

	public HoaDonHienThi(String maHD, LocalDateTime ngayLap, String tenKhachHang, BigDecimal tongTruocGiam,
			BigDecimal tienUuDai, BigDecimal thanhTien, String phuongThucTT, String trangThai) {
		this.maHD = maHD;
		this.ngayLap = ngayLap;
		this.tenKhachHang = tenKhachHang;
		this.tongTruocGiam = tongTruocGiam;
		this.tienUuDai = tienUuDai;
		this.thanhTien = thanhTien;
		this.phuongThucTT = phuongThucTT;
		this.trangThai = trangThai;
	}

	public String getMaHD() {
		return maHD;
	}

	public LocalDateTime getNgayLap() {
		return ngayLap;
	}

	public String getTenKhachHang() {
		return tenKhachHang;
	}

	public BigDecimal getTongTruocGiam() {
		return tongTruocGiam;
	}

	public BigDecimal getTienUuDai() {
		return tienUuDai;
	}

	public BigDecimal getThanhTien() {
		return thanhTien;
	}

	public String getPhuongThucTT() {
		return phuongThucTT;
	}

	public String getTrangThai() {
		return trangThai;
	}
}

package Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class HoaDon {
	private String maHD;
	private boolean giaDaGomVat;
	private LocalDateTime ngayLap;
	private String phuongThucTT;
	private String trangThai;

	private BigDecimal tongTien = BigDecimal.ZERO;
	private BigDecimal tienKhachTra = BigDecimal.ZERO;
	private BigDecimal tienDatCoc = BigDecimal.ZERO;

	private NhanVien nhanVienLap;
	private KhachHang khachHang;
	private UuDai uuDai;

	private final List<ChiTietHoaDon> dsChiTiet = new ArrayList<>();

	public HoaDon() {
	}

	public HoaDon(String maHD, LocalDateTime ngayLap, String phuongThucTT, String trangThai, BigDecimal tongTien,
			BigDecimal tienKhachTra, BigDecimal tienDatCoc, NhanVien nhanVienLap, KhachHang khachHang, UuDai uuDai,
			List<ChiTietHoaDon> dsChiTiet) {
		this.maHD = maHD;
		this.ngayLap = ngayLap;
		this.phuongThucTT = phuongThucTT;
		this.trangThai = trangThai;
		this.tongTien = tongTien;
		this.tienKhachTra = tienKhachTra;
		this.tienDatCoc = tienDatCoc;
		this.nhanVienLap = nhanVienLap;
		this.khachHang = khachHang;
		this.uuDai = uuDai;

		if (dsChiTiet != null) {
			for (ChiTietHoaDon chiTiet : dsChiTiet) {
				themChiTiet(chiTiet);
			}
		}
	}

	/** Constructor đầy đủ, gồm cả kiểu giá dùng khi lưu hóa đơn. */
	public HoaDon(String maHD, LocalDateTime ngayLap, String phuongThucTT, String trangThai,
			BigDecimal tongTien, BigDecimal tienKhachTra, BigDecimal tienDatCoc,
			NhanVien nhanVienLap, KhachHang khachHang, UuDai uuDai,
			List<ChiTietHoaDon> dsChiTiet, boolean giaDaGomVat) {
		this(maHD, ngayLap, phuongThucTT, trangThai, tongTien, tienKhachTra, tienDatCoc,
				nhanVienLap, khachHang, uuDai, dsChiTiet);
		this.giaDaGomVat = giaDaGomVat;
	}

	public boolean isGiaDaGomVat() { return giaDaGomVat; }

	// DAO đọc phiên bản giá đã lưu; Controller gán true cho hóa đơn mới.
	public void setGiaDaGomVat(boolean value) { giaDaGomVat = value; }

	public String getMaHD() {
		return maHD;
	}

	// DAO gán mã khi cấp mã trong giao dịch lưu.
	public void setMaHD(String maHD) {
		this.maHD = maHD;
	}

	public LocalDateTime getNgayLap() {
		return ngayLap;
	}

	public String getPhuongThucTT() {
		return phuongThucTT;
	}

	public String getTrangThai() {
		return trangThai;
	}

	public BigDecimal getTongTien() {
		return tongTien;
	}

	// Controller tính tổng từ các dòng hàng rồi gán kết quả.
	public void setTongTien(BigDecimal tongTien) {
		this.tongTien = Objects.requireNonNull(tongTien, "Thiếu tổng tiền.");
	}

	public BigDecimal getTienKhachTra() {
		return tienKhachTra;
	}

	public BigDecimal getTienDatCoc() {
		return tienDatCoc;
	}

	public NhanVien getNhanVienLap() {
		return nhanVienLap;
	}

	public KhachHang getKhachHang() {
		return khachHang;
	}

	public UuDai getUuDai() {
		return uuDai;
	}

	public List<ChiTietHoaDon> getDsChiTiet() {
		return Collections.unmodifiableList(dsChiTiet);
	}

	public void themChiTiet(ChiTietHoaDon chiTiet) {
		Objects.requireNonNull(chiTiet, "Chi tiết hóa đơn không được để trống.");
		chiTiet.ganVaoHoaDon(this);
		dsChiTiet.add(chiTiet);
	}

	// Controller gọi sau khi đã xác nhận thanh toán hợp lệ.
	public void ghiNhanThanhToan(String phuongThucTT, BigDecimal tienKhachTra) {
		this.phuongThucTT = Objects.requireNonNull(phuongThucTT, "Thiếu phương thức thanh toán.");
		this.tienKhachTra = Objects.requireNonNull(tienKhachTra, "Thiếu số tiền khách trả.");
		this.trangThai = "Đã thanh toán";
	}

	@Override
	public String toString() {
		return maHD == null ? "" : maHD;
	}
}
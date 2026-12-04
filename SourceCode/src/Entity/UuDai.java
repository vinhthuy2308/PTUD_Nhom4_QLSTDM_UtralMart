package Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class UuDai {
	private String maUD;
	private String tenUD;
	private LoaiUuDai loaiUuDai;
	private BigDecimal giaTri;
	private LocalDateTime ngayBD;
	private LocalDateTime ngayKT;
	private BigDecimal giaTriHoaDonToiThieu;
	private boolean chiDanhChoThanhVien;
	private int tongSoLuong;
	private int soLuotDaDung;
	private TrangThaiUuDai trangThai;
	private String moTa;

	public UuDai() {
		loaiUuDai = LoaiUuDai.GIAM_PHAN_TRAM;
		giaTriHoaDonToiThieu = BigDecimal.ZERO;
		trangThai = TrangThaiUuDai.HOAT_DONG;
	}

	public UuDai(String maUD, String tenUD, LoaiUuDai loaiUuDai, BigDecimal giaTri, LocalDateTime ngayBD,
			LocalDateTime ngayKT, BigDecimal giaTriHoaDonToiThieu, boolean chiDanhChoThanhVien, int tongSoLuong,
			int soLuotDaDung, TrangThaiUuDai trangThai, String moTa) {
		this.maUD = maUD;
		this.tenUD = tenUD;
		this.loaiUuDai = loaiUuDai;
		this.giaTri = giaTri;
		this.ngayBD = ngayBD;
		this.ngayKT = ngayKT;
		this.giaTriHoaDonToiThieu = giaTriHoaDonToiThieu;
		this.chiDanhChoThanhVien = chiDanhChoThanhVien;
		this.tongSoLuong = tongSoLuong;
		this.soLuotDaDung = soLuotDaDung;
		this.trangThai = trangThai;
		this.moTa = moTa;
	}

	public String getMaUD() {
		return maUD;
	}

	public String getTenUD() {
		return tenUD;
	}

	public LoaiUuDai getLoaiUuDai() {
		return loaiUuDai;
	}

	public BigDecimal getGiaTri() {
		return giaTri;
	}

	public LocalDateTime getNgayBD() {
		return ngayBD;
	}

	public LocalDateTime getNgayKT() {
		return ngayKT;
	}

	public BigDecimal getGiaTriHoaDonToiThieu() {
		return giaTriHoaDonToiThieu;
	}

	public boolean isChiDanhChoThanhVien() {
		return chiDanhChoThanhVien;
	}

	public int getTongSoLuong() {
		return tongSoLuong;
	}

	public int getSoLuotDaDung() {
		return soLuotDaDung;
	}

	public TrangThaiUuDai getTrangThai() {
		return trangThai;
	}

	public String getMoTa() {
		return moTa;
	}

	// Mã được gán lần đầu, không đổi định danh của ưu đãi đã tồn tại.
	public void setMaUD(String maUD) {
		if (this.maUD != null && !this.maUD.equals(maUD)) {
			throw new IllegalStateException("Không được thay đổi mã ưu đãi.");
		}
		this.maUD = maUD;
	}

	public void setTenUD(String tenUD) {
		this.tenUD = tenUD;
	}

	public void setLoaiUuDai(LoaiUuDai loaiUuDai) {
		this.loaiUuDai = loaiUuDai;
	}

	public void setGiaTri(BigDecimal giaTri) {
		this.giaTri = giaTri;
	}

	public void setNgayBD(LocalDateTime ngayBD) {
		this.ngayBD = ngayBD;
	}

	public void setNgayKT(LocalDateTime ngayKT) {
		this.ngayKT = ngayKT;
	}

	public void setGiaTriHoaDonToiThieu(BigDecimal value) {
		giaTriHoaDonToiThieu = value;
	}

	public void setChiDanhChoThanhVien(boolean value) {
		chiDanhChoThanhVien = value;
	}

	public void setTongSoLuong(int tongSoLuong) {
		this.tongSoLuong = tongSoLuong;
	}

	public void setTrangThai(TrangThaiUuDai trangThai) {
		this.trangThai = trangThai;
	}

	public void setMoTa(String moTa) {
		this.moTa = moTa;
	}

	// soLuotDaDung chỉ đọc từ CSDL, không cung cấp setter cho form quản lý.
	@Override
	public String toString() {
		return maUD + " - " + tenUD;
	}
}
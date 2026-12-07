package Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class UuDai {
	private PhamViUuDai phamVi;
    private BigDecimal giamToiDa;
    private int soLuongToiThieu;
    private int luotToiDaMoiKhach;
    private boolean choKetHop;
    private boolean khongGioiHanLuot;
    private java.util.List<SanPham> sanPhamApDung;
    private java.util.List<DanhMucSanPham> danhMucApDung;
    private java.util.Set<HANGTHE> hangTheApDung;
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
		this.phamVi = PhamViUuDai.HOA_DON;
		this.giamToiDa = BigDecimal.ZERO;
		this.soLuongToiThieu = 1;
		this.sanPhamApDung = java.util.List.of();
		this.danhMucApDung = java.util.List.of();
		this.hangTheApDung = java.util.Set.of();
		loaiUuDai = LoaiUuDai.GIAM_PHAN_TRAM;
		giaTriHoaDonToiThieu = BigDecimal.ZERO;
		trangThai = TrangThaiUuDai.HOAT_DONG;
	}

	public UuDai(String maUD, String tenUD, LoaiUuDai loaiUuDai, BigDecimal giaTri, LocalDateTime ngayBD,
			LocalDateTime ngayKT, BigDecimal giaTriHoaDonToiThieu, boolean chiDanhChoThanhVien, int tongSoLuong,
			int soLuotDaDung, TrangThaiUuDai trangThai, String moTa) {
		this();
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
    /** Giá trị và loại ưu đãi là dữ liệu đầu vào; tiền giảm là kết quả tính. */
    public BigDecimal tinhTienGiam(BigDecimal coSo, int soLe) {
        if (coSo == null || coSo.signum() < 0 || giaTri == null || giaTri.signum() < 0 || loaiUuDai == null)
            throw new IllegalArgumentException("Ưu đãi thiếu dữ liệu tính tiền.");
        if (loaiUuDai == LoaiUuDai.GIAM_PHAN_TRAM && giaTri.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("Mức giảm phần trăm không vượt 100%.");
        BigDecimal giam = loaiUuDai == LoaiUuDai.GIAM_PHAN_TRAM
                ? coSo.multiply(giaTri).movePointLeft(2) : giaTri;
        return gioiHanGiam(giam, coSo, soLe);
    }

    public PhamViUuDai getPhamVi() { return phamVi; }
    public BigDecimal getGiamToiDa() { return giamToiDa; }
    public int getSoLuongToiThieu() { return soLuongToiThieu; }
    public int getLuotToiDaMoiKhach() { return luotToiDaMoiKhach; }
    public boolean isChoKetHop() { return choKetHop; }
    public boolean isKhongGioiHanLuot() { return khongGioiHanLuot; }
    public java.util.List<SanPham> getSanPhamApDung() { return sanPhamApDung; }
    public java.util.List<DanhMucSanPham> getDanhMucApDung() { return danhMucApDung; }
    public java.util.Set<HANGTHE> getHangTheApDung() { return hangTheApDung; }

    // Đây là dữ liệu điều kiện, không phải các thuộc tính tiền dẫn xuất.
    public void cauHinh(PhamViUuDai phamVi, BigDecimal giamToiDa, int soLuongToiThieu,
            int luotToiDaMoiKhach, boolean choKetHop, boolean khongGioiHanLuot,
            java.util.List<SanPham> sanPham, java.util.List<DanhMucSanPham> danhMuc,
            java.util.Set<HANGTHE> hangThe) {
        this.phamVi = java.util.Objects.requireNonNull(phamVi);
        this.giamToiDa = java.util.Objects.requireNonNull(giamToiDa);
        this.soLuongToiThieu = soLuongToiThieu;
        this.luotToiDaMoiKhach = luotToiDaMoiKhach;
        this.choKetHop = choKetHop; this.khongGioiHanLuot = khongGioiHanLuot;
        sanPhamApDung = java.util.List.copyOf(sanPham);
        danhMucApDung = java.util.List.copyOf(danhMuc);
        hangTheApDung = java.util.Set.copyOf(hangThe);
    }

    public UuDai(UuDai u) {
        this(u.maUD, u.tenUD, u.loaiUuDai, u.giaTri, u.ngayBD, u.ngayKT,
             u.giaTriHoaDonToiThieu, u.chiDanhChoThanhVien, u.tongSoLuong,
             u.soLuotDaDung, u.trangThai, u.moTa);
        cauHinh(u.phamVi, u.giamToiDa, u.soLuongToiThieu, u.luotToiDaMoiKhach,
                u.choKetHop, u.khongGioiHanLuot, u.sanPhamApDung, u.danhMucApDung, u.hangTheApDung);
    }

    public UuDai(String maUD, String tenUD, LoaiUuDai loaiUuDai, BigDecimal giaTri,
            LocalDateTime ngayBD, LocalDateTime ngayKT, BigDecimal giaTriHoaDonToiThieu,
            boolean chiDanhChoThanhVien, int tongSoLuong, int soLuotDaDung,
            TrangThaiUuDai trangThai, String moTa, PhamViUuDai phamVi, BigDecimal giamToiDa,
            int soLuongToiThieu, int luotToiDaMoiKhach, boolean choKetHop, boolean khongGioiHanLuot,
            java.util.List<SanPham> sanPham, java.util.List<DanhMucSanPham> danhMuc,
            java.util.Set<HANGTHE> hangThe) {
        this(maUD, tenUD, loaiUuDai, giaTri, ngayBD, ngayKT, giaTriHoaDonToiThieu,
                chiDanhChoThanhVien, tongSoLuong, soLuotDaDung, trangThai, moTa);
        cauHinh(phamVi, giamToiDa, soLuongToiThieu, luotToiDaMoiKhach, choKetHop,
                khongGioiHanLuot, sanPham, danhMuc, hangThe);
    }

    public boolean chuaSanPham(SanPham sp) {
        if (phamVi == PhamViUuDai.HOA_DON) return true;
        if (phamVi == PhamViUuDai.SAN_PHAM)
            return sanPhamApDung.stream().anyMatch(s -> s.getMaSP().equals(sp.getMaSP()));
        return sp.getDanhMuc() != null && danhMucApDung.stream()
                .anyMatch(d -> d.getMaDM().equals(sp.getDanhMuc().getMaDM()));
    }

    /** Mức trần theo một dòng SP; với ưu đãi hóa đơn là trần toàn hóa đơn. */
    public BigDecimal tinhTienGiamSanPham(BigDecimal thanhTien, int soLuong) {
        BigDecimal tien = loaiUuDai == LoaiUuDai.GIAM_TIEN
                ? giaTri.multiply(BigDecimal.valueOf(soLuong))
                : thanhTien.multiply(giaTri).movePointLeft(2);
        return gioiHanGiam(tien, thanhTien, 0);
    }

    private BigDecimal gioiHanGiam(BigDecimal tien, BigDecimal coSo, int soLe) {
        if (giamToiDa.signum() > 0) tien = tien.min(giamToiDa);
        return tien.min(coSo).max(BigDecimal.ZERO).setScale(soLe, java.math.RoundingMode.HALF_UP);
    }

	@Override
	public String toString() {
		return maUD + " - " + tenUD;
	}
}

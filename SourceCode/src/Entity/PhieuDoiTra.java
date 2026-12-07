package Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PhieuDoiTra {

	private String maPhieu;
	private LocalDateTime ngayLap;
	private String lyDo;

	private HoaDon hoaDon;
	private NhanVien nhanVienLap;

	private BigDecimal phiDoiTra;
    private BigDecimal tyLePhiDoiTra;
	private boolean loiKyThuat;
	private BigDecimal tongTienHangTra;
	private BigDecimal tongTienHangNhan;
	private BigDecimal tienChenhLech;
	private BigDecimal tongTienHoan;
	private BigDecimal tienKhachTraThem;

	private final List<ChiTietDoiTra> danhSachChiTiet;

	// ================= CONSTRUCTOR =================

	public PhieuDoiTra() {
		this.tyLePhiDoiTra = BigDecimal.TEN;
		this.tongTienHangTra = BigDecimal.ZERO;
		this.tongTienHangNhan = BigDecimal.ZERO;
		this.tienChenhLech = BigDecimal.ZERO;
		this.tongTienHoan = BigDecimal.ZERO;
		this.tienKhachTraThem = BigDecimal.ZERO;
		this.danhSachChiTiet = new ArrayList<>();
		this.ngayLap = LocalDateTime.now();
		this.phiDoiTra = BigDecimal.ZERO;
	}

	public PhieuDoiTra(String maPhieu, LocalDateTime ngayLap, String lyDo, HoaDon hoaDon, NhanVien nhanVienLap) {

		this();

		setMaPhieu(maPhieu);
		setNgayLap(ngayLap);
		setLyDo(lyDo);
		setHoaDon(hoaDon);
		setNhanVienLap(nhanVienLap);
	}

	public PhieuDoiTra(PhieuDoiTra phieu) {
		this();

		if (phieu == null) {
			throw new IllegalArgumentException("Phiếu cần sao chép không được null.");
		}

		if (phieu.getMaPhieu() != null)
			setMaPhieu(phieu.getMaPhieu());
		setNgayLap(phieu.getNgayLap());
		setLyDo(phieu.getLyDo());
		setHoaDon(phieu.getHoaDon());
		setNhanVienLap(phieu.getNhanVienLap());
		setTyLePhiDoiTra(phieu.getTyLePhiDoiTra());
		setLoiKyThuat(phieu.isLoiKyThuat());

		for (ChiTietDoiTra chiTiet : phieu.getDanhSachChiTiet()) {

			themChiTiet(new ChiTietDoiTra(chiTiet));
		}
	}

	// ================= GETTER =================

	public String getMaPhieu() {
		return maPhieu;
	}

	public LocalDateTime getNgayLap() {
		return ngayLap;
	}

	public String getLyDo() {
		return lyDo;
	}

	public HoaDon getHoaDon() {
		return hoaDon;
	}

	public NhanVien getNhanVienLap() {
		return nhanVienLap;
	}

	public BigDecimal getPhiDoiTra() {
		setPhiDoiTra();
		return phiDoiTra;
	}

	public List<ChiTietDoiTra> getDanhSachChiTiet() {
		return Collections.unmodifiableList(danhSachChiTiet);
	}

	// ================= SETTER =================

	public void setMaPhieu(String maPhieu) {
		if (maPhieu == null || !maPhieu.trim().matches("PDT\\d{12}")) {

			throw new IllegalArgumentException("Mã phiếu phải gồm PDT + ddMMyyyy " + "+ 4 chữ số thứ tự.");
		}

		String maMoi = maPhieu.trim();

		if (this.maPhieu != null && !this.maPhieu.equals(maMoi)) {

			throw new IllegalArgumentException("Không được thay đổi mã phiếu.");
		}

		this.maPhieu = maMoi;
	}

	public void setNgayLap(LocalDateTime ngayLap) {
		if (ngayLap == null) {
			throw new IllegalArgumentException("Ngày lập không được null.");
		}

		this.ngayLap = ngayLap;
	}

	public void setLyDo(String lyDo) {
		if (lyDo == null || lyDo.trim().isEmpty()) {
			throw new IllegalArgumentException("Lý do đổi trả không được để trống.");
		}

		if (lyDo.trim().length() > 1000) {
			throw new IllegalArgumentException("Lý do không được vượt quá 1.000 ký tự.");
		}

		this.lyDo = lyDo.trim();
	}

	public void setHoaDon(HoaDon hoaDon) {
		if (hoaDon == null || hoaDon.getMaHD() == null || hoaDon.getMaHD().trim().isEmpty()) {

			throw new IllegalArgumentException("Hóa đơn gốc phải có mã hợp lệ.");
		}

		this.hoaDon = hoaDon;
	}

	public void setNhanVienLap(NhanVien nhanVienLap) {
		if (nhanVienLap == null || nhanVienLap.getMaNV() == null || nhanVienLap.getMaNV().trim().isEmpty()) {

			throw new IllegalArgumentException("Nhân viên lập phiếu phải có mã hợp lệ.");
		}

		this.nhanVienLap = nhanVienLap;
	}

	public BigDecimal getTyLePhiDoiTra() { return tyLePhiDoiTra; }
    public void setTyLePhiDoiTra(BigDecimal value) {
        if (value == null || value.signum() < 0 || value.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("Tỷ lệ phí phải từ 0 đến 100%.");
        tyLePhiDoiTra = value;
    }
    public BigDecimal tinhPhiDoiTra() {
        return loiKyThuat ? BigDecimal.ZERO : tinhTongTienHangTra().multiply(tyLePhiDoiTra)
                .movePointLeft(2).setScale(2, java.math.RoundingMode.HALF_UP);
    }
    public void setPhiDoiTra() { phiDoiTra = tinhPhiDoiTra(); }

	// ================= QUẢN LÝ CHI TIẾT =================

	public void themChiTiet(ChiTietDoiTra chiTiet) {
		if (chiTiet == null || chiTiet.getSanPham() == null || chiTiet.getSanPham().getMaSP() == null
				|| chiTiet.getSanPham().getMaSP().trim().isEmpty()) {

			throw new IllegalArgumentException("Chi tiết phải có sản phẩm hợp lệ.");
		}

		String maSP = chiTiet.getSanPham().getMaSP();

		boolean daTonTai = danhSachChiTiet.stream()
				.anyMatch(d -> d.getSanPham().getMaSP().equals(maSP) && d.getHinhThuc() == chiTiet.getHinhThuc());

		if (daTonTai) {
			throw new IllegalArgumentException("Sản phẩm đã có trong cùng hình thức.");
		}

		chiTiet.ganPhieuDoiTra(this);
		danhSachChiTiet.add(chiTiet);
	}

	public void xoaChiTiet(int viTri) {
		if (viTri < 0 || viTri >= danhSachChiTiet.size()) {
			throw new IllegalArgumentException("Vị trí chi tiết không hợp lệ.");
		}

		ChiTietDoiTra chiTiet = danhSachChiTiet.remove(viTri);

		chiTiet.boGanPhieuDoiTra(this);
	}

	public BigDecimal getTongTienHangTra() {
		setTongTienHangTra();
		return tongTienHangTra;
	}

	public BigDecimal tinhTongTienHangTra() { return tinhTong(HINHTHUCDOITRA.TRA_HANG); }
    public void setTongTienHangTra() { tongTienHangTra = tinhTongTienHangTra(); }

	public BigDecimal getTongTienHangNhan() {
		setTongTienHangNhan();
		return tongTienHangNhan;
	}

	public BigDecimal tinhTongTienHangNhan() { return tinhTong(HINHTHUCDOITRA.DOI_HANG); }
    public void setTongTienHangNhan() { tongTienHangNhan = tinhTongTienHangNhan(); }

	public BigDecimal getTienChenhLech() {
		setTienChenhLech();
		return tienChenhLech;
	}

	public BigDecimal tinhTienChenhLech() { return tinhTongTienHangNhan().subtract(tinhTongTienHangTra()).add(tinhPhiDoiTra()); }
    public void setTienChenhLech() { tienChenhLech = tinhTienChenhLech(); }

	public BigDecimal getTongTienHoan() {
		setTongTienHoan();
		return tongTienHoan;
	}

	public BigDecimal tinhTongTienHoan() { return tinhTienChenhLech().negate().max(BigDecimal.ZERO); }
    public void setTongTienHoan() { tongTienHoan = tinhTongTienHoan(); }

	public BigDecimal getTienKhachTraThem() {
		setTienKhachTraThem();
		return tienKhachTraThem;
	}

	public BigDecimal tinhTienKhachTraThem() { return tinhTienChenhLech().max(BigDecimal.ZERO); }
    public void setTienKhachTraThem() { tienKhachTraThem = tinhTienKhachTraThem(); }

    private BigDecimal tinhTong(HINHTHUCDOITRA loai) {
        BigDecimal tong = BigDecimal.ZERO;
        for (ChiTietDoiTra ct : danhSachChiTiet)
            if (ct.getHinhThuc() == loai) tong = tong.add(ct.tinhThanhTien());
        return tong;
    }

	@Override
	public String toString() {
		return "PhieuDoiTra{" + "maPhieu='" + maPhieu + '\'' + ", maHD='" + (hoaDon == null ? "" : hoaDon.getMaHD())
				+ '\'' + ", ngayLap=" + ngayLap + ", lyDo='" + lyDo + '\'' + ", phiDoiTra=" + phiDoiTra
				+ ", tongTienHoan=" + getTongTienHoan() + ", tienKhachTraThem=" + getTienKhachTraThem() + '}';
	}

	public boolean isLoiKyThuat() {
		return loiKyThuat;
	}

	public void setLoiKyThuat(boolean value) {
		loiKyThuat = value;
	}
}

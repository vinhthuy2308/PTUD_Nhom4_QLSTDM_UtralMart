package Entity;

import java.math.BigDecimal;

public class SanPham {
	private String maSP, tenSP, thongSoKyThuat;
	private String duongDanAnh;
	private BigDecimal donGiaNhap, giaBan;
	private int soLuongTon;
	private boolean trangThaiSanPham;
	private DanhMucSanPham danhMuc;
	private NhaCungCap nhaCungCap;
	private boolean quanLySerial;

	public SanPham() {
	}

	public SanPham(String maSP, String tenSP, BigDecimal donGiaNhap, int soLuongTon, String thongSoKyThuat,
			boolean trangThaiSanPham, BigDecimal giaBan, String duongDanAnh, DanhMucSanPham danhMuc,
			NhaCungCap nhaCungCap, boolean quanLySerial) {
		this.maSP = maSP;
		this.tenSP = tenSP;
		this.donGiaNhap = donGiaNhap;
		this.soLuongTon = soLuongTon;
		this.thongSoKyThuat = thongSoKyThuat;
		this.trangThaiSanPham = trangThaiSanPham;
		this.giaBan = giaBan;
		this.duongDanAnh = duongDanAnh;
		this.danhMuc = danhMuc;
		this.nhaCungCap = nhaCungCap;
		this.quanLySerial = quanLySerial;
	}

	public String getMaSP() {
		return maSP;
	}

	public void setMaSP(String maSP) {
		this.maSP = maSP;
	}

	public String getTenSP() {
		return tenSP;
	}

	public void setTenSP(String tenSP) {
		this.tenSP = tenSP;
	}

	public BigDecimal getGiaBan() {
		return giaBan;
	}

	public void setGiaBan(BigDecimal giaBan) {
		this.giaBan = giaBan;
	}

	public int getSoLuongTon() {
		return soLuongTon;
	}

	public void setSoLuongTon(int soLuongTon) {
		this.soLuongTon = soLuongTon;
	}

	public boolean isTrangThaiSanPham() {
		return trangThaiSanPham;
	}

	public void setTrangThaiSanPham(boolean trangThaiSanPham) {
		this.trangThaiSanPham = trangThaiSanPham;
	}

	public String getThongSoKyThuat() {
		return thongSoKyThuat;
	}

	public String getDuongDanAnh() {
		return duongDanAnh;
	}

	public BigDecimal getDonGiaNhap() {
		return donGiaNhap;
	}

	public DanhMucSanPham getDanhMuc() {
		return danhMuc;
	}

	public NhaCungCap getNhaCungCap() {
		return nhaCungCap;
	}

	public void setDuongDanAnh(String duongDanAnh) {
		this.duongDanAnh = duongDanAnh;
	}

	public boolean isQuanLySerial() {
		return quanLySerial;
	}

	public String getMaDM() {
		return danhMuc == null ? null : danhMuc.getMaDM();
	}

	public String getTenDanhMuc() {
		return danhMuc == null ? null : danhMuc.getTenDM();
	}

	public String getMaNCC() {
		return nhaCungCap == null ? null : nhaCungCap.getMaNCC();
	}

	private Thue layThue() {
		return danhMuc == null ? null : danhMuc.getThue();
	}

	public String getMaThue() {
		Thue thue = layThue();
		return thue == null ? null : thue.getMaThue();
	}

	public String getTenThue() {
		Thue thue = layThue();
		return thue == null ? null : thue.getTenThue();
	}

	public BigDecimal getPhanTramThue() {
		Thue thue = layThue();
		return thue == null ? null : thue.getPhanTram();
	}

	@Override
	public String toString() {
		return tenSP == null ? "" : tenSP;
	}

}

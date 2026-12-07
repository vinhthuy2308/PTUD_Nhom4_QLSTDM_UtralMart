package Entity;

import java.math.BigDecimal;

public class SanPham {
	private String maSP;
	private String tenSP;
	private String thongSoKyThuat;
	private String duongDanAnh;
	private BigDecimal donGiaNhap;
	private BigDecimal giaBan;
	private int soLuongTon;
	private boolean trangThaiSanPham;
	private DanhMucSanPham danhMuc;
	private NhaCungCap nhaCungCap;
	private boolean quanLySerial;

	public SanPham() {
	}

	public SanPham(String maSP, String tenSP, BigDecimal donGiaNhap, int soLuongTon, String thongSoKyThuat,
			boolean trangThaiSanPham, String duongDanAnh, DanhMucSanPham danhMuc,
			NhaCungCap nhaCungCap, boolean quanLySerial) {
		this.maSP = maSP;
		this.tenSP = tenSP;
		this.donGiaNhap = donGiaNhap;
		this.soLuongTon = soLuongTon;
		this.thongSoKyThuat = thongSoKyThuat;
		this.trangThaiSanPham = trangThaiSanPham;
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
		setGiaBan();
		return giaBan;
	}

	public BigDecimal tinhGiaBan() {
        if (donGiaNhap == null || donGiaNhap.signum() < 0 || danhMuc == null
                || danhMuc.getTyLeLoiNhuan() == null || danhMuc.getTyLeLoiNhuan().signum() < 0
                || getPhanTramThue() == null || getPhanTramThue().signum() < 0
                || getPhanTramThue().compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("Thiếu hoặc sai giá nhập, lợi nhuận, thuế danh mục.");
        return donGiaNhap.multiply(BigDecimal.ONE.add(danhMuc.getTyLeLoiNhuan().movePointLeft(2)))
                .multiply(BigDecimal.ONE.add(getPhanTramThue().movePointLeft(2)))
                .setScale(0, java.math.RoundingMode.HALF_UP);
    }

    public void setGiaBan() { giaBan = tinhGiaBan(); }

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

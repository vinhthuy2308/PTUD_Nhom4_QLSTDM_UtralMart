package Entity;

import java.math.BigDecimal;

public class DanhMucSanPham {
	private String maDM;
	private String tenDM;
	private String moTa;
	private BigDecimal tyLeLoiNhuan;
	private Thue thue;

	public DanhMucSanPham() {
	}

	public DanhMucSanPham(String maDM, String tenDM, BigDecimal tyLeLoiNhuan, String moTa, Thue thue) {
		this.maDM = maDM;
		this.tenDM = tenDM;
		this.tyLeLoiNhuan = tyLeLoiNhuan;
		this.moTa = moTa;
		this.thue = thue;
	}

	public String getMaDM() {
		return maDM;
	}

	public String getTenDM() {
		return tenDM;
	}

	public BigDecimal getTyLeLoiNhuan() {
		return tyLeLoiNhuan;
	}

	public String getMoTa() {
		return moTa;
	}

	public Thue getThue() {
		return thue;
	}

	@Override
	public String toString() {
		return tenDM == null ? "" : tenDM;
	}

}
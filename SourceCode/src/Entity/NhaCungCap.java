package Entity;

public class NhaCungCap {
	private String maNCC;
	private String tenNCC;
	private String soDienThoai;
	private String diaChi;

	private boolean dangHopTac;

	public boolean isDangHopTac() { return dangHopTac; }

	public void setDangHopTac(boolean value) { dangHopTac = value; }

	public NhaCungCap() {
		this.dangHopTac = true;
	}

	public NhaCungCap(String ma, String ten, String sdt, String dc) {
		this();
		maNCC = ma;
		tenNCC = ten;
		soDienThoai = sdt;
		diaChi = dc;
	}

	public String getMaNCC() {
		return maNCC;
	}

	public void setMaNCC(String v) {
		maNCC = v;
	}

	public String getTenNCC() {
		return tenNCC;
	}

	public void setTenNCC(String v) {
		tenNCC = v;
	}

	public String getSoDienThoai() {
		return soDienThoai;
	}

	public void setSoDienThoai(String v) {
		soDienThoai = v;
	}

	public String getDiaChi() {
		return diaChi;
	}

	public void setDiaChi(String v) {
		diaChi = v;
	}
}
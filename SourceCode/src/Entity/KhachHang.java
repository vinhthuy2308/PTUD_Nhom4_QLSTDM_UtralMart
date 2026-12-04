package Entity;

public class KhachHang {
	private String maKH;
	private String hoTen;
	private String soDienThoai;
	private String diaChi;
	private int diemTichLuy;
	private HANGTHE hangThe = HANGTHE.DONG;

	public KhachHang() {
	}

	public KhachHang(String maKH, String hoTen, String soDienThoai, String diaChi) {
		this(maKH, hoTen, soDienThoai, diaChi, 0, HANGTHE.DONG);
	}

	public KhachHang(String maKH, String hoTen, String soDienThoai, String diaChi, int diemTichLuy, HANGTHE hangThe) {
		this.maKH = maKH;
		this.hoTen = hoTen;
		this.soDienThoai = soDienThoai;
		this.diaChi = diaChi;
		this.diemTichLuy = diemTichLuy;
		this.hangThe = hangThe;
	}

	public String getMaKH() {
		return maKH;
	}

	public void setMaKH(String maKH) {
		this.maKH = maKH;
	}

	public String getHoTen() {
		return hoTen;
	}

	public void setHoTen(String hoTen) {
		this.hoTen = hoTen;
	}

	public String getSoDienThoai() {
		return soDienThoai;
	}

	public void setSoDienThoai(String soDienThoai) {
		this.soDienThoai = soDienThoai;
	}

	public String getDiaChi() {
		return diaChi;
	}

	public void setDiaChi(String diaChi) {
		this.diaChi = diaChi;
	}

	public int getDiemTichLuy() {
		return diemTichLuy;
	}

	public void setDiemTichLuy(int diemTichLuy) {
		this.diemTichLuy = diemTichLuy;
	}

	public HANGTHE getHangThe() {
		return hangThe;
	}

	public void setHangThe(HANGTHE hangThe) {
		this.hangThe = hangThe;
	}

	@Override
	public String toString() {
		return "KhachHang{maKH='" + maKH + "', hoTen='" + hoTen + "', soDienThoai='" + soDienThoai + "', diaChi='"
				+ diaChi + "', diemTichLuy=" + diemTichLuy + ", hangThe=" + hangThe + "}";
	}
}

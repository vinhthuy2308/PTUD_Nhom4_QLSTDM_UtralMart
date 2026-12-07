package Entity;

public class KhachHang {
	private String maKH;
	private String hoTen;
	private String soDienThoai;
	private String diaChi;
	private int diemTichLuy;
	private HANGTHE hangThe;

	public KhachHang() {
		this.hangThe = HANGTHE.DONG;
	}

	public KhachHang(String maKH, String hoTen, String soDienThoai, String diaChi) {
		this(maKH, hoTen, soDienThoai, diaChi, 0);
	}

	public KhachHang(String maKH, String hoTen, String soDienThoai, String diaChi, int diemTichLuy) {
		this();
		this.maKH = maKH;
		this.hoTen = hoTen;
		this.soDienThoai = soDienThoai;
		this.diaChi = diaChi;
		if (diemTichLuy < 0) throw new IllegalArgumentException("Điểm không được âm.");
        this.diemTichLuy = diemTichLuy;
		setHangThe();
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
        if (diemTichLuy < 0) throw new IllegalArgumentException("Điểm không được âm.");
        this.diemTichLuy = diemTichLuy;
        setHangThe();
    }

	public HANGTHE getHangThe() {
		setHangThe();
		return hangThe;
	}

	public HANGTHE tinhHangThe() {
        if (diemTichLuy >= 5000) return HANGTHE.KIMCUONG;
        if (diemTichLuy >= 1000) return HANGTHE.VANG;
        if (diemTichLuy >= 500) return HANGTHE.BAC;
        return HANGTHE.DONG;
    }

    public void setHangThe() { hangThe = tinhHangThe(); }

	@Override
	public String toString() {
		return "KhachHang{maKH='" + maKH + "', hoTen='" + hoTen + "', soDienThoai='" + soDienThoai + "', diaChi='"
				+ diaChi + "', diemTichLuy=" + diemTichLuy + ", hangThe=" + hangThe + "}";
	}
}

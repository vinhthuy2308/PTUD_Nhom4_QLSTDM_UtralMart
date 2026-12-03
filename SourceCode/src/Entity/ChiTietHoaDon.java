package Entity;



public class ChiTietHoaDon {
	private String maHD;
	private String maSP;
	private int soLuong;
	private double donGia;
	private double thanhTien;
	private double phanTramThue;
	private double tienThue;
	private double tienChietKhau;

	public ChiTietHoaDon() {
	}

	public ChiTietHoaDon(String maSP, int soLuong, double donGia, double phanTramThue, double tienChietKhau) {
		this.maSP = maSP;
		this.soLuong = soLuong;
		this.donGia = donGia;
		this.thanhTien = soLuong * donGia;
		this.phanTramThue = phanTramThue;
		this.tienThue = thanhTien * phanTramThue / 100.0;
		this.tienChietKhau = tienChietKhau;
	}

	public String getMaHD() {
		return maHD;
	}

	public void setMaHD(String maHD) {
		this.maHD = maHD;
	}

	public String getMaSP() {
		return maSP;
	}

	public void setMaSP(String maSP) {
		this.maSP = maSP;
	}

	public int getSoLuong() {
		return soLuong;
	}

	public void setSoLuong(int soLuong) {
		this.soLuong = soLuong;
		capNhatThanhTien();
	}

	public double getDonGia() {
		return donGia;
	}

	public void setDonGia(double donGia) {
		this.donGia = donGia;
		capNhatThanhTien();
	}

	public double getThanhTien() {
		return thanhTien;
	}

	public void setThanhTien(double thanhTien) {
		this.thanhTien = thanhTien;
	}

	public double getPhanTramThue() {
		return phanTramThue;
	}

	public void setPhanTramThue(double phanTramThue) {
		this.phanTramThue = phanTramThue;
		this.tienThue = thanhTien * phanTramThue / 100.0;
	}

	public double getTienThue() {
		return tienThue;
	}

	public void setTienThue(double tienThue) {
		this.tienThue = tienThue;
	}

	public double getTienChietKhau() {
		return tienChietKhau;
	}

	public void setTienChietKhau(double tienChietKhau) {
		this.tienChietKhau = tienChietKhau;
	}

	private void capNhatThanhTien() {
		this.thanhTien = soLuong * donGia;
		this.tienThue = thanhTien * phanTramThue / 100.0;
	}

	public double getThanhToan() {
		return thanhTien + tienThue - tienChietKhau;
	}

	/** Trả về thông báo lỗi nếu chi tiết hóa đơn vi phạm ràng buộc nghiệp vụ. */
	public String kiemTraHopLe() {
		if (maHD == null || maHD.isBlank()) return "Mã hóa đơn không được để trống.";
		if (maSP == null || maSP.isBlank()) return "Mã sản phẩm không được để trống.";
		if (soLuong <= 0) return "Số lượng phải lớn hơn 0.";
		if (!laSoKhongAm(donGia) || !laSoKhongAm(thanhTien)
				|| !laSoKhongAm(tienThue) || !laSoKhongAm(tienChietKhau)) {
			return "Đơn giá, thành tiền, tiền thuế và chiết khấu phải là số không âm hợp lệ.";
		}
		if (!Double.isFinite(phanTramThue) || phanTramThue < 0 || phanTramThue > 100) {
			return "Phần trăm thuế phải nằm trong khoảng 0 đến 100.";
		}
		if (Math.abs(thanhTien - soLuong * donGia) > 0.01) {
			return "Thành tiền phải bằng số lượng nhân đơn giá.";
		}
		if (Math.abs(tienThue - thanhTien * phanTramThue / 100.0) > 0.01) {
			return "Tiền thuế không khớp với thành tiền và phần trăm thuế.";
		}
		if (tienChietKhau > thanhTien + tienThue) {
			return "Chiết khấu không được vượt quá số tiền của dòng hàng.";
		}
		return null;
	}

	private boolean laSoKhongAm(double giaTri) {
		return Double.isFinite(giaTri) && giaTri >= 0;
	}

}

package Entity;

import java.time.LocalTime;
import java.time.LocalDate;

public class CaLam {
	private String maCa;
	private MauCaLam mauCaLam;
	// Tên và giờ đã ghi nhận cho ca trong ngày.
	private String tenCa;
	private LocalTime gioBatDau;
	private LocalTime gioKetThuc;
	private LocalDate ngay;

	public CaLam() {
	}

	public CaLam(String maCa, MauCaLam mauCaLam, String tenCa, LocalTime gioBatDau, LocalTime gioKetThuc,
			LocalDate ngay) {
		setMaCa(maCa);
		setMauCaLam(mauCaLam);
		setTenCa(tenCa);
		setGioBatDau(gioBatDau);
		setGioKetThuc(gioKetThuc);
		setNgay(ngay);
	}

	public String getMaCa() {
		return maCa;
	}

	public void setMaCa(String value) {
		if (value == null || value.trim().isEmpty())
			throw new IllegalArgumentException("Mã ca không được rỗng.");
		maCa = value.trim();
	}

	public MauCaLam getMauCaLam() {
		return mauCaLam;
	}

	public void setMauCaLam(MauCaLam value) {
		if (value == null || value.getMaLoaiCa() == null)
			throw new IllegalArgumentException("Chọn mẫu ca làm hợp lệ.");
		mauCaLam = value;
	}

	public String getTenCa() {
		return tenCa;
	}

	public void setTenCa(String value) {
		if (value == null || value.trim().isEmpty())
			throw new IllegalArgumentException("Tên ca không được rỗng.");
		tenCa = value.trim();
	}

	public LocalTime getGioBatDau() {
		return gioBatDau;
	}

	public void setGioBatDau(LocalTime value) {
		if (value == null)
			throw new IllegalArgumentException("Giờ bắt đầu không được rỗng.");
		gioBatDau = value;
	}

	public LocalTime getGioKetThuc() {
		return gioKetThuc;
	}

	public void setGioKetThuc(LocalTime value) {
		if (value == null || gioBatDau == null || !value.isAfter(gioBatDau))
			throw new IllegalArgumentException("Giờ kết thúc phải sau giờ bắt đầu trong cùng ngày.");
		gioKetThuc = value;
	}

	public LocalDate getNgay() {
		return ngay;
	}

	public void setNgay(LocalDate value) {
		if (value == null)
			throw new IllegalArgumentException("Ngày ca không được rỗng.");
		ngay = value;
	}

	@Override
	public String toString() {
		return tenCa + " (" + gioBatDau + " - " + gioKetThuc + ")";
	}
}

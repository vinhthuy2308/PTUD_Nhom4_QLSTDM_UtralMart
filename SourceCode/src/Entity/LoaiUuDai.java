package Entity;

public enum LoaiUuDai {
	GIAM_PHAN_TRAM("Giảm phần trăm"), GIAM_TIEN("Giảm số tiền");

	private final String tenHienThi;

	LoaiUuDai(String tenHienThi) {
		this.tenHienThi = tenHienThi;
	}

	@Override
	public String toString() {
		return tenHienThi;
	}
}

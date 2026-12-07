package Entity;

public enum TrangThaiUuDai {
    HOAT_DONG("Hoạt động"),
    TAM_NGUNG("Tạm ngưng");

    private final String tenHienThi;

    TrangThaiUuDai(String tenHienThi) {
        this.tenHienThi = tenHienThi;
    }

    @Override
    public String toString() {
        return tenHienThi;
    }
}

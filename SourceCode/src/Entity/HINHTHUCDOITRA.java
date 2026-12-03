package Entity;

public enum HINHTHUCDOITRA {

    TRA_HANG("Hàng khách trả"),
    DOI_HANG("Hàng nhận thay thế");

    private final String tenHinhThuc;

    HINHTHUCDOITRA(String tenHinhThuc) {
        this.tenHinhThuc = tenHinhThuc;
    }

    public String getTenHinhThuc() {
        return tenHinhThuc;
    }

    @Override
    public String toString() {
        return tenHinhThuc;
    }
}
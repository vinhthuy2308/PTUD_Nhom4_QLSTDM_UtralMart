package Entity;

public enum PhamViUuDai {
    HOA_DON("Toàn hóa đơn"), SAN_PHAM("Sản phẩm được chọn"), DANH_MUC("Danh mục được chọn");
    private final String nhan;
    PhamViUuDai(String nhan) { this.nhan = nhan; }
    @Override public String toString() { return nhan; }
}

package Entity;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ChiTietDoiTra {

    private int soLuong;
    private BigDecimal donGia;
    // Giá trị dòng là số tiền đã phân bổ chính xác, có thể lệch vài xu
    // so với đơn giá trung bình đã làm tròn nhân số lượng.
    private BigDecimal thanhTienChot;
    private SanPham sanPham;
    private HINHTHUCDOITRA hinhThuc;
    private PhieuDoiTra phieuDoiTra;

    // ================= CONSTRUCTOR =================

    public ChiTietDoiTra() {
        this.soLuong = 1;
        this.donGia = BigDecimal.ZERO.setScale(2);
        this.hinhThuc = HINHTHUCDOITRA.TRA_HANG;
    }

    public ChiTietDoiTra(
            int soLuong,
            BigDecimal donGia,
            SanPham sanPham,
            HINHTHUCDOITRA hinhThuc) {

        setSoLuong(soLuong);
        setDonGia(donGia);
        setSanPham(sanPham);
        setHinhThuc(hinhThuc);
    }

    // Sao chép dòng chi tiết, chưa gắn vào phiếu.
    public ChiTietDoiTra(ChiTietDoiTra chiTiet) {
        if (chiTiet == null) {
            throw new IllegalArgumentException(
                    "Chi tiết cần sao chép không được null."
            );
        }

        setSoLuong(chiTiet.getSoLuong());
        setDonGia(chiTiet.getDonGia());
        setSanPham(chiTiet.getSanPham());
        setHinhThuc(chiTiet.getHinhThuc());
        setThanhTien(chiTiet.getThanhTien());
    }

    // ================= GETTER =================

    public int getSoLuong() {
        return soLuong;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public HINHTHUCDOITRA getHinhThuc() {
        return hinhThuc;
    }

    public PhieuDoiTra getPhieuDoiTra() {
        return phieuDoiTra;
    }

    public BigDecimal getThanhTien() {
        return tinhThanhTien();
    }

    // ================= SETTER =================

    public void setSoLuong(int soLuong) {
        if (soLuong <= 0) {
            throw new IllegalArgumentException(
                    "Số lượng phải lớn hơn 0."
            );
        }

        this.soLuong = soLuong;
        this.thanhTienChot = null;
    }

    public void setDonGia(BigDecimal donGia) {
        if (donGia == null || donGia.signum() < 0) {
            throw new IllegalArgumentException(
                    "Đơn giá phải lớn hơn hoặc bằng 0."
            );
        }

        this.thanhTienChot = null;
        this.donGia = donGia.setScale(
                2, RoundingMode.HALF_UP
        );
    }

    public void setSanPham(SanPham sanPham) {
        if (sanPham == null
                || sanPham.getMaSP() == null
                || sanPham.getMaSP().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Sản phẩm phải có mã hợp lệ."
            );
        }

        this.sanPham = sanPham;
    }

    public void setHinhThuc(HINHTHUCDOITRA hinhThuc) {
        if (hinhThuc == null) {
            throw new IllegalArgumentException(
                    "Hình thức đổi trả không được null."
            );
        }

        this.hinhThuc = hinhThuc;
    }

    /*
     * Chỉ gọi thông qua PhieuDoiTra.themChiTiet().
     * Không cho chuyển một dòng đang thuộc phiếu khác.
     */
    void ganPhieuDoiTra(PhieuDoiTra phieuDoiTra) {
        if (phieuDoiTra == null) {
            throw new IllegalArgumentException(
                    "Phiếu đổi trả không được null."
            );
        }

        if (this.phieuDoiTra != null
                && this.phieuDoiTra != phieuDoiTra) {

            throw new IllegalArgumentException(
                    "Chi tiết đã thuộc phiếu đổi trả khác."
            );
        }

        this.phieuDoiTra = phieuDoiTra;
    }

    void boGanPhieuDoiTra(PhieuDoiTra phieuDoiTra) {
        if (this.phieuDoiTra == phieuDoiTra) {
            this.phieuDoiTra = null;
        }
    }

    // ================= NGHIỆP VỤ =================

    public BigDecimal tinhThanhTien() {
        return thanhTienChot != null ? thanhTienChot
                : donGia.multiply(BigDecimal.valueOf(soLuong));
    }

    @Override
    public String toString() {
        return "ChiTietDoiTra{" +
                "maSP='" +
                (sanPham == null ? "" : sanPham.getMaSP()) +
                '\'' +
                ", soLuong=" + soLuong +
                ", donGia=" + donGia +
                ", thanhTien=" + tinhThanhTien() +
                ", hinhThuc=" + hinhThuc +
                '}';
    }

    public void setThanhTien(BigDecimal thanhTien) {
        if (thanhTien == null || thanhTien.signum() < 0) {
            throw new IllegalArgumentException("Thành tiền không được âm hoặc null.");
        }
        this.thanhTienChot = thanhTien.setScale(2, RoundingMode.HALF_UP);
    }

}
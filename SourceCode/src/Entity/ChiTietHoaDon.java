package Entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public class ChiTietHoaDon {
    private UuDai uuDaiSanPham;
    private HoaDon hoaDon;
    private List<String> dsSerial;
    private SanPham sanPham;
    private int soLuong;
    private BigDecimal donGia;
    private BigDecimal phanTramThue;
    // Thuộc tính dẫn xuất: không nhận trong constructor/setter có tham số.
    private BigDecimal thanhTien;
    private BigDecimal tienThue;
    private BigDecimal tienChietKhau;

    public ChiTietHoaDon() {
        this.dsSerial = List.of();
        this.donGia = BigDecimal.ZERO;
        this.phanTramThue = BigDecimal.ZERO;
        this.thanhTien = BigDecimal.ZERO;
        this.tienThue = BigDecimal.ZERO;
        this.tienChietKhau = BigDecimal.ZERO;
    }

    public ChiTietHoaDon(HoaDon hoaDon, SanPham sanPham, int soLuong,
            BigDecimal donGia, BigDecimal phanTramThue) {
        this();
        this.hoaDon = hoaDon;
        this.sanPham = Objects.requireNonNull(sanPham, "Thiếu sản phẩm.");
        if (soLuong <= 0 || donGia == null || donGia.signum() < 0 || phanTramThue == null
                || phanTramThue.signum() < 0 || phanTramThue.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("Số lượng, đơn giá hoặc thuế suất không hợp lệ.");
        this.soLuong = soLuong;
        this.donGia = donGia;
        this.phanTramThue = phanTramThue;
    }

    public ChiTietHoaDon(HoaDon hd, SanPham sp, int sl, BigDecimal gia, BigDecimal thue, UuDai uuDaiSanPham) {
        this(hd, sp, sl, gia, thue);
        this.uuDaiSanPham = uuDaiSanPham == null ? null : new UuDai(uuDaiSanPham);
    }

    public BigDecimal tinhThanhTien() {
        return donGia.multiply(BigDecimal.valueOf(soLuong)).setScale(soLe(), RoundingMode.HALF_UP);
    }

    public BigDecimal tinhTienThue() {
        if (hoaDon == null || hoaDon.isGiaDaGomVat())
            return tinhThanhTien().multiply(phanTramThue)
                    .divide(BigDecimal.valueOf(100).add(phanTramThue), 0, RoundingMode.HALF_UP);
        BigDecimal coSo = hoaDon.isThueSauChietKhau()
                ? tinhThanhTien().subtract(tinhTienChietKhau()) : tinhThanhTien();
        return coSo.multiply(phanTramThue).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
    }

    public UuDai getUuDaiSanPham() { return uuDaiSanPham; }
    public void chonUuDaiSanPham(UuDai u) {
        if (hoaDon != null && hoaDon.getMaHD() != null)
            throw new IllegalStateException("Không đổi ưu đãi của hóa đơn đã lưu.");
        uuDaiSanPham = u == null ? null : new UuDai(u);
    }
    public BigDecimal tinhGiamSanPham() {
        return uuDaiSanPham == null ? BigDecimal.ZERO
                : uuDaiSanPham.tinhTienGiamSanPham(tinhThanhTien(), soLuong);
    }
    public BigDecimal tinhSauGiamSanPham() { return tinhThanhTien().subtract(tinhGiamSanPham()); }

    public BigDecimal tinhTienChietKhau() {
        return tinhGiamSanPham().add(hoaDon == null ? BigDecimal.ZERO : hoaDon.tinhChietKhauCuaDong(this));
    }

    public void setThanhTien() { thanhTien = tinhThanhTien(); }
    public void setTienThue() { tienThue = tinhTienThue(); }
    public void setTienChietKhau() { tienChietKhau = tinhTienChietKhau(); }
    public BigDecimal getThanhTien() { setThanhTien(); return thanhTien; }
    public BigDecimal getTienThue() { setTienThue(); return tienThue; }
    public BigDecimal getTienChietKhau() { setTienChietKhau(); return tienChietKhau; }

    public BigDecimal tinhTienGomVat() {
        return hoaDon == null || hoaDon.isGiaDaGomVat() ? tinhThanhTien()
                : tinhThanhTien().add(tinhTienThue());
    }

    public BigDecimal tinhTienThucTra() { return tinhTienGomVat().subtract(tinhTienChietKhau()); }
    public BigDecimal tinhDonGiaThucTra() {
        return tinhTienThucTra().divide(BigDecimal.valueOf(soLuong), 2, RoundingMode.HALF_UP);
    }
    private int soLe() { return hoaDon == null || hoaDon.isGiaDaGomVat() ? 0 : 2; }
    public HoaDon getHoaDon() { return hoaDon; }
    public SanPham getSanPham() { return sanPham; }
    public int getSoLuong() { return soLuong; }
    public BigDecimal getDonGia() { return donGia; }
    public BigDecimal getPhanTramThue() { return phanTramThue; }
    public List<String> getDsSerial() { return dsSerial; }
    public void ganSerial(List<String> serial) { dsSerial = List.copyOf(serial); }
    void ganVaoHoaDon(HoaDon hd) {
        Objects.requireNonNull(hd, "Thiếu hóa đơn.");
        if (hoaDon != null && hoaDon != hd) throw new IllegalStateException("Chi tiết đã thuộc hóa đơn khác.");
        hoaDon = hd;
    }
}

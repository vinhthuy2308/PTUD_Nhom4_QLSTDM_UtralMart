package Entity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class HoaDon {
    private String maHD;
    private boolean giaDaGomVat = true;
    // Quy tắc thuế chụp lúc lập, dùng đọc dữ liệu cũ chưa VAT.
    private boolean thueSauChietKhau;
    private LocalDateTime ngayLap;
    private String phuongThucTT, trangThai;
    private BigDecimal tongTien = BigDecimal.ZERO;
    private BigDecimal tienKhachTra = BigDecimal.ZERO, tienDatCoc = BigDecimal.ZERO;
    private NhanVien nhanVienLap;
    private KhachHang khachHang;
    private UuDai uuDai;
    private final List<ChiTietHoaDon> dsChiTiet = new ArrayList<>();

    public HoaDon() { }
    public HoaDon(String maHD, LocalDateTime ngayLap, String phuongThucTT, String trangThai,
            BigDecimal tienKhachTra, BigDecimal tienDatCoc, NhanVien nhanVienLap,
            KhachHang khachHang, UuDai uuDai, List<ChiTietHoaDon> dsChiTiet) {
        this.maHD = maHD; this.ngayLap = ngayLap;
        this.phuongThucTT = phuongThucTT; this.trangThai = trangThai;
        this.tienKhachTra = Objects.requireNonNull(tienKhachTra);
        this.tienDatCoc = Objects.requireNonNull(tienDatCoc);
        this.nhanVienLap = nhanVienLap; this.khachHang = khachHang; this.uuDai = uuDai;
        if (dsChiTiet != null) for (ChiTietHoaDon ct : dsChiTiet) themChiTiet(ct);
    }
    public HoaDon(String maHD, LocalDateTime ngayLap, String phuongThucTT, String trangThai,
            BigDecimal tienKhachTra, BigDecimal tienDatCoc, NhanVien nhanVienLap,
            KhachHang khachHang, UuDai uuDai, List<ChiTietHoaDon> dsChiTiet,
            boolean giaDaGomVat, boolean thueSauChietKhau) {
        this(maHD, ngayLap, phuongThucTT, trangThai, tienKhachTra, tienDatCoc,
                nhanVienLap, khachHang, uuDai, dsChiTiet);
        this.giaDaGomVat = giaDaGomVat; this.thueSauChietKhau = thueSauChietKhau;
    }

    public BigDecimal tinhTongTienHang() {
        BigDecimal tong = BigDecimal.ZERO;
        for (ChiTietHoaDon ct : dsChiTiet) tong = tong.add(ct.tinhTienGomVat());
        return tong;
    }
    public BigDecimal tinhThue() {
        BigDecimal tong = BigDecimal.ZERO;
        for (ChiTietHoaDon ct : dsChiTiet) tong = tong.add(ct.tinhTienThue());
        return tong;
    }
    public BigDecimal tinhTienChuaVat() { return tinhTongTienHang().subtract(tinhThue()); }
    public static BigDecimal tinhTienChuaVat(BigDecimal tongGomVat, BigDecimal thue) {
        return tongGomVat.subtract(thue);
    }
    public static BigDecimal tongHangCuaDanhSach(List<ChiTietHoaDon> ds) {
        BigDecimal tong=BigDecimal.ZERO;
        for(ChiTietHoaDon ct:ds) tong=tong.add(ct.tinhTienGomVat());
        return tong;
    }
    public static BigDecimal tongThueCuaDanhSach(List<ChiTietHoaDon> ds) {
        BigDecimal tong=BigDecimal.ZERO;
        for(ChiTietHoaDon ct:ds) tong=tong.add(ct.tinhTienThue());
        return tong;
    }
    public static BigDecimal tongGiamCuaDanhSach(List<ChiTietHoaDon> ds) {
        BigDecimal tong=BigDecimal.ZERO;
        for(ChiTietHoaDon ct:ds) tong=tong.add(ct.tinhTienChietKhau());
        return tong;
    }
    public static BigDecimal tongThanhToanCuaDanhSach(List<ChiTietHoaDon> ds) {
        return tongHangCuaDanhSach(ds).subtract(tongGiamCuaDanhSach(ds));
    }
    public void chonUuDaiHoaDon(UuDai u) {
        if (maHD != null) throw new IllegalStateException("Không đổi ưu đãi của hóa đơn đã lưu.");
        uuDai = u == null ? null : new UuDai(u);
    }
    public BigDecimal tinhGiamSanPham() {
        return dsChiTiet.stream().map(ChiTietHoaDon::tinhGiamSanPham).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal tinhGiamHoaDon() {
        return uuDai == null ? BigDecimal.ZERO.setScale(giaDaGomVat ? 0 : 2)
                : uuDai.tinhTienGiam(tinhCoSoUuDai(), giaDaGomVat ? 0 : 2);
    }
    private BigDecimal coSoGiam(ChiTietHoaDon ct) {
        return giaDaGomVat ? ct.tinhSauGiamSanPham() : thueSauChietKhau ? ct.tinhThanhTien()
                : ct.tinhThanhTien().add(ct.tinhTienThue());
    }
    public BigDecimal tinhCoSoUuDai() {
        BigDecimal tong = BigDecimal.ZERO;
        for (ChiTietHoaDon ct : dsChiTiet) tong = tong.add(coSoGiam(ct));
        return tong;
    }
    public BigDecimal tinhChietKhau() {
        return tinhGiamSanPham().add(tinhGiamHoaDon());
    }
    // Phân bổ lũy kế: chênh lệch làm tròn không làm mất tiền giảm của hóa đơn.
    public BigDecimal tinhChietKhauCuaDong(ChiTietHoaDon dong) {
        if (uuDai == null) return BigDecimal.ZERO;
        BigDecimal tong = tinhCoSoUuDai(), giam = tinhGiamHoaDon();
        BigDecimal truoc = BigDecimal.ZERO;
        int soLe = giaDaGomVat ? 0 : 2;
        for (ChiTietHoaDon ct : dsChiTiet) {
            BigDecimal sau = truoc.add(coSoGiam(ct));
            if (ct == dong) {
                if (tong.signum() == 0) return BigDecimal.ZERO.setScale(soLe);
                return giam.multiply(sau).divide(tong, soLe, RoundingMode.HALF_UP)
                        .subtract(giam.multiply(truoc).divide(tong, soLe, RoundingMode.HALF_UP));
            }
            truoc = sau;
        }
        throw new IllegalStateException("Phải thêm đủ chi tiết vào hóa đơn trước khi phân bổ ưu đãi.");
    }
    public BigDecimal tinhTongTien() { return tinhTongTienHang().subtract(tinhChietKhau()); }
    public void setTongTien() { tongTien = tinhTongTien(); }
    public BigDecimal getTongTien() { setTongTien(); return tongTien; }
    public BigDecimal tinhTienConLaiSauCoc() {
        if (tienDatCoc.signum() < 0 || tienDatCoc.compareTo(getTongTien()) > 0)
            throw new IllegalArgumentException("Tiền đặt cọc không hợp lệ.");
        return getTongTien().subtract(tienDatCoc);
    }
    public BigDecimal tinhTienThua() { return tienKhachTra.subtract(tinhTienConLaiSauCoc()); }
    public int tinhDiemThuong() {
        BigDecimal diem=getTongTien().divideToIntegralValue(BigDecimal.valueOf(100000));
        if(diem.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE))>0)
            throw new IllegalArgumentException("Điểm của hóa đơn vượt giới hạn cho phép.");
        return diem.intValueExact();
    }
    public String getMaHD() { return maHD; }
    public void setMaHD(String maHD) { this.maHD = maHD; }
    public LocalDateTime getNgayLap() { return ngayLap; }
    public String getPhuongThucTT() { return phuongThucTT; }
    public String getTrangThai() { return trangThai; }
    public BigDecimal getTienKhachTra() { return tienKhachTra; }
    public BigDecimal getTienDatCoc() { return tienDatCoc; }
    public NhanVien getNhanVienLap() { return nhanVienLap; }
    public KhachHang getKhachHang() { return khachHang; }
    public UuDai getUuDai() { return uuDai; }
    public boolean isGiaDaGomVat() { return giaDaGomVat; }
    public void setGiaDaGomVat(boolean value) { giaDaGomVat = value; }
    public boolean isThueSauChietKhau() { return thueSauChietKhau; }
    public void setThueSauChietKhau(boolean value) { thueSauChietKhau = value; }
    public List<ChiTietHoaDon> getDsChiTiet() { return Collections.unmodifiableList(dsChiTiet); }
    public void themChiTiet(ChiTietHoaDon ct) {
        Objects.requireNonNull(ct); ct.ganVaoHoaDon(this);
        for (ChiTietHoaDon cu : dsChiTiet)
            if (cu.getSanPham().getMaSP().equals(ct.getSanPham().getMaSP()))
                throw new IllegalArgumentException("Sản phẩm đã có trong hóa đơn.");
        dsChiTiet.add(ct);
    }
    public void ghiNhanThanhToan(String phuongThuc, BigDecimal tienKhachTra) {
        this.phuongThucTT = Objects.requireNonNull(phuongThuc);
        this.tienKhachTra = Objects.requireNonNull(tienKhachTra); trangThai = "Đã thanh toán";
    }
    @Override public String toString() { return maHD == null ? "" : maHD; }
}

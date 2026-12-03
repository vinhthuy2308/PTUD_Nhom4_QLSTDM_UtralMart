package Entity;

import java.time.LocalDateTime;

/** Dữ liệu chỉ dùng để hiển thị một dòng trong danh sách hóa đơn. */
public class HoaDonHienThi {
    private final String maHD;
    private final LocalDateTime ngayLap;
    private final String tenKhachHang;
    private final double tongTruocGiam;
    private final double tienUuDai;
    private final double thanhTien;
    private final String phuongThucTT;
    private final String trangThai;

    public HoaDonHienThi(String maHD, LocalDateTime ngayLap, String tenKhachHang,
            double tongTruocGiam, double tienUuDai, double thanhTien,
            String phuongThucTT, String trangThai) {
        this.maHD = maHD;
        this.ngayLap = ngayLap;
        this.tenKhachHang = tenKhachHang;
        this.tongTruocGiam = tongTruocGiam;
        this.tienUuDai = tienUuDai;
        this.thanhTien = thanhTien;
        this.phuongThucTT = phuongThucTT;
        this.trangThai = trangThai;
    }

    public String getMaHD() { return maHD; }
    public LocalDateTime getNgayLap() { return ngayLap; }
    public String getTenKhachHang() { return tenKhachHang; }
    public double getTongTruocGiam() { return tongTruocGiam; }
    public double getTienUuDai() { return tienUuDai; }
    public double getThanhTien() { return thanhTien; }
    public String getPhuongThucTT() { return phuongThucTT; }
    public String getTrangThai() { return trangThai; }
}

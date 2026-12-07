package DTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Kết quả SELECT danh sách: không phải Entity có thuộc tính dẫn xuất. */
public record HoaDonTraCuu(String maHD, LocalDateTime ngayLap, String maKH,
        String tenKhachHang, BigDecimal tongTien, String trangThai) {
    public String getMaHD() { return maHD; }
    public LocalDateTime getNgayLap() { return ngayLap; }
    public String getMaKH() { return maKH; }
    public String getTenKhachHang() { return tenKhachHang; }
    public BigDecimal getTongTien() { return tongTien; }
    public String getTrangThai() { return trangThai; }
}

package DTO;

import Entity.UuDai;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Kết quả xem trước, không phải bảng hay đối tượng nghiệp vụ mới. */
public record PhuongAnUuDai(Map<String, UuDai> theoSanPham, UuDai theoHoaDon,
        BigDecimal giamSanPham, BigDecimal giamHoaDon, BigDecimal thanhToan) {
    public PhuongAnUuDai { theoSanPham = Collections.unmodifiableMap(new LinkedHashMap<>(theoSanPham)); }
    public BigDecimal tongGiam() { return giamSanPham.add(giamHoaDon); }
    public Map<String, String> maTheoSanPham() {
        Map<String, String> ma = new LinkedHashMap<>();
        theoSanPham.forEach((k, v) -> ma.put(k, v.getMaUD()));
        return Map.copyOf(ma);
    }
    public String maTheoHoaDon() { return theoHoaDon == null ? null : theoHoaDon.getMaUD(); }
}

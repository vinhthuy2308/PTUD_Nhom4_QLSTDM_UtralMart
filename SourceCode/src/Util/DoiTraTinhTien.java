package Util;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class DoiTraTinhTien {
    private DoiTraTinhTien() { }

    /** Phân bổ tiền lũy kế: lần trả cuối nhận đúng phần tiền còn lại. */
    public static BigDecimal tienTraLanNay(BigDecimal tongGoc, int soLuongMua,
            int daTra, BigDecimal tienDaTra, int traLanNay) {
        if (tongGoc == null || tienDaTra == null || tongGoc.signum() < 0
                || tienDaTra.signum() < 0 || soLuongMua <= 0 || daTra < 0
                || traLanNay <= 0 || (long) daTra + traLanNay > soLuongMua) {
            throw new IllegalArgumentException("Số lượng hoặc tiền trả hàng không hợp lệ.");
        }
        BigDecimal tong = tongGoc.setScale(2, RoundingMode.HALF_UP);
        BigDecimal mucLuyKe = tong.multiply(BigDecimal.valueOf((long) daTra + traLanNay))
                .divide(BigDecimal.valueOf(soLuongMua), 2, RoundingMode.HALF_UP);
        BigDecimal lanNay = mucLuyKe.subtract(tienDaTra);
        if (lanNay.signum() < 0 || tienDaTra.compareTo(tong) > 0) {
            throw new IllegalArgumentException("Lịch sử hoàn tiền không khớp hóa đơn. Cần đối chiếu dữ liệu.");
        }
        return lanNay.setScale(2, RoundingMode.HALF_UP);
    }
}

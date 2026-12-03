package Util;
import java.text.Normalizer;
import java.util.Locale;

/** Chỉ chuẩn hóa để so sánh, không thay đổi trạng thái đã lưu trong SQL. */
public final class TrangThaiHoaDon {
    private TrangThaiHoaDon() { }
    public static boolean daThanhToan(String value) {
        if (value == null) return false;
        String s = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('Đ', 'D').replace('đ', 'd')
                .replace('Ð', 'D').replace('ð', 'd')
                .toUpperCase(Locale.ROOT).trim()
                .replaceAll("[\\s\\p{Z}_]+", "_");
        return "DA_THANH_TOAN".equals(s) || "HOAN_THANH".equals(s);
    }
}

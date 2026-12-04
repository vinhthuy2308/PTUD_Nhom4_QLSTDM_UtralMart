package Util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Định dạng số tiền bằng chữ; không tính giá, thuế hoặc ưu đãi. */
public final class TienBangChu {
    private static final String[] SO = {
        "không", "một", "hai", "ba", "bốn", "năm", "sáu", "bảy", "tám", "chín"
    };
    private static final String[] BAC = {"", " nghìn", " triệu", " tỷ", " nghìn tỷ", " triệu tỷ"};

    private TienBangChu() { }

    public static String doc(BigDecimal tien) {
        if (tien == null || tien.signum() < 0)
            throw new IllegalArgumentException("Số tiền phải không âm.");
        BigDecimal chuan = tien.setScale(2, RoundingMode.UNNECESSARY);
        BigInteger dong = chuan.toBigInteger();
        int xu = chuan.remainder(BigDecimal.ONE).movePointRight(2).intValueExact();
        String chu = docNguyen(dong) + " đồng";
        chu += xu == 0 ? " chẵn" : " và " + docNguyen(BigInteger.valueOf(xu)) + " xu";
        return Character.toUpperCase(chu.charAt(0)) + chu.substring(1) + ".";
    }

    private static String docNguyen(BigInteger so) {
        if (so.signum() == 0) return "không";
        if (so.toString().length() > 18)
            throw new IllegalArgumentException("Số tiền vượt giới hạn đọc bằng chữ.");
        List<Integer> nhom = new ArrayList<>();
        BigInteger nghin = BigInteger.valueOf(1000);
        while (so.signum() > 0) {
            BigInteger[] chia = so.divideAndRemainder(nghin);
            nhom.add(chia[1].intValueExact());
            so = chia[0];
        }
        List<String> chu = new ArrayList<>();
        for (int i = nhom.size() - 1; i >= 0; i--) {
            int n = nhom.get(i);
            if (n != 0) chu.add(docNhom(n, i != nhom.size() - 1) + BAC[i]);
        }
        return String.join(" ", chu);
    }

    private static String docNhom(int n, boolean dayDu) {
        int tram = n / 100, chuc = n / 10 % 10, donVi = n % 10;
        List<String> chu = new ArrayList<>();
        if (tram > 0 || dayDu) chu.add(SO[tram] + " trăm");
        if (chuc > 1) chu.add(SO[chuc] + " mươi");
        else if (chuc == 1) chu.add("mười");
        else if (donVi > 0 && (tram > 0 || dayDu)) chu.add("lẻ");
        if (donVi != 0) {
            if (donVi == 1 && chuc > 1) chu.add("mốt");
            else if (donVi == 5 && chuc > 0) chu.add("lăm");
            else chu.add(SO[donVi]);
        }
        return String.join(" ", chu);
    }
}

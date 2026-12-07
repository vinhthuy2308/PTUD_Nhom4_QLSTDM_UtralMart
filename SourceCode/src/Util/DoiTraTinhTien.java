package Util;
import java.math.BigDecimal;
/** Giữ API cũ cho DAO kiểm tra giao dịch; công thức nằm trong Entity. */
public final class DoiTraTinhTien {
    private DoiTraTinhTien() { }
    public static BigDecimal tienTraLanNay(BigDecimal tong, int soMua, int daTra, BigDecimal tienDaTra, int soLanNay) {
        return Entity.ChiTietDoiTra.tinhTienTraLanNay(tong,soMua,daTra,tienDaTra,soLanNay);
    }
}

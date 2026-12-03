package Controller;

import DAO.TaiKhoanDAO;
import Entity.TaiKhoan;
import Util.PhienDangNhap;
import java.sql.SQLException;

public class DangNhapController {
    private final TaiKhoanDAO taiKhoanDAO;
    public DangNhapController() { this(new TaiKhoanDAO()); }
    public DangNhapController(TaiKhoanDAO dao) { taiKhoanDAO=dao; }

    public TaiKhoan dangNhap(String tenDangNhap, String matKhau) throws SQLException {
        if(tenDangNhap==null || tenDangNhap.trim().isEmpty() || matKhau==null || matKhau.isEmpty())
            throw new IllegalArgumentException("Nhập tên đăng nhập và mật khẩu.");
        TaiKhoan tk=taiKhoanDAO.dangNhap(tenDangNhap.trim(),matKhau);
        if(tk==null) throw new IllegalArgumentException("Thông tin đăng nhập không đúng hoặc tài khoản đã bị khóa.");
        PhienDangNhap.dangNhap(tk); return tk;
    }
    public void dangXuat() { PhienDangNhap.dangXuat(); }
    public boolean doiMatKhau(String matKhauCu,String matKhauMoi) throws SQLException {
        TaiKhoan taiKhoan=PhienDangNhap.getTaiKhoan();
        if(taiKhoan==null) throw new IllegalStateException("Bạn chưa đăng nhập.");
        return taiKhoanDAO.doiMatKhau(taiKhoan.getTenDangNhap(),matKhauCu,matKhauMoi);
    }
    public boolean coQuyen(String tenQuyen) {
        TaiKhoan tk=PhienDangNhap.getTaiKhoan();
        if(tk==null) return false;
        if("QUAN_LY".equalsIgnoreCase(tenQuyen)) return tk.getVaiTro()==Entity.VaiTro.QUAN_LY;
        return true;
    }
}



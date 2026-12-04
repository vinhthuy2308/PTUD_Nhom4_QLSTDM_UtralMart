package Controller;

import DAO.TaiKhoanDAO;
import Entity.TaiKhoan;
import Util.PhienDangNhap;
import Util.PasswordUtil;
import java.util.Arrays;
import java.sql.SQLException;

public class DangNhapController {
	private final TaiKhoanDAO taiKhoanDAO;

	public DangNhapController() {
		this(new TaiKhoanDAO());
	}

	public DangNhapController(TaiKhoanDAO dao) {
		taiKhoanDAO = dao;
	}

	public TaiKhoan dangNhap(String tenDangNhap, String matKhau) throws SQLException {
		if (tenDangNhap == null || tenDangNhap.trim().isEmpty() || matKhau == null || matKhau.isEmpty())
			throw new IllegalArgumentException("Nhập tên đăng nhập và mật khẩu.");
		TaiKhoan tk = taiKhoanDAO.dangNhap(tenDangNhap.trim(), matKhau);
		if (tk == null)
			throw new IllegalArgumentException("Thông tin đăng nhập không đúng hoặc tài khoản đã bị khóa.");
		PhienDangNhap.dangNhap(tk);
		return tk;
	}

	public void dangXuat() {
		PhienDangNhap.dangXuat();
	}

	public boolean doiMatKhau(String matKhauCu, String matKhauMoi) throws SQLException {
		TaiKhoan taiKhoan = PhienDangNhap.getTaiKhoan();
		if (taiKhoan == null)
			throw new IllegalStateException("Bạn chưa đăng nhập.");
		return taiKhoanDAO.doiMatKhau(taiKhoan.getTenDangNhap(), matKhauCu, matKhauMoi);
	}

	public boolean quenMatKhau(String username, String maNV, String soDienThoai, String email, char[] matKhauMoi,
			char[] xacNhan) throws SQLException {
		String ten = batBuoc(username, 50, "tên đăng nhập");
		String ma = batBuoc(maNV, 50, "mã nhân viên");
		String sdt = batBuoc(soDienThoai, 20, "số điện thoại đã đăng ký");
		String thu = batBuoc(email, 100, "email đã đăng ký");
		if (!thu.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
			throw new IllegalArgumentException("Email không đúng định dạng.");
		}
		if (matKhauMoi == null || xacNhan == null || !Arrays.equals(matKhauMoi, xacNhan)) {
			throw new IllegalArgumentException("Hai ô mật khẩu mới phải trùng nhau.");
		}
		String moi = new String(matKhauMoi);
		if (moi.length() > 128 || !PasswordUtil.hopLe(moi)) {
			throw new IllegalArgumentException(
					"Mật khẩu mới cần 7–128 ký tự, có chữ hoa, số và ký tự đặc biệt (!@#$%&*+-_).");
		}
		return taiKhoanDAO.datLaiMatKhau(ten, ma, sdt, thu, moi);
	}

	private String batBuoc(String value, int doDaiToiDa, String tenTruong) {
		if (value == null || value.isBlank() || value.trim().length() > doDaiToiDa) {
			throw new IllegalArgumentException("Kiểm tra " + tenTruong + ".");
		}
		return value.trim();
	}

	public boolean coQuyen(String tenQuyen) {
		return PhienDangNhap.coQuyen(tenQuyen);
	}
}

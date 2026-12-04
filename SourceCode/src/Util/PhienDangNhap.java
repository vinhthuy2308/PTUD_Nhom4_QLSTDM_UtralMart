package Util;

import Entity.NhanVien;
import Entity.TaiKhoan;
import Entity.VaiTro;

public final class PhienDangNhap {
	private static TaiKhoan taiKhoan;

	private PhienDangNhap() {
	}

	public static synchronized void dangNhap(TaiKhoan account) {
		taiKhoan = account;
	}

	public static synchronized TaiKhoan getTaiKhoan() {
		return taiKhoan;
	}

	public static synchronized NhanVien getNhanVien() {
		return taiKhoan == null ? null : taiKhoan.getNhanVien();
	}

	public static synchronized boolean coQuyenQuanLy() {
		return taiKhoan != null && taiKhoan.getVaiTro() == VaiTro.QUAN_LY;
	}

	public static synchronized boolean coQuyen(String quyen) {
		if (taiKhoan == null || taiKhoan.getVaiTro() == null || quyen == null)
			return false;
		VaiTro vaiTro = taiKhoan.getVaiTro();
		String q = quyen.trim().toUpperCase(java.util.Locale.ROOT);
		if (vaiTro == VaiTro.QUAN_LY)
			return true;
		// Tạo/sửa/xóa dữ liệu danh mục, nhân viên, ưu đãi và sản phẩm chỉ dành cho quản
		// lý.
		if (q.endsWith("_SUA") || q.endsWith("_XOA") || q.equals("QUAN_LY"))
			return false;
		if (vaiTro == VaiTro.NHAN_VIEN) {
			return q.startsWith("HOA_DON") || q.equals("SAN_PHAM_XEM") || q.equals("KHACH_HANG_TRA_CUU");
		}
		if (vaiTro == VaiTro.CSKH) {
			return q.startsWith("HOA_DON") || q.startsWith("DOI_TRA") || q.startsWith("KHACH_HANG");
		}
		return false;
	}

	public static synchronized void dangXuat() {
		taiKhoan = null;
	}
}

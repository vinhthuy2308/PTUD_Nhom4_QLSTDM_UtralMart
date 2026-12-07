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
		return switch (q) {
		case "HOA_DON_XEM", "KHACH_HANG_TRA_CUU", "KHACH_HANG_THEM" -> vaiTro == VaiTro.NHAN_VIEN || vaiTro == VaiTro.CSKH;
		case "HOA_DON_TAO", "HOA_DON_COC", "SAN_PHAM_XEM" -> vaiTro == VaiTro.NHAN_VIEN;
		case "DOI_TRA", "KHACH_HANG_SUA", "HOA_DON_XEM_LIEN_CA" -> vaiTro == VaiTro.CSKH;
		default -> false;
		};
	}

	public static void yeuCau(String quyen) {
		if (!coQuyen(quyen)) throw new SecurityException("Tài khoản không có quyền thực hiện thao tác này.");
	}

	public static boolean duocMoTrang(String trang) {
		if (coQuyenQuanLy()) return true;
		return switch (trang) {
		case "Trang chủ", "Hóa đơn" -> coQuyen("HOA_DON_XEM");
		case "Khách hàng" -> coQuyen("KHACH_HANG_TRA_CUU");
		case "Đổi Trả" -> coQuyen("DOI_TRA");
		case "Lập hóa đơn", "Tạo hóa đơn" -> coQuyen("HOA_DON_TAO");
		default -> false;
		};
	}

	public static synchronized void dangXuat() {
		taiKhoan = null;
	}
}

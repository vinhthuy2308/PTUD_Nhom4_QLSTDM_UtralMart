package Util;

import Entity.NhanVien;
import Entity.TaiKhoan;
import Entity.VaiTro;

public final class PhienDangNhap {
    private static TaiKhoan taiKhoan;
    private PhienDangNhap() { }
    public static synchronized void dangNhap(TaiKhoan account) { taiKhoan = account; }
    public static synchronized TaiKhoan getTaiKhoan() { return taiKhoan; }
    public static synchronized NhanVien getNhanVien() { return taiKhoan == null ? null : taiKhoan.getNhanVien(); }
    public static synchronized boolean coQuyenQuanLy() { return taiKhoan != null && taiKhoan.getVaiTro() == VaiTro.QUAN_LY; }
    public static synchronized void dangXuat() { taiKhoan = null; }
}


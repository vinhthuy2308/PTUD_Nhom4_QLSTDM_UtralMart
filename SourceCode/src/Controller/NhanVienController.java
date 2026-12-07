package Controller;

import DAO.NhanVienDAO;
import DAO.TaiKhoanDAO;
import DTO.ThongTinTaiKhoanMoi;
import Entity.NhanVien;
import Entity.VaiTro;
import Util.PhienDangNhap;
import java.sql.SQLException;
import java.util.List;

public class NhanVienController {
	private final NhanVienDAO nhanVienDAO;

	public NhanVienController() {
		this(new NhanVienDAO());
	}

	public NhanVienController(NhanVienDAO nvDAO) {
		nhanVienDAO = nvDAO;
	}

	public NhanVienController(NhanVienDAO nvDAO, TaiKhoanDAO ignored) {
		this(nvDAO);
	}

	public String xemTruocMa(java.time.LocalDate ngay) throws SQLException {
		return nhanVienDAO.xemTruocMa(ngay);
	}

	public List<NhanVien> getAll() throws SQLException {
		return nhanVienDAO.getAll();
	}

	public NhanVien timTheoMa(String maNV) throws SQLException {
		return nhanVienDAO.timTheoMa(maNV);
	}

	public boolean kiemTraTrung(String sdt, String email) throws SQLException {
		return nhanVienDAO.kiemTraTrung(sdt, email);
	}

	public boolean kiemTraTrung(String sdt, String email, String maNVBohQua) throws SQLException {
		return nhanVienDAO.kiemTraTrung(sdt, email, maNVBohQua);
	}

	public ThongTinTaiKhoanMoi themNhanVien(NhanVien nv, VaiTro vaiTro) throws SQLException {
		kiemTraQuyenQuanLy();
		if (nv == null)
			throw new IllegalArgumentException("Thiếu thông tin nhân viên.");
		if (vaiTro == null)
			throw new IllegalArgumentException("Chọn vai trò cho nhân viên.");
		if (nv.getSoDienThoai() == null || nv.getSoDienThoai().isEmpty() || nv.getEmail() == null
				|| nv.getEmail().isEmpty())
			throw new IllegalArgumentException("Số điện thoại và email là bắt buộc.");
		if (nhanVienDAO.kiemTraTrung(nv.getSoDienThoai(), nv.getEmail()))
			throw new IllegalArgumentException("Số điện thoại hoặc email đã được sử dụng.");
		return nhanVienDAO.themTuDong(nv, vaiTro);
	}

	public boolean capNhat(NhanVien nv) throws SQLException {
		kiemTraQuyenQuanLy();
		if (nv == null || nv.getMaNV() == null)
			throw new IllegalArgumentException("Thiếu mã nhân viên.");
		if (nv.getSoDienThoai() == null || nv.getSoDienThoai().isEmpty() || nv.getEmail() == null
				|| nv.getEmail().isEmpty())
			throw new IllegalArgumentException("Số điện thoại và email là bắt buộc.");
		if (nhanVienDAO.kiemTraTrung(nv.getSoDienThoai(), nv.getEmail(), nv.getMaNV()))
			throw new IllegalArgumentException("Số điện thoại hoặc email đã thuộc về nhân viên khác.");
		return nhanVienDAO.capNhat(nv);
	}

	private void kiemTraQuyenQuanLy() {
		if (!PhienDangNhap.coQuyenQuanLy())
			throw new SecurityException("Chức năng này cần quyền quản lý.");
	}
}

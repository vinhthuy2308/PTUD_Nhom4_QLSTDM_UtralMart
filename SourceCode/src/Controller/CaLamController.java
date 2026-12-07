package Controller;

import DAO.CaLamDAO;
import DAO.NhanVienDAO;
import DAO.PhanCongCaTrucDAO;
import Entity.CaLam;
import Entity.MauCaLam;
import Entity.NhanVien;
import Entity.PhanCongCaTruc;
import Util.PhienDangNhap;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.List;

public class CaLamController {
	private final CaLamDAO caLamDAO;
	private final PhanCongCaTrucDAO phanCongDAO;
	private final NhanVienDAO nhanVienDAO;

	public CaLamController() {
		this(new CaLamDAO(), new PhanCongCaTrucDAO(), new NhanVienDAO());
	}

	public CaLamController(CaLamDAO caDAO, PhanCongCaTrucDAO pcDAO, NhanVienDAO nvDAO) {
		caLamDAO = caDAO;
		phanCongDAO = pcDAO;
		nhanVienDAO = nvDAO;
	}

	public List<MauCaLam> getMauCa() throws SQLException {
		return caLamDAO.getMauCa();
	}

	public boolean phanCong(String maNV, String maLoaiCa, LocalDate ngay) throws SQLException {
		kiemTraQuyenQuanLy();
		if (maNV == null || maLoaiCa == null || ngay == null)
			throw new IllegalArgumentException("Chọn nhân viên, ca làm và ngày trực.");
		if (ngay.isBefore(LocalDate.now()))
			throw new IllegalArgumentException("Không thể phân công ca cho ngày trong quá khứ.");
		NhanVien nv = nhanVienDAO.timTheoMa(maNV);
		if (nv == null)
			throw new IllegalArgumentException("Không tìm thấy nhân viên.");
		MauCaLam mau = caLamDAO.getMauCa(maLoaiCa);
		if (mau == null)
			throw new IllegalArgumentException("Không tìm thấy loại ca.");
		if (phanCongDAO.kiemTraTrungCa(maNV, java.sql.Date.valueOf(ngay), Time.valueOf(mau.getGioBatDau()),
				Time.valueOf(mau.getGioKetThuc()))) {
			throw new IllegalArgumentException("Nhân viên đã có ca bị trùng thời gian trong ngày này.");
		}
		CaLam ca = caLamDAO.taoHoacLayCaNgay(maLoaiCa, ngay);
		PhanCongCaTruc pc = new PhanCongCaTruc(null, nv, ca, ngay);
		if (!phanCongDAO.them(pc))
			throw new SQLException("Không lưu được phân ca.");
		return true;
	}

	public boolean capNhatPhanCa(String maPhanCong, String maNV, String maLoaiCa, LocalDate ngay) throws SQLException {
		kiemTraQuyenQuanLy();
		if (maPhanCong == null || maNV == null || maLoaiCa == null || ngay == null)
			throw new IllegalArgumentException("Chọn nhân viên, ca làm và ngày trực.");

		if (ngay.isBefore(LocalDate.now()))
			throw new IllegalArgumentException("Không thể phân công ca cho ngày trong quá khứ.");
		NhanVien nv = nhanVienDAO.timTheoMa(maNV);
		if (nv == null || !nv.isDangLam())
			throw new IllegalArgumentException("Nhân viên không tồn tại hoặc đã nghỉ.");
		MauCaLam mau = caLamDAO.getMauCa(maLoaiCa);
		if (mau == null)
			throw new IllegalArgumentException("Không tìm thấy loại ca.");

		if (phanCongDAO.kiemTraTrungCa(maNV, java.sql.Date.valueOf(ngay), Time.valueOf(mau.getGioBatDau()),
				Time.valueOf(mau.getGioKetThuc()), maPhanCong)) {
			throw new IllegalArgumentException("Nhân viên đã có ca bị trùng thời gian trong ngày này.");
		}
		CaLam ca = caLamDAO.taoHoacLayCaNgay(maLoaiCa, ngay);
		PhanCongCaTruc assignment = new PhanCongCaTruc(maPhanCong, nv, ca, ngay);
		if (!phanCongDAO.capNhat(assignment))
			throw new SQLException("Không tìm thấy phân ca để cập nhật.");
		return true;
	}

	public boolean xoaPhanCa(String maPhanCong) throws SQLException {
		kiemTraQuyenQuanLy();
		if (maPhanCong == null || maPhanCong.trim().isEmpty())
			throw new IllegalArgumentException("Thiếu mã phân ca cần xóa.");
		return phanCongDAO.xoa(maPhanCong);
	}

	public List<PhanCongCaTruc> getTheoNgay(LocalDate ngay) throws SQLException {
		return phanCongDAO.getTheoNgay(java.sql.Date.valueOf(ngay));
	}

	public List<PhanCongCaTruc> getTheoNhanVien(String maNV) throws SQLException {
		return phanCongDAO.getTheoNhanVien(maNV);
	}

	private void kiemTraQuyenQuanLy() {
		if (!PhienDangNhap.coQuyenQuanLy())
			throw new SecurityException("Chức năng này cần quyền quản lý.");
	}
}

package Controller;

import DAO.DanhMucSanPhamDAO;
import DAO.NhaCungCapDAO;
import DAO.ThueDAO;
import Entity.DanhMucSanPham;
import Entity.NhaCungCap;
import Entity.Thue;
import Util.PhienDangNhap;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class DanhMucNhaCungCapController {
	private final DanhMucSanPhamDAO danhMucDAO = new DanhMucSanPhamDAO();
	private final NhaCungCapDAO nhaCungCapDAO = new NhaCungCapDAO();
	private final ThueDAO thueDAO = new ThueDAO();

	public List<DanhMucSanPham> layDanhMuc() throws SQLException {
		kiemTraQuyen();
		return danhMucDAO.getAll();
	}

	public List<NhaCungCap> layNhaCungCap() throws SQLException {
		kiemTraQuyen();
		return nhaCungCapDAO.getAll();
	}

	public List<Thue> layMucThue() throws SQLException {
		kiemTraQuyen();
		return thueDAO.getAll();
	}

	public String taoMaDanhMuc() throws SQLException {
		kiemTraQuyen();
		return danhMucDAO.xemTruocMa();
	}

	public String luuDanhMuc(boolean sua, String ma, String ten, String loiNhuan, String moTa, Thue thue)
			throws SQLException {
		kiemTraQuyen();
		BigDecimal tyLe = docTyLeLoiNhuan(loiNhuan);
		if (thue == null || thue.getMaThue() == null || thue.getPhanTram() == null) {
			throw new IllegalArgumentException("Chọn mức thuế của danh mục.");
		}
		DanhMucSanPham danhMuc = new DanhMucSanPham(sua ? kiemTraMa(ma) : null, kiemTraDoDai(ten, "Tên danh mục", 100, true), tyLe,
				kiemTraDoDai(moTa, "Mô tả", 255, false), thue);
		try {
			if (!sua) return danhMucDAO.themTuDong(danhMuc);
			kiemTraKetQua(danhMucDAO.capNhat(danhMuc));
			return danhMuc.getMaDM();
		} catch (SQLException ex) {
			throw doiLoiTrungMa(ex);
		}
	}

	public String taoMaNhaCungCap() throws SQLException {
		kiemTraQuyen();
		return nhaCungCapDAO.taoMaMoi();
	}

	public NhaCungCap luuNhaCungCap(boolean sua, String ma, String ten, String dienThoai, String diaChi, boolean dangHopTac)
			throws SQLException {
		kiemTraQuyen();
		String sdt = kiemTraDoDai(dienThoai, "Số điện thoại", 20, false);
		if (!sdt.isEmpty() && !sdt.matches("\\+?[0-9][0-9 ().-]*")) {
			throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
		}
		NhaCungCap ncc = new NhaCungCap(sua ? kiemTraMa(ma) : null, kiemTraDoDai(ten, "Tên nhà cung cấp", 255, true),
				sdt, kiemTraDoDai(diaChi, "Địa chỉ", 255, false));
		try {
			if (sua) {
				ncc.setDangHopTac(dangHopTac);
				kiemTraKetQua(nhaCungCapDAO.capNhat(ncc));
				return ncc;
			}
			return nhaCungCapDAO.themTuDong(ncc);
		} catch (SQLException ex) {
			throw doiLoiTrungMa(ex);
		}
	}

	public void xoaDanhMuc(String ma) throws SQLException {
		kiemTraQuyen();
		try {
			kiemTraKetQua(danhMucDAO.xoa(ma));
		} catch (SQLException ex) {
			throw doiLoiDangSuDung(ex, "Danh mục");
		}
	}

	public void xoaNhaCungCap(String ma) throws SQLException {
		kiemTraQuyen();
		try {
			kiemTraKetQua(nhaCungCapDAO.xoa(ma));
		} catch (SQLException ex) {
			throw doiLoiDangSuDung(ex, "Nhà cung cấp");
		}
	}

	private static void kiemTraQuyen() {
		if (!PhienDangNhap.coQuyenQuanLy()) {
			throw new IllegalStateException("Chức năng này cần quyền quản lý.");
		}
	}

	private static String kiemTraMa(String ma) {
		String value = kiemTraDoDai(ma, "Mã", 50, true);
		if (!value.matches("[A-Za-z0-9_-]+")) {
			throw new IllegalArgumentException("Mã chỉ dùng chữ không dấu, số, dấu gạch ngang hoặc gạch dưới.");
		}
		return value;
	}

	private static String kiemTraDoDai(String text, String nhan, int toiDa, boolean batBuoc) {
		String value = text == null ? "" : text.trim();
		if (batBuoc && value.isEmpty())
			throw new IllegalArgumentException(nhan + " không được để trống.");
		if (value.length() > toiDa)
			throw new IllegalArgumentException(nhan + " tối đa " + toiDa + " ký tự.");
		return value;
	}

	private static BigDecimal docTyLeLoiNhuan(String text) {
		try {
			BigDecimal value = new BigDecimal(kiemTraDoDai(text, "Tỷ lệ lợi nhuận", 20, true).replace(',', '.'));
			if (value.signum() >= 0 && value.compareTo(new BigDecimal("999.99")) <= 0
					&& value.stripTrailingZeros().scale() <= 2) {
				return value;
			}
		} catch (NumberFormatException ignored) {
			// Thông báo chung cho mọi giá trị sai định dạng hoặc ngoài giới hạn.
		}
		throw new IllegalArgumentException("Tỷ lệ lợi nhuận từ 0 đến 999,99%, tối đa hai chữ số thập phân.");
	}

	private static void kiemTraKetQua(boolean thanhCong) {
		if (!thanhCong)
			throw new IllegalStateException("Bản ghi không còn tồn tại. Hãy tải lại danh sách.");
	}

	private static SQLException doiLoiTrungMa(SQLException ex) {
		return ex.getErrorCode() == 2601 || ex.getErrorCode() == 2627
				? new SQLException("Mã đã tồn tại. Hãy nhập mã khác.", ex)
				: ex;
	}

	private static SQLException doiLoiDangSuDung(SQLException ex, String nhan) {
		return ex.getErrorCode() == 547
				? new SQLException(
						nhan + " đang được sản phẩm sử dụng. Hãy chuyển sản phẩm sang mục khác trước khi xóa.", ex)
				: ex;
	}
}

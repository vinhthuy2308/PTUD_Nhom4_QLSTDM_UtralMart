package Controller;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import Entity.NhaCungCap;
import DAO.NhaCungCapDAO;

import DAO.SanPhamDAO;
import Entity.SanPham;
import Entity.DanhMucSanPham;
import DAO.DanhMucSanPhamDAO;
import DAO.ThueDAO;
import Entity.Thue;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;

public class SanPhamController {
	private final SanPhamDAO dao;
	private final DanhMucSanPhamDAO danhMucDAO;
	private final ThueDAO thueDAO = new ThueDAO();

	public SanPhamController() {
		this(new SanPhamDAO(), new DanhMucSanPhamDAO());
	}

	public SanPhamController(SanPhamDAO d, DanhMucSanPhamDAO dm) {
		dao = d;
		danhMucDAO = dm;
	}

	public String phatSinhMaSP() throws SQLException {
		return dao.phatSinhMaSP();
	}

	public List<SanPham> getAll() throws SQLException {
		return dao.getAll();
	}

	public List<SanPham> timKiem(String q) throws SQLException {
		return q == null || q.trim().isEmpty() ? getAll() : dao.timTheoTen(q.trim());
	}

	public List<String[]> getDanhMuc() throws SQLException {
		return dao.getDanhMuc();
	}

	public List<Thue> getThueApDung() throws SQLException {
		return thueDAO.getThueApDung();
	}

	public boolean ganThueChoDanhMuc(String maDM, String maThue) throws SQLException {
		if (maDM == null || maDM.trim().isEmpty() || maThue == null || maThue.trim().isEmpty())
			throw new IllegalArgumentException("Hãy chọn danh mục và mức thuế.");
		boolean taxExists = false;
		for (Thue t : thueDAO.getThueApDung()) {
			if (maThue.equals(t.getMaThue())) {
				taxExists = true;
				break;
			}
		}
		if (!taxExists)
			throw new IllegalArgumentException("Mã thuế không nằm trong danh sách thuế 8% hoặc 10%.");
		return thueDAO.ganThueChoDanhMuc(maDM, maThue);
	}

	public List<String[]> getNhaCungCap() throws SQLException {
		return dao.getNhaCungCap();
	}

	public BigDecimal tinhGiaBan(BigDecimal giaNhap, String maDM) throws SQLException {
		if (giaNhap == null || giaNhap.signum() < 0)
			throw new IllegalArgumentException("Đơn giá nhập không hợp lệ.");
		return tinhGiaBanTheoDanhMuc(giaNhap, danhMucDAO.timTheoMa(maDM));
	}

	public BigDecimal tinhGiaBanTheoDanhMuc(BigDecimal giaNhap, DanhMucSanPham dm) {
		if (giaNhap == null || giaNhap.signum() < 0)
			throw new IllegalArgumentException("Đơn giá nhập không hợp lệ.");

		if (dm == null || dm.getTyLeLoiNhuan() == null)
			throw new IllegalArgumentException("Danh mục chưa khai báo tỷ lệ lợi nhuận.");

		if (dm.getTyLeLoiNhuan().signum() < 0 || dm.getThue() == null
				|| dm.getThue().getPhanTram() == null || dm.getThue().getPhanTram().signum() < 0
				|| dm.getThue().getPhanTram().compareTo(BigDecimal.valueOf(100)) > 0)
			throw new IllegalArgumentException("Danh mục thiếu hoặc sai cấu hình lợi nhuận/thuế.");
		// tyLeLoiNhuan lưu dạng 20 nghĩa là 20%, không phải 0,20.
		return giaNhap.multiply(BigDecimal.ONE.add(dm.getTyLeLoiNhuan().movePointLeft(2)))
				.multiply(BigDecimal.ONE.add(dm.getThue().getPhanTram().movePointLeft(2)))
				.setScale(0, java.math.RoundingMode.HALF_UP);
	}

	public boolean themSanPham(SanPham s) throws Exception {
		validate(s);

		if (dao.kiemTraTrung(s.getMaSP(), s.getTenSP()))
			throw new IllegalArgumentException("Mã hoặc tên sản phẩm đã tồn tại.");

		s.setGiaBan(tinhGiaBan(s.getDonGiaNhap(), s.getMaDM()));
		return dao.them(s);
	}

	public boolean capNhat(SanPham s) throws Exception {
		validate(s);
		s.setGiaBan(tinhGiaBan(s.getDonGiaNhap(), s.getMaDM()));
		return dao.capNhat(s);
	}

	private void validate(SanPham s) {
		if (s.getMaSP() == null || s.getMaSP().trim().isEmpty() || s.getTenSP() == null
				|| s.getTenSP().trim().isEmpty())
			throw new IllegalArgumentException("Vui lòng nhập mã và tên sản phẩm.");

		if (s.getDonGiaNhap() == null || s.getDonGiaNhap().signum() <= 0)
			throw new IllegalArgumentException("Giá nhập phải lớn hơn 0.");

		if (s.getSoLuongTon() < 0)
			throw new IllegalArgumentException("Tồn kho không được âm.");

		if (s.getMaDM() == null || s.getMaNCC() == null)
			throw new IllegalArgumentException("Vui lòng chọn danh mục và nhà cung cấp.");
	}

	public boolean kiemTraTon(String ma, int sl) throws SQLException {
		return dao.kiemTraTon(ma, sl);
	}

	public boolean giamTonKho(String ma, int sl) throws SQLException {
		return dao.giamTonKho(ma, sl);
	}

	public boolean tangTonKho(String ma, int sl) throws SQLException {
		return dao.tangTonKho(ma, sl);
	}

	public boolean capNhatDuongDanAnh(String maSP, String duongDanAnh) throws SQLException {
		return dao.capNhatDuongDanAnh(maSP, duongDanAnh);
	}

	// GUI gọi khi nhấn Enter hoặc bấm "Tìm / Áp dụng lọc".
	public List<SanPham> timTheoDieuKien(String tuKhoa, String maDM, Boolean trangThai) throws SQLException {

		String tuKhoaTim = tuKhoa == null ? "" : tuKhoa.trim();
		String maDanhMuc = maDM == null || maDM.isBlank() ? null : maDM.trim();

		if (tuKhoaTim.isEmpty() && maDanhMuc == null && trangThai == null) {
			return List.of();
		}

		return dao.timTheoDieuKien(tuKhoaTim, maDanhMuc, trangThai);
	}

	// GUI gọi khi chọn danh mục trong form thêm sản phẩm.
	public String phatSinhMaTheoDanhMuc(String maDM) throws SQLException {
		if (maDM == null || maDM.isBlank()) {
			throw new IllegalArgumentException("Vui lòng chọn danh mục.");
		}

		String maDanhMuc = maDM.trim();
		String tienTo = switch (maDanhMuc) {
		case "DM001" -> "TL";
		case "DM002" -> "MG";
		case "DM003" -> "GD";
		case "DM004" -> "ML";
		case "DM005" -> "DT";
		case "DM006" -> "PK";
		default -> (maDanhMuc.replaceAll("[^A-Za-z0-9]", "").toUpperCase(java.util.Locale.ROOT) + "XX").substring(0, 2);
		};

		return dao.phatSinhMaSPTheoTienTo(tienTo);
	}

	public Entity.DanhMucSanPham layDanhMuc(String ma) throws SQLException {
		return new DanhMucSanPhamDAO().timTheoMa(ma);
	}

	public List<DanhMucSanPham> layDanhSachDanhMuc() throws SQLException {
		return danhMucDAO.getAll();
	}

	public NhaCungCap layNhaCungCap(String ma) throws SQLException {
		return new NhaCungCapDAO().timTheoMa(ma);
	}

	public String luuAnhSanPham(File source, String maSP) throws Exception {
		String extension = source.getName().lastIndexOf('.') >= 0
				? source.getName().substring(source.getName().lastIndexOf('.'))
				: ".png";

		File folder = new File("images", "products");

		if (!folder.exists() && !folder.mkdirs()) {
			throw new IllegalStateException("Không tạo được thư mục ảnh sản phẩm.");
		}

		File destination = new File(folder, maSP + extension);

		Files.copy(source.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);

		return "images/products/" + maSP + extension;
	}

}

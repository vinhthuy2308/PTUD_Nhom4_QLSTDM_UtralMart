package Controller;

import DAO.UuDaiDAO;
import Entity.KhachHang;
import Entity.LoaiUuDai;
import Entity.TrangThaiUuDai;
import Entity.UuDai;
import Util.PhienDangNhap;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class UuDaiController {
	private static final BigDecimal GIOI_HAN_SQL = new BigDecimal("9999999999999999.99");
	private final UuDaiDAO dao;

	public UuDaiController() {
		this(new UuDaiDAO());
	}

	public UuDaiController(UuDaiDAO dao) {
		this.dao = Objects.requireNonNull(dao);
	}

	public List<UuDai> getAll() throws SQLException {
		return dao.getAll();
	}

	public List<UuDai> timKiem(String tuKhoa) throws SQLException {
		return dao.timTheoTen(tuKhoa == null ? "" : tuKhoa.trim());
	}

	public String taoMaMoi() throws SQLException {
		kiemTraQuyenQuanLy();
		return dao.taoMaMoi();
	}

	public UuDai themUuDai(UuDai u) throws SQLException {
		kiemTraQuyenQuanLy();
		kiemTraNoiDung(u);
		if (u.getSoLuotDaDung() != 0) {
			throw new IllegalArgumentException("Ưu đãi mới phải có 0 lượt đã dùng.");
		}
		try {
			return dao.them(u);
		} catch (SQLException ex) {
			if (ex.getErrorCode() == 2601 || ex.getErrorCode() == 2627) {
				throw new IllegalArgumentException("Mã ưu đãi đã tồn tại.", ex);
			}
			throw ex;
		}
	}

	public void capNhat(UuDai u) throws SQLException {
		kiemTraQuyenQuanLy();
		kiemTraThongTin(u);
		if (!dao.capNhat(u)) {
			throw new IllegalArgumentException(
					"Ưu đãi không tồn tại hoặc tổng lượt nhỏ hơn số lượt đã dùng. Hãy tải lại.");
		}
	}

	public void kiemTraThongTin(UuDai u) {
		Objects.requireNonNull(u, "Thiếu ưu đãi.");
		if (u.getMaUD() == null || !u.getMaUD().matches("[A-Za-z0-9_-]{1,50}")) {
			throw new IllegalArgumentException("Mã gồm 1–50 chữ không dấu, số, dấu gạch ngang hoặc gạch dưới.");
		}
		kiemTraNoiDung(u);
	}

	private void kiemTraNoiDung(UuDai u) {
		Objects.requireNonNull(u, "Thiếu ưu đãi.");
		if (u.getTenUD() == null || u.getTenUD().isBlank() || u.getTenUD().trim().length() > 255) {
			throw new IllegalArgumentException("Tên ưu đãi phải có từ 1 đến 255 ký tự.");
		}
		if (u.getLoaiUuDai() == null || u.getTrangThai() == null) {
			throw new IllegalArgumentException("Chọn loại ưu đãi và trạng thái.");
		}
		kiemTraSoTien(u.getGiaTri(), "Giá trị ưu đãi");
		kiemTraSoTien(u.getGiaTriHoaDonToiThieu(), "Giá trị hóa đơn tối thiểu");
		if (u.getGiaTri().signum() == 0 || (u.getLoaiUuDai() == LoaiUuDai.GIAM_PHAN_TRAM
				&& u.getGiaTri().compareTo(BigDecimal.valueOf(100)) > 0)) {
			throw new IllegalArgumentException("Giá trị giảm phải lớn hơn 0, giảm phần trăm không vượt 100%.");
		}
		if (u.getNgayBD() == null || u.getNgayKT() == null || !u.getNgayKT().isAfter(u.getNgayBD())) {
			throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
		}
		if (u.getNgayBD().getNano() != 0 || u.getNgayKT().getNano() != 0) {
			throw new IllegalArgumentException("Thời gian chỉ lưu đến giây, không nhập phần lẻ giây.");
		}
		if (u.getTongSoLuong() < 0 || u.getSoLuotDaDung() < 0 || u.getTongSoLuong() < u.getSoLuotDaDung()) {
			throw new IllegalArgumentException("Tổng lượt phải không âm và không nhỏ hơn lượt đã dùng.");
		}
		if (u.getMoTa() != null && u.getMoTa().length() > 1000) {
			throw new IllegalArgumentException("Mô tả tối đa 1000 ký tự.");
		}
	}

	public String lyDoKhongApDung(UuDai u, BigDecimal tongGomVat, KhachHang khachHang, LocalDateTime luc) {
		kiemTraSoTien(tongGomVat, "Tổng tiền đã gồm VAT");
		Objects.requireNonNull(luc, "Thiếu thời điểm kiểm tra.");
		if (u == null)
			return "Không tìm thấy mã ưu đãi.";
		kiemTraThongTin(u);
		if (u.getTrangThai() == TrangThaiUuDai.TAM_NGUNG)
			return "Ưu đãi đang tạm ngưng.";
		if (luc.isBefore(u.getNgayBD()))
			return "Ưu đãi chưa bắt đầu.";
		if (!luc.isBefore(u.getNgayKT()))
			return "Ưu đãi đã hết hạn.";
		if (u.getSoLuotDaDung() >= u.getTongSoLuong())
			return "Ưu đãi đã hết lượt.";
		if (u.isChiDanhChoThanhVien()
				&& (khachHang == null || khachHang.getMaKH() == null || khachHang.getMaKH().isBlank())) {
			return "Ưu đãi yêu cầu chọn khách hàng đã đăng ký.";
		}
		if (tongGomVat.compareTo(u.getGiaTriHoaDonToiThieu()) < 0)
			return "Tổng tiền đã gồm VAT chưa đạt mức tối thiểu.";
		if (tongGomVat.signum() == 0)
			return "Hóa đơn chưa có tiền hàng để giảm.";
		return null;
	}

	// Dùng khi nhân viên nhập mã: đọc lại từ SQL, không tin dữ liệu cũ của
	// combobox.
	public UuDai chonTheoMa(String ma, BigDecimal tongGomVat, KhachHang khachHang) throws SQLException {
		if (ma == null || ma.isBlank()) {
			throw new IllegalArgumentException("Vui lòng nhập mã ưu đãi.");
		}
		UuDai u = dao.timTheoMa(ma.trim());
		String lyDo = lyDoKhongApDung(u, tongGomVat, khachHang, LocalDateTime.now());
		if (lyDo != null)
			throw new IllegalArgumentException(lyDo);
		return u;
	}

	public BigDecimal tinhTienGiam(UuDai u, BigDecimal tongGomVat, KhachHang khachHang, LocalDateTime luc) {
		kiemTraSoTien(tongGomVat, "Tổng tiền đã gồm VAT");
		if (u == null)
			return BigDecimal.ZERO.setScale(0);
		String lyDo = lyDoKhongApDung(u, tongGomVat, khachHang, luc);
		if (lyDo != null)
			throw new IllegalArgumentException(lyDo);
		BigDecimal giam = u.getGiaTri();
		if (u.getLoaiUuDai() == LoaiUuDai.GIAM_PHAN_TRAM) {
			giam = tongGomVat.multiply(giam).movePointLeft(2);
		}
		return giam.min(tongGomVat).setScale(0, RoundingMode.HALF_UP);
	}

	// Phân bổ theo tổng lũy kế để tổng các dòng luôn đúng số tiền giảm đã tính.
	public List<BigDecimal> phanBoTienGiam(List<BigDecimal> tienGomVatTungDong, BigDecimal tongGiam) {
		Objects.requireNonNull(tienGomVatTungDong, "Thiếu danh sách tiền hàng.");
		kiemTraSoTien(tongGiam, "Tổng giảm");
		BigDecimal tongHang = BigDecimal.ZERO;
		for (BigDecimal tien : tienGomVatTungDong) {
			kiemTraSoTien(tien, "Tiền gồm VAT của dòng");
			tongHang = tongHang.add(tien);
		}
		if (tongGiam.compareTo(tongHang) > 0) {
			throw new IllegalArgumentException("Tiền giảm không được vượt tổng tiền đã gồm VAT.");
		}
		List<BigDecimal> ketQua = new ArrayList<>();
		BigDecimal hangLuyKe = BigDecimal.ZERO;
		BigDecimal giamDaPhanBo = BigDecimal.ZERO;
		for (BigDecimal tien : tienGomVatTungDong) {
			hangLuyKe = hangLuyKe.add(tien);
			BigDecimal giamLuyKe = tongHang.signum() == 0 ? BigDecimal.ZERO.setScale(0)
					: tongGiam.multiply(hangLuyKe).divide(tongHang, 0, RoundingMode.HALF_UP);
			ketQua.add(giamLuyKe.subtract(giamDaPhanBo));
			giamDaPhanBo = giamLuyKe;
		}
		return List.copyOf(ketQua);
	}

	public String trangThaiHienThi(UuDai u, LocalDateTime luc) {
		if (u.getTrangThai() == TrangThaiUuDai.TAM_NGUNG)
			return "Tạm ngưng";
		if (luc.isBefore(u.getNgayBD()))
			return "Chưa bắt đầu";
		if (!luc.isBefore(u.getNgayKT()))
			return "Hết hạn";
		if (soLuotConLai(u) == 0)
			return "Hết lượt";
		return "Đang áp dụng";
	}

	public boolean dangTrongThoiGian(UuDai u, LocalDateTime luc) {
		return !luc.isBefore(u.getNgayBD()) && luc.isBefore(u.getNgayKT());
	}

	public int soLuotConLai(UuDai u) {
		return u.getTongSoLuong() - u.getSoLuotDaDung();
	}

	private void kiemTraSoTien(BigDecimal tien, String ten) {
		if (tien == null || tien.signum() < 0 || tien.compareTo(GIOI_HAN_SQL) > 0
				|| tien.stripTrailingZeros().scale() > 2) {
			throw new IllegalArgumentException(
					ten + " phải không âm, tối đa 2 chữ số thập phân và nằm trong DECIMAL(18,2).");
		}
	}

	private void kiemTraQuyenQuanLy() {
		if (!PhienDangNhap.coQuyenQuanLy()) {
			throw new SecurityException("Chỉ quản lý được thêm hoặc sửa ưu đãi.");
		}
	}
}

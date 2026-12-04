package Controller;

import DAO.ThongKeDAO;
import DTO.SanPhamBanChay;
import DTO.ThongKeTongQuan;
import Util.PhienDangNhap;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.math.BigDecimal;

/** Kiểm tra quyền, tham số ngày và điều phối các truy vấn báo cáo. */
public class ThongKeController {
	private final ThongKeDAO thongKeDAO;

	public ThongKeController() {
		this(new ThongKeDAO());
	}

	public ThongKeController(ThongKeDAO dao) {
		thongKeDAO = dao;
	}

	public static final class DongTrangChu {
		public final String ma, ten, phu;
		public final double giaTri;

		public DongTrangChu(String ma, String ten, double giaTri, String phu) {
			this.ma = ma;
			this.ten = ten;
			this.giaTri = giaTri;
			this.phu = phu;
		}
	}

	public static final class TrangChuDuLieu {
		public double doanhThu;
		public int soDon, soSanPhamBan;
		public final List<DongTrangChu> donHang = new ArrayList<>();
		public final List<DongTrangChu> sanPhamSapHet = new ArrayList<>();
		public final List<DongTrangChu> sanPhamBanChay = new ArrayList<>();
	}

	/**
	 * Dữ liệu giới hạn cho trang chủ, giữ truy vấn ở DAO và điều phối ở Controller.
	 */
	public TrangChuDuLieu layDuLieuTrangChu() throws SQLException {
		LocalDate today = LocalDate.now();
		ThongKeTongQuan totals = thongKeDAO.thongKe(Date.valueOf(today), Date.valueOf(today));
		TrangChuDuLieu data = new TrangChuDuLieu();
		data.doanhThu = totals.getDoanhThu().doubleValue();
		data.soDon = totals.getSoHoaDon();
		data.soSanPhamBan = totals.getTongSanPhamBan();
		for (Object[] r : thongKeDAO.donHangMoiNhat(today, 5))
			data.donHang
					.add(new DongTrangChu((String) r[0], (String) r[1], ((Number) r[2]).doubleValue(), (String) r[3]));
		for (Object[] r : thongKeDAO.sanPhamSapHet(5))
			data.sanPhamSapHet
					.add(new DongTrangChu((String) r[0], (String) r[1], ((Number) r[2]).doubleValue(), (String) r[3]));
		LocalDate first = today.withDayOfMonth(1), last = first.plusMonths(1).minusDays(1);
		for (SanPhamBanChay p : thongKeDAO.topSanPham(Date.valueOf(first), Date.valueOf(last), 5))
			data.sanPhamBanChay.add(new DongTrangChu(p.getMaSP(), p.getTenSP(), p.getSoLuongBan(), ""));
		return data;
	}

	public void kiemTraKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
		if (!PhienDangNhap.coQuyenQuanLy()) {
			throw new SecurityException("Chức năng thống kê cần quyền quản lý.");
		}
		if (tuNgay == null || denNgay == null) {
			throw new IllegalArgumentException("Chọn đầy đủ ngày bắt đầu và ngày kết thúc.");
		}
		if (denNgay.isBefore(tuNgay)) {
			throw new IllegalArgumentException("Ngày kết thúc phải từ ngày bắt đầu trở đi.");
		}
		if (denNgay.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("Ngày kết thúc không được ở tương lai.");
		}
	}

	public ThongKeTongQuan thongKe(LocalDate tuNgay, LocalDate denNgay) throws SQLException {
		kiemTraKhoangNgay(tuNgay, denNgay);
		return thongKeDAO.thongKe(Date.valueOf(tuNgay), Date.valueOf(denNgay));
	}

	public List<SanPhamBanChay> topSanPham(LocalDate tuNgay, LocalDate denNgay) throws SQLException {
		kiemTraKhoangNgay(tuNgay, denNgay);
		return thongKeDAO.topSanPham(Date.valueOf(tuNgay), Date.valueOf(denNgay), 10);
	}

	/** Lấy chuỗi doanh thu theo từng ngày hoặc theo tháng. */
	public Map<Date, BigDecimal> doanhThuTheoKy(LocalDate tuNgay, LocalDate denNgay, boolean theoThang)
			throws SQLException {
		kiemTraKhoangNgay(tuNgay, denNgay);
		return thongKeDAO.doanhThuTheoKy(Date.valueOf(tuNgay), Date.valueOf(denNgay), theoThang);
	}

	/** Lấy doanh thu theo danh mục để vẽ biểu đồ cơ cấu. */
	public Map<String, BigDecimal> doanhThuTheoDanhMuc(LocalDate tuNgay, LocalDate denNgay) throws SQLException {
		kiemTraKhoangNgay(tuNgay, denNgay);
		return thongKeDAO.doanhThuTheoDanhMuc(Date.valueOf(tuNgay), Date.valueOf(denNgay));
	}

	public void xuatCSV(Path file, LocalDate tuNgay, LocalDate denNgay) throws SQLException, IOException {
		ThongKeTongQuan tong = thongKe(tuNgay, denNgay);
		List<SanPhamBanChay> top = topSanPham(tuNgay, denNgay);

		StringBuilder csv = new StringBuilder(
				"\uFEFFThong ke UltraMart\r\n" + "Tu ngay;Den ngay;Doanh thu dong hang;So hoa don;So san pham ban\r\n");
		csv.append(tuNgay).append(';').append(denNgay).append(';').append(tong.getDoanhThu().toPlainString())
				.append(';').append(tong.getSoHoaDon()).append(';').append(tong.getTongSanPhamBan()).append("\r\n\r\n");
		csv.append("Ma san pham;Ten san pham;So luong ban;Doanh thu dong hang\r\n");

		for (SanPhamBanChay sanPham : top) {
			String safeName = sanPham.getTenSP().replace("\"", "\"\"");
			csv.append(sanPham.getMaSP()).append(';').append('"').append(safeName).append('"').append(';')
					.append(sanPham.getSoLuongBan()).append(';').append(sanPham.getDoanhThu().toPlainString())
					.append("\r\n");
		}
		Files.write(file, csv.toString().getBytes(StandardCharsets.UTF_8));
	}
}

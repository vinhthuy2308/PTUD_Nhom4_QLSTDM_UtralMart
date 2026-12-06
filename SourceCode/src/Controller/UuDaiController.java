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
		if (u.getTongSoLuong() < 0 || u.getSoLuotDaDung() < 0 || (!u.isKhongGioiHanLuot() && u.getTongSoLuong() < u.getSoLuotDaDung())) {
			throw new IllegalArgumentException("Tổng lượt phải không âm và không nhỏ hơn lượt đã dùng.");
		}
		kiemTraSoTien(u.getGiamToiDa(), "Giảm tối đa");
        if (u.getSoLuongToiThieu() < 1 || u.getLuotToiDaMoiKhach() < 0)
            throw new IllegalArgumentException("Số lượng tối thiểu từ 1, lượt mỗi khách từ 0.");
        if (u.getPhamVi() == Entity.PhamViUuDai.SAN_PHAM && u.getSanPhamApDung().isEmpty())
            throw new IllegalArgumentException("Chọn ít nhất một sản phẩm áp dụng.");
        if (u.getPhamVi() == Entity.PhamViUuDai.DANH_MUC && u.getDanhMucApDung().isEmpty())
            throw new IllegalArgumentException("Chọn ít nhất một danh mục áp dụng.");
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
		if (!u.isKhongGioiHanLuot() && u.getSoLuotDaDung() >= u.getTongSoLuong())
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
        if (u == null) return BigDecimal.ZERO;
        String lyDo = lyDoKhongApDung(u, tongGomVat, khachHang, luc);
        if (lyDo != null) throw new IllegalArgumentException(lyDo);
        return u.tinhTienGiam(tongGomVat, 0);
    }

	// Phân bổ theo tổng lũy kế để tổng các dòng luôn đúng số tiền giảm đã tính.
	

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
		return u.isKhongGioiHanLuot() ? Integer.MAX_VALUE : u.getTongSoLuong() - u.getSoLuotDaDung();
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

    public DTO.DuLieuUuDai taiChoKhach(KhachHang khach) throws SQLException {
        return new DTO.DuLieuUuDai(dao.getAll(), dao.demLuotCuaKhach(khach == null ? null : khach.getMaKH()));
    }

    public java.util.List<Entity.SanPham> timSanPhamApDung(String q) throws SQLException {
        return dao.timSanPhamApDung(q == null ? "" : q.trim());
    }
    public java.util.List<Entity.DanhMucSanPham> layDanhMuc() throws SQLException {
        return new DAO.DanhMucSanPhamDAO().getAll();
    }
    public void xoa(String ma) throws SQLException {
        kiemTraQuyenQuanLy();
        if (!dao.xoaChuaSuDung(ma))
            throw new IllegalArgumentException("Ưu đãi đã có lịch sử sử dụng. Hãy tạm ngưng thay vì xóa.");
    }

    /** null nghĩa là đủ điều kiện. Khoảng thời gian [bắt đầu, kết thúc). */
    public String lyDo(Entity.UuDai u, Entity.HoaDon hd, DTO.DuLieuUuDai duLieu, LocalDateTime luc) {
        if (u == null) return "Không tìm thấy ưu đãi.";
        if (u.getTrangThai() != TrangThaiUuDai.HOAT_DONG) return "Đang tạm ngưng.";
        if (luc.isBefore(u.getNgayBD())) return "Chưa bắt đầu.";
        if (!luc.isBefore(u.getNgayKT())) return "Đã hết hạn.";
        if (!u.isKhongGioiHanLuot() && u.getSoLuotDaDung() >= u.getTongSoLuong()) return "Đã hết lượt.";
        KhachHang kh = hd.getKhachHang();
        boolean thanhVien = kh != null && kh.getMaKH() != null && !kh.getMaKH().isBlank();
        if ((u.isChiDanhChoThanhVien() || !u.getHangTheApDung().isEmpty() || u.getLuotToiDaMoiKhach() > 0)
                && !thanhVien) return "Cần chọn khách hàng đã đăng ký.";
        if (!u.getHangTheApDung().isEmpty() && !u.getHangTheApDung().contains(kh.getHangThe()))
            return "Hạng thẻ không thuộc chương trình.";
        if (u.getLuotToiDaMoiKhach() > 0 && duLieu.luotCuaKhach().getOrDefault(u.getMaUD(), 0)
                >= u.getLuotToiDaMoiKhach()) return "Khách đã hết lượt sử dụng.";
        BigDecimal coSo = u.getPhamVi() == Entity.PhamViUuDai.HOA_DON ? hd.tinhCoSoUuDai()
                : hd.getDsChiTiet().stream().filter(d -> u.chuaSanPham(d.getSanPham()))
                    .map(Entity.ChiTietHoaDon::tinhThanhTien).reduce(BigDecimal.ZERO, BigDecimal::add);
        long sl = hd.getDsChiTiet().stream().filter(d -> u.chuaSanPham(d.getSanPham()))
                .mapToLong(Entity.ChiTietHoaDon::getSoLuong).sum();
        if (sl < u.getSoLuongToiThieu()) return "Chưa đủ số lượng sản phẩm thuộc phạm vi ưu đãi.";
        if (coSo.signum() <= 0 || coSo.compareTo(u.getGiaTriHoaDonToiThieu()) < 0)
            return "Tiền hàng thuộc phạm vi ưu đãi chưa đạt mức tối thiểu.";
        return null;
    }

    /** Các đầu vào lựa chọn là mã; luôn đối chiếu với dữ liệu do DAO tải. */
    public DTO.PhuongAnUuDai chonThuCong(Entity.HoaDon hd, DTO.DuLieuUuDai data,
            java.util.Map<String, String> maSanPham, String maHoaDon, LocalDateTime luc) {
        java.util.Map<String, UuDai> theoMa = new java.util.HashMap<>();
        data.danhSach().forEach(u -> theoMa.put(u.getMaUD(), u));
        java.util.Map<String, UuDai> daChon = new java.util.LinkedHashMap<>();
        java.util.Set<String> maTrongGio = hd.getDsChiTiet().stream().map(d -> d.getSanPham().getMaSP())
                .collect(java.util.stream.Collectors.toSet());
        if (!maTrongGio.containsAll(maSanPham.keySet())) throw new IllegalArgumentException("Sản phẩm đã rời giỏ.");
        for (Entity.ChiTietHoaDon d : hd.getDsChiTiet()) {
            String ma = maSanPham.get(d.getSanPham().getMaSP());
            UuDai u = ma == null ? null : theoMa.get(ma);
            if (ma != null) {
                String lyDo = lyDo(u, hd, data, luc);
                if (lyDo != null) throw new IllegalArgumentException(ma + ": " + lyDo);
                if (u.getPhamVi() == Entity.PhamViUuDai.HOA_DON || !u.chuaSanPham(d.getSanPham()))
                    throw new IllegalArgumentException("Ưu đãi không áp dụng cho " + d.getSanPham().getMaSP());
                if (u.tinhTienGiamSanPham(d.tinhThanhTien(), d.getSoLuong()).signum() == 0)
                    throw new IllegalArgumentException("Dòng hàng không có tiền để giảm.");
                daChon.put(d.getSanPham().getMaSP(), u);
            }
            d.chonUuDaiSanPham(u);
        }
        UuDai u = maHoaDon == null ? null : theoMa.get(maHoaDon);
        if (maHoaDon != null) {
            String lyDo = lyDo(u, hd, data, luc);
            if (lyDo != null) throw new IllegalArgumentException(maHoaDon + ": " + lyDo);
            if (u.getPhamVi() != Entity.PhamViUuDai.HOA_DON)
                throw new IllegalArgumentException("Chọn chương trình phạm vi toàn hóa đơn.");
            if (!daChon.isEmpty() && (!u.isChoKetHop() || daChon.values().stream().anyMatch(p -> !p.isChoKetHop())))
                throw new IllegalArgumentException("Các chương trình đã chọn không cho phép kết hợp.");
        }
        hd.chonUuDaiHoaDon(u);
        return new DTO.PhuongAnUuDai(daChon, u, hd.tinhGiamSanPham(), hd.tinhGiamHoaDon(), hd.getTongTien());
    }

    public void ganPhuongAn(Entity.HoaDon hd, DTO.PhuongAnUuDai pa) {
        hd.chonUuDaiHoaDon(pa.theoHoaDon());
        for (Entity.ChiTietHoaDon d : hd.getDsChiTiet())
            d.chonUuDaiSanPham(pa.theoSanPham().get(d.getSanPham().getMaSP()));
    }

    public Entity.HoaDon saoChepGio(Entity.HoaDon hd) {
        Entity.HoaDon copy = new Entity.HoaDon(null, hd.getNgayLap(), null, null,
                BigDecimal.ZERO, BigDecimal.ZERO, hd.getNhanVienLap(), hd.getKhachHang(), null, null);
        for (var d : hd.getDsChiTiet()) copy.themChiTiet(new Entity.ChiTietHoaDon(copy,
                d.getSanPham(), d.getSoLuong(), d.getDonGia(), d.getPhanTramThue()));
        return copy;
    }

    /** Duyệt các tổ hợp hợp lệ, không dùng chọn tham lam vì ngưỡng đơn có thể thay đổi. */
    public DTO.PhuongAnUuDai timTotNhat(Entity.HoaDon hd, DTO.DuLieuUuDai data, LocalDateTime luc) {
        hd.chonUuDaiHoaDon(null);
        hd.getDsChiTiet().forEach(d -> d.chonUuDaiSanPham(null));
        var luaChon = new java.util.ArrayList<java.util.List<UuDai>>();
        var hoaDon = new java.util.ArrayList<UuDai>();
        for (UuDai u : data.danhSach()) if (u.getPhamVi() == Entity.PhamViUuDai.HOA_DON) hoaDon.add(u);
        hoaDon.sort(java.util.Comparator.comparing(UuDai::getMaUD));
        for (Entity.ChiTietHoaDon d : hd.getDsChiTiet()) {
            var ds = new java.util.ArrayList<UuDai>(); ds.add(null);
            // Cùng số giảm và cùng quyền kết hợp thì tương đương về tổng thanh toán.
            var thayThe = new java.util.TreeMap<String, UuDai>();
            data.danhSach().stream().sorted(java.util.Comparator.comparing(UuDai::getMaUD)).forEach(u -> {
                if (u.getPhamVi() != Entity.PhamViUuDai.HOA_DON && u.chuaSanPham(d.getSanPham())
                        && lyDo(u, hd, data, luc) == null) {
                    BigDecimal giam = u.tinhTienGiamSanPham(d.tinhThanhTien(), d.getSoLuong());
                    if (giam.signum() > 0) thayThe.putIfAbsent(giam.toPlainString() + u.isChoKetHop(), u);
                }
            });
            ds.addAll(thayThe.values()); luaChon.add(ds);
        }
        DTO.PhuongAnUuDai[] tot = { null };
        long[] soNhanh = { 0 };
        timNhanh(0, hd, data, luc, luaChon, hoaDon, new java.util.LinkedHashMap<>(), tot, soNhanh);
        ganPhuongAn(hd, tot[0]); return tot[0];
    }

    private void timNhanh(int i, Entity.HoaDon hd, DTO.DuLieuUuDai data, LocalDateTime luc,
            java.util.List<java.util.List<UuDai>> luaChon, java.util.List<UuDai> hoaDon,
            java.util.Map<String, String> ma, DTO.PhuongAnUuDai[] tot, long[] soNhanh) {
        if (++soNhanh[0] > 200000)
            throw new IllegalStateException("Có quá nhiều tổ hợp ưu đãi. Chọn thủ công hoặc thu hẹp chương trình; chưa xác định được phương án tốt nhất.");
        if (Thread.currentThread().isInterrupted()) throw new java.util.concurrent.CancellationException();
        if (i < luaChon.size()) {
            String maSP = hd.getDsChiTiet().get(i).getSanPham().getMaSP();
            for (UuDai u : luaChon.get(i)) {
                if (u == null) ma.remove(maSP); else ma.put(maSP, u.getMaUD());
                timNhanh(i + 1, hd, data, luc, luaChon, hoaDon, ma, tot, soNhanh);
            }
            ma.remove(maSP); return;
        }
        DTO.PhuongAnUuDai pa = chonThuCong(hd, data, ma, null, luc);
        if (tot[0] == null || pa.thanhToan().compareTo(tot[0].thanhToan()) < 0) tot[0] = pa;
        for (UuDai u : hoaDon) {
            try {
                pa = chonThuCong(hd, data, ma, u.getMaUD(), luc);
                if (pa.thanhToan().compareTo(tot[0].thanhToan()) < 0) tot[0] = pa;
            } catch (IllegalArgumentException khongDuDieuKien) { /* Bỏ phương án không hợp lệ. */ }
        }
    }

    /** Chạy trên connection của transaction bán hàng, trước cộng điểm/trừ tồn. */
    public void kiemTraTruocLuu(java.sql.Connection con, Entity.HoaDon hd) throws SQLException {
        KhachHang kh = dao.docKhachDeKiemTra(con, hd.getKhachHang() == null ? null : hd.getKhachHang().getMaKH());
        var ma = new java.util.LinkedHashMap<String, String>();
        var daChon = new java.util.TreeMap<String, UuDai>();
        for (var d : hd.getDsChiTiet()) if (d.getUuDaiSanPham() != null) {
            UuDai u = d.getUuDaiSanPham(); ma.put(d.getSanPham().getMaSP(), u.getMaUD()); daChon.put(u.getMaUD(), u);
        }
        if (hd.getUuDai() != null) daChon.put(hd.getUuDai().getMaUD(), hd.getUuDai());
        var moi = new java.util.ArrayList<UuDai>();
        for (var e : daChon.entrySet()) {
            UuDai u = dao.timTheoMaDeLuu(con, e.getKey());
            if (u == null || !dao.cungCauHinh(e.getValue(), u))
                throw new SQLException("Ưu đãi " + e.getKey() + " đã thay đổi. Tải lại ưu đãi trước khi thanh toán.");
            moi.add(u);
        }
        var data = new DTO.DuLieuUuDai(moi, dao.demLuotCuaKhach(con, kh == null ? null : kh.getMaKH()));
        // Dùng khách mới đọc để kiểm tra hạng trước khi cộng điểm của hóa đơn hiện tại.
        Entity.HoaDon kiemTra = new Entity.HoaDon(null, hd.getNgayLap(), null, null,
                BigDecimal.ZERO, BigDecimal.ZERO, hd.getNhanVienLap(), kh, null, null);
        for (var d : hd.getDsChiTiet()) kiemTra.themChiTiet(new Entity.ChiTietHoaDon(kiemTra,
                d.getSanPham(), d.getSoLuong(), d.getDonGia(), d.getPhanTramThue()));
        var pa = chonThuCong(kiemTra, data, ma, hd.getUuDai() == null ? null : hd.getUuDai().getMaUD(), LocalDateTime.now());
        if (pa.thanhToan().compareTo(hd.getTongTien()) != 0)
            throw new SQLException("Tiền ưu đãi đã thay đổi. Kiểm tra lại trước khi thanh toán.");
    }
}

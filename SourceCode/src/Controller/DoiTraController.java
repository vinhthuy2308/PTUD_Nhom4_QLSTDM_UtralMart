package Controller;

import DAO.KhachHangDAO;
import DAO.PhieuDoiTraDAO;

import Entity.ChiTietDoiTra;
import Entity.ChiTietHoaDon;
import Entity.HINHTHUCDOITRA;
import Entity.HoaDon;
import Entity.KhachHang;
import Entity.NhanVien;
import Entity.PhieuDoiTra;
import Entity.SanPham;
import Entity.TaiKhoan;
import Entity.VaiTro;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class DoiTraController {

    private final PhieuDoiTraDAO phieuDAO;
    private final KhachHangDAO khachHangDAO;

    /*
     * Báo cáo chỉ quy định rõ 7 ngày cho lỗi kỹ thuật.
     * Thời hạn khách đổi ý để null nếu nhóm chưa quy định.
     */
    private Integer soNgayDoiY;
    private final java.time.Clock clock;

    public DoiTraController() {
        this(new PhieuDoiTraDAO(), new KhachHangDAO(), java.time.Clock.systemDefaultZone());
    }

    public DoiTraController(PhieuDoiTraDAO phieuDAO, KhachHangDAO khachHangDAO, java.time.Clock clock) {
        this.phieuDAO = Objects.requireNonNull(phieuDAO);
        this.khachHangDAO = Objects.requireNonNull(khachHangDAO);
        this.clock = Objects.requireNonNull(clock);
    }

    public void setSoNgayDoiY(Integer soNgayDoiY) {
        if (soNgayDoiY != null && soNgayDoiY <= 0) {
            throw new IllegalArgumentException(
                    "Thời hạn đổi ý phải lớn hơn 0."
            );
        }

        this.soNgayDoiY = soNgayDoiY;
    }

    // ================= TRA CỨU HÓA ĐƠN =================

    public HoaDon timHoaDon(String maHD) throws SQLException {
        if (maHD == null || maHD.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập mã hóa đơn."
            );
        }

        HoaDon hoaDon = phieuDAO.timHoaDonGoc(
                maHD.trim().toUpperCase(Locale.ROOT)
        );

        kiemTraHoaDon(hoaDon);

        return hoaDon;
    }

    private void kiemTraHoaDon(HoaDon hoaDon) {
        if (hoaDon == null) {
            throw new IllegalArgumentException(
                    "Không tìm thấy hóa đơn."
            );
        }

        if (hoaDon.getMaHD() == null
                || hoaDon.getMaHD().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Hóa đơn không có mã hợp lệ."
            );
        }

        boolean daThanhToan = Util.TrangThaiHoaDon.daThanhToan(hoaDon.getTrangThai());

        if (!daThanhToan) {
            throw new IllegalArgumentException(
                    "Chỉ xử lý hóa đơn đã thanh toán."
            );
        }

        if (hoaDon.getNgayLap() == null
                || hoaDon.getNgayLap()
                        .isAfter(LocalDateTime.now(clock))) {

            throw new IllegalArgumentException(
                    "Ngày lập hóa đơn thiếu hoặc nằm trong tương lai: " + hoaDon.getNgayLap()
                    + ". Thời gian máy: " + LocalDateTime.now(clock)
            );
        }

        if (hoaDon.getDsChiTiet() == null
                || hoaDon.getDsChiTiet().isEmpty()) {

            throw new IllegalArgumentException(
                    "Hóa đơn chưa có chi tiết sản phẩm."
            );
        }

        BigDecimal tongChiTiet = BigDecimal.ZERO;
        Set<String> cacMa = new HashSet<>();

        for (ChiTietHoaDon ct : hoaDon.getDsChiTiet()) {
            if (ct == null
                    || ct.getMaSP() == null
                    || ct.getSoLuong() <= 0) {

                throw new IllegalArgumentException(
                        "Chi tiết hóa đơn không hợp lệ."
                );
            }

            if (!cacMa.add(ct.getMaSP())) {
                throw new IllegalArgumentException(
                        "Hóa đơn có sản phẩm bị lặp."
                );
            }

            tongChiTiet = tongChiTiet.add(
                    tinhTienThucTraCuaDong(ct)
            );
        }

        BigDecimal tongHoaDon = tien(
                hoaDon.getTongTien()
        );

        if (tongHoaDon.subtract(tongChiTiet).abs()
                .compareTo(new BigDecimal("0.01")) > 0) {

            throw new IllegalArgumentException(
                    "Tổng tiền hóa đơn không khớp "
                    + "chi tiết sau thuế và chiết khấu."
            );
        }
    }

    // ================= THÔNG TIN KHÁCH HÀNG =================

    public KhachHang layKhachHang(HoaDon hoaDon)
            throws SQLException {

        if (hoaDon == null
                || hoaDon.getMaKH() == null
                || hoaDon.getMaKH().trim().isEmpty()) {

            return null; // Khách lẻ
        }

        return khachHangDAO.timTheoMa(
                hoaDon.getMaKH()
        );
    }

    // ================= XEM TRƯỚC PHIẾU =================

    /*
     * loiKyThuat = true:
     *     Đổi cùng sản phẩm, cùng số lượng, miễn phí trong 7 ngày.
     *
     * loiKyThuat = false:
     *     Khách đổi ý, phí 10% giá trị hàng trả.
     *
     * Các dòng chọn được lấy từ sản phẩm đã tra cứu,
     * không tạo SanPham chỉ có mỗi mã.
     */
    public PhieuDoiTra xemTruoc(
            HoaDon hoaDon,
            NhanVien nhanVienLap,
            String lyDo,
            boolean loiKyThuat,
            List<ChiTietDoiTra> cacDongChon)
            throws SQLException {

        if (hoaDon == null || hoaDon.getMaHD() == null) {
            throw new IllegalArgumentException(
                    "Tra cứu hóa đơn trước khi lập phiếu."
            );
        }

        // Đọc lại hóa đơn để không dùng giá/số lượng cũ trên GUI.
        HoaDon hoaDonGoc = timHoaDon(
                hoaDon.getMaHD()
        );

        kiemTraNhanVienXuLy(nhanVienLap);
        kiemTraThoiHan(hoaDonGoc, loiKyThuat);

        if (cacDongChon == null || cacDongChon.isEmpty()) {
            throw new IllegalArgumentException(
                    "Chọn ít nhất một sản phẩm khách trả."
            );
        }

        Map<String, ChiTietHoaDon> chiTietGoc =
                new HashMap<>();

        for (ChiTietHoaDon ct : hoaDonGoc.getDsChiTiet()) {
            chiTietGoc.put(ct.getMaSP(), ct);
        }

        Map<String, Integer> soLuongTra = new HashMap<>();
        Map<String, Integer> soLuongNhan = new HashMap<>();
        Set<String> cacKhoaDong = new HashSet<>();

        // Kiểm tra các dòng trước khi tính tiền.
        for (ChiTietDoiTra dong : cacDongChon) {
            if (dong == null
                    || dong.getSanPham() == null
                    || dong.getSanPham().getMaSP() == null
                    || dong.getHinhThuc() == null
                    || dong.getSoLuong() <= 0) {

                throw new IllegalArgumentException(
                        "Chi tiết đổi trả không hợp lệ."
                );
            }

            String maSP = dong.getSanPham().getMaSP();

            String khoaDong =
                    maSP + "|" + dong.getHinhThuc().name();

            if (!cacKhoaDong.add(khoaDong)) {
                throw new IllegalArgumentException(
                        "Sản phẩm " + maSP
                        + " bị lặp trong cùng hình thức."
                );
            }

            if (dong.getHinhThuc()
                    == HINHTHUCDOITRA.TRA_HANG) {

                if (!chiTietGoc.containsKey(maSP)) {
                    throw new IllegalArgumentException(
                            "Sản phẩm " + maSP
                            + " không thuộc hóa đơn."
                    );
                }

                soLuongTra.put(maSP, dong.getSoLuong());

            } else {
                soLuongNhan.put(maSP, dong.getSoLuong());
            }
        }

        if (soLuongTra.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cần có ít nhất một sản phẩm khách trả."
            );
        }

        long tongTra = soLuongTra.values().stream()
                .mapToLong(Integer::longValue)
                .sum();

        long tongNhan = soLuongNhan.values().stream()
                .mapToLong(Integer::longValue)
                .sum();

        if (tongNhan > 0 && tongNhan != tongTra) {
            throw new IllegalArgumentException(
                    "Số lượng hàng thay thế phải bằng "
                    + "số lượng hàng trả."
            );
        }

        if (loiKyThuat && !soLuongTra.equals(soLuongNhan)) {
            throw new IllegalArgumentException(
                    "Lỗi kỹ thuật: phải đổi cùng mã sản phẩm "
                    + "và cùng số lượng."
            );
        }

        Map<String, Integer> daTra = laySoLuongDaTra(
                hoaDonGoc.getMaHD()
        );

        for (Map.Entry<String, Integer> entry
                : soLuongTra.entrySet()) {

            String maSP = entry.getKey();

            int conLai = chiTietGoc.get(maSP).getSoLuong()
                    - daTra.getOrDefault(maSP, 0);

            if (entry.getValue() > conLai) {
                throw new IllegalArgumentException(
                        "Sản phẩm " + maSP
                        + " chỉ còn được trả "
                        + conLai + " sản phẩm."
                );
            }
        }

        Map<String, BigDecimal> tienDaTra = layTienDaTra(hoaDonGoc.getMaHD());
        PhieuDoiTra phieu = new PhieuDoiTra();

        // Chưa gán mã. DAO sẽ cấp mã chính thức khi lưu.
        phieu.setHoaDon(hoaDonGoc);
        phieu.setNhanVienLap(nhanVienLap);
        phieu.setLyDo(lyDo);
        phieu.setLoiKyThuat(loiKyThuat);

        Map<String, BigDecimal> giaTriTra = new HashMap<>();
        for (Map.Entry<String, Integer> e : soLuongTra.entrySet()) {
            ChiTietHoaDon ct = chiTietGoc.get(e.getKey());
            giaTriTra.put(e.getKey(), Util.DoiTraTinhTien.tienTraLanNay(
                    tinhTienThucTraCuaDong(ct), ct.getSoLuong(), daTra.getOrDefault(e.getKey(), 0),
                    tienDaTra.getOrDefault(e.getKey(), BigDecimal.ZERO), e.getValue()));
        }

        for (ChiTietDoiTra dong : cacDongChon) {
            String maSP = dong.getSanPham().getMaSP();
            SanPham sanPham = timSanPham(maSP);
            if (sanPham == null) throw new IllegalArgumentException("Không tìm thấy sản phẩm " + maSP);
            BigDecimal thanhTien;
            BigDecimal donGia;
            if (dong.getHinhThuc() == HINHTHUCDOITRA.TRA_HANG || loiKyThuat) {
                thanhTien = giaTriTra.get(maSP);
                donGia = thanhTien.divide(BigDecimal.valueOf(dong.getSoLuong()), 2, RoundingMode.HALF_UP);
            } else {
                donGia = phieuDAO.layGiaThanhToanSanPham(maSP);
                thanhTien = donGia.multiply(BigDecimal.valueOf(dong.getSoLuong()));
            }
            if (dong.getHinhThuc() == HINHTHUCDOITRA.DOI_HANG
                    && (!sanPham.isTrangThaiSanPham() || sanPham.getSoLuongTon() < dong.getSoLuong()))
                throw new IllegalArgumentException("Không đủ hàng đang bán để đổi " + maSP);
            ChiTietDoiTra ct = new ChiTietDoiTra(dong.getSoLuong(), donGia, sanPham, dong.getHinhThuc());
            ct.setThanhTien(thanhTien);
            phieu.themChiTiet(ct);
        }

        BigDecimal phi = loiKyThuat
                ? BigDecimal.ZERO
                : phieu.tinhTongTienHangTra()
                        .multiply(new BigDecimal("0.10"))
                        .setScale(2, RoundingMode.HALF_UP);

        phieu.setPhiDoiTra(phi);

        return phieu;
    }

    // ================= LƯU PHIẾU =================

    public PhieuDoiTra luuPhieu(
            HoaDon hoaDon,
            NhanVien nhanVienLap,
            NhanVien quanLyDuyet,
            String lyDo,
            boolean loiKyThuat,
            List<ChiTietDoiTra> cacDongChon)
            throws SQLException {

        /*
         * quanLyDuyet phải là quản lý đã được xác thực
         * bởi phần đăng nhập/phê duyệt, không chỉ là
         * một nhân viên được chọn tùy ý trên combobox.
         */
        kiemTraQuanLyDuyet(quanLyDuyet);

        // Kiểm tra và tính lại trước khi lưu.
        PhieuDoiTra phieu = xemTruoc(
                hoaDon,
                nhanVienLap,
                lyDo,
                loiKyThuat,
                cacDongChon
        );

        // DAO kiểm tra lại số lượng và tồn kho trong giao dịch.
        phieu.setQuanLyDuyet(quanLyDuyet);
        return phieuDAO.them(phieu);
    }

    // ================= LỊCH SỬ VÀ TÌM KIẾM =================

    public List<PhieuDoiTra> layDanhSach()
            throws SQLException {

        return phieuDAO.layDanhSach();
    }

    public PhieuDoiTra timTheoMa(String maPhieu)
            throws SQLException {

        if (maPhieu == null || maPhieu.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nhập mã phiếu cần tìm."
            );
        }

        return phieuDAO.timTheoMa(
                maPhieu.trim().toUpperCase(Locale.ROOT)
        );
    }

    public List<PhieuDoiTra> timKiem(
            String tuKhoa,
            LocalDate tuNgay,
            LocalDate denNgay) throws SQLException {

        if (tuNgay != null
                && denNgay != null
                && tuNgay.isAfter(denNgay)) {

            throw new IllegalArgumentException(
                    "Từ ngày phải trước hoặc bằng đến ngày."
            );
        }

        String q = tuKhoa == null
                ? ""
                : tuKhoa.trim().toLowerCase(Locale.ROOT);

        List<PhieuDoiTra> ketQua = new ArrayList<>();

        // Tránh truy vấn lặp khách hàng có cùng mã.
        Map<String, String> soDienThoaiTheoKhach =
                new HashMap<>();

        for (PhieuDoiTra phieu : phieuDAO.layDanhSach()) {
            LocalDate ngay = phieu.getNgayLap().toLocalDate();

            if (tuNgay != null && ngay.isBefore(tuNgay)) {
                continue;
            }

            if (denNgay != null && ngay.isAfter(denNgay)) {
                continue;
            }

            HoaDon hd = phieu.getHoaDon();
            String maKH = hd.getMaKH();
            String sdt = "";

            if (maKH != null && !maKH.trim().isEmpty()) {
                if (!soDienThoaiTheoKhach.containsKey(maKH)) {
                    KhachHang kh =
                            khachHangDAO.timTheoMa(maKH);

                    soDienThoaiTheoKhach.put(
                            maKH,
                            kh == null
                                    || kh.getSoDienThoai() == null
                                    ? ""
                                    : kh.getSoDienThoai()
                    );
                }

                sdt = soDienThoaiTheoKhach.get(maKH);
            }

            String noiDung = (
                    phieu.getMaPhieu()
                    + " " + hd.getMaHD()
                    + " " + sdt
            ).toLowerCase(Locale.ROOT);

            if (noiDung.contains(q)) {
                ketQua.add(phieu);
            }
        }

        return ketQua;
    }

    // ================= HÀM NGHIỆP VỤ HỖ TRỢ =================

    private void kiemTraThoiHan(
            HoaDon hoaDon,
            boolean loiKyThuat) {

        LocalDateTime now = LocalDateTime.now(clock);

        if (loiKyThuat
                && now.isAfter(
                        hoaDon.getNgayLap().plusDays(7))) {

            throw new IllegalArgumentException(
                    "Đổi miễn phí do lỗi kỹ thuật "
                    + "chỉ áp dụng trong 7 ngày đầu."
            );
        }

        if (!loiKyThuat
                && soNgayDoiY != null
                && now.isAfter(
                        hoaDon.getNgayLap()
                                .plusDays(soNgayDoiY))) {

            throw new IllegalArgumentException(
                    "Đã quá thời hạn đổi trả do đổi ý."
            );
        }
    }

    private void kiemTraNhanVienXuLy(NhanVien nhanVien) {
        if (nhanVien == null
                || nhanVien.getMaNV() == null
                || !nhanVien.isDangLam()) {

            throw new IllegalArgumentException(
                    "Nhân viên xử lý không hợp lệ."
            );
        }

        TaiKhoan tk = nhanVien.getTaiKhoan();

        if (tk == null || !tk.isHoatDong()) {
            throw new IllegalArgumentException(
                    "Tài khoản nhân viên không hoạt động."
            );
        }

        /*
         * VaiTro.fromDatabase() của nhóm hiện ánh xạ
         * NHAN_VIEN_CSKH thành THU_NGAN.
         */
        if (tk.getVaiTro() != VaiTro.CSKH
                && tk.getVaiTro() != VaiTro.QUAN_LY) {

            throw new IllegalArgumentException(
                    "Nhân viên không có quyền xử lý đổi trả."
            );
        }
    }

    private void kiemTraQuanLyDuyet(NhanVien quanLy) {
        if (quanLy == null || !quanLy.isDangLam()) {
            throw new IllegalArgumentException(
                    "Cần quản lý xác nhận trước khi lưu."
            );
        }

        TaiKhoan tk = quanLy.getTaiKhoan();

        if (tk == null
                || !tk.isHoatDong()
                || tk.getVaiTro() != VaiTro.QUAN_LY) {

            throw new IllegalArgumentException(
                    "Người xác nhận phải là quản lý "
                    + "có tài khoản đang hoạt động."
            );
        }
    }

    private Map<String, Integer> laySoLuongDaTra(
            String maHD) throws SQLException {

        Map<String, Integer> ketQua = new HashMap<>();

        for (PhieuDoiTra phieu : phieuDAO.layTheoHoaDon(maHD)) {
            if (!maHD.equals(
                    phieu.getHoaDon().getMaHD())) {
                continue;
            }

            boolean coHangTra = false;
            boolean coHangNhan = false;

            for (ChiTietDoiTra dong
                    : phieu.getDanhSachChiTiet()) {

                if (dong.getHinhThuc()
                        == HINHTHUCDOITRA.TRA_HANG) {

                    coHangTra = true;

                    String maSP =
                            dong.getSanPham().getMaSP();

                    ketQua.merge(
                            maSP,
                            dong.getSoLuong(),
                            Math::addExact
                    );

                } else {
                    coHangNhan = true;
                }
            }

            if (coHangNhan && !coHangTra) {
                throw new IllegalArgumentException(
                        "Hóa đơn có phiếu đổi cũ thiếu dòng "
                        + "hàng trả. Cần rà soát dữ liệu."
                );
            }
        }

        return ketQua;
    }

    private BigDecimal tinhTienThucTraCuaDong(
            ChiTietHoaDon ct) {

        BigDecimal thanhTien = tien(ct.getThanhTien());
        BigDecimal thue = tien(ct.getTienThue());
        BigDecimal chietKhau = tien(ct.getTienChietKhau());

        BigDecimal thucTra = thanhTien
                .add(thue)
                .subtract(chietKhau);

        if (thucTra.signum() < 0) {
            throw new IllegalArgumentException(
                    "Chi tiết hóa đơn có tiền thực trả âm."
            );
        }

        return thucTra;
    }

    private BigDecimal tinhDonGiaThucTra(ChiTietHoaDon ct) {
        return tinhTienThucTraCuaDong(ct).divide(BigDecimal.valueOf(ct.getSoLuong()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal tien(double value) {
        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(
                    "Dữ liệu tiền trên hóa đơn không hợp lệ."
            );
        }

        return BigDecimal.valueOf(value);
    }
    
    public SanPham timSanPham(String maSP) throws SQLException {
        if (maSP == null || maSP.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Vui lòng nhập mã sản phẩm."
            );
        }

        return phieuDAO.timSanPham(
                maSP.trim().toUpperCase(Locale.ROOT)
        );
    }

    public Map<String, Integer> laySoLuongDaTraCuaHoaDon(String maHD) throws SQLException {
        return new HashMap<>(laySoLuongDaTra(maHD));
    }

    private Map<String, BigDecimal> layTienDaTra(String maHD) throws SQLException {
        Map<String, BigDecimal> ketQua = new HashMap<>();
        for (PhieuDoiTra p : phieuDAO.layTheoHoaDon(maHD)) {
            for (ChiTietDoiTra ct : p.getDanhSachChiTiet()) {
                if (ct.getHinhThuc() == HINHTHUCDOITRA.TRA_HANG)
                    ketQua.merge(ct.getSanPham().getMaSP(), ct.getThanhTien(), BigDecimal::add);
            }
        }
        return ketQua;
    }

    /** Lưu đúng giá trị người dùng vừa xác nhận; thay đổi giá/lịch sử thì yêu cầu xem lại. */
    public PhieuDoiTra luuPhieuDaXem(HoaDon hd, NhanVien nv, NhanVien quanLy,
            String lyDo, boolean loiKyThuat, List<ChiTietDoiTra> dong, PhieuDoiTra daXem) throws SQLException {
        kiemTraQuanLyDuyet(quanLy);
        PhieuDoiTra moi = xemTruoc(hd, nv, lyDo, loiKyThuat, dong);
        if (daXem == null || moi.isLoiKyThuat() != daXem.isLoiKyThuat() || moi.getPhiDoiTra().compareTo(daXem.getPhiDoiTra()) != 0
                || !chuKyTien(moi).equals(chuKyTien(daXem))) {
            throw new IllegalArgumentException("Dữ liệu đã thay đổi sau khi xem trước. Hãy xem trước và xác nhận lại.");
        }
        moi.setQuanLyDuyet(quanLy);
        return phieuDAO.them(moi);
    }

    private Map<String, String> chuKyTien(PhieuDoiTra p) {
        Map<String, String> kq = new TreeMap<>();
        for (ChiTietDoiTra ct : p.getDanhSachChiTiet())
            kq.put(ct.getSanPham().getMaSP() + "|" + ct.getHinhThuc().name(),
                    ct.getSoLuong() + "|" + ct.getDonGia().toPlainString() + "|" + ct.getThanhTien().toPlainString());
        return kq;
    }



    public List<HoaDon> timHoaDonTheoTuKhoa(String tuKhoa) throws SQLException {
        if(tuKhoa==null || tuKhoa.trim().isEmpty())
            throw new IllegalArgumentException("Nhập mã hóa đơn hoặc SĐT của khách.");
        String q=tuKhoa.trim();
        String phone=q.replaceAll("[\\s().-]", "");
        if(phone.matches("0[0-9]{9}"))q=phone;
        else q=q.toUpperCase(Locale.ROOT);
        return phieuDAO.timHoaDonTheoTuKhoa(q);
    }

    public List<SanPham> timKiemSanPham(String tuKhoa) throws SQLException {
        String q=tuKhoa==null?"":tuKhoa.trim();
        if(q.length()>100)throw new IllegalArgumentException("Từ khóa tìm sản phẩm tối đa 100 ký tự.");
        return phieuDAO.timKiemSanPham(q);
    }

}
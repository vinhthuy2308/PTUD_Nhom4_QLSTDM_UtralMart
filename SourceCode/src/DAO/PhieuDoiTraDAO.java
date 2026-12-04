package DAO;

import ConnectDB.Connect;
import Entity.ChiTietDoiTra;
import Entity.HINHTHUCDOITRA;
import Entity.HoaDon;
import Entity.KhachHang;
import Entity.Thue;
import Entity.DanhMucSanPham;
import Entity.NhanVien;
import Entity.PhieuDoiTra;
import Entity.SanPham;
import Entity.VaiTro;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class PhieuDoiTraDAO {

    // =====================================================
    // THÊM PHIẾU ĐỔI TRẢ
    // =====================================================

    /*
     * Controller kiểm tra nghiệp vụ trước khi gọi:
     * - Thời hạn đổi trả.
     * - Lý do và điều kiện đổi trả.
     * - Giá hàng trả, giá hàng thay thế, phí.
     * - Quyền lập phiếu của nhân viên CSKH hoặc quản lý.
     *
     * DAO lưu phiếu, chi tiết và trừ kho trong cùng giao dịch.
     */
    public PhieuDoiTra them(PhieuDoiTra yeuCau) throws SQLException {
        return them(yeuCau, java.util.Map.of());
    }

    public PhieuDoiTra them(PhieuDoiTra yeuCau, java.util.Map<String, List<String>> serialTheoSanPham)
            throws SQLException {

        if (yeuCau == null
                || yeuCau.getHoaDon() == null
                || yeuCau.getNhanVienLap() == null) {

            throw new IllegalArgumentException(
                    "Thiếu hóa đơn hoặc nhân viên lập phiếu."
            );
        }

        try (Connection con = Connect.moKetNoiMoi()) {
            con.setAutoCommit(false);

            try {
                // Truy vấn hóa đơn mở giao dịch SQL trước khi lấy khóa Transaction.
                kiemTraHoaDon(
                        con,
                        yeuCau.getHoaDon().getMaHD()
                );

                khoaCapMa(con);

                kiemTraChiTiet(con, yeuCau);
                kiemTraSoTienTrongGiaoDich(con, yeuCau);
                kiemTraNguoiLap(con, yeuCau.getNhanVienLap().getMaNV());

                LocalDateTime ngayLap = LocalDateTime.now();

                PhieuDoiTra phieu = new PhieuDoiTra(
                        taoMaPhieu(con, ngayLap),
                        ngayLap,
                        yeuCau.getLyDo(),
                        yeuCau.getHoaDon(),
                        yeuCau.getNhanVienLap()
                );

                phieu.setPhiDoiTra(yeuCau.getPhiDoiTra());
                phieu.setLoiKyThuat(yeuCau.isLoiKyThuat());
                phieu.setTongTienHangTra(yeuCau.getTongTienHangTra());
                phieu.setTongTienHangNhan(yeuCau.getTongTienHangNhan());
                phieu.setTienChenhLech(yeuCau.getTienChenhLech());
                phieu.setTongTienHoan(yeuCau.getTongTienHoan());
                phieu.setTienKhachTraThem(yeuCau.getTienKhachTraThem());

                for (ChiTietDoiTra ct
                        : yeuCau.getDanhSachChiTiet()) {

                    phieu.themChiTiet(new ChiTietDoiTra(ct));
                }

                if (phieu.getPhiDoiTra().compareTo(
                        phieu.getTongTienHangTra()) > 0) {

                    throw new IllegalArgumentException(
                            "Phí đổi trả vượt giá trị hàng trả."
                    );
                }

                luuPhieu(con, phieu);
                luuChiTiet(con, phieu, serialTheoSanPham);
                truKhoHangThayThe(con, phieu);

                con.commit();
                return phieu;

            } catch (SQLException | RuntimeException ex) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }

                throw ex;
            }
        }
    }

    // =====================================================
    // CẤP MÃ PHIẾU: PDT + ddMMyyyy + 4 SỐ THỨ TỰ
    // =====================================================

    private void khoaCapMa(Connection con)
            throws SQLException {

        String sql = "{? = call sys.sp_getapplock(?, ?, ?, ?)}";

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setQueryTimeout(15);

            cs.registerOutParameter(1, Types.INTEGER);
            cs.setString(2, "UltraMart_PhieuDoiTra_CapMa");
            cs.setString(3, "Exclusive");
            cs.setString(4, "Transaction");
            cs.setInt(5, 10000);

            cs.execute();

            int ketQua = cs.getInt(1);
            if (ketQua < 0) {
                String lyDo;
                switch (ketQua) {
                    case -1:
                        lyDo = "Một giao dịch khác đang cấp mã phiếu. Chờ giao dịch đó kết thúc rồi thử lại.";
                        break;
                    case -2:
                        lyDo = "Yêu cầu lấy khóa cấp mã đã bị hủy. Hãy thử lại.";
                        break;
                    case -3:
                        lyDo = "SQL Server phát hiện xung đột khóa. Giao dịch sẽ được hủy; hãy thử lại.";
                        break;
                    default:
                        lyDo = "Không khởi tạo được khóa cấp mã trong giao dịch. Kiểm tra kết nối và quyền SQL.";
                        break;
                }
                throw new SQLException(lyDo + " (mã khóa: " + ketQua + ")");
            }
        }
    }

    private String taoMaPhieu(
            Connection con,
            LocalDateTime ngayLap) throws SQLException {

        String tienTo = "PDT" + ngayLap.format(
                DateTimeFormatter.ofPattern("ddMMyyyy")
        );

        String sql =
                "SELECT COALESCE("
                + "MAX(TRY_CONVERT(INT, RIGHT(maPhieu, 4))), 0) "
                + "FROM PhieuDoiTra "
                + "WHERE LEN(maPhieu) = 15 "
                + "AND maPhieu LIKE ?";

        int soThuTu;

        try (PreparedStatement ps = chuanBi(con, sql)) {
            ps.setString(
                    1,
                    tienTo + "[0-9][0-9][0-9][0-9]"
            );

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                soThuTu = rs.getInt(1) + 1;
            }
        }

        if (soThuTu > 9999) {
            throw new IllegalArgumentException(
                    "Đã hết số thứ tự phiếu trong ngày."
            );
        }

        return tienTo + String.format(
                Locale.ROOT, "%04d", soThuTu
        );
    }

    // =====================================================
    // KIỂM TRA TRƯỚC KHI LƯU
    // =====================================================

    private void kiemTraHoaDon(
            Connection con,
            String maHD) throws SQLException {

        String sql =
                "SELECT trangThai "
                + "FROM HoaDon WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE maHD = ?";

        try (PreparedStatement ps = chuanBi(con, sql)) {
            ps.setString(1, maHD);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy hóa đơn gốc."
                    );
                }

                String trangThai = rs.getString("trangThai");

                boolean daThanhToan = Util.TrangThaiHoaDon.daThanhToan(trangThai);

                if (!daThanhToan) {
                    throw new IllegalArgumentException(
                            "Hóa đơn chưa thanh toán không được đổi trả."
                    );
                }
            }
        }
    }

    private void kiemTraChiTiet(
            Connection con,
            PhieuDoiTra phieu) throws SQLException {

        Set<String> cacDong = new HashSet<>();

        long tongTra = 0;
        long tongNhan = 0;

        for (ChiTietDoiTra ct : phieu.getDanhSachChiTiet()) {
            if (ct == null
                    || ct.getSanPham() == null
                    || ct.getSanPham().getMaSP() == null
                    || ct.getSanPham().getMaSP().trim().isEmpty()
                    || ct.getHinhThuc() == null
                    || ct.getSoLuong() <= 0
                    || ct.getDonGia() == null
                    || ct.getDonGia().signum() < 0
                    || ct.getThanhTien() == null
                    || ct.getThanhTien().signum() < 0) {

                throw new IllegalArgumentException(
                        "Chi tiết đổi trả không hợp lệ."
                );
            }

            String maSP = ct.getSanPham().getMaSP();
            String khoa = maSP + "|" + ct.getHinhThuc().name();

            if (!cacDong.add(khoa)) {
                throw new IllegalArgumentException(
                        "Sản phẩm " + maSP
                        + " bị lặp trong cùng hình thức."
                );
            }

            if (ct.getHinhThuc()
                    == HINHTHUCDOITRA.TRA_HANG) {

                int conLai = laySoLuongConDuocTra(
                        con,
                        phieu.getHoaDon().getMaHD(),
                        maSP
                );

                if (ct.getSoLuong() > conLai) {
                    throw new IllegalArgumentException(
                            "Sản phẩm " + maSP
                            + " chỉ còn được trả "
                            + conLai + " sản phẩm."
                    );
                }

                tongTra += ct.getSoLuong();

            } else {
                tongNhan += ct.getSoLuong();
            }
        }

        if (tongTra == 0) {
            throw new IllegalArgumentException(
                    "Chọn ít nhất một sản phẩm khách trả."
            );
        }

        if (tongNhan > 0 && tongNhan != tongTra) {
            throw new IllegalArgumentException(
                    "Số lượng hàng thay thế phải bằng "
                    + "số lượng hàng trả."
            );
        }
    }

    private int laySoLuongConDuocTra(
            Connection con,
            String maHD,
            String maSP) throws SQLException {

        String sql =
                "SELECT ct.soLuong - COALESCE(("
                + " SELECT SUM(dt.soLuong)"
                + " FROM ChiTietDoiTra dt"
                + " JOIN PhieuDoiTra p"
                + " ON p.maPhieu = dt.maPhieu"
                + " WHERE p.maHD = ct.maHD"
                + " AND dt.maSP = ct.maSP"
                + " AND dt.hinhThuc = 'TRA_HANG'"
                + "), 0) AS conLai "
                + "FROM ChiTietHoaDon ct "
                + "WHERE ct.maHD = ? AND ct.maSP = ?";

        try (PreparedStatement ps = chuanBi(con, sql)) {
            ps.setString(1, maHD);
            ps.setString(2, maSP);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "Sản phẩm " + maSP
                            + " không thuộc hóa đơn."
                    );
                }

                return rs.getInt("conLai");
            }
        }
    }

    // =====================================================
    // LƯU PHIẾU VÀ CHI TIẾT
    // =====================================================

    private void luuPhieu(
            Connection con,
            PhieuDoiTra phieu) throws SQLException {

        String sql =
                "INSERT INTO PhieuDoiTra "
                + "(maPhieu, ngayLap, lyDo, tongTienHoan, "
                + "maHD, maNV, phiDoiTra, loiKyThuat) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = chuanBi(con, sql)) {
            ps.setString(1, phieu.getMaPhieu());
            ps.setTimestamp(
                    2, Timestamp.valueOf(phieu.getNgayLap())
            );
            ps.setNString(3, phieu.getLyDo());
            ps.setBigDecimal(4, phieu.getTongTienHoan());
            ps.setString(5, phieu.getHoaDon().getMaHD());
            ps.setString(6, phieu.getNhanVienLap().getMaNV());
            ps.setBigDecimal(7, phieu.getPhiDoiTra());
            ps.setBoolean(8, phieu.isLoiKyThuat());

            ps.executeUpdate();
        }
    }

    private void luuChiTiet(Connection con, PhieuDoiTra phieu,
            java.util.Map<String, List<String>> serialTheoSanPham) throws SQLException {
        String sql =
                "INSERT INTO ChiTietDoiTra "
                + "(maPhieu, maSP, soLuong, donGia, "
                + "thanhTien, hinhThuc) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = chuanBi(con, sql)) {
            for (ChiTietDoiTra ct
                    : phieu.getDanhSachChiTiet()) {

                ps.setString(1, phieu.getMaPhieu());
                ps.setString(2, ct.getSanPham().getMaSP());
                ps.setInt(3, ct.getSoLuong());
                ps.setBigDecimal(4, ct.getDonGia());
                ps.setBigDecimal(5, ct.getThanhTien());
                ps.setString(6, ct.getHinhThuc().name());

                ps.addBatch();
            }

            ps.executeBatch();
        }
        if (serialTheoSanPham.isEmpty()) return;
        String updateSerial = "UPDATE ChiTietHoaDonSerial SET maPhieu=? WHERE soSerial=? AND maHD=? AND maSP=? AND maPhieu IS NULL";
        try (PreparedStatement ps = chuanBi(con, updateSerial)) {
            for (ChiTietDoiTra ct : phieu.getDanhSachChiTiet()) {
                if (ct.getHinhThuc() != HINHTHUCDOITRA.TRA_HANG) continue;
                for (String serial : serialTheoSanPham.getOrDefault(ct.getSanPham().getMaSP(), List.of())) {
                    ps.setString(1, phieu.getMaPhieu());
                    ps.setNString(2, serial);
                    ps.setString(3, phieu.getHoaDon().getMaHD());
                    ps.setString(4, ct.getSanPham().getMaSP());
                    if (ps.executeUpdate() != 1) throw new SQLException("Serial " + serial + " không thuộc hóa đơn này hoặc đã được trả.");
                }
            }
        }
    }

    private void truKhoHangThayThe(
            Connection con,
            PhieuDoiTra phieu) throws SQLException {

        String sql =
                "UPDATE SanPham "
                + "SET soLuongTon = soLuongTon - ? "
                + "WHERE maSP = ? "
                + "AND soLuongTon >= ? "
                + "AND trangThaiSanPham = 1";

        List<ChiTietDoiTra> cacDong =
                new ArrayList<>(phieu.getDanhSachChiTiet());

        cacDong.sort(Comparator.comparing(
                ct -> ct.getSanPham().getMaSP()
        ));

        try (PreparedStatement ps = chuanBi(con, sql)) {
            for (ChiTietDoiTra ct : cacDong) {
                if (ct.getHinhThuc()
                        != HINHTHUCDOITRA.DOI_HANG) {
                    continue;
                }

                ps.setInt(1, ct.getSoLuong());
                ps.setString(2, ct.getSanPham().getMaSP());
                ps.setInt(3, ct.getSoLuong());

                if (ps.executeUpdate() != 1) {
                    throw new IllegalArgumentException(
                            "Không đủ hàng đang bán để đổi sản phẩm "
                            + ct.getSanPham().getMaSP() + "."
                    );
                }
            }
        }

        // Hàng trả cần kiểm định trước khi nhập lại kho bán.
    }

    // =====================================================
    // TRA CỨU PHIẾU
    // =====================================================

    public PhieuDoiTra timTheoMa(String maPhieu)
            throws SQLException {

        try (Connection con = Connect.moKetNoiMoi()) {
            return docPhieu(con, maPhieu);
        }
    }

    public List<PhieuDoiTra> layDanhSach()
            throws SQLException {

        List<PhieuDoiTra> danhSach = new ArrayList<>();
        List<String> cacMa = new ArrayList<>();

        String sql =
                "SELECT maPhieu FROM PhieuDoiTra "
                + "ORDER BY ngayLap DESC, maPhieu DESC";

        try (Connection con = Connect.moKetNoiMoi()) {
            try (PreparedStatement ps = chuanBi(con, sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    cacMa.add(rs.getString("maPhieu"));
                }
            }

            // Đóng ResultSet trước khi chạy câu truy vấn tiếp.
            for (String ma : cacMa) {
                PhieuDoiTra phieu = docPhieu(con, ma);

                if (phieu != null) {
                    danhSach.add(phieu);
                }
            }
        }

        return danhSach;
    }

    private PhieuDoiTra docPhieu(
            Connection con,
            String maPhieu) throws SQLException {

        String sql =
                "SELECT p.maPhieu, p.ngayLap, p.lyDo, "
                + "p.phiDoiTra, p.maHD, p.maNV, p.loiKyThuat, "
                + "h.maKH, h.ngayLap AS ngayLapHD, "
                + "h.trangThai AS trangThaiHD, "
                + "n.hoTen AS tenNhanVien, "
                + "n.trangThai AS nhanVienDangLam "
                + "FROM PhieuDoiTra p "
                + "JOIN HoaDon h ON h.maHD = p.maHD "
                + "JOIN NhanVien n ON n.maNV = p.maNV "
                + "WHERE p.maPhieu = ?";

        PhieuDoiTra phieu;

        try (PreparedStatement ps = chuanBi(con, sql)) {
            ps.setString(1, maPhieu);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                HoaDon hd = new HoaDon(rs.getString("maHD"), ngayGio(rs, "ngayLapHD"),
                        null, rs.getString("trangThaiHD"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                        null, khachTheoMa(rs.getString("maKH")), null, null);

                NhanVien nv = new NhanVien();
                nv.setMaNV(rs.getString("maNV"));
                nv.setHoTen(rs.getString("tenNhanVien"));
                nv.setDangLam(rs.getBoolean("nhanVienDangLam"));

                Timestamp ngayPhieu = rs.getTimestamp("ngayLap");

                if (ngayPhieu == null) {
                    throw new SQLException(
                            "Phiếu " + maPhieu + " thiếu ngày lập."
                    );
                }

                phieu = new PhieuDoiTra(
                        rs.getString("maPhieu"),
                        ngayPhieu.toLocalDateTime(),
                        rs.getString("lyDo"),
                        hd,
                        nv
                );

                phieu.setLoiKyThuat(rs.getBoolean("loiKyThuat"));
                BigDecimal phi = rs.getBigDecimal("phiDoiTra");

                phieu.setPhiDoiTra(
                        phi == null ? BigDecimal.ZERO : phi
                );
            }
        }

        docChiTiet(con, phieu);
        return phieu;
    }

    public List<String> laySerialsTheoHoaDon(String maHD, String maSP) throws SQLException {
        List<String> out = new ArrayList<>();
        String sql = "SELECT soSerial FROM ChiTietHoaDonSerial WHERE maHD=? AND maSP=? AND maPhieu IS NULL ORDER BY soSerial";
        try (Connection con = Connect.moKetNoiMoi(); PreparedStatement ps = chuanBi(con, sql)) {
            ps.setString(1, maHD); ps.setString(2, maSP);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) out.add(rs.getString(1)); }
        }
        return out;
    }

    private void docChiTiet(
            Connection con,
            PhieuDoiTra phieu) throws SQLException {

        String sql =
                "SELECT d.maSP, d.soLuong, d.donGia, "
                + "d.hinhThuc, d.thanhTien, s.tenSP "
                + "FROM ChiTietDoiTra d "
                + "JOIN SanPham s ON s.maSP = d.maSP "
                + "WHERE d.maPhieu = ? "
                + "ORDER BY d.hinhThuc, d.maSP";

        try (PreparedStatement ps = chuanBi(con, sql)) {
            ps.setString(1, phieu.getMaPhieu());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SanPham sp = new SanPham();
                    sp.setMaSP(rs.getString("maSP"));
                    sp.setTenSP(rs.getString("tenSP"));

                    ChiTietDoiTra ct = new ChiTietDoiTra(
                            rs.getInt("soLuong"),
                            rs.getBigDecimal("donGia"),
                            sp,
                            HINHTHUCDOITRA.valueOf(
                                    rs.getString("hinhThuc")
                            )
                    );

                    BigDecimal thanhTien = rs.getBigDecimal("thanhTien");
                    if (thanhTien != null) ct.setThanhTien(thanhTien);
                    phieu.themChiTiet(ct);
                }
            }
        }
    }

    // =====================================================
    // TRA HÓA ĐƠN GỐC VÀ CHI TIẾT HÓA ĐƠN
    // =====================================================

    public HoaDon timHoaDonGoc(String maHD)
            throws SQLException {

        if (maHD == null || maHD.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Bạn chưa nhập mã hóa đơn."
            );
        }

        String sqlHD =
                "SELECT * FROM HoaDon WHERE maHD = ?";


        try (Connection con = Connect.moKetNoiMoi()) {
            HoaDon hd;

            try (PreparedStatement ps = chuanBi(con, sqlHD)) {
                ps.setString(1, maHD.trim());

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }

                    hd = new HoaDon(rs.getString("maHD"), ngayGio(rs, "ngayLap"),
                            rs.getString("phuongThucTT"), rs.getString("trangThai"),
                            docTien(rs, "tongTien"), docTien(rs, "tienKhachTra"), docTien(rs, "tienDatCoc"),
                            null, khachTheoMa(rs.getString("maKH")), null, null);
                }
            }

            new ChiTietHoaDonDAO().docChiTiet(con, hd);
            return hd;
        }
    }

    // =====================================================
    // TÌM SẢN PHẨM THAY THẾ
    // =====================================================

    public SanPham timSanPham(String maSP)
            throws SQLException {

        if (maSP == null || maSP.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Bạn chưa nhập mã sản phẩm."
            );
        }

        String sql =
                "SELECT maSP, tenSP, giaBan, soLuongTon, "
                + "trangThaiSanPham "
                + "FROM SanPham WHERE maSP = ?";

        try (Connection con = Connect.moKetNoiMoi();
             PreparedStatement ps = chuanBi(con, sql)) {

            ps.setString(1, maSP.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                SanPham sp = new SanPham();
                sp.setMaSP(rs.getString("maSP"));
                sp.setTenSP(rs.getString("tenSP"));
                sp.setGiaBan(rs.getBigDecimal("giaBan"));
                sp.setSoLuongTon(rs.getInt("soLuongTon"));
                sp.setTrangThaiSanPham(
                        rs.getBoolean("trangThaiSanPham")
                );

                return sp;
            }
        }
    }

    // =====================================================
    // GIÁ THANH TOÁN HÀNG THAY THẾ, GỒM THUẾ
    // =====================================================

    /*
     * Theo cách tính của bộ code hiện tại:
     * giaBan là giá chưa thuế.
     */
    public BigDecimal layGiaThanhToanSanPham(String maSP)
            throws SQLException {

        if (maSP == null || maSP.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Bạn chưa nhập mã sản phẩm."
            );
        }

        String sql =
                "SELECT s.giaBan, "
                + "t.phanTram AS phanTramThue "
                + "FROM SanPham s "
                + "LEFT JOIN DanhMucSanPham dm "
                + "ON dm.maDM = s.maDM "
                + "LEFT JOIN Thue t ON t.maThue = dm.maThue "
                + "WHERE s.maSP = ? "
                + "AND s.trangThaiSanPham = 1";

        try (Connection con = Connect.moKetNoiMoi();
             PreparedStatement ps = chuanBi(con, sql)) {

            ps.setString(1, maSP.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException(
                            "Không tìm thấy sản phẩm đang kinh doanh: "
                            + maSP
                    );
                }

                BigDecimal giaBan = rs.getBigDecimal("giaBan");
                BigDecimal thue =
                        rs.getBigDecimal("phanTramThue");

                if (giaBan == null
                        || giaBan.signum() < 0
                        || thue == null
                        || thue.signum() < 0) {

                    throw new IllegalArgumentException(
                            "Giá hoặc thuế sản phẩm không hợp lệ."
                    );
                }

                BigDecimal heSoThue = BigDecimal.ONE.add(
                        thue.movePointLeft(2)
                );

                return giaBan.multiply(heSoThue)
                        .setScale(2, RoundingMode.HALF_UP);
            }
        }
    }

    // =====================================================
    // HỖ TRỢ JDBC
    // =====================================================

    private PreparedStatement chuanBi(
            Connection con,
            String sql) throws SQLException {

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setQueryTimeout(15);
        return ps;
    }

    public List<PhieuDoiTra> layTheoHoaDon(String maHD) throws SQLException {
        List<String> cacMa = new ArrayList<>();
        List<PhieuDoiTra> ketQua = new ArrayList<>();
        try (Connection con = Connect.moKetNoiMoi()) {
            try (PreparedStatement ps = chuanBi(con,
                    "SELECT maPhieu FROM PhieuDoiTra WHERE maHD = ? ORDER BY ngayLap, maPhieu")) {
                ps.setString(1, maHD);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) cacMa.add(rs.getString(1));
                }
            }
            for (String ma : cacMa) ketQua.add(docPhieu(con, ma));
        }
        return ketQua;
    }

    // Khóa hóa đơn đã được giữ từ kiemTraHoaDon(). Nếu lịch sử thay đổi
    // sau bước xem trước, từ chối lưu để người dùng xem và xác nhận lại.
    private void kiemTraSoTienTrongGiaoDich(Connection con, PhieuDoiTra p) throws SQLException {
        String sql = "SELECT ct.soLuong, ct.thanhTien, ct.tienThue, ct.tienChietKhau, h.giaDaGomVat, "
                + "COALESCE((SELECT SUM(d.soLuong) FROM ChiTietDoiTra d "
                + "JOIN PhieuDoiTra ph ON ph.maPhieu=d.maPhieu "
                + "WHERE ph.maHD=ct.maHD AND d.maSP=ct.maSP AND d.hinhThuc='TRA_HANG'),0) AS daTra, "
                + "COALESCE((SELECT SUM(COALESCE(d.thanhTien, ROUND(d.donGia * d.soLuong, 2))) FROM ChiTietDoiTra d "
                + "JOIN PhieuDoiTra ph ON ph.maPhieu=d.maPhieu "
                + "WHERE ph.maHD=ct.maHD AND d.maSP=ct.maSP AND d.hinhThuc='TRA_HANG'),0) AS tienDaTra "
                + "FROM ChiTietHoaDon ct JOIN HoaDon h ON h.maHD=ct.maHD WHERE ct.maHD=? AND ct.maSP=?";
        Map<String, Integer> tra = new HashMap<>(), nhan = new HashMap<>();
        for (ChiTietDoiTra ct : p.getDanhSachChiTiet()) {
            String ma = ct.getSanPham().getMaSP();
            if (ct.getHinhThuc() == HINHTHUCDOITRA.TRA_HANG) {
                tra.put(ma, ct.getSoLuong());
                try (PreparedStatement ps = chuanBi(con, sql)) {
                    ps.setString(1, p.getHoaDon().getMaHD()); ps.setString(2, ma);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Sản phẩm không thuộc hóa đơn.");
                        BigDecimal tienHang = rs.getBigDecimal("thanhTien");
                        BigDecimal thue = rs.getBigDecimal("tienThue");
                        BigDecimal giam = rs.getBigDecimal("tienChietKhau");
                        if (tienHang == null || thue == null || giam == null)
                            throw new SQLException("Chi tiết hóa đơn thiếu thông tin tiền/thuế/chiết khấu.");
                        BigDecimal duKien = Util.DoiTraTinhTien.tienTraLanNay(
                                tienHang.add(rs.getBoolean("giaDaGomVat") ? BigDecimal.ZERO : thue).subtract(giam), rs.getInt("soLuong"),
                                rs.getInt("daTra"), rs.getBigDecimal("tienDaTra"), ct.getSoLuong());
                        if (duKien.compareTo(ct.getThanhTien()) != 0)
                            throw new IllegalArgumentException("Giá trị hàng trả đã thay đổi. Hãy xem trước lại.");
                    }
                }
            } else nhan.put(ma, ct.getSoLuong());
        }

        boolean doiKyThuat = p.isLoiKyThuat();
        if (doiKyThuat && (p.getPhiDoiTra().signum() != 0 || !tra.equals(nhan)
                || p.getTongTienHangTra().compareTo(p.getTongTienHangNhan()) != 0))
            throw new IllegalArgumentException("Đổi kỹ thuật phải cùng mã, số lượng, giá trị và miễn phí.");
        BigDecimal phiDoiY = p.getTongTienHangTra().multiply(new BigDecimal("0.10"))
                .setScale(2, RoundingMode.HALF_UP);
        if (!doiKyThuat && p.getPhiDoiTra().compareTo(phiDoiY) != 0)
            throw new IllegalArgumentException("Phí đổi trả không đúng chính sách.");

        if (doiKyThuat) {
            try (PreparedStatement ps = chuanBi(con, "SELECT ngayLap FROM HoaDon WHERE maHD=?")) {
                ps.setString(1, p.getHoaDon().getMaHD());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || rs.getTimestamp(1) == null
                            || LocalDateTime.now().isAfter(rs.getTimestamp(1).toLocalDateTime().plusDays(7)))
                        throw new IllegalArgumentException("Đã hết thời hạn đổi kỹ thuật 7 ngày.");
                }
            }
            for (ChiTietDoiTra hangNhan : p.getDanhSachChiTiet()) {
                if (hangNhan.getHinhThuc() != HINHTHUCDOITRA.DOI_HANG) continue;
                for (ChiTietDoiTra hangTra : p.getDanhSachChiTiet()) {
                    if (hangTra.getHinhThuc() == HINHTHUCDOITRA.TRA_HANG
                            && hangTra.getSanPham().getMaSP().equals(hangNhan.getSanPham().getMaSP())
                            && hangTra.getThanhTien().compareTo(hangNhan.getThanhTien()) != 0)
                        throw new IllegalArgumentException("Đổi kỹ thuật phải giữ giá trị hàng gốc theo từng mã.");
                }
            }
        } else {
            String giaSql = "SELECT s.giaBan,t.phanTram FROM SanPham s WITH(UPDLOCK,HOLDLOCK) "
                    + "LEFT JOIN DanhMucSanPham dm WITH(HOLDLOCK) ON dm.maDM=s.maDM "
                    + "LEFT JOIN Thue t WITH(HOLDLOCK) ON t.maThue=dm.maThue "
                    + "WHERE s.maSP=? AND s.trangThaiSanPham=1";
            for (ChiTietDoiTra ct : p.getDanhSachChiTiet()) {
                if (ct.getHinhThuc() != HINHTHUCDOITRA.DOI_HANG) continue;
                try (PreparedStatement ps = chuanBi(con, giaSql)) {
                    ps.setString(1, ct.getSanPham().getMaSP());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || rs.getBigDecimal(1) == null || rs.getBigDecimal(2) == null)
                            throw new IllegalArgumentException("Hàng thay thế chưa có giá/thuế hợp lệ.");
                        BigDecimal gia = rs.getBigDecimal(1).setScale(2, RoundingMode.HALF_UP);
                        if (gia.compareTo(ct.getDonGia()) != 0
                                || gia.multiply(BigDecimal.valueOf(ct.getSoLuong())).compareTo(ct.getThanhTien()) != 0)
                            throw new IllegalArgumentException("Giá/thuế hàng thay thế đã thay đổi. Hãy xem trước lại.");
                    }
                }
            }
        }
    }

    private void kiemTraNguoiLap(Connection con, String maNV) throws SQLException {
        String sql = "SELECT t.vaiTro FROM TaiKhoan t WITH (HOLDLOCK) "
                + "JOIN NhanVien n WITH (HOLDLOCK) ON n.maNV = t.maNV "
                + "WHERE n.maNV = ? AND n.trangThai = 1 "
                + "AND UPPER(LTRIM(RTRIM(t.trangThai))) IN (N'HOẠT ĐỘNG', N'ACTIVE')";
        try (PreparedStatement ps = chuanBi(con, sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    VaiTro vaiTro = VaiTro.fromDatabase(rs.getString("vaiTro"));
                    if (vaiTro == VaiTro.CSKH || vaiTro == VaiTro.QUAN_LY) {
                        return;
                    }
                }
            }
        }
        throw new IllegalArgumentException("Người lập phiếu phải có tài khoản CSKH hoặc quản lý đang hoạt động.");
    }


    /** Tra đúng mã hóa đơn hoặc đúng SĐT; chỉ đọc phần đầu, chưa xác nhận đủ điều kiện. */
    public List<HoaDon> timHoaDonTheoTuKhoa(String tuKhoa) throws SQLException {
        List<HoaDon> result = new ArrayList<>();
        String sql = "SELECT h.maHD,h.ngayLap,h.trangThai,h.tongTien,h.maKH "
                + "FROM HoaDon h LEFT JOIN KhachHang k ON k.maKH=h.maKH "
                + "WHERE h.maHD=? OR k.soDienThoai=? ORDER BY h.ngayLap DESC,h.maHD DESC";
        try (Connection con=Connect.moKetNoiMoi(); PreparedStatement ps=chuanBi(con,sql)) {
            ps.setString(1,tuKhoa); ps.setString(2,tuKhoa);
            try (ResultSet rs=ps.executeQuery()) {
                while(rs.next()) {
                    result.add(new HoaDon(rs.getString("maHD"), ngayGio(rs, "ngayLap"),
                            null, rs.getString("trangThai"), docTien(rs, "tongTien"), BigDecimal.ZERO,
                            BigDecimal.ZERO, null, khachTheoMa(rs.getString("maKH")), null, null));
                }
            }
        }
        return result;
    }

    /** Tìm tên/mã theo chuỗi literal; tham số truy vấn không nối vào câu SQL. */
    public List<SanPham> timKiemSanPham(String tuKhoa) throws SQLException {
        List<SanPham> result=new ArrayList<>();
        String sql="SELECT TOP (50) s.maSP,s.tenSP,s.giaBan,s.soLuongTon,s.trangThaiSanPham,s.quanLySerial,dm.maDM,dm.tenDM,t.maThue,t.tenThue,t.phanTram "
                + "FROM SanPham s LEFT JOIN DanhMucSanPham dm ON dm.maDM=s.maDM "
                + "LEFT JOIN Thue t ON t.maThue=dm.maThue "
                + "WHERE s.trangThaiSanPham=1 AND s.soLuongTon>0 "
                + "AND (?=N'' OR CHARINDEX(?,s.tenSP)>0 OR CHARINDEX(?,s.maSP)>0) "
                + "ORDER BY s.tenSP,s.maSP";
        try(Connection con=Connect.moKetNoiMoi();PreparedStatement ps=chuanBi(con,sql)) {
            ps.setNString(1,tuKhoa);ps.setNString(2,tuKhoa);ps.setNString(3,tuKhoa);
            try(ResultSet rs=ps.executeQuery()) {
                while(rs.next()) {
                    Thue thue = rs.getString("maThue") == null ? null :
                            new Thue(rs.getString("maThue"), rs.getString("tenThue"), rs.getBigDecimal("phanTram"));
                    DanhMucSanPham dm = rs.getString("maDM") == null ? null :
                            new DanhMucSanPham(rs.getString("maDM"), rs.getString("tenDM"), null, null, thue);
                    result.add(new SanPham(rs.getString("maSP"), rs.getString("tenSP"), null,
                            rs.getInt("soLuongTon"), null, rs.getBoolean("trangThaiSanPham"),
                            rs.getBigDecimal("giaBan"), null, dm, null, rs.getBoolean("quanLySerial")));

                }
            }
        }
        return result;
    }

    private static LocalDateTime ngayGio(ResultSet rs, String cot) throws SQLException {
        Timestamp value = rs.getTimestamp(cot);
        return value == null ? null : value.toLocalDateTime();
    }

    private static BigDecimal docTien(ResultSet rs, String cot) throws SQLException {
        BigDecimal value = rs.getBigDecimal(cot);
        return value == null ? BigDecimal.ZERO : value;
    }

    private static KhachHang khachTheoMa(String ma) {
        if (ma == null || ma.isBlank()) return null;
        KhachHang kh = new KhachHang();
        kh.setMaKH(ma.trim());
        return kh;
    }
}

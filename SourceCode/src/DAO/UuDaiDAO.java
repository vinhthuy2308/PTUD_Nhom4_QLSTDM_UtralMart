package DAO;

import ConnectDB.Connect;
import Entity.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** Chỉ truy xuất dữ liệu. Kiểm tra điều kiện và chọn ưu đãi ở Controller. */
public class UuDaiDAO {
    private static final String COT = "maUD,tenUD,loaiUuDai,giaTri,ngayBD,ngayKT,giaTriHoaDonToiThieu,"
            + "chiDanhChoThanhVien,tongSoLuong,soLuotDaDung,trangThai,moTa,phamVi,giamToiDa,"
            + "soLuongToiThieu,luotToiDaMoiKhach,choKetHop,khongGioiHanLuot";

    private UuDai doc(ResultSet r) throws SQLException {
        UuDai u = new UuDai(r.getString("maUD"), r.getString("tenUD"), LoaiUuDai.valueOf(r.getString("loaiUuDai")),
                r.getBigDecimal("giaTri"), r.getTimestamp("ngayBD").toLocalDateTime(),
                r.getTimestamp("ngayKT").toLocalDateTime(), r.getBigDecimal("giaTriHoaDonToiThieu"),
                r.getBoolean("chiDanhChoThanhVien"), r.getInt("tongSoLuong"), r.getInt("soLuotDaDung"),
                TrangThaiUuDai.valueOf(r.getString("trangThai")), r.getString("moTa"));
        u.cauHinh(PhamViUuDai.valueOf(r.getString("phamVi")), r.getBigDecimal("giamToiDa"),
                r.getInt("soLuongToiThieu"), r.getInt("luotToiDaMoiKhach"), r.getBoolean("choKetHop"),
                r.getBoolean("khongGioiHanLuot"), List.of(), List.of(), Set.of());
        return u;
    }

    public List<UuDai> getAll() throws SQLException { return timTheoTen(""); }
    public List<UuDai> timTheoTen(String q) throws SQLException {
        String mau = "%" + q.replace("[", "[[]").replace("%", "[%]").replace("_", "[_]") + "%";
        try (Connection c = Connect.moKetNoiMoi(); PreparedStatement p = c.prepareStatement(
                "SELECT " + COT + " FROM dbo.UuDai WHERE maUD LIKE ? OR tenUD LIKE ? ORDER BY ngayBD DESC,maUD")) {
            p.setNString(1, mau); p.setNString(2, mau);
            List<UuDai> ds = new ArrayList<>();
            try (ResultSet r = p.executeQuery()) { while (r.next()) ds.add(doc(r)); }
            napDieuKien(c, ds); return ds;
        }
    }
    public UuDai timTheoMa(String ma) throws SQLException {
        try (Connection c = Connect.moKetNoiMoi()) { return timTheoMa(c, ma, false); }
    }
    public UuDai timTheoMaDeLuu(Connection c, String ma) throws SQLException {
        giaoDich(c); return timTheoMa(c, ma, true);
    }
    private UuDai timTheoMa(Connection c, String ma, boolean khoa) throws SQLException {
        UuDai u;
        try (PreparedStatement p = c.prepareStatement("SELECT " + COT + " FROM dbo.UuDai "
                + (khoa ? "WITH (UPDLOCK,HOLDLOCK) " : "") + "WHERE maUD=?")) {
            p.setString(1, ma);
            try (ResultSet r = p.executeQuery()) { u = r.next() ? doc(r) : null; }
        }
        if (u != null) napDieuKien(c, List.of(u)); return u;
    }

    // Ba truy vấn theo lô, không tải lại một bộ điều kiện cho mỗi ưu đãi.
    private void napDieuKien(Connection c, List<UuDai> ds) throws SQLException {
        for (int start = 0; start < ds.size(); start += 500) {
            List<UuDai> nhom = ds.subList(start, Math.min(ds.size(), start + 500));
            Map<String, List<SanPham>> sp = new HashMap<>();
            Map<String, List<DanhMucSanPham>> dm = new HashMap<>();
            Map<String, Set<HANGTHE>> ht = new HashMap<>();
            String in = String.join(",", Collections.nCopies(nhom.size(), "?"));
            try (PreparedStatement p = c.prepareStatement("SELECT x.maUD,s.maSP,s.tenSP FROM dbo.UuDai_SanPham x "
                    + "JOIN dbo.SanPham s ON s.maSP=x.maSP WHERE x.maUD IN (" + in + ")")) {
                ganMa(p, nhom);
                try (ResultSet r = p.executeQuery()) { while (r.next()) {
                    SanPham s = new SanPham(); s.setMaSP(r.getString(2)); s.setTenSP(r.getString(3));
                    sp.computeIfAbsent(r.getString(1), k -> new ArrayList<>()).add(s);
                } }
            }
            try (PreparedStatement p = c.prepareStatement("SELECT x.maUD,d.maDM,d.tenDM FROM dbo.UuDai_DanhMuc x "
                    + "JOIN dbo.DanhMucSanPham d ON d.maDM=x.maDM WHERE x.maUD IN (" + in + ")")) {
                ganMa(p, nhom);
                try (ResultSet r = p.executeQuery()) { while (r.next())
                    dm.computeIfAbsent(r.getString(1), k -> new ArrayList<>()).add(
                            new DanhMucSanPham(r.getString(2), r.getString(3), null, null, null)); }
            }
            try (PreparedStatement p = c.prepareStatement("SELECT maUD,hangThe FROM dbo.UuDai_HangThe WHERE maUD IN (" + in + ")")) {
                ganMa(p, nhom);
                try (ResultSet r = p.executeQuery()) { while (r.next())
                    ht.computeIfAbsent(r.getString(1), k -> EnumSet.noneOf(HANGTHE.class)).add(HANGTHE.valueOf(r.getString(2))); }
            }
            for (UuDai u : nhom) u.cauHinh(u.getPhamVi(), u.getGiamToiDa(), u.getSoLuongToiThieu(),
                    u.getLuotToiDaMoiKhach(), u.isChoKetHop(), u.isKhongGioiHanLuot(),
                    sp.getOrDefault(u.getMaUD(), List.of()), dm.getOrDefault(u.getMaUD(), List.of()),
                    ht.getOrDefault(u.getMaUD(), Set.of()));
        }
    }
    private void ganMa(PreparedStatement p, List<UuDai> ds) throws SQLException {
        for (int i = 0; i < ds.size(); i++) p.setString(i + 1, ds.get(i).getMaUD());
    }
    public String taoMaMoi() throws SQLException {
        try (Connection c = Connect.moKetNoiMoi()) { return maMoi(c, false); }
    }
    private String maMoi(Connection c, boolean khoa) throws SQLException {
        String prefix = "UD" + LocalDate.now().getYear();
        try (PreparedStatement p = c.prepareStatement("SELECT COALESCE(MAX(TRY_CONVERT(INT,RIGHT(maUD,3))),0) "
                + "FROM dbo.UuDai " + (khoa ? "WITH (UPDLOCK,HOLDLOCK) " : "") + "WHERE maUD LIKE ?")) {
            p.setString(1, prefix + "[0-9][0-9][0-9]");
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) throw new SQLException("Không đọc được số thứ tự ưu đãi.");
                int n = r.getInt(1) + 1;
                if (n > 999) throw new SQLException("Đã hết 999 mã ưu đãi trong năm.");
                return prefix + String.format(Locale.ROOT, "%03d", n);
            }
        }
    }
    public UuDai them(UuDai u) throws SQLException {
        try (Connection c = Connect.moKetNoiMoi()) {
            c.setAutoCommit(false);
            try {
                UuDai moi = new UuDai(u);
                // Form tạo không gán mã chính thức trước giao dịch.
                UuDai luu = new UuDai(maMoi(c, true), moi.getTenUD(), moi.getLoaiUuDai(), moi.getGiaTri(),
                        moi.getNgayBD(), moi.getNgayKT(), moi.getGiaTriHoaDonToiThieu(), moi.isChiDanhChoThanhVien(),
                        moi.getTongSoLuong(), 0, moi.getTrangThai(), moi.getMoTa());
                luu.cauHinh(moi.getPhamVi(), moi.getGiamToiDa(), moi.getSoLuongToiThieu(), moi.getLuotToiDaMoiKhach(),
                        moi.isChoKetHop(), moi.isKhongGioiHanLuot(), moi.getSanPhamApDung(), moi.getDanhMucApDung(), moi.getHangTheApDung());
                try (PreparedStatement p = c.prepareStatement("INSERT dbo.UuDai (" + COT + ") VALUES ("
                        + String.join(",", Collections.nCopies(18, "?")) + ")")) { gan(p, luu); p.executeUpdate(); }
                luuDieuKien(c, luu); c.commit(); return luu;
            } catch (SQLException | RuntimeException e) { rollback(c, e); throw e; }
        }
    }
    public boolean capNhat(UuDai u) throws SQLException {
        try (Connection c = Connect.moKetNoiMoi()) {
            c.setAutoCommit(false);
            try {
                UuDai cu = timTheoMaDeLuu(c, u.getMaUD());
                if (cu == null || (!u.isKhongGioiHanLuot() && u.getTongSoLuong() < cu.getSoLuotDaDung())) {
                    c.rollback(); return false;
                }
                String sql = "UPDATE dbo.UuDai SET tenUD=?,loaiUuDai=?,giaTri=?,ngayBD=?,ngayKT=?,"
                        + "giaTriHoaDonToiThieu=?,chiDanhChoThanhVien=?,tongSoLuong=?,trangThai=?,moTa=?,"
                        + "phamVi=?,giamToiDa=?,soLuongToiThieu=?,luotToiDaMoiKhach=?,choKetHop=?,khongGioiHanLuot=? WHERE maUD=?";
                try (PreparedStatement p = c.prepareStatement(sql)) {
                    p.setNString(1, u.getTenUD().trim()); p.setString(2, u.getLoaiUuDai().name());
                    p.setBigDecimal(3, u.getGiaTri()); p.setTimestamp(4, Timestamp.valueOf(u.getNgayBD()));
                    p.setTimestamp(5, Timestamp.valueOf(u.getNgayKT())); p.setBigDecimal(6, u.getGiaTriHoaDonToiThieu());
                    p.setBoolean(7, u.isChiDanhChoThanhVien());
                    p.setInt(8, u.isKhongGioiHanLuot() ? Math.max(u.getTongSoLuong(), cu.getSoLuotDaDung()) : u.getTongSoLuong());
                    p.setString(9, u.getTrangThai().name()); p.setNString(10, u.getMoTa()); ganMoRong(p, 11, u);
                    p.setString(17, u.getMaUD()); p.executeUpdate();
                }
                luuDieuKien(c, u); c.commit(); return true;
            } catch (SQLException | RuntimeException e) { rollback(c, e); throw e; }
        }
    }
    private void gan(PreparedStatement p, UuDai u) throws SQLException {
        p.setString(1,u.getMaUD()); p.setNString(2,u.getTenUD().trim()); p.setString(3,u.getLoaiUuDai().name());
        p.setBigDecimal(4,u.getGiaTri()); p.setTimestamp(5,Timestamp.valueOf(u.getNgayBD()));
        p.setTimestamp(6,Timestamp.valueOf(u.getNgayKT())); p.setBigDecimal(7,u.getGiaTriHoaDonToiThieu());
        p.setBoolean(8,u.isChiDanhChoThanhVien()); p.setInt(9,u.getTongSoLuong()); p.setInt(10,0);
        p.setString(11,u.getTrangThai().name()); p.setNString(12,u.getMoTa()); ganMoRong(p,13,u);
    }
    private void ganMoRong(PreparedStatement p, int i, UuDai u) throws SQLException {
        p.setString(i++,u.getPhamVi().name()); p.setBigDecimal(i++,u.getGiamToiDa()); p.setInt(i++,u.getSoLuongToiThieu());
        p.setInt(i++,u.getLuotToiDaMoiKhach()); p.setBoolean(i++,u.isChoKetHop()); p.setBoolean(i,u.isKhongGioiHanLuot());
    }
    private void luuDieuKien(Connection c, UuDai u) throws SQLException {
        for (String table : List.of("UuDai_SanPham","UuDai_DanhMuc","UuDai_HangThe"))
            try (PreparedStatement p = c.prepareStatement("DELETE FROM dbo." + table + " WHERE maUD=?")) {
                p.setString(1,u.getMaUD()); p.executeUpdate();
            }
        luuLienKet(c,"UuDai_SanPham","maSP",u.getMaUD(),u.getSanPhamApDung().stream().map(SanPham::getMaSP).toList());
        luuLienKet(c,"UuDai_DanhMuc","maDM",u.getMaUD(),u.getDanhMucApDung().stream().map(DanhMucSanPham::getMaDM).toList());
        luuLienKet(c,"UuDai_HangThe","hangThe",u.getMaUD(),u.getHangTheApDung().stream().map(Enum::name).toList());
    }
    private void luuLienKet(Connection c,String table,String cot,String ma,List<String> values) throws SQLException {
        try (PreparedStatement p=c.prepareStatement("INSERT dbo."+table+"(maUD,"+cot+") VALUES (?,?)")) {
            for(String v:new TreeSet<>(values)) { p.setString(1,ma); p.setString(2,v); p.addBatch(); } p.executeBatch();
        }
    }
    public boolean xoaChuaSuDung(String ma) throws SQLException {
        try(Connection c=Connect.moKetNoiMoi()) {
            c.setAutoCommit(false);
            try {
                UuDai cu=timTheoMaDeLuu(c,ma);
                if(cu==null || cu.getSoLuotDaDung()>0) { c.rollback(); return false; }
                try(PreparedStatement p=c.prepareStatement("SELECT 1 FROM dbo.HoaDon WHERE maUD=? UNION ALL "
                        + "SELECT 1 FROM dbo.HoaDon_UuDai WHERE maUD=?")) {
                    p.setString(1,ma); p.setString(2,ma);
                    try(ResultSet r=p.executeQuery()){ if(r.next()){c.rollback();return false;} }
                }
                // Xóa liên kết cấu hình trước, không xóa hóa đơn hay lịch sử.
                for(String table:List.of("UuDai_SanPham","UuDai_DanhMuc","UuDai_HangThe","UuDai"))
                    try(PreparedStatement p=c.prepareStatement("DELETE FROM dbo."+table+" WHERE maUD=?")) {
                        p.setString(1,ma);p.executeUpdate();
                    }
                c.commit();return true;
            }catch(SQLException|RuntimeException e){rollback(c,e);throw e;}
        }
    }
    public Map<String,Integer> demLuotCuaKhach(String maKH) throws SQLException {
        try(Connection c=Connect.moKetNoiMoi()){return demLuotCuaKhach(c,maKH);}
    }
    public Map<String,Integer> demLuotCuaKhach(Connection c,String maKH) throws SQLException {
        Map<String,Integer> m=new HashMap<>(); if(maKH==null)return m;
        try(PreparedStatement p=c.prepareStatement("SELECT maUD,COUNT(*) FROM dbo.HoaDon_UuDai WHERE maKH=? GROUP BY maUD")) {
            p.setString(1,maKH);try(ResultSet r=p.executeQuery()){while(r.next())m.put(r.getString(1),r.getInt(2));}
        }return m;
    }
    public KhachHang docKhachDeKiemTra(Connection c,String maKH) throws SQLException {
        giaoDich(c);if(maKH==null)return null;
        try(PreparedStatement p=c.prepareStatement("SELECT maKH,hoTen,soDienThoai,diaChi,diemTichLuy FROM dbo.KhachHang WITH (UPDLOCK,HOLDLOCK) WHERE maKH=?")) {
            p.setString(1,maKH);try(ResultSet r=p.executeQuery()) {
                if(!r.next())throw new SQLException("Khách hàng không còn tồn tại.");
                return new KhachHang(r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getInt(5));
            }
        }
    }
    public List<SanPham> timSanPhamApDung(String q) throws SQLException {
        if(q.isBlank())return List.of();
        List<SanPham> ds=new ArrayList<>();
        String pattern="%"+q.replace("[","[[]").replace("%","[%]").replace("_","[_]")+"%";
        try(Connection c=Connect.moKetNoiMoi();PreparedStatement p=c.prepareStatement(
                "SELECT TOP (100) maSP,tenSP,soLuongTon FROM dbo.SanPham WHERE trangThaiSanPham=1 AND (maSP LIKE ? OR tenSP LIKE ?) ORDER BY maSP")) {
            p.setNString(1,pattern);p.setNString(2,pattern);try(ResultSet r=p.executeQuery()){while(r.next()) {
                SanPham s=new SanPham();s.setMaSP(r.getString(1));s.setTenSP(r.getString(2));s.setSoLuongTon(r.getInt(3));ds.add(s);
            }}
        }return ds;
    }
    /** Một lượt là một hóa đơn, dù cùng chương trình áp cho nhiều dòng. */
    public void ghiNhanCacLuot(Connection c,HoaDon hd) throws SQLException {
        giaoDich(c);Map<String,UuDai> ds=new TreeMap<>();
        for(var d:hd.getDsChiTiet())if(d.getUuDaiSanPham()!=null && d.tinhGiamSanPham().signum()>0)
            ds.put(d.getUuDaiSanPham().getMaUD(),d.getUuDaiSanPham());
        if(hd.getUuDai()!=null)ds.put(hd.getUuDai().getMaUD(),hd.getUuDai());
        for(UuDai u:ds.values()) {
            try(PreparedStatement p=c.prepareStatement("UPDATE dbo.UuDai SET soLuotDaDung=soLuotDaDung+1,"
                    + "tongSoLuong=CASE WHEN khongGioiHanLuot=1 AND tongSoLuong<=soLuotDaDung THEN soLuotDaDung+1 ELSE tongSoLuong END "
                    + "WHERE maUD=? AND (khongGioiHanLuot=1 OR soLuotDaDung<tongSoLuong)")) {
                p.setString(1,u.getMaUD());if(p.executeUpdate()!=1)throw new SQLException("Ưu đãi đã hết lượt.");
            }
            try(PreparedStatement p=c.prepareStatement("INSERT dbo.HoaDon_UuDai(maHD,maUD,maKH) VALUES (?,?,?)")) {
                p.setString(1,hd.getMaHD());p.setString(2,u.getMaUD());p.setString(3,hd.getKhachHang()==null?null:hd.getKhachHang().getMaKH());p.executeUpdate();
            }
        }
    }
    public boolean cungCauHinh(UuDai a,UuDai b) {return dauVanTay(a).equals(dauVanTay(b));}
    private List<Object> dauVanTay(UuDai u) {
        return Arrays.asList(u.getMaUD(),u.getTenUD(),u.getLoaiUuDai(),u.getGiaTri().stripTrailingZeros(),
            u.getNgayBD(),u.getNgayKT(),u.getGiaTriHoaDonToiThieu().stripTrailingZeros(),u.isChiDanhChoThanhVien(),
            u.getTrangThai(),u.getPhamVi(),u.getGiamToiDa().stripTrailingZeros(),u.getSoLuongToiThieu(),u.getLuotToiDaMoiKhach(),
            u.isChoKetHop(),u.isKhongGioiHanLuot(),u.isKhongGioiHanLuot()?0:u.getTongSoLuong(),
            u.getSanPhamApDung().stream().map(SanPham::getMaSP).sorted().toList(),
            u.getDanhMucApDung().stream().map(DanhMucSanPham::getMaDM).sorted().toList(),new TreeSet<>(u.getHangTheApDung()));
    }
    private void giaoDich(Connection c)throws SQLException {
        if(c==null||c.isClosed()||c.getAutoCommit())throw new SQLException("Cần connection trong giao dịch lưu.");
    }
    private void rollback(Connection c,Exception e){try{c.rollback();}catch(SQLException r){e.addSuppressed(r);}}
}

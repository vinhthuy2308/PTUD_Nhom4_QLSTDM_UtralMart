package DAO;

import ConnectDB.Connect; 
import Entity.SanPham; 
import java.sql.*; 
import java.util.*;

public class SanPhamDAO {
	private static final String SELECT =
		    "SELECT s.maSP, s.tenSP, s.donGiaNhap, s.soLuongTon, " +
		    "s.thongSoKyThuat, s.trangThaiSanPham, s.giaBan, " +
		    "s.maDM, s.maNCC, s.duongDanAnh, d.tenDM, t.maThue, t.tenThue, t.phanTram " +
		    "FROM SanPham s " +
		    "LEFT JOIN DanhMucSanPham d ON d.maDM = s.maDM " +
		    "LEFT JOIN Thue t ON t.maThue = d.maThue ";
	
    private SanPham map(ResultSet r) throws SQLException {
        SanPham s = new SanPham(
            r.getString("maSP"),
            r.getString("tenSP"),
            r.getBigDecimal("donGiaNhap"),
            r.getInt("soLuongTon"),
            r.getString("thongSoKyThuat"),
            r.getBoolean("trangThaiSanPham"),
            r.getBigDecimal("giaBan"),
            r.getString("maDM"),
            r.getString("maNCC")
        );
        s.setTenDanhMuc(r.getString("tenDM"));
        s.setMaThue(r.getString("maThue"));
        s.setTenThue(r.getString("tenThue"));
        s.setPhanTramThue(r.getBigDecimal("phanTram"));
        s.setDuongDanAnh(r.getString("duongDanAnh"));
        return s;
    }
    
    public List<SanPham> getAll() throws SQLException {
        return query(SELECT + "ORDER BY s.maSP", new Object[0]);
    }
    
    public SanPham timTheoMa(String ma) throws SQLException {
        List<SanPham> a = query(SELECT + "WHERE s.maSP=?", ma);
        return a.isEmpty() ? null : a.get(0);
    }
    
    public List<SanPham> timTheoTen(String ten) throws SQLException {
        return query(SELECT + "WHERE s.tenSP LIKE ? OR s.maSP LIKE ?", "%" + ten + "%", "%" + ten + "%");
    }
    
    public List<SanPham> timTheoDanhMuc(String maDM) throws SQLException {
        return query(SELECT + "WHERE s.maDM=?", maDM);
    }
    
    private List<SanPham> query(String sql, Object... args) throws SQLException {
        List<SanPham> out = new ArrayList<SanPham>();
        
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) 
                p.setObject(i + 1, args[i]);
                
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) 
                    out.add(map(r));
            }
        } 
        
        return out;
    }
    
    public String phatSinhMaSP() throws SQLException {
        try (Statement st = Connect.layKetNoi().createStatement();
             ResultSet r = st.executeQuery("SELECT MAX(TRY_CONVERT(INT,SUBSTRING(maSP,3,20))) FROM SanPham WHERE maSP LIKE 'SP%'");) {
            int n = r.next() ? r.getInt(1) + 1 : 1;
            return String.format(java.util.Locale.ROOT, "SP%05d", n);
        }
    }
    
    public boolean kiemTraTrung(String ma, String ten) throws SQLException {
        String sql = "SELECT COUNT(*) FROM SanPham WHERE maSP=? OR tenSP=?";
        
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement(sql)) {
            p.setString(1, ma);
            p.setString(2, ten);
            
            try (ResultSet r = p.executeQuery()) {
                r.next();
                return r.getInt(1) > 0;
            }
        }
    }
    
    public boolean them(SanPham s) throws SQLException {
    	String q =
    		    "INSERT INTO SanPham " +
    		    "(maSP, tenSP, donGiaNhap, soLuongTon, thongSoKyThuat, " +
    		    "trangThaiSanPham, giaBan, maDM, maNCC, duongDanAnh) " +
    		    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    	
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement(q)) {
            bind(p, s);
            return p.executeUpdate() == 1;
        }
    }
    
    public boolean capNhat(SanPham s) throws SQLException {
        String q =
            "UPDATE SanPham SET tenSP=?, donGiaNhap=?, soLuongTon=?, " +
            "thongSoKyThuat=?, trangThaiSanPham=?, giaBan=?, maDM=?, " +
            "maNCC=?, duongDanAnh=? WHERE maSP=?";

        try (PreparedStatement p =
                 Connect.layKetNoi().prepareStatement(q)) {

            p.setString(1, s.getTenSP());
            p.setBigDecimal(2, s.getDonGiaNhap());
            p.setInt(3, s.getSoLuongTon());
            p.setString(4, s.getThongSoKyThuat());
            p.setBoolean(5, s.getTrangThaiSanPham());
            p.setBigDecimal(6, s.getGiaBan());
            p.setString(7, s.getMaDM());
            p.setString(8, s.getMaNCC());
            p.setString(9, s.getDuongDanAnh());
            p.setString(10, s.getMaSP());

            return p.executeUpdate() == 1;
        }
    }
    
    private void bind(PreparedStatement p, SanPham s) throws SQLException {
        p.setString(1, s.getMaSP());
        p.setString(2, s.getTenSP());
        p.setBigDecimal(3, s.getDonGiaNhap());
        p.setInt(4, s.getSoLuongTon());
        p.setString(5, s.getThongSoKyThuat());
        p.setBoolean(6, s.getTrangThaiSanPham());
        p.setBigDecimal(7, s.getGiaBan());
        p.setString(8, s.getMaDM());
        p.setString(9, s.getMaNCC());
        p.setString(10, s.getDuongDanAnh());
    }
    
    public boolean kiemTraTon(String ma, int sl) throws SQLException {
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement("SELECT soLuongTon FROM SanPham WHERE maSP=?")) {
            p.setString(1, ma);
            
            try (ResultSet r = p.executeQuery()) {
                return r.next() && r.getInt(1) >= sl;
            }
        }
    }
    
    public boolean giamTonKho(String ma, int sl) throws SQLException {
        return capNhatTon(ma, sl, false);
    } 
    
    public boolean tangTonKho(String ma, int sl) throws SQLException {
        return capNhatTon(ma, sl, true);
    }
    
    private boolean capNhatTon(String ma, int sl, boolean tang) throws SQLException {
        String q = "UPDATE SanPham SET soLuongTon=soLuongTon" + (tang ? "+" : "-") + "? WHERE maSP=?" + (tang ? "" : " AND soLuongTon>=?");
        
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement(q)) {
            p.setInt(1, sl);
            p.setString(2, ma);
            
            if (!tang) 
                p.setInt(3, sl);
                
            return p.executeUpdate() == 1;
        }
    }
    
    public List<String[]> getDanhMuc() throws SQLException {
        List<String[]> a = new ArrayList<String[]>();
        
        try (Statement s = Connect.layKetNoi().createStatement();
             ResultSet r = s.executeQuery("SELECT d.maDM,d.tenDM,t.maThue,t.tenThue,t.phanTram FROM DanhMucSanPham d LEFT JOIN Thue t ON t.maThue=d.maThue ORDER BY d.tenDM")) {
            while (r.next()) 
                a.add(new String[]{r.getString(1), r.getString(2), r.getString(3), r.getString(4), r.getString(5)});
        } 
        
        return a;
    }
    
    public List<String[]> getNhaCungCap() throws SQLException {
        List<String[]> a = new ArrayList<String[]>();
        
        try (Statement s = Connect.layKetNoi().createStatement();
             ResultSet r = s.executeQuery("SELECT maNCC,tenNCC FROM NhaCungCap ORDER BY tenNCC")) {
            while (r.next()) 
                a.add(new String[]{r.getString(1), r.getString(2)});
        } 
        
        return a;
    }
    
    public boolean capNhatDuongDanAnh(String maSP, String duongDanAnh)
            throws SQLException {
        String sql = "UPDATE SanPham SET duongDanAnh=? WHERE maSP=?";

        try (PreparedStatement p =
                 Connect.layKetNoi().prepareStatement(sql)) {
            p.setString(1, duongDanAnh);
            p.setString(2, maSP);

            return p.executeUpdate() == 1;
        }
    }
}

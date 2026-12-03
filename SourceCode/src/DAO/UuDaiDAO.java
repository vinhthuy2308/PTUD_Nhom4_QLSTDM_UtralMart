package DAO;

import ConnectDB.Connect; 
import Entity.UuDai; 
import java.sql.*; 
import java.util.*;

public class UuDaiDAO {
    private UuDai map(ResultSet r) throws SQLException {
        return new UuDai(
            r.getString("maUD"),
            r.getString("tenUD"),
            r.getTimestamp("ngayBD"),
            r.getTimestamp("ngayKT"),
            r.getString("giaTri"),
            r.getString("moTa"),
            r.getInt("tongSoLuong"),
            r.getString("trangThai"),
            r.getBigDecimal("chietKhau")
        );
    }
    
    private List<UuDai> query(String sql, Object... args) throws SQLException {
        List<UuDai> a = new ArrayList<UuDai>();
        
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) 
                p.setObject(i + 1, args[i]);
                
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) 
                    a.add(map(r));
            }
        } 
        
        return a;
    }
    
    public List<UuDai> getAll() throws SQLException {
        return query("SELECT * FROM UuDai ORDER BY ngayBD DESC");
    } 
    
    public UuDai timTheoMa(String ma) throws SQLException {
        List<UuDai> a = query("SELECT * FROM UuDai WHERE maUD=?", ma);
        return a.isEmpty() ? null : a.get(0);
    } 
    
    public List<UuDai> timTheoTen(String ten) throws SQLException {
        return query("SELECT * FROM UuDai WHERE maUD LIKE ? OR tenUD LIKE ? ORDER BY ngayBD DESC", "%" + ten + "%", "%" + ten + "%");
    }
    
    public String phatSinhMaUD() throws SQLException {
        try (Statement s = Connect.layKetNoi().createStatement();
             ResultSet r = s.executeQuery("SELECT MAX(TRY_CONVERT(INT,SUBSTRING(maUD,3,20))) FROM UuDai WHERE maUD LIKE 'UD%'");) {
            int n = r.next() ? r.getInt(1) + 1 : 1;
            return String.format(java.util.Locale.ROOT, "UD%05d", n);
        }
    }
    
    public boolean kiemTraTrungMa(String ma) throws SQLException {
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement("SELECT COUNT(*) FROM UuDai WHERE maUD=?")) {
            p.setString(1, ma);
            
            try (ResultSet r = p.executeQuery()) {
                r.next();
                return r.getInt(1) > 0;
            }
        }
    }
    
    public boolean them(UuDai u) throws SQLException {
        return save(u, false);
    } 
    
    public boolean capNhat(UuDai u) throws SQLException {
        return save(u, true);
    }

    private boolean save(UuDai u, boolean update) throws SQLException {
        String q = update 
            ? "UPDATE UuDai SET tenUD=?,ngayBD=?,ngayKT=?,giaTri=?,moTa=?,tongSoLuong=?,trangThai=?,chietKhau=? WHERE maUD=?" 
            : "INSERT INTO UuDai(tenUD,ngayBD,ngayKT,giaTri,moTa,tongSoLuong,trangThai,chietKhau,maUD) VALUES(?,?,?,?,?,?,?,?,?)";
            
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement(q)) {
            if (update) {
                p.setString(1, u.getTenUD());
                p.setTimestamp(2, u.getNgayBD());
                p.setTimestamp(3, u.getNgayKT());
                p.setString(4, u.getGiaTri());
                p.setString(5, u.getMoTa());
                p.setInt(6, u.getTongSoLuong());
                p.setString(7, u.getTrangThai());
                p.setBigDecimal(8, u.getChietKhau());
                p.setString(9, u.getMaUD());
            } else {
                p.setString(1, u.getTenUD());
                p.setTimestamp(2, u.getNgayBD());
                p.setTimestamp(3, u.getNgayKT());
                p.setString(4, u.getGiaTri());
                p.setString(5, u.getMoTa());
                p.setInt(6, u.getTongSoLuong());
                p.setString(7, u.getTrangThai());
                p.setBigDecimal(8, u.getChietKhau());
                p.setString(9, u.getMaUD());
            }
            
            return p.executeUpdate() == 1;
        }
    }
}

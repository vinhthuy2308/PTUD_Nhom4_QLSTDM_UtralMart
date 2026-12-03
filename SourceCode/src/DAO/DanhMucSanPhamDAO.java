package DAO;

import ConnectDB.Connect; 
import Entity.DanhMucSanPham; 
import java.sql.*; 
import java.util.*; 
//import java.math.BigDecimal;

public class DanhMucSanPhamDAO { 
    public List<DanhMucSanPham> getAll() throws SQLException {
        List<DanhMucSanPham> a = new ArrayList<DanhMucSanPham>();
        
        try (Statement s = Connect.layKetNoi().createStatement();
             ResultSet r = s.executeQuery("SELECT maDM,tenDM,tyLeLoiNhuan,moTa,maThue FROM DanhMucSanPham ORDER BY tenDM")) {
            while (r.next()) 
                a.add(new DanhMucSanPham(r.getString(1), r.getString(2), r.getBigDecimal(3), r.getString(4), r.getString(5)));
        } 
        
        return a;
    } 

    public DanhMucSanPham timTheoMa(String ma) throws SQLException {
        for (DanhMucSanPham d : getAll()) 
            if (d.getMaDM().equals(ma)) 
                return d;
                
        return null;
    } 

    public boolean them(DanhMucSanPham d) throws SQLException {
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement("INSERT INTO DanhMucSanPham(maDM,tenDM,tyLeLoiNhuan,moTa,maThue) VALUES(?,?,?,?,?)")) {
            p.setString(1, d.getMaDM());
            p.setString(2, d.getTenDM());
            p.setBigDecimal(3, d.getTyLeLoiNhuan());
            p.setString(4, d.getMoTa());
            p.setString(5, d.getMaThue());
            
            return p.executeUpdate() == 1;
        }
    } 
}
package DAO;

import ConnectDB.Connect; 
import Entity.NhaCungCap; 
import java.sql.*; 
import java.util.*;

public class NhaCungCapDAO { 
    public List<NhaCungCap> getAll() throws SQLException {
        List<NhaCungCap> a = new ArrayList<NhaCungCap>();
        
        try (Statement s = Connect.layKetNoi().createStatement();
             ResultSet r = s.executeQuery("SELECT maNCC,tenNCC,soDienThoai,diaChi FROM NhaCungCap ORDER BY tenNCC")) {
            while (r.next()) 
                a.add(new NhaCungCap(r.getString(1), r.getString(2), r.getString(3), r.getString(4)));
        } 
        
        return a;
    } 

    public NhaCungCap timTheoMa(String ma) throws SQLException {
        for (NhaCungCap n : getAll()) 
            if (n.getMaNCC().equals(ma)) 
                return n;
                
        return null;
    } 

    public boolean them(NhaCungCap n) throws SQLException {
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement("INSERT INTO NhaCungCap(maNCC,tenNCC,soDienThoai,diaChi) VALUES(?,?,?,?)")) {
            p.setString(1, n.getMaNCC());
            p.setString(2, n.getTenNCC());
            p.setString(3, n.getSoDienThoai());
            p.setString(4, n.getDiaChi());
            
            return p.executeUpdate() == 1;
        }
    } 
}
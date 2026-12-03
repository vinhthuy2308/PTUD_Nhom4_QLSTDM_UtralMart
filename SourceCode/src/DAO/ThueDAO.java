package DAO;

import ConnectDB.Connect;
import Entity.Thue;
import java.sql.*;
import java.util.*;

public class ThueDAO {
    public List<Thue> getAll() throws SQLException {
        List<Thue> a = new ArrayList<Thue>();
        try (Statement s = Connect.layKetNoi().createStatement();
             ResultSet r = s.executeQuery("SELECT maThue,tenThue,phanTram FROM Thue ORDER BY tenThue")) {
            while (r.next()) a.add(new Thue(r.getString(1), r.getString(2), r.getBigDecimal(3)));
        }
        return a;
    }

    /** Danh sách các mức thuế chuẩn có trong CSDL, bỏ qua mã tách sinh bởi phiên bản cũ. */
    public List<Thue> getThueApDung() throws SQLException {
        khoiPhucMucThueChuanNeuCan();
        List<Thue> a = new ArrayList<Thue>();
        String sql = "SELECT maThue,tenThue,phanTram FROM Thue " +
                "WHERE phanTram IN (8,10) AND maThue NOT LIKE '%[_]DM%' ORDER BY phanTram,maThue";
        try (Statement s = Connect.layKetNoi().createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) a.add(new Thue(r.getString(1), r.getString(2), r.getBigDecimal(3)));
        }
        return a;
    }

    private void khoiPhucMucThueChuanNeuCan() throws SQLException {
        for (String rate : new String[]{"8", "10"}) {
            boolean found = false;
            try (PreparedStatement p = Connect.layKetNoi().prepareStatement(
                    "SELECT COUNT(*) FROM Thue WHERE phanTram=? AND maThue NOT LIKE '%[_]DM%'")) {
                p.setBigDecimal(1, new java.math.BigDecimal(rate));
                try (ResultSet r = p.executeQuery()) { if (r.next()) found = r.getInt(1) > 0; }
            }
            if (found) continue;

            String maClone = null, tenClone = null, maGoc = null;
            try (PreparedStatement p = Connect.layKetNoi().prepareStatement(
                    "SELECT TOP 1 maThue,tenThue FROM Thue WHERE phanTram=? AND maThue LIKE '%[_]DM%' ORDER BY maThue")) {
                p.setBigDecimal(1, new java.math.BigDecimal(rate));
                try (ResultSet r = p.executeQuery()) {
                    if (r.next()) { maClone = r.getString(1); tenClone = r.getString(2); }
                }
            }
            if (maClone == null) continue;
            int suffix = maClone.indexOf("_DM");
            if (suffix <= 0) continue;
            maGoc = maClone.substring(0, suffix);
            try (PreparedStatement p = Connect.layKetNoi().prepareStatement(
                    "UPDATE Thue SET tenThue=?,phanTram=? WHERE maThue=?")) {
                p.setString(1, tenClone);
                p.setBigDecimal(2, new java.math.BigDecimal(rate));
                p.setString(3, maGoc);
                p.executeUpdate();
            }
        }
    }

    public Thue timTheoMa(String ma) throws SQLException {
        for (Thue t : getAll()) if (t.getMaThue().equals(ma)) return t;
        return null;
    }

    public boolean them(Thue t) throws SQLException {
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement("INSERT INTO Thue(maThue,tenThue,phanTram) VALUES(?,?,?)")) {
            p.setString(1, t.getMaThue());
            p.setString(2, t.getTenThue());
            p.setBigDecimal(3, t.getPhanTram());
            return p.executeUpdate() == 1;
        }
    }

    public boolean ganThueChoDanhMuc(String maDM, String maThue) throws SQLException {
        try (PreparedStatement p = Connect.layKetNoi().prepareStatement(
                "UPDATE DanhMucSanPham SET maThue=? WHERE maDM=?")) {
            p.setString(1, maThue);
            p.setString(2, maDM);
            return p.executeUpdate() == 1;
        }
    }
}

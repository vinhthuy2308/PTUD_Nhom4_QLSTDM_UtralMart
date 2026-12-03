package Controller;

import DAO.UuDaiDAO; 
import Entity.UuDai; 
import java.sql.SQLException; 
import java.util.List;

public class UuDaiController {
    private final UuDaiDAO dao; 

    public UuDaiController() {
        this(new UuDaiDAO());
    } 

    public UuDaiController(UuDaiDAO d) {
        dao = d;
    } 

    public List<UuDai> getAll() throws SQLException {
        return dao.getAll();
    } 

    public List<UuDai> timKiem(String q) throws SQLException {
        return q == null || q.trim().isEmpty() ? getAll() : dao.timTheoTen(q.trim());
    } 

    public String phatSinhMaUD() throws SQLException {
        return dao.phatSinhMaUD();
    } 

    public void themUuDai(UuDai u) throws Exception {
        if (u.getTenUD() == null || u.getTenUD().trim().isEmpty()) 
            throw new IllegalArgumentException("Tên ưu đãi không được để trống.");
        
        if (u.getNgayBD() == null || u.getNgayKT() == null || u.getNgayBD().after(u.getNgayKT())) 
            throw new IllegalArgumentException("Khoảng thời gian ưu đãi không hợp lệ.");
        
        if (u.getTongSoLuong() < 0) 
            throw new IllegalArgumentException("Số lượng không được âm.");
        
        if (dao.kiemTraTrungMa(u.getMaUD())) 
            throw new IllegalArgumentException("Mã ưu đãi đã tồn tại.");
        
        if (!dao.them(u)) 
            throw new SQLException("Không thêm được ưu đãi.");
    } 

    public void capNhat(UuDai u) throws Exception {
        if (u.getTenUD() == null || u.getTenUD().trim().isEmpty()) 
            throw new IllegalArgumentException("Tên ưu đãi không được để trống.");
        
        if (u.getNgayBD() == null || u.getNgayKT() == null || u.getNgayBD().after(u.getNgayKT())) 
            throw new IllegalArgumentException("Khoảng thời gian ưu đãi không hợp lệ.");
        
        if (!dao.capNhat(u)) 
            throw new SQLException("Không cập nhật được ưu đãi.");
    } 

    public boolean kiemTraHieuLuc(String ma) throws SQLException {
        UuDai u = dao.timTheoMa(ma);
        return u != null && u.kiemTraHieuLuc();
    }

}

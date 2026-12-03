package Controller;

import DAO.SanPhamDAO; 
import Entity.SanPham; 
import Entity.DanhMucSanPham; 
import DAO.DanhMucSanPhamDAO; 
import DAO.ThueDAO;
import Entity.Thue;
import java.sql.SQLException; 
import java.math.BigDecimal; 
import java.util.List;

public class SanPhamController { 
    private final SanPhamDAO dao; 
    private final DanhMucSanPhamDAO danhMucDAO; 
    private final ThueDAO thueDAO = new ThueDAO();

    public SanPhamController() {
        this(
            new SanPhamDAO(),
            new DanhMucSanPhamDAO()
        );
    } 

    public SanPhamController(
        SanPhamDAO d,
        DanhMucSanPhamDAO dm
    ) {
        dao = d;
        danhMucDAO = dm;
    } 

    public String phatSinhMaSP() throws SQLException {
        return dao.phatSinhMaSP();
    } 

    public List<SanPham> getAll() throws SQLException {
        return dao.getAll();
    } 

    public List<SanPham> timKiem(String q) throws SQLException {
        return q == null || q.trim().isEmpty() ? getAll() : dao.timTheoTen(q.trim());
    } 

    public List<String[]> getDanhMuc() throws SQLException {
        return dao.getDanhMuc();
    } 

    public List<Thue> getThueApDung() throws SQLException {
        return thueDAO.getThueApDung();
    }

    public boolean ganThueChoDanhMuc(String maDM, String maThue) throws SQLException {
        if (maDM == null || maDM.trim().isEmpty() || maThue == null || maThue.trim().isEmpty())
            throw new IllegalArgumentException("Hãy chọn danh mục và mức thuế.");
        boolean taxExists = false;
        for (Thue t : thueDAO.getThueApDung()) {
            if (maThue.equals(t.getMaThue())) { taxExists = true; break; }
        }
        if (!taxExists) throw new IllegalArgumentException("Mã thuế không nằm trong danh sách thuế 8% hoặc 10%.");
        return thueDAO.ganThueChoDanhMuc(maDM, maThue);
    }

    public List<String[]> getNhaCungCap() throws SQLException {
        return dao.getNhaCungCap();
    } 

    public BigDecimal tinhGiaBan(BigDecimal giaNhap, String maDM) throws SQLException {
        if (giaNhap == null || giaNhap.signum() < 0) 
            throw new IllegalArgumentException("Đơn giá nhập không hợp lệ.");
        
        DanhMucSanPham dm = danhMucDAO.timTheoMa(maDM);
        
        if (dm == null || dm.getTyLeLoiNhuan() == null) 
            throw new IllegalArgumentException("Danh mục chưa khai báo tỷ lệ lợi nhuận.");
            
        return giaNhap.multiply(BigDecimal.ONE.add(dm.getTyLeLoiNhuan().movePointLeft(2))).setScale(0, java.math.RoundingMode.HALF_UP);
    } 

    public boolean themSanPham(SanPham s) throws Exception {
        validate(s);
        
        if (dao.kiemTraTrung(s.getMaSP(), s.getTenSP())) 
            throw new IllegalArgumentException("Mã hoặc tên sản phẩm đã tồn tại.");
            
        s.setGiaBan(tinhGiaBan(s.getDonGiaNhap(), s.getMaDM()));
        return dao.them(s);
    } 

    public boolean capNhat(SanPham s) throws Exception {
        validate(s);
        s.setGiaBan(tinhGiaBan(s.getDonGiaNhap(), s.getMaDM()));
        return dao.capNhat(s);
    } 

    private void validate(SanPham s) {
        if (s.getMaSP() == null || s.getMaSP().trim().isEmpty() || s.getTenSP() == null || s.getTenSP().trim().isEmpty()) 
            throw new IllegalArgumentException("Vui lòng nhập mã và tên sản phẩm.");
            
        if (s.getDonGiaNhap() == null || s.getDonGiaNhap().signum() <= 0) 
            throw new IllegalArgumentException("Giá nhập phải lớn hơn 0.");
            
        if (s.getSoLuongTon() < 0) 
            throw new IllegalArgumentException("Tồn kho không được âm.");
            
        if (s.getMaDM() == null || s.getMaNCC() == null) 
            throw new IllegalArgumentException("Vui lòng chọn danh mục và nhà cung cấp.");
    } 

    public boolean kiemTraTon(String ma, int sl) throws SQLException {
        return dao.kiemTraTon(ma, sl);
    } 

    public boolean giamTonKho(String ma, int sl) throws SQLException {
        return dao.giamTonKho(ma, sl);
    } 

    public boolean tangTonKho(String ma, int sl) throws SQLException {
        return dao.tangTonKho(ma, sl);
    } 
    
    public boolean capNhatDuongDanAnh(String maSP, String duongDanAnh)
            throws SQLException {
        return dao.capNhatDuongDanAnh(maSP, duongDanAnh);
    }
}

package DAO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ConnectDB.Connect;
import Entity.KhachHang;

public class KhachHangDAO {

    /** Sinh mã và thêm khách trong cùng giao dịch SQL Server. */
    public KhachHang themTuDong(String hoTen, String soDienThoai, String diaChi)
            throws SQLException {
        try (Connection con = Connect.moKetNoiMoi()) {
            con.setAutoCommit(false);
            try {
                // Khóa chung cho thao tác cấp số, kể cả khi nhiều máy cùng thêm khách.
                try (java.sql.CallableStatement lock = con.prepareCall(
                        "{? = call sys.sp_getapplock(?, ?, ?, ?)}")) {
                    lock.registerOutParameter(1, java.sql.Types.INTEGER);
                    lock.setString(2, "UltraMart_KhachHang_TaoMa");
                    lock.setString(3, "Exclusive");
                    lock.setString(4, "Transaction");
                    lock.setInt(5, 10000);
                    lock.execute();
                    if (lock.getInt(1) < 0)
                        throw new SQLException("Không cấp được mã khách hàng. Vui lòng thử lại.");
                }

                try (PreparedStatement check = con.prepareStatement(
                        "SELECT 1 FROM KhachHang WHERE soDienThoai = ?")) {
                    check.setString(1, soDienThoai);
                    try (ResultSet rs = check.executeQuery()) {
                        if (rs.next()) throw new IllegalArgumentException("Số điện thoại đã được đăng ký.");
                    }
                }

                int soThuTu = laySoThuTuTiepTheo(con);

                String ma = dinhDangMa(soDienThoai, soThuTu);
                KhachHang kh = new KhachHang(ma, hoTen, soDienThoai, diaChi);
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO KhachHang(maKH,hoTen,soDienThoai,diaChi,diemTichLuy,hangThe) VALUES(?,?,?,?,?,?)")) {
                    ps.setString(1, kh.getMaKH()); ps.setNString(2, kh.getHoTen());
                    ps.setString(3, kh.getSoDienThoai()); ps.setNString(4, kh.getDiaChi());
                    ps.setInt(5, 0); ps.setString(6, "DONG");
                    if (ps.executeUpdate() != 1) throw new SQLException("Không thêm được khách hàng.");
                }
                con.commit();
                return kh;
            } catch (SQLException | RuntimeException e) {
                try { con.rollback(); } catch (SQLException rollbackError) { e.addSuppressed(rollbackError); }
                throw e;
            }
        }
    }

    /** Đọc mã kế tiếp từ dữ liệu để hiển thị trên form; chưa thêm bản ghi. */
    public String taoMaMoi(String soDienThoai) throws SQLException {
        dinhDangMa(soDienThoai, 1); // Kiểm tra SĐT trước khi truy vấn.
        try (Connection con = Connect.moKetNoiMoi()) {
            return dinhDangMa(soDienThoai, laySoThuTuTiepTheo(con));
        }
    }

    private int laySoThuTuTiepTheo(Connection con) throws SQLException {
        String sql = "SELECT COALESCE(MAX(TRY_CONVERT(INT, RIGHT(maKH, 4))), 0) "
                + "FROM KhachHang WHERE LEN(maKH) = 10 "
                + "AND maKH LIKE 'KH[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]'";
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1) + 1;
        }
    }

    static String dinhDangMa(String soDienThoai, int soThuTu) {
        if (soDienThoai == null || !soDienThoai.matches("0[0-9]{9}"))
            throw new IllegalArgumentException("Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0.");
        if (soThuTu < 1 || soThuTu > 9999)
            throw new IllegalArgumentException("Đã hết phạm vi số thứ tự 4 chữ số. Cần mở rộng quy tắc mã.");
        return "KH" + soDienThoai.substring(6)
                + String.format(java.util.Locale.ROOT, "%04d", soThuTu);
    }

	 private KhachHang docKhachHang(ResultSet rs)
	            throws SQLException {

	        return new KhachHang(
	                rs.getString("maKH"),
	                rs.getString("hoTen"),
	                rs.getString("soDienThoai"),
	                rs.getString("diaChi"),
	                rs.getInt("diemTichLuy")
	        );
	    }
	 //Lấy toàn bộ khách hàng	
	 public List<KhachHang> layDanhSach() throws SQLException{
		 List<KhachHang> danhSach = new ArrayList<KhachHang>();
		 
		 String sql = 
				 "SELECT maKH, hoTen, soDienThoai, diaChi, diemTichLuy FROM KhachHang ORDER BY maKH";
		 try (
			 Connection con = Connect.moKetNoiMoi();
			 PreparedStatement ps = con.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()
		 ){
			 while (rs.next()) {
				 danhSach.add(docKhachHang(rs));
			 }
		 }
		 
		 return danhSach;
	 }
	 //Tìm khách hàng theo mã
	 public KhachHang timTheoMa(String maKH) throws SQLException{
		 String sql = "SELECT maKH, hoTen, soDienThoai, diaChi, diemTichLuy FROM KhachHang WHERE maKH = ?";
		 try(
				 Connection con = Connect.moKetNoiMoi();
				 PreparedStatement ps = con.prepareStatement(sql)
			){
			 ps.setString(1, maKH);
			 
			 try(ResultSet rs = ps.executeQuery()){
				 if(rs.next()) {
					 return docKhachHang(rs);
				 }
			 }
		 }
		 return null;
	 }
	 
	 //Tìm khách hàng theo số điện thoại
	 public KhachHang timTheoSoDienThoai(String soDienThoai)
	 	throws SQLException{
		 String sql = "SELECT maKH, hoTen, soDienThoai, diaChi, diemTichLuy FROM KhachHang WHERE soDienThoai = ?";
		 try(
				 Connection con = Connect.moKetNoiMoi();
				 PreparedStatement ps = con.prepareStatement(sql)
			){
			ps.setString(1, soDienThoai);
			
			try (ResultSet rs = ps.executeQuery()){
				if(rs.next()) {
					return docKhachHang(rs);
				}
			}
		 }
		 return null;
	 }
	 
	 //Thêm khách hàng mới 
	 public boolean them(KhachHang kh) throws SQLException{
		 String sql = 
				 "INSERT INTO KhachHang "
				 +"(maKH, hoTen, soDienThoai, diaChi, diemTichLuy, hangThe)"
				 +"VALUES (?, ?, ?, ?, ?, ?)";
		 try(
				 Connection con =  Connect.moKetNoiMoi();
				 PreparedStatement ps = con.prepareStatement(sql)
				 ){
			 	ps.setString(1, kh.getMaKH());
	           	ps.setNString(2, kh.getHoTen());
	            ps.setString(3, kh.getSoDienThoai());
	            ps.setNString(4, kh.getDiaChi());
	            ps.setInt(5, kh.getDiemTichLuy());
	            ps.setString(6, kh.getHangThe().name());

	            int soDong = ps.executeUpdate();

	            return soDong == 1;
		 }
	 }
	 
	 public boolean capNhatThongTin(KhachHang kh)
	            throws SQLException {

	        String sql =
	                "UPDATE KhachHang "
	                + "SET hoTen = ?, soDienThoai = ?, diaChi = ? "
	                + "WHERE maKH = ?";

	        try (
	            Connection con = Connect.moKetNoiMoi();
	            PreparedStatement ps = con.prepareStatement(sql)
	        ) {
	            ps.setNString(1, kh.getHoTen());
	            ps.setString(2, kh.getSoDienThoai());
	            ps.setNString(3, kh.getDiaChi());
	            ps.setString(4, kh.getMaKH());

	            int soDong = ps.executeUpdate();
	            return soDong == 1;
	        }
	    }
}




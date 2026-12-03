package Controller;

import java.sql.SQLException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import DAO.KhachHangDAO;
import Entity.KhachHang;

public class KhachHangController {
	private final KhachHangDAO khachHangDAO;

    public KhachHangController() {
        this.khachHangDAO = new KhachHangDAO();
    }
	// Lấy dánh sách khách hàng
    public List<KhachHang> layDanhSach() throws SQLException{
    	return khachHangDAO.layDanhSach();
    }
    
    //Tìm khách hàng theo mã
    //trả về null nếu không tim thấy
    public KhachHang timTheoMa(String maKH)
    	throws SQLException{
    	String ma = kiemTraBatBuoc(maKH, "Mã khách hàng").toUpperCase(Locale.ROOT);
    	return khachHangDAO.timTheoMa(ma);
    }
    
   
	//Tìm khách hàng theo số điện thoại
    //Trả về null nếu không tìm thấy
    public KhachHang timTheoSoDienThoai(String soDienThoai)
            throws SQLException {

        String sdt = kiemTraSoDienThoai(soDienThoai);

        return khachHangDAO.timTheoSoDienThoai(sdt);
    }
    
    public String taoMaKhachHang(String soDienThoai) throws SQLException {
        return khachHangDAO.taoMaMoi(kiemTraSoDienThoai(soDienThoai));
    }

    //Thêm khách hàng mới
    public KhachHang themKhachHang(String hoTen, String soDienThoai, String diaChi)
            throws SQLException {
        String ten = kiemTraBatBuoc(hoTen, "Họ tên");
        String sdt = kiemTraSoDienThoai(soDienThoai);
        String dc = kiemTraBatBuoc(diaChi, "Địa chỉ");

        // Entity kiểm tra dữ liệu trước khi DAO mở giao dịch.
        KhachHang duLieu = new KhachHang();
        duLieu.setHoTen(ten); duLieu.setSoDienThoai(sdt); duLieu.setDiaChi(dc);
        return khachHangDAO.themTuDong(duLieu.getHoTen(), duLieu.getSoDienThoai(), duLieu.getDiaChi());
    }

    // Giữ tương thích với mã gọi cũ; mã nhập từ giao diện không được sử dụng.
    @Deprecated
    public boolean themKhachHang(String maKH, String hoTen, String soDienThoai, String diaChi)
            throws SQLException {
        return themKhachHang(hoTen, soDienThoai, diaChi) != null;
    }

    //Cập nhật thông tin cá nhân
    public boolean capNhatKhachHang(
            String maKH,
            String hoTen,
            String soDienThoai,
            String diaChi) throws SQLException {

        String ma = kiemTraBatBuoc(maKH, "Mã khách hàng")
                .toUpperCase(Locale.ROOT);

        String ten = kiemTraBatBuoc(hoTen, "Họ tên");
        String sdt = kiemTraSoDienThoai(soDienThoai);
        String dc = kiemTraBatBuoc(diaChi, "Địa chỉ");

        KhachHang kh = khachHangDAO.timTheoMa(ma);

        if (kh == null) {
            throw new IllegalArgumentException(
                    "Khách hàng không tồn tại."
            );
        }

        KhachHang khTrungSDT =
                khachHangDAO.timTheoSoDienThoai(sdt);

        // Khách được giữ SĐT của chính mình,
        // nhưng không được lấy SĐT của khách khác.
        if (khTrungSDT != null
                && !khTrungSDT.getMaKH().equals(ma)) {

            throw new IllegalArgumentException(
                    "Số điện thoại đã thuộc về khách hàng khác."
            );
        }

        kh.setHoTen(ten);
        kh.setSoDienThoai(sdt);
        kh.setDiaChi(dc);

        // DAO chỉ cập nhật tên, SĐT và địa chỉ.
        // Điểm và hạng thẻ được giữ nguyên.
        return khachHangDAO.capNhatThongTin(kh);
    }
    
    //Tìm theo mã, tên hoặc số điện thoại
 // Từ khóa rỗng sẽ trả về toàn bộ danh sách.
    public List<KhachHang> timKiem(String tuKhoa)
            throws SQLException {

        String tuKhoaChuanHoa = chuanHoaTimKiem(tuKhoa);

        List<KhachHang> danhSach =
                khachHangDAO.layDanhSach();

        List<KhachHang> ketQua = new ArrayList<>();

        for (KhachHang kh : danhSach) {
            boolean khopMa = chuanHoaTimKiem(kh.getMaKH())
                    .contains(tuKhoaChuanHoa);

            boolean khopTen = chuanHoaTimKiem(kh.getHoTen())
                    .contains(tuKhoaChuanHoa);

            boolean khopSDT =
                    chuanHoaTimKiem(kh.getSoDienThoai())
                    .contains(tuKhoaChuanHoa);

            if (khopMa || khopTen || khopSDT) {
                ketQua.add(kh);
            }
        }

        return ketQua;
    }
    
    //---Hàm hỗ trợ ---
    private String kiemTraBatBuoc(String giaTri, String tenTruong) {
		if(giaTri == null || giaTri.trim().isEmpty()) {
			throw new IllegalArgumentException(tenTruong + " không được để trống.");
		}
		return giaTri.trim();
	}
    
    private String kiemTraSoDienThoai(String soDienThoai) {
        String sdt = kiemTraBatBuoc(
                soDienThoai,
                "Số điện thoại"
        );

        if (!sdt.matches("0\\d{9}")) {
            throw new IllegalArgumentException(
                    "Số điện thoại phải gồm 10 chữ số, "
                    + "bắt đầu bằng 0."
            );
        }

        return sdt;
    }
    
    // Hỗ trợ tìm tên không dấu và không phân biệt hoa thường.
    private String chuanHoaTimKiem(String giaTri) {
        if (giaTri == null) {
            return "";
        }

        return Normalizer.normalize(
                    giaTri.trim(),
                    Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
    }
}

package Entity;

public class KhachHang {
	private String maKH;
	private String hoTen;
	private String soDienThoai;
	private String diaChi;
	private int diemTichLuy;
	private HANGTHE hangThe;
	
//Constructor
	// Constructor mặc định
    public KhachHang() {
        this.diemTichLuy = 0;
        this.hangThe = HANGTHE.DONG;
    }
 // Constructor tạo khách hàng mới
    public KhachHang(String maKH, String hoTen,
            String soDienThoai, String diaChi) {

        this(maKH, hoTen, soDienThoai, diaChi, 0);
    }
	
	public KhachHang(
            String maKH,
            String hoTen,
            String soDienThoai,
            String diaChi,
            int diemTichLuy) {
        setMaKH(maKH);
        setHoTen(hoTen);
        setSoDienThoai(soDienThoai);
        setDiaChi(diaChi);
        setDiemTichLuy(diemTichLuy);
    }
	

//Getter
	public String getMaKH() {
		return maKH;
	}
	
	public String getHoTen() {
		return hoTen;
	}
	public String getSoDienThoai() {
		return soDienThoai;
	}
	public String getDiaChi() {
		return diaChi;
	}
	public int getDiemTichLuy() {
		return diemTichLuy;
	}
	public HANGTHE getHangThe() {
		return hangThe;
	}
	
	
	
//Setter
	public void setMaKH(String maKH) {
        if (maKH == null || !maKH.trim().matches("KH\\d{8}")) {
            throw new IllegalArgumentException(
                "Mã khách hàng phải gồm KH và 8 chữ số."
            );
        }

        String maMoi = maKH.trim();

        // Cho phép gán ban đầu nhưng không đổi sang mã khác.
        if (this.maKH != null && !this.maKH.equals(maMoi)) {
            throw new IllegalArgumentException(
                "Không được thay đổi mã khách hàng."
            );
        }

        this.maKH = maMoi;
    }

    public void setHoTen(String hoTen) {
        if (hoTen == null || hoTen.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Họ tên không được để trống."
            );
        }

        String ten = hoTen.trim().replaceAll("\\s+", " ");

        if (ten.length() > 100) {
            throw new IllegalArgumentException(
                "Họ tên không được vượt quá 100 ký tự."
            );
        }

        this.hoTen = ten;
    }

    public void setSoDienThoai(String soDienThoai) {
        if (soDienThoai == null
                || !soDienThoai.trim().matches("0\\d{9}")) {

            throw new IllegalArgumentException(
                "Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0."
            );
        }

        this.soDienThoai = soDienThoai.trim();
    }
	
    public void setDiaChi(String diaChi) {
        if (diaChi == null || diaChi.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Địa chỉ không được để trống."
            );
        }

        if (diaChi.trim().length() > 255) {
            throw new IllegalArgumentException(
                "Địa chỉ không được vượt quá 255 ký tự."
            );
        }

        this.diaChi = diaChi.trim();
    }
	
    // Dùng khi hệ thống nạp hoặc cập nhật điểm.
    public void setDiemTichLuy(int diemTichLuy) {
        if (diemTichLuy < 0) {
            throw new IllegalArgumentException(
                "Điểm tích lũy không được âm."
            );
        }

        this.diemTichLuy = diemTichLuy;
        capNhatHangThe();
    }
    
    public int tinhDiemTichLuy(double tongTienHD) {
    	if(!Double.isFinite(tongTienHD) || tongTienHD < 0) {
    		throw new IllegalArgumentException("Tổng tiền hóa đơn phải là số hợp lệ và không âm");
    		
    	}
    	
    	double diem = Math.floor(tongTienHD / 100_000 );
    	
    	if(diem > Integer.MAX_VALUE) {
    		throw new IllegalArgumentException("Điểm của hóa đơn vượt giới hạn cho phép.");
    	}
    	
    	return (int) diem;
    }
    
 // Hệ thống gọi sau khi hóa đơn thanh toán thành công.
    public void congDiem(int diemCong) {
        if (diemCong < 0) {
            throw new IllegalArgumentException(
                "Điểm cộng không được âm."
            );
        }

        long diemMoi = (long) this.diemTichLuy + diemCong;

        if (diemMoi > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                "Điểm tích lũy vượt giới hạn cho phép."
            );
        }

        setDiemTichLuy((int) diemMoi);
    }
    
 // Tự xác định hạng thẻ theo điểm trong báo cáo.
    private void capNhatHangThe() {
        if (diemTichLuy >= 1000) {
            hangThe = HANGTHE.KIMCUONG;
        } else if (diemTichLuy >= 500) {
            hangThe = HANGTHE.VANG;
        } else if (diemTichLuy >= 200) {
            hangThe = HANGTHE.BAC;
        } else {
            hangThe = HANGTHE.DONG;
        }
    }
    
    @Override
    public String toString() {
        return "KhachHang{" +
                "maKH='" + maKH + '\'' +
                ", hoTen='" + hoTen + '\'' +
                ", soDienThoai='" + soDienThoai + '\'' +
                ", diaChi='" + diaChi + '\'' +
                ", diemTichLuy=" + diemTichLuy +
                ", hangThe=" + hangThe +
                '}';
    }
	
	
}

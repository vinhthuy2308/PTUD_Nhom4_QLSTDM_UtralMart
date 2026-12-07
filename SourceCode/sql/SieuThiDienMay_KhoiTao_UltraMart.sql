-- Khởi tạo cơ sở dữ liệu UltraMart cho dự án PTUD_Nhom4.
-- Tạo 22 bảng và dữ liệu mẫu trong QL_SieuThiDienMay.
-- Chạy toàn bộ file bằng SQL Server Management Studio trên cơ sở dữ liệu mới hoặc trống.
-- Ba vai trò demo được nạp trong phần INSERT dbo.TaiKhoan.
-- Các truy vấn SELECT cuối file dùng để kiểm tra kết quả khởi tạo.

USE [master];
GO
IF DB_ID(N'QL_SieuThiDienMay') IS NULL
    EXEC(N'CREATE DATABASE [QL_SieuThiDienMay]');
GO
USE [QL_SieuThiDienMay];
GO
SET NOCOUNT ON;
SET XACT_ABORT ON;

IF DB_NAME() <> N'QL_SieuThiDienMay'
    THROW 50001, N'Không thể chọn đúng database để khởi tạo.', 1;
IF EXISTS (SELECT 1 FROM sys.tables WHERE is_ms_shipped = 0)
    THROW 50002, N'Database đã có bảng. Chỉ chạy file này trên database trống.', 1;

BEGIN TRY
    BEGIN TRANSACTION;

-- 1. TẠO BẢNG VÀ CHỈ MỤC

CREATE TABLE dbo.NhanVien (
maNV VARCHAR(50) PRIMARY KEY,
hoTen NVARCHAR(100) NOT NULL,
ngaySinh DATE,
ngayVaoLam DATE NOT NULL CONSTRAINT DF_NhanVien_NgayVaoLam DEFAULT (CONVERT(DATE, GETDATE())),
soDienThoai VARCHAR(20),
email VARCHAR(100),
trangThai BIT,
diaChi NVARCHAR(255),
gioiTinh BIT
);

-- Bảng mẫu ca
CREATE TABLE dbo.MauCaLam (
maLoaiCa CHAR(1) PRIMARY KEY,
tenCa NVARCHAR(50) NOT NULL,
gioBatDau TIME NOT NULL,
gioKetThuc TIME NOT NULL,
CONSTRAINT CK_MauCaLam_Loai CHECK (maLoaiCa IN ('A', 'B', 'C')),
CONSTRAINT CK_MauCaLam_Gio CHECK (gioBatDau < gioKetThuc)
);

-- Bảng ca làm thực tế
CREATE TABLE dbo.CaLam (
maCa VARCHAR(9) PRIMARY KEY,
ngay DATE NOT NULL,
maLoaiCa CHAR(1) NOT NULL,
tenCa NVARCHAR(50) NOT NULL,
gioBatDau TIME NOT NULL,
gioKetThuc TIME NOT NULL,
CONSTRAINT UQ_CaLam_Ngay_Loai UNIQUE (ngay, maLoaiCa),
CONSTRAINT FK_CaLam_MauCaLam FOREIGN KEY (maLoaiCa) REFERENCES dbo.MauCaLam(maLoaiCa),
CONSTRAINT CK_CaLam_Gio CHECK (gioBatDau < gioKetThuc)
);

CREATE TABLE dbo.KhachHang (
maKH VARCHAR(50) PRIMARY KEY,
hoTen NVARCHAR(100) NOT NULL,
soDienThoai VARCHAR(20),
diaChi NVARCHAR(255),
diemTichLuy INT DEFAULT 0,
hangThe VARCHAR(50) -- Enum: DONG, BAC, VANG, KIMCUONG
);

CREATE TABLE dbo.UuDai (
    maUD VARCHAR(50) NOT NULL PRIMARY KEY,
    tenUD NVARCHAR(255) NOT NULL,
    loaiUuDai VARCHAR(20) NOT NULL,
    giaTri DECIMAL(18,2) NOT NULL,
    ngayBD DATETIME2(0) NOT NULL,
    ngayKT DATETIME2(0) NOT NULL,
    giaTriHoaDonToiThieu DECIMAL(18,2) NOT NULL DEFAULT (0),
    chiDanhChoThanhVien BIT NOT NULL DEFAULT (0),
    tongSoLuong INT NOT NULL,
    soLuotDaDung INT NOT NULL DEFAULT (0),
    trangThai VARCHAR(20) NOT NULL DEFAULT ('HOAT_DONG'),
    moTa NVARCHAR(1000) NULL,
    phamVi VARCHAR(20) NOT NULL CONSTRAINT DF_UD_PhamVi DEFAULT('HOA_DON'),
    giamToiDa DECIMAL(18,2) NOT NULL CONSTRAINT DF_UD_Tran DEFAULT(0),
    soLuongToiThieu INT NOT NULL CONSTRAINT DF_UD_SoLuong DEFAULT(1),
    luotToiDaMoiKhach INT NOT NULL CONSTRAINT DF_UD_LuotKhach DEFAULT(0),
    choKetHop BIT NOT NULL CONSTRAINT DF_UD_KetHop DEFAULT(0),
    khongGioiHanLuot BIT NOT NULL CONSTRAINT DF_UD_VoHan DEFAULT(0),
    CONSTRAINT CK_UD_MoRong CHECK (phamVi IN ('HOA_DON','SAN_PHAM','DANH_MUC')
        AND giamToiDa>=0 AND soLuongToiThieu>=1 AND luotToiDaMoiKhach>=0),
    CONSTRAINT CK_UuDai_Loai CHECK (loaiUuDai IN ('GIAM_PHAN_TRAM','GIAM_TIEN')),
    CONSTRAINT CK_UuDai_GiaTri CHECK (giaTri > 0 AND (loaiUuDai = 'GIAM_TIEN' OR giaTri <= 100)),
    CONSTRAINT CK_UuDai_Ngay CHECK (ngayKT > ngayBD),
    CONSTRAINT CK_UuDai_ToiThieu CHECK (giaTriHoaDonToiThieu >= 0),
    CONSTRAINT CK_UuDai_Luot CHECK (tongSoLuong >= 0 AND soLuotDaDung >= 0 AND soLuotDaDung <= tongSoLuong),
    CONSTRAINT CK_UuDai_TrangThai CHECK (trangThai IN ('HOAT_DONG','TAM_NGUNG'))
);

CREATE TABLE dbo.Thue (
maThue VARCHAR(50) PRIMARY KEY,
tenThue NVARCHAR(100),
phanTram DECIMAL(5,2)
);

CREATE TABLE dbo.NhaCungCap (
maNCC VARCHAR(50) PRIMARY KEY,
tenNCC NVARCHAR(255) NOT NULL,
soDienThoai VARCHAR(20),
diaChi NVARCHAR(255),
dangHopTac BIT NOT NULL CONSTRAINT DF_NhaCungCap_dangHopTac DEFAULT (1)
);

CREATE TABLE dbo.DanhMucSanPham (
maDM VARCHAR(50) PRIMARY KEY,
tenDM NVARCHAR(100) NOT NULL,
tyLeLoiNhuan DECIMAL(5,2),
moTa NVARCHAR(255),
maThue VARCHAR(50),
CONSTRAINT FK_DanhMucSanPham_Thue FOREIGN KEY (maThue) REFERENCES dbo.Thue(maThue)
);

-- Các bảng phụ thuộc có khóa ngoại.
CREATE TABLE dbo.TaiKhoan (
tenDangNhap VARCHAR(50) PRIMARY KEY,
matKhau VARCHAR(255) NOT NULL,
matKhauHash CHAR(64) NULL,
vaiTro VARCHAR(50), -- Enum: NHAN_VIEN_QUAN_LY, NHAN_VIEN_BAN_HANG, NHAN_VIEN_CSKH
maNV VARCHAR(50) UNIQUE,
trangThai NVARCHAR(30) NOT NULL CONSTRAINT DF_TaiKhoan_TrangThai DEFAULT (N'Hoạt động'),
CONSTRAINT FK_TaiKhoan_NhanVien FOREIGN KEY (maNV) REFERENCES dbo.NhanVien(maNV)
);

CREATE TABLE dbo.PhanCongCaTruc (
maPhanCong VARCHAR(50) NOT NULL,
maNV VARCHAR(50) NOT NULL,
maCa VARCHAR(9) NOT NULL,
ngayTruc DATE NOT NULL,
CONSTRAINT PK_PhanCongCaTruc PRIMARY KEY (maPhanCong),
CONSTRAINT UQ_PhanCongCaTruc_NhanVien_Ngay UNIQUE (maNV, ngayTruc),
CONSTRAINT FK_PhanCongCaTruc_NhanVien FOREIGN KEY (maNV) REFERENCES dbo.NhanVien(maNV),
CONSTRAINT FK_PhanCongCaTruc_CaLam FOREIGN KEY (maCa) REFERENCES dbo.CaLam(maCa)
);

CREATE TABLE dbo.SanPham (
maSP VARCHAR(50) PRIMARY KEY,
tenSP NVARCHAR(255) NOT NULL,
donGiaNhap DECIMAL(18,2),
soLuongTon INT,
thongSoKyThuat NVARCHAR(255),
trangThaiSanPham BIT,
giaBan DECIMAL(18,2),
duongDanAnh NVARCHAR(500) NULL,
quanLySerial BIT NOT NULL DEFAULT (0),
maDM VARCHAR(50),
maNCC VARCHAR(50),
CONSTRAINT FK_SanPham_DanhMuc FOREIGN KEY (maDM) REFERENCES dbo.DanhMucSanPham(maDM),
CONSTRAINT FK_SanPham_NhaCungCap FOREIGN KEY (maNCC) REFERENCES dbo.NhaCungCap(maNCC)
);

CREATE TABLE dbo.HoaDon (
hanGiuHang DATETIME2(0) NULL,
maHD VARCHAR(50) PRIMARY KEY,
giaDaGomVat BIT NOT NULL CONSTRAINT DF_HoaDon_GiaDaGomVat DEFAULT (1),
loaiUuDaiLucLap VARCHAR(20) NULL,
giamToiDaUuDaiLucLap DECIMAL(18,2) NOT NULL CONSTRAINT DF_HD_TranUD DEFAULT(0),
tenUuDaiLucLap NVARCHAR(255) NULL,
giaTriUuDaiLucLap DECIMAL(18,2) NULL,
thueSauChietKhau BIT NOT NULL CONSTRAINT DF_HoaDon_ThueSauChietKhau DEFAULT(0),
ngayLap DATETIME,
phuongThucTT NVARCHAR(255),
trangThai NVARCHAR(50),
tongTien DECIMAL(18,2),
tienKhachTra DECIMAL(18,2),
tienDatCoc DECIMAL(18,2),
maNV VARCHAR(50),
maKH VARCHAR(50),
maUD VARCHAR(50),
CONSTRAINT FK_HoaDon_NhanVien FOREIGN KEY (maNV) REFERENCES dbo.NhanVien(maNV),
CONSTRAINT FK_HoaDon_KhachHang FOREIGN KEY (maKH) REFERENCES dbo.KhachHang(maKH),
CONSTRAINT FK_HoaDon_UuDai FOREIGN KEY (maUD) REFERENCES dbo.UuDai(maUD)
);

CREATE INDEX IX_HoaDon_HanGiuHang ON dbo.HoaDon(trangThai,hanGiuHang);

CREATE TABLE dbo.GiaoDichDatCoc (
    maHD VARCHAR(50) NOT NULL REFERENCES dbo.HoaDon(maHD),
    loai VARCHAR(12) NOT NULL CHECK (loai IN ('NHAN_COC','THU_CON_LAI','HOAN_COC')),
    soTien DECIMAL(18,2) NOT NULL CHECK (soTien > 0),
    phuongThuc NVARCHAR(30) NOT NULL CHECK (phuongThuc IN (N'Tiền mặt',N'Chuyển khoản')),
    thamChieu NVARCHAR(100) NULL,
    maNV VARCHAR(50) NOT NULL REFERENCES dbo.NhanVien(maNV),
    thoiDiem DATETIME2(0) NOT NULL DEFAULT SYSDATETIME(),
    PRIMARY KEY (maHD,loai)
);

CREATE TABLE dbo.ChiTietHoaDon (
maHD VARCHAR(50) NOT NULL,
maSP VARCHAR(50) NOT NULL,
soLuong INT NOT NULL,
donGia DECIMAL(18,2),
thanhTien DECIMAL(18,2),
phanTramThue DECIMAL(5,2),
tienThue DECIMAL(18,2),
tienChietKhau DECIMAL(18,2),
thuTuDong INT NOT NULL,
maUuDaiSanPham VARCHAR(50) NULL,
tenUuDaiSanPham NVARCHAR(255) NULL,
loaiUuDaiSanPham VARCHAR(20) NULL,
giaTriUuDaiSanPham DECIMAL(18,2) NULL,
giamToiDaUuDaiSanPham DECIMAL(18,2) NOT NULL CONSTRAINT DF_CT_TranUD DEFAULT(0),
CONSTRAINT FK_CT_UuDaiSP FOREIGN KEY(maUuDaiSanPham) REFERENCES dbo.UuDai(maUD),
CONSTRAINT CK_CT_UuDaiSP CHECK (giamToiDaUuDaiSanPham>=0 AND
    ((maUuDaiSanPham IS NULL AND loaiUuDaiSanPham IS NULL AND giaTriUuDaiSanPham IS NULL)
     OR (maUuDaiSanPham IS NOT NULL AND loaiUuDaiSanPham IS NOT NULL AND giaTriUuDaiSanPham IS NOT NULL
         AND loaiUuDaiSanPham IN('GIAM_PHAN_TRAM','GIAM_TIEN') AND giaTriUuDaiSanPham>0
         AND (loaiUuDaiSanPham='GIAM_TIEN' OR giaTriUuDaiSanPham<=100)))),
PRIMARY KEY (maHD, maSP),
CONSTRAINT FK_CTHD_HoaDon FOREIGN KEY (maHD) REFERENCES dbo.HoaDon(maHD),
CONSTRAINT FK_CTHD_SanPham FOREIGN KEY (maSP) REFERENCES dbo.SanPham(maSP)
);

-- UC007: mỗi phiếu có thể chứa hàng khách trả và hàng giao thay thế.
CREATE TABLE dbo.PhieuDoiTra (
maPhieu VARCHAR(50) PRIMARY KEY,
ngayLap DATETIME,
lyDo NVARCHAR(1000),
tongTienHoan DECIMAL(18,2),
maHD VARCHAR(50),
maNV VARCHAR(50),
phiDoiTra DECIMAL(18,2) NOT NULL CONSTRAINT DF_UC007_PhiDoiTra DEFAULT (0),
loiKyThuat BIT NULL, -- 1: lỗi kỹ thuật; 0: đổi ý; NULL: chưa rõ ở lịch sử cũ
tyLePhiDoiTra DECIMAL(18,10) NOT NULL DEFAULT(10),
CONSTRAINT FK_PhieuDoiTra_HoaDon FOREIGN KEY (maHD) REFERENCES dbo.HoaDon(maHD),
CONSTRAINT FK_PhieuDoiTra_NhanVien FOREIGN KEY (maNV) REFERENCES dbo.NhanVien(maNV),
CONSTRAINT CK_UC007_PhiDoiTra CHECK (phiDoiTra >= 0)
);

CREATE TABLE dbo.ChiTietDoiTra (
maPhieu VARCHAR(50) NOT NULL,
maSP VARCHAR(50) NOT NULL,
soLuong INT NOT NULL,
donGia DECIMAL(18,2),
thanhTien DECIMAL(18,2),
hinhThuc VARCHAR(50) NOT NULL, -- TRA_HANG: hàng trả; DOI_HANG: hàng nhận thay thế
CONSTRAINT PK_ChiTietDoiTra PRIMARY KEY (maPhieu, maSP, hinhThuc),
CONSTRAINT FK_CTDT_PhieuDoiTra FOREIGN KEY (maPhieu) REFERENCES dbo.PhieuDoiTra(maPhieu),
CONSTRAINT FK_CTDT_SanPham FOREIGN KEY (maSP) REFERENCES dbo.SanPham(maSP),
CONSTRAINT CK_UC007_SoLuong CHECK (soLuong > 0),
CONSTRAINT CK_UC007_DonGia CHECK (donGia >= 0),
CONSTRAINT CK_UC007_ThanhTien CHECK (thanhTien >= 0),
CONSTRAINT CK_UC007_HinhThuc CHECK (hinhThuc IN ('TRA_HANG', 'DOI_HANG'))
);

CREATE TABLE dbo.SerialGiaoDoiTra (
    maPhieu VARCHAR(50) NOT NULL,
    maSP VARCHAR(50) NOT NULL,
    hinhThuc VARCHAR(50) NOT NULL CONSTRAINT DF_SerialGiaoDoiTra_HinhThuc DEFAULT ('DOI_HANG'),
    soSerial NVARCHAR(100) NOT NULL,
    CONSTRAINT PK_SerialGiaoDoiTra PRIMARY KEY (maSP, soSerial),
    CONSTRAINT FK_SerialGiaoDoiTra_ChiTiet FOREIGN KEY (maPhieu, maSP, hinhThuc)
        REFERENCES dbo.ChiTietDoiTra (maPhieu, maSP, hinhThuc),
    CONSTRAINT CK_SerialGiaoDoiTra_HinhThuc CHECK (hinhThuc = 'DOI_HANG'),
    CONSTRAINT CK_SerialGiaoDoiTra_KhongRong CHECK (LEN(TRIM(soSerial)) > 0)
);
CREATE INDEX IX_SerialGiaoDoiTra_Phieu ON dbo.SerialGiaoDoiTra(maPhieu);

CREATE TABLE dbo.ChiTietHoaDonSerial (
    maHD VARCHAR(50) NOT NULL,
    maSP VARCHAR(50) NOT NULL,
    soSerial NVARCHAR(100) NOT NULL,
    maPhieu VARCHAR(50) NULL,
    CONSTRAINT FK_Serial_PhieuDoiTra FOREIGN KEY (maPhieu) REFERENCES dbo.PhieuDoiTra(maPhieu),
    CONSTRAINT PK_ChiTietHoaDonSerial PRIMARY KEY (maHD, maSP, soSerial),
    CONSTRAINT FK_Serial_ChiTietHoaDon FOREIGN KEY (maHD, maSP)
        REFERENCES dbo.ChiTietHoaDon(maHD, maSP),
    CONSTRAINT CK_Serial_KhongRong CHECK (LEN(LTRIM(RTRIM(soSerial))) > 0)
);
CREATE INDEX IX_Serial_TraCuu ON dbo.ChiTietHoaDonSerial(maSP, soSerial);

CREATE INDEX IX_UC007_PhieuDoiTra_MaHD
ON dbo.PhieuDoiTra(maHD, ngayLap);





-- Liên kết điều kiện và ghi nhận lượt dùng ưu đãi.
CREATE TABLE dbo.UuDai_SanPham (
            maUD VARCHAR(50) NOT NULL,maSP VARCHAR(50) NOT NULL,
            CONSTRAINT PK_UD_SP PRIMARY KEY(maUD,maSP),
            CONSTRAINT FK_UDSP_UD FOREIGN KEY(maUD) REFERENCES dbo.UuDai(maUD),
            CONSTRAINT FK_UDSP_SP FOREIGN KEY(maSP) REFERENCES dbo.SanPham(maSP)
        );

CREATE TABLE dbo.UuDai_DanhMuc (
            maUD VARCHAR(50) NOT NULL,maDM VARCHAR(50) NOT NULL,
            CONSTRAINT PK_UD_DM PRIMARY KEY(maUD,maDM),
            CONSTRAINT FK_UDDM_UD FOREIGN KEY(maUD) REFERENCES dbo.UuDai(maUD),
            CONSTRAINT FK_UDDM_DM FOREIGN KEY(maDM) REFERENCES dbo.DanhMucSanPham(maDM)
        );

CREATE TABLE dbo.UuDai_HangThe (
            maUD VARCHAR(50) NOT NULL,hangThe VARCHAR(50) NOT NULL,
            CONSTRAINT PK_UD_HT PRIMARY KEY(maUD,hangThe),
            CONSTRAINT FK_UDHT_UD FOREIGN KEY(maUD) REFERENCES dbo.UuDai(maUD),
            CONSTRAINT CK_UDHT CHECK(hangThe IN('DONG','BAC','VANG','KIMCUONG'))
        );

CREATE TABLE dbo.HoaDon_UuDai (
            maHD VARCHAR(50) NOT NULL,maUD VARCHAR(50) NOT NULL,maKH VARCHAR(50) NULL,
            CONSTRAINT PK_HD_UD PRIMARY KEY(maHD,maUD),
            CONSTRAINT FK_HDUD_HD FOREIGN KEY(maHD) REFERENCES dbo.HoaDon(maHD),
            CONSTRAINT FK_HDUD_UD FOREIGN KEY(maUD) REFERENCES dbo.UuDai(maUD),
            CONSTRAINT FK_HDUD_KH FOREIGN KEY(maKH) REFERENCES dbo.KhachHang(maKH)
        );
CREATE INDEX IX_HDUD_Khach ON dbo.HoaDon_UuDai(maKH,maUD);

-- 2. DỮ LIỆU MẪU
-- Giá bán sản phẩm = giá nhập × (1 + lợi nhuận%/100) × (1 + VAT%/100), làm tròn đến đồng.
-- Đơn giá hóa đơn là ảnh chụp giá tại lúc bán, có thể khác giá bán hiện tại.
-- Tất cả hóa đơn mẫu dùng giá đã gồm VAT, thuế tách trước ưu đãi, giaDaGomVat=1.
-- Tồn kho và điểm khách hàng là số dư mẫu, không phải nhật ký nhập/xuất kho.
-- Thuế 8%/10% dùng làm cấu hình minh họa kiểm thử theo danh mục.
-- Tài khoản đăng nhập bằng mã NV; mật khẩu <mã NV>@123, lưu SHA-256.


INSERT INTO NhanVien (maNV, hoTen, ngaySinh, ngayVaoLam, soDienThoai, email, trangThai, diaChi, gioiTinh) VALUES
('NV240001', N'Phạm Nguyễn Vịnh Thụy', '2002-03-15', '2024-01-15', '0901234567', 'vinhthuy@ultramart.vn', 1, N'Quận 1, TP.HCM', 0),
('NV260002', N'Phạm Thị My', '2001-07-22', '2026-02-01', '0912345678', 'thimyo@ultramart.vn', 1, N'Quận 3, TP.HCM', 1),
('NV260001', N'Đào Thị Thanh Loan', '2000-11-09', '2026-01-10', '0934567890', 'thanhloan@ultramart.vn', 1, N'Gò Vấp, TP.HCM', 1),
('NV250001', N'Trần Huỳnh Trân', '1999-01-30', '2025-05-20', '0987654321', 'huynhtran@ultramart.vn', 1, N'Tân Bình, TP.HCM', 1);


INSERT INTO MauCaLam (maLoaiCa, tenCa, gioBatDau, gioKetThuc) VALUES
('A', N'Ca sáng', '07:30', '12:00'),
('B', N'Ca chiều', '12:00', '17:00'),
('C', N'Ca tối', '17:00', '22:00');


INSERT INTO CaLam (maCa, ngay, maLoaiCa, tenCa, gioBatDau, gioKetThuc) VALUES
('CA261023A', '2026-10-23', 'A', N'Ca sáng', '07:30', '12:00'),
('CA261023B', '2026-10-23', 'B', N'Ca chiều', '12:00', '17:00'),
('CA261023C', '2026-10-23', 'C', N'Ca tối', '17:00', '22:00');


INSERT INTO PhanCongCaTruc (maPhanCong, maNV, maCa, ngayTruc) VALUES
('PC000001', 'NV260001', 'CA261023A', '2026-10-23'),
('PC000002', 'NV260002', 'CA261023B', '2026-10-23'),
('PC000003', 'NV250001', 'CA261023B', '2026-10-23'),
('PC000004', 'NV240001', 'CA261023C', '2026-10-23');


INSERT INTO KhachHang (maKH, hoTen, soDienThoai, diaChi, diemTichLuy, hangThe) VALUES
('KH45670001', N'Nguyễn Thị Lan', '0901234567', N'Quận 1, TP.HCM', 120, 'DONG'),
('KH56780002', N'Trần Văn Hùng', '0912345678', N'Quận 7, TP.HCM', 250, 'DONG'),
('KH78900003', N'Lê Hoàng Phúc', '0934567890', N'Thủ Đức, TP.HCM', 650, 'BAC'),
('KH43210004', N'Phạm Thu Hà', '0987654321', N'Bình Thạnh, TP.HCM', 1200, 'VANG'),
('KH11220005', N'Võ Thanh Tâm', '0909871122', N'Tân Phú, TP.HCM', 80, 'DONG');


INSERT INTO dbo.UuDai (maUD, tenUD, loaiUuDai, giaTri, ngayBD, ngayKT, giaTriHoaDonToiThieu, chiDanhChoThanhVien, tongSoLuong, soLuotDaDung, trangThai, moTa) VALUES
(N'UD2026001', N'Ưu đãi thành viên 5%', N'GIAM_PHAN_TRAM', 5.00, N'2026-01-01', N'2027-01-01T00:00:00', 0, 1, 500, 2, N'HOAT_DONG', N'Áp dụng toàn bộ sản phẩm. Yêu cầu khách hàng đã đăng ký.'),
(N'UD2026002', N'Ưu đãi tháng 10', N'GIAM_PHAN_TRAM', 10.00, N'2026-10-01', N'2026-11-01T00:00:00', 0, 0, 200, 3, N'HOAT_DONG', N'Áp dụng toàn bộ sản phẩm. Áp dụng cả khách lẻ.'),
(N'UD2026003', N'Ưu đãi thành viên 3%', N'GIAM_PHAN_TRAM', 3.00, N'2026-01-01', N'2027-01-01T00:00:00', 0, 1, 300, 2, N'HOAT_DONG', N'Áp dụng toàn bộ sản phẩm. Yêu cầu khách hàng đã đăng ký.'),
(N'UD2026004', N'Khuyến mãi khai trương', N'GIAM_PHAN_TRAM', 10.00, N'2026-10-01', N'2026-11-01T00:00:00', 0, 0, 100, 0, N'HOAT_DONG', N'Áp dụng toàn bộ sản phẩm. Áp dụng cả khách lẻ.'),
(N'UD2026005', N'Ưu đãi khách hàng thành viên', N'GIAM_PHAN_TRAM', 5.00, N'2026-10-01', N'2027-01-01T00:00:00', 0, 1, 200, 0, N'HOAT_DONG', N'Áp dụng toàn bộ sản phẩm. Yêu cầu khách hàng đã đăng ký.'),
(N'UD2026006', N'Ưu đãi mua sắm quý IV', N'GIAM_PHAN_TRAM', 8.00, N'2026-10-01', N'2027-01-01T00:00:00', 0, 0, 150, 0, N'HOAT_DONG', N'Áp dụng toàn bộ sản phẩm. Áp dụng cả khách lẻ.'),
(N'UD2026008', N'Khuyến mãi cuối năm', N'GIAM_PHAN_TRAM', 15.00, N'2026-12-01', N'2027-01-01T00:00:00', 0, 0, 200, 0, N'HOAT_DONG', N'Áp dụng toàn bộ sản phẩm. Áp dụng cả khách lẻ.'),
(N'UD2026009', N'Giảm 100.000 cho đơn từ 2 triệu', N'GIAM_TIEN', 100000, N'2026-01-01', N'2027-01-01', 2000000, 0, 100, 1, N'HOAT_DONG', N'Ưu đãi mới giảm trên tổng hóa đơn đã gồm VAT.'),
(N'UD2026010', N'Chương trình tạm ngưng', N'GIAM_PHAN_TRAM', 7, N'2026-01-01', N'2027-01-01', 0, 0, 100, 0, N'TAM_NGUNG', N'Kiểm thử không cho áp dụng.'),
(N'UD2026011', N'Chương trình không còn lượt phát hành', N'GIAM_PHAN_TRAM', 5, N'2026-01-01', N'2027-01-01', 0, 0, 0, 0, N'HOAT_DONG', N'Kiểm thử hết lượt.');


INSERT INTO Thue (maThue, tenThue, phanTram) VALUES
('TAX2610001', N'Thuế giá trị gia tăng 8%', 8.00),
('TAX2610002', N'Thuế giá trị gia tăng 10%', 10.00);


INSERT INTO NhaCungCap (maNCC, tenNCC, soDienThoai, diaChi) VALUES
('NCC001', N'Công ty Điện tử Ánh Dương', '02838220001', N'Quận 10, TP.HCM'),
('NCC002', N'Công ty Gia dụng Việt', '02838220002', N'Tân Bình, TP.HCM'),
('NCC003', N'Công ty Công nghệ Sao Việt', '02838220003', N'Thủ Đức, TP.HCM');


INSERT INTO dbo.DanhMucSanPham (maDM, tenDM, tyLeLoiNhuan, moTa, maThue) VALUES
(N'DM001', N'Điện lạnh', 18.00, N'Tủ lạnh, máy lạnh, tủ đông và thiết bị làm lạnh.', N'TAX2610002'),
(N'DM002', N'Điện máy', 16.00, N'Máy giặt, máy sấy và các thiết bị điện máy.', N'TAX2610002'),
(N'DM003', N'Điện gia dụng', 15.00, N'Nồi cơm điện, bếp điện, lò vi sóng và thiết bị gia dụng.', N'TAX2610002'),
(N'DM004', N'Máy lọc nước', 17.00, N'Máy lọc nước RO và thiết bị lọc nước gia đình.', N'TAX2610002'),
(N'DM005', N'Điện tử', 12.00, N'Tivi, loa và các thiết bị điện tử giải trí.', N'TAX2610002'),
(N'DM006', N'Phụ kiện', 20.00, N'Dây cáp, ổ cắm, điều khiển và phụ kiện điện tử.', N'TAX2610001');


INSERT INTO dbo.TaiKhoan (tenDangNhap, matKhau, matKhauHash, vaiTro, maNV)
SELECT maNV, matKhauBam, matKhauBam, vaiTro, maNV
FROM (VALUES
    ('NV240001', 'NHAN_VIEN_QUAN_LY'),
    ('NV260002', 'NHAN_VIEN_BAN_HANG'),
    ('NV260001', 'NHAN_VIEN_CSKH'),
    ('NV250001', 'NHAN_VIEN_BAN_HANG')
) AS mau(maNV, vaiTro)
CROSS APPLY (VALUES (
    LOWER(CONVERT(CHAR(64), HASHBYTES('SHA2_256', mau.maNV + '@123'), 2))
)) AS thongTin(matKhauBam);



INSERT INTO dbo.SanPham (maSP, tenSP, donGiaNhap, soLuongTon, thongSoKyThuat, trangThaiSanPham, giaBan, maDM, maNCC, quanLySerial) VALUES
(N'TV00001', N'Smart TV Samsung 55 inch', 10500000, 20, N'55 inch, 4K UHD, Smart TV', 1, 12936000, N'DM005', N'NCC001', 1),
(N'TV00002', N'Smart TV LG 50 inch', 8500000, 15, N'50 inch, 4K UHD, webOS', 1, 10472000, N'DM005', N'NCC001', 1),
(N'TL00001', N'Tủ lạnh Panasonic 300 lít', 9200000, 12, N'Dung tích 300 lít, Inverter', 1, 11941600, N'DM001', N'NCC002', 1),
(N'TL00002', N'Tủ lạnh Toshiba 250 lít', 7100000, 10, N'Dung tích 250 lít, tiết kiệm điện', 1, 9215800, N'DM001', N'NCC002', 1),
(N'DH00001', N'Điều hòa Daikin 1.5 HP', 8900000, 11, N'1.5 HP, Inverter', 1, 11552200, N'DM001', N'NCC001', 1),
(N'DH00002', N'Điều hòa Panasonic 1 HP', 7200000, 7, N'1 HP, Inverter', 1, 9345600, N'DM001', N'NCC001', 1),
(N'TD00001', N'Tủ đông Sanaky 250 lít', 6500000, 5, N'Dung tích 250 lít, làm lạnh trực tiếp', 1, 8437000, N'DM001', N'NCC002', 1),
(N'MG00001', N'Máy giặt Electrolux 9 kg', 7800000, 9, N'Cửa trước, 9 kg, Inverter', 1, 9952800, N'DM002', N'NCC002', 1),
(N'MG00002', N'Máy giặt Samsung 10 kg', 8200000, 8, N'Cửa trước, 10 kg, EcoBubble', 1, 10463200, N'DM002', N'NCC002', 1),
(N'MS00001', N'Máy sấy quần áo Casper 8 kg', 5900000, 6, N'Khối lượng sấy 8 kg', 1, 7528400, N'DM002', N'NCC002', 1),
(N'MR00001', N'Máy rửa chén Bosch 12 bộ', 12500000, 4, N'Sức chứa 12 bộ đồ ăn', 1, 15950000, N'DM002', N'NCC001', 1),
(N'NC00001', N'Nồi cơm điện Sharp 1.8 lít', 650000, 25, N'Dung tích 1.8 lít, công suất 700 W', 1, 822250, N'DM003', N'NCC002', 1),
(N'BL00001', N'Máy xay sinh tố Philips', 780000, 18, N'Công suất 450 W, cối 1.5 lít', 1, 986700, N'DM003', N'NCC002', 1),
(N'BD00001', N'Bếp điện từ Sunhouse', 920000, 13, N'Công suất 2000 W, điều khiển cảm ứng', 1, 1163800, N'DM003', N'NCC002', 1),
(N'LW00001', N'Lò vi sóng Panasonic 23 lít', 1850000, 8, N'Dung tích 23 lít, công suất 800 W', 1, 2340250, N'DM003', N'NCC002', 1),
(N'ML00001', N'Máy lọc nước RO Karofi 10 lõi', 3200000, 10, N'Công nghệ RO, 10 lõi lọc', 1, 4118400, N'DM004', N'NCC003', 1),
(N'ML00002', N'Máy lọc nước nóng lạnh Kangaroo', 4900000, 7, N'Lọc RO, vòi nóng và lạnh', 1, 6306300, N'DM004', N'NCC003', 1),
(N'DT00001', N'Điện thoại Samsung Galaxy A56', 8200000, 18, N'RAM 8 GB, bộ nhớ 256 GB', 1, 10102400, N'DM005', N'NCC003', 1),
(N'DT00002', N'iPhone 15 128 GB', 14500000, 6, N'Bộ nhớ 128 GB, màn hình OLED', 1, 17864000, N'DM005', N'NCC003', 1),
(N'LO00001', N'Loa Bluetooth JBL', 1250000, 13, N'Kết nối Bluetooth, pin sạc', 1, 1540000, N'DM005', N'NCC003', 1),
(N'TV00003', N'Smart TV Sony 43 inch', 7200000, 9, N'43 inch, Full HD, Smart TV', 1, 8870400, N'DM005', N'NCC001', 1),
(N'PK00001', N'Cáp HDMI 2 mét', 65000, 50, N'HDMI 2.0, dài 2 mét', 1, 84240, N'DM006', N'NCC003', 0),
(N'PK00002', N'Ổ cắm điện 5 lỗ', 95000, 40, N'5 ổ cắm, có công tắc', 1, 123120, N'DM006', N'NCC002', 0),
(N'PK00003', N'Điều khiển từ xa đa năng', 80000, 30, N'Tương thích nhiều dòng tivi', 1, 103680, N'DM006', N'NCC003', 0),
(N'PK00004', N'Dây nguồn máy tính 1.5 mét', 45000, 35, N'Dây nguồn dài 1.5 mét', 1, 58320, N'DM006', N'NCC003', 0),
(N'PK00005', N'Ổ cắm điện 3 chấu', 83333.33, 30, N'3 ổ cắm, có công tắc', 1, 108000, N'DM006', N'NCC002', 0);


-- Đánh dấu giá sản phẩm đã gồm VAT ngay lúc khởi tạo.
-- Script chuyển đổi của bản cũ sẽ đọc dấu này và không nhân VAT lần nữa.
EXEC sys.sp_addextendedproperty @name=N'UltraMart_GiaBanDaGomVAT', @value=1,
    @level0type=N'SCHEMA', @level0name=N'dbo', @level1type=N'TABLE', @level1name=N'SanPham';


INSERT INTO dbo.HoaDon (maHD, ngayLap, phuongThucTT, trangThai, tongTien, tienKhachTra, tienDatCoc, maNV, maKH, maUD, giaDaGomVat, loaiUuDaiLucLap, giaTriUuDaiLucLap, thueSauChietKhau, giamToiDaUuDaiLucLap, tenUuDaiLucLap,hanGiuHang)
SELECT v.*,0,u.tenUD,CASE WHEN v.maHD='HD23102026000001' THEN CONVERT(datetime2(0),'2026-10-26T11:10:00') END
FROM (VALUES
(N'HD20102026000001', N'2026-10-20T10:15:00', N'Tiền mặt', N'Đã thanh toán', 22265100, 22265100.00, 0, N'NV260002', N'KH45670001', N'UD2026002', 1, N'GIAM_PHAN_TRAM', 10.00, 0),
(N'HD21102026000001', N'2026-10-21T14:20:00', N'Chuyển khoản', N'Đã thanh toán', 11495000, 11495000, 0, N'NV260002', N'KH56780002', N'UD2026001', 1, N'GIAM_PHAN_TRAM', 5.00, 0),
(N'HD22102026000001', N'2026-10-22T09:45:00', N'Tiền mặt', N'Đã thanh toán', 10450000, 10450000.00, 0, N'NV240001', N'KH78900003', NULL, 1, NULL, NULL, 0),
(N'HD23102026000001', N'2026-10-23T11:10:00', N'Chuyển khoản', N'Quá hạn – chờ hoàn cọc', 11523600, 0, 2400000, N'NV260002', N'KH43210004', N'UD2026003', 1, N'GIAM_PHAN_TRAM', 3.00, 0),
(N'HD24102026000001', N'2026-10-24T09:20:00', N'Tiền mặt', N'Đã thanh toán', 1907028, 1909710.00, 0, N'NV260002', N'KH45670001', N'UD2026002', 1, N'GIAM_PHAN_TRAM', 10.00, 0),
(N'HD24102026000002', N'2026-10-24T10:05:00', N'Chuyển khoản', N'Đã thanh toán', 4602840, 4602840, 0, N'NV260002', N'KH56780002', NULL, 1, NULL, NULL, 0),
(N'HD24102026000003', N'2026-10-24T15:40:00', N'Tiền mặt', N'Đã thanh toán', 12205600, 12205600.00, 0, N'NV240001', N'KH78900003', N'UD2026001', 1, N'GIAM_PHAN_TRAM', 5.00, 0),
(N'HD25102026000001', N'2026-10-25T11:15:00', N'Chuyển khoản', N'Đã thanh toán', 11086130, 11086130, 0, N'NV250001', N'KH43210004', N'UD2026003', 1, N'GIAM_PHAN_TRAM', 3.00, 0),
(N'HD25102026000002', N'2026-10-25T16:30:00', N'Tiền mặt', N'Đã thanh toán', 4077320, 4079900.00, 0, N'NV260002', N'KH11220005', NULL, 1, NULL, NULL, 0),
(N'HD26102026000001', N'2026-10-26T09:00:00', N'Chuyển khoản', N'Đã thanh toán', 10692000, 10692000, 0, N'NV240001', N'KH45670001', N'UD2026002', 1, N'GIAM_PHAN_TRAM', 10.00, 0),
(N'HD26102026000002', N'2026-10-26T14:45:00', N'Tiền mặt', N'Đã thanh toán', 8241840, 8247800.00, 0, N'NV260002', N'KH56780002', NULL, 1, NULL, NULL, 0),
(N'HD27102026000001', N'2026-10-27T10:00:00', N'Tiền mặt', N'Đã thanh toán', 4502840, 4502840, 0, N'NV260002', NULL, N'UD2026009', 1, N'GIAM_TIEN', 100000, 0),
(N'HD09112026000003', N'2026-11-09T10:30:00', N'Tiền mặt', N'Đã thanh toán', 11946520, 12000000, 0, N'NV260002', N'KH45670001', N'UD2026003', 1, N'GIAM_PHAN_TRAM', 3.00, 0)) AS v(maHD, ngayLap, phuongThucTT, trangThai, tongTien, tienKhachTra, tienDatCoc, maNV, maKH, maUD, giaDaGomVat, loaiUuDaiLucLap, giaTriUuDaiLucLap, thueSauChietKhau)
LEFT JOIN dbo.UuDai u ON u.maUD=CONVERT(VARCHAR(50),v.maUD);


INSERT INTO dbo.ChiTietHoaDon (maHD, maSP, soLuong, donGia, thanhTien, phanTramThue, tienThue, tienChietKhau, thuTuDong) VALUES
(N'HD20102026000001', N'TV00001', 1, 13750000, 13750000, 10, 1250000, 1375000, 1),
(N'HD20102026000001', N'DT00001', 1, 10989000, 10989000, 10, 999000, 1098900, 2),
(N'HD21102026000001', N'TL00001', 1, 12100000, 12100000, 10, 1100000, 605000, 1),
(N'HD22102026000001', N'MG00001', 1, 10450000, 10450000, 10, 950000, 0, 1),
(N'HD23102026000001', N'DH00001', 1, 11880000, 11880000, 10, 1080000, 356400, 1),
(N'HD24102026000001', N'NC00001', 2, 979000, 1958000, 10, 178000, 195800, 1),
(N'HD24102026000001', N'PK00002', 1, 160920, 160920, 8, 11920, 16092, 2),
(N'HD24102026000002', N'ML00001', 1, 4389000, 4389000, 10, 399000, 0, 1),
(N'HD24102026000002', N'PK00001', 2, 106920, 213840, 8, 15840, 0, 2),
(N'HD24102026000003', N'DT00001', 1, 10989000, 10989000, 10, 999000, 549450, 1),
(N'HD24102026000003', N'LO00001', 1, 1859000, 1859000, 10, 169000, 92950, 2),
(N'HD25102026000001', N'MG00001', 1, 10450000, 10450000, 10, 950000, 313500, 1),
(N'HD25102026000001', N'NC00001', 1, 979000, 979000, 10, 89000, 29370, 2),
(N'HD25102026000002', N'LW00001', 1, 2519000, 2519000, 10, 229000, 0, 1),
(N'HD25102026000002', N'BD00001', 1, 1419000, 1419000, 10, 129000, 0, 2),
(N'HD25102026000002', N'PK00003', 1, 139320, 139320, 8, 10320, 0, 3),
(N'HD26102026000001', N'DH00001', 1, 11880000, 11880000, 10, 1080000, 1188000, 1),
(N'HD26102026000002', N'MS00001', 1, 7920000, 7920000, 10, 720000, 0, 1),
(N'HD26102026000002', N'PK00002', 2, 160920, 321840, 8, 23840, 0, 2),
(N'HD27102026000001', N'ML00001', 1, 4389000, 4389000, 10, 399000, 95354, 1),
(N'HD27102026000001', N'PK00001', 2, 106920, 213840, 8, 15840, 4646, 2),
(N'HD09112026000003', N'TL00001', 1, 12100000, 12100000, 10, 1100000, 363000, 1),
(N'HD09112026000003', N'PK00005', 2, 108000, 216000, 8, 16000, 6480, 2);


INSERT INTO dbo.PhieuDoiTra (maPhieu, ngayLap, lyDo, tongTienHoan, maHD, maNV, phiDoiTra, loiKyThuat, tyLePhiDoiTra) VALUES
(N'PDT211020260001', N'2026-10-21T16:30:00', N'Khách đổi ý, trả một sản phẩm.', 11137500, N'HD20102026000001', N'NV260001', 1237500, 0, 10),
(N'PDT231020260001', N'2026-10-23T15:00:00', N'Khách đổi ý, trả một sản phẩm.', 9405000, N'HD22102026000001', N'NV260001', 1045000, 0, 10);


INSERT INTO dbo.ChiTietDoiTra (maPhieu, maSP, soLuong, donGia, thanhTien, hinhThuc) VALUES
(N'PDT211020260001', N'TV00001', 1, 12375000, 12375000, N'TRA_HANG'),
(N'PDT231020260001', N'MG00001', 1, 10450000, 10450000, N'TRA_HANG');


INSERT INTO dbo.ChiTietHoaDonSerial (maHD, maSP, soSerial, maPhieu) VALUES
(N'HD20102026000001', N'TV00001', N'HD20102026000001-TV00001-1', N'PDT211020260001'),
(N'HD20102026000001', N'DT00001', N'HD20102026000001-DT00001-1', NULL),
(N'HD21102026000001', N'TL00001', N'HD21102026000001-TL00001-1', NULL),
(N'HD22102026000001', N'MG00001', N'HD22102026000001-MG00001-1', N'PDT231020260001'),
(N'HD24102026000001', N'NC00001', N'HD24102026000001-NC00001-1', NULL),
(N'HD24102026000001', N'NC00001', N'HD24102026000001-NC00001-2', NULL),
(N'HD24102026000002', N'ML00001', N'HD24102026000002-ML00001-1', NULL),
(N'HD24102026000003', N'DT00001', N'HD24102026000003-DT00001-1', NULL),
(N'HD24102026000003', N'LO00001', N'HD24102026000003-LO00001-1', NULL),
(N'HD25102026000001', N'MG00001', N'HD25102026000001-MG00001-1', NULL),
(N'HD25102026000001', N'NC00001', N'HD25102026000001-NC00001-1', NULL),
(N'HD25102026000002', N'LW00001', N'HD25102026000002-LW00001-1', NULL),
(N'HD25102026000002', N'BD00001', N'HD25102026000002-BD00001-1', NULL),
(N'HD26102026000001', N'DH00001', N'HD26102026000001-DH00001-1', NULL),
(N'HD26102026000002', N'MS00001', N'HD26102026000002-MS00001-1', NULL),
(N'HD27102026000001', N'ML00001', N'HD27102026000001-ML00001-1', NULL),
(N'HD09112026000003', N'TL00001', N'HD09112026000003-TL00001-1', NULL);


-- 3. DỮ LIỆU DEMO THEO NGÀY CHẠY FILE
DECLARE @LucKhoiTao DATETIME=GETDATE();
DECLARE @HomNay DATE=CONVERT(DATE,@LucKhoiTao);
DECLARE @HomQua DATE=DATEADD(DAY,-1,@HomNay);
DECLARE @TienToQua VARCHAR(10)='HD'+REPLACE(CONVERT(VARCHAR(10),@HomQua,103),'/','');
DECLARE @SttQua INT=(SELECT COALESCE(MAX(TRY_CONVERT(INT,SUBSTRING(maHD,11,6))),0)+1 FROM dbo.HoaDon WHERE maHD LIKE @TienToQua+'%');
DECLARE @MaHDQua VARCHAR(50)=@TienToQua+RIGHT('000000'+CONVERT(VARCHAR(6),@SttQua),6);


INSERT INTO dbo.HoaDon (maHD, ngayLap, phuongThucTT, trangThai, tongTien, tienKhachTra, tienDatCoc, maNV, maKH, maUD, giaDaGomVat, loaiUuDaiLucLap, giaTriUuDaiLucLap, thueSauChietKhau, giamToiDaUuDaiLucLap, tenUuDaiLucLap)
SELECT v.*,0,u.tenUD
FROM (VALUES
(@MaHDQua, DATEADD(HOUR,9,CONVERT(DATETIME,@HomQua)), N'Tiền mặt', N'Đã thanh toán', 1644500, 1644500, 0, 'NV240001', 'KH45670001', NULL, 1, NULL, NULL, 0)) AS v(maHD, ngayLap, phuongThucTT, trangThai, tongTien, tienKhachTra, tienDatCoc, maNV, maKH, maUD, giaDaGomVat, loaiUuDaiLucLap, giaTriUuDaiLucLap, thueSauChietKhau)
LEFT JOIN dbo.UuDai u ON u.maUD=CONVERT(VARCHAR(50),v.maUD);
INSERT INTO dbo.ChiTietHoaDon (maHD, maSP, soLuong, donGia, thanhTien, phanTramThue, tienThue, tienChietKhau, thuTuDong) VALUES
(@MaHDQua, 'NC00001', 2, 822250, 1644500, 10, 149500, 0, 1);
INSERT INTO dbo.ChiTietHoaDonSerial(maHD,maSP,soSerial)
VALUES (@MaHDQua,'NC00001',@MaHDQua+'-NC00001-1'),(@MaHDQua,'NC00001',@MaHDQua+'-NC00001-2');


-- Ca và phân công cho đúng ngày chạy file.
INSERT INTO dbo.CaLam(maCa,ngay,maLoaiCa,tenCa,gioBatDau,gioKetThuc)
SELECT 'CA'+CONVERT(CHAR(6),@HomNay,12)+m.maLoaiCa,@HomNay,m.maLoaiCa,m.tenCa,m.gioBatDau,m.gioKetThuc
FROM dbo.MauCaLam m WHERE NOT EXISTS(SELECT 1 FROM dbo.CaLam c WHERE c.ngay=@HomNay AND c.maLoaiCa=m.maLoaiCa);
DECLARE @LoaiCa CHAR(1)=CASE WHEN CONVERT(TIME,@LucKhoiTao)<'12:00' THEN 'A' WHEN CONVERT(TIME,@LucKhoiTao)<'17:00' THEN 'B' ELSE 'C' END;
INSERT INTO dbo.PhanCongCaTruc(maPhanCong,maNV,maCa,ngayTruc)
SELECT 'PC'+CONVERT(CHAR(8),@HomNay,112)+nv.maNV,nv.maNV,'CA'+CONVERT(CHAR(6),@HomNay,12)+@LoaiCa,@HomNay
FROM dbo.NhanVien nv WHERE NOT EXISTS(SELECT 1 FROM dbo.PhanCongCaTruc pc WHERE pc.maNV=nv.maNV AND pc.ngayTruc=@HomNay);
DECLARE @TienToNay VARCHAR(10)='HD'+REPLACE(CONVERT(VARCHAR(10),@HomNay,103),'/','');
DECLARE @SttNay INT=(SELECT COALESCE(MAX(TRY_CONVERT(INT,SUBSTRING(maHD,11,6))),0)+1 FROM dbo.HoaDon WHERE maHD LIKE @TienToNay+'%');
DECLARE @MaHDNay VARCHAR(50)=@TienToNay+RIGHT('000000'+CONVERT(VARCHAR(6),@SttNay),6);


INSERT INTO dbo.HoaDon (maHD, ngayLap, phuongThucTT, trangThai, tongTien, tienKhachTra, tienDatCoc, maNV, maKH, maUD, giaDaGomVat, loaiUuDaiLucLap, giaTriUuDaiLucLap, thueSauChietKhau, giamToiDaUuDaiLucLap, tenUuDaiLucLap)
SELECT v.*,0,u.tenUD
FROM (VALUES
(@MaHDNay, @LucKhoiTao, N'Tiền mặt', N'Đã thanh toán', 822250, 822250, 0, 'NV260002', NULL, NULL, 1, NULL, NULL, 0)) AS v(maHD, ngayLap, phuongThucTT, trangThai, tongTien, tienKhachTra, tienDatCoc, maNV, maKH, maUD, giaDaGomVat, loaiUuDaiLucLap, giaTriUuDaiLucLap, thueSauChietKhau)
LEFT JOIN dbo.UuDai u ON u.maUD=CONVERT(VARCHAR(50),v.maUD);
INSERT INTO dbo.ChiTietHoaDon (maHD, maSP, soLuong, donGia, thanhTien, phanTramThue, tienThue, tienChietKhau, thuTuDong) VALUES
(@MaHDNay, 'NC00001', 1, 822250, 822250, 10, 74750, 0, 1);
INSERT INTO dbo.ChiTietHoaDonSerial(maHD,maSP,soSerial) VALUES (@MaHDNay,'NC00001',@MaHDNay+'-NC00001-1');



-- Chương trình mới có hiệu lực theo ngày chạy file, thuận tiện kiểm thử ngay.
INSERT dbo.UuDai(maUD,tenUD,loaiUuDai,giaTri,ngayBD,ngayKT,giaTriHoaDonToiThieu,
    chiDanhChoThanhVien,tongSoLuong,soLuotDaDung,trangThai,moTa,phamVi,giamToiDa,
    soLuongToiThieu,luotToiDaMoiKhach,choKetHop,khongGioiHanLuot)
VALUES
('UD2026012',N'Xả hàng sản phẩm giảm 10%','GIAM_PHAN_TRAM',10,
 DATEADD(DAY,-1,SYSDATETIME()),DATEADD(DAY,30,SYSDATETIME()),0,0,500,1,'HOAT_DONG',
 N'Chọn tủ lạnh, bếp điện, nồi cơm. Trần theo mỗi dòng, cho kết hợp hóa đơn.','SAN_PHAM',500000,1,0,1,0),
('UD2026013',N'Giảm thêm 5% toàn hóa đơn','GIAM_PHAN_TRAM',5,
 DATEADD(DAY,-1,SYSDATETIME()),DATEADD(DAY,30,SYSDATETIME()),0,0,500,1,'HOAT_DONG',
 N'Tính trên tiền còn lại sau giảm sản phẩm. Trần toàn hóa đơn 300.000đ.','HOA_DON',300000,1,0,1,0),
('UD2026014',N'Thành viên Vàng, Kim cương giảm 7%','GIAM_PHAN_TRAM',7,
 DATEADD(DAY,-1,SYSDATETIME()),DATEADD(DAY,30,SYSDATETIME()),2000000,1,200,0,'HOAT_DONG',
 N'Mỗi khách dùng tối đa một hóa đơn, cho kết hợp giảm sản phẩm.','HOA_DON',500000,1,1,1,0),
('UD2026015',N'Điện gia dụng và phụ kiện giảm 8%','GIAM_PHAN_TRAM',8,
 DATEADD(DAY,-1,SYSDATETIME()),DATEADD(DAY,30,SYSDATETIME()),0,0,300,0,'HOAT_DONG',
 N'Một chương trình chọn nhiều danh mục. Không kết hợp ưu đãi hóa đơn.','DANH_MUC',300000,1,0,0,0),
('UD2026016',N'Mua từ hai phụ kiện giảm 10.000đ mỗi chiếc','GIAM_TIEN',10000,
 DATEADD(DAY,-1,SYSDATETIME()),DATEADD(DAY,30,SYSDATETIME()),0,0,0,0,'HOAT_DONG',
 N'Không giới hạn tổng lượt. Cần tổng cộng ít nhất hai sản phẩm đã chọn.','SAN_PHAM',0,2,0,1,1);
INSERT dbo.UuDai_SanPham(maUD,maSP) VALUES
('UD2026012','TL00001'),('UD2026012','BD00001'),('UD2026012','NC00001'),
('UD2026016','PK00001'),('UD2026016','PK00002'),('UD2026016','PK00004');
INSERT dbo.UuDai_DanhMuc(maUD,maDM) VALUES('UD2026015','DM003'),('UD2026015','DM006');
INSERT dbo.UuDai_HangThe(maUD,hangThe) VALUES('UD2026014','VANG'),('UD2026014','KIMCUONG');

-- Hóa đơn mẫu có cả ưu đãi sản phẩm và ưu đãi hóa đơn.
-- Tiền hàng 2.385.920; VAT tách 215.920; giảm SP 232.760;
-- giảm hóa đơn 107.658; tổng thanh toán 2.045.502.
DECLARE @MaHDHaiUuDai VARCHAR(50)=@TienToNay+RIGHT('000000'+CONVERT(VARCHAR(6),@SttNay+1),6);
INSERT dbo.HoaDon(maHD,ngayLap,phuongThucTT,trangThai,tongTien,tienKhachTra,tienDatCoc,
    maNV,maKH,maUD,giaDaGomVat,loaiUuDaiLucLap,giaTriUuDaiLucLap,thueSauChietKhau,
    giamToiDaUuDaiLucLap,tenUuDaiLucLap)
VALUES(@MaHDHaiUuDai,@LucKhoiTao,N'Tiền mặt',N'Đã thanh toán',2045502,2050000,0,
    'NV260002','KH45670001','UD2026013',1,'GIAM_PHAN_TRAM',5,0,300000,N'Giảm thêm 5% toàn hóa đơn');
INSERT dbo.ChiTietHoaDon(maHD,maSP,soLuong,donGia,thanhTien,phanTramThue,tienThue,tienChietKhau,thuTuDong,
    maUuDaiSanPham,tenUuDaiSanPham,loaiUuDaiSanPham,giaTriUuDaiSanPham,giamToiDaUuDaiSanPham)
VALUES
(@MaHDHaiUuDai,'BD00001',2,1163800,2327600,10,211600,337502,1,
 'UD2026012',N'Xả hàng sản phẩm giảm 10%','GIAM_PHAN_TRAM',10,500000),
(@MaHDHaiUuDai,'PK00004',1,58320,58320,8,4320,2916,2,NULL,NULL,NULL,NULL,0);
INSERT dbo.ChiTietHoaDonSerial(maHD,maSP,soSerial)
VALUES(@MaHDHaiUuDai,'BD00001',@MaHDHaiUuDai+'-BD00001-1'),
      (@MaHDHaiUuDai,'BD00001',@MaHDHaiUuDai+'-BD00001-2');

-- Một chương trình trên nhiều dòng của cùng hóa đơn vẫn chỉ ghi một lượt.
INSERT dbo.HoaDon_UuDai(maHD,maUD,maKH)
SELECT h.maHD,h.maUD,h.maKH FROM dbo.HoaDon h
WHERE h.maUD IS NOT NULL AND h.trangThai=N'Đã thanh toán'
UNION
SELECT h.maHD,ct.maUuDaiSanPham,h.maKH FROM dbo.HoaDon h JOIN dbo.ChiTietHoaDon ct ON ct.maHD=h.maHD
WHERE ct.maUuDaiSanPham IS NOT NULL AND h.trangThai=N'Đã thanh toán';

-- Tồn khả dụng của BD00001 đã trừ một bếp giữ cho khách.
DECLARE @MaCoc VARCHAR(50)=@TienToNay+RIGHT('000000'+CONVERT(VARCHAR(6),@SttNay+2),6);
INSERT dbo.HoaDon(maHD,ngayLap,hanGiuHang,phuongThucTT,trangThai,tongTien,tienKhachTra,tienDatCoc,maNV,maKH)
VALUES(@MaCoc,@LucKhoiTao,DATEADD(day,3,@LucKhoiTao),N'Tiền mặt',N'Đã đặt cọc',1163800,0,250000,'NV260002','KH45670001');
INSERT dbo.ChiTietHoaDon(maHD,maSP,soLuong,donGia,thanhTien,phanTramThue,tienThue,tienChietKhau,thuTuDong)
VALUES(@MaCoc,'BD00001',1,1163800,1163800,10,105800,0,1);
INSERT dbo.GiaoDichDatCoc(maHD,loai,soTien,phuongThuc,thamChieu,maNV,thoiDiem)
VALUES(@MaCoc,'NHAN_COC',250000,N'Tiền mặt',NULL,'NV260002',@LucKhoiTao),
('HD23102026000001','NHAN_COC',2400000,N'Chuyển khoản',N'DEMO-CK-2310','NV260002','2026-10-23T11:10:00');

-- 4. ĐỐI CHIẾU DỮ LIỆU TRƯỚC KHI COMMIT
IF EXISTS (
    SELECT 1 FROM dbo.HoaDon h
    LEFT JOIN (SELECT maHD,SUM(thanhTien-tienChietKhau) AS tong
               FROM dbo.ChiTietHoaDon GROUP BY maHD) t ON t.maHD=h.maHD
    WHERE t.tong IS NULL OR h.tongTien<>t.tong OR h.giaDaGomVat<>1
) THROW 50003,N'Tổng hóa đơn mẫu không khớp tổng tiền hàng gồm VAT trừ ưu đãi.',1;
IF EXISTS (
    SELECT 1 FROM dbo.ChiTietHoaDon ct
    WHERE ct.thanhTien<>ct.soLuong*ct.donGia
       OR ct.tienThue<>ROUND(ct.thanhTien*ct.phanTramThue/(100+ct.phanTramThue),0)
       OR ct.tienChietKhau<0 OR ct.tienChietKhau>ct.thanhTien
) THROW 50004,N'Thành tiền, VAT tách hoặc tiền giảm mẫu không hợp lệ.',1;
IF EXISTS (
    SELECT 1 FROM dbo.HoaDon h
    JOIN (SELECT maHD,SUM(thanhTien) AS tienHang,SUM(tienChietKhau) AS giam
          FROM dbo.ChiTietHoaDon GROUP BY maHD) t ON t.maHD=h.maHD
    JOIN (
        SELECT ct.maHD,SUM(chot.giam) AS giamSP
        FROM dbo.ChiTietHoaDon ct
        CROSS APPLY (VALUES(CASE WHEN ct.maUuDaiSanPham IS NULL THEN 0
             WHEN ct.loaiUuDaiSanPham='GIAM_PHAN_TRAM' THEN ROUND(ct.thanhTien*ct.giaTriUuDaiSanPham/100,0)
             ELSE ct.soLuong*ct.giaTriUuDaiSanPham END)) raw(giam)
        CROSS APPLY (VALUES(CASE WHEN ct.giamToiDaUuDaiSanPham>0 AND raw.giam>ct.giamToiDaUuDaiSanPham
             THEN ct.giamToiDaUuDaiSanPham ELSE raw.giam END)) gioiHanSP(giam)
        CROSS APPLY (VALUES(CASE WHEN gioiHanSP.giam>ct.thanhTien THEN ct.thanhTien ELSE gioiHanSP.giam END)) chot(giam)
        GROUP BY ct.maHD
    ) sp ON sp.maHD=h.maHD
    CROSS APPLY (VALUES(t.tienHang-sp.giamSP)) coSo(tien)
    CROSS APPLY (VALUES(CASE WHEN h.maUD IS NULL THEN 0
         WHEN h.loaiUuDaiLucLap='GIAM_PHAN_TRAM' THEN ROUND(coSo.tien*h.giaTriUuDaiLucLap/100,0)
         ELSE h.giaTriUuDaiLucLap END)) rawHD(giam)
    CROSS APPLY (VALUES(CASE WHEN h.giamToiDaUuDaiLucLap>0 AND rawHD.giam>h.giamToiDaUuDaiLucLap
         THEN h.giamToiDaUuDaiLucLap ELSE rawHD.giam END)) tranHD(giam)
    CROSS APPLY (VALUES(CASE WHEN tranHD.giam>coSo.tien THEN coSo.tien ELSE tranHD.giam END)) chotHD(giam)
    WHERE t.giam<>sp.giamSP+chotHD.giam
       OR (h.maUD IS NOT NULL AND (h.loaiUuDaiLucLap IS NULL OR h.giaTriUuDaiLucLap IS NULL))
) THROW 50005,N'Tiền giảm sản phẩm hoặc hóa đơn mẫu không khớp đầu vào lịch sử.',1;
IF EXISTS (
    SELECT 1 FROM dbo.ChiTietHoaDon ct JOIN dbo.SanPham s ON s.maSP=ct.maSP
    WHERE (SELECT COUNT(*) FROM dbo.ChiTietHoaDonSerial sr WHERE sr.maHD=ct.maHD AND sr.maSP=ct.maSP)
          <>CASE WHEN s.quanLySerial=1 AND NOT EXISTS (SELECT 1 FROM dbo.HoaDon h WHERE h.maHD=ct.maHD AND h.hanGiuHang IS NOT NULL AND h.trangThai<>N'Đã thanh toán') THEN ct.soLuong ELSE 0 END
) THROW 50006,N'Số lượng serial mẫu chưa đúng.',1;
IF EXISTS (
    SELECT 1 FROM dbo.UuDai u WHERE u.soLuotDaDung<>(SELECT COUNT(*) FROM dbo.HoaDon_UuDai x WHERE x.maUD=u.maUD)
) THROW 50007,N'Số lượt ưu đãi mẫu không khớp hóa đơn.',1;
IF EXISTS (
    SELECT 1 FROM dbo.SanPham s JOIN dbo.DanhMucSanPham dm ON dm.maDM=s.maDM JOIN dbo.Thue t ON t.maThue=dm.maThue
    WHERE s.giaBan<>ROUND(s.donGiaNhap*(1+dm.tyLeLoiNhuan/100.0)*(1+t.phanTram/100.0),0)
) THROW 50008,N'Giá bán mẫu chưa đúng lợi nhuận và thuế danh mục.',1;
IF EXISTS (
    SELECT 1 FROM dbo.PhieuDoiTra p
    LEFT JOIN (SELECT maPhieu,SUM(thanhTien) AS tra FROM dbo.ChiTietDoiTra
               WHERE hinhThuc='TRA_HANG' GROUP BY maPhieu) d ON d.maPhieu=p.maPhieu
    WHERE d.tra IS NULL OR p.tongTienHoan<>d.tra-p.phiDoiTra
       OR p.phiDoiTra<>CASE WHEN p.loiKyThuat=1 THEN 0 ELSE ROUND(d.tra*p.tyLePhiDoiTra/100,2) END
) THROW 50009,N'Tiền hoàn mẫu không khớp giá trị hàng trả và phí.',1;

IF EXISTS (
    SELECT 1 FROM dbo.KhachHang
    WHERE ISNULL(hangThe, '') <> CASE WHEN diemTichLuy >= 5000 THEN 'KIMCUONG'
                                      WHEN diemTichLuy >= 1000 THEN 'VANG'
                                      WHEN diemTichLuy >= 500 THEN 'BAC'
                                      ELSE 'DONG' END
) THROW 50010, N'Hạng thẻ mẫu không khớp với điểm tích lũy.', 1;

COMMIT TRANSACTION;
PRINT N'Khởi tạo UltraMart thành công: 21 bảng, dữ liệu mẫu, ưu đãi mở rộng và serial. Không cần chạy SQL bổ sung.';

-- 5. XEM DỮ LIỆU TẤT CẢ 21 BẢNG


SELECT * FROM dbo.NhanVien;

SELECT * FROM dbo.MauCaLam;

SELECT * FROM dbo.CaLam;

SELECT * FROM dbo.KhachHang;

SELECT * FROM dbo.UuDai;

SELECT * FROM dbo.Thue;

SELECT * FROM dbo.NhaCungCap;

SELECT * FROM dbo.DanhMucSanPham;

SELECT tenDangNhap,maNV,vaiTro,trangThai FROM dbo.TaiKhoan;

SELECT * FROM dbo.PhanCongCaTruc;

SELECT * FROM dbo.SanPham;

SELECT * FROM dbo.HoaDon;

SELECT * FROM dbo.ChiTietHoaDon;

SELECT * FROM dbo.PhieuDoiTra;

SELECT * FROM dbo.ChiTietDoiTra;

SELECT * FROM dbo.ChiTietHoaDonSerial;


-- Đối chiếu ví dụ 2 thuế suất: chưa VAT 11.200.000; VAT 1.116.000;
-- tổng gồm VAT 12.316.000; giảm 369.480; thanh toán 11.946.520.
SELECT h.maHD,h.giaDaGomVat,SUM(ct.thanhTien)-SUM(ct.tienThue) AS tienChuaVAT,
       SUM(ct.tienThue) AS tongVAT,SUM(ct.thanhTien) AS tongDaGomVAT,
       SUM(ct.tienChietKhau) AS uuDai,h.tongTien AS tongThanhToan
FROM dbo.HoaDon h JOIN dbo.ChiTietHoaDon ct ON ct.maHD=h.maHD
WHERE h.maHD='HD09112026000003'
GROUP BY h.maHD,h.giaDaGomVat,h.tongTien;

SELECT * FROM dbo.UuDai_SanPham;
SELECT * FROM dbo.UuDai_DanhMuc;
SELECT * FROM dbo.UuDai_HangThe;
SELECT * FROM dbo.HoaDon_UuDai;
SELECT * FROM dbo.GiaoDichDatCoc;
SELECT * FROM dbo.SerialGiaoDoiTra;
SELECT @MaHDHaiUuDai AS hoaDonHaiUuDai,h.tongTien,
       SUM(ct.thanhTien) AS tongDaGomVAT,SUM(ct.tienThue) AS tongVAT,SUM(ct.tienChietKhau) AS tongGiam
FROM dbo.HoaDon h JOIN dbo.ChiTietHoaDon ct ON ct.maHD=h.maHD
WHERE h.maHD=@MaHDHaiUuDai GROUP BY h.tongTien;

END TRY
BEGIN CATCH
    IF XACT_STATE()<>0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO

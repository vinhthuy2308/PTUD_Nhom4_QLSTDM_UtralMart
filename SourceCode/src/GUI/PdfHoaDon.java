package GUI;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.function.IntFunction;
import java.util.zip.DeflaterOutputStream;

/** Lưu các trang hóa đơn đã kết xuất mà không phụ thuộc máy in PDF. */
final class PdfHoaDon {
    private final OutputStream tep;
    private final long[] viTri;
    private long soByte;

    private PdfHoaDon(OutputStream tep, int soTrang) {
        this.tep = tep;
        this.viTri = new long[3 + soTrang * 3];
    }

    static void ghi(OutputStream tep, int soTrang, int rong, IntFunction<BufferedImage> ketXuat) throws IOException {
        new PdfHoaDon(tep, soTrang).ghiCacTrang(rong, ketXuat);
    }

    private void ghiCacTrang(int rong, IntFunction<BufferedImage> ketXuat) throws IOException {
        int soTrang = (viTri.length - 3) / 3;
        chu("%PDF-1.4\n");
        moDoiTuong(1);
        chu("<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        moDoiTuong(2);
        chu("<< /Type /Pages /Count " + soTrang + " /Kids [");
        for (int i = 0; i < soTrang; i++) chu((3 + i * 3) + " 0 R ");
        chu("] >>\nendobj\n");
        for (int i = 0; i < soTrang; i++) {
            int trang = 3 + i * 3;
            BufferedImage anh = ketXuat.apply(i);
            double cao = (double) anh.getHeight() * rong / anh.getWidth();
            String khung = rong + " " + cao;
            moDoiTuong(trang);
            chu("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + khung
                    + "] /Resources << /XObject << /Anh " + (trang + 1)
                    + " 0 R >> >> /Contents " + (trang + 2) + " 0 R >>\nendobj\n");

            moDoiTuong(trang + 1);
            byte[] nen = nenAnh(anh);
            chu("<< /Type /XObject /Subtype /Image /Width " + anh.getWidth() + " /Height " + anh.getHeight()
                    + " /ColorSpace /DeviceGray /BitsPerComponent 8 /Filter /FlateDecode /Length "
                    + nen.length + " >>\nstream\n");
            ghiByte(nen);
            chu("\nendstream\nendobj\n");

            moDoiTuong(trang + 2);
            String lenh = "q " + rong + " 0 0 " + cao + " 0 0 cm /Anh Do Q\n";
            chu("<< /Length " + lenh.length() + " >>\nstream\n" + lenh + "endstream\nendobj\n");
        }
        long xref = soByte;
        chu("xref\n0 " + viTri.length + "\n0000000000 65535 f \n");
        for (int i = 1; i < viTri.length; i++)
            chu(String.format(java.util.Locale.ROOT, "%010d 00000 n \n", viTri[i]));
        chu("trailer\n<< /Size " + viTri.length + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
    }

    private static byte[] nenAnh(BufferedImage anh) throws IOException {
        ByteArrayOutputStream ketQua = new ByteArrayOutputStream();
        byte[] dong = new byte[anh.getWidth()];
        try (DeflaterOutputStream nen = new DeflaterOutputStream(ketQua)) {
            for (int y = 0; y < anh.getHeight(); y++) {
                for (int x = 0; x < dong.length; x++) dong[x] = (byte) (anh.getRGB(x, y) & 255);
                nen.write(dong);
            }
        }
        return ketQua.toByteArray();
    }

    private void moDoiTuong(int id) throws IOException {
        viTri[id] = soByte;
        chu(id + " 0 obj\n");
    }

    private void chu(String text) throws IOException {
        ghiByte(text.getBytes(StandardCharsets.US_ASCII));
    }

    private void ghiByte(byte[] bytes) throws IOException {
        tep.write(bytes);
        soByte += bytes.length;
    }
}

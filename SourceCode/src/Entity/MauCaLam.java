package Entity;

import java.time.LocalTime;

/** Mẫu giờ làm theo loại ca A/B/C; không phải mã ca theo ngày. */
public class MauCaLam {
    private final String maLoaiCa;
    private final String tenCa;
    private final LocalTime gioBatDau;
    private final LocalTime gioKetThuc;

    public MauCaLam(String maLoaiCa, String tenCa, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (maLoaiCa == null || !maLoaiCa.matches("[ABC]")) {
            throw new IllegalArgumentException("Loại ca phải là A, B hoặc C.");
        }
        this.maLoaiCa = maLoaiCa;
        this.tenCa = tenCa;
        this.gioBatDau = gioBatDau;
        this.gioKetThuc = gioKetThuc;
    }

    public String getMaLoaiCa() { return maLoaiCa; }
    public String getTenCa() { return tenCa; }
    public LocalTime getGioBatDau() { return gioBatDau; }
    public LocalTime getGioKetThuc() { return gioKetThuc; }

    @Override
    public String toString() {
        return tenCa + " (" + gioBatDau + " - " + gioKetThuc + ")";
    }
}

package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import util.Validasi;

/**
 * Tujuan menabung dengan nama, target, uang yang sudah terkumpul, dan tenggat opsional
 * (misalnya "Laptop baru Rp5.000.000 sebelum Agustus"). Terpisah dari target tabungan bulanan:
 * target bulanan adalah uang yang disisihkan tiap periode, tujuan adalah ke mana uang itu dikumpulkan.
 */
public class TujuanTabungan {

    private final String idTujuan;
    private String nama;
    private long target;
    private long terkumpul;
    private LocalDate tenggat; // null = tanpa tenggat

    public TujuanTabungan(String idTujuan, String nama, long target, long terkumpul, LocalDate tenggat) {
        this.idTujuan = Validasi.teksWajib(idTujuan, "ID tujuan");
        ubah(nama, target, terkumpul, tenggat);
    }

    public final void ubah(String nama, long target, long terkumpul, LocalDate tenggat) {
        String namaBaru = Validasi.teksWajib(nama, "Nama tujuan");
        long targetBaru = Validasi.nominalPositif(target, "Target tujuan");
        long terkumpulBaru = Validasi.nominalTidakNegatif(terkumpul, "Uang terkumpul");
        this.nama = namaBaru;
        this.target = targetBaru;
        this.terkumpul = terkumpulBaru;
        this.tenggat = tenggat;
    }

    public String getIdTujuan() {
        return idTujuan;
    }

    public String getNama() {
        return nama;
    }

    public long getTarget() {
        return target;
    }

    public long getTerkumpul() {
        return terkumpul;
    }

    public LocalDate getTenggat() {
        return tenggat;
    }

    public long getSisa() {
        return Math.max(0, target - terkumpul);
    }

    /** 0..1 (bisa lebih dari 1 jika terkumpul melebihi target). */
    public double getRasio() {
        return (double) terkumpul / target;
    }

    public boolean isTercapai() {
        return terkumpul >= target;
    }

    public boolean isLewatTenggat(LocalDate hariIni) {
        return !isTercapai() && tenggat != null && !tenggat.isAfter(hariIni);
    }

    /** Hari tersisa sampai tenggat; -1 bila tanpa tenggat. */
    public long hariTersisa(LocalDate hariIni) {
        return tenggat == null ? -1 : Math.max(0, ChronoUnit.DAYS.between(hariIni, tenggat));
    }

    /** Uang yang perlu disisihkan per bulan (30 hari) agar tercapai tepat waktu. 0 bila tercapai atau tanpa tenggat. */
    public long butuhPerBulan(LocalDate hariIni) {
        if (isTercapai() || tenggat == null) {
            return 0;
        }
        long hari = hariTersisa(hariIni);
        if (hari == 0) {
            return getSisa();
        }
        long bulan = Math.max(1, (hari + 29) / 30);
        return bagiAtas(getSisa(), bulan);
    }

    /** Uang yang perlu disisihkan per hari agar tercapai tepat waktu. 0 bila tercapai atau tanpa tenggat. */
    public long butuhPerHari(LocalDate hariIni) {
        if (isTercapai() || tenggat == null) {
            return 0;
        }
        return bagiAtas(getSisa(), Math.max(1, hariTersisa(hariIni)));
    }

    private static long bagiAtas(long a, long b) {
        return (a + b - 1) / b;
    }
}

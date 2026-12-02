package model;

import java.time.LocalDate;
import util.Validasi;

/**
 * Catatan utang-piutang dengan teman: siapa, untuk apa, berapa, kapan, dan sudah lunas atau belum.
 * Hanya catatan pengingat; tidak mengubah saldo dompet maupun sisa anggaran.
 */
public class Utang {

    /** Arah utang dilihat dari sisi pengguna. */
    public enum Jenis {
        /** Pengguna meminjam uang atau dibayari teman. */
        UTANG("Utang Anda"),
        /** Teman meminjam uang atau dibayari pengguna (termasuk bagian patungan). */
        PIUTANG("Piutang");

        private final String label;

        Jenis(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final String idUtang;
    private Jenis jenis;
    private String orang;
    private String keterangan;
    private long nominal;
    private LocalDate tanggal;
    private boolean lunas;

    public Utang(String idUtang, Jenis jenis, String orang, String keterangan, long nominal, LocalDate tanggal,
                 boolean lunas) {
        this.idUtang = Validasi.teksWajib(idUtang, "ID utang");
        ubah(jenis, orang, keterangan, nominal, tanggal);
        this.lunas = lunas;
    }

    /** Semua nilai divalidasi dulu; objek baru diubah bila semuanya sah. */
    public final void ubah(Jenis jenis, String orang, String keterangan, long nominal, LocalDate tanggal) {
        Jenis jenisBaru = Validasi.wajibAda(jenis, "Jenis utang");
        String orangBaru = Validasi.teksWajib(orang, "Nama orang");
        String ketBaru = keterangan == null ? "" : keterangan.trim();
        if (ketBaru.contains(";")) {
            throw new IllegalArgumentException("Keterangan tidak boleh mengandung tanda ';'.");
        }
        long nominalBaru = Validasi.nominalPositif(nominal, "Nominal");
        LocalDate tanggalBaru = Validasi.wajibAda(tanggal, "Tanggal");
        this.jenis = jenisBaru;
        this.orang = orangBaru;
        this.keterangan = ketBaru;
        this.nominal = nominalBaru;
        this.tanggal = tanggalBaru;
    }

    public String getIdUtang() {
        return idUtang;
    }

    public Jenis getJenis() {
        return jenis;
    }

    public String getOrang() {
        return orang;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public long getNominal() {
        return nominal;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public boolean isLunas() {
        return lunas;
    }

    public void setLunas(boolean lunas) {
        this.lunas = lunas;
    }
}

package service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Perkiraan kapan sisa anggaran habis bila pola belanja tetap sama dengan rata-rata harian
 * periode ini, dibanding tanggal kiriman berikutnya.
 *
 * @param rataPerHari       rata-rata pengeluaran harian sejak kiriman diterima (dibulatkan ke atas)
 * @param sisaAnggaran      sisa anggaran saat ini (boleh negatif)
 * @param tanggalHabis      perkiraan hari terakhir anggaran masih ada; null bila belum ada pengeluaran
 * @param kirimanBerikutnya tanggal kiriman berikutnya
 * @param batasAmanPerHari  pengeluaran maksimal per hari agar sisa cukup sampai kiriman berikutnya
 */
public record PrediksiAnggaran(long rataPerHari, long sisaAnggaran, LocalDate tanggalHabis,
                               LocalDate kirimanBerikutnya, long batasAmanPerHari) {

    /** Hitung dari total terpakai selama {@code hariBerjalan} hari dan sisa hari sampai kiriman berikutnya. */
    static PrediksiAnggaran hitung(LocalDate hariIni, int hariBerjalan, long terpakai, long sisaAnggaran,
                                   LocalDate kirimanBerikutnya) {
        long rata = hariBerjalan <= 0 || terpakai <= 0 ? 0 : (terpakai + hariBerjalan - 1) / hariBerjalan;
        LocalDate habis = null;
        if (rata > 0) {
            // Hari ini sudah dibelanjakan; sisa dibagi rata-rata untuk hari-hari berikutnya.
            habis = sisaAnggaran <= 0 ? hariIni : hariIni.plusDays(sisaAnggaran / rata);
        }
        long sisaHari = Math.max(1, ChronoUnit.DAYS.between(hariIni, kirimanBerikutnya));
        long aman = Math.max(0, sisaAnggaran) / sisaHari;
        return new PrediksiAnggaran(rata, sisaAnggaran, habis, kirimanBerikutnya, aman);
    }

    /** True bila belum ada pengeluaran sama sekali, jadi belum bisa diperkirakan. */
    public boolean belumAdaData() {
        return tanggalHabis == null;
    }

    /** Anggaran diperkirakan bertahan sampai sehari sebelum kiriman berikutnya (atau lebih). */
    public boolean cukup() {
        return tanggalHabis == null || !tanggalHabis.plusDays(1).isBefore(kirimanBerikutnya);
    }

    /** Berapa hari anggaran habis lebih awal dari kiriman berikutnya; 0 bila cukup. */
    public long hariKurang() {
        return cukup() ? 0 : ChronoUnit.DAYS.between(tanggalHabis.plusDays(1), kirimanBerikutnya);
    }
}

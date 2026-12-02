package service;

/**
 * Pengeluaran satu kategori pada periode aktif dibanding periode lalu,
 * keduanya dihitung sampai hari ke-N yang sama.
 */
public record PerbandinganKategori(String kategori, long ini, long lalu) {

    /** Perubahan relatif (0.12 = naik 12%), atau null bila periode lalu Rp0. */
    public Double perubahan() {
        return lalu == 0 ? null : (ini - lalu) / (double) lalu;
    }

    /** Teks singkat untuk tabel: "Naik 12%", "Turun 40%", "Sama", "Baru", atau "-". */
    public String keterangan() {
        if (lalu == 0) {
            return ini == 0 ? "-" : "Baru";
        }
        long persen = Math.round(perubahan() * 100);
        if (persen == 0) {
            return "Sama";
        }
        return (persen > 0 ? "Naik " : "Turun ") + Math.abs(persen) + "%";
    }
}

package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Kiriman;
import model.PengeluaranHarian;
import model.Transaksi;

/**
 * Ringkasan satu periode kiriman (hanya baca): transaksi yang jatuh di dalamnya beserta totalnya.
 * Dipakai halaman Laporan untuk riwayat periode dan perbandingan dengan periode lalu.
 */
public final class RingkasanPeriode {

    private final Kiriman kiriman;
    private final List<Transaksi> transaksi;

    RingkasanPeriode(Kiriman kiriman, List<Transaksi> semua) {
        this.kiriman = kiriman;
        List<Transaksi> isi = new ArrayList<>();
        for (Transaksi t : semua) {
            if (kiriman.isDalamPeriode(t.getTanggal())) {
                isi.add(t);
            }
        }
        this.transaksi = Collections.unmodifiableList(isi);
    }

    public Kiriman getKiriman() {
        return kiriman;
    }

    public LocalDate getMulai() {
        return kiriman.getTanggalTerima();
    }

    /** Hari terakhir periode (sehari sebelum kiriman berikutnya). */
    public LocalDate getAkhir() {
        return kiriman.getTanggalBerikutnya().minusDays(1);
    }

    public int getJumlahHari() {
        return kiriman.hitungJumlahHari();
    }

    public List<Transaksi> getTransaksi() {
        return transaksi;
    }

    public long getTotal() {
        return totalSampaiHariKe(getJumlahHari(), null);
    }

    /**
     * Total transaksi dari hari ke-1 sampai hari ke-n periode ini (n dibatasi panjang periode).
     * @param kategori null = semua kategori
     */
    public long totalSampaiHariKe(int n, String kategori) {
        LocalDate batas = getMulai().plusDays(Math.max(0, Math.min(n, getJumlahHari()))); // eksklusif
        long total = 0;
        for (Transaksi t : transaksi) {
            if (t.getTanggal().isBefore(batas) && (kategori == null || t.getKategori().equals(kategori))) {
                total += t.getNominal();
            }
        }
        return total;
    }

    /** Total per kategori seluruh periode, urutan kategori tetap. */
    public Map<String, Long> getPerKategori() {
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (String k : PengeluaranHarian.DAFTAR_KATEGORI) {
            hasil.put(k, totalSampaiHariKe(getJumlahHari(), k));
        }
        return hasil;
    }

    /** Rata-rata pengeluaran per hari selama hari pertama sampai hari ke-n. */
    public long rataRataHarian(int n) {
        int hari = Math.min(n, getJumlahHari());
        return hari <= 0 ? 0 : Math.round((double) totalSampaiHariKe(hari, null) / hari);
    }
}

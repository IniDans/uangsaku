package model;

import util.Validasi;

/**
 * Template transaksi yang sering dicatat (misalnya "Kopi Rp8.000, Jajan"), dipakai untuk catat cepat sekali klik.
 * KOMPOSISI: isinya disimpan sebagai PengeluaranHarian, jadi kategori, keterangan, dan nominal
 * divalidasi dengan aturan yang sama persis seperti transaksi biasa.
 */
public class PresetTransaksi {

    private final String idPreset;
    private final PengeluaranHarian isi;

    public PresetTransaksi(String idPreset, String kategori, String keterangan, long nominal) {
        this.idPreset = Validasi.teksWajib(idPreset, "ID preset");
        this.isi = new PengeluaranHarian(idPreset, keterangan, nominal, kategori);
    }

    public String getIdPreset() {
        return idPreset;
    }

    public String getKategori() {
        return isi.getKategori();
    }

    public String getKeterangan() {
        return isi.getNamaPengeluaran();
    }

    public long getNominal() {
        return isi.getNominal();
    }

    /** Sama isi (kategori, keterangan tanpa beda huruf besar/kecil, dan nominal). */
    public boolean samaIsi(String kategori, String keterangan, long nominal) {
        return getKategori().equalsIgnoreCase(kategori == null ? "" : kategori.trim())
                && getKeterangan().equalsIgnoreCase(keterangan == null ? "" : keterangan.trim())
                && getNominal() == nominal;
    }
}

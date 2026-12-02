package model;

import java.util.List;
import util.Validasi;

/** Tempat hiburan beserta estimasi biaya dan kategori selera (data dummy dari pengalaman pribadi). */
public class TempatHiburan {

    /** Kategori untuk data lama yang belum punya kategori. */
    public static final String LAINNYA = "Lainnya";

    /** Kategori selera hiburan mahasiswa. Urutan ini juga urutan tampilan pilihan selera. */
    public static final List<String> KATEGORI = List.of(
            "Nongkrong & nugas", "Kuliner", "Taman & alam", "Olahraga",
            "Nonton & musik", "Mal & thrifting", "Wisata & museum", LAINNYA);

    private final String namaTempat;
    private final String lokasi;
    private final String kota;
    private final long biayaMinimum;
    private final long biayaMaksimum;
    private final String tier;
    private final String kategori;

    public TempatHiburan(String namaTempat, String lokasi, String kota,
                         long biayaMinimum, long biayaMaksimum, String tier) {
        this(namaTempat, lokasi, kota, biayaMinimum, biayaMaksimum, tier, LAINNYA);
    }

    public TempatHiburan(String namaTempat, String lokasi, String kota,
                         long biayaMinimum, long biayaMaksimum, String tier, String kategori) {
        this.namaTempat = Validasi.teksWajib(namaTempat, "Nama tempat");
        this.lokasi = Validasi.teksWajib(lokasi, "Lokasi");
        this.kota = Validasi.teksWajib(kota, "Kota");
        this.biayaMinimum = Validasi.nominalTidakNegatif(biayaMinimum, "Biaya minimum");
        this.biayaMaksimum = Validasi.nominalTidakNegatif(biayaMaksimum, "Biaya maksimum");
        if (biayaMaksimum < biayaMinimum) {
            throw new IllegalArgumentException("Biaya maksimum tidak boleh lebih kecil dari biaya minimum.");
        }
        if (!TierAnggaran.NAMA_TIER.contains(tier)) {
            throw new IllegalArgumentException("Tier harus salah satu dari " + TierAnggaran.NAMA_TIER + ".");
        }
        this.tier = tier;
        this.kategori = kategoriBaku(kategori);
    }

    /** Menyamakan penulisan kategori (tidak peka huruf besar/kecil); kategori tak dikenal ditolak. */
    public static String kategoriBaku(String kategori) {
        String k = Validasi.teksWajib(kategori, "Kategori");
        for (String baku : KATEGORI) {
            if (baku.equalsIgnoreCase(k)) {
                return baku;
            }
        }
        throw new IllegalArgumentException("Kategori harus salah satu dari " + KATEGORI + ".");
    }

    /** Tempat cocok dengan selera jika selera kosong (semua) atau kategorinya termasuk selera. */
    public boolean cocokkanSelera(List<String> selera) {
        return selera.isEmpty() || selera.contains(kategori);
    }

    /** Tempat cocok jika biaya minimumnya masih terjangkau oleh budget. */
    public boolean cocokkanBudget(long budgetHiburan) {
        return biayaMinimum <= budgetHiburan;
    }

    public String getNamaTempat() {
        return namaTempat;
    }

    public String getLokasi() {
        return lokasi;
    }

    public String getKota() {
        return kota;
    }

    public long getBiayaMinimum() {
        return biayaMinimum;
    }

    public long getBiayaMaksimum() {
        return biayaMaksimum;
    }

    public String getTier() {
        return tier;
    }

    public String getKategori() {
        return kategori;
    }
}

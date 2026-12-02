import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Peringatan;
import model.Pengeluaran;
import model.PengeluaranHarian;
import model.PengeluaranTetap;
import model.TempatHiburan;
import model.TierAnggaran;
import model.Transaksi;
import model.PresetTransaksi;
import model.TujuanTabungan;
import model.Utang;
import service.PerbandinganKategori;
import service.PrediksiAnggaran;
import service.RingkasanPeriode;
import service.SistemKeuangan;

/** Pengujian aturan bisnis: rumus anggaran, saldo, tier, kota adaptif, hiburan, peringatan. */
public final class LogikaAnggaranTest {

    private static final LocalDate TGL_1_NOV = LocalDate.of(2026, 11, 1);

    private LogikaAnggaranTest() {
    }

    /**
     * Skenario dummy (Malang): kiriman Rp2.000.000 tgl 1 Nov - 1 Des (30 hari),
     * pengeluaran tetap Rp945.000, target tabungan Rp200.000
     * => dana tersedia Rp855.000, harian Rp28.500, makan Rp598.500, hiburan Rp256.500.
     */
    private static SistemKeuangan skenarioDasar(Path folder) throws Exception {
        SistemKeuangan s = Uji.sistemKosong(folder);
        s.tambahKiriman(2_000_000, TGL_1_NOV, null);
        s.tambahPengeluaranTetap("Kos", PengeluaranTetap.KATEGORI_KOS, 700_000);
        s.tambahPengeluaranTetap("Kuota internet", "Kuota internet", 75_000);
        s.tambahPengeluaranTetap("Bensin", "Bensin", 120_000);
        s.tambahPengeluaranTetap("Servis motor", "Servis motor", 50_000);
        s.setTargetTabungan(200_000);
        return s;
    }

    private static int hitungPeringatan(SistemKeuangan s, Peringatan.Jenis jenis) {
        int n = 0;
        for (Peringatan p : s.getDaftarPeringatan()) {
            if (p.getJenis() == jenis) {
                n++;
            }
        }
        return n;
    }

    static void jalankan() {
        Uji.kasus("Rumus anggaran sesuai spesifikasi (skenario Malang)", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                Uji.sama(945_000L, s.getTotalPengeluaranTetap(), "total pengeluaran tetap");
                Uji.sama(855_000L, s.getAnggaran().getDanaTersedia(), "dana tersedia = kiriman - tetap - tabungan");
                Uji.sama(30, s.getAnggaran().getJumlahHari(), "jumlah hari 1 Nov - 1 Des");
                Uji.sama(28_500L, s.getAnggaran().getBudgetHarian(), "budget harian = dana / hari");
                Uji.sama(598_500L, s.getAnggaran().getBudgetMakan(), "budget makan = 70%");
                Uji.sama(256_500L, s.getAnggaran().getBudgetHiburan(), "budget hiburan = 30%");
                Uji.sama(2_000_000L, s.getSaldo(), "pengeluaran tetap & tabungan tidak mengurangi saldo");
                Uji.sama(TierAnggaran.SEDANG, s.getTierSaatIni().getNamaTier(), "tier Rp855.000 di Malang");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Kos ditanggung orang tua vs tidak", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.setStatusKosDitanggung(true);
                Uji.sama(245_000L, s.getTotalPengeluaranTetap(), "kos tidak dihitung saat ditanggung");
                Uji.sama(1_555_000L, s.getAnggaran().getDanaTersedia(), "dana tersedia naik Rp700.000");
                Uji.sama(TierAnggaran.LUMAYAN, s.getTierSaatIni().getNamaTier(), "tier naik ke Lumayan");
                s.setStatusKosDitanggung(false);
                Uji.sama(945_000L, s.getTotalPengeluaranTetap(), "kos dihitung lagi");
                Uji.sama(855_000L, s.getAnggaran().getDanaTersedia(), "dana tersedia kembali");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Ubah target tabungan langsung menghitung ulang anggaran", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.setTargetTabungan(0);
                Uji.sama(1_055_000L, s.getAnggaran().getDanaTersedia(), "dana tersedia tanpa tabungan");
                Uji.sama(35_166L, s.getAnggaran().getBudgetHarian(), "budget harian dihitung ulang");
                s.setTargetTabungan(500_000);
                Uji.sama(555_000L, s.getAnggaran().getDanaTersedia(), "dana tersedia tabungan 500rb");
                Uji.sama(TierAnggaran.HEMAT, s.getTierSaatIni().getNamaTier(), "tier turun ke Hemat");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Target tabungan terlalu besar ditolak dan dicatat", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                Uji.sama(1_055_000L, s.getBatasMaksimalTabungan(), "batas = kiriman - tetap");
                Uji.ditolak(() -> s.setTargetTabungan(1_100_000), "terlalu besar", "target > batas");
                Uji.sama(200_000L, s.getTargetTabungan(), "target lama tetap dipakai");
                Uji.sama(1, hitungPeringatan(s, Peringatan.Jenis.TABUNGAN_TIDAK_TERPENUHI), "peringatan tabungan");
                s.setTargetTabungan(1_055_000);
                Uji.sama(0L, s.getAnggaran().getDanaTersedia(), "target tepat di batas boleh, dana 0");
                Uji.ditolak(() -> s.setTargetTabungan(-1), "negatif", "target negatif");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Tambah lalu hapus transaksi mengembalikan saldo dan sisa", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                Transaksi t = s.tambahTransaksi(LocalDate.of(2026, 11, 10), "Makan", "Nasi padang", 20_000);
                Uji.sama(1_980_000L, s.getSaldo(), "saldo berkurang");
                Uji.sama(835_000L, s.getSisaAnggaran(), "sisa anggaran berkurang");
                Uji.sama(578_500L, s.getSisaBudgetMakan(), "sisa budget makan berkurang");
                Uji.sama(256_500L, s.getSisaBudgetHiburan(), "budget hiburan tidak terpengaruh makan");
                s.hapusTransaksi(t.getIdTransaksi());
                Uji.sama(2_000_000L, s.getSaldo(), "saldo kembali");
                Uji.sama(855_000L, s.getSisaAnggaran(), "sisa kembali");
                Uji.ditolak(() -> s.hapusTransaksi("TRX-TIDAKADA"), "tidak ditemukan", "hapus id asing");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Validasi transaksi: tanggal masa depan, nominal, kategori, saldo", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                Uji.ditolak(() -> s.tambahTransaksi(Uji.HARI_INI.plusDays(1), "Makan", "Besok", 10_000),
                        "masa depan", "tanggal besok");
                Uji.ditolak(() -> s.tambahTransaksi(Uji.HARI_INI, "Makan", "Nol", 0), "lebih dari Rp0", "nominal 0");
                Uji.ditolak(() -> s.tambahTransaksi(Uji.HARI_INI, "Belanja", "x", 1_000), "Kategori", "kategori asing");
                Uji.ditolak(() -> s.tambahTransaksi(Uji.HARI_INI, "Makan", "Mahal", 2_000_001), "Saldo tidak cukup",
                        "melebihi saldo");
                Uji.sama(2_000_000L, s.getSaldo(), "saldo tidak berubah setelah penolakan");
                Uji.sama(0, s.getDaftarTransaksi().size(), "tidak ada transaksi tersimpan");
                Uji.ditolak(() -> s.tambahTransaksi(Uji.HARI_INI, "Makan", "a;b", 1_000), ";", "titik koma");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Kategori Jajan/Transportasi/Lainnya masuk pos makan & kebutuhan", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.tambahTransaksi(LocalDate.of(2026, 11, 3), "Jajan", "Kopi", 18_000);
                s.tambahTransaksi(LocalDate.of(2026, 11, 4), "Transportasi", "Parkir", 2_000);
                s.tambahTransaksi(LocalDate.of(2026, 11, 7), "Hiburan", "Bioskop", 45_000);
                Uji.sama(45_000L, s.getTerpakaiHiburan(), "terpakai hiburan");
                Uji.sama(20_000L, s.getTerpakaiMakan(), "terpakai makan & kebutuhan");
                Uji.sama(211_500L, s.getSisaBudgetHiburan(), "sisa hiburan");
                Uji.sama(18_000L, s.getTotalPerKategoriPeriode().get("Jajan"), "total kategori Jajan");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Transaksi di luar periode kiriman tidak mengurangi sisa anggaran", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.tambahTransaksi(LocalDate.of(2026, 10, 20), "Makan", "Bulan lalu", 30_000);
                Uji.sama(1_970_000L, s.getSaldo(), "saldo tetap berkurang");
                Uji.sama(855_000L, s.getSisaAnggaran(), "sisa periode ini tidak berubah");
                Uji.benar(!s.melebihiSisaAnggaran(900_000, LocalDate.of(2026, 10, 20)),
                        "konfirmasi hanya untuk periode aktif");
                Uji.benar(s.melebihiSisaAnggaran(900_000, Uji.HARI_INI), "900rb > sisa 855rb perlu konfirmasi");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Batas tier Malang (faktor 1,00)", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = Uji.sistemKosong(f);
                Uji.kira(1.0, s.getFaktorKota(), 1e-12, "faktor Malang");
                List<TierAnggaran> tier = s.getDaftarTierEfektif();
                Uji.sama(TierAnggaran.HEMAT, TierAnggaran.tentukanTier(0, tier).getNamaTier(), "Rp0");
                Uji.sama(TierAnggaran.HEMAT, TierAnggaran.tentukanTier(799_999, tier).getNamaTier(), "799.999");
                Uji.sama(TierAnggaran.SEDANG, TierAnggaran.tentukanTier(800_000, tier).getNamaTier(), "800.000");
                Uji.sama(TierAnggaran.SEDANG, TierAnggaran.tentukanTier(1_399_999, tier).getNamaTier(), "1.399.999");
                Uji.sama(TierAnggaran.LUMAYAN, TierAnggaran.tentukanTier(1_400_000, tier).getNamaTier(), "1.400.000");
                Uji.sama(TierAnggaran.LUMAYAN, TierAnggaran.tentukanTier(2_199_999, tier).getNamaTier(), "2.199.999");
                Uji.sama(TierAnggaran.NYAMAN, TierAnggaran.tentukanTier(2_200_000, tier).getNamaTier(), "2.200.000");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Kota adaptif: faktor UMK, override persen, perubahan tier", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.tambahKota("Surabaya", 5_288_796, null);
                s.ubahProfil("Mahasiswa Rantau", "Surabaya");
                Uji.kira(5_288_796.0 / 3_736_101.0, s.getFaktorKota(), 1e-9, "faktor Surabaya = UMK / UMK Malang");
                Uji.kira(1.416, s.getFaktorKota(), 0.001, "faktor Surabaya ≈ 1,416");
                Uji.sama(TierAnggaran.HEMAT, s.getTierSaatIni().getNamaTier(),
                        "dana Rp855.000 di Surabaya turun ke Hemat (batas Sedang ≈ Rp1,13 jt)");
                Uji.sama(855_000L, s.getAnggaran().getDanaTersedia(), "rumus dana tidak bergantung kota");

                s.ubahKota("Surabaya", 5_288_796, 10.0);
                Uji.kira(1.10, s.getFaktorKota(), 1e-12, "override kenaikan harga 10%");
                Uji.sama(880_000L, s.getDaftarTierEfektif().get(1).getBatasMinimum(), "batas Sedang 800rb x 1,10");
                Uji.sama(TierAnggaran.HEMAT, s.getTierSaatIni().getNamaTier(), "855rb < 880rb tetap Hemat");

                s.ubahProfil("Mahasiswa Rantau", "Malang (Kota)");
                Uji.sama(TierAnggaran.SEDANG, s.getTierSaatIni().getNamaTier(), "kembali ke Malang = Sedang");

                Uji.ditolak(() -> s.ubahKota("Malang (Kota)", 3_736_101, 5.0), "acuan", "acuan tidak boleh override");
                Uji.ditolak(() -> s.hapusKota("Malang (Kota)"), "acuan", "acuan tidak boleh dihapus");
                Uji.ditolak(() -> s.tambahKota("surabaya", 1, null), "sudah ada", "kota duplikat");
                Uji.ditolak(() -> s.ubahKota("Surabaya", 5_288_796, 250.0), null, "persen di luar -50..200");
                s.ubahProfil("Mahasiswa Rantau", "Surabaya");
                Uji.ditolak(() -> s.hapusKota("Surabaya"), "sedang dipakai", "kota yang dipakai");
                s.ubahProfil("Mahasiswa Rantau", "Malang (Kota)");
                s.hapusKota("Surabaya");
                Uji.sama(1, s.getDaftarKota().size(), "Surabaya terhapus");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Rekomendasi hiburan disaring kota dan sisa budget hiburan", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.tambahKota("Batu", 3_562_484, null);
                s.tambahTempatHiburan("Matos", "Lowokwaru", "Malang (Kota)", 20_000, 100_000, TierAnggaran.SEDANG);
                s.tambahTempatHiburan("Alun-Alun Tugu", "Klojen", "Malang (Kota)", 0, 20_000, TierAnggaran.HEMAT);
                s.tambahTempatHiburan("Konser", "Stadion", "Malang (Kota)", 300_000, 500_000, TierAnggaran.NYAMAN);
                s.tambahTempatHiburan("Jatim Park 2", "Batu", "Batu", 100_000, 200_000, TierAnggaran.LUMAYAN);

                List<String> nama = namaTempat(s.getRekomendasiHiburan());
                Uji.sama(List.of("Alun-Alun Tugu", "Matos"), nama, "hanya Malang, terjangkau, urut termurah");

                s.tambahTransaksi(LocalDate.of(2026, 11, 7), "Hiburan", "Nonton", 240_000);
                Uji.sama(16_500L, s.getSisaBudgetHiburan(), "sisa hiburan setelah transaksi");
                Uji.sama(List.of("Alun-Alun Tugu"), namaTempat(s.getRekomendasiHiburan()), "Matos tidak terjangkau");

                Uji.ditolak(() -> s.tambahTempatHiburan("matos", "x", "Malang (Kota)", 0, 1, TierAnggaran.HEMAT),
                        "sudah ada", "tempat duplikat di kota sama");
                Uji.ditolak(() -> s.tambahTempatHiburan("X", "x", "Malang (Kota)", 50, 10, TierAnggaran.HEMAT),
                        "maksimum", "biaya maks < min");
                Uji.ditolak(() -> s.hapusKota("Batu"), "tempat hiburan", "kota masih punya tempat");
                s.hapusTempatHiburan("Jatim Park 2", "Batu");
                s.hapusKota("Batu");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Selera hiburan menyaring rekomendasi", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.tambahTempatHiburan("Futsal", "Lowokwaru", "Malang (Kota)", 15_000, 30_000, TierAnggaran.HEMAT,
                        "olahraga");
                s.tambahTempatHiburan("Warkop", "Lowokwaru", "Malang (Kota)", 5_000, 20_000, TierAnggaran.HEMAT,
                        "Nongkrong & nugas");
                s.tambahTempatHiburan("Alun-Alun Tugu", "Klojen", "Malang (Kota)", 0, 20_000, TierAnggaran.HEMAT,
                        "Taman & alam");
                Uji.sama(3, s.getRekomendasiHiburan().size(), "selera kosong = semua kategori");

                s.ubahSeleraHiburan(List.of("Olahraga", "nongkrong & NUGAS", "Olahraga"));
                Uji.sama(List.of("Olahraga", "Nongkrong & nugas"), s.getSeleraHiburan(), "selera dinormalkan, tanpa duplikat");
                Uji.sama(List.of("Warkop", "Futsal"), namaTempat(s.getRekomendasiHiburan()),
                        "hanya kategori pilihan, urut termurah");
                Uji.sama(3, s.getHiburanTerjangkau().size(), "daftar terjangkau tidak terpengaruh selera");

                Uji.ditolak(() -> s.ubahSeleraHiburan(List.of("Mancing")), "Kategori", "kategori asing ditolak");
                Uji.sama(2, s.getSeleraHiburan().size(), "selera lama tetap setelah input ditolak");
                Uji.ditolak(() -> s.tambahTempatHiburan("X", "x", "Malang (Kota)", 0, 1, TierAnggaran.HEMAT, "Mancing"),
                        "Kategori", "tempat berkategori asing ditolak");

                s.ubahSeleraHiburan(List.of());
                Uji.sama(3, s.getRekomendasiHiburan().size(), "kembali ke semua kategori");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Ubah transaksi: saldo disesuaikan sebesar selisih", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                Transaksi t = s.tambahTransaksi(LocalDate.of(2026, 11, 10), "Makan", "Nasi padang", 20_000);
                Uji.sama(1_980_000L, s.getSaldo(), "saldo setelah transaksi");

                s.ubahTransaksi(t.getIdTransaksi(), LocalDate.of(2026, 11, 11), "Hiburan", "Nonton", 50_000);
                Uji.sama(1_950_000L, s.getSaldo(), "nominal naik 30rb -> saldo turun 30rb");
                Uji.sama(1, s.getDaftarTransaksi().size(), "tetap satu transaksi");
                Transaksi baru = s.getDaftarTransaksi().get(0);
                Uji.sama(t.getIdTransaksi(), baru.getIdTransaksi(), "ID tidak berubah");
                Uji.sama("Hiburan", baru.getKategori(), "kategori berubah");
                Uji.sama(LocalDate.of(2026, 11, 11), baru.getTanggal(), "tanggal berubah");
                Uji.sama(50_000L, s.getTerpakaiHiburan(), "masuk pos hiburan");
                Uji.sama(0L, s.getTerpakaiMakan(), "keluar dari pos makan");

                s.ubahTransaksi(t.getIdTransaksi(), LocalDate.of(2026, 11, 11), "Makan", "Nonton", 10_000);
                Uji.sama(1_990_000L, s.getSaldo(), "nominal turun 40rb -> saldo kembali 40rb");

                Uji.ditolak(() -> s.ubahTransaksi(t.getIdTransaksi(), Uji.HARI_INI.plusDays(1), "Makan", "x", 1),
                        "masa depan", "tanggal masa depan ditolak");
                Uji.ditolak(() -> s.ubahTransaksi(t.getIdTransaksi(), Uji.HARI_INI, "Makan", "x", 5_000_000),
                        "Saldo tidak cukup", "kenaikan melebihi saldo ditolak");
                Uji.sama(1_990_000L, s.getSaldo(), "saldo utuh setelah perubahan ditolak");
                Uji.sama(10_000L, s.getDaftarTransaksi().get(0).getNominal(), "transaksi utuh setelah ditolak");
                Uji.ditolak(() -> s.ubahTransaksi("TRX-TIDAKADA", Uji.HARI_INI, "Makan", "x", 1),
                        "tidak ditemukan", "ID asing ditolak");

                // Batas konfirmasi: nominal lama dianggap sudah dikembalikan.
                long sisa = s.getSisaAnggaran();
                Uji.benar(!s.melebihiSisaAnggaran(sisa + 10_000, Uji.HARI_INI, t.getIdTransaksi()),
                        "ubah sampai sisa + nominal lama tidak dianggap melebihi");
                Uji.benar(s.melebihiSisaAnggaran(sisa + 10_001, Uji.HARI_INI, t.getIdTransaksi()),
                        "lebih dari itu dianggap melebihi");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Ubah tempat hiburan", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.tambahTempatHiburan("Warkop", "Lowokwaru", "Malang (Kota)", 5_000, 20_000, TierAnggaran.HEMAT,
                        "Nongkrong & nugas");
                s.tambahTempatHiburan("Futsal", "Lowokwaru", "Malang (Kota)", 15_000, 30_000, TierAnggaran.HEMAT,
                        "Olahraga");
                s.ubahTempatHiburan("warkop", "malang (kota)", "Warkop 24 jam", "Dinoyo", "Malang (Kota)",
                        8_000, 25_000, TierAnggaran.HEMAT, "Kuliner");
                TempatHiburan t = s.getDaftarTempatHiburan().get(0);
                Uji.sama("Warkop 24 jam", t.getNamaTempat(), "nama berubah, posisi tetap");
                Uji.sama("Dinoyo", t.getLokasi(), "lokasi berubah");
                Uji.sama("Kuliner", t.getKategori(), "kategori berubah");
                Uji.sama(8_000L, t.getBiayaMinimum(), "biaya berubah");
                Uji.ditolak(() -> s.ubahTempatHiburan("Warkop 24 jam", "Malang (Kota)", "Futsal", "x",
                        "Malang (Kota)", 0, 1, TierAnggaran.HEMAT, "Olahraga"), "sudah ada", "nama bentrok ditolak");
                Uji.ditolak(() -> s.ubahTempatHiburan("Tidak ada", "Malang (Kota)", "X", "x",
                        "Malang (Kota)", 0, 1, TierAnggaran.HEMAT, "Olahraga"), "tidak ditemukan", "tempat asing ditolak");
                s.ubahTempatHiburan("Futsal", "Malang (Kota)", "Futsal", "Lowokwaru", "Malang (Kota)",
                        20_000, 35_000, TierAnggaran.HEMAT, "Olahraga");
                Uji.sama(20_000L, s.getDaftarTempatHiburan().get(1).getBiayaMinimum(), "ubah tanpa ganti nama boleh");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Saring transaksi: kategori, rentang tanggal, kata kunci", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.tambahTransaksi(LocalDate.of(2026, 11, 2), "Makan", "Nasi padang", 20_000);
                s.tambahTransaksi(LocalDate.of(2026, 11, 5), "Hiburan", "Nonton bioskop", 45_000);
                s.tambahTransaksi(LocalDate.of(2026, 11, 9), "Makan", "Bakso", 15_000);
                s.tambahTransaksi(LocalDate.of(2026, 11, 12), "Transportasi", "Ojek ke kampus", 12_000);

                Uji.sama(4, s.saringTransaksi(null, null, null, null).size(), "tanpa saringan = semua");
                Uji.sama(4, s.saringTransaksi("", null, null, "  ").size(), "teks kosong = tanpa saringan");
                List<Transaksi> makan = s.saringTransaksi("makan", null, null, null);
                Uji.sama(2, makan.size(), "kategori tanpa membedakan huruf besar");
                Uji.sama("Bakso", makan.get(0).getKeterangan(), "hasil tetap terbaru dulu");
                Uji.sama(35_000L, SistemKeuangan.totalNominal(makan), "total hasil saringan");

                List<Transaksi> rentang = s.saringTransaksi(null, LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 9), null);
                Uji.sama(2, rentang.size(), "rentang tanggal inklusif di kedua ujung");
                Uji.sama(1, s.saringTransaksi(null, LocalDate.of(2026, 11, 10), null, null).size(), "hanya batas awal");
                Uji.sama(1, s.saringTransaksi(null, null, LocalDate.of(2026, 11, 2), null).size(), "hanya batas akhir");

                Uji.sama(1, s.saringTransaksi(null, null, null, "BIOSKOP").size(), "kata kunci keterangan");
                Uji.sama(1, s.saringTransaksi(null, null, null, "transport").size(), "kata kunci kategori");
                Uji.sama(0, s.saringTransaksi("Hiburan", null, null, "bakso").size(), "saringan digabung (AND)");
                Uji.sama(0L, SistemKeuangan.totalNominal(new ArrayList<>()), "total daftar kosong");
                Uji.ditolak(() -> s.saringTransaksi(null, LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 5), null),
                        "tidak boleh setelah", "rentang terbalik ditolak");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Laporan: riwayat periode dan perbandingan hari ke-N yang sama", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = Uji.sistemKosong(f);
                Uji.sama(0, s.getHariBerjalan(), "tanpa kiriman: hari berjalan 0");
                Uji.benar(s.getPerbandinganKategori().isEmpty(), "tanpa kiriman: tidak ada perbandingan");

                s.tambahKiriman(2_000_000, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 11, 1));
                s.tambahTransaksi(LocalDate.of(2026, 10, 3), "Makan", "Mie", 20_000);
                s.tambahTransaksi(LocalDate.of(2026, 10, 10), "Hiburan", "Karaoke", 60_000);
                s.tambahTransaksi(LocalDate.of(2026, 10, 25), "Makan", "Bakso", 30_000); // setelah hari ke-18
                Uji.benar(s.getPerbandinganKategori().isEmpty(), "satu periode saja: belum ada pembanding");

                s.tambahKiriman(2_000_000, TGL_1_NOV, null);
                s.tambahTransaksi(LocalDate.of(2026, 11, 2), "Makan", "Nasi", 25_000);
                s.tambahTransaksi(LocalDate.of(2026, 11, 5), "Jajan", "Boba", 15_000);

                Uji.sama(18, s.getHariBerjalan(), "18 November = hari ke-18");
                List<RingkasanPeriode> riwayat = s.getRiwayatPeriode();
                Uji.sama(2, riwayat.size(), "dua periode");
                Uji.sama(TGL_1_NOV, riwayat.get(0).getMulai(), "terbaru dulu");
                Uji.sama(LocalDate.of(2026, 10, 31), riwayat.get(1).getAkhir(), "akhir periode = sehari sebelum kiriman berikutnya");
                Uji.sama(110_000L, riwayat.get(1).getTotal(), "total Oktober penuh");
                Uji.sama(80_000L, riwayat.get(1).totalSampaiHariKe(18, null), "Oktober s/d hari ke-18");
                Uji.sama(20_000L, riwayat.get(1).totalSampaiHariKe(3, null), "batas hari inklusif");
                Uji.sama(0L, riwayat.get(1).totalSampaiHariKe(2, null), "sebelum transaksi pertama");
                Uji.sama(110_000L, riwayat.get(1).totalSampaiHariKe(99, null), "n melebihi periode dibatasi");
                Uji.sama(50_000L, riwayat.get(1).getPerKategori().get("Makan"), "per kategori seluruh periode");
                Uji.sama(Math.round(40_000 / 18.0), riwayat.get(0).rataRataHarian(18), "rata-rata harian dibulatkan");
                Uji.sama(LocalDate.of(2026, 10, 1), s.getPeriodeSebelumnya().getMulai(), "periode sebelumnya");

                List<PerbandinganKategori> banding = s.getPerbandinganKategori();
                Uji.sama(5, banding.size(), "satu baris per kategori");
                PerbandinganKategori makan = banding.get(0);
                Uji.sama("Makan", makan.kategori(), "urutan kategori tetap");
                Uji.sama(25_000L, makan.ini(), "makan periode ini");
                Uji.sama(20_000L, makan.lalu(), "makan periode lalu s/d hari ke-18 (bakso tgl 25 tidak ikut)");
                Uji.sama("Naik 25%", makan.keterangan(), "keterangan naik");
                Uji.sama("Baru", banding.get(1).keterangan(), "jajan baru muncul");
                Uji.sama("Turun 100%", banding.get(3).keterangan(), "hiburan turun");
                Uji.sama("-", banding.get(2).keterangan(), "transportasi nol di keduanya");
                Uji.sama("Sama", new PerbandinganKategori("X", 10_000, 10_000).keterangan(), "tidak berubah");
                Uji.benar(new PerbandinganKategori("X", 1, 0).perubahan() == null, "pembanding nol: perubahan null");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Preset catat cepat: tambah, catat hari ini, hapus, validasi", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = Uji.sistemKosong(f);
                s.tambahKiriman(2_000_000, TGL_1_NOV, null);
                PresetTransaksi kopi = s.tambahPreset("jajan", "  Kopi ", 8_000);
                Uji.sama("Jajan", kopi.getKategori(), "kategori dibakukan");
                Uji.sama("Kopi", kopi.getKeterangan(), "keterangan dirapikan");
                Uji.ditolak(() -> s.tambahPreset("Jajan", "kopi", 8_000), "sudah ada", "preset kembar ditolak");
                s.tambahPreset("Jajan", "Kopi", 10_000); // nominal beda boleh

                long saldo = s.getSaldo();
                s.catatDariPreset(kopi.getIdPreset());
                Uji.sama(saldo - 8_000, s.getSaldo(), "catat dari preset memotong saldo");
                Uji.sama(1, s.getDaftarTransaksi().size(), "satu transaksi tercatat");
                Uji.sama(s.hariIni(), s.getDaftarTransaksi().get(0).getTanggal(), "tanggal = hari ini");
                Uji.sama("Kopi", s.getDaftarTransaksi().get(0).getKeterangan(), "keterangan dari preset");

                Uji.ditolak(() -> s.tambahPreset("Makan", "", 10_000), "wajib", "keterangan kosong ditolak");
                Uji.ditolak(() -> s.tambahPreset("Makan", "Nasi", 0), "lebih dari Rp0", "nominal nol ditolak");
                Uji.ditolak(() -> s.tambahPreset("Belanja", "Sabun", 5_000), "tidak dikenal", "kategori asing ditolak");
                Uji.ditolak(() -> s.tambahPreset("Makan", "Nasi;telur", 5_000), "';'", "titik koma ditolak");
                for (int i = 0; i < SistemKeuangan.MAKS_PRESET - 2; i++) {
                    s.tambahPreset("Makan", "Menu " + i, 10_000);
                }
                Uji.ditolak(() -> s.tambahPreset("Makan", "Satu lagi", 10_000), "maksimal", "batas jumlah preset");

                s.hapusPreset(kopi.getIdPreset());
                Uji.sama(SistemKeuangan.MAKS_PRESET - 1, s.getDaftarPreset().size(), "preset terhapus");
                Uji.ditolak(() -> s.catatDariPreset(kopi.getIdPreset()), "tidak ditemukan", "preset terhapus tidak bisa dipakai");
                Uji.sama(1, s.getDaftarTransaksi().size(), "hapus preset tidak menyentuh transaksi");

                Uji.sama("8rb", util.RupiahFormatter.formatRingkas(8_000), "format ringkas ribuan");
                Uji.sama("1,5rb", util.RupiahFormatter.formatRingkas(1_500), "satu desimal");
                Uji.sama("2jt", util.RupiahFormatter.formatRingkas(2_000_000), "jutaan");
                Uji.sama("1,3jt", util.RupiahFormatter.formatRingkas(1_250_000), "dibulatkan ke atas");
                Uji.sama("Rp500", util.RupiahFormatter.formatRingkas(500), "di bawah seribu");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Tujuan tabungan: kebutuhan per bulan/hari, tenggat, nama unik", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = Uji.sistemKosong(f);
                // 18 Nov 2026 -> 17 Jan 2027 = 60 hari = 2 bulan.
                TujuanTabungan hp = s.tambahTujuan("  HP baru ", 1_000_000, 400_000, LocalDate.of(2027, 1, 17));
                Uji.sama("HP baru", hp.getNama(), "nama dirapikan");
                Uji.sama(600_000L, hp.getSisa(), "sisa");
                Uji.kira(0.4, hp.getRasio(), 1e-9, "rasio progres");
                Uji.sama(60L, hp.hariTersisa(s.hariIni()), "hari tersisa");
                Uji.sama(300_000L, hp.butuhPerBulan(s.hariIni()), "600rb / 2 bulan");
                Uji.sama(10_000L, hp.butuhPerHari(s.hariIni()), "600rb / 60 hari");

                // 61 hari dibulatkan ke 3 bulan, hasil dibulatkan ke atas.
                TujuanTabungan tiket = s.tambahTujuan("Tiket konser", 1_000_000, 0, LocalDate.of(2027, 1, 18));
                Uji.sama(333_334L, tiket.butuhPerBulan(s.hariIni()), "dibulatkan ke atas");
                TujuanTabungan darurat = s.tambahTujuan("Dana darurat", 500_000, 0, null);
                Uji.sama(0L, darurat.butuhPerBulan(s.hariIni()), "tanpa tenggat tidak dihitung");
                Uji.sama(633_334L, s.getTotalButuhPerBulan(), "total kebutuhan per bulan");

                Uji.ditolak(() -> s.tambahTujuan("hp BARU", 500_000, 0, null), "sudah ada", "nama kembar ditolak");
                Uji.ditolak(() -> s.tambahTujuan("Motor", 0, 0, null), "lebih dari Rp0", "target nol ditolak");
                Uji.ditolak(() -> s.tambahTujuan("Motor", 1_000, -1, null), "negatif", "terkumpul negatif ditolak");
                Uji.ditolak(() -> s.tambahTujuan("Motor", 1_000, 0, s.hariIni()), "setelah hari ini", "tenggat hari ini ditolak");
                Uji.ditolak(() -> s.tambahTujuan("Motor;bekas", 1_000, 0, null), "';'", "titik koma ditolak");

                s.ubahTujuan(hp.getIdTujuan(), "HP baru", 1_000_000, 1_200_000, hp.getTenggat());
                TujuanTabungan hpBaru = s.cariTujuan(hp.getIdTujuan());
                Uji.benar(hpBaru.isTercapai(), "terkumpul melebihi target = tercapai");
                Uji.sama(0L, hpBaru.getSisa(), "sisa tidak negatif");
                Uji.sama(0L, hpBaru.butuhPerBulan(s.hariIni()), "tercapai tidak butuh setoran");
                Uji.ditolak(() -> s.ubahTujuan(hp.getIdTujuan(), "Tiket konser", 1_000_000, 0, null), "sudah ada",
                        "ubah ke nama tujuan lain ditolak");
                Uji.sama("HP baru", s.cariTujuan(hp.getIdTujuan()).getNama(), "ubah gagal tidak mengubah apa pun");

                TujuanTabungan lewat = new TujuanTabungan("X", "Lama", 100_000, 20_000, LocalDate.of(2026, 11, 1));
                Uji.benar(lewat.isLewatTenggat(s.hariIni()), "lewat tenggat");
                Uji.sama(80_000L, lewat.butuhPerBulan(s.hariIni()), "lewat tenggat: butuh seluruh sisa");

                long saldo = s.getSaldo();
                s.hapusTujuan(tiket.getIdTujuan());
                Uji.sama(2, s.getDaftarTujuan().size(), "tujuan terhapus");
                Uji.sama(saldo, s.getSaldo(), "tujuan tidak menyentuh saldo");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Prediksi anggaran: kapan habis dibanding kiriman berikutnya", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan kosong = Uji.sistemKosong(f);
                Uji.benar(kosong.getPrediksiAnggaran() == null, "tanpa kiriman: tidak ada prediksi");

                SistemKeuangan s = skenarioDasar(f); // dana 855rb, hari ke-18, kiriman berikutnya 1 Des
                LocalDate desember = LocalDate.of(2026, 12, 1);
                PrediksiAnggaran p = s.getPrediksiAnggaran();
                Uji.benar(p.belumAdaData(), "belum ada belanja");
                Uji.benar(p.cukup(), "tanpa belanja dianggap cukup");
                Uji.sama(desember, p.kirimanBerikutnya(), "kiriman berikutnya");

                // 180rb / 18 hari = 10rb/hari; sisa 675rb cukup 67 hari lagi.
                s.tambahTransaksi(LocalDate.of(2026, 11, 2), "Makan", "Belanja bulanan", 180_000);
                p = s.getPrediksiAnggaran();
                Uji.sama(10_000L, p.rataPerHari(), "rata-rata per hari");
                Uji.sama(s.hariIni().plusDays(67), p.tanggalHabis(), "675rb / 10rb = 67 hari");
                Uji.benar(p.cukup(), "cukup sampai kiriman");
                Uji.sama(0L, p.hariKurang(), "tidak kurang");
                Uji.sama(675_000L / 13, p.batasAmanPerHari(), "batas aman = sisa / 13 hari");

                // 720rb / 18 = 40rb/hari; sisa 135rb habis 3 hari lagi (21 Nov), 9 hari sebelum kiriman.
                s.tambahTransaksi(LocalDate.of(2026, 11, 10), "Makan", "Traktir", 540_000);
                p = s.getPrediksiAnggaran();
                Uji.sama(40_000L, p.rataPerHari(), "rata-rata naik");
                Uji.sama(LocalDate.of(2026, 11, 21), p.tanggalHabis(), "perkiraan habis");
                Uji.benar(!p.cukup(), "tidak cukup");
                Uji.sama(9L, p.hariKurang(), "22 Nov s/d 30 Nov tanpa uang");
                Uji.sama(10_384L, p.batasAmanPerHari(), "135rb / 13 hari");

                // Sudah minus: habis hari ini, batas aman 0.
                s.tambahTransaksi(s.hariIni(), "Makan", "Bayar utang", 200_000);
                p = s.getPrediksiAnggaran();
                Uji.sama(s.hariIni(), p.tanggalHabis(), "sisa minus: habis hari ini");
                Uji.sama(12L, p.hariKurang(), "19 Nov s/d 30 Nov");
                Uji.sama(0L, p.batasAmanPerHari(), "batas aman tidak negatif");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Utang & patungan: bagi rata, lunas, saldo tidak tersentuh", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                long saldo = s.getSaldo();
                Utang u = s.tambahUtang(Utang.Jenis.UTANG, " Bima ", "", 20_000, s.hariIni());
                Uji.sama("Bima", u.getOrang(), "nama dirapikan");
                Uji.sama(10_000L, SistemKeuangan.bagianPatungan(30_000, 2), "30rb dibagi 3 orang");
                Uji.sama(33_334L, SistemKeuangan.bagianPatungan(100_000, 2), "dibulatkan ke atas");
                List<Utang> pat = s.tambahPatungan("Pizza", 100_000, List.of("Raka", " ", "Dinda"), s.hariIni());
                Uji.sama(2, pat.size(), "nama kosong diabaikan");
                Uji.sama(33_334L, pat.get(0).getNominal(), "bagian per teman");
                Uji.sama(66_668L, s.getTotalUtangBelumLunas(Utang.Jenis.PIUTANG), "total piutang");
                Uji.sama(20_000L, s.getTotalUtangBelumLunas(Utang.Jenis.UTANG), "total utang");
                s.setLunas(pat.get(0).getIdUtang(), true);
                Uji.sama(33_334L, s.getTotalUtangBelumLunas(Utang.Jenis.PIUTANG), "lunas tidak dihitung");
                Uji.benar(s.getDaftarUtang().get(s.getDaftarUtang().size() - 1).isLunas(), "lunas di urutan akhir");
                s.ubahUtang(u.getIdUtang(), Utang.Jenis.UTANG, "Bima", "Fotokopi", 25_000, s.hariIni());
                Uji.sama(25_000L, s.cariUtang(u.getIdUtang()).getNominal(), "nominal diubah");
                Uji.ditolak(() -> s.tambahPatungan("Kado", 50_000, List.of("Raka", "raka"), s.hariIni()), "dua kali",
                        "nama teman ganda ditolak");
                Uji.ditolak(() -> s.tambahPatungan("Kado", 50_000, List.of(" "), s.hariIni()), "minimal satu",
                        "tanpa teman ditolak");
                Uji.ditolak(() -> s.tambahUtang(Utang.Jenis.UTANG, "Ana", "", 0, s.hariIni()), "lebih dari Rp0",
                        "nominal nol ditolak");
                Uji.ditolak(() -> s.tambahUtang(Utang.Jenis.UTANG, "Ana", "", 1_000, s.hariIni().plusDays(1)),
                        "masa depan", "tanggal masa depan ditolak");
                s.hapusUtang(u.getIdUtang());
                Uji.sama(2, s.getDaftarUtang().size(), "terhapus");
                Uji.sama(saldo, s.getSaldo(), "utang tidak menyentuh saldo");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Ekspor laporan: CSV aman untuk Excel, HTML ter-escape", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.tambahTransaksi(LocalDate.of(2026, 11, 12), "Makan", "Nasi \"spesial\"", 25_000);
                s.tambahTransaksi(LocalDate.of(2026, 11, 3), "Jajan", "Es teh <besar> & roti", 8_000);
                service.RingkasanPeriode p = s.getRiwayatPeriode().get(0);
                String csv = service.EksporLaporan.csv(p);
                String[] baris = csv.split("\r\n");
                Uji.sama("Tanggal;Kategori;Keterangan;Nominal", baris[0], "header CSV");
                Uji.sama("2026-11-03;Jajan;Es teh <besar> & roti;8000", baris[1], "urut tanggal, nominal polos");
                Uji.sama("2026-11-12;Makan;\"Nasi \"\"spesial\"\"\";25000", baris[2], "tanda kutip di-escape");
                Uji.sama(";;Total;33000", baris[baris.length - 1], "baris total");
                Uji.sama("uangsaku-2026-11-01.csv", service.EksporLaporan.namaFile(p, "csv"), "nama file");
                String html = service.EksporLaporan.html(p, "Ana & Budi", 123_000L);
                Uji.benar(html.contains("Ana &amp; Budi"), "nama di-escape");
                Uji.benar(html.contains("Es teh &lt;besar&gt; &amp; roti"), "keterangan di-escape");
                Uji.benar(!html.contains("<besar>"), "tidak ada tag mentah dari data");
                Uji.benar(html.contains("Sisa anggaran"), "sisa anggaran untuk periode berjalan");
                Uji.benar(!service.EksporLaporan.html(p, "Ana", null).contains("Sisa anggaran"),
                        "periode selesai tanpa sisa anggaran");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Cadangan: buat, pulihkan, batalkan, tolak file asing", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                s.tambahUtang(Utang.Jenis.PIUTANG, "Raka", "Pizza", 30_000, s.hariIni());
                int transaksiAwal = s.getDaftarTransaksi().size();
                Path zip = f.resolve("luar").resolve("cadangan.zip");
                java.nio.file.Files.createDirectories(zip.getParent());
                Uji.benar(s.buatCadangan(zip) >= 5, "beberapa file masuk cadangan");

                s.tambahTransaksi(s.hariIni(), "Makan", "Setelah cadangan", 10_000);
                s.ubahPersentaseBudget(0.6, 0.4);
                Path otomatis = s.pulihkanCadangan(zip);
                Uji.sama(transaksiAwal, s.getDaftarTransaksi().size(), "transaksi kembali seperti cadangan");
                Uji.kira(0.70, s.getConfig().getPersenMakan(), 1e-9, "pengaturan ikut dipulihkan");
                Uji.sama(1, s.getDaftarUtang().size(), "utang ikut dipulihkan");
                Uji.benar(java.nio.file.Files.exists(otomatis), "salinan otomatis sebelum pulihkan");

                s.pulihkanCadangan(otomatis);
                Uji.sama(transaksiAwal + 1, s.getDaftarTransaksi().size(), "pemulihan bisa dibatalkan");
                Uji.kira(0.60, s.getConfig().getPersenMakan(), 1e-9, "pengaturan sebelum pulihkan kembali");

                Path asing = f.resolve("luar").resolve("asing.zip");
                try (java.util.zip.ZipOutputStream z = new java.util.zip.ZipOutputStream(
                        java.nio.file.Files.newOutputStream(asing))) {
                    z.putNextEntry(new java.util.zip.ZipEntry("../../jahat.csv"));
                    z.write("x".getBytes());
                    z.closeEntry();
                }
                Uji.ditolak(() -> s.pulihkanCadangan(asing), "bukan cadangan", "zip tanpa mahasiswa.csv ditolak");
                Uji.benar(!java.nio.file.Files.exists(f.resolve("jahat.csv")), "entri asing tidak ditulis");
                Uji.sama(transaksiAwal + 1, s.getDaftarTransaksi().size(), "penolakan tidak mengubah data");

                Path lama = f.resolve("luar").resolve("lama.zip");
                try (java.util.zip.ZipOutputStream z = new java.util.zip.ZipOutputStream(
                        java.nio.file.Files.newOutputStream(lama))) {
                    z.putNextEntry(new java.util.zip.ZipEntry("mahasiswa.csv"));
                    z.write(java.nio.file.Files.readAllBytes(f.resolve("data").resolve("mahasiswa.csv")));
                    z.closeEntry();
                }
                s.pulihkanCadangan(lama);
                Uji.sama(0, s.getDaftarUtang().size(), "file yang tidak ada di cadangan lama dikosongkan");
                Uji.sama(0, s.getDaftarTransaksi().size(), "bukan diisi data contoh");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Periode 1 hari: budget harian = dana tersedia", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = Uji.sistemKosong(f);
                s.tambahKiriman(300_000, Uji.HARI_INI, Uji.HARI_INI.plusDays(1));
                Uji.sama(1, s.getAnggaran().getJumlahHari(), "jumlah hari 1");
                Uji.sama(300_000L, s.getAnggaran().getBudgetHarian(), "harian = dana");
                Uji.ditolak(() -> s.tambahKiriman(100_000, Uji.HARI_INI, Uji.HARI_INI), "", "berikutnya = terima");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Kiriman: tanggal duplikat ditolak, ubah nominal hanya menggeser saldo sebesar selisih", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                Uji.ditolak(() -> s.tambahKiriman(1_000_000, TGL_1_NOV, null), "sudah ada", "tanggal sama");
                s.tambahTransaksi(LocalDate.of(2026, 11, 2), "Makan", "Bakso", 15_000);
                s.ubahKirimanAktif(2_500_000, TGL_1_NOV, null);
                Uji.sama(2_485_000L, s.getSaldo(), "saldo + selisih 500rb");
                Uji.sama(1_355_000L, s.getAnggaran().getDanaTersedia(), "dana tersedia ikut naik");
                Uji.ditolak(() -> s.ubahKirimanAktif(1, TGL_1_NOV, null), "Saldo tidak cukup",
                        "turun lebih dari saldo");
                Uji.sama(2_500_000L, s.getMahasiswa().getNominalKiriman(), "kiriman tidak berubah setelah ditolak");

                s.tambahKiriman(1_800_000, LocalDate.of(2026, 11, 15), null);
                Uji.sama(LocalDate.of(2026, 11, 15), s.getMahasiswa().getTanggalKiriman(), "kiriman terbaru jadi aktif");
                Uji.sama(4_285_000L, s.getSaldo(), "saldo bertambah kiriman baru");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Pengeluaran tetap: ubah, hapus, nama unik", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                Uji.ditolak(() -> s.tambahPengeluaranTetap("kos", "Kos", 1), "sudah ada", "nama duplikat");
                PengeluaranTetap bensin = cariTetap(s, "Bensin");
                s.ubahPengeluaranTetap(bensin.getIdPengeluaran(), "Bensin", "Bensin", 150_000);
                Uji.sama(975_000L, s.getTotalPengeluaranTetap(), "total setelah ubah");
                Uji.ditolak(() -> s.ubahPengeluaranTetap(bensin.getIdPengeluaran(), "Kos", "Bensin", 1), "sudah ada",
                        "ubah ke nama yang dipakai");
                s.hapusPengeluaranTetap(bensin.getIdPengeluaran());
                Uji.sama(825_000L, s.getTotalPengeluaranTetap(), "total setelah hapus");
                Uji.sama(975_000L, s.getAnggaran().getDanaTersedia(), "dana tersedia dihitung ulang");
                s.tambahPengeluaranTetap("Laundry", "Laundry", 40_000);
                Uji.benar(s.getKategoriPengeluaranTetap().contains("Laundry"), "kategori kustom muncul");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Polymorphism: total campuran PengeluaranTetap + PengeluaranHarian", () -> {
            PengeluaranTetap kos = new PengeluaranTetap("P1", "Kos", 700_000, PengeluaranTetap.KATEGORI_KOS);
            PengeluaranHarian makan = new PengeluaranHarian("H1", "Bakso", 15_000, "Makan");
            List<Pengeluaran> campur = new ArrayList<>(List.of(kos, makan));
            Uji.sama(715_000L, SistemKeuangan.hitungTotalBiaya(campur), "total normal");
            kos.setDitanggungOrangTua(true);
            Uji.sama(15_000L, SistemKeuangan.hitungTotalBiaya(campur), "kos ditanggung = 0");
            Uji.sama("Tetap", campur.get(0).getJenis(), "jenis tetap");
            Uji.sama("Harian", campur.get(1).getJenis(), "jenis harian");
        });

        Uji.kasus("Peringatan: budget harian, sisa menipis, pengeluaran tetap besar, tanpa duplikat", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                Uji.sama(0, s.getDaftarPeringatan().size(), "belum ada peringatan");
                s.tambahTransaksi(LocalDate.of(2026, 11, 5), "Makan", "Makan", 28_500);
                Uji.sama(0, hitungPeringatan(s, Peringatan.Jenis.BUDGET_HARIAN), "tepat sama budget harian belum");
                s.tambahTransaksi(LocalDate.of(2026, 11, 5), "Jajan", "Es", 1);
                Uji.sama(1, hitungPeringatan(s, Peringatan.Jenis.BUDGET_HARIAN), "lewat Rp1 -> peringatan");
                s.tambahTransaksi(LocalDate.of(2026, 11, 5), "Jajan", "Es lagi", 5_000);
                Uji.sama(1, hitungPeringatan(s, Peringatan.Jenis.BUDGET_HARIAN), "hari yang sama tidak dobel");

                Uji.benar(!s.isAnggaranMenipis(), "belum menipis");
                s.tambahTransaksi(Uji.HARI_INI, "Lainnya", "Laptop servis", 660_000);
                Uji.benar(s.isAnggaranMenipis(), "sisa < 20% dana");
                Uji.sama(1, hitungPeringatan(s, Peringatan.Jenis.SISA_MENIPIS), "peringatan sisa menipis");
                Uji.sama(2, hitungPeringatan(s, Peringatan.Jenis.BUDGET_HARIAN), "budget harian tanggal lain");

                Uji.sama(0, hitungPeringatan(s, Peringatan.Jenis.PENGELUARAN_TETAP_BESAR), "tetap masih < 60%");
                s.tambahPengeluaranTetap("Cicilan laptop", "Lainnya", 300_000);
                Uji.sama(1, hitungPeringatan(s, Peringatan.Jenis.PENGELUARAN_TETAP_BESAR), "tetap > 60% kiriman");
            } finally {
                Uji.hapusFolder(f);
            }
        });

        Uji.kasus("Konfigurasi persentase dan batas tier divalidasi", () -> {
            Path f = Uji.folderSementara();
            try {
                SistemKeuangan s = skenarioDasar(f);
                Uji.ditolak(() -> s.ubahPersentaseBudget(0.8, 0.3), "100%", "jumlah > 100%");
                s.ubahPersentaseBudget(0.6, 0.4);
                Uji.sama(513_000L, s.getAnggaran().getBudgetMakan(), "makan 60%");
                Uji.sama(342_000L, s.getAnggaran().getBudgetHiburan(), "hiburan 40%");
                Uji.ditolak(() -> s.ubahBatasTier(1_000_000, 900_000, 2_000_000), "naik", "batas tidak naik");
                s.ubahBatasTier(900_000, 1_400_000, 2_200_000);
                Uji.sama(TierAnggaran.HEMAT, s.getTierSaatIni().getNamaTier(), "855rb < 900rb jadi Hemat");
                Uji.ditolak(() -> s.ubahAmbangPeringatan(0, 0.6), "Ambang", "ambang 0");
            } finally {
                Uji.hapusFolder(f);
            }
        });
    }

    private static List<String> namaTempat(List<TempatHiburan> daftar) {
        List<String> hasil = new ArrayList<>();
        for (TempatHiburan t : daftar) {
            hasil.add(t.getNamaTempat());
        }
        return hasil;
    }

    private static PengeluaranTetap cariTetap(SistemKeuangan s, String nama) {
        for (PengeluaranTetap p : s.getDaftarPengeluaranTetap()) {
            if (p.getNamaPengeluaran().equals(nama)) {
                return p;
            }
        }
        throw new IllegalStateException("tidak ada " + nama);
    }
}

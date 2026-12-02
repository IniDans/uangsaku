# Sistem Manajemen Keuangan dan Uang Saku Mahasiswa Rantau

Aplikasi desktop Java Swing untuk membantu mahasiswa rantau mengatur uang kiriman sampai kiriman berikutnya.
Proyek mata kuliah Advanced Programming (OOP).

Tanpa database, tanpa server, tanpa API eksternal. Semua data disimpan sebagai file CSV di folder `data/`.

## Unduh aplikasi (Windows)

[![Unduh UangSaku untuk Windows](https://img.shields.io/badge/Unduh-UangSaku%20untuk%20Windows-0F766E?style=for-the-badge)](https://github.com/IniDans/uangsaku/releases/latest/download/UangSaku-windows.zip)

1. Unduh **[UangSaku-windows.zip](https://github.com/IniDans/uangsaku/releases/latest/download/UangSaku-windows.zip)** (sekitar 45 MB).
2. Ekstrak zip-nya, lalu jalankan `UangSaku\UangSaku.exe`.

Tidak perlu memasang Java, karena runtime-nya sudah ikut di dalam paket. Data tersimpan di folder `data\`
di samping `.exe`. Versi sebelumnya ada di halaman [Releases](https://github.com/IniDans/uangsaku/releases).

## Cara menjalankan

Kebutuhan: **JDK 17 atau lebih baru**. Tidak perlu Maven/Gradle atau library tambahan.

Skrip mencari JDK di `JAVA_HOME` terlebih dahulu, lalu di JDK bawaan extension VS Code
(`%USERPROFILE%\.vscode\extensions\oracleJdk-25`). Jika JDK Anda ada di tempat lain, set `JAVA_HOME`.

| Tujuan | Windows | Git Bash / Linux / macOS |
|---|---|---|
| Kompilasi saja | `build.bat` | `./build.sh` |
| Jalankan aplikasi | `run.bat` | `./run.sh` |
| Jalankan tes otomatis | `test.bat` | `./test.sh` |
| Buat aplikasi `.exe` | `package.bat` | - |

`package.bat` memakai `jpackage` dari JDK dan menghasilkan `dist\UangSaku\UangSaku.exe`.
Folder `dist\UangSaku` sudah membawa Java runtime sendiri, jadi bisa disalin ke komputer lain
tanpa memasang Java. Pindahkan satu folder utuh, jangan hanya file `.exe`-nya.
Data pengguna tersimpan di `dist\UangSaku\data\`.

### Menerbitkan versi baru

Rilis dibuat otomatis oleh GitHub Actions (`.github/workflows/release.yml`). Setelah perubahan di-push,
buat tag versi lalu push tag-nya:

```
git tag v1.1
git push origin v1.1
```

Workflow menjalankan tes, membuat `.exe` dengan versi sesuai tag, lalu menerbitkan rilis berisi
`UangSaku-windows.zip`. Tombol **Unduh** di atas selalu mengarah ke rilis terbaru, jadi tidak perlu diubah.

Jalankan dari folder proyek (skrip akan pindah ke folder itu sendiri). Hasil kompilasi masuk ke `out/`.
Saat pertama kali dibuka, isi `data/seed/` disalin ke `data/` dan `data/config.properties` dibuat dengan nilai default.

Manual tanpa skrip:

```
javac --release 17 -encoding UTF-8 -sourcepath src/main/java -d out/main src/main/java/Main.java
java -cp out/main Main
```

Untuk kembali ke data awal, tutup aplikasi lalu hapus `data/*.csv` dan `data/config.properties` (folder `data/seed/` jangan dihapus).

## Halaman aplikasi

| Halaman | Isi |
|---|---|
| Dashboard | Saldo, dana tersedia, sisa anggaran, budget harian/makan/hiburan, grafik pengeluaran per kategori, 5 peringatan terbaru, banner saran hemat saat anggaran menipis, dan **perkiraan kapan anggaran habis** dari rata-rata belanja harian: hijau bila cukup sampai kiriman berikutnya, oranye bila habis lebih awal (tooltip memberi batas belanja aman per hari). |
| Uang Kiriman | Catat kiriman baru (menambah saldo, memulai periode baru) atau koreksi kiriman aktif. Riwayat semua kiriman. |
| Pengeluaran Tetap | Tambah/ubah/hapus biaya rutin. Opsi "kos ditanggung orang tua". |
| Target Tabungan | Target tabungan bulanan (maksimal kiriman dikurangi pengeluaran tetap) dan **tujuan tabungan** seperti laptop atau mudik: progres terkumpul, tenggat, serta berapa yang perlu disisihkan per bulan dan per hari. Bila kebutuhan semua tujuan melebihi target bulanan, aplikasi menawarkan untuk menaikkannya. |
| Anggaran | Rincian perhitungan langkah demi langkah, tabel tier yang sudah dikali faktor kota, saran hemat. |
| Laporan | Pengeluaran per kategori dibanding periode kiriman sebelumnya pada hari ke-N yang sama (misal hari 1–18 vs hari 1–18), plus riwayat total setiap periode. Periode yang dipilih bisa **diekspor** ke CSV (untuk Excel/Google Sheets) atau HTML rapi yang siap dicetak dari browser. |
| Transaksi Harian | Catat, ubah, dan hapus pengeluaran harian (pilih baris di tabel untuk mengubah). **Catat cepat**: preset seperti "Kopi 8rb" mencatat transaksi hari ini sekali klik; simpan isian form sebagai preset baru lewat "+ Preset" (maksimal 8), klik kanan untuk mengisi form atau menghapus. Konfirmasi bila melebihi sisa anggaran. Riwayat bisa disaring per kategori, rentang tanggal, dan kata kunci, lengkap dengan total hasil saringan. |
| Rekomendasi Hiburan | Tempat di kota rantau yang terjangkau sisa budget hiburan, disaring sesuai selera (nongkrong & nugas, kuliner, olahraga, dll.); tambah, ubah, dan hapus data tempat. |
| Utang & Patungan | Catat utang dan piutang dengan teman (tandai lunas, ubah, hapus) dan **bagi tagihan patungan** rata ke beberapa teman sekaligus. Ringkasan total yang harus dibayar, ditagih, dan selisihnya. Hanya catatan, tidak mengubah saldo dompet. |
| Riwayat Peringatan | Semua peringatan beserta jumlah per jenis. |
| Pengaturan | Profil dan kota rantau, persentase makan/hiburan, batas tier, ambang peringatan, data kota dan faktor. **Cadangan data**: simpan semua data dan pengaturan ke satu file `.zip`, lalu pulihkan di laptop lain (data sebelumnya otomatis disalin ke `data/cadangan-sebelum-pulihkan.zip`). |

## Arsitektur

Aplikasi dibagi menjadi lima package dengan arah ketergantungan satu arah:

```
view  ──►  service  ──►  model
              │
              ├──►  repository  ──►  model
              └──►  util (dipakai semua layer)
```

| Package | Tanggung jawab |
|---|---|
| `model` | Entitas dan aturan validasinya (Mahasiswa, Dompet, Pengeluaran, dst.). Tidak tahu soal file atau GUI. |
| `service` | `SistemKeuangan`: koordinator. Menyimpan daftar data, menghitung ulang anggaran setiap ada perubahan, menerapkan faktor kota, rekomendasi hiburan, dan peringatan. |
| `repository` | `FileRepository`: baca/tulis CSV di folder `data/`. Menyalin seed dari `data/seed/` saat file belum ada. |
| `view` | Panel Swing. Hanya menampilkan data dan meneruskan input ke service. Tidak ada rumus keuangan di sini. |
| `util` | `RupiahFormatter`, `DateHelper`, `AppConfig`, `Validasi`. |

## Relasi antarkelas

```mermaid
classDiagram
    class Pengeluaran {
        <<abstract>>
        -idPengeluaran
        -namaPengeluaran
        -nominal
        -kategori
        +hitungBiaya()* long
    }
    Pengeluaran <|-- PengeluaranTetap
    Pengeluaran <|-- PengeluaranHarian
    Transaksi *-- PengeluaranHarian : komposisi
    Mahasiswa o-- Kiriman : kiriman aktif
    Mahasiswa o-- Kota : kota rantau
    SistemKeuangan --> Mahasiswa
    SistemKeuangan --> Dompet
    SistemKeuangan --> TargetTabungan
    SistemKeuangan --> Anggaran
    SistemKeuangan "1" --> "*" PengeluaranTetap
    SistemKeuangan "1" --> "*" Transaksi
    SistemKeuangan "1" --> "*" TempatHiburan
    SistemKeuangan "1" --> "*" Peringatan
    SistemKeuangan "1" --> "*" Kota
    SistemKeuangan ..> TierAnggaran : TierAnggaran.tentukanTier()
    SistemKeuangan --> FileRepository
    SistemKeuangan --> AppConfig
```

## Keputusan Desain

1. **Satu sumber kebenaran untuk saldo** (mencegah pengurangan ganda).
   - Kiriman → `Dompet.tambahSaldo()`.
   - Transaksi harian → `Dompet.kurangiSaldo()`. Hapus transaksi → saldo dikembalikan. Ubah transaksi → saldo hanya disesuaikan sebesar selisih nominal lama dan baru (ditolak bila saldo tidak cukup).
   - Pengeluaran tetap **tidak** mengubah saldo; nilainya hanya dicadangkan dalam perhitungan anggaran.
   - Sisa anggaran = Dana Tersedia − total transaksi pada periode aktif. Selalu dihitung ulang, tidak disimpan.
   - Akibatnya, saldo dompet = uang yang benar-benar ada (termasuk dana yang dicadangkan untuk pengeluaran tetap dan tabungan), sedangkan sisa anggaran = uang yang masih boleh dipakai untuk kebutuhan harian.
2. **Periode anggaran** dimulai tanggal kiriman diterima dan berakhir sebelum tanggal kiriman berikutnya. Default tanggal berikutnya = tanggal terima + 1 bulan. Jumlah hari minimal 1.
3. **Kelas tambahan**: `Kiriman` (riwayat kiriman) dan `Kota` (penyesuaian antarkota). `Mahasiswa` menyimpan kiriman aktif dan kota rantau. `Validasi` (util) menampung validasi teks/nominal yang dipakai banyak model agar tidak duplikat.
4. **Transaksi** menyimpan id, tanggal, dan sebuah `PengeluaranHarian` (komposisi). `tambahTransaksi()`, `ubahTransaksi()`, dan `hapusTransaksi()` ada di `SistemKeuangan` karena operasi itu mengelola daftar, bukan satu objek.
5. **Polymorphism**: `Pengeluaran.hitungBiaya()` abstract. `PengeluaranTetap` mengembalikan 0 jika kategorinya Kos dan kos ditanggung orang tua; `PengeluaranHarian` mengembalikan nominal. Total dihitung lewat `List<? extends Pengeluaran>` yang memanggil `hitungBiaya()`.
6. **Pos anggaran**: kategori Hiburan → Budget Hiburan. Makan, Jajan, Transportasi, Lainnya → Budget Makan/Kebutuhan.
7. **Konfigurasi** di `data/config.properties` (dibuat otomatis dengan nilai default): persentase makan 0,70 dan hiburan 0,30 (jumlah ≤ 1,0), batas tier Malang, ambang sisa menipis 20%, ambang pengeluaran tetap 60% dari kiriman. Bisa diubah dari halaman Pengaturan. Selera hiburan disimpan di kunci `hiburan.selera` (kategori dipisah koma; kosong = semua) dan diatur lewat chip **Selera Anda** di halaman Rekomendasi Hiburan.
8. **Target tabungan**: 0 ≤ target ≤ kiriman − total pengeluaran tetap. Jika lebih, input ditolak dan peringatan dibuat. Dana Tersedia tidak pernah negatif.
9. **Peringatan** dengan jenis dan tanggal yang sama tidak dibuat dua kali.
10. **Penyimpanan**: satu CSV per entitas di `data/`, ada header, delimiter `;`. Teks yang mengandung `;` ditolak. Tanggal di file memakai format ISO (`yyyy-MM-dd`) agar tidak ambigu; tampilan memakai format Indonesia. Baris rusak dilewati dan dicatat ke stderr.
11. **Rekomendasi hiburan**: tempat di kota mahasiswa dengan `biayaMinimum ≤ sisa budget hiburan` dan kategori yang termasuk selera mahasiswa (selera kosong = semua kategori), urut dari termurah.
12. **Nominal** memakai `long` (Rupiah tanpa desimal). Faktor/persentase memakai `double`, hasil kali dibulatkan dengan `Math.round`.

## Kota adaptif

Malang (Kota) adalah acuan dengan faktor 1,00. Data di `data/kota.csv`: `namaKota;umk;persenKenaikanHarga`.

- Jika `persenKenaikanHarga` diisi: `faktor = 1 + persen/100` (contoh: Surabaya diisi 10 → 1,10).
- Jika kosong: `faktor = umkKota / umkMalang` (contoh: 5.288.796 / 3.736.101 ≈ 1,416).
- Batas tier efektif = batas tier Malang × faktor. Persentase makan/hiburan tidak diskalakan.

**Catatan penting:** selisih UMK hanya pendekatan kasar untuk selisih harga. Upah minimum Surabaya 41,6% lebih tinggi dari Malang, tetapi harga makan dan kos belum tentu setinggi itu. Isi `persenKenaikanHarga` berdasarkan pengalaman nyata di kota tersebut.

UMK 2026 resmi yang dipakai sebagai seed: Kota Malang Rp3.736.101, Kabupaten Malang Rp3.802.862, Batu Rp3.562.484, Surabaya Rp5.288.796, Semarang Rp3.701.709, Kota Yogyakarta Rp2.827.593.

## Potensi kesalahan logika dan penanganannya

| Risiko | Penanganan |
|---|---|
| Saldo terpotong dua kali (oleh transaksi dan oleh perhitungan anggaran) | Lihat Keputusan Desain 1: anggaran tidak pernah mengubah saldo. |
| Dana tersedia negatif ketika pengeluaran tetap + target > kiriman | Dana tersedia di-clamp ke 0; target yang terlalu besar ditolak; peringatan dibuat. |
| Pembagian dengan nol untuk budget harian | Jumlah hari periode minimal 1. |
| Persentase makan + hiburan > 100% | Ditolak oleh `AppConfig`. |
| Biaya kos ikut terhitung padahal ditanggung orang tua | `PengeluaranTetap.hitungBiaya()` mengembalikan 0. |
| Transaksi di luar periode memengaruhi sisa anggaran | Hanya transaksi dalam periode aktif yang dihitung. |
| Mengubah nominal kiriman membuat saldo tidak konsisten | Saldo disesuaikan sebesar selisihnya saja. |
| Peringatan berulang setiap kali data berubah | Satu peringatan per jenis per tanggal. |
| File CSV rusak membuat aplikasi crash | Baris rusak dilewati, dicatat ke stderr. |
| Kota acuan dihapus sehingga faktor tidak bisa dihitung | Kota acuan tidak bisa dihapus. |

## Data dummy

Saat pertama kali dijalankan, isi `data/seed/` disalin ke `data/`. Semua seed adalah **data dummy – pengalaman pribadi**, bukan hasil survei:
profil mahasiswa, dua kiriman Rp2.000.000 (periode Oktober sebagai pembanding di Laporan, dan periode aktif 01/11/2026–01/12/2026), pengeluaran tetap (kos, kuota, bensin, servis), target tabungan Rp200.000, contoh transaksi, empat preset catat cepat (Makan siang, Bensin, Kopi, Parkir), tiga tujuan tabungan (Laptop baru, Mudik lebaran, Dana darurat), tiga catatan utang/patungan, dan contoh tempat hiburan dengan biaya estimasi.

## Empat pilar OOP di kode

| Pilar | Di mana | Penjelasan singkat |
|---|---|---|
| **Encapsulation** | `model/Pengeluaran.java:12-16`, `model/Dompet.java:13-31` | Atribut `private`; perubahan hanya lewat method yang memvalidasi. Saldo tidak bisa di-set langsung, hanya `tambahSaldo()`/`kurangiSaldo()`, dan `kurangiSaldo()` menolak saldo negatif. Daftar data di `service/SistemKeuangan.java:51-57` juga `private`; panel hanya menerima salinan baca. |
| **Inheritance** | `model/PengeluaranTetap.java:9`, `model/PengeluaranHarian.java:6` | Keduanya `extends Pengeluaran` dan memakai ulang id, nama, nominal, kategori, serta validasinya. Di GUI, semua halaman `extends BasePanel` (contoh `view/DashboardPanel.java:23`) dan mewarisi header, `jalankan()`, serta dialog. |
| **Polymorphism** | `model/PengeluaranTetap.java:23-29`, `model/PengeluaranHarian.java:17-20`, `service/SistemKeuangan.java:161-167` | `hitungBiaya()` di-override: pengeluaran tetap kategori Kos bernilai 0 bila ditanggung orang tua, pengeluaran harian selalu penuh. `hitungTotalBiaya(List<? extends Pengeluaran>)` memanggil `hitungBiaya()` tanpa tahu jenis aslinya. Di GUI, `DashboardFrame` memanggil `muatUlang()` pada setiap `BasePanel`. |
| **Abstraction** | `model/Pengeluaran.java:10,29,32`, `view/BasePanel.java:55` | `Pengeluaran` adalah kelas abstract dengan method abstract `hitungBiaya()` dan `getJenis()`; tidak bisa dibuat objeknya langsung. `BasePanel.muatUlang()` abstract: setiap halaman wajib menentukan cara menampilkan datanya. GUI hanya memanggil method `SistemKeuangan` tanpa tahu cara data disimpan ke CSV. |

Relasi lain: **komposisi** `Transaksi` memiliki satu `PengeluaranHarian` (`model/Transaksi.java:16`); **agregasi** `Mahasiswa` merujuk `Kota` dan `Kiriman` aktif.

## Mengganti data dummy dengan data Anda

Cara termudah: lewat aplikasi. Ubah nama dan kota di **Pengaturan**, catat kiriman di **Uang Kiriman**, isi biaya rutin di **Pengeluaran Tetap**, lalu hapus transaksi contoh di **Transaksi Harian**. Semua perubahan langsung tersimpan.

Atau edit CSV saat aplikasi tertutup (delimiter `;`, baris pertama header, tanggal `yyyy-MM-dd`, nominal tanpa titik):

| File | Kolom |
|---|---|
| `mahasiswa.csv` | `idMahasiswa;namaMahasiswa;statusKosDitanggung;namaKota` |
| `dompet.csv` | `idDompet;saldo` |
| `kiriman.csv` | `idKiriman;nominal;tanggalTerima;tanggalBerikutnya` |
| `pengeluaran_tetap.csv` | `idPengeluaran;namaPengeluaran;kategori;nominal` |
| `tabungan.csv` | `nominalTabungan` |
| `transaksi.csv` | `idTransaksi;tanggal;kategori;keterangan;nominal` (kategori: Makan, Jajan, Transportasi, Hiburan, Lainnya) |
| `tempat_hiburan.csv` | `namaTempat;lokasi;kota;biayaMinimum;biayaMaksimum;tier;kategori` (tier: Hemat, Sedang, Lumayan, Nyaman; kategori: Nongkrong & nugas, Kuliner, Taman & alam, Olahraga, Nonton & musik, Mal & thrifting, Wisata & museum, Lainnya). File lama tanpa kolom kategori tetap terbaca sebagai `Lainnya`. |
| `kota.csv` | `namaKota;umk;persenKenaikanHarga` |
| `preset_transaksi.csv` | `idPreset;kategori;keterangan;nominal` (preset catat cepat) |
| `tujuan_tabungan.csv` | `idTujuan;nama;target;terkumpul;tenggat` (tenggat `yyyy-MM-dd`, boleh kosong) |
| `utang.csv` | `idUtang;jenis;orang;keterangan;nominal;tanggal;lunas` (jenis `UTANG`/`PIUTANG`) |

Bila mengedit file langsung, pastikan `dompet.csv` sesuai (total kiriman − total transaksi), karena saldo disimpan, bukan dihitung ulang dari riwayat.
Untuk mengubah data awal bagi pengguna baru, edit file di `data/seed/` dengan format yang sama.

## Menambah kota baru

Di **Pengaturan → Kota dan faktor biaya hidup**: isi nama kota dan UMK, lalu salah satu:

- isi **Kenaikan harga (%)** sesuai pengalaman (misal 10 → harga 10% lebih mahal dari Malang, faktor 1,10), atau
- kosongkan agar faktor dihitung dari UMK ÷ UMK Malang.

Setelah itu pilih kota tersebut di **Profil** dan tambahkan tempat hiburannya di **Rekomendasi Hiburan**. Batas tier langsung ikut dikali faktor kota.

## Pengujian

### Otomatis (`test.bat` / `test.sh`)

Tes ditulis tanpa JUnit (`src/test/java`) agar tidak butuh library. Tanggal "hari ini" dipatok ke 18 November 2026 lewat `Clock`, dan setiap kasus memakai folder sementara.

- `LogikaAnggaranTest`: rumus dana tersedia, budget harian, 70/30, kos ditanggung (polymorphism), target tabungan melebihi batas, transaksi dan saldo, ubah transaksi menyesuaikan saldo sebesar selisih, hapus transaksi mengembalikan saldo, ubah tempat hiburan, saring transaksi (kategori, rentang tanggal, kata kunci, total), preset catat cepat (kembar, batas 8, catat hari ini, format ringkas "8rb"), tujuan tabungan (kebutuhan per bulan/hari dibulatkan ke atas, lewat tenggat, nama unik), prediksi anggaran habis (rata-rata harian, hari kurang sebelum kiriman, batas aman per hari, sisa minus), cadangan & pemulihan (bisa dibatalkan, zip asing ditolak), ekspor laporan (CSV ber-escape kutip, HTML ter-escape), utang & patungan (bagi rata dibulatkan ke atas, nama teman ganda, lunas, saldo tidak tersentuh), riwayat periode dan perbandingan per kategori pada hari ke-N yang sama, transaksi di luar periode, tier dan faktor kota (Malang, Surabaya persen/UMK), peringatan tidak ganda, validasi input.
- `RepositoryTest`: salin seed, simpan lalu muat ulang (round-trip), baris CSV rusak dilewati, `config.properties` rusak kembali ke default.

Hasil terakhir: **402 assertion lulus, 0 gagal**.

### Pemeriksaan GUI yang sudah dilakukan

- Kesepuluh halaman dibuka lewat tombol sidebar dari data seed baru, tanpa exception, dan tampilannya diperiksa.
- Aksi tambah transaksi lewat form: baris baru masuk `transaksi.csv` dan saldo berkurang sesuai nominal.
- `run.bat` dari salinan bersih: kompilasi, salin seed, dan jendela terbuka tanpa error.

### Checklist manual yang disarankan sebelum demo

- [ ] Tambah transaksi melebihi sisa anggaran: muncul konfirmasi; jika dibatalkan, tidak tercatat.
- [ ] Ketik kata kunci atau isi rentang tanggal di atas riwayat transaksi: tabel tersaring dan total di bawahnya berubah.
- [ ] Pilih transaksi di tabel, ubah nominalnya, klik **Simpan perubahan**: saldo bergeser sebesar selisih.
- [ ] Hapus transaksi: saldo kembali.
- [ ] Klik preset "Kopi 8rb" di Catat cepat: transaksi hari ini tercatat dan saldo berkurang Rp8.000.
- [ ] Buka **Laporan**: kolom "Perubahan" menunjukkan naik/turun per kategori dibanding hari yang sama periode lalu.
- [ ] Klik tujuan "Laptop baru" di Target Tabungan, naikkan Terkumpul, simpan: progres dan kebutuhan per bulan ikut berubah.
- [ ] Catat transaksi besar (misalnya Rp500.000): baris perkiraan di Dashboard berubah oranye "Habis ±tanggal, kurang N hari" dan tooltip-nya memberi batas belanja aman per hari.
- [ ] Di Utang & Patungan pilih "Bagi patungan", isi Rp100.000 dengan teman "Raka, Dinda": tercatat dua piutang Rp33.334 berstatus Tagih.
- [ ] Di Laporan klik "Ekspor HTML", simpan, lalu buka file-nya di browser: tampil ringkasan, porsi per kategori, dan daftar transaksi periode itu.
- [ ] Di Pengaturan klik "Buat cadangan", tambah satu transaksi, lalu "Pulihkan dari cadangan": transaksi tadi hilang dan data kembali seperti saat dicadangkan.
- [ ] Centang "kos ditanggung orang tua": dana tersedia naik sebesar biaya kos.
- [ ] Target tabungan di atas batas: ditolak dengan pesan.
- [ ] Ganti kota ke Surabaya: faktor dan batas tier berubah, rekomendasi hiburan mengikuti kota.
- [ ] Input salah (huruf di nominal, tanggal 31/02/2026): muncul pesan, isian tidak terhapus.
- [ ] Tutup lalu buka lagi aplikasi: semua data masih ada.

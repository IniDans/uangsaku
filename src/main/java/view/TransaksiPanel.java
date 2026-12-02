package view;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.Kiriman;
import model.PengeluaranHarian;
import model.Transaksi;
import service.SistemKeuangan;
import util.DateHelper;
import util.RupiahFormatter;

/** Mencatat pengeluaran harian. Setiap transaksi memotong saldo dan sisa anggaran. */
public class TransaksiPanel extends BasePanel {

    private final JTextField inputTanggal = new JTextField(10);
    private final JComboBox<String> pilihKategori = new JComboBox<>(PengeluaranHarian.DAFTAR_KATEGORI.toArray(new String[0]));
    private final JTextField inputKeterangan = new JTextField(16);
    private final JTextField inputNominal = new JTextField(12);
    private final JLabel nilaiSaldo = angka();
    private final JLabel nilaiSisa = angka();
    private final JLabel nilaiHarian = angka();
    private final JLabel nilaiHariIni = angka();
    private final JLabel nilaiHiburan = angka();
    private final DefaultTableModel model = Tema.modelTabel("Tanggal", "Kategori", "Keterangan", "Nominal", "Periode");
    private final JTable tabel = Tema.tabel(model, 3);
    private final List<Transaksi> tampil = new ArrayList<>();

    private static final String SEMUA_KATEGORI = "Semua kategori";
    private final JTextField saringKunci = Tema.kolomPetunjuk("Cari keterangan atau kategori", 12);
    private final JComboBox<String> saringKategori = new JComboBox<>(kategoriSaring());
    private final JTextField saringDari = Tema.kolomPetunjuk("dd/MM/yyyy", 8);
    private final JTextField saringSampai = Tema.kolomPetunjuk("dd/MM/yyyy", 8);
    private final JLabel hasilSaring = new JLabel(" ");

    public TransaksiPanel(SistemKeuangan sistem, Runnable penyegar) {
        super(sistem, penyegar, "Transaksi Harian",
                "Catat setiap pengeluaran harian. Makan, jajan, transportasi, dan lainnya masuk pos makan & kebutuhan.");

        JButton tambah = Tema.tombolPrimer("Tambah");
        tambah.addActionListener(e -> simpanTransaksi(null));
        JButton ubah = Tema.tombolSekunder("Simpan perubahan");
        ubah.addActionListener(e -> {
            Transaksi t = terpilih();
            if (t == null) {
                tampilkanError("Pilih transaksi di tabel terlebih dahulu.");
                return;
            }
            simpanTransaksi(t);
        });
        JButton hapus = Tema.tombolBahaya("Hapus");
        hapus.addActionListener(e -> hapusTransaksi());
        JButton bersih = Tema.tombolSekunder("Bersihkan");
        bersih.addActionListener(e -> bersihkanForm());

        Formulir form = new Formulir()
                .tambah("Tanggal", inputTanggal, "Format dd/MM/yyyy, tidak boleh di masa depan")
                .tambah("Kategori", pilihKategori)
                .tambah("Keterangan", inputKeterangan)
                .tambah("Nominal (Rp)", inputNominal);
        form.tombol(tambah, ubah, hapus, bersih);
        inputTanggal.setText(DateHelper.formatInput(sistem.hariIni()));

        // Ringkasan sebagai satu baris angka di atas, supaya form dan tabel mendapat tinggi penuh.
        PanelBulat ringkasan = new PanelBulat(new java.awt.GridLayout(1, 5, 20, 0));
        ringkasan.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        ringkasan.add(stat("Saldo dompet", nilaiSaldo));
        ringkasan.add(stat("Sisa anggaran", nilaiSisa));
        ringkasan.add(stat("Budget harian", nilaiHarian));
        ringkasan.add(stat("Terpakai hari ini", nilaiHariIni));
        ringkasan.add(stat("Sisa budget hiburan", nilaiHiburan));

        JPanel penahan = new JPanel(new BorderLayout());
        penahan.setOpaque(false);
        penahan.add(bagian("Catat atau ubah transaksi", form), BorderLayout.NORTH);
        Tema.kolomBadge(tabel, 4);
        // Memilih baris di tabel mengisi form, lalu "Simpan perubahan" memperbarui transaksi itu.
        tabel.getSelectionModel().addListSelectionListener(e -> {
            Transaksi t = terpilih();
            if (!e.getValueIsAdjusting() && t != null) {
                inputTanggal.setText(DateHelper.formatInput(t.getTanggal()));
                pilihKategori.setSelectedItem(t.getKategori());
                inputKeterangan.setText(t.getKeterangan());
                inputNominal.setText(RupiahFormatter.formatAngka(t.getNominal()));
            }
        });

        JPanel bawah = new JPanel(new BorderLayout(16, 0));
        bawah.setOpaque(false);
        bawah.add(Tema.lebarTetap(penahan, 360), BorderLayout.WEST);
        JPanel riwayat = new JPanel(new BorderLayout(0, 12));
        riwayat.setOpaque(false);
        riwayat.add(barSaring(), BorderLayout.NORTH);
        riwayat.add(Tema.gulir(tabel), BorderLayout.CENTER);
        hasilSaring.setFont(Tema.FONT_LABEL);
        riwayat.add(hasilSaring, BorderLayout.SOUTH);
        bawah.add(bagian("Riwayat transaksi (terbaru di atas)", riwayat), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(ringkasan, BorderLayout.NORTH);
        isi.add(bawah, BorderLayout.CENTER);
        getIsi().add(isi, BorderLayout.CENTER);
    }

    private static String[] kategoriSaring() {
        List<String> daftar = new ArrayList<>();
        daftar.add(SEMUA_KATEGORI);
        daftar.addAll(PengeluaranHarian.DAFTAR_KATEGORI);
        return daftar.toArray(new String[0]);
    }

    /** Kata kunci + kategori di baris pertama, rentang tanggal di baris kedua. Tabel tersaring saat mengetik. */
    private JPanel barSaring() {
        JPanel baris1 = new JPanel(new BorderLayout(8, 0));
        baris1.setOpaque(false);
        baris1.add(saringKunci, BorderLayout.CENTER);
        baris1.add(Tema.lebarTetap(saringKategori, 160), BorderLayout.EAST);

        JButton periode = Tema.tombolSekunder("Periode aktif");
        periode.setToolTipText("Tampilkan transaksi sejak kiriman aktif diterima");
        periode.addActionListener(e -> {
            Kiriman aktif = sistem.getMahasiswa().getKirimanAktif();
            if (aktif == null) {
                tampilkanError("Belum ada kiriman aktif.");
                return;
            }
            saringDari.setText(DateHelper.formatInput(aktif.getTanggalTerima()));
            saringSampai.setText("");
        });
        JButton reset = Tema.tombolSekunder("Reset");
        reset.addActionListener(e -> {
            saringKunci.setText("");
            saringDari.setText("");
            saringSampai.setText("");
            saringKategori.setSelectedIndex(0);
        });

        JPanel baris2 = new JPanel(new GridBagLayout());
        baris2.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.insets = new Insets(0, 0, 0, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        baris2.add(Tema.keterangan("Dari"), c);
        baris2.add(saringDari, c);
        baris2.add(Tema.keterangan("s/d"), c);
        baris2.add(saringSampai, c);
        c.weightx = 1;
        baris2.add(new JLabel(), c);
        c.weightx = 0;
        baris2.add(periode, c);
        c.insets = new Insets(0, 0, 0, 0);
        baris2.add(reset, c);

        DocumentListener ubah = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkanSaring();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkanSaring();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkanSaring();
            }
        };
        saringKunci.getDocument().addDocumentListener(ubah);
        saringDari.getDocument().addDocumentListener(ubah);
        saringSampai.getDocument().addDocumentListener(ubah);
        saringKategori.addActionListener(e -> terapkanSaring());

        JPanel bar = new JPanel(new BorderLayout(0, 8));
        bar.setOpaque(false);
        bar.add(baris1, BorderLayout.NORTH);
        bar.add(baris2, BorderLayout.SOUTH);
        return bar;
    }

    /** Tanggal saringan boleh kosong; null jika kosong. */
    private static LocalDate tanggalSaring(JTextField kolom, String nama) {
        return kolom.getText().isBlank() ? null : DateHelper.parseInput(kolom.getText(), nama);
    }

    private void terapkanSaring() {
        String kategori = saringKategori.getSelectedIndex() <= 0 ? null : (String) saringKategori.getSelectedItem();
        String galat = null;
        LocalDate dari = null;
        LocalDate sampai = null;
        try {
            dari = tanggalSaring(saringDari, "Tanggal awal");
        } catch (IllegalArgumentException e) {
            galat = "Tanggal awal belum valid (dd/MM/yyyy).";
        }
        try {
            sampai = tanggalSaring(saringSampai, "Tanggal akhir");
        } catch (IllegalArgumentException e) {
            galat = galat == null ? "Tanggal akhir belum valid (dd/MM/yyyy)." : "Rentang tanggal belum valid (dd/MM/yyyy).";
        }
        List<Transaksi> hasil;
        try {
            hasil = sistem.saringTransaksi(kategori, dari, sampai, saringKunci.getText());
        } catch (IllegalArgumentException e) {
            galat = e.getMessage();
            hasil = sistem.saringTransaksi(kategori, null, null, saringKunci.getText());
        }

        Kiriman aktif = sistem.getMahasiswa().getKirimanAktif();
        tampil.clear();
        tampil.addAll(hasil);
        model.setRowCount(0);
        for (Transaksi t : tampil) {
            boolean periodeIni = aktif != null && aktif.isDalamPeriode(t.getTanggal());
            model.addRow(new Object[] {
                DateHelper.formatIndonesia(t.getTanggal()), t.getKategori(), t.getKeterangan(),
                RupiahFormatter.format(t.getNominal()), periodeIni ? "Aktif" : "Lalu"
            });
        }

        int semua = sistem.getDaftarTransaksi().size();
        String total = "total " + RupiahFormatter.format(SistemKeuangan.totalNominal(tampil));
        if (galat != null) {
            hasilSaring.setText(galat);
            hasilSaring.setForeground(Tema.BAHAYA);
        } else if (tampil.isEmpty() && semua > 0) {
            hasilSaring.setText("Tidak ada transaksi yang cocok dengan saringan.");
            hasilSaring.setForeground(Tema.TEKS_SEKUNDER);
        } else {
            hasilSaring.setText((tampil.size() == semua ? semua + " transaksi" : tampil.size() + " dari " + semua
                    + " transaksi") + " \u00b7 " + total);
            hasilSaring.setForeground(Tema.TEKS);
        }
    }

    private static JLabel angka() {
        JLabel l = new JLabel("-");
        l.setFont(Tema.tebal(16f));
        l.setForeground(Tema.TEKS);
        return l;
    }

    private static JPanel stat(String judul, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel j = Tema.keterangan(judul);
        j.setFont(Tema.FONT_LABEL);
        p.add(j, BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    private Transaksi terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 || baris >= tampil.size() ? null : tampil.get(baris);
    }

    private void bersihkanForm() {
        tabel.clearSelection();
        inputTanggal.setText(DateHelper.formatInput(sistem.hariIni()));
        inputKeterangan.setText("");
        inputNominal.setText("");
        pilihKategori.setSelectedIndex(0);
    }

    /** @param lama null untuk transaksi baru, atau transaksi yang sedang diubah */
    private void simpanTransaksi(Transaksi lama) {
        final LocalDate tanggal;
        final long nominal;
        try {
            tanggal = DateHelper.parseInput(inputTanggal.getText(), "Tanggal");
            nominal = RupiahFormatter.parse(inputNominal.getText(), "Nominal");
        } catch (RuntimeException ex) {
            tampilkanError(ex.getMessage());
            return;
        }
        if (sistem.melebihiSisaAnggaran(nominal, tanggal, lama == null ? null : lama.getIdTransaksi())) {
            String pesan = "Transaksi " + RupiahFormatter.format(nominal) + " melebihi sisa anggaran "
                    + RupiahFormatter.format(sistem.getSisaAnggaran()) + ".\nTetap catat transaksi ini?";
            if (!konfirmasi(pesan, "Melebihi sisa anggaran")) {
                return;
            }
        }
        String kategori = (String) pilihKategori.getSelectedItem();
        String keterangan = inputKeterangan.getText();
        if (lama != null) {
            if (jalankan(() -> sistem.ubahTransaksi(lama.getIdTransaksi(), tanggal, kategori, keterangan, nominal))) {
                bersihkanForm();
                info("Transaksi diperbarui.");
            }
        } else if (jalankan(() -> sistem.tambahTransaksi(tanggal, kategori, keterangan, nominal))) {
            tabel.clearSelection();
            inputKeterangan.setText("");
            inputNominal.setText("");
            inputKeterangan.requestFocusInWindow();
        }
    }

    private void hapusTransaksi() {
        Transaksi t = terpilih();
        if (t == null) {
            tampilkanError("Pilih transaksi di tabel terlebih dahulu.");
            return;
        }
        String pesan = "Hapus transaksi \"" + t.getKeterangan() + "\" " + RupiahFormatter.format(t.getNominal())
                + "?\nSaldo akan dikembalikan.";
        if (konfirmasi(pesan, "Konfirmasi hapus") && jalankan(() -> sistem.hapusTransaksi(t.getIdTransaksi()))) {
            bersihkanForm();
        }
    }

    @Override
    public void muatUlang() {
        terapkanSaring();
        long sisa = sistem.getSisaAnggaran();
        long hariIni = sistem.getTotalTransaksiPadaTanggal(sistem.hariIni());
        long budgetHarian = sistem.getAnggaran().getBudgetHarian();
        nilaiSaldo.setText(RupiahFormatter.format(sistem.getSaldo()));
        nilaiSisa.setText(RupiahFormatter.format(sisa));
        nilaiSisa.setForeground(sisa < 0 ? Tema.BAHAYA : Tema.TEKS);
        nilaiHarian.setText(RupiahFormatter.format(budgetHarian));
        nilaiHariIni.setText(RupiahFormatter.format(hariIni));
        nilaiHariIni.setForeground(hariIni > budgetHarian ? Tema.BAHAYA : Tema.TEKS);
        nilaiHiburan.setText(RupiahFormatter.format(sistem.getSisaBudgetHiburan()));
        Tema.pasLebarKolom(tabel, 2);
    }
}

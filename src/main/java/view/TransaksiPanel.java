package view;

import java.awt.BorderLayout;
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
        bawah.add(bagian("Riwayat transaksi (terbaru di atas)", Tema.gulir(tabel)), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(ringkasan, BorderLayout.NORTH);
        isi.add(bawah, BorderLayout.CENTER);
        getIsi().add(isi, BorderLayout.CENTER);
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
        Kiriman aktif = sistem.getMahasiswa().getKirimanAktif();
        tampil.clear();
        tampil.addAll(sistem.getDaftarTransaksi());
        model.setRowCount(0);
        for (Transaksi t : tampil) {
            boolean periodeIni = aktif != null && aktif.isDalamPeriode(t.getTanggal());
            model.addRow(new Object[] {
                DateHelper.formatIndonesia(t.getTanggal()), t.getKategori(), t.getKeterangan(),
                RupiahFormatter.format(t.getNominal()), periodeIni ? "Aktif" : "Lalu"
            });
        }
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

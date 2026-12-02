package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import model.Utang;
import service.SistemKeuangan;
import util.DateHelper;
import util.RupiahFormatter;

/** Catatan utang-piutang dengan teman, termasuk membagi tagihan patungan. Tidak mengubah saldo dompet. */
public class UtangPanel extends BasePanel {

    private static final String KARTU_SATU = "satu";
    private static final String KARTU_PATUNGAN = "patungan";

    private final JLabel nilaiUtang = angka();
    private final JLabel ketUtang = Tema.keterangan(" ");
    private final JLabel nilaiPiutang = angka();
    private final JLabel ketPiutang = Tema.keterangan(" ");
    private final JLabel nilaiBersih = angka();
    private final JLabel ketBersih = Tema.keterangan(" ");

    // Form satu orang
    private final Chip modeSatu = new Chip("Satu orang");
    private final Chip modePatungan = new Chip("Bagi patungan");
    private final CardLayout kartuMode = new CardLayout();
    private final JPanel isiMode = new JPanel(kartuMode);
    private final Chip arahUtang = new Chip("Anda berutang");
    private final Chip arahPiutang = new Chip("Teman berutang");
    private final JTextField inputOrang = new JTextField(10);
    private final JTextField inputNominal = new JTextField(10);
    private final JTextField inputKeterangan = new JTextField(10);
    private final JTextField inputTanggal = new JTextField(10);
    private final JLabel judulForm = Tema.keterangan(" ");
    private JPanel deretMode;
    private final JButton tombolTambah = Tema.tombolPrimer("Tambah");
    private final JButton tombolBersih = Tema.tombolSekunder("Bersihkan");
    private final JButton tombolUbah = Tema.tombolPrimer("Simpan");
    private final JButton tombolLunas = Tema.tombolSekunder("Tandai lunas");
    private final JButton tombolHapus = Tema.tombolBahaya("Hapus");
    private final JButton tombolBatal = Tema.tombolSekunder("Batal");

    // Form patungan
    private final JTextField patKeterangan = new JTextField(10);
    private final JTextField patTotal = new JTextField(10);
    private final JTextField patTanggal = new JTextField(10);
    private final JTextField patTeman = new JTextField(16);
    private final JLabel patPratinjau = Tema.keterangan(" ");

    // Daftar
    private final Chip saringBelum = new Chip("Belum lunas");
    private final Chip saringSemua = new Chip("Semua");
    private final DefaultTableModel model = Tema.modelTabel("Tanggal", "Orang", "Keterangan", "Nominal", "Status");
    private final JTable tabel = Tema.tabel(model, 3);
    private final List<Utang> tampil = new ArrayList<>();
    private final JLabel hasil = new JLabel(" ");

    public UtangPanel(SistemKeuangan sistem, Runnable penyegar) {
        super(sistem, penyegar, "Utang & Patungan",
                "Catat siapa berutang ke siapa dan bagi tagihan bareng teman. Catatan ini tidak mengubah saldo dompet.");

        PanelBulat ringkasan = new PanelBulat(new GridLayout(1, 3, 20, 0));
        ringkasan.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        ringkasan.add(stat("Anda berutang", nilaiUtang, ketUtang));
        ringkasan.add(stat("Teman berutang ke Anda", nilaiPiutang, ketPiutang));
        ringkasan.add(stat("Selisih", nilaiBersih, ketBersih));

        JPanel kiri = new JPanel(new BorderLayout());
        kiri.setOpaque(false);
        kiri.add(bagian("Catat", panelForm()), BorderLayout.NORTH);

        JPanel bawah = new JPanel(new BorderLayout(16, 0));
        bawah.setOpaque(false);
        bawah.add(Tema.lebarTetap(kiri, 340), BorderLayout.WEST);
        bawah.add(bagian("Daftar utang & piutang", panelDaftar()), BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(ringkasan, BorderLayout.NORTH);
        isi.add(bawah, BorderLayout.CENTER);
        getIsi().add(isi, BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------ form

    private JPanel panelForm() {
        ButtonGroup grupMode = new ButtonGroup();
        deretMode = deret(grupMode, modeSatu, modePatungan);
        modeSatu.setSelected(true);
        modeSatu.addActionListener(e -> kartuMode.show(isiMode, KARTU_SATU));
        modePatungan.addActionListener(e -> {
            bersihkanForm();
            kartuMode.show(isiMode, KARTU_PATUNGAN);
            modePatungan.setSelected(true);
        });

        isiMode.setOpaque(false);
        isiMode.add(formSatu(), KARTU_SATU);
        isiMode.add(formPatungan(), KARTU_PATUNGAN);

        // Kepala form: pilihan mode, atau judul "Mengubah ..." saat sebuah catatan dipilih.
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                BorderFactory.createEmptyBorder(0, 0, 14, 0)));
        kepala.add(deretMode, BorderLayout.NORTH);
        kepala.add(judulForm, BorderLayout.SOUTH);

        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);
        panel.add(kepala, BorderLayout.NORTH);
        panel.add(isiMode, BorderLayout.CENTER);
        return panel;
    }

    private Formulir formSatu() {
        ButtonGroup grupArah = new ButtonGroup();
        JPanel deretArah = new JPanel(new BorderLayout(0, 6));
        deretArah.setOpaque(false);
        deretArah.add(Tema.label("Siapa yang berutang?"), BorderLayout.NORTH);
        deretArah.add(deret(grupArah, arahUtang, arahPiutang), BorderLayout.CENTER);
        arahPiutang.setSelected(true);
        arahUtang.setToolTipText("Anda meminjam uang atau dibayari teman");
        arahPiutang.setToolTipText("Teman meminjam uang atau Anda yang membayari");

        inputTanggal.setText(DateHelper.formatInput(sistem.hariIni()));
        inputTanggal.setToolTipText("Format dd/MM/yyyy");
        judulForm.setFont(Tema.tebal(13f));
        judulForm.setForeground(Tema.TEKS);
        judulForm.setVisible(false);

        tombolTambah.addActionListener(e -> simpan(null));
        tombolBersih.addActionListener(e -> bersihkanForm());
        tombolBatal.addActionListener(e -> bersihkanForm());
        tombolUbah.addActionListener(e -> {
            Utang u = terpilih();
            if (u != null) {
                simpan(u);
            }
        });
        tombolLunas.addActionListener(e -> ubahLunas());
        tombolHapus.addActionListener(e -> hapus());

        Formulir form = new Formulir()
                .tambahBebas(deretArah)
                .sejajar("Nama teman", inputOrang, "Nominal (Rp)", inputNominal)
                .sejajar("Keterangan", inputKeterangan, "Tanggal", inputTanggal);
        form.tombol(tombolTambah, tombolBersih, tombolUbah, tombolLunas, tombolHapus, tombolBatal);
        aturModeUbah(null);
        return form;
    }

    private Formulir formPatungan() {
        patTanggal.setText(DateHelper.formatInput(sistem.hariIni()));
        patTanggal.setToolTipText("Format dd/MM/yyyy");
        patKeterangan.setToolTipText("Misalnya: Pizza, Kado ulang tahun, Sewa villa");
        patPratinjau.setFont(Tema.FONT_LABEL);
        DocumentListener ubah = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiPratinjau();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiPratinjau();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiPratinjau();
            }
        };
        patTotal.getDocument().addDocumentListener(ubah);
        patTeman.getDocument().addDocumentListener(ubah);

        JButton bagi = Tema.tombolPrimer("Bagi patungan");
        bagi.addActionListener(e -> bagiPatungan());
        JButton bersih = Tema.tombolSekunder("Bersihkan");
        bersih.addActionListener(e -> bersihkanPatungan());

        Formulir form = new Formulir()
                .tambah("Untuk apa", patKeterangan)
                .sejajar("Total tagihan (Rp)", patTotal, "Tanggal", patTanggal)
                .tambah("Teman yang ikut", patTeman, "Pisahkan dengan koma, misalnya Raka, Dinda")
                .tambahBebas(patPratinjau);
        form.tombol(bagi, bersih);
        perbaruiPratinjau();
        return form;
    }

    private static JPanel deret(ButtonGroup grup, Chip... chip) {
        JPanel p = new JPanel(new Formulir.TataBungkus(6));
        p.setOpaque(false);
        for (Chip c : chip) {
            grup.add(c);
            p.add(c);
        }
        return p;
    }

    private List<String> namaTeman() {
        return Arrays.asList(patTeman.getText().split(","));
    }

    /** Pratinjau pembagian saat mengetik; pesan salah ditampilkan di tempat yang sama. */
    private void perbaruiPratinjau() {
        if (patTotal.getText().isBlank() || patTeman.getText().isBlank()) {
            patPratinjau.setText("Bagian tiap orang muncul di sini");
            patPratinjau.setForeground(Tema.TEKS_SEKUNDER);
            return;
        }
        try {
            long total = RupiahFormatter.parse(patTotal.getText(), "Total tagihan");
            int teman = SistemKeuangan.rapikanNamaTeman(namaTeman()).size();
            patPratinjau.setText((teman + 1) + " orang termasuk Anda: "
                    + RupiahFormatter.format(SistemKeuangan.bagianPatungan(total, teman)) + " per orang");
            patPratinjau.setForeground(Tema.TEKS);
        } catch (RuntimeException ex) {
            patPratinjau.setText(ex.getMessage());
            patPratinjau.setForeground(Tema.BAHAYA);
        }
    }

    private void bagiPatungan() {
        final LocalDate tanggal;
        final long total;
        try {
            tanggal = DateHelper.parseInput(patTanggal.getText(), "Tanggal");
            total = RupiahFormatter.parse(patTotal.getText(), "Total tagihan");
        } catch (RuntimeException ex) {
            tampilkanError(ex.getMessage());
            return;
        }
        List<Utang> dibuat = new ArrayList<>();
        if (jalankan(() -> dibuat.addAll(sistem.tambahPatungan(patKeterangan.getText(), total, namaTeman(), tanggal)))) {
            info(dibuat.size() + " teman dicatat berutang " + RupiahFormatter.format(dibuat.get(0).getNominal())
                    + ". Catat bagian Anda sendiri di Transaksi Harian.");
            bersihkanPatungan();
        }
    }

    private void bersihkanPatungan() {
        patKeterangan.setText("");
        patTotal.setText("");
        patTeman.setText("");
        patTanggal.setText(DateHelper.formatInput(sistem.hariIni()));
    }

    /** null = mode tambah. Selain itu form menampilkan catatan terpilih beserta tombol ubahnya. */
    private void aturModeUbah(Utang u) {
        boolean ubah = u != null;
        tombolTambah.setVisible(!ubah);
        tombolBersih.setVisible(!ubah);
        tombolUbah.setVisible(ubah);
        tombolLunas.setVisible(ubah);
        tombolHapus.setVisible(ubah);
        tombolBatal.setVisible(ubah);
        judulForm.setVisible(ubah);
        if (deretMode != null) {
            deretMode.setVisible(!ubah);
        }
        if (ubah) {
            judulForm.setText("Mengubah catatan " + u.getOrang());
            tombolLunas.setText(u.isLunas() ? "Belum lunas" : "Tandai lunas");
        }
        if (tombolTambah.getParent() != null) {
            tombolTambah.getParent().revalidate();
            tombolTambah.getParent().repaint();
        }
    }

    private void bersihkanForm() {
        tabel.clearSelection();
        aturModeUbah(null);
        inputOrang.setText("");
        inputNominal.setText("");
        inputKeterangan.setText("");
        inputTanggal.setText(DateHelper.formatInput(sistem.hariIni()));
    }

    private void simpan(Utang lama) {
        final LocalDate tanggal;
        final long nominal;
        try {
            nominal = RupiahFormatter.parse(inputNominal.getText(), "Nominal");
            tanggal = DateHelper.parseInput(inputTanggal.getText(), "Tanggal");
        } catch (RuntimeException ex) {
            tampilkanError(ex.getMessage());
            return;
        }
        Utang.Jenis jenis = arahUtang.isSelected() ? Utang.Jenis.UTANG : Utang.Jenis.PIUTANG;
        String orang = inputOrang.getText();
        String ket = inputKeterangan.getText();
        if (lama != null) {
            if (jalankan(() -> sistem.ubahUtang(lama.getIdUtang(), jenis, orang, ket, nominal, tanggal))) {
                bersihkanForm();
                info("Catatan diperbarui.");
            }
        } else if (jalankan(() -> sistem.tambahUtang(jenis, orang, ket, nominal, tanggal))) {
            bersihkanForm();
            inputOrang.requestFocusInWindow();
        }
    }

    private void ubahLunas() {
        Utang u = terpilih();
        if (u == null) {
            return;
        }
        boolean lunas = !u.isLunas();
        if (jalankan(() -> sistem.setLunas(u.getIdUtang(), lunas))) {
            bersihkanForm();
            info(lunas ? "Utang " + u.getOrang() + " " + RupiahFormatter.format(u.getNominal()) + " lunas."
                    : "Ditandai belum lunas.");
        }
    }

    private void hapus() {
        Utang u = terpilih();
        if (u == null) {
            return;
        }
        String pesan = "Hapus catatan " + u.getOrang() + " " + RupiahFormatter.format(u.getNominal()) + "?";
        if (konfirmasi(pesan, "Konfirmasi hapus") && jalankan(() -> sistem.hapusUtang(u.getIdUtang()))) {
            bersihkanForm();
        }
    }

    // ---------------------------------------------------------------- daftar

    private JPanel panelDaftar() {
        ButtonGroup grup = new ButtonGroup();
        JPanel saring = deret(grup, saringBelum, saringSemua);
        saringBelum.setSelected(true);
        saringBelum.addActionListener(e -> isiTabel());
        saringSemua.addActionListener(e -> isiTabel());

        Tema.kolomBadge(tabel, 4);
        tabel.setToolTipText("Tagih: teman berutang ke Anda. Bayar: Anda berutang ke teman.");
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            Utang u = terpilih();
            if (u == null) {
                aturModeUbah(null);
                return;
            }
            modeSatu.setSelected(true);
            kartuMode.show(isiMode, KARTU_SATU);
            aturModeUbah(u);
            (u.getJenis() == Utang.Jenis.UTANG ? arahUtang : arahPiutang).setSelected(true);
            inputOrang.setText(u.getOrang());
            inputNominal.setText(RupiahFormatter.formatAngka(u.getNominal()));
            inputKeterangan.setText(u.getKeterangan());
            inputTanggal.setText(DateHelper.formatInput(u.getTanggal()));
        });

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.add(saring, BorderLayout.NORTH);
        panel.add(Tema.gulir(tabel), BorderLayout.CENTER);
        hasil.setFont(Tema.FONT_LABEL);
        panel.add(hasil, BorderLayout.SOUTH);
        return panel;
    }

    /** "15 Nov" untuk tahun ini, lengkap dengan tahun bila berbeda. */
    private String tanggalPendek(LocalDate tanggal) {
        String teks = DateHelper.formatSingkat(tanggal);
        return tanggal.getYear() == sistem.hariIni().getYear() ? teks.substring(0, teks.length() - 5) : teks;
    }

    /** Badge yang sekaligus menunjukkan arah: Tagih (piutang) atau Bayar (utang Anda). */
    private static String status(Utang u) {
        if (u.isLunas()) {
            return "Lunas";
        }
        return u.getJenis() == Utang.Jenis.PIUTANG ? "Tagih" : "Bayar";
    }

    private Utang terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 || baris >= tampil.size() ? null : tampil.get(baris);
    }

    private void isiTabel() {
        List<Utang> semua = sistem.getDaftarUtang();
        tampil.clear();
        for (Utang u : semua) {
            if (saringSemua.isSelected() || !u.isLunas()) {
                tampil.add(u);
            }
        }
        model.setRowCount(0);
        for (Utang u : tampil) {
            model.addRow(new Object[] {
                tanggalPendek(u.getTanggal()), u.getOrang(), u.getKeterangan(), RupiahFormatter.format(u.getNominal()), status(u)
            });
        }
        Tema.pasLebarKolom(tabel, 2);

        long lunas = semua.stream().filter(Utang::isLunas).count();
        if (semua.isEmpty()) {
            hasil.setText("Belum ada catatan. Catat pinjaman atau bagi tagihan patungan di sebelah kiri.");
        } else if (tampil.isEmpty()) {
            hasil.setText("Semua sudah lunas. Pilih \"Semua\" untuk melihat riwayatnya.");
        } else {
            hasil.setText(semua.size() + " catatan · " + (semua.size() - lunas) + " belum lunas · "
                    + lunas + " lunas");
        }
        hasil.setForeground(semua.isEmpty() || tampil.isEmpty() ? Tema.TEKS_SEKUNDER : Tema.TEKS);
    }

    // ------------------------------------------------------------- ringkasan

    private static JLabel angka() {
        JLabel l = new JLabel("-");
        l.setFont(Tema.tebal(16f));
        l.setForeground(Tema.TEKS);
        return l;
    }

    private static JPanel stat(String judul, JLabel nilai, JLabel ket) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel j = Tema.keterangan(judul);
        j.setFont(Tema.FONT_LABEL);
        p.add(j, BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        p.add(ket, BorderLayout.SOUTH);
        return p;
    }

    private int jumlahBelumLunas(Utang.Jenis jenis) {
        int n = 0;
        for (Utang u : sistem.getDaftarUtang()) {
            if (u.getJenis() == jenis && !u.isLunas()) {
                n++;
            }
        }
        return n;
    }

    @Override
    public void muatUlang() {
        long utang = sistem.getTotalUtangBelumLunas(Utang.Jenis.UTANG);
        long piutang = sistem.getTotalUtangBelumLunas(Utang.Jenis.PIUTANG);
        nilaiUtang.setText(RupiahFormatter.format(utang));
        nilaiUtang.setForeground(utang > 0 ? Tema.WASPADA : Tema.TEKS);
        ketUtang.setText(jumlahBelumLunas(Utang.Jenis.UTANG) + " belum dibayar");
        nilaiPiutang.setText(RupiahFormatter.format(piutang));
        ketPiutang.setText(jumlahBelumLunas(Utang.Jenis.PIUTANG) + " belum ditagih");
        long bersih = piutang - utang;
        nilaiBersih.setText((bersih > 0 ? "+" : "") + RupiahFormatter.format(bersih));
        Color warna = bersih < 0 ? Tema.WASPADA : Tema.TEKS;
        nilaiBersih.setForeground(warna);
        ketBersih.setText(bersih == 0 ? "Impas" : bersih > 0 ? "Lebih banyak uang Anda di teman" : "Anda lebih banyak berutang");
        isiTabel();
        perbaruiPratinjau();
    }
}

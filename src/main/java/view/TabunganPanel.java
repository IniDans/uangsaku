package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import model.TujuanTabungan;
import service.SistemKeuangan;
import util.DateHelper;
import util.RupiahFormatter;

/** Target tabungan bulanan dan daftar tujuan tabungan (laptop, mudik, dana darurat). */
public class TabunganPanel extends BasePanel {

    private final JTextField inputTarget = new JTextField(14);
    private final DaftarNilai rincian = new DaftarNilai();

    private final JTextField inputNama = new JTextField(14);
    private final JTextField inputTujuan = new JTextField(10);
    private final JTextField inputTerkumpul = new JTextField(10);
    private final JTextField inputTenggat = new JTextField(10);
    private final JButton tombolTambah = Tema.tombolPrimer("Tambah tujuan");
    private final JButton tombolBersih = Tema.tombolSekunder("Bersihkan");
    private final JButton tombolUbah = Tema.tombolPrimer("Simpan perubahan");
    private final JButton tombolHapus = Tema.tombolBahaya("Hapus");
    private final JButton tombolBatal = Tema.tombolSekunder("Batal");
    private final JLabel judulForm = Tema.label("Tujuan baru");

    private final DashboardPanel.PanelLebar daftar = new DashboardPanel.PanelLebar();
    private final JLabel ringkasan = new JLabel(" ");
    private final JButton pakaiTarget = Tema.tombolSekunder("Naikkan target");
    private String idTerpilih;
    private long totalButuh;

    public TabunganPanel(SistemKeuangan sistem, Runnable penyegar) {
        super(sistem, penyegar, "Target Tabungan",
                "Uang yang disisihkan di awal periode, dan tujuan yang sedang Anda kumpulkan.");

        // ---- Target bulanan ----
        JButton simpan = Tema.tombolPrimer("Simpan target");
        simpan.addActionListener(e -> {
            if (jalankan(() -> sistem.setTargetTabungan(RupiahFormatter.parse(inputTarget.getText(), "Target tabungan")))) {
                info("Target tabungan disimpan. Anggaran sudah dihitung ulang.");
            }
        });
        JButton nol = Tema.tombolSekunder("Tanpa tabungan");
        nol.addActionListener(e -> {
            inputTarget.setText("0");
            jalankan(() -> sistem.setTargetTabungan(0));
        });
        Formulir formTarget = new Formulir()
                .tambah("Target tabungan bulanan (Rp)", inputTarget, "Isi 0 jika tidak menabung periode ini");
        formTarget.tombol(simpan, nol);


        // ---- Tujuan tabungan: form ----
        tombolTambah.addActionListener(e -> simpanTujuan(null));
        tombolUbah.addActionListener(e -> simpanTujuan(idTerpilih));
        tombolHapus.addActionListener(e -> {
            TujuanTabungan t = terpilih();
            if (t != null && konfirmasi("Hapus tujuan \"" + t.getNama() + "\"?", "Konfirmasi hapus")
                    && jalankan(() -> sistem.hapusTujuan(t.getIdTujuan()))) {
                pilih(null);
            }
        });
        tombolBersih.addActionListener(e -> pilih(null));
        tombolBatal.addActionListener(e -> pilih(null));
        inputTenggat.setToolTipText("dd/MM/yyyy. Kosongkan bila tanpa tenggat.");
        inputTerkumpul.setToolTipText("Naikkan angka ini setiap kali Anda menyetor ke tujuan ini.");

        judulForm.setForeground(Tema.PRIMER);
        Formulir formTujuan = new Formulir()
                .tambahBebas(judulForm)
                .sejajar("Nama tujuan", inputNama, "Target (Rp)", inputTujuan)
                .sejajar("Terkumpul (Rp)", inputTerkumpul, "Tenggat (opsional)", inputTenggat);
        formTujuan.tombol(tombolTambah, tombolBersih, tombolUbah, tombolHapus, tombolBatal);
        aturMode(false);

        // ---- Tujuan tabungan: daftar ----
        JScrollPane gulir = Tema.gulir(daftar);
        gulir.getViewport().setBackground(Tema.KARTU);
        ringkasan.setFont(Tema.FONT_LABEL);
        ringkasan.setForeground(Tema.TEKS_SEKUNDER);
        pakaiTarget.addActionListener(e -> {
            long nilai = totalButuh;
            if (jalankan(() -> sistem.setTargetTabungan(nilai))) {
                info("Target tabungan bulanan diubah ke " + RupiahFormatter.format(nilai) + ".");
            }
        });
        JPanel kaki = new JPanel(new BorderLayout(12, 0));
        kaki.setOpaque(false);
        kaki.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GARIS_HALUS),
                BorderFactory.createEmptyBorder(10, 0, 0, 0)));
        kaki.add(ringkasan, BorderLayout.CENTER);
        kaki.add(pakaiTarget, BorderLayout.EAST);
        JPanel kanan = new JPanel(new BorderLayout(0, 10));
        kanan.setOpaque(false);
        kanan.add(gulir, BorderLayout.CENTER);
        kanan.add(kaki, BorderLayout.SOUTH);

        // Dua kolom: kiri pengaturan (target bulanan, form tujuan), kanan hasil (perhitungan, progres).
        JPanel kolomKiri = new JPanel(new BorderLayout(0, 16));
        kolomKiri.setOpaque(false);
        kolomKiri.add(bagian("Atur target", formTarget), BorderLayout.NORTH);
        kolomKiri.add(bagian("Tujuan tabungan", formTujuan), BorderLayout.CENTER);
        JPanel kolomKanan = new JPanel(new BorderLayout(0, 16));
        kolomKanan.setOpaque(false);
        kolomKanan.add(bagian("Perhitungan", rincian), BorderLayout.NORTH);
        kolomKanan.add(bagian("Progres tujuan", kanan), BorderLayout.CENTER);
        getIsi().add(Tema.lebarTetap(kolomKiri, 340), BorderLayout.WEST);
        getIsi().add(kolomKanan, BorderLayout.CENTER);
    }

    private void simpanTujuan(String idLama) {
        boolean berhasil = jalankan(() -> {
            String nama = inputNama.getText();
            long target = RupiahFormatter.parse(inputTujuan.getText(), "Target");
            long terkumpul = inputTerkumpul.getText().isBlank() ? 0
                    : RupiahFormatter.parse(inputTerkumpul.getText(), "Terkumpul");
            LocalDate tenggat = inputTenggat.getText().isBlank() ? null
                    : DateHelper.parseInput(inputTenggat.getText(), "Tenggat");
            if (idLama == null) {
                sistem.tambahTujuan(nama, target, terkumpul, tenggat);
            } else {
                sistem.ubahTujuan(idLama, nama, target, terkumpul, tenggat);
            }
        });
        if (berhasil) {
            info(idLama == null ? "Tujuan \"" + inputNama.getText().trim() + "\" ditambahkan." : "Tujuan diperbarui.");
            pilih(null);
        }
    }

    private TujuanTabungan terpilih() {
        if (idTerpilih == null) {
            return null;
        }
        for (TujuanTabungan t : sistem.getDaftarTujuan()) {
            if (t.getIdTujuan().equals(idTerpilih)) {
                return t;
            }
        }
        return null;
    }

    /** Memilih tujuan untuk diubah (null = kembali ke mode tambah, form dikosongkan). */
    private void pilih(TujuanTabungan t) {
        idTerpilih = t == null ? null : t.getIdTujuan();
        aturMode(t != null);
        inputNama.setText(t == null ? "" : t.getNama());
        inputTujuan.setText(t == null ? "" : RupiahFormatter.formatAngka(t.getTarget()));
        inputTerkumpul.setText(t == null ? "" : RupiahFormatter.formatAngka(t.getTerkumpul()));
        inputTenggat.setText(t == null || t.getTenggat() == null ? "" : DateHelper.formatInput(t.getTenggat()));
        for (java.awt.Component c : daftar.getComponents()) {
            if (c instanceof BarisTujuan b) {
                b.setTerpilih(b.tujuan.getIdTujuan().equals(idTerpilih));
            }
        }
    }

    private void aturMode(boolean ubah) {
        TujuanTabungan t = ubah ? terpilih() : null;
        judulForm.setText(t == null ? " " : "Mengubah “" + t.getNama() + "”");
        judulForm.setVisible(ubah);
        tombolTambah.setVisible(!ubah);
        tombolBersih.setVisible(!ubah);
        tombolUbah.setVisible(ubah);
        tombolHapus.setVisible(ubah);
        tombolBatal.setVisible(ubah);
        if (tombolTambah.getParent() != null) {
            tombolTambah.getParent().revalidate();
            tombolTambah.getParent().repaint();
        }
    }

    @Override
    public void muatUlang() {
        if (inputTarget.getText().isBlank() || !inputTarget.hasFocus()) {
            inputTarget.setText(RupiahFormatter.formatAngka(sistem.getTargetTabungan()));
        }
        long kiriman = sistem.getMahasiswa().getNominalKiriman();
        long tetap = sistem.getTotalPengeluaranTetap();
        long batas = sistem.getBatasMaksimalTabungan();
        String sisaSetelahTabungan = RupiahFormatter.format(sistem.getAnggaran().getDanaTersedia());
        totalButuh = sistem.getTotalButuhPerBulan();
        long targetBulanan = sistem.getTargetTabungan();
        rincian.bersihkan()
                .baris("Uang kiriman aktif", RupiahFormatter.format(kiriman))
                .baris("Total pengeluaran tetap", "− " + RupiahFormatter.format(tetap))
                .total("Batas maksimal tabungan", RupiahFormatter.format(batas), Tema.TEKS)
                .baris("Target tabungan saat ini", RupiahFormatter.format(sistem.getTargetTabungan()))
                .baris("Dana tersedia setelah menabung", sisaSetelahTabungan)
                .baris("Kebutuhan semua tujuan", RupiahFormatter.format(totalButuh) + "/bulan",
                        totalButuh > targetBulanan ? Tema.WASPADA : Tema.TEKS)
                .catatan("Rumus: Dana tersedia = Kiriman − Pengeluaran tetap − Target tabungan")
                .selesai();

        LocalDate hariIni = sistem.hariIni();
        daftar.removeAll();
        java.util.List<TujuanTabungan> semua = sistem.getDaftarTujuan();
        if (semua.isEmpty()) {
            JLabel kosong = Tema.keterangan("Belum ada tujuan. Tambahkan lewat form di kiri, misalnya \"Laptop baru\".");
            kosong.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
            daftar.add(kosong);
        }
        for (TujuanTabungan t : semua) {
            BarisTujuan b = new BarisTujuan(t, hariIni);
            b.setTerpilih(t.getIdTujuan().equals(idTerpilih));
            daftar.add(b);
        }
        daftar.add(Box.createVerticalGlue());
        daftar.revalidate();
        daftar.repaint();
        if (idTerpilih != null && terpilih() == null) {
            pilih(null);
        }

        if (totalButuh == 0) {
            ringkasan.setText("Tidak ada tujuan bertenggat yang masih berjalan.");
            ringkasan.setForeground(Tema.TEKS_SEKUNDER);
            pakaiTarget.setVisible(false);
        } else if (totalButuh > targetBulanan) {
            ringkasan.setText("Target kurang " + RupiahFormatter.format(totalButuh - targetBulanan) + "/bulan");
            ringkasan.setToolTipText("Agar semua tujuan tercapai sebelum tenggat, sisihkan "
                    + RupiahFormatter.format(totalButuh) + " per bulan. Target bulanan saat ini "
                    + RupiahFormatter.format(targetBulanan) + ".");
            ringkasan.setForeground(Tema.WASPADA);
            pakaiTarget.setText("Naikkan ke " + RupiahFormatter.format(totalButuh));
            pakaiTarget.setToolTipText("Jadikan " + RupiahFormatter.format(totalButuh) + " sebagai target tabungan bulanan");
            pakaiTarget.setVisible(totalButuh <= sistem.getBatasMaksimalTabungan());
        } else {
            ringkasan.setText("Target bulanan cukup untuk semua tenggat");
            ringkasan.setToolTipText(null);
            ringkasan.setForeground(Tema.SUKSES);
            pakaiTarget.setVisible(false);
        }
    }

    /** Satu baris tujuan: nama, persen, batang progres, terkumpul, dan kebutuhan per bulan/hari. Klik untuk mengubah. */
    private final class BarisTujuan extends JComponent {
        private static final int TINGGI = 74;
        final TujuanTabungan tujuan;
        private final LocalDate hariIni;
        private boolean terpilih;
        private boolean disorot;

        BarisTujuan(TujuanTabungan tujuan, LocalDate hariIni) {
            this.tujuan = tujuan;
            this.hariIni = hariIni;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Klik untuk mengubah atau menghapus");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    pilih(terpilih ? null : tujuan);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    disorot = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    disorot = false;
                    repaint();
                }
            });
        }

        void setTerpilih(boolean terpilih) {
            this.terpilih = terpilih;
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(300, TINGGI);
        }

        @Override
        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, TINGGI);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Tema.halus(g2);
                int w = getWidth();
                if (terpilih || disorot) {
                    g2.setColor(terpilih ? Tema.PRIMER_MUDA : Tema.PERMUKAAN_REDUP);
                    g2.fillRoundRect(0, 2, w, TINGGI - 4, 12, 12);
                }
                int x = 12;
                int lebar = w - 24;

                // Status di kanan atas: persen, Tercapai, atau Lewat tenggat.
                Color warnaBatang;
                String status;
                Color warnaStatus;
                if (tujuan.isTercapai()) {
                    warnaBatang = Tema.SUKSES;
                    status = "Tercapai";
                    warnaStatus = Tema.SUKSES;
                } else if (tujuan.isLewatTenggat(hariIni)) {
                    warnaBatang = Tema.BAHAYA;
                    status = "Lewat tenggat";
                    warnaStatus = Tema.BAHAYA;
                } else {
                    warnaBatang = Tema.PRIMER;
                    status = Math.round(tujuan.getRasio() * 100) + "%";
                    warnaStatus = Tema.TEKS;
                }
                g2.setFont(Tema.FONT_LABEL);
                FontMetrics fmStatus = g2.getFontMetrics();
                int lebarStatus = fmStatus.stringWidth(status);
                g2.setColor(warnaStatus);
                g2.drawString(status, x + lebar - lebarStatus, 22);

                String tenggat = tujuan.getTenggat() == null ? ""
                        : "  ·  s/d " + DateHelper.formatSingkat(tujuan.getTenggat());
                g2.setFont(Tema.FONT_SUBJUDUL.deriveFont(14f));
                FontMetrics fmNama = g2.getFontMetrics();
                String nama = Tema.potong(tujuan.getNama(), fmNama, lebar - lebarStatus - 16);
                g2.setColor(Tema.TEKS);
                g2.drawString(nama, x, 22);
                if (!tenggat.isEmpty()) {
                    g2.setFont(Tema.FONT_KECIL);
                    FontMetrics fm = g2.getFontMetrics();
                    int sisa = lebar - lebarStatus - 16 - fmNama.stringWidth(nama);
                    g2.setColor(Tema.TEKS_PUDAR);
                    g2.drawString(Tema.potong(tenggat, fm, sisa), x + fmNama.stringWidth(nama), 22);
                }

                // Batang progres.
                int yBatang = 32;
                g2.setColor(terpilih ? Tema.KARTU : Tema.TRACK);
                g2.fillRoundRect(x, yBatang, lebar, 6, 6, 6);
                int isi = (int) Math.round(Math.min(1, tujuan.getRasio()) * lebar);
                if (tujuan.getTerkumpul() > 0) {
                    g2.setColor(warnaBatang);
                    g2.fillRoundRect(x, yBatang, Math.max(isi, 6), 6, 6, 6);
                }

                // Baris bawah: terkumpul dan kebutuhan.
                g2.setFont(Tema.FONT_KECIL);
                FontMetrics fm = g2.getFontMetrics();
                String kiri = RupiahFormatter.format(tujuan.getTerkumpul()) + " dari " + RupiahFormatter.format(tujuan.getTarget());
                String kanan;
                if (tujuan.isTercapai()) {
                    kanan = "Siap dipakai";
                } else if (tujuan.getTenggat() == null) {
                    kanan = "Kurang " + RupiahFormatter.format(tujuan.getSisa());
                } else if (tujuan.isLewatTenggat(hariIni)) {
                    kanan = "Kurang " + RupiahFormatter.format(tujuan.getSisa());
                } else {
                    kanan = RupiahFormatter.format(tujuan.butuhPerBulan(hariIni)) + "/bln · "
                            + RupiahFormatter.format(tujuan.butuhPerHari(hariIni)) + "/hari";
                }
                int lebarKanan = fm.stringWidth(kanan);
                g2.setColor(Tema.TEKS_SEKUNDER);
                g2.drawString(Tema.potong(kiri, fm, lebar - lebarKanan - 12), x, 58);
                g2.setColor(tujuan.isLewatTenggat(hariIni) ? Tema.BAHAYA : Tema.TEKS);
                g2.drawString(kanan, x + lebar - lebarKanan, 58);
            } finally {
                g2.dispose();
            }
        }
    }
}

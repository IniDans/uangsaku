package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import model.Anggaran;
import model.Kiriman;
import model.Mahasiswa;
import model.Peringatan;
import service.PrediksiAnggaran;
import service.SistemKeuangan;
import util.DateHelper;
import util.RupiahFormatter;

/** Halaman ringkasan: sisa anggaran, pos-pos budget, grafik kategori, dan peringatan terbaru. */
public class DashboardPanel extends BasePanel {

    private final PanelBulat banner = new PanelBulat(new BorderLayout(10, 0));
    private final JTextArea teksBanner = teksBungkus(Tema.FONT_BIASA, Tema.TEKS);

    // Kartu utama: sisa anggaran periode ini
    private final JLabel nilaiSisa = new JLabel("-");
    private final Meter meterSisa = new Meter(Tema.PRIMER, 8);
    private final JLabel ketSisa = Tema.keterangan(" ");
    private final JLabel ketPrediksi = Tema.keterangan(" ");
    private final JLabel nilaiHarian = angkaKecil();
    private final JLabel ketHarian = Tema.keterangan(" ");
    private final JLabel nilaiSaldo = angkaKecil();
    private final JLabel nilaiDana = angkaKecil();

    private final KartuInfo kartuMakan = new KartuInfo("Sisa budget makan & kebutuhan", Tema.DATA_KEBUTUHAN);
    private final KartuInfo kartuHiburan = new KartuInfo("Sisa budget hiburan", Tema.DATA_HIBURAN);
    private final DaftarNilai disisihkan = new DaftarNilai();

    private final GrafikBatang grafik = new GrafikBatang();
    private final PanelLebar daftarPeringatan = new PanelLebar();

    public DashboardPanel(SistemKeuangan sistem, Runnable penyegar) {
        super(sistem, penyegar, "Dashboard", "Ringkasan keuangan periode kiriman yang sedang berjalan.");

        JPanel atas = new JPanel();
        atas.setOpaque(false);
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));

        banner.warna(Tema.LATAR_WASPADA, Tema.WASPADA_GARIS).tanpaBayangan();
        banner.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 16));
        JLabel ikonBanner = new JLabel(new Ikon(Ikon.WASPADA, 20, Tema.WASPADA));
        ikonBanner.setVerticalAlignment(SwingConstants.TOP);
        banner.add(ikonBanner, BorderLayout.WEST);
        banner.add(teksBanner, BorderLayout.CENTER);
        rataKiri(banner);
        atas.add(banner);
        atas.add(Box.createVerticalStrut(16));

        JComponent utama = kartuUtama();
        rataKiri(utama);
        atas.add(utama);
        atas.add(Box.createVerticalStrut(16));

        JPanel pos = new JPanel(new GridLayout(1, 3, 16, 0));
        pos.setOpaque(false);
        pos.add(kartuMakan);
        pos.add(kartuHiburan);
        PanelBulat kartuSisih = new PanelBulat(new BorderLayout(0, 8));
        kartuSisih.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        JLabel judulSisih = Tema.keterangan("Disisihkan di awal periode");
        judulSisih.setFont(Tema.FONT_LABEL);
        kartuSisih.add(judulSisih, BorderLayout.NORTH);
        kartuSisih.add(disisihkan, BorderLayout.CENTER);
        pos.add(kartuSisih);
        rataKiri(pos);
        atas.add(pos);
        atas.add(Box.createVerticalStrut(16));
        getIsi().add(atas, BorderLayout.NORTH);

        JPanel bawah = new JPanel(new GridLayout(1, 2, 16, 0));
        bawah.setOpaque(false);
        bawah.add(bagian("Pengeluaran per kategori (periode ini)", grafik));
        bawah.add(bagian("Peringatan terbaru", Tema.gulir(daftarPeringatan)));
        bawah.setPreferredSize(new Dimension(400, 250));
        getIsi().add(bawah, BorderLayout.CENTER);
        ((BorderLayout) getIsi().getLayout()).setVgap(0);
    }

    private static final int LEBAR_SISA = 280;

    private JComponent kartuUtama() {
        PanelBulat kartu = new PanelBulat(new GridBagLayout());
        kartu.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel kiri = new JPanel() {
            // Lebar tetap agar angka besar dan baris perkiraan tidak terpotong di jendela sempit.
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                return new Dimension(Math.max(LEBAR_SISA, d.width), d.height);
            }

            @Override
            public Dimension getMinimumSize() {
                return new Dimension(LEBAR_SISA, super.getMinimumSize().height);
            }
        };
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        JLabel judul = Tema.keterangan("Sisa anggaran");
        judul.setFont(Tema.FONT_LABEL);
        nilaiSisa.setFont(Tema.FONT_ANGKA_BESAR);
        nilaiSisa.setForeground(Tema.TEKS);
        nilaiSisa.setBorder(BorderFactory.createEmptyBorder(4, 0, 12, 0));
        for (JComponent c : new JComponent[] {judul, nilaiSisa, meterSisa, ketSisa, ketPrediksi}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        ketSisa.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        ketPrediksi.setFont(Tema.FONT_LABEL);
        ketPrediksi.setIconTextGap(7);
        ketPrediksi.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        kiri.add(judul);
        kiri.add(nilaiSisa);
        kiri.add(meterSisa);
        kiri.add(ketSisa);
        kiri.add(ketPrediksi);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.gridx = 0;
        c.weightx = 1.5;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        kartu.add(kiri, c);

        c.gridx = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.VERTICAL;
        c.insets = new Insets(0, 28, 0, 4);
        JSeparator garis = new JSeparator(SwingConstants.VERTICAL);
        garis.setForeground(Tema.GARIS);
        kartu.add(garis, c);

        // Tiga statistik dalam grid sama lebar agar kolomnya sejajar rapi.
        JPanel stat = new JPanel(new java.awt.GridLayout(1, 3, 20, 0));
        stat.setOpaque(false);
        stat.add(statistik("Budget harian", nilaiHarian, ketHarian));
        stat.add(statistik("Saldo dompet", nilaiSaldo, Tema.keterangan("Uang yang benar-benar dipegang")));
        stat.add(statistik("Dana tersedia", nilaiDana, Tema.keterangan("Kiriman − tetap − tabungan")));
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 24, 0, 0);
        c.weightx = 2;
        c.gridx = 2;
        kartu.add(stat, c);
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, kartu.getPreferredSize().height));
        return kartu;
    }

    private static JPanel statistik(String judul, JLabel nilai, JLabel keterangan) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel j = Tema.keterangan(judul);
        j.setFont(Tema.FONT_LABEL);
        nilai.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        for (JComponent c : new JComponent[] {j, nilai, keterangan}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            p.add(c);
        }
        return p;
    }

    private static JLabel angkaKecil() {
        JLabel l = new JLabel("-");
        l.setFont(Tema.tebal(18f));
        l.setForeground(Tema.TEKS);
        return l;
    }

    private static JTextArea teksBungkus(java.awt.Font font, Color warna) {
        JTextArea t = new JTextArea();
        t.setEditable(false);
        t.setFocusable(false);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setOpaque(false);
        t.setFont(font);
        t.setForeground(warna);
        t.setBorder(BorderFactory.createEmptyBorder());
        return t;
    }

    @Override
    public void muatUlang() {
        Mahasiswa m = sistem.getMahasiswa();
        Anggaran a = sistem.getAnggaran();
        Kiriman aktif = m.getKirimanAktif();
        LocalDate hariIni = sistem.hariIni();

        setJudul("Halo, " + m.getNamaMahasiswa() + "!");
        String kota = m.getKota().getNamaKota() + " (faktor biaya "
                + String.format(Locale.forLanguageTag("id-ID"), "%.2f", sistem.getFaktorKota()) + ")";
        long sisaHari = aktif == null ? 0
                : Math.max(0, ChronoUnit.DAYS.between(hariIni, aktif.getTanggalBerikutnya()));
        if (aktif == null) {
            setDeskripsi("Kota rantau: " + kota + "  ·  Belum ada uang kiriman.");
        } else {
            setDeskripsi("Kota rantau: " + kota + "  ·  Tier " + sistem.getTierSaatIni().getNamaTier()
                    + "  ·  Periode " + DateHelper.formatIndonesia(aktif.getTanggalTerima()) + " – "
                    + DateHelper.formatIndonesia(aktif.getTanggalBerikutnya()) + " (" + a.getJumlahHari()
                    + " hari, sisa " + sisaHari + " hari)");
        }

        if (aktif == null) {
            teksBanner.setText("Belum ada uang kiriman. Buka menu Uang Kiriman untuk mencatat kiriman pertama.");
            banner.setVisible(true);
        } else if (sistem.isAnggaranMenipis()) {
            teksBanner.setText("Sisa anggaran menipis (" + RupiahFormatter.format(sistem.getSisaAnggaran())
                    + "). Saran: " + String.join(" ", Peringatan.SARAN_HEMAT));
            banner.setVisible(true);
        } else {
            banner.setVisible(false);
        }
        banner.getParent().getComponent(1).setVisible(banner.isVisible());

        long sisa = sistem.getSisaAnggaran();
        long dana = a.getDanaTersedia();
        long terpakai = sistem.getTotalTransaksiPeriode();
        nilaiSisa.setText(RupiahFormatter.format(sisa));
        nilaiSisa.setForeground(sisa < 0 ? Tema.BAHAYA : (sistem.isAnggaranMenipis() ? Tema.WASPADA : Tema.TEKS));
        meterSisa.setRasio(dana <= 0 ? (terpakai > 0 ? 2 : 0) : (double) terpakai / dana,
                sistem.isAnggaranMenipis() ? Tema.WASPADA : Tema.PRIMER);
        if (sisa < 0) {
            ketSisa.setText("Melebihi anggaran!  Terpakai " + RupiahFormatter.format(terpakai)
                    + " dari " + RupiahFormatter.format(dana));
            ketSisa.setForeground(Tema.BAHAYA);
        } else {
            ketSisa.setText("Terpakai " + RupiahFormatter.format(terpakai) + " dari "
                    + RupiahFormatter.format(dana));
            ketSisa.setForeground(Tema.TEKS_SEKUNDER);
        }

        isiPrediksi(sistem.getPrediksiAnggaran());

        long hariIniTotal = sistem.getTotalTransaksiPadaTanggal(hariIni);
        nilaiHarian.setText(RupiahFormatter.format(a.getBudgetHarian()));
        ketHarian.setText("Terpakai hari ini " + RupiahFormatter.format(hariIniTotal));
        ketHarian.setForeground(hariIniTotal > a.getBudgetHarian() ? Tema.BAHAYA : Tema.TEKS_SEKUNDER);
        nilaiSaldo.setText(RupiahFormatter.format(sistem.getSaldo()));
        nilaiDana.setText(RupiahFormatter.format(dana));

        long sisaMakan = sistem.getSisaBudgetMakan();
        kartuMakan.setNilai(RupiahFormatter.format(sisaMakan),
                "Terpakai " + RupiahFormatter.format(sistem.getTerpakaiMakan()) + " dari "
                        + RupiahFormatter.format(a.getBudgetMakan()) + " ("
                        + Tema.persen(sistem.getConfig().getPersenMakan()) + ")",
                sisaMakan < 0 ? Tema.BAHAYA : Tema.TEKS);
        kartuMakan.setPemakaian(rasio(sistem.getTerpakaiMakan(), a.getBudgetMakan()));
        long sisaHiburan = sistem.getSisaBudgetHiburan();
        kartuHiburan.setNilai(RupiahFormatter.format(sisaHiburan),
                "Terpakai " + RupiahFormatter.format(sistem.getTerpakaiHiburan()) + " dari "
                        + RupiahFormatter.format(a.getBudgetHiburan()) + " ("
                        + Tema.persen(sistem.getConfig().getPersenHiburan()) + ")",
                sisaHiburan < 0 ? Tema.BAHAYA : Tema.TEKS);
        kartuHiburan.setPemakaian(rasio(sistem.getTerpakaiHiburan(), a.getBudgetHiburan()));

        disisihkan.bersihkan()
                .baris("Pengeluaran tetap", RupiahFormatter.format(sistem.getTotalPengeluaranTetap()))
                .baris("Target tabungan", RupiahFormatter.format(sistem.getTargetTabungan()))
                .catatan(m.isStatusKosDitanggung() ? "Kos ditanggung orang tua" : "Termasuk biaya kos")
                .selesai();

        grafik.setData(sistem.getTotalPerKategoriPeriode());
        isiPeringatan(sistem.getDaftarPeringatan());
    }

    /** Satu baris perkiraan di bawah meter sisa anggaran; rinciannya di tooltip. */
    private void isiPrediksi(PrediksiAnggaran p) {
        if (p == null || p.belumAdaData()) {
            ketPrediksi.setText(p == null ? " " : "Belum ada belanja untuk diperkirakan");
            ketPrediksi.setForeground(Tema.TEKS_SEKUNDER);
            ketPrediksi.setIcon(null);
            ketPrediksi.setToolTipText(null);
            return;
        }
        String kiriman = tanpaTahun(p.kirimanBerikutnya());
        String rincian = "Rata-rata belanja " + RupiahFormatter.format(p.rataPerHari()) + "/hari sejak kiriman diterima.";
        Color warna;
        if (p.cukup()) {
            warna = Tema.SUKSES;
            ketPrediksi.setText("Cukup sampai kiriman " + kiriman);
            ketPrediksi.setToolTipText("<html>" + rincian
                    + "<br>Dengan pola ini sisa anggaran bertahan sampai kiriman berikutnya.</html>");
        } else {
            warna = Tema.WASPADA;
            ketPrediksi.setText("Habis ±" + tanpaTahun(p.tanggalHabis()) + ", kurang " + p.hariKurang() + " hari");
            ketPrediksi.setToolTipText("<html>" + rincian + "<br>Dengan pola ini anggaran habis sekitar "
                    + DateHelper.formatSingkat(p.tanggalHabis()) + ", " + p.hariKurang()
                    + " hari sebelum kiriman.<br>Agar cukup sampai " + kiriman + ", batasi belanja "
                    + RupiahFormatter.format(p.batasAmanPerHari()) + "/hari.</html>");
        }
        ketPrediksi.setForeground(warna);
        ketPrediksi.setIcon(new TitikWarna(warna));
    }

    private static String tanpaTahun(LocalDate tanggal) {
        String teks = DateHelper.formatSingkat(tanggal);
        return teks.substring(0, teks.length() - 5);
    }

    /** Titik bulat kecil sebagai penanda status di depan teks. */
    private record TitikWarna(Color warna) implements javax.swing.Icon {
        @Override
        public void paintIcon(java.awt.Component c, java.awt.Graphics g, int x, int y) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            Tema.halus(g2);
            g2.setColor(warna);
            g2.fillOval(x, y + 1, 7, 7);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 7;
        }

        @Override
        public int getIconHeight() {
            return 9;
        }
    }

    private static double rasio(long terpakai, long jatah) {
        if (jatah <= 0) {
            return terpakai > 0 ? 2 : 0;
        }
        return (double) terpakai / jatah;
    }

    private void isiPeringatan(List<Peringatan> peringatan) {
        daftarPeringatan.removeAll();
        if (peringatan.isEmpty()) {
            JPanel kosong = new JPanel(new BorderLayout(10, 0));
            kosong.setOpaque(false);
            kosong.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
            JLabel ikon = new JLabel(new Ikon(Ikon.CEK, 20, Tema.SUKSES));
            ikon.setVerticalAlignment(SwingConstants.TOP);
            kosong.add(ikon, BorderLayout.WEST);
            kosong.add(teksBungkus(Tema.FONT_BIASA, Tema.TEKS_SEKUNDER), BorderLayout.CENTER);
            ((JTextArea) kosong.getComponent(1)).setText("Belum ada peringatan. Pengeluaran masih terkendali.");
            kosong.setAlignmentX(LEFT_ALIGNMENT);
            daftarPeringatan.add(kosong);
        } else {
            for (int i = 0; i < Math.min(5, peringatan.size()); i++) {
                daftarPeringatan.add(barisPeringatan(peringatan.get(i), i > 0));
            }
        }
        daftarPeringatan.revalidate();
        daftarPeringatan.repaint();
    }

    private static JComponent barisPeringatan(Peringatan p, boolean garisAtas) {
        Color[] nada = Tema.nadaBadge(p.getJenis().getLabel());
        JPanel baris = new JPanel(new BorderLayout(12, 0));
        baris.setOpaque(false);
        baris.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(garisAtas ? 1 : 0, 0, 0, 0, Tema.GARIS_HALUS),
                BorderFactory.createEmptyBorder(garisAtas ? 10 : 2, 0, 10, 4)));

        JComponent ikon = new JComponent() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                Tema.halus(g2);
                g2.setColor(nada[0]);
                g2.fillOval(0, 0, 30, 30);
                g2.dispose();
                Ikon.gambar((java.awt.Graphics2D) g, Ikon.WASPADA, 6, 5, 18, nada[1]);
            }
        };
        ikon.setPreferredSize(new Dimension(30, 30));
        JPanel wadahIkon = new JPanel(new BorderLayout());
        wadahIkon.setOpaque(false);
        wadahIkon.add(ikon, BorderLayout.NORTH);

        JPanel teks = new JPanel(new BorderLayout(0, 2));
        teks.setOpaque(false);
        JPanel kepala = new JPanel(new BorderLayout(8, 0));
        kepala.setOpaque(false);
        JLabel jenis = new JLabel(p.getJenis().getLabel());
        jenis.setFont(Tema.FONT_LABEL);
        jenis.setForeground(Tema.TEKS);
        JLabel tanggal = Tema.keterangan(DateHelper.formatIndonesia(p.getTanggal()));
        kepala.add(jenis, BorderLayout.CENTER);
        kepala.add(tanggal, BorderLayout.EAST);
        JTextArea pesan = teksBungkus(Tema.FONT_KECIL, Tema.TEKS_SEKUNDER);
        pesan.setText(p.getPesan());
        teks.add(kepala, BorderLayout.NORTH);
        teks.add(pesan, BorderLayout.CENTER);

        baris.add(wadahIkon, BorderLayout.WEST);
        baris.add(teks, BorderLayout.CENTER);
        baris.setAlignmentX(LEFT_ALIGNMENT);
        return baris;
    }

    /** Panel bertumpuk yang selalu selebar viewport, agar teks panjang membungkus, bukan menggulir ke samping. */
    static final class PanelLebar extends JPanel implements Scrollable {
        PanelLebar() {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(Tema.KARTU);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return Math.max(16, r.height - 32);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}

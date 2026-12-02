package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Peringatan;
import service.SistemKeuangan;
import util.DateHelper;

/** Riwayat peringatan yang pernah muncul. Satu peringatan per jenis per tanggal. */
public class PeringatanPanel extends BasePanel {

    private final DefaultTableModel model = Tema.modelTabel("Tanggal", "Jenis", "Pesan");
    private final JTable tabel = Tema.tabel(model);
    private final JLabel[] angka = new JLabel[Peringatan.Jenis.values().length];
    private final LingkaranIkon[] ikon = new LingkaranIkon[Peringatan.Jenis.values().length];
    private final java.awt.CardLayout kartuIsi = new java.awt.CardLayout();
    private final JPanel wadahTabel = new JPanel(kartuIsi);

    public PeringatanPanel(SistemKeuangan sistem, Runnable penyegar) {
        super(sistem, penyegar, "Riwayat Peringatan",
                "Muncul saat budget harian terlampaui, sisa menipis, pengeluaran tetap terlalu besar, "
                        + "atau target tabungan tidak bisa dipenuhi.");
        Tema.kolomBadge(tabel, 1);

        JPanel ringkasan = new JPanel(new GridLayout(1, angka.length, 12, 0));
        ringkasan.setOpaque(false);
        for (Peringatan.Jenis j : Peringatan.Jenis.values()) {
            ringkasan.add(kartuJumlah(j));
        }
        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(ringkasan, BorderLayout.NORTH);
        wadahTabel.setOpaque(false);
        wadahTabel.add(Tema.gulir(tabel), "tabel");
        wadahTabel.add(kosong(), "kosong");
        isi.add(bagian("Semua peringatan (terbaru di atas)", wadahTabel), BorderLayout.CENTER);
        getIsi().add(isi, BorderLayout.CENTER);
    }

    private static JPanel kosong() {
        JPanel p = new JPanel(new java.awt.GridBagLayout());
        p.setOpaque(false);
        JLabel l = new JLabel("Belum ada peringatan. Pengeluaran masih terkendali.",
                new Ikon(Ikon.CEK, 18, Tema.SUKSES), JLabel.CENTER);
        l.setFont(Tema.FONT_BIASA);
        l.setForeground(Tema.TEKS_SEKUNDER);
        l.setIconTextGap(8);
        p.add(l);
        return p;
    }

    private JPanel kartuJumlah(Peringatan.Jenis jenis) {
        Color[] nada = Tema.nadaBadge(jenis.getLabel());
        PanelBulat kartu = new PanelBulat(new BorderLayout(12, 0));
        kartu.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        ikon[jenis.ordinal()] = new LingkaranIkon(nada);
        JLabel labelIkon = new JLabel(ikon[jenis.ordinal()]);
        labelIkon.setVerticalAlignment(JLabel.TOP);
        JLabel nilai = new JLabel("0");
        nilai.setFont(Tema.FONT_ANGKA);
        nilai.setForeground(Tema.TEKS);
        angka[jenis.ordinal()] = nilai;
        javax.swing.JTextArea nama = Tema.teksBungkus(jenis.getLabel());
        nama.setRows(2);
        JPanel teks = new JPanel(new BorderLayout());
        teks.setOpaque(false);
        teks.add(nilai, BorderLayout.NORTH);
        teks.add(nama, BorderLayout.CENTER);
        kartu.add(labelIkon, BorderLayout.WEST);
        kartu.add(teks, BorderLayout.CENTER);
        return kartu;
    }

    /** Lingkaran berwarna lembut dengan ikon peringatan di tengah. */
    private static final class LingkaranIkon implements Icon {
        private final Color[] warnaJenis;
        private Color[] nada;

        LingkaranIkon(Color[] nada) {
            this.warnaJenis = nada;
            this.nada = nada;
        }

        /** Jenis yang belum pernah muncul ditampilkan netral agar tidak terkesan ada masalah. */
        void setAda(boolean ada) {
            nada = ada ? warnaJenis : new Color[] {Tema.NETRAL_MUDA, Tema.TEKS_PUDAR};
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.halus(g2);
            g2.setColor(nada[0]);
            g2.fillOval(x, y, 36, 36);
            Ikon.gambar(g2, Ikon.WASPADA, x + 9, y + 9, 18, nada[1]);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 36;
        }

        @Override
        public int getIconHeight() {
            return 36;
        }
    }

    @Override
    public void muatUlang() {
        model.setRowCount(0);
        int[] jumlah = new int[Peringatan.Jenis.values().length];
        for (Peringatan p : sistem.getDaftarPeringatan()) {
            model.addRow(new Object[] {DateHelper.formatIndonesia(p.getTanggal()), p.getJenis().getLabel(), p.getPesan()});
            jumlah[p.getJenis().ordinal()]++;
        }
        for (Peringatan.Jenis j : Peringatan.Jenis.values()) {
            angka[j.ordinal()].setText(String.valueOf(jumlah[j.ordinal()]));
            ikon[j.ordinal()].setAda(jumlah[j.ordinal()] > 0);
        }
        kartuIsi.show(wadahTabel, model.getRowCount() == 0 ? "kosong" : "tabel");
        repaint();
        Tema.pasLebarKolom(tabel, 2);
    }
}

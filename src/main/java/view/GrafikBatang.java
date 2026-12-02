package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.ToolTipManager;
import model.PengeluaranHarian;
import util.RupiahFormatter;

/**
 * Grafik batang mendatar (Graphics2D) untuk total pengeluaran per kategori.
 * Warna mengikuti pos anggaran: hiburan oranye, kategori lain masuk pos makan & kebutuhan (teal).
 */
public class GrafikBatang extends JComponent {

    private static final int TINGGI_BATANG = 16;
    private static final int JARAK_BARIS = 34;
    private static final int ATAS = 34;

    private List<Map.Entry<String, Long>> data = new ArrayList<>();
    private long total;
    private int sorot = -1;

    public GrafikBatang() {
        setPreferredSize(new Dimension(420, 230));
        setOpaque(false);
        ToolTipManager.sharedInstance().registerComponent(this);
        MouseAdapter tikus = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int baru = barisDi(e.getY());
                if (baru != sorot) {
                    sorot = baru;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                sorot = -1;
                repaint();
            }
        };
        addMouseListener(tikus);
        addMouseMotionListener(tikus);
    }

    public void setData(Map<String, Long> data) {
        List<Map.Entry<String, Long>> isi = new ArrayList<>(new LinkedHashMap<>(data).entrySet());
        isi.removeIf(e -> e.getValue() == null || e.getValue() <= 0);
        isi.sort((a, b) -> Long.compare(b.getValue(), a.getValue()));
        this.data = isi;
        total = 0;
        for (Map.Entry<String, Long> e : isi) {
            total += e.getValue();
        }
        sorot = -1;
        repaint();
    }

    private static Color warna(String kategori) {
        return PengeluaranHarian.KATEGORI_HIBURAN.equalsIgnoreCase(kategori) ? Tema.DATA_HIBURAN : Tema.DATA_KEBUTUHAN;
    }

    private int barisDi(int y) {
        int i = (y - ATAS) / JARAK_BARIS;
        return y >= ATAS && i >= 0 && i < data.size() ? i : -1;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = barisDi(e.getY());
        if (i < 0) {
            return null;
        }
        Map.Entry<String, Long> d = data.get(i);
        return d.getKey() + ": " + RupiahFormatter.format(d.getValue()) + " · "
                + Math.round(d.getValue() * 100.0 / total) + "% dari total";
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Tema.halus(g2);
            int lebar = getWidth();
            if (data.isEmpty()) {
                gambarKosong(g2, lebar, getHeight());
                return;
            }
            gambarLegenda(g2);

            g2.setFont(Tema.FONT_BIASA);
            FontMetrics fm = g2.getFontMetrics();
            int kolomLabel = 0;
            for (Map.Entry<String, Long> e : data) {
                kolomLabel = Math.max(kolomLabel, fm.stringWidth(e.getKey()));
            }
            kolomLabel += 14;
            g2.setFont(Tema.FONT_LABEL);
            FontMetrics fn = g2.getFontMetrics();
            int kolomNilai = fn.stringWidth(RupiahFormatter.format(data.get(0).getValue())) + 12;
            int areaBatang = Math.max(20, lebar - kolomLabel - kolomNilai);
            long maks = data.get(0).getValue();

            for (int i = 0; i < data.size(); i++) {
                Map.Entry<String, Long> e = data.get(i);
                int yBaris = ATAS + i * JARAK_BARIS;
                int yBatang = yBaris + (JARAK_BARIS - TINGGI_BATANG) / 2;
                if (i == sorot) {
                    g2.setColor(Tema.PERMUKAAN_REDUP);
                    g2.fillRoundRect(-4, yBaris + 2, lebar + 4, JARAK_BARIS - 4, 8, 8);
                }
                g2.setFont(Tema.FONT_BIASA);
                g2.setColor(Tema.TEKS_SEKUNDER);
                g2.drawString(e.getKey(), 0, yBatang + (TINGGI_BATANG - fm.getHeight()) / 2 + fm.getAscent());

                int panjang = (int) Math.max(4, Math.round((double) e.getValue() / maks * areaBatang));
                g2.setColor(Tema.TRACK);
                g2.fillRect(kolomLabel, yBatang, 1, TINGGI_BATANG);
                g2.setColor(warna(e.getKey()));
                // Ujung kiri menempel pada garis dasar (siku), ujung kanan membulat 4px.
                g2.fillRoundRect(kolomLabel, yBatang, panjang, TINGGI_BATANG, 8, 8);
                g2.fillRect(kolomLabel, yBatang, Math.min(panjang, 6), TINGGI_BATANG);

                g2.setFont(Tema.FONT_LABEL);
                g2.setColor(Tema.TEKS);
                g2.drawString(RupiahFormatter.format(e.getValue()), kolomLabel + panjang + 8,
                        yBatang + (TINGGI_BATANG - fn.getHeight()) / 2 + fn.getAscent());
            }
        } finally {
            g2.dispose();
        }
    }

    private void gambarLegenda(Graphics2D g2) {
        g2.setFont(Tema.FONT_KECIL);
        FontMetrics fm = g2.getFontMetrics();
        int x = 0;
        String[] nama = {"Pos makan & kebutuhan", "Pos hiburan"};
        Color[] warna = {Tema.DATA_KEBUTUHAN, Tema.DATA_HIBURAN};
        for (int i = 0; i < nama.length; i++) {
            g2.setColor(warna[i]);
            g2.fillRoundRect(x, 4, 10, 10, 3, 3);
            g2.setColor(Tema.TEKS_SEKUNDER);
            g2.drawString(nama[i], x + 16, 4 + (10 - fm.getHeight()) / 2 + fm.getAscent());
            x += 16 + fm.stringWidth(nama[i]) + 20;
        }
    }

    private static void gambarKosong(Graphics2D g2, int lebar, int tinggi) {
        String kosong = "Belum ada transaksi pada periode ini.";
        g2.setFont(Tema.FONT_BIASA);
        FontMetrics fm = g2.getFontMetrics();
        int cy = tinggi / 2 - 18;
        Ikon.gambar(g2, Ikon.GRAFIK, (lebar - 28) / 2.0, cy - 14, 28, Tema.TEKS_PUDAR);
        g2.setColor(Tema.TEKS_SEKUNDER);
        g2.drawString(kosong, (lebar - fm.stringWidth(kosong)) / 2, cy + 22 + fm.getAscent());
    }
}

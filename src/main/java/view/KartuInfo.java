package view;

import java.awt.Color;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;

/**
 * Kartu ringkasan: judul kecil, angka utama, batang pemakaian opsional, dan keterangan.
 * Warna aksen dipakai untuk batang pemakaian, bukan sebagai garis tepi.
 */
public class KartuInfo extends PanelBulat {

    private final JLabel nilai = new JLabel("-");
    private final JLabel catatan = new JLabel(" ");
    private final Meter meter;
    private final Color aksen;

    public KartuInfo(String judul) {
        this(judul, null);
    }

    /** @param aksen warna batang pemakaian; null = kartu tanpa batang */
    public KartuInfo(String judul, Color aksen) {
        this.aksen = aksen;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel labelJudul = Tema.keterangan(judul);
        labelJudul.setFont(Tema.FONT_LABEL);
        nilai.setFont(Tema.FONT_ANGKA);
        nilai.setForeground(Tema.TEKS);
        nilai.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        catatan.setFont(Tema.FONT_KECIL);
        catatan.setForeground(Tema.TEKS_SEKUNDER);
        tambah(labelJudul);
        tambah(nilai);
        if (aksen != null) {
            meter = new Meter(aksen, 6);
            tambah(Box.createVerticalStrut(12));
            tambah(meter);
            tambah(Box.createVerticalStrut(8));
        } else {
            meter = null;
            tambah(Box.createVerticalStrut(4));
        }
        tambah(catatan);
    }

    private void tambah(Component c) {
        if (c instanceof javax.swing.JComponent) {
            ((javax.swing.JComponent) c).setAlignmentX(LEFT_ALIGNMENT);
        }
        add(c);
    }

    public void setNilai(String teks, String keterangan) {
        setNilai(teks, keterangan, Tema.TEKS);
    }

    public void setNilai(String teks, String keterangan, Color warnaNilai) {
        nilai.setText(teks);
        nilai.setForeground(warnaNilai);
        catatan.setText(keterangan == null || keterangan.isEmpty() ? " " : keterangan);
        catatan.setToolTipText(keterangan);
    }

    /** Mengisi batang pemakaian (hanya untuk kartu yang dibuat dengan warna aksen). */
    public void setPemakaian(double rasio) {
        if (meter != null) {
            meter.setRasio(rasio, aksen);
        }
    }
}

package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

/**
 * Batang pemakaian: berapa bagian dari sebuah jatah yang sudah terpakai.
 * Lewat dari 100% batang menjadi merah penuh.
 */
public class Meter extends JComponent {

    private double rasio;
    private Color warna;
    private final int tebal;

    public Meter(Color warna, int tebal) {
        this.warna = warna;
        this.tebal = tebal;
        setOpaque(false);
    }

    /** @param rasio 0 = kosong, 1 = penuh; lebih dari 1 = melebihi jatah */
    public void setRasio(double rasio, Color warna) {
        this.rasio = Double.isNaN(rasio) ? 0 : Math.max(0, rasio);
        this.warna = warna;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(120, tebal);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, tebal);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Tema.halus(g2);
            int w = getWidth();
            int y = (getHeight() - tebal) / 2;
            g2.setColor(Tema.TRACK);
            g2.fillRoundRect(0, y, w, tebal, tebal, tebal);
            if (rasio > 0) {
                int isi = (int) Math.round(Math.min(1, rasio) * w);
                isi = Math.max(isi, tebal);
                g2.setColor(rasio > 1 ? Tema.BAHAYA : warna);
                g2.fillRoundRect(0, y, isi, tebal, tebal, tebal);
            }
        } finally {
            g2.dispose();
        }
    }
}

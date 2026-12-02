package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/** Tombol bersudut bulat dengan status hover, tekan, fokus, dan nonaktif yang digambar sendiri. */
public class Tombol extends JButton {

    public enum Gaya { PRIMER, SEKUNDER, BAHAYA }

    private final Gaya gaya;

    public Tombol(String teks, Gaya gaya) {
        super(teks);
        this.gaya = gaya;
        setFont(Tema.FONT_TOMBOL);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        setForeground(gaya == Gaya.PRIMER ? Color.WHITE : gaya == Gaya.BAHAYA ? Tema.BAHAYA : Tema.TEKS);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Tema.halus(g2);
            ButtonModel m = getModel();
            int w = getWidth();
            int h = getHeight();
            Color isi;
            Color garis = null;
            if (!isEnabled()) {
                isi = Tema.NETRAL_MUDA;
            } else if (gaya == Gaya.PRIMER) {
                isi = m.isPressed() ? Tema.PRIMER_TEKAN : m.isRollover() ? Tema.PRIMER_HOVER : Tema.PRIMER;
            } else if (gaya == Gaya.BAHAYA) {
                isi = m.isPressed() ? new Color(0xFBDADA) : m.isRollover() ? Tema.BAHAYA_MUDA : Tema.KARTU;
                garis = Tema.BAHAYA_GARIS;
            } else {
                isi = m.isPressed() ? new Color(0xE6EAF0) : m.isRollover() ? new Color(0xF2F5F8) : Tema.KARTU;
                garis = Tema.GARIS_KUAT;
            }
            if (isFocusOwner()) {
                g2.setColor(gaya == Gaya.BAHAYA ? Tema.BAHAYA_GARIS : Tema.PRIMER_CINCIN);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 11, 11);
            }
            g2.setColor(isi);
            g2.fillRoundRect(2, 2, w - 4, h - 4, 9, 9);
            if (garis != null && isEnabled()) {
                g2.setColor(garis);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(2, 2, w - 5, h - 5, 9, 9);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}

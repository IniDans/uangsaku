package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.ButtonModel;
import javax.swing.JToggleButton;

/** Pil pilihan yang bisa dinyalakan/dimatikan, misalnya untuk memilih selera hiburan. */
public class Chip extends JToggleButton {

    private static final int TINGGI = 30;
    private static final int PADDING = 14;

    public Chip(String teks) {
        super(teks);
        setFont(Tema.FONT_LABEL);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + PADDING * 2, TINGGI);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Tema.halus(g2);
            ButtonModel m = getModel();
            int w = getWidth();
            int h = getHeight();
            boolean pilih = isSelected();
            Color isi;
            Color garis;
            Color teks;
            if (pilih) {
                isi = m.isPressed() ? Tema.PRIMER_TEKAN : m.isRollover() ? Tema.PRIMER_HOVER : Tema.PRIMER;
                garis = isi;
                teks = Color.WHITE;
            } else {
                isi = m.isPressed() ? new Color(0xE6EAF0) : m.isRollover() ? Tema.PRIMER_MUDA : Tema.KARTU;
                garis = m.isRollover() ? Tema.PRIMER_CINCIN : Tema.GARIS_KUAT;
                teks = m.isRollover() ? Tema.PRIMER : Tema.TEKS;
            }
            if (isFocusOwner()) {
                g2.setColor(Tema.PRIMER_CINCIN);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, h - 2, h - 2);
            }
            g2.setColor(isi);
            g2.fillRoundRect(2, 2, w - 4, h - 4, h - 4, h - 4);
            g2.setColor(garis);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(2, 2, w - 5, h - 5, h - 4, h - 4);

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(teks);
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        } finally {
            g2.dispose();
        }
    }
}

package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JLabel;

/** Label berbentuk pil kecil; warnanya mengikuti {@link Tema#nadaBadge(String)}. */
public class Lencana extends JLabel {

    private static final int TINGGI = 22;
    private Color[] nada;

    public Lencana(String teks) {
        super(teks);
        setFont(Tema.FONT_LABEL);
        setOpaque(false);
    }

    /** Warna khusus, misalnya pil teal pekat di atas latar yang sudah berwarna teal muda. */
    public Lencana warna(Color latar, Color teks) {
        nada = new Color[] {latar, teks};
        repaint();
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + 18, TINGGI);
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
            Color[] nada = this.nada != null ? this.nada : Tema.nadaBadge(getText());
            int y = (getHeight() - TINGGI) / 2;
            g2.setColor(nada[0]);
            g2.fillRoundRect(0, y, getWidth(), TINGGI, TINGGI, TINGGI);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(nada[1]);
            g2.drawString(getText(), 9, y + (TINGGI - fm.getHeight()) / 2 + fm.getAscent());
        } finally {
            g2.dispose();
        }
    }
}

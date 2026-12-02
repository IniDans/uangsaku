package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

/** Panel bersudut bulat dengan garis tipis dan bayangan lembut (offset ke bawah). */
public class PanelBulat extends JPanel {

    private Color warnaIsi = Tema.KARTU;
    private Color warnaGaris = Tema.GARIS;
    private boolean bayangan = true;
    private int radius = Tema.RADIUS;

    public PanelBulat() {
        this(null);
    }

    public PanelBulat(LayoutManager layout) {
        super(layout);
        setOpaque(false);
    }

    public PanelBulat warna(Color isi, Color garis) {
        this.warnaIsi = isi;
        this.warnaGaris = garis;
        repaint();
        return this;
    }

    public PanelBulat tanpaBayangan() {
        this.bayangan = false;
        return this;
    }

    public PanelBulat radius(int radius) {
        this.radius = radius;
        return this;
    }

    public Color getWarnaIsi() {
        return warnaIsi;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Tema.halus(g2);
            int w = getWidth();
            int h = getHeight() - (bayangan ? 2 : 0);
            if (bayangan) {
                // Bayangan bertingkat: offset 1-2px ke bawah, tepi lembut.
                g2.setColor(new Color(15, 23, 42, 7));
                g2.fillRoundRect(0, 2, w, h, radius + 2, radius + 2);
                g2.setColor(new Color(15, 23, 42, 9));
                g2.fillRoundRect(0, 1, w, h, radius, radius);
            }
            g2.setColor(warnaIsi);
            g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
            if (warnaGaris != null) {
                g2.setColor(warnaGaris);
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }
        } finally {
            g2.dispose();
        }
    }
}

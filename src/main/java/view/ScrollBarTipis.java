package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** Scrollbar ramping tanpa tombol panah, jempol abu-abu bulat yang menggelap saat disentuh. */
public class ScrollBarTipis extends BasicScrollBarUI {

    public static ComponentUI createUI(JComponent c) {
        return new ScrollBarTipis();
    }

    @Override
    protected void configureScrollBarColors() {
        trackColor = Tema.KARTU;
        thumbColor = Tema.GARIS_KUAT;
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return tanpaTombol();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return tanpaTombol();
    }

    private static JButton tanpaTombol() {
        JButton b = new JButton();
        b.setPreferredSize(new Dimension(0, 0));
        b.setMinimumSize(new Dimension(0, 0));
        b.setMaximumSize(new Dimension(0, 0));
        return b;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
        Color latar = c.getParent() != null ? c.getParent().getBackground() : Tema.KARTU;
        g.setColor(latar);
        g.fillRect(r.x, r.y, r.width, r.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
        if (r.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Tema.halus(g2);
            g2.setColor(isDragging || isThumbRollover() ? new Color(0xA3AFBF) : Tema.GARIS_KUAT);
            boolean vertikal = r.height > r.width;
            int tebal = 6;
            if (vertikal) {
                g2.fillRoundRect(r.x + (r.width - tebal) / 2, r.y + 2, tebal, r.height - 4, tebal, tebal);
            } else {
                g2.fillRoundRect(r.x + 2, r.y + (r.height - tebal) / 2, r.width - 4, tebal, tebal, tebal);
            }
        } finally {
            g2.dispose();
        }
    }

    @Override
    protected Dimension getMinimumThumbSize() {
        return new Dimension(10, 32);
    }
}

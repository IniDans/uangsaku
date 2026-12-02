package view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Notifikasi singkat di bawah jendela untuk aksi yang berhasil, menggantikan dialog
 * "Berhasil" yang harus ditutup manual. Muncul 180 ms, tampil ±2,6 detik, lalu memudar.
 */
public final class Toast extends JComponent {

    private static final String KUNCI = "uangsaku.toast";
    private static final int TINGGI = 44;

    private final String pesan;
    private float alpha;
    private Timer timer;

    private Toast(String pesan) {
        this.pesan = pesan;
        setFont(Tema.FONT_TOMBOL);
    }

    public static void tampil(Component asal, String pesan) {
        JRootPane root = SwingUtilities.getRootPane(asal);
        if (root == null) {
            return;
        }
        JLayeredPane lapis = root.getLayeredPane();
        Object lama = root.getClientProperty(KUNCI);
        if (lama instanceof Toast) {
            ((Toast) lama).tutup();
        }
        Toast t = new Toast(pesan);
        root.putClientProperty(KUNCI, t);
        FontMetrics fm = t.getFontMetrics(t.getFont());
        int lebar = Math.min(lapis.getWidth() - 48, fm.stringWidth(pesan) + 76);
        t.setBounds((lapis.getWidth() - lebar) / 2 + 116, lapis.getHeight() - TINGGI - 28, lebar, TINGGI);
        lapis.add(t, JLayeredPane.POPUP_LAYER);
        t.mulai();
    }

    private void mulai() {
        final long awal = System.currentTimeMillis();
        timer = new Timer(16, e -> {
            long t = System.currentTimeMillis() - awal;
            if (t < 180) {
                alpha = keluar(t / 180f);
            } else if (t < 2800) {
                alpha = 1f;
            } else if (t < 3020) {
                alpha = 1f - (t - 2800) / 220f;
            } else {
                tutup();
                return;
            }
            repaint();
        });
        timer.start();
    }

    /** Ease-out eksponensial. */
    private static float keluar(float x) {
        return x >= 1f ? 1f : (float) (1 - Math.pow(2, -10 * x));
    }

    private void tutup() {
        if (timer != null) {
            timer.stop();
        }
        java.awt.Container induk = getParent();
        if (induk != null) {
            induk.remove(this);
            induk.repaint(getX(), getY(), getWidth(), getHeight());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Tema.halus(g2);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
            int geser = Math.round((1 - alpha) * 6);
            g2.translate(0, geser);
            int w = getWidth();
            g2.setColor(new Color(15, 23, 42, 40));
            g2.fillRoundRect(0, 3, w, TINGGI - 3, 14, 14);
            g2.setColor(new Color(0x16202F));
            g2.fillRoundRect(0, 0, w, TINGGI - 4, 12, 12);
            Ikon.gambar(g2, Ikon.CEK, 14, (TINGGI - 4 - 20) / 2.0, 20, new Color(0x5EEAD4));
            g2.setColor(Color.WHITE);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String teks = Tema.potong(pesan, fm, w - 60);
            g2.drawString(teks, 44, (TINGGI - 4 - fm.getHeight()) / 2 + fm.getAscent());
        } finally {
            g2.dispose();
        }
    }
}

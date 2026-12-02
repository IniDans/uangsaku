package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;

/**
 * Ikon garis yang digambar dengan Graphics2D pada grid 24x24 (stroke 1,8, ujung bulat),
 * jadi semua ikon punya ketebalan dan karakter yang sama di ukuran berapa pun.
 */
public final class Ikon implements Icon {

    public static final String DASHBOARD = "dashboard";
    public static final String KIRIMAN = "kiriman";
    public static final String TETAP = "tetap";
    public static final String TABUNGAN = "tabungan";
    public static final String ANGGARAN = "anggaran";
    public static final String TRANSAKSI = "transaksi";
    public static final String HIBURAN = "hiburan";
    public static final String PERINGATAN = "peringatan";
    public static final String PENGATURAN = "pengaturan";
    public static final String DOMPET = "dompet";
    public static final String WASPADA = "waspada";
    public static final String CEK = "cek";
    public static final String INFO = "info";
    public static final String CHEVRON = "chevron";
    public static final String GRAFIK = "grafik";
    public static final String LAPORAN = "laporan";
    public static final String UTANG = "utang";

    private final String nama;
    private final int ukuran;
    private final Color warna;

    public Ikon(String nama, int ukuran, Color warna) {
        this.nama = nama;
        this.ukuran = ukuran;
        this.warna = warna;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        gambar((Graphics2D) g, nama, x, y, ukuran, warna);
    }

    @Override
    public int getIconWidth() {
        return ukuran;
    }

    @Override
    public int getIconHeight() {
        return ukuran;
    }

    /** Menggambar ikon bernama di (x, y) dengan ukuran sisi tertentu. */
    public static void gambar(Graphics2D asal, String nama, double x, double y, double ukuran, Color warna) {
        Graphics2D g = (Graphics2D) asal.create();
        try {
            Tema.halus(g);
            g.translate(x, y);
            g.scale(ukuran / 24.0, ukuran / 24.0);
            g.setColor(warna);
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (nama) {
                case DASHBOARD:
                    g.draw(kotak(3.5, 3.5, 7, 8, 2));
                    g.draw(kotak(13.5, 3.5, 7, 5, 2));
                    g.draw(kotak(13.5, 11.5, 7, 9, 2));
                    g.draw(kotak(3.5, 14.5, 7, 6, 2));
                    break;
                case KIRIMAN: {
                    Path2D p = new Path2D.Double();
                    p.moveTo(3.5, 13.5);
                    p.lineTo(8, 13.5);
                    p.lineTo(9.5, 16.5);
                    p.lineTo(14.5, 16.5);
                    p.lineTo(16, 13.5);
                    p.lineTo(20.5, 13.5);
                    p.lineTo(20.5, 18.5);
                    p.quadTo(20.5, 20.5, 18.5, 20.5);
                    p.lineTo(5.5, 20.5);
                    p.quadTo(3.5, 20.5, 3.5, 18.5);
                    p.closePath();
                    g.draw(p);
                    g.draw(new Line2D.Double(12, 3.5, 12, 11));
                    g.draw(garis(8.5, 7.8, 12, 11, 15.5, 7.8));
                    break;
                }
                case TETAP:
                    g.draw(kotak(3.5, 5.5, 17, 15, 2.5));
                    g.draw(new Line2D.Double(3.5, 10, 20.5, 10));
                    g.draw(new Line2D.Double(8, 3.5, 8, 7));
                    g.draw(new Line2D.Double(16, 3.5, 16, 7));
                    titik(g, 8.5, 14.5, 1.1);
                    titik(g, 12, 14.5, 1.1);
                    titik(g, 15.5, 14.5, 1.1);
                    break;
                case TABUNGAN:
                    g.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                    g.draw(new Ellipse2D.Double(7.5, 7.5, 9, 9));
                    titik(g, 12, 12, 1.4);
                    break;
                case ANGGARAN:
                    g.draw(new Arc2D.Double(3, 5, 17, 17, 90, 270, Arc2D.OPEN));
                    g.draw(garis(11.5, 5, 11.5, 13.5, 20, 13.5));
                    g.draw(new Arc2D.Double(6.6, 2.6, 14.8, 14.8, 0, 90, Arc2D.PIE));
                    break;
                case TRANSAKSI: {
                    Path2D p = new Path2D.Double();
                    p.moveTo(5.5, 3.5);
                    p.lineTo(18.5, 3.5);
                    p.lineTo(18.5, 20.5);
                    p.lineTo(16.3, 19);
                    p.lineTo(14.1, 20.5);
                    p.lineTo(12, 19);
                    p.lineTo(9.9, 20.5);
                    p.lineTo(7.7, 19);
                    p.lineTo(5.5, 20.5);
                    p.closePath();
                    g.draw(p);
                    g.draw(new Line2D.Double(9, 8, 15, 8));
                    g.draw(new Line2D.Double(9, 11.5, 15, 11.5));
                    g.draw(new Line2D.Double(9, 15, 12.5, 15));
                    break;
                }
                case HIBURAN: {
                    Path2D p = new Path2D.Double();
                    p.moveTo(3.5, 7);
                    p.quadTo(3.5, 5.5, 5, 5.5);
                    p.lineTo(19, 5.5);
                    p.quadTo(20.5, 5.5, 20.5, 7);
                    p.lineTo(20.5, 9.8);
                    p.quadTo(18.3, 9.8, 18.3, 12);
                    p.quadTo(18.3, 14.2, 20.5, 14.2);
                    p.lineTo(20.5, 17);
                    p.quadTo(20.5, 18.5, 19, 18.5);
                    p.lineTo(5, 18.5);
                    p.quadTo(3.5, 18.5, 3.5, 17);
                    p.lineTo(3.5, 14.2);
                    p.quadTo(5.7, 14.2, 5.7, 12);
                    p.quadTo(5.7, 9.8, 3.5, 9.8);
                    p.closePath();
                    g.draw(p);
                    g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f,
                            new float[] {0.1f, 3.1f}, 0f));
                    g.draw(new Line2D.Double(14, 7.8, 14, 16.4));
                    break;
                }
                case PERINGATAN: {
                    Path2D p = new Path2D.Double();
                    p.moveTo(6, 16.5);
                    p.lineTo(6, 11);
                    p.curveTo(6, 7.4, 8.7, 4.5, 12, 4.5);
                    p.curveTo(15.3, 4.5, 18, 7.4, 18, 11);
                    p.lineTo(18, 16.5);
                    p.lineTo(19.5, 18);
                    p.lineTo(4.5, 18);
                    p.closePath();
                    g.draw(p);
                    g.draw(new Arc2D.Double(10, 18.5, 4, 3, 180, 180, Arc2D.OPEN));
                    break;
                }
                case PENGATURAN:
                    g.draw(new Line2D.Double(4, 7.5, 6.4, 7.5));
                    g.draw(new Line2D.Double(11.6, 7.5, 20, 7.5));
                    g.draw(new Ellipse2D.Double(6.4, 4.9, 5.2, 5.2));
                    g.draw(new Line2D.Double(4, 16.5, 12.4, 16.5));
                    g.draw(new Line2D.Double(17.6, 16.5, 20, 16.5));
                    g.draw(new Ellipse2D.Double(12.4, 13.9, 5.2, 5.2));
                    break;
                case DOMPET: {
                    g.draw(kotak(3.5, 7, 17, 13.5, 3));
                    Path2D p = new Path2D.Double();
                    p.moveTo(5.5, 7);
                    p.lineTo(14.8, 3.8);
                    p.quadTo(16.3, 3.4, 16.6, 4.9);
                    p.lineTo(17, 7);
                    g.draw(p);
                    g.draw(kotak(14.5, 11.5, 6, 4.5, 1.5));
                    titik(g, 17, 13.75, 1);
                    break;
                }
                case WASPADA: {
                    Path2D p = new Path2D.Double();
                    p.moveTo(12, 4);
                    p.lineTo(21, 19.5);
                    p.lineTo(3, 19.5);
                    p.closePath();
                    g.draw(p);
                    g.draw(new Line2D.Double(12, 10, 12, 14));
                    titik(g, 12, 16.7, 1.1);
                    break;
                }
                case CEK:
                    g.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                    g.draw(garis(8.3, 12.3, 10.9, 14.8, 15.9, 9.6));
                    break;
                case INFO:
                    g.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                    g.draw(new Line2D.Double(12, 11, 12, 16));
                    titik(g, 12, 8, 1.1);
                    break;
                case CHEVRON:
                    g.draw(garis(7, 9.5, 12, 14.5, 17, 9.5));
                    break;
                case GRAFIK:
                    g.draw(new Line2D.Double(4, 6, 4, 20));
                    g.draw(new Line2D.Double(4, 20, 20, 20));
                    g.draw(new Line2D.Double(8, 9, 15, 9));
                    g.draw(new Line2D.Double(8, 13, 19, 13));
                    g.draw(new Line2D.Double(8, 17, 12, 17));
                    break;
                case LAPORAN:
                    g.draw(kotak(4.5, 3.5, 15, 17, 2));
                    g.draw(garis(8, 15.5, 11, 12, 13.5, 14, 16.5, 9));
                    break;
                case UTANG:
                    // Dua panah berlawanan: uang keluar dan kembali.
                    g.draw(garis(4, 8.5, 18, 8.5));
                    g.draw(garis(15, 5.5, 18, 8.5, 15, 11.5));
                    g.draw(garis(20, 15.5, 6, 15.5));
                    g.draw(garis(9, 12.5, 6, 15.5, 9, 18.5));
                    break;
                default:
                    g.draw(new Ellipse2D.Double(4, 4, 16, 16));
            }
        } finally {
            g.dispose();
        }
    }

    private static Shape kotak(double x, double y, double w, double h, double r) {
        return new RoundRectangle2D.Double(x, y, w, h, r * 2, r * 2);
    }

    private static Shape garis(double... titik) {
        Path2D p = new Path2D.Double();
        p.moveTo(titik[0], titik[1]);
        for (int i = 2; i < titik.length; i += 2) {
            p.lineTo(titik[i], titik[i + 1]);
        }
        return p;
    }

    private static void titik(Graphics2D g, double cx, double cy, double r) {
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
    }
}

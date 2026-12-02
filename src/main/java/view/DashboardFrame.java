package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import model.Kiriman;
import model.Mahasiswa;
import model.Peringatan;
import service.SistemKeuangan;

/** Jendela utama: sidebar navigasi gelap di kiri, halaman (CardLayout) di kanan. */
public class DashboardFrame extends JFrame {

    private static final int LEBAR_SIDEBAR = 236;

    private final SistemKeuangan sistem;
    private final CardLayout kartu = new CardLayout();
    private final JPanel konten = new JPanel(kartu);
    private final Map<String, BasePanel> halaman = new LinkedHashMap<>();
    private final Map<String, ItemMenu> menu = new LinkedHashMap<>();
    private final JLabel profilNama = new JLabel();
    private final JLabel profilKota = new JLabel();
    private final Inisial profilInisial = new Inisial();
    private String namaAktif = "";

    public DashboardFrame(SistemKeuangan sistem) {
        super("Uang Saku Mahasiswa Rantau");
        this.sistem = sistem;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        Runnable segarkan = this::segarkanSemua;
        daftar("Dashboard", Ikon.DASHBOARD, new DashboardPanel(sistem, segarkan));
        daftar("Uang Kiriman", Ikon.KIRIMAN, new KirimanPanel(sistem, segarkan));
        daftar("Pengeluaran Tetap", Ikon.TETAP, new PengeluaranPanel(sistem, segarkan));
        daftar("Target Tabungan", Ikon.TABUNGAN, new TabunganPanel(sistem, segarkan));
        daftar("Anggaran", Ikon.ANGGARAN, new AnggaranPanel(sistem, segarkan));
        daftar("Laporan", Ikon.LAPORAN, new LaporanPanel(sistem, segarkan));
        daftar("Transaksi Harian", Ikon.TRANSAKSI, new TransaksiPanel(sistem, segarkan));
        daftar("Rekomendasi Hiburan", Ikon.HIBURAN, new HiburanPanel(sistem, segarkan));
        daftar("Utang & Patungan", Ikon.UTANG, new UtangPanel(sistem, segarkan));
        daftar("Riwayat Peringatan", Ikon.PERINGATAN, new PeringatanPanel(sistem, segarkan));
        daftar("Pengaturan", Ikon.PENGATURAN, new PengaturanPanel(sistem, segarkan));

        konten.setBackground(Tema.LATAR);
        add(buatSidebar(), BorderLayout.WEST);
        add(konten, BorderLayout.CENTER);

        segarkanSemua();
        tampilkan("Dashboard");
    }

    private void daftar(String nama, String ikon, BasePanel panel) {
        halaman.put(nama, panel);
        konten.add(panel, nama);
        ItemMenu item = new ItemMenu(nama, ikon);
        item.addActionListener(e -> tampilkan(nama));
        menu.put(nama, item);
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 0));
        sidebar.setBackground(Tema.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(LEBAR_SIDEBAR, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 12, 16, 12));

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        atas.add(buatLogo(), BorderLayout.CENTER);

        // Menu bisa digulir bila jendela pendek, sehingga logo dan profil tetap terlihat.
        DashboardPanel.PanelLebar nav = new DashboardPanel.PanelLebar();
        nav.setBackground(Tema.SIDEBAR);
        nav.add(kiri(menu.get("Dashboard")));
        nav.add(kiri(judulKelompok("Keuangan")));
        for (String n : new String[] {"Uang Kiriman", "Pengeluaran Tetap", "Target Tabungan", "Anggaran", "Laporan"}) {
            nav.add(kiri(menu.get(n)));
        }
        nav.add(kiri(judulKelompok("Harian")));
        for (String n : new String[] {"Transaksi Harian", "Rekomendasi Hiburan", "Utang & Patungan", "Riwayat Peringatan"}) {
            nav.add(kiri(menu.get(n)));
        }
        javax.swing.JScrollPane gulirNav = new javax.swing.JScrollPane(nav,
                javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        gulirNav.setBorder(BorderFactory.createEmptyBorder());
        gulirNav.setViewportBorder(null);
        gulirNav.getViewport().setBackground(Tema.SIDEBAR);
        gulirNav.setBackground(Tema.SIDEBAR);
        gulirNav.getVerticalScrollBar().setUnitIncrement(16);

        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        bawah.add(Box.createVerticalStrut(8));
        bawah.add(kiri(menu.get("Pengaturan")));
        bawah.add(Box.createVerticalStrut(8));
        JPanel profil = buatProfil();
        profil.setToolTipText("Data tersimpan di folder data/ (CSV)");
        bawah.add(kiri(profil));

        sidebar.add(atas, BorderLayout.NORTH);
        sidebar.add(gulirNav, BorderLayout.CENTER);
        sidebar.add(bawah, BorderLayout.SOUTH);
        return sidebar;
    }

    private static <T extends JComponent> T kiri(T c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        return c;
    }

    private JPanel buatLogo() {
        JPanel logo = new JPanel(new BorderLayout(10, 0));
        logo.setOpaque(false);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JComponent lambang = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                Tema.halus(g2);
                g2.setColor(Tema.PRIMER);
                g2.fillRoundRect(0, 2, 36, 36, 10, 10);
                g2.dispose();
                Ikon.gambar((Graphics2D) g, Ikon.DOMPET, 7, 9, 22, Color.WHITE);
            }
        };
        lambang.setPreferredSize(new Dimension(36, 40));
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        JLabel nama = new JLabel("Uang Saku");
        nama.setFont(Tema.tebal(16f));
        nama.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Mahasiswa Rantau");
        sub.setFont(Tema.FONT_KECIL);
        sub.setForeground(Tema.SIDEBAR_REDUP);
        teks.add(Box.createVerticalStrut(1));
        teks.add(nama);
        teks.add(sub);
        logo.add(lambang, BorderLayout.WEST);
        logo.add(teks, BorderLayout.CENTER);
        return logo;
    }

    private static JLabel judulKelompok(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(Tema.tebal(11.5f));
        l.setForeground(Tema.SIDEBAR_REDUP);
        l.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 0));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return l;
    }

    private JPanel buatProfil() {
        JPanel profil = new JPanel(new BorderLayout(10, 0));
        profil.setOpaque(false);
        profil.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x243044)),
                BorderFactory.createEmptyBorder(14, 8, 0, 4)));
        profil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        profilNama.setFont(Tema.tebal(13f));
        profilNama.setForeground(Color.WHITE);
        profilKota.setFont(Tema.FONT_KECIL);
        profilKota.setForeground(Tema.SIDEBAR_REDUP);
        JPanel teks = new JPanel();
        teks.setOpaque(false);
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.add(profilNama);
        teks.add(profilKota);
        profil.add(profilInisial, BorderLayout.WEST);
        profil.add(teks, BorderLayout.CENTER);
        return profil;
    }

    private void tampilkan(String nama) {
        namaAktif = nama;
        BasePanel aktif = halaman.get(nama);
        aktif.muatUlang();
        kartu.show(konten, nama);
        for (Map.Entry<String, ItemMenu> e : menu.entrySet()) {
            e.getValue().setAktif(e.getKey().equals(namaAktif));
        }
    }

    /** Dipanggil setelah setiap aksi agar semua halaman menampilkan angka terbaru. */
    private void segarkanSemua() {
        for (BasePanel p : halaman.values()) {
            p.muatUlang();
        }
        Mahasiswa m = sistem.getMahasiswa();
        profilNama.setText(m.getNamaMahasiswa());
        profilKota.setText(m.getKota() == null ? "-" : m.getKota().getNamaKota());
        profilInisial.setNama(m.getNamaMahasiswa());
        menu.get("Riwayat Peringatan").setJumlah(jumlahPeringatanPeriode());
    }

    /** Banyak peringatan yang tercatat dalam periode kiriman yang sedang berjalan. */
    private int jumlahPeringatanPeriode() {
        Kiriman aktif = sistem.getMahasiswa().getKirimanAktif();
        if (aktif == null) {
            return 0;
        }
        int n = 0;
        for (Peringatan p : sistem.getDaftarPeringatan()) {
            if (aktif.isDalamPeriode(p.getTanggal())) {
                n++;
            }
        }
        return n;
    }

    /** Butir menu sidebar: ikon + teks, pil teal saat aktif, sorotan saat disentuh. */
    private static final class ItemMenu extends JButton {
        private final String ikon;
        private boolean aktif;
        private int jumlah;

        ItemMenu(String teks, String ikon) {
            super(teks);
            this.ikon = ikon;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            setPreferredSize(new Dimension(LEBAR_SIDEBAR - 24, 36));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    repaint();
                }
            });
        }

        void setAktif(boolean aktif) {
            this.aktif = aktif;
            repaint();
        }

        void setJumlah(int jumlah) {
            this.jumlah = jumlah;
            setToolTipText(jumlah > 0 ? jumlah + " peringatan pada periode ini" : null);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Tema.halus(g2);
                int w = getWidth();
                int h = getHeight();
                if (aktif) {
                    g2.setColor(Tema.SIDEBAR_AKTIF);
                    g2.fillRoundRect(0, 2, w, h - 4, 10, 10);
                } else if (getModel().isRollover() || getModel().isPressed()) {
                    g2.setColor(Tema.SIDEBAR_HOVER);
                    g2.fillRoundRect(0, 2, w, h - 4, 10, 10);
                }
                if (isFocusOwner()) {
                    g2.setColor(new Color(0x5EEAD4));
                    g2.drawRoundRect(0, 2, w - 1, h - 5, 10, 10);
                }
                Color warna = aktif ? Color.WHITE : Tema.SIDEBAR_TEKS;
                Ikon.gambar(g2, ikon, 12, (h - 19) / 2.0, 19, aktif ? Color.WHITE : Tema.SIDEBAR_REDUP);
                g2.setFont(aktif ? Tema.tebal(13.5f) : Tema.biasa(13.5f));
                FontMetrics fm = g2.getFontMetrics();
                g2.setColor(warna);
                g2.drawString(getText(), 42, (h - fm.getHeight()) / 2 + fm.getAscent());

                if (jumlah > 0) {
                    String angka = jumlah > 99 ? "99+" : String.valueOf(jumlah);
                    g2.setFont(Tema.tebal(11f));
                    FontMetrics fa = g2.getFontMetrics();
                    int lb = Math.max(20, fa.stringWidth(angka) + 12);
                    int tb = 18;
                    int x = w - lb - 10;
                    int y = (h - tb) / 2;
                    g2.setColor(aktif ? Color.WHITE : new Color(0xF59E0B));
                    g2.fillRoundRect(x, y, lb, tb, tb, tb);
                    g2.setColor(aktif ? Tema.PRIMER : new Color(0x1C1203));
                    g2.drawString(angka, x + (lb - fa.stringWidth(angka)) / 2,
                            y + (tb - fa.getHeight()) / 2 + fa.getAscent());
                }
            } finally {
                g2.dispose();
            }
        }
    }

    /** Lingkaran berisi inisial nama untuk kartu profil di bawah sidebar. */
    private static final class Inisial extends JComponent {
        private String teks = "";

        Inisial() {
            setPreferredSize(new Dimension(34, 34));
        }

        void setNama(String nama) {
            StringBuilder sb = new StringBuilder();
            for (String kata : nama.trim().split("\\s+")) {
                if (!kata.isEmpty() && sb.length() < 2) {
                    sb.append(kata.charAt(0));
                }
            }
            teks = sb.toString().toUpperCase(Locale.ROOT);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                Tema.halus(g2);
                int d = 34;
                int y = (getHeight() - d) / 2;
                g2.setColor(new Color(0x24443F));
                g2.fillOval(0, y, d, d);
                g2.setColor(new Color(0x99F6E4));
                g2.setFont(Tema.tebal(12.5f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(teks, (d - fm.stringWidth(teks)) / 2, y + (d - fm.getHeight()) / 2 + fm.getAscent());
            } finally {
                g2.dispose();
            }
        }
    }
}

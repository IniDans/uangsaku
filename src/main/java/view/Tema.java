package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.UIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.text.JTextComponent;

/** Warna, font, dan pembuat komponen yang dipakai semua panel agar tampilan seragam. */
public final class Tema {

    // Navigasi
    public static final Color SIDEBAR = new Color(0x131C2B);
    public static final Color SIDEBAR_HOVER = new Color(0x1F2A3C);
    public static final Color SIDEBAR_AKTIF = new Color(0x0F766E);
    public static final Color SIDEBAR_TEKS = new Color(0xD5DDE8);
    public static final Color SIDEBAR_REDUP = new Color(0x8C9AAF);

    // Permukaan & teks
    public static final Color LATAR = new Color(0xF3F5F8);
    public static final Color KARTU = Color.WHITE;
    public static final Color PERMUKAAN_REDUP = new Color(0xF7F9FB);
    public static final Color GARIS = new Color(0xE3E8EF);
    public static final Color GARIS_HALUS = new Color(0xEEF1F5);
    public static final Color GARIS_KUAT = new Color(0xC9D2DD);
    public static final Color TEKS = new Color(0x0F172A);
    public static final Color TEKS_SEKUNDER = new Color(0x55657A);
    public static final Color TEKS_PUDAR = new Color(0x8492A6);

    // Aksen & status
    public static final Color PRIMER = new Color(0x0F766E);
    public static final Color PRIMER_HOVER = new Color(0x0C655E);
    public static final Color PRIMER_TEKAN = new Color(0x0A544E);
    public static final Color PRIMER_MUDA = new Color(0xE3F3F0);
    public static final Color PRIMER_CINCIN = new Color(0xB5E0D9);
    public static final Color SEKUNDER = new Color(0x475569);
    public static final Color BAHAYA = new Color(0xB91C1C);
    public static final Color BAHAYA_MUDA = new Color(0xFDEDED);
    public static final Color BAHAYA_GARIS = new Color(0xF2C6C6);
    public static final Color WASPADA = new Color(0xB45309);
    public static final Color LATAR_WASPADA = new Color(0xFEF6E6);
    public static final Color WASPADA_GARIS = new Color(0xF5DBAA);
    public static final Color SUKSES = new Color(0x15803D);
    public static final Color SUKSES_MUDA = new Color(0xE7F6EC);
    public static final Color NETRAL_MUDA = new Color(0xEEF1F5);

    /** Warna data grafik: pos makan & kebutuhan vs pos hiburan (lolos uji buta warna). */
    public static final Color DATA_KEBUTUHAN = new Color(0x0D9488);
    public static final Color DATA_HIBURAN = new Color(0xD97706);
    public static final Color TRACK = new Color(0xE8EDF2);

    public static final String FONT = pilihFont("Segoe UI", "Inter", "Noto Sans", "Helvetica Neue", Font.SANS_SERIF);
    private static final String FONT_TEBAL = pilihFont(FONT + " Semibold", "");

    public static final Font FONT_JUDUL = tebal(24f);
    public static final Font FONT_SUBJUDUL = tebal(15f);
    public static final Font FONT_LABEL = tebal(12.5f);
    public static final Font FONT_TOMBOL = tebal(13f);
    public static final Font FONT_BIASA = biasa(13f);
    public static final Font FONT_KECIL = biasa(12f);
    public static final Font FONT_ANGKA = tebal(21f);
    public static final Font FONT_ANGKA_BESAR = tebal(32f);

    public static final int RADIUS = 12;

    private Tema() {
    }

    // ---------------------------------------------------------------- font

    private static String pilihFont(String... kandidat) {
        Set<String> ada = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String k : kandidat) {
            if (ada.contains(k) || Font.SANS_SERIF.equals(k)) {
                return k;
            }
        }
        return "";
    }

    public static Font biasa(float ukuran) {
        return new Font(FONT, Font.PLAIN, 12).deriveFont(ukuran);
    }

    /** Semibold jika tersedia (Segoe UI Semibold), selain itu bold. */
    public static Font tebal(float ukuran) {
        if (!FONT_TEBAL.isEmpty()) {
            return new Font(FONT_TEBAL, Font.PLAIN, 12).deriveFont(ukuran);
        }
        return new Font(FONT, Font.BOLD, 12).deriveFont(ukuran);
    }

    /** Pengaturan antialias untuk komponen yang digambar sendiri. */
    public static void halus(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        Object petunjuk = Toolkit.getDefaultToolkit().getDesktopProperty("awt.font.desktophints");
        if (petunjuk instanceof Map) {
            g2.addRenderingHints((Map<?, ?>) petunjuk);
        } else {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
    }

    // ------------------------------------------------------- pemasangan LAF

    /** Dipanggil sekali sebelum jendela dibuat: tema Metal yang diwarnai ulang + gaya komponen. */
    public static void pasang() {
        try {
            MetalLookAndFeel.setCurrentTheme(new TemaMetal());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            System.err.println("Tema tidak bisa dipasang: " + e.getMessage());
            return;
        }
        FontUIResource fontDasar = new FontUIResource(FONT_BIASA);
        for (Object kunci : UIManager.getLookAndFeelDefaults().keySet().toArray()) {
            if (kunci instanceof String && ((String) kunci).endsWith(".font")) {
                UIManager.put(kunci, fontDasar);
            }
        }
        Border input = new BorderInput();
        UIManager.put("TextField.border", input);
        UIManager.put("FormattedTextField.border", input);
        UIManager.put("PasswordField.border", input);
        UIManager.put("TextField.selectionBackground", new ColorUIResource(PRIMER_CINCIN));
        UIManager.put("TextField.selectionForeground", new ColorUIResource(TEKS));
        UIManager.put("TextField.inactiveBackground", new ColorUIResource(PERMUKAAN_REDUP));
        UIManager.put("TextArea.selectionBackground", new ColorUIResource(PRIMER_CINCIN));
        UIManager.put("ComboBoxUI", ComboBulat.class.getName());
        UIManager.put("ComboBox.background", new ColorUIResource(KARTU));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(PRIMER_MUDA));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEKS));
        UIManager.put("ScrollBarUI", ScrollBarTipis.class.getName());
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollPane.border", new BorderUIResource(BorderFactory.createEmptyBorder()));
        UIManager.put("CheckBox.icon", new IkonCentang());
        UIManager.put("Table.focusCellHighlightBorder",
                new BorderUIResource(BorderFactory.createEmptyBorder(0, 12, 0, 12)));
        UIManager.put("ToolTip.background", new ColorUIResource(TEKS));
        UIManager.put("ToolTip.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.font", new FontUIResource(FONT_KECIL));
        UIManager.put("ToolTip.border", new BorderUIResource(BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        UIManager.put("OptionPane.messageFont", new FontUIResource(FONT_BIASA));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(FONT_TOMBOL));
        UIManager.put("Button.background", new ColorUIResource(KARTU));
        UIManager.put("Button.select", new ColorUIResource(NETRAL_MUDA));
        UIManager.put("Button.focus", new ColorUIResource(PRIMER_CINCIN));
        UIManager.put("Button.border", new BorderUIResource(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS_KUAT), BorderFactory.createEmptyBorder(6, 16, 6, 16))));

        // Border input bergantung pada fokus: gambar ulang komponen yang kehilangan/mendapat fokus.
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addPropertyChangeListener("permanentFocusOwner", e -> {
            gambarUlangFokus(e.getOldValue());
            gambarUlangFokus(e.getNewValue());
        });
    }

    private static void gambarUlangFokus(Object o) {
        if (o instanceof JTextComponent || o instanceof JComboBox || o instanceof AbstractButton) {
            Component c = (Component) o;
            JComboBox<?> combo = (JComboBox<?>) SwingUtilities.getAncestorOfClass(JComboBox.class, c);
            (combo != null ? combo : c).repaint();
        }
    }

    // ------------------------------------------------------------- label

    public static JLabel judul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(FONT_JUDUL);
        label.setForeground(TEKS);
        return label;
    }

    public static JLabel subjudul(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(FONT_SUBJUDUL);
        label.setForeground(TEKS);
        return label;
    }

    /** Teks keterangan yang membungkus baris bila sempit (pengganti JLabel HTML). */
    public static javax.swing.JTextArea teksBungkus(String teks) {
        javax.swing.JTextArea t = new javax.swing.JTextArea(teks);
        t.setEditable(false);
        t.setFocusable(false);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setOpaque(false);
        t.setBorder(BorderFactory.createEmptyBorder());
        t.setFont(FONT_KECIL);
        t.setForeground(TEKS_SEKUNDER);
        return t;
    }

    /** Membungkus komponen agar lebarnya tetap, tingginya mengikuti isi. */
    public static JPanel lebarTetap(JComponent isi, int lebar) {
        JPanel p = new JPanel(new java.awt.BorderLayout()) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(lebar, super.getPreferredSize().height);
            }
        };
        p.setOpaque(false);
        p.add(isi, java.awt.BorderLayout.CENTER);
        return p;
    }

    public static JLabel keterangan(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(FONT_KECIL);
        label.setForeground(TEKS_SEKUNDER);
        return label;
    }

    /** Kolom teks yang menampilkan petunjuk pudar selama masih kosong. */
    public static JTextField kolomPetunjuk(String petunjuk, int kolom) {
        return new JTextField(kolom) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    halus(g2);
                    g2.setFont(getFont());
                    g2.setColor(TEKS_PUDAR);
                    Insets in = getInsets();
                    FontMetrics fm = g2.getFontMetrics();
                    int y = in.top + (getHeight() - in.top - in.bottom - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(petunjuk, in.left, y);
                    g2.dispose();
                }
            }
        };
    }

    // ------------------------------------------------------------- tombol

    public static JButton tombol(String teks, Color warna) {
        if (BAHAYA.equals(warna)) {
            return new Tombol(teks, Tombol.Gaya.BAHAYA);
        }
        return new Tombol(teks, PRIMER.equals(warna) ? Tombol.Gaya.PRIMER : Tombol.Gaya.SEKUNDER);
    }

    public static JButton tombolPrimer(String teks) {
        return new Tombol(teks, Tombol.Gaya.PRIMER);
    }

    public static JButton tombolSekunder(String teks) {
        return new Tombol(teks, Tombol.Gaya.SEKUNDER);
    }

    public static JButton tombolBahaya(String teks) {
        return new Tombol(teks, Tombol.Gaya.BAHAYA);
    }

    // -------------------------------------------------------------- kartu

    /** Panel putih bersudut bulat dengan bayangan halus. */
    public static JPanel kartu() {
        PanelBulat panel = new PanelBulat();
        panel.setBorder(borderKartu());
        return panel;
    }

    /** Jarak isi kartu (garis & sudut digambar oleh {@link PanelBulat}). */
    public static Border borderKartu() {
        return BorderFactory.createEmptyBorder(18, 20, 20, 20);
    }

    // -------------------------------------------------------------- tabel

    /** Model tabel yang tidak bisa diedit langsung (perubahan hanya lewat form). */
    public static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /**
     * Tabel bergaya seragam.
     * @param kolomKanan indeks kolom yang rata kanan (angka/rupiah)
     */
    public static JTable tabel(DefaultTableModel model, int... kolomKanan) {
        JTable tabel = new JTable(model);
        tabel.setFont(FONT_BIASA);
        tabel.setRowHeight(36);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setGridColor(GARIS_HALUS);
        tabel.setBackground(KARTU);
        tabel.setForeground(TEKS);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setSelectionBackground(PRIMER_MUDA);
        tabel.setSelectionForeground(TEKS);
        tabel.setFillsViewportHeight(true);
        tabel.setDefaultRenderer(Object.class, new RendererSel(SwingConstants.LEFT));

        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));
        header.setBackground(PERMUKAAN_REDUP);
        header.setDefaultRenderer(new RendererHeader(tabel, kolomKanan));

        RendererSel kanan = new RendererSel(SwingConstants.RIGHT);
        for (int k : kolomKanan) {
            tabel.getColumnModel().getColumn(k).setCellRenderer(kanan);
        }
        return tabel;
    }

    /**
     * Menyesuaikan lebar kolom dengan isinya agar angka tidak terpotong "Rp2.000...".
     * Kolom lentur (biasanya kolom teks) menyerap sisa atau kekurangan lebar tabel.
     * Panggil setelah baris diisi.
     */
    public static void pasLebarKolom(JTable tabel, int kolomLentur) {
        javax.swing.table.TableColumnModel kolom = tabel.getColumnModel();
        int barisMaks = Math.min(tabel.getRowCount(), 300);
        for (int k = 0; k < kolom.getColumnCount(); k++) {
            javax.swing.table.TableColumn tc = kolom.getColumn(k);
            TableCellRenderer rh = tc.getHeaderRenderer() != null ? tc.getHeaderRenderer()
                    : tabel.getTableHeader().getDefaultRenderer();
            int judul = rh.getTableCellRendererComponent(tabel, tc.getHeaderValue(), false, false, -1, k)
                    .getPreferredSize().width;
            int isi = 0;
            boolean angka = false;
            for (int r = 0; r < barisMaks; r++) {
                Component c = tabel.prepareRenderer(tabel.getCellRenderer(r, k), r, k);
                isi = Math.max(isi, c.getPreferredSize().width);
                angka |= c instanceof JLabel && ((JLabel) c).getHorizontalAlignment() == SwingConstants.RIGHT;
            }
            int lebar = Math.max(judul, isi) + 2;
            if (k == kolomLentur) {
                tc.setMinWidth(60);
                tc.setMaxWidth(Integer.MAX_VALUE);
                tc.setPreferredWidth(Math.max(lebar, 120));
            } else {
                // Kolom angka tidak menyempit di bawah isinya (judul boleh terpotong); kolom teks boleh.
                tc.setMinWidth(angka ? Math.min(isi + 2, 220) : Math.min(lebar, 90));
                tc.setMaxWidth(kolomLentur >= 0 ? lebar + 40 : Integer.MAX_VALUE);
                tc.setPreferredWidth(lebar);
            }
        }
        tabel.revalidate();
    }

    /** Menampilkan isi kolom sebagai label berbentuk pil (status, tier, jenis). */
    public static void kolomBadge(JTable tabel, int... kolom) {
        for (int k : kolom) {
            tabel.getColumnModel().getColumn(k).setCellRenderer(new RendererBadge());
        }
    }

    /** Warna latar & teks badge berdasarkan isi teks. */
    public static Color[] nadaBadge(String teks) {
        String t = teks == null ? "" : teks.toLowerCase(java.util.Locale.ROOT);
        if (t.equals("lunas")) {
            return new Color[] {SUKSES_MUDA, SUKSES};
        }
        if (t.equals("bayar")) {
            return new Color[] {LATAR_WASPADA, WASPADA};
        }
        if (t.equals("tagih") || t.equals("aktif") || t.equals("berjalan") || t.contains("tier anda")) {
            return new Color[] {PRIMER_MUDA, PRIMER};
        }
        if (t.equals("hemat") || t.startsWith("turun")) {
            return new Color[] {SUKSES_MUDA, SUKSES};
        }
        if (t.contains("terlampaui") || t.contains("tidak dapat")) {
            return new Color[] {BAHAYA_MUDA, BAHAYA};
        }
        if (t.contains("menipis") || t.contains("terlalu besar") || t.startsWith("naik") || t.equals("baru")) {
            return new Color[] {LATAR_WASPADA, WASPADA};
        }
        return new Color[] {NETRAL_MUDA, TEKS_SEKUNDER};
    }

    /** Scroll pane tanpa bingkai: tabel/daftar di dalam kartu sudah dibatasi kartu itu sendiri. */
    public static JScrollPane gulir(Component isi) {
        JScrollPane scroll = new JScrollPane(isi);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setViewportBorder(null);
        scroll.getViewport().setBackground(KARTU);
        scroll.setBackground(KARTU);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        JPanel sudut = new JPanel();
        sudut.setBackground(PERMUKAAN_REDUP);
        sudut.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS));
        scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, sudut);
        return scroll;
    }

    /** Persentase untuk ditampilkan: 0.7 -> "70%". */
    public static String persen(double nilai) {
        double p = nilai * 100;
        if (Math.abs(p - Math.rint(p)) < 1e-9) {
            return Math.round(p) + "%";
        }
        return String.format(java.util.Locale.forLanguageTag("id-ID"), "%.1f%%", p);
    }

    // ------------------------------------------------------- kelas pembantu

    /** Border input bersudut bulat; berubah teal dengan cincin fokus saat aktif. */
    static final class BorderInput implements Border, UIResource {
        private static final Insets JARAK = new Insets(8, 11, 8, 11);

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                halus(g2);
                boolean fokus = punyaFokus(c);
                boolean aktif = c.isEnabled() && (!(c instanceof JTextComponent) || ((JTextComponent) c).isEditable());
                // Sudut di luar lengkungan diisi warna induk agar tidak tampak kotak.
                Color luar = c.getParent() != null ? warnaLatarInduk(c.getParent()) : KARTU;
                g2.setColor(luar);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRect(x, y, w - 1, h - 1);
                if (fokus) {
                    g2.setColor(PRIMER_CINCIN);
                    g2.setStroke(new BasicStroke(3f));
                    g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 10, 10);
                    g2.setColor(PRIMER);
                    g2.setStroke(new BasicStroke(1.2f));
                } else {
                    g2.setColor(aktif ? GARIS_KUAT : GARIS);
                    g2.setStroke(new BasicStroke(1f));
                }
                g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 9, 9);
            } finally {
                g2.dispose();
            }
        }

        private static boolean punyaFokus(Component c) {
            if (c.hasFocus()) {
                return true;
            }
            if (c instanceof JComboBox) {
                JComboBox<?> combo = (JComboBox<?>) c;
                return combo.isEditable() && combo.getEditor().getEditorComponent().hasFocus();
            }
            return false;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(JARAK.top, JARAK.left, JARAK.bottom, JARAK.right);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }

    static Color warnaLatarInduk(Component c) {
        Component p = c;
        while (p != null) {
            if (p instanceof PanelBulat) {
                return ((PanelBulat) p).getWarnaIsi();
            }
            if (p.isOpaque() && p.getBackground() != null) {
                return p.getBackground();
            }
            p = p.getParent();
        }
        return KARTU;
    }

    /** Sel tabel dengan jarak kiri-kanan dan warna seleksi teal muda. */
    static class RendererSel extends DefaultTableCellRenderer {
        RendererSel(int rata) {
            setHorizontalAlignment(rata);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int k) {
            super.getTableCellRendererComponent(t, v, pilih, false, r, k);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(FONT_BIASA);
            setBackground(pilih ? PRIMER_MUDA : KARTU);
            setForeground(TEKS);
            return this;
        }
    }

    /** Header tabel: teks kecil semibold, garis bawah, rata mengikuti kolomnya. */
    static class RendererHeader extends DefaultTableCellRenderer {
        private final Set<Integer> kanan = new HashSet<>();

        RendererHeader(JTable tabel, int... kolomKanan) {
            for (int k : kolomKanan) {
                kanan.add(k);
            }
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int k) {
            super.getTableCellRendererComponent(t, v, false, false, r, k);
            int model = t.convertColumnIndexToModel(k);
            setHorizontalAlignment(kanan.contains(model) ? SwingConstants.RIGHT : SwingConstants.LEFT);
            setFont(FONT_LABEL);
            setForeground(TEKS_SEKUNDER);
            setBackground(PERMUKAAN_REDUP);
            setOpaque(true);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    /** Pil berwarna untuk nilai kategorikal di tabel. */
    static class RendererBadge extends DefaultTableCellRenderer {
        private boolean pilih;

        @Override
        public Dimension getPreferredSize() {
            String teks = getText();
            int isi = teks == null || teks.isEmpty() ? 0 : getFontMetrics(FONT_LABEL).stringWidth(teks) + 18;
            return new Dimension(isi + 24, 36);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean pilih, boolean fokus, int r, int k) {
            super.getTableCellRendererComponent(t, v, pilih, false, r, k);
            this.pilih = pilih;
            setBorder(BorderFactory.createEmptyBorder());
            setFont(FONT_LABEL);
            setToolTipText(v == null ? null : v.toString());
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                halus(g2);
                g2.setColor(pilih ? PRIMER_MUDA : KARTU);
                g2.fillRect(0, 0, getWidth(), getHeight());
                String teks = getText();
                if (teks == null || teks.isEmpty()) {
                    return;
                }
                Color[] nada = nadaBadge(teks);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int maks = getWidth() - 24 - 16;
                String tampil = potong(teks, fm, maks);
                int lebar = fm.stringWidth(tampil) + 18;
                int tinggi = 22;
                int x = 12;
                int y = (getHeight() - tinggi) / 2;
                g2.setColor(nada[0]);
                g2.fillRoundRect(x, y, lebar, tinggi, tinggi, tinggi);
                g2.setColor(nada[1]);
                g2.drawString(tampil, x + 9, y + (tinggi - fm.getHeight()) / 2 + fm.getAscent());
            } finally {
                g2.dispose();
            }
        }
    }

    /** Memotong teks dengan elipsis agar muat di lebar tertentu. */
    public static String potong(String teks, FontMetrics fm, int maks) {
        if (fm.stringWidth(teks) <= maks || maks <= 0) {
            return teks;
        }
        String e = "…";
        int n = teks.length();
        while (n > 0 && fm.stringWidth(teks.substring(0, n) + e) > maks) {
            n--;
        }
        return teks.substring(0, n).trim() + e;
    }

    /** Kotak centang bulat: teal dengan centang putih saat dipilih. */
    static final class IkonCentang implements Icon, UIResource {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                halus(g2);
                AbstractButton b = (AbstractButton) c;
                boolean pilih = b.getModel().isSelected();
                if (b.hasFocus()) {
                    g2.setColor(PRIMER_CINCIN);
                    g2.fillRoundRect(x - 2, y - 2, 22, 22, 9, 9);
                }
                g2.setColor(pilih ? PRIMER : KARTU);
                g2.fillRoundRect(x, y, 18, 18, 6, 6);
                if (pilih) {
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawPolyline(new int[] {x + 5, x + 8, x + 13}, new int[] {y + 9, y + 12, y + 6}, 3);
                } else {
                    g2.setColor(b.getModel().isRollover() ? PRIMER : GARIS_KUAT);
                    g2.drawRoundRect(x, y, 17, 17, 6, 6);
                }
            } finally {
                g2.dispose();
            }
        }

        @Override
        public int getIconWidth() {
            return 18;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }
    }

    /** Pengganti renderer header bila dibutuhkan dari luar paket. */
    public static TableCellRenderer rendererHeader(JTable tabel, int... kolomKanan) {
        return new RendererHeader(tabel, kolomKanan);
    }

    /** Membuat label kecil semibold untuk judul field atau kelompok. */
    public static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(FONT_LABEL);
        l.setForeground(TEKS);
        return l;
    }

    /** Memberi jarak kosong di sekitar komponen. */
    public static <T extends JComponent> T jarak(T c, int atas, int kiri, int bawah, int kanan) {
        c.setBorder(BorderFactory.createEmptyBorder(atas, kiri, bawah, kanan));
        return c;
    }
}

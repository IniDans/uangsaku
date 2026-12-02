package view;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Pembantu tata letak form: label di atas input (mudah dipindai dari atas ke bawah),
 * petunjuk kecil di bawahnya, dan baris tombol di akhir.
 */
public class Formulir extends JPanel {

    private int baris = 0;

    public Formulir() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    public Formulir tambah(String label, JComponent input) {
        return tambah(label, input, null);
    }

    /** @param petunjuk teks kecil di bawah input, boleh null */
    public Formulir tambah(String label, JComponent input, String petunjuk) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = baris++;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(baris == 1 ? 0 : 14, 0, 6, 0);
        JLabel teks = Tema.label(label);
        teks.setLabelFor(input);
        add(teks, c);

        c.gridy = baris++;
        c.insets = new Insets(0, 0, 0, 0);
        input.setFont(Tema.FONT_BIASA);
        Dimension d = input.getPreferredSize();
        input.setPreferredSize(new Dimension(Math.min(d.width, 260), Math.max(d.height, 36)));
        input.setMinimumSize(new Dimension(120, Math.max(d.height, 36)));
        add(input, c);

        if (petunjuk != null) {
            c.gridy = baris++;
            c.insets = new Insets(5, 0, 0, 0);
            add(Tema.keterangan(petunjuk), c);
        }
        return this;
    }

    /** Dua isian berdampingan dalam satu baris (misal Tanggal dan Kategori), menghemat tinggi form. */
    public Formulir sejajar(String label1, JComponent input1, String label2, JComponent input2) {
        JPanel dua = new JPanel(new java.awt.GridLayout(1, 2, 12, 0));
        dua.setOpaque(false);
        dua.add(new Formulir().tambah(label1, input1));
        dua.add(new Formulir().tambah(label2, input2));
        return tambahBebas(dua);
    }

    /** Komponen apa saja selebar form, misalnya deretan tombol cepat. */
    public Formulir tambahBebas(JComponent komponen) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = baris;
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(baris == 0 ? 0 : 14, 0, 0, 0);
        baris++;
        add(komponen, c);
        return this;
    }

    public Formulir tombol(JComponent... tombol) {
        JPanel deret = new JPanel(new TataBungkus(8));
        deret.setOpaque(false);
        for (JComponent t : tombol) {
            deret.add(t);
        }
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = baris++;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(20, -2, 0, 0);
        add(deret, c);

        // Pengisi kosong yang menyerap sisa tinggi agar form menempel di atas, tidak melayang di tengah.
        GridBagConstraints isi = new GridBagConstraints();
        isi.gridx = 0;
        isi.gridy = baris++;
        isi.weighty = 1;
        add(javax.swing.Box.createVerticalGlue(), isi);
        return this;
    }

    /**
     * Baris tombol yang turun ke baris berikutnya bila tidak muat, alih-alih
     * menyembunyikan tombol terakhir seperti FlowLayout biasa.
     */
    static final class TataBungkus implements java.awt.LayoutManager {
        private final int jarak;
        private int lebarTerakhir = -1;

        TataBungkus(int jarak) {
            this.jarak = jarak;
        }

        @Override
        public void addLayoutComponent(String nama, java.awt.Component c) {
        }

        @Override
        public void removeLayoutComponent(java.awt.Component c) {
        }

        @Override
        public Dimension preferredLayoutSize(java.awt.Container target) {
            return atur(target, target.getWidth() > 0 ? target.getWidth() : Integer.MAX_VALUE, false);
        }

        @Override
        public Dimension minimumLayoutSize(java.awt.Container target) {
            Dimension d = preferredLayoutSize(target);
            d.width = 0;
            return d;
        }

        @Override
        public void layoutContainer(java.awt.Container target) {
            Dimension d = atur(target, target.getWidth(), true);
            // Begitu lebar sebenarnya diketahui, tinggi baris tombol bisa berubah: minta tata ulang sekali.
            if (target.getWidth() != lebarTerakhir) {
                lebarTerakhir = target.getWidth();
                if (d.height != target.getHeight()) {
                    javax.swing.SwingUtilities.invokeLater(target::revalidate);
                }
            }
        }

        private Dimension atur(java.awt.Container target, int maks, boolean tempatkan) {
            synchronized (target.getTreeLock()) {
                int x = 0;
                int y = 0;
                int tinggiBaris = 0;
                int lebar = 0;
                for (java.awt.Component c : target.getComponents()) {
                    if (!c.isVisible()) {
                        continue;
                    }
                    Dimension d = c.getPreferredSize();
                    if (x > 0 && x + jarak + d.width > maks) {
                        y += tinggiBaris + jarak;
                        x = 0;
                        tinggiBaris = 0;
                    }
                    if (x > 0) {
                        x += jarak;
                    }
                    if (tempatkan) {
                        c.setBounds(x, y, d.width, d.height);
                    }
                    x += d.width;
                    lebar = Math.max(lebar, x);
                    tinggiBaris = Math.max(tinggiBaris, d.height);
                }
                return new Dimension(lebar, y + tinggiBaris);
            }
        }
    }
}

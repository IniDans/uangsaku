package view;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;

/**
 * Daftar "label ... nilai" rata kanan, pengganti tabel HTML untuk ringkasan angka.
 * Panggil {@link #bersihkan()} lalu isi ulang setiap kali data berubah.
 */
public class DaftarNilai extends JPanel {

    private int baris;

    public DaftarNilai() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    public DaftarNilai bersihkan() {
        removeAll();
        baris = 0;
        return this;
    }

    public DaftarNilai baris(String label, String nilai) {
        return baris(label, nilai, Tema.TEKS, false);
    }

    public DaftarNilai baris(String label, String nilai, Color warnaNilai) {
        return baris(label, nilai, warnaNilai, false);
    }

    /** Baris hasil akhir: diberi garis di atas dan teks semibold. */
    public DaftarNilai total(String label, String nilai, Color warnaNilai) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = baris++;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        JSeparator s = new JSeparator();
        s.setForeground(Tema.GARIS);
        s.setBackground(Tema.KARTU);
        add(s, c);
        return baris(label, nilai, warnaNilai, true);
    }

    private DaftarNilai baris(String label, String nilai, Color warnaNilai, boolean tebal) {
        JLabel kiri = new JLabel(label);
        kiri.setFont(tebal ? Tema.FONT_LABEL.deriveFont(13f) : Tema.FONT_BIASA);
        kiri.setForeground(tebal ? Tema.TEKS : Tema.TEKS_SEKUNDER);
        JLabel kanan = new JLabel(nilai);
        kanan.setFont(tebal ? Tema.tebal(14f) : Tema.FONT_BIASA);
        kanan.setForeground(warnaNilai);
        kanan.setHorizontalAlignment(JLabel.RIGHT);

        GridBagConstraints c = new GridBagConstraints();
        c.gridy = baris++;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 1;
        c.insets = new Insets(4, 0, 4, 16);
        add(kiri, c);
        c.gridx = 1;
        c.weightx = 0;
        c.anchor = GridBagConstraints.EAST;
        c.insets = new Insets(4, 0, 4, 0);
        add(kanan, c);
        return this;
    }

    /** Teks kecil penjelas di bawah daftar. */
    public DaftarNilai catatan(String teks) {
        JLabel l = Tema.keterangan(teks);
        l.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = baris++;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        add(l, c);
        return this;
    }

    /** Menutup pengisian: komponen diperbarui di layar. */
    public void selesai() {
        revalidate();
        repaint();
    }
}

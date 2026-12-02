package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/** Kotak pesan berwarna (aman / waspada / info) berisi ikon, judul, dan butir saran opsional. */
public class KotakPesan extends PanelBulat {

    public enum Nada { SUKSES, WASPADA, INFO }

    private final JLabel ikon = new JLabel();
    private final JPanel isi = new JPanel();

    public KotakPesan() {
        super(new BorderLayout(10, 0));
        tanpaBayangan();
        setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 14));
        ikon.setVerticalAlignment(SwingConstants.TOP);
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        add(ikon, BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);
    }

    public void setPesan(Nada nada, String judul, List<String> butir) {
        Color latar;
        Color garis;
        Color aksen;
        String namaIkon;
        switch (nada) {
            case WASPADA:
                latar = Tema.LATAR_WASPADA;
                garis = Tema.WASPADA_GARIS;
                aksen = Tema.WASPADA;
                namaIkon = Ikon.WASPADA;
                break;
            case SUKSES:
                latar = Tema.SUKSES_MUDA;
                garis = new Color(0xC3E6CE);
                aksen = Tema.SUKSES;
                namaIkon = Ikon.CEK;
                break;
            default:
                latar = Tema.PERMUKAAN_REDUP;
                garis = Tema.GARIS;
                aksen = Tema.TEKS_SEKUNDER;
                namaIkon = Ikon.INFO;
        }
        warna(latar, garis);
        ikon.setIcon(new Ikon(namaIkon, 18, aksen));
        isi.removeAll();
        JLabel j = new JLabel(judul);
        j.setFont(Tema.FONT_LABEL.deriveFont(13f));
        j.setForeground(nada == Nada.INFO ? Tema.TEKS : aksen);
        j.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(j);
        if (butir != null) {
            for (String b : butir) {
                JTextArea t = new JTextArea("•  " + b);
                t.setEditable(false);
                t.setFocusable(false);
                t.setLineWrap(true);
                t.setWrapStyleWord(true);
                t.setOpaque(false);
                t.setFont(Tema.FONT_BIASA);
                t.setForeground(Tema.TEKS);
                t.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
                t.setAlignmentX(LEFT_ALIGNMENT);
                isi.add(t);
            }
        }
        revalidate();
        repaint();
    }
}

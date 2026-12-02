package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import model.Kota;
import model.TempatHiburan;
import model.TierAnggaran;
import service.SistemKeuangan;
import util.RupiahFormatter;

/** Rekomendasi hiburan sesuai kota rantau dan sisa budget hiburan, plus pengelolaan data tempat. */
public class HiburanPanel extends BasePanel {

    private final JLabel nilaiKota = nilai();
    private final JLabel nilaiSisa = nilai();
    private final JLabel nilaiTier = nilai();
    private final JLabel infoStatus = Tema.keterangan(" ");
    private final JTable tabelRekomendasi;
    private final DefaultTableModel modelRekomendasi = Tema.modelTabel("Tempat", "Lokasi", "Estimasi biaya", "Tier");
    private final DefaultTableModel modelSemua = Tema.modelTabel("Tempat", "Lokasi", "Kota", "Estimasi biaya", "Tier");
    private final JTable tabelSemua = Tema.tabel(modelSemua, 3);
    private final List<TempatHiburan> tampil = new ArrayList<>();

    private final JTextField inputNama = new JTextField(14);
    private final JTextField inputLokasi = new JTextField(14);
    private final JComboBox<String> pilihKota = new JComboBox<>();
    private final JTextField inputMin = new JTextField(10);
    private final JTextField inputMaks = new JTextField(10);
    private final JComboBox<String> pilihTier = new JComboBox<>(TierAnggaran.NAMA_TIER.toArray(new String[0]));

    public HiburanPanel(SistemKeuangan sistem, Runnable penyegar) {
        super(sistem, penyegar, "Rekomendasi Hiburan",
                "Tempat di kota rantau yang biaya minimumnya masih terjangkau sisa budget hiburan. Biaya = estimasi dummy.");
        tabelRekomendasi = Tema.tabel(modelRekomendasi, 2);
        Tema.kolomBadge(tabelRekomendasi, 3);
        Tema.kolomBadge(tabelSemua, 4);

        JPanel angka = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        angka.setOpaque(false);
        angka.add(stat("Kota", nilaiKota));
        angka.add(stat("Sisa budget hiburan", nilaiSisa));
        angka.add(stat("Tier anggaran", nilaiTier));
        JPanel kepala = new JPanel(new BorderLayout(0, 6));
        kepala.setOpaque(false);
        kepala.add(angka, BorderLayout.NORTH);
        kepala.add(infoStatus, BorderLayout.CENTER);

        JPanel rekomendasi = new JPanel(new BorderLayout(0, 12));
        rekomendasi.setOpaque(false);
        rekomendasi.add(kepala, BorderLayout.NORTH);
        JScrollPane gulirRekomendasi = Tema.gulir(tabelRekomendasi);
        gulirRekomendasi.setPreferredSize(new Dimension(400, 36 + 6 * 36 + 2));
        rekomendasi.add(gulirRekomendasi, BorderLayout.CENTER);

        JButton tambah = Tema.tombolPrimer("Tambah tempat");
        tambah.addActionListener(e -> {
            if (jalankan(() -> sistem.tambahTempatHiburan(inputNama.getText(), inputLokasi.getText(),
                    (String) pilihKota.getSelectedItem(), RupiahFormatter.parse(inputMin.getText(), "Biaya minimum"),
                    RupiahFormatter.parse(inputMaks.getText(), "Biaya maksimum"), (String) pilihTier.getSelectedItem()))) {
                inputNama.setText("");
                inputLokasi.setText("");
                inputMin.setText("");
                inputMaks.setText("");
            }
        });
        JButton hapus = Tema.tombolBahaya("Hapus terpilih");
        hapus.addActionListener(e -> {
            int baris = tabelSemua.getSelectedRow();
            if (baris < 0 || baris >= tampil.size()) {
                tampilkanError("Pilih tempat di tabel data tempat hiburan terlebih dahulu.");
                return;
            }
            TempatHiburan t = tampil.get(baris);
            if (konfirmasi("Hapus " + t.getNamaTempat() + " (" + t.getKota() + ")?", "Konfirmasi hapus")) {
                jalankan(() -> sistem.hapusTempatHiburan(t.getNamaTempat(), t.getKota()));
            }
        });
        Formulir form = new Formulir()
                .tambah("Nama tempat", inputNama)
                .tambah("Lokasi", inputLokasi)
                .tambah("Kota", pilihKota)
                .tambah("Biaya minimum (Rp)", inputMin, "Isi 0 untuk tempat gratis")
                .tambah("Biaya maksimum (Rp)", inputMaks)
                .tambah("Tier", pilihTier);
        form.tombol(tambah, hapus);

        JPanel kelola = new JPanel(new BorderLayout(20, 0));
        kelola.setOpaque(false);
        kelola.add(Tema.lebarTetap(form, 280), BorderLayout.WEST);
        JScrollPane gulirSemua = Tema.gulir(tabelSemua);
        gulirSemua.setPreferredSize(new Dimension(400, 300));
        kelola.add(gulirSemua, BorderLayout.CENTER);

        // Dua bagian bertumpuk dengan tinggi alami; halaman menggulir bila jendela pendek,
        // sehingga form tidak terpotong.
        DashboardPanel.PanelLebar tumpuk = new DashboardPanel.PanelLebar();
        tumpuk.setOpaque(false);
        JPanel atas = bagian("Rekomendasi untuk Anda", rekomendasi);
        JPanel bawah = bagian("Data tempat hiburan (semua kota)", kelola);
        atas.setAlignmentX(LEFT_ALIGNMENT);
        bawah.setAlignmentX(LEFT_ALIGNMENT);
        tumpuk.add(atas);
        tumpuk.add(Box.createVerticalStrut(16));
        tumpuk.add(bawah);
        JScrollPane gulir = new JScrollPane(tumpuk);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Tema.LATAR);
        gulir.getVerticalScrollBar().setUnitIncrement(16);
        gulir.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        getIsi().add(gulir, BorderLayout.CENTER);
    }

    private static JLabel nilai() {
        JLabel l = new JLabel(" ");
        l.setFont(Tema.tebal(15f));
        l.setForeground(Tema.TEKS);
        return l;
    }

    private static JPanel stat(String judul, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        p.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 36));
        p.add(Tema.keterangan(judul), BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    private static String biaya(TempatHiburan t) {
        if (t.getBiayaMaksimum() == 0) {
            return "Gratis";
        }
        return RupiahFormatter.format(t.getBiayaMinimum()) + " – " + RupiahFormatter.format(t.getBiayaMaksimum());
    }

    @Override
    public void muatUlang() {
        String kotaMahasiswa = sistem.getMahasiswa().getKota().getNamaKota();
        long sisaHiburan = sistem.getSisaBudgetHiburan();
        List<TempatHiburan> rekomendasi = sistem.getRekomendasiHiburan();
        String status;
        if (sistem.getTempatHiburanKotaMahasiswa().isEmpty()) {
            status = "Belum ada data tempat hiburan untuk " + kotaMahasiswa + ". Tambahkan lewat form di bawah.";
        } else if (rekomendasi.isEmpty()) {
            status = "Budget hiburan habis. Tahan dulu sampai kiriman berikutnya.";
        } else {
            status = rekomendasi.size() + " tempat terjangkau, diurutkan dari yang termurah.";
        }
        nilaiKota.setText(kotaMahasiswa);
        nilaiSisa.setText(RupiahFormatter.format(sisaHiburan));
        nilaiSisa.setForeground(sisaHiburan <= 0 ? Tema.BAHAYA : Tema.TEKS);
        nilaiTier.setText(sistem.getTierSaatIni().getNamaTier());
        infoStatus.setText(status);
        modelRekomendasi.setRowCount(0);
        for (TempatHiburan t : rekomendasi) {
            modelRekomendasi.addRow(new Object[] {t.getNamaTempat(), t.getLokasi(), biaya(t), t.getTier()});
        }

        Object kotaDipilih = pilihKota.getSelectedItem();
        pilihKota.removeAllItems();
        for (Kota k : sistem.getDaftarKota()) {
            pilihKota.addItem(k.getNamaKota());
        }
        pilihKota.setSelectedItem(kotaDipilih != null ? kotaDipilih : kotaMahasiswa);

        tampil.clear();
        tampil.addAll(sistem.getDaftarTempatHiburan());
        modelSemua.setRowCount(0);
        for (TempatHiburan t : tampil) {
            modelSemua.addRow(new Object[] {t.getNamaTempat(), t.getLokasi(), t.getKota(), biaya(t), t.getTier()});
        }
        Tema.pasLebarKolom(tabelRekomendasi, 0);
        Tema.pasLebarKolom(tabelSemua, 0);
    }
}

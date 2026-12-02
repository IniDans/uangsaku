package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
    private final Chip chipSemua = new Chip("Semua");
    private final Map<String, Chip> chipSelera = new LinkedHashMap<>();
    private final JTable tabelRekomendasi;
    private final DefaultTableModel modelRekomendasi =
            Tema.modelTabel("Tempat", "Kategori", "Lokasi", "Estimasi biaya", "Tier");
    private final DefaultTableModel modelSemua =
            Tema.modelTabel("Tempat", "Kategori", "Lokasi", "Kota", "Estimasi biaya", "Tier");
    private final JTable tabelSemua = Tema.tabel(modelSemua, 4);
    private final List<TempatHiburan> tampil = new ArrayList<>();

    private final JTextField inputNama = new JTextField(14);
    private final JTextField inputLokasi = new JTextField(14);
    private final JComboBox<String> pilihKategori =
            new JComboBox<>(TempatHiburan.KATEGORI.toArray(new String[0]));
    private final JComboBox<String> pilihKota = new JComboBox<>();
    private final JTextField inputMin = new JTextField(10);
    private final JTextField inputMaks = new JTextField(10);
    private final JComboBox<String> pilihTier = new JComboBox<>(TierAnggaran.NAMA_TIER.toArray(new String[0]));

    public HiburanPanel(SistemKeuangan sistem, Runnable penyegar) {
        super(sistem, penyegar, "Rekomendasi Hiburan",
                "Tempat di kota rantau yang sesuai selera Anda dan masih terjangkau sisa budget hiburan."
                + " Biaya = estimasi dummy.");
        tabelRekomendasi = Tema.tabel(modelRekomendasi, 3);
        Tema.kolomBadge(tabelRekomendasi, 4);
        Tema.kolomBadge(tabelSemua, 5);

        JPanel angka = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        angka.setOpaque(false);
        angka.add(stat("Kota", nilaiKota));
        angka.add(stat("Sisa budget hiburan", nilaiSisa));
        angka.add(stat("Tier anggaran", nilaiTier));
        // Pilihan selera: "Semua" atau satu/lebih kategori. Disimpan ke config agar diingat.
        JPanel deretChip = new JPanel(new Formulir.TataBungkus(8));
        deretChip.setOpaque(false);
        chipSemua.addActionListener(e -> jalankan(() -> sistem.ubahSeleraHiburan(List.of())));
        deretChip.add(chipSemua);
        for (String k : TempatHiburan.KATEGORI) {
            if (k.equals(TempatHiburan.LAINNYA)) {
                continue;
            }
            Chip c = new Chip(k);
            c.addActionListener(e -> simpanSelera());
            chipSelera.put(k, c);
            deretChip.add(c);
        }
        JLabel judulSelera = new JLabel("Selera Anda");
        judulSelera.setFont(Tema.FONT_LABEL);
        judulSelera.setForeground(Tema.TEKS);
        JPanel selera = new JPanel(new BorderLayout(0, 8));
        selera.setOpaque(false);
        selera.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        selera.add(judulSelera, BorderLayout.NORTH);
        selera.add(deretChip, BorderLayout.CENTER);
        selera.add(infoStatus, BorderLayout.SOUTH);

        JPanel kepala = new JPanel(new BorderLayout(0, 6));
        kepala.setOpaque(false);
        kepala.add(angka, BorderLayout.NORTH);
        kepala.add(selera, BorderLayout.CENTER);

        JPanel rekomendasi = new JPanel(new BorderLayout(0, 12));
        rekomendasi.setOpaque(false);
        rekomendasi.add(kepala, BorderLayout.NORTH);
        JScrollPane gulirRekomendasi = Tema.gulir(tabelRekomendasi);
        gulirRekomendasi.setPreferredSize(new Dimension(400, 36 + 8 * 36 + 2));
        rekomendasi.add(gulirRekomendasi, BorderLayout.CENTER);

        JButton tambah = Tema.tombolPrimer("Tambah tempat");
        tambah.addActionListener(e -> {
            if (jalankan(() -> sistem.tambahTempatHiburan(inputNama.getText(), inputLokasi.getText(),
                    (String) pilihKota.getSelectedItem(), RupiahFormatter.parse(inputMin.getText(), "Biaya minimum"),
                    RupiahFormatter.parse(inputMaks.getText(), "Biaya maksimum"), (String) pilihTier.getSelectedItem(),
                    (String) pilihKategori.getSelectedItem()))) {
                inputNama.setText("");
                inputLokasi.setText("");
                inputMin.setText("");
                inputMaks.setText("");
            }
        });
        JButton ubah = Tema.tombolSekunder("Simpan perubahan");
        ubah.addActionListener(e -> {
            TempatHiburan t = terpilih();
            if (t == null) {
                tampilkanError("Pilih tempat di tabel data tempat hiburan terlebih dahulu.");
                return;
            }
            if (jalankan(() -> sistem.ubahTempatHiburan(t.getNamaTempat(), t.getKota(), inputNama.getText(),
                    inputLokasi.getText(), (String) pilihKota.getSelectedItem(),
                    RupiahFormatter.parse(inputMin.getText(), "Biaya minimum"),
                    RupiahFormatter.parse(inputMaks.getText(), "Biaya maksimum"), (String) pilihTier.getSelectedItem(),
                    (String) pilihKategori.getSelectedItem()))) {
                bersihkanForm();
                info("Tempat hiburan diperbarui.");
            }
        });
        JButton hapus = Tema.tombolBahaya("Hapus");
        hapus.addActionListener(e -> {
            TempatHiburan t = terpilih();
            if (t == null) {
                tampilkanError("Pilih tempat di tabel data tempat hiburan terlebih dahulu.");
                return;
            }
            if (konfirmasi("Hapus " + t.getNamaTempat() + " (" + t.getKota() + ")?", "Konfirmasi hapus")
                    && jalankan(() -> sistem.hapusTempatHiburan(t.getNamaTempat(), t.getKota()))) {
                bersihkanForm();
            }
        });
        JButton bersih = Tema.tombolSekunder("Bersihkan");
        bersih.addActionListener(e -> bersihkanForm());
        tabelSemua.getSelectionModel().addListSelectionListener(e -> {
            TempatHiburan t = terpilih();
            if (!e.getValueIsAdjusting() && t != null) {
                inputNama.setText(t.getNamaTempat());
                inputLokasi.setText(t.getLokasi());
                pilihKategori.setSelectedItem(t.getKategori());
                pilihKota.setSelectedItem(t.getKota());
                inputMin.setText(RupiahFormatter.formatAngka(t.getBiayaMinimum()));
                inputMaks.setText(RupiahFormatter.formatAngka(t.getBiayaMaksimum()));
                pilihTier.setSelectedItem(t.getTier());
            }
        });
        Formulir form = new Formulir()
                .tambah("Nama tempat", inputNama)
                .tambah("Kategori", pilihKategori)
                .tambah("Lokasi", inputLokasi)
                .tambah("Kota", pilihKota)
                .tambah("Biaya minimum (Rp)", inputMin, "Isi 0 untuk tempat gratis")
                .tambah("Biaya maksimum (Rp)", inputMaks)
                .tambah("Tier", pilihTier);
        form.tombol(tambah, ubah, hapus, bersih);

        JPanel kelola = new JPanel(new BorderLayout(20, 0));
        kelola.setOpaque(false);
        kelola.add(Tema.lebarTetap(form, 300), BorderLayout.WEST);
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

    private TempatHiburan terpilih() {
        int baris = tabelSemua.getSelectedRow();
        return baris < 0 || baris >= tampil.size() ? null : tampil.get(baris);
    }

    private void bersihkanForm() {
        tabelSemua.clearSelection();
        inputNama.setText("");
        inputLokasi.setText("");
        inputMin.setText("");
        inputMaks.setText("");
    }

    private void simpanSelera() {
        List<String> dipilih = new ArrayList<>();
        for (Map.Entry<String, Chip> e : chipSelera.entrySet()) {
            if (e.getValue().isSelected()) {
                dipilih.add(e.getKey());
            }
        }
        jalankan(() -> sistem.ubahSeleraHiburan(dipilih));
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
        List<TempatHiburan> terjangkau = sistem.getHiburanTerjangkau();
        List<TempatHiburan> rekomendasi = sistem.getRekomendasiHiburan();
        List<String> selera = sistem.getSeleraHiburan();
        chipSemua.setSelected(selera.isEmpty());
        for (Map.Entry<String, Chip> e : chipSelera.entrySet()) {
            e.getValue().setSelected(selera.contains(e.getKey()));
        }
        String status;
        if (sistem.getTempatHiburanKotaMahasiswa().isEmpty()) {
            status = "Belum ada data tempat hiburan untuk " + kotaMahasiswa + ". Tambahkan lewat form di bawah.";
        } else if (terjangkau.isEmpty()) {
            status = "Budget hiburan habis. Tahan dulu sampai kiriman berikutnya.";
        } else if (rekomendasi.isEmpty()) {
            status = "Belum ada tempat terjangkau untuk selera ini. Pilih selera lain atau Semua.";
        } else if (selera.isEmpty()) {
            status = rekomendasi.size() + " tempat terjangkau, diurutkan dari yang termurah.";
        } else {
            status = rekomendasi.size() + " dari " + terjangkau.size()
                    + " tempat terjangkau cocok dengan selera Anda, diurutkan dari yang termurah.";
        }
        nilaiKota.setText(kotaMahasiswa);
        nilaiSisa.setText(RupiahFormatter.format(sisaHiburan));
        nilaiSisa.setForeground(sisaHiburan <= 0 ? Tema.BAHAYA : Tema.TEKS);
        nilaiTier.setText(sistem.getTierSaatIni().getNamaTier());
        infoStatus.setText(status);
        modelRekomendasi.setRowCount(0);
        for (TempatHiburan t : rekomendasi) {
            modelRekomendasi.addRow(new Object[] {t.getNamaTempat(), t.getKategori(), t.getLokasi(), biaya(t), t.getTier()});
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
            modelSemua.addRow(new Object[] {
                t.getNamaTempat(), t.getKategori(), t.getLokasi(), t.getKota(), biaya(t), t.getTier()
            });
        }
        Tema.pasLebarKolom(tabelRekomendasi, 0);
        Tema.pasLebarKolom(tabelSemua, 0);
    }
}

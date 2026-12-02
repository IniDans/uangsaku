package view;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import model.Kiriman;
import service.PerbandinganKategori;
import service.RingkasanPeriode;
import util.DateHelper;
import util.RupiahFormatter;

/**
 * Laporan pengeluaran harian: perbandingan per kategori dengan periode lalu
 * (pada hari ke-N yang sama) dan riwayat semua periode kiriman.
 */
public class LaporanPanel extends BasePanel {

    private final JLabel nilaiPeriode = angka();
    private final JLabel nilaiHari = angka();
    private final JLabel nilaiTerpakai = angka();
    private final JLabel nilaiRata = angka();
    private final JLabel nilaiLalu = angka();
    private final JLabel judulLalu = Tema.keterangan("Periode lalu");

    private final JTextArea ringkasBanding = Tema.teksBungkus(" ");
    private final DefaultTableModel modelBanding =
            Tema.modelTabel("Kategori", "Periode ini", "Periode lalu", "Perubahan");
    private final JTable tabelBanding = Tema.tabel(modelBanding, 1, 2);
    private final DefaultTableModel modelRiwayat =
            Tema.modelTabel("Periode", "Terpakai", "Status");
    private final JTable tabelRiwayat = Tema.tabel(modelRiwayat, 1);

    public LaporanPanel(service.SistemKeuangan sistem, Runnable penyegar) {
        super(sistem, penyegar, "Laporan",
                "Bandingkan pengeluaran harian dengan periode kiriman sebelumnya dan lihat riwayat setiap periode.");

        PanelBulat ringkasan = new PanelBulat(new GridLayout(1, 5, 20, 0));
        ringkasan.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        ringkasan.add(stat(Tema.keterangan("Periode aktif"), nilaiPeriode));
        ringkasan.add(stat(Tema.keterangan("Hari berjalan"), nilaiHari));
        ringkasan.add(stat(Tema.keterangan("Terpakai sejauh ini"), nilaiTerpakai));
        ringkasan.add(stat(Tema.keterangan("Rata-rata per hari"), nilaiRata));
        ringkasan.add(stat(judulLalu, nilaiLalu));

        Tema.kolomBadge(tabelBanding, 3);
        ringkasBanding.setFont(Tema.FONT_BIASA);
        ringkasBanding.setForeground(Tema.TEKS);
        JPanel banding = new JPanel(new BorderLayout(0, 12));
        banding.setOpaque(false);
        banding.add(ringkasBanding, BorderLayout.NORTH);
        banding.add(Tema.gulir(tabelBanding), BorderLayout.CENTER);

        Tema.kolomBadge(tabelRiwayat, 2);

        // Perbandingan lebih lebar (4 kolom angka + badge), riwayat cukup ringkas.
        JPanel bawah = new JPanel(new GridBagLayout());
        bawah.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.weightx = 0.55;
        c.insets = new Insets(0, 0, 0, 16);
        bawah.add(lebarBobot(bagian("Dibanding periode lalu", banding)), c);
        c.weightx = 0.45;
        c.insets = new Insets(0, 0, 0, 0);
        bawah.add(lebarBobot(bagian("Riwayat periode kiriman", Tema.gulir(tabelRiwayat))), c);

        JPanel isi = new JPanel(new BorderLayout(0, 16));
        isi.setOpaque(false);
        isi.add(ringkasan, BorderLayout.NORTH);
        isi.add(bawah, BorderLayout.CENTER);
        getIsi().add(isi, BorderLayout.CENTER);
    }

    private static void kunciLebar(JTable tabel, int kolom) {
        javax.swing.table.TableColumn tc = tabel.getColumnModel().getColumn(kolom);
        tc.setMinWidth(tc.getPreferredWidth());
    }

    /** Lebar kolom ditentukan bobot GridBag saja, bukan lebar isi tabel. */
    private static JPanel lebarBobot(JPanel p) {
        p.setPreferredSize(new java.awt.Dimension(10, 10));
        p.setMinimumSize(new java.awt.Dimension(10, 10));
        return p;
    }

    private static JLabel angka() {
        JLabel l = new JLabel("-");
        l.setFont(Tema.tebal(16f));
        l.setForeground(Tema.TEKS);
        return l;
    }

    private static JPanel stat(JLabel judul, JLabel nilai) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        judul.setFont(Tema.FONT_LABEL);
        p.add(judul, BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    static String rentang(RingkasanPeriode p) {
        return DateHelper.formatRentang(p.getMulai(), p.getAkhir());
    }

    @Override
    public void muatUlang() {
        Kiriman aktif = sistem.getMahasiswa().getKirimanAktif();
        List<RingkasanPeriode> riwayat = sistem.getRiwayatPeriode();
        RingkasanPeriode ini = null;
        for (RingkasanPeriode p : riwayat) {
            if (p.getKiriman() == aktif) {
                ini = p;
            }
        }
        int hari = sistem.getHariBerjalan();
        RingkasanPeriode lalu = sistem.getPeriodeSebelumnya();

        if (ini == null) {
            nilaiPeriode.setText("-");
            nilaiHari.setText("-");
            nilaiTerpakai.setText("-");
            nilaiRata.setText("-");
        } else {
            nilaiPeriode.setText(rentang(ini));
            nilaiHari.setText(hari + " dari " + ini.getJumlahHari());
            nilaiTerpakai.setText(RupiahFormatter.format(ini.totalSampaiHariKe(hari, null)));
            nilaiRata.setText(RupiahFormatter.format(ini.rataRataHarian(hari)));
        }
        judulLalu.setText(hari > 0 ? "Lalu, hari 1\u2013" + hari : "Periode lalu");
        nilaiLalu.setText(lalu == null || hari == 0 ? "-" : RupiahFormatter.format(lalu.totalSampaiHariKe(hari, null)));

        modelBanding.setRowCount(0);
        List<PerbandinganKategori> banding = sistem.getPerbandinganKategori();
        if (banding.isEmpty()) {
            ringkasBanding.setText(ini == null
                    ? "Catat uang kiriman terlebih dahulu untuk melihat laporan."
                    : "Belum ada periode sebelumnya untuk dibandingkan. Perbandingan muncul setelah Anda punya "
                            + "dua periode kiriman atau lebih.");
        } else {
            long totalIni = 0;
            long totalLalu = 0;
            for (PerbandinganKategori b : banding) {
                totalIni += b.ini();
                totalLalu += b.lalu();
                modelBanding.addRow(new Object[] {
                    b.kategori(), RupiahFormatter.format(b.ini()), RupiahFormatter.format(b.lalu()), b.keterangan()
                });
            }
            PerbandinganKategori total = new PerbandinganKategori("Total", totalIni, totalLalu);
            modelBanding.addRow(new Object[] {
                "Total", RupiahFormatter.format(totalIni), RupiahFormatter.format(totalLalu), total.keterangan()
            });
            ringkasBanding.setText(kalimatTotal(total, hari));
        }

        modelRiwayat.setRowCount(0);
        for (RingkasanPeriode p : riwayat) {
            boolean berjalan = p == ini;
            modelRiwayat.addRow(new Object[] {
                rentang(p), RupiahFormatter.format(berjalan ? p.totalSampaiHariKe(hari, null) : p.getTotal()),
                berjalan ? "Berjalan" : "Selesai"
            });
        }
        Tema.pasLebarKolom(tabelBanding, 0);
        Tema.pasLebarKolom(tabelRiwayat, 0);
        // Badge tidak boleh terpotong; yang menyempit kolom teks pertama.
        kunciLebar(tabelBanding, 3);
        kunciLebar(tabelRiwayat, 2);
    }

    private static String kalimatTotal(PerbandinganKategori total, int hari) {
        String awal = "Sampai hari ke-" + hari + ", pengeluaran harian Anda " + RupiahFormatter.format(total.ini());
        if (total.lalu() == 0) {
            return awal + ". Periode lalu belum ada pengeluaran pada rentang hari yang sama.";
        }
        long persen = Math.round(total.perubahan() * 100);
        String arah = persen == 0 ? "sama dengan" : (persen > 0 ? "naik " + persen + "% dari" : "turun " + -persen + "% dari");
        return awal + ", " + arah + " " + RupiahFormatter.format(total.lalu())
                + " pada hari yang sama periode lalu.";
    }
}

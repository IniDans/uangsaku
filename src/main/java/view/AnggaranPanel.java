package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import model.Anggaran;
import model.Peringatan;
import model.TierAnggaran;
import service.SistemKeuangan;
import util.RupiahFormatter;

/** Rincian perhitungan anggaran, tier, dan saran hemat. Halaman ini hanya menampilkan. */
public class AnggaranPanel extends BasePanel {

    private final DefaultTableModel modelRincian = Tema.modelTabel("Komponen", "Nilai", "Terpakai", "Sisa");
    private final JTable tabelRincian = Tema.tabel(modelRincian, 1, 2, 3);
    private final JLabel infoTier = new JLabel();
    private final JTextArea infoFaktor = Tema.teksBungkus(" ");
    private final JPanel daftarTier = new JPanel();
    private final KotakPesan saran = new KotakPesan();

    public AnggaranPanel(SistemKeuangan sistem, Runnable penyegar) {
        super(sistem, penyegar, "Anggaran",
                "Dihitung ulang otomatis setiap kiriman, pengeluaran tetap, tabungan, atau pengaturan berubah.");

        infoTier.setFont(Tema.tebal(14f));
        infoTier.setForeground(Tema.TEKS);
        daftarTier.setOpaque(false);
        daftarTier.setLayout(new BoxLayout(daftarTier, BoxLayout.Y_AXIS));

        JPanel kepalaTier = new JPanel(new BorderLayout(0, 2));
        kepalaTier.setOpaque(false);
        kepalaTier.add(infoTier, BorderLayout.NORTH);
        kepalaTier.add(infoFaktor, BorderLayout.CENTER);

        JPanel tumpuk = new JPanel();
        tumpuk.setOpaque(false);
        tumpuk.setLayout(new BoxLayout(tumpuk, BoxLayout.Y_AXIS));
        for (JPanel p : new JPanel[] {kepalaTier, daftarTier, saran}) {
            p.setAlignmentX(LEFT_ALIGNMENT);
        }
        tumpuk.add(kepalaTier);
        tumpuk.add(Box.createVerticalStrut(14));
        tumpuk.add(daftarTier);
        tumpuk.add(Box.createVerticalStrut(16));
        tumpuk.add(saran);
        JPanel wadah = new JPanel(new BorderLayout());
        wadah.setOpaque(false);
        wadah.add(tumpuk, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.weightx = 0.6;
        JPanel kartuRincian = bagian("Rincian anggaran periode ini", Tema.gulir(tabelRincian));
        kartuRincian.setPreferredSize(new Dimension(10, 10));
        grid.add(kartuRincian, c);
        c.weightx = 0.4;
        c.insets = new Insets(0, 16, 0, 0);
        JPanel kartuTier = bagian("Tier anggaran", wadah);
        kartuTier.setPreferredSize(new Dimension(10, 10));
        grid.add(kartuTier, c);
        getIsi().add(grid, BorderLayout.CENTER);
    }

    @Override
    public void muatUlang() {
        Anggaran a = sistem.getAnggaran();
        String persenMakan = Tema.persen(sistem.getConfig().getPersenMakan());
        String persenHiburan = Tema.persen(sistem.getConfig().getPersenHiburan());
        modelRincian.setRowCount(0);
        modelRincian.addRow(baris("Uang kiriman", sistem.getMahasiswa().getNominalKiriman()));
        modelRincian.addRow(baris("− Pengeluaran tetap", sistem.getTotalPengeluaranTetap()));
        modelRincian.addRow(baris("− Target tabungan", sistem.getTargetTabungan()));
        modelRincian.addRow(new Object[] {
            "= Dana tersedia", RupiahFormatter.format(a.getDanaTersedia()),
            RupiahFormatter.format(sistem.getTotalTransaksiPeriode()), RupiahFormatter.format(sistem.getSisaAnggaran())
        });
        modelRincian.addRow(new Object[] {"Jumlah hari periode", a.getJumlahHari() + " hari", "", ""});
        modelRincian.addRow(new Object[] {
            "Budget harian (dana ÷ hari)", RupiahFormatter.format(a.getBudgetHarian()),
            RupiahFormatter.format(sistem.getTotalTransaksiPadaTanggal(sistem.hariIni())) + " hari ini", ""
        });
        modelRincian.addRow(new Object[] {
            "Budget makan & kebutuhan (" + persenMakan + ")", RupiahFormatter.format(a.getBudgetMakan()),
            RupiahFormatter.format(sistem.getTerpakaiMakan()), RupiahFormatter.format(sistem.getSisaBudgetMakan())
        });
        modelRincian.addRow(new Object[] {
            "Budget hiburan (" + persenHiburan + ")", RupiahFormatter.format(a.getBudgetHiburan()),
            RupiahFormatter.format(sistem.getTerpakaiHiburan()), RupiahFormatter.format(sistem.getSisaBudgetHiburan())
        });
        modelRincian.addRow(baris("Saldo dompet", sistem.getSaldo()));
        Tema.pasLebarKolom(tabelRincian, 0);

        TierAnggaran sekarang = sistem.getTierSaatIni();
        String namaKota = sistem.getMahasiswa().getKota().getNamaKota();
        String faktor = String.format(Locale.forLanguageTag("id-ID"), "%.2f", sistem.getFaktorKota());
        infoTier.setText("Tier Anda: " + sekarang.getNamaTier());
        infoFaktor.setText("Batas tier kota acuan " + sistem.getConfig().getKotaAcuan()
                + " dikali faktor " + namaKota + " = " + faktor);

        daftarTier.removeAll();
        boolean pertama = true;
        for (TierAnggaran t : sistem.getDaftarTierEfektif()) {
            if (!pertama) {
                daftarTier.add(Box.createVerticalStrut(6));
            }
            pertama = false;
            String maks = t.getBatasMaksimum() == Long.MAX_VALUE ? "tanpa batas"
                    : RupiahFormatter.format(t.getBatasMaksimum());
            daftarTier.add(barisTier(t.getNamaTier(), RupiahFormatter.format(t.getBatasMinimum()) + " – " + maks,
                    t.getNamaTier().equals(sekarang.getNamaTier())));
        }
        daftarTier.revalidate();
        daftarTier.repaint();

        if (sistem.isAnggaranMenipis()) {
            saran.setPesan(KotakPesan.Nada.WASPADA, "Anggaran menipis. Saran:", Peringatan.SARAN_HEMAT);
        } else {
            saran.setPesan(KotakPesan.Nada.SUKSES, "Anggaran masih aman.", null);
        }
    }

    /** Satu tier: nama dan rentang dana tersedia; tier yang berlaku disorot teal. */
    private static JPanel barisTier(String nama, String rentang, boolean aktif) {
        PanelBulat p = new PanelBulat(new BorderLayout(12, 0));
        p.tanpaBayangan().radius(10);
        p.warna(aktif ? Tema.PRIMER_MUDA : Tema.KARTU, aktif ? Tema.PRIMER_CINCIN : Tema.GARIS);
        p.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        p.setAlignmentX(LEFT_ALIGNMENT);

        JLabel judul = new JLabel(nama);
        judul.setFont(Tema.tebal(13f));
        judul.setForeground(aktif ? Tema.PRIMER : Tema.TEKS);
        JLabel nilai = Tema.keterangan("Dana tersedia " + rentang);
        nilai.setForeground(aktif ? Tema.TEKS : Tema.TEKS_SEKUNDER);
        JPanel teks = new JPanel(new BorderLayout(0, 2));
        teks.setOpaque(false);
        teks.add(judul, BorderLayout.NORTH);
        teks.add(nilai, BorderLayout.CENTER);
        p.add(teks, BorderLayout.CENTER);
        if (aktif) {
            JPanel kanan = new JPanel(new GridBagLayout());
            kanan.setOpaque(false);
            kanan.add(new Lencana("Tier Anda").warna(Tema.PRIMER, Color.WHITE));
            p.add(kanan, BorderLayout.EAST);
        }
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    private static Object[] baris(String label, long nilai) {
        return new Object[] {label, RupiahFormatter.format(nilai), "", ""};
    }
}

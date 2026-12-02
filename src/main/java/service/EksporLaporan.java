package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import model.Transaksi;
import util.DateHelper;
import util.RupiahFormatter;

/**
 * Mengubah satu periode kiriman menjadi teks untuk dibagikan: CSV untuk spreadsheet
 * dan HTML yang rapi untuk dibaca atau dicetak dari browser. Hanya membentuk teks; penulisan file di GUI.
 */
public final class EksporLaporan {

    /** Pemisah kolom CSV. Titik koma dipakai Excel berbahasa Indonesia secara bawaan. */
    public static final char PEMISAH = ';';

    private EksporLaporan() {
    }

    /** Nama file usulan, misalnya "uangsaku-2026-11-01.csv". */
    public static String namaFile(RingkasanPeriode p, String ekstensi) {
        return "uangsaku-" + DateHelper.keIso(p.getMulai()) + "." + ekstensi;
    }

    /** Transaksi urut tanggal, satu baris per transaksi, diakhiri baris total. Nominal berupa angka polos. */
    public static String csv(RingkasanPeriode p) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.join(String.valueOf(PEMISAH), "Tanggal", "Kategori", "Keterangan", "Nominal")).append("\r\n");
        for (Transaksi t : urut(p)) {
            sb.append(DateHelper.keIso(t.getTanggal())).append(PEMISAH)
                    .append(selCsv(t.getKategori())).append(PEMISAH)
                    .append(selCsv(t.getKeterangan())).append(PEMISAH)
                    .append(t.getNominal()).append("\r\n");
        }
        sb.append(PEMISAH).append(PEMISAH).append("Total").append(PEMISAH).append(p.getTotal()).append("\r\n");
        return sb.toString();
    }

    /** Kutip sel yang mengandung pemisah, tanda kutip, atau baris baru (RFC 4180). */
    static String selCsv(String teks) {
        if (teks.indexOf(PEMISAH) < 0 && teks.indexOf('"') < 0 && teks.indexOf('\n') < 0 && teks.indexOf('\r') < 0) {
            return teks;
        }
        return '"' + teks.replace("\"", "\"\"") + '"';
    }

    /**
     * Laporan HTML mandiri (tanpa file luar) yang siap dicetak.
     *
     * @param nama          nama mahasiswa untuk judul
     * @param sisaAnggaran  sisa anggaran bila periode ini sedang berjalan, null untuk periode yang sudah selesai
     */
    public static String html(RingkasanPeriode p, String nama, Long sisaAnggaran) {
        StringBuilder sb = new StringBuilder();
        String periode = DateHelper.formatRentang(p.getMulai(), p.getAkhir());
        sb.append("<!doctype html>\n<html lang=\"id\">\n<head>\n<meta charset=\"utf-8\">\n")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n")
                .append("<title>Laporan Uang Saku ").append(esc(periode)).append("</title>\n<style>\n")
                .append("body{font:15px/1.5 system-ui,-apple-system,'Segoe UI',sans-serif;color:#18212b;")
                .append("max-width:760px;margin:40px auto;padding:0 24px}\n")
                .append("h1{font-size:24px;margin:0}h2{font-size:16px;margin:32px 0 8px}\n")
                .append(".sub{color:#5b6673;margin:4px 0 24px}\n")
                .append(".ringkas{display:flex;gap:32px;flex-wrap:wrap;padding:16px 0;border-top:1px solid #e3e7ec;")
                .append("border-bottom:1px solid #e3e7ec}\n")
                .append(".ringkas div span{display:block;color:#5b6673;font-size:13px}")
                .append(".ringkas div b{font-size:18px;font-variant-numeric:tabular-nums}\n")
                .append("table{width:100%;border-collapse:collapse}th,td{text-align:left;padding:7px 8px;")
                .append("border-bottom:1px solid #e3e7ec}th{font-size:13px;color:#5b6673;font-weight:600}\n")
                .append(".n{text-align:right;font-variant-numeric:tabular-nums;white-space:nowrap}")
                .append("tfoot td{font-weight:700;border-bottom:none}.minus{color:#b42318}\n")
                .append("footer{margin-top:40px;color:#8a94a0;font-size:12px}\n")
                .append("@media print{body{margin:0}}\n</style>\n</head>\n<body>\n");

        sb.append("<h1>Laporan Uang Saku</h1>\n<p class=\"sub\">").append(esc(nama)).append(" &middot; ")
                .append(esc(periode)).append(" (").append(p.getJumlahHari()).append(" hari)</p>\n");

        sb.append("<div class=\"ringkas\">\n");
        ringkas(sb, "Uang kiriman", RupiahFormatter.format(p.getKiriman().getNominal()), false);
        ringkas(sb, "Pengeluaran harian", RupiahFormatter.format(p.getTotal()), false);
        ringkas(sb, "Jumlah transaksi", String.valueOf(p.getTransaksi().size()), false);
        if (sisaAnggaran != null) {
            ringkas(sb, "Sisa anggaran", RupiahFormatter.format(sisaAnggaran), sisaAnggaran < 0);
        }
        sb.append("</div>\n");

        sb.append("<h2>Per kategori</h2>\n<table>\n<thead><tr><th>Kategori</th><th class=\"n\">Total</th>")
                .append("<th class=\"n\">Porsi</th></tr></thead>\n<tbody>\n");
        for (Map.Entry<String, Long> e : p.getPerKategori().entrySet()) {
            if (e.getValue() == 0) {
                continue;
            }
            long persen = p.getTotal() == 0 ? 0 : Math.round(e.getValue() * 100.0 / p.getTotal());
            sb.append("<tr><td>").append(esc(e.getKey())).append("</td><td class=\"n\">")
                    .append(RupiahFormatter.format(e.getValue())).append("</td><td class=\"n\">").append(persen)
                    .append("%</td></tr>\n");
        }
        sb.append("</tbody>\n</table>\n");

        sb.append("<h2>Transaksi</h2>\n");
        List<Transaksi> daftar = urut(p);
        if (daftar.isEmpty()) {
            sb.append("<p class=\"sub\">Belum ada transaksi pada periode ini.</p>\n");
        } else {
            sb.append("<table>\n<thead><tr><th>Tanggal</th><th>Kategori</th><th>Keterangan</th>")
                    .append("<th class=\"n\">Nominal</th></tr></thead>\n<tbody>\n");
            for (Transaksi t : daftar) {
                sb.append("<tr><td>").append(esc(DateHelper.formatSingkat(t.getTanggal()))).append("</td><td>")
                        .append(esc(t.getKategori())).append("</td><td>").append(esc(t.getKeterangan()))
                        .append("</td><td class=\"n\">").append(RupiahFormatter.format(t.getNominal()))
                        .append("</td></tr>\n");
            }
            sb.append("</tbody>\n<tfoot><tr><td colspan=\"3\">Total</td><td class=\"n\">")
                    .append(RupiahFormatter.format(p.getTotal())).append("</td></tr></tfoot>\n</table>\n");
        }
        sb.append("<footer>Dibuat dengan Uang Saku Mahasiswa Rantau</footer>\n</body>\n</html>\n");
        return sb.toString();
    }

    private static void ringkas(StringBuilder sb, String label, String nilai, boolean minus) {
        sb.append("<div><span>").append(esc(label)).append("</span><b").append(minus ? " class=\"minus\"" : "")
                .append('>').append(esc(nilai)).append("</b></div>\n");
    }

    private static List<Transaksi> urut(RingkasanPeriode p) {
        List<Transaksi> daftar = new ArrayList<>(p.getTransaksi());
        daftar.sort(Comparator.comparing(Transaksi::getTanggal));
        return daftar;
    }

    /** Escape teks untuk isi elemen HTML. */
    static String esc(String teks) {
        StringBuilder sb = new StringBuilder(teks.length());
        for (char c : teks.toCharArray()) {
            switch (c) {
                case '&' -> sb.append("&amp;");
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '"' -> sb.append("&quot;");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }
}

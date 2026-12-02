package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/**
 * Format tanggal:
 * - input pengguna  : dd/MM/yyyy (contoh 18/11/2026)
 * - tampilan        : 18 November 2026
 * - file CSV        : ISO yyyy-MM-dd (tidak ambigu)
 */
public final class DateHelper {

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    // STRICT + "uuuu" menolak tanggal mustahil seperti 31/02/2026
    private static final DateTimeFormatter FORMAT_INPUT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMAT_TAMPIL =
            DateTimeFormatter.ofPattern("d MMMM yyyy", INDONESIA);
    private static final DateTimeFormatter FORMAT_SINGKAT =
            DateTimeFormatter.ofPattern("d MMM yyyy", INDONESIA);

    private DateHelper() {
    }

    public static LocalDate parseInput(String input, String namaField) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException(namaField + " wajib diisi.");
        }
        try {
            return LocalDate.parse(input.trim(), FORMAT_INPUT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(namaField + " tidak valid. Gunakan format dd/MM/yyyy, contoh 18/11/2026.");
        }
    }

    public static String formatInput(LocalDate tanggal) {
        return tanggal == null ? "" : tanggal.format(FORMAT_INPUT);
    }

    /** "17 Nov 2026", untuk kolom tabel yang sempit. */
    public static String formatSingkat(LocalDate tanggal) {
        return tanggal.format(FORMAT_SINGKAT);
    }

    public static String formatIndonesia(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(FORMAT_TAMPIL);
    }

    /**
     * Rentang ringkas untuk ruang sempit: "1–30 Nov 2026", "15 Nov – 14 Des 2026",
     * atau "20 Des 2026 – 19 Jan 2027".
     */
    public static String formatRentang(LocalDate awal, LocalDate akhir) {
        String ujung = akhir.format(FORMAT_SINGKAT);
        if (awal.getYear() != akhir.getYear()) {
            return awal.format(FORMAT_SINGKAT) + " \u2013 " + ujung;
        }
        if (awal.getMonth() != akhir.getMonth()) {
            return awal.format(DateTimeFormatter.ofPattern("d MMM", INDONESIA)) + " \u2013 " + ujung;
        }
        return awal.getDayOfMonth() + "\u2013" + ujung;
    }

    /** Untuk file CSV. Melempar DateTimeParseException jika rusak (ditangani repository). */
    public static LocalDate dariIso(String teks) {
        return LocalDate.parse(teks.trim());
    }

    public static String keIso(LocalDate tanggal) {
        return tanggal.toString();
    }
}

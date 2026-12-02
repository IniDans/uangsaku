package service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Cadangan seluruh data dalam satu file .zip, supaya mudah dipindah ke flashdisk atau cloud
 * dan dipulihkan di laptop lain.
 */
public final class Cadangan {

    /** File wajib: tanpa ini zip dianggap bukan cadangan Uang Saku. */
    public static final String FILE_PENANDA = "mahasiswa.csv";
    /** Batas ukuran satu file di dalam zip, mencegah zip rusak/berbahaya menghabiskan memori. */
    static final long MAKS_BYTE_PER_FILE = 20L * 1024 * 1024;

    private Cadangan() {
    }

    /**
     * Menulis file-file yang ada ke zip. File yang belum ada dilewati.
     *
     * @param isi nama entri di zip -> file sumber
     * @return jumlah file yang masuk cadangan
     */
    public static int buat(Path zip, Map<String, Path> isi) throws IOException {
        Path sementara = zip.resolveSibling(zip.getFileName() + ".tmp");
        int jumlah = 0;
        try (OutputStream keluar = Files.newOutputStream(sementara); ZipOutputStream z = new ZipOutputStream(keluar)) {
            for (Map.Entry<String, Path> e : isi.entrySet()) {
                if (!Files.isRegularFile(e.getValue())) {
                    continue;
                }
                z.putNextEntry(new ZipEntry(e.getKey()));
                Files.copy(e.getValue(), z);
                z.closeEntry();
                jumlah++;
            }
        } catch (IOException e) {
            Files.deleteIfExists(sementara);
            throw e;
        }
        Files.move(sementara, zip, StandardCopyOption.REPLACE_EXISTING);
        return jumlah;
    }

    /**
     * Membaca isi cadangan ke memori. Hanya nama yang dikenal yang diambil (entri lain dan folder diabaikan),
     * sehingga zip tidak bisa menulis ke luar folder data.
     *
     * @throws IllegalArgumentException bila file bukan cadangan Uang Saku yang sah
     */
    public static Map<String, byte[]> baca(Path zip, Set<String> namaDikenal) throws IOException {
        Map<String, byte[]> hasil = new LinkedHashMap<>();
        try (InputStream masuk = Files.newInputStream(zip); ZipInputStream z = new ZipInputStream(masuk)) {
            ZipEntry entri;
            while ((entri = z.getNextEntry()) != null) {
                if (!entri.isDirectory() && namaDikenal.contains(entri.getName())) {
                    hasil.put(entri.getName(), bacaTerbatas(z, entri.getName()));
                }
            }
        } catch (ZipException e) {
            throw new IllegalArgumentException("File ini bukan zip yang valid atau sudah rusak.");
        }
        if (!hasil.containsKey(FILE_PENANDA)) {
            throw new IllegalArgumentException("File ini bukan cadangan Uang Saku (tidak berisi "
                    + FILE_PENANDA + ").");
        }
        return hasil;
    }

    private static byte[] bacaTerbatas(InputStream masuk, String nama) throws IOException {
        ByteArrayOutputStream hasil = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        while ((n = masuk.read(buffer)) > 0) {
            if (hasil.size() + n > MAKS_BYTE_PER_FILE) {
                throw new IllegalArgumentException("File " + nama + " di dalam cadangan terlalu besar.");
            }
            hasil.write(buffer, 0, n);
        }
        return hasil.toByteArray();
    }

    /** Menulis lewat file sementara lalu memindahkannya, agar file lama tidak rusak bila gagal di tengah. */
    static void tulisAman(Path target, byte[] isi) throws IOException {
        Files.createDirectories(target.toAbsolutePath().getParent());
        Path sementara = target.resolveSibling(target.getFileName() + ".tmp");
        Files.write(sementara, isi);
        Files.move(sementara, target, StandardCopyOption.REPLACE_EXISTING);
    }
}

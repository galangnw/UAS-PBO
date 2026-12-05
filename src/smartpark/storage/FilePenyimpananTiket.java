package smartpark.storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import smartpark.enums.JenisKendaraan;
import smartpark.enums.StatusTiket;
import smartpark.model.Kendaraan;
import smartpark.model.Mobil;
import smartpark.model.Motor;
import smartpark.model.SlotParkir;
import smartpark.model.TiketParkir;

/**
 * Implementasi penyimpanan tiket berbasis file CSV (pemisah titik koma, UTF-8).
 */
public class FilePenyimpananTiket implements PenyimpananTiket {
    private static final String HEADER =
        "kodeTiket;platNomor;jenis;nomorSlot;waktuMasuk;waktuKeluar;durasiJam;totalBiaya;status";

    private final String filePath;

    /**
     * Membuat penyimpanan file dengan path relatif (misalnya "data/tiket.csv").
     */
    public FilePenyimpananTiket(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("Path file penyimpanan tidak boleh kosong");
        }
        this.filePath = filePath.trim();
    }

    public String getFilePath() {
        return filePath;
    }

    @Override
    public void simpan(TiketParkir t) {
        if (t == null) {
            throw new IllegalArgumentException("Tiket tidak boleh null");
        }
        List<TiketParkir> daftar = semua();
        boolean diperbarui = false;
        for (int i = 0; i < daftar.size(); i++) {
            if (daftar.get(i).getKodeTiket().equalsIgnoreCase(t.getKodeTiket())) {
                daftar.set(i, t);
                diperbarui = true;
                break;
            }
        }
        if (!diperbarui) {
            daftar.add(t);
        }
        tulisSemua(daftar);
    }

    @Override
    public TiketParkir cariByKode(String kode) {
        if (kode == null || kode.isBlank()) {
            return null;
        }
        String target = kode.trim().toUpperCase();
        for (TiketParkir t : semua()) {
            if (t.getKodeTiket().equalsIgnoreCase(target)) {
                return t;
            }
        }
        return null;
    }

    @Override
    public List<TiketParkir> semua() {
        Path path = Paths.get(filePath);
        List<TiketParkir> hasil = new ArrayList<>();
        if (!Files.exists(path)) {
            return hasil;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String baris;
            boolean barisPertama = true;
            while ((baris = reader.readLine()) != null) {
                if (barisPertama) {
                    barisPertama = false;
                    if (baris.startsWith("kodeTiket;")) {
                        continue;
                    }
                }
                if (baris.isBlank()) {
                    continue;
                }
                hasil.add(parseBaris(baris));
            }
            return hasil;
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal membaca file penyimpanan tiket", e);
        }
    }

    private void tulisSemua(List<TiketParkir> daftar) {
        Path path = Paths.get(filePath);
        try {
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }

            Path tempPath = path.resolveSibling(path.getFileName().toString() + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(tempPath, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (TiketParkir t : daftar) {
                    writer.write(formatBaris(t));
                    writer.newLine();
                }
            }

            Files.move(tempPath, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menulis file penyimpanan tiket", e);
        }
    }

    private String formatBaris(TiketParkir t) {
        String waktuKeluarStr = (t.getWaktuKeluar() != null) ? t.getWaktuKeluar().toString() : "";
        return String.join(";",
            t.getKodeTiket(),
            t.getKendaraan().getPlatNomor(),
            t.getKendaraan().getJenis().name(),
            t.getSlot().getNomorSlot(),
            t.getWaktuMasuk().toString(),
            waktuKeluarStr,
            String.valueOf(t.getDurasiJam()),
            String.valueOf(t.getTotalBiaya()),
            t.getStatusTiket().name()
        );
    }

    private TiketParkir parseBaris(String baris) {
        String[] kolom = baris.split(";", -1);
        if (kolom.length < 9) {
            throw new IllegalStateException("Format baris CSV tiket tidak valid: " + baris);
        }
        String kodeTiket = kolom[0].trim();
        String platNomor = kolom[1].trim();
        JenisKendaraan jenis = JenisKendaraan.valueOf(kolom[2].trim());
        String nomorSlot = kolom[3].trim();
        LocalDateTime waktuMasuk = LocalDateTime.parse(kolom[4].trim());
        LocalDateTime waktuKeluar = kolom[5].trim().isEmpty() ? null : LocalDateTime.parse(kolom[5].trim());
        int durasiJam = Integer.parseInt(kolom[6].trim());
        double totalBiaya = Double.parseDouble(kolom[7].trim());
        StatusTiket status = StatusTiket.valueOf(kolom[8].trim());

        Kendaraan kendaraan = (jenis == JenisKendaraan.MOTOR)
            ? new Motor(platNomor)
            : new Mobil(platNomor);
        SlotParkir slot = new SlotParkir(nomorSlot, status == StatusTiket.AKTIF);

        return new TiketParkir(
            kodeTiket, waktuMasuk, waktuKeluar, durasiJam, totalBiaya, status, kendaraan, slot
        );
    }
}

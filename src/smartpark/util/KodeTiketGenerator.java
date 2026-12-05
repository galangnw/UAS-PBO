package smartpark.util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import smartpark.model.TiketParkir;
import smartpark.storage.PenyimpananTiket;

/**
 * Menghasilkan kode tiket unik harian dengan format TKT-yyyyMMdd-NNNN.
 */
public class KodeTiketGenerator {
    private static final DateTimeFormatter FORMAT_TANGGAL = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Membuat kode tiket berikutnya berdasarkan data yang ada di penyimpanan dan memori aktif.
     */
    public String generate(PenyimpananTiket penyimpanan, Collection<TiketParkir> tiketAktif) {
        return generate(penyimpanan, tiketAktif, LocalDate.now());
    }

    /**
     * Membuat kode tiket berikutnya untuk tanggal tertentu.
     */
    public String generate(PenyimpananTiket penyimpanan, Collection<TiketParkir> tiketAktif, LocalDate tanggal) {
        String prefix = "TKT-" + tanggal.format(FORMAT_TANGGAL) + "-";
        int urutanMaks = 0;

        if (penyimpanan != null) {
            for (TiketParkir t : penyimpanan.semua()) {
                urutanMaks = Math.max(urutanMaks, ekstrakUrutan(t.getKodeTiket(), prefix));
            }
        }
        if (tiketAktif != null) {
            for (TiketParkir t : tiketAktif) {
                urutanMaks = Math.max(urutanMaks, ekstrakUrutan(t.getKodeTiket(), prefix));
            }
        }

        return String.format("%s%04d", prefix, urutanMaks + 1);
    }

    private int ekstrakUrutan(String kodeTiket, String prefix) {
        if (kodeTiket != null && kodeTiket.startsWith(prefix)) {
            try {
                return Integer.parseInt(kodeTiket.substring(prefix.length()));
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }
}

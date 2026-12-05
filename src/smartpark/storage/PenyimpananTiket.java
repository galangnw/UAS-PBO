package smartpark.storage;

import java.util.List;
import smartpark.model.TiketParkir;

/**
 * Kontrak penyimpanan data tiket parkir (abstraksi persistensi).
 */
public interface PenyimpananTiket {
    /**
     * Menyimpan atau memperbarui tiket berdasarkan kodeTiket (upsert).
     */
    void simpan(TiketParkir t);

    /**
     * Mencari tiket berdasarkan kode tiket, atau null jika tidak ditemukan.
     */
    TiketParkir cariByKode(String kode);

    /**
     * Mengembalikan seluruh tiket yang tersimpan.
     */
    List<TiketParkir> semua();
}

package smartpark.model;

import smartpark.enums.JenisKendaraan;

/**
 * Kelas abstrak yang merepresentasikan kendaraan yang masuk ke area parkir.
 */
public abstract class Kendaraan {
    private String platNomor;

    /**
     * Membuat instance kendaraan dengan menormalisasi plat nomor (trim, uppercase, rapikan spasi).
     */
    public Kendaraan(String platNomor) {
        if (platNomor == null || platNomor.isBlank()) {
            throw new IllegalArgumentException("Plat nomor tidak boleh kosong");
        }
        this.platNomor = platNomor.trim().replaceAll("\\s+", " ").toUpperCase();
    }

    public String getPlatNomor() {
        return platNomor;
    }

    /**
     * Mengembalikan jenis kendaraan sesuai subclass-nya.
     */
    public abstract JenisKendaraan getJenis();
}

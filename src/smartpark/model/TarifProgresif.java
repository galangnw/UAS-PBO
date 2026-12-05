package smartpark.model;

import smartpark.enums.JenisKendaraan;

/**
 * Merepresentasikan aturan tarif progresif untuk suatu jenis kendaraan.
 */
public class TarifProgresif {
    private String idTarif;
    private JenisKendaraan jenisKendaraan;
    private double tarifJamPertama;
    private double tarifJamBerikutnya;

    /**
     * Membuat konfigurasi tarif progresif dengan validasi nominal tidak negatif.
     */
    public TarifProgresif(String idTarif, JenisKendaraan jenisKendaraan,
                          double tarifJamPertama, double tarifJamBerikutnya) {
        if (idTarif == null || idTarif.isBlank()) {
            throw new IllegalArgumentException("ID tarif tidak boleh kosong");
        }
        if (jenisKendaraan == null) {
            throw new IllegalArgumentException("Jenis kendaraan tarif tidak boleh null");
        }
        this.idTarif = idTarif.trim();
        this.jenisKendaraan = jenisKendaraan;
        setTarifJamPertama(tarifJamPertama);
        setTarifJamBerikutnya(tarifJamBerikutnya);
    }

    /**
     * Menghitung biaya parkir progresif berdasarkan durasi dalam satuan jam.
     */
    public double hitungBiaya(int durasiJam) {
        if (durasiJam < 1) {
            throw new IllegalArgumentException("Durasi parkir minimal 1 jam");
        }
        return tarifJamPertama + (durasiJam - 1) * tarifJamBerikutnya;
    }

    public String getIdTarif() {
        return idTarif;
    }

    public JenisKendaraan getJenisKendaraan() {
        return jenisKendaraan;
    }

    public double getTarifJamPertama() {
        return tarifJamPertama;
    }

    public double getTarifJamBerikutnya() {
        return tarifJamBerikutnya;
    }

    public void setTarifJamPertama(double tarifJamPertama) {
        if (tarifJamPertama < 0) {
            throw new IllegalArgumentException("Nominal tidak boleh negatif");
        }
        this.tarifJamPertama = tarifJamPertama;
    }

    public void setTarifJamBerikutnya(double tarifJamBerikutnya) {
        if (tarifJamBerikutnya < 0) {
            throw new IllegalArgumentException("Nominal tidak boleh negatif");
        }
        this.tarifJamBerikutnya = tarifJamBerikutnya;
    }
}

package smartpark.model;

import java.time.Duration;
import java.time.LocalDateTime;
import smartpark.enums.StatusTiket;

/**
 * Merepresentasikan tiket transaksi parkir untuk satu kendaraan pada satu slot.
 */
public class TiketParkir {
    private String kodeTiket;
    private LocalDateTime waktuMasuk;
    private LocalDateTime waktuKeluar;
    private int durasiJam;
    private double totalBiaya;
    private StatusTiket statusTiket;
    private Kendaraan kendaraan;
    private SlotParkir slot;

    /**
     * Konstruktor untuk membuat tiket parkir baru yang langsung berstatus AKTIF.
     */
    public TiketParkir(String kodeTiket, LocalDateTime waktuMasuk, Kendaraan kendaraan, SlotParkir slot) {
        this(kodeTiket, waktuMasuk, null, 0, 0.0, StatusTiket.AKTIF, kendaraan, slot);
    }

    /**
     * Konstruktor lengkap (overloaded) untuk memulihkan tiket dari penyimpanan file.
     */
    public TiketParkir(String kodeTiket, LocalDateTime waktuMasuk, LocalDateTime waktuKeluar,
                       int durasiJam, double totalBiaya, StatusTiket statusTiket,
                       Kendaraan kendaraan, SlotParkir slot) {
        if (kodeTiket == null || kodeTiket.isBlank()) {
            throw new IllegalArgumentException("Kode tiket tidak boleh kosong");
        }
        if (waktuMasuk == null) {
            throw new IllegalArgumentException("Waktu masuk tidak boleh null");
        }
        if (statusTiket == null) {
            throw new IllegalArgumentException("Status tiket tidak boleh null");
        }
        if (kendaraan == null) {
            throw new IllegalArgumentException("Kendaraan tidak boleh null");
        }
        if (slot == null) {
            throw new IllegalArgumentException("Slot parkir tidak boleh null");
        }
        if (durasiJam < 0 || totalBiaya < 0) {
            throw new IllegalArgumentException("Durasi dan total biaya tidak boleh negatif");
        }
        this.kodeTiket = kodeTiket.trim().toUpperCase();
        this.waktuMasuk = waktuMasuk;
        this.waktuKeluar = waktuKeluar;
        this.durasiJam = durasiJam;
        this.totalBiaya = totalBiaya;
        this.statusTiket = statusTiket;
        this.kendaraan = kendaraan;
        this.slot = slot;
    }

    /**
     * Menghitung durasi parkir dalam jam (dibulatkan ke atas, minimal 1 jam).
     */
    public int hitungDurasi() {
        LocalDateTime akhir = (this.waktuKeluar != null) ? this.waktuKeluar : LocalDateTime.now();
        long menit = Math.max(0, Duration.between(this.waktuMasuk, akhir).toMinutes());
        return Math.max(1, (int) Math.ceil(menit / 60.0));
    }

    /**
     * Menghitung tagihan berdasarkan waktu keluar dan tarif progresif. Status tiket tetap AKTIF.
     */
    public void hitungTagihan(LocalDateTime waktuKeluar, TarifProgresif tarif) {
        if (waktuKeluar == null) {
            throw new IllegalArgumentException("Waktu keluar tidak boleh null");
        }
        if (tarif == null) {
            throw new IllegalArgumentException("Tarif progresif tidak boleh null");
        }
        this.waktuKeluar = waktuKeluar;
        this.durasiJam = hitungDurasi();
        this.totalBiaya = tarif.hitungBiaya(this.durasiJam);
    }

    /**
     * Mengubah status tiket menjadi SELESAI setelah pembayaran dikonfirmasi.
     */
    public void selesaikan() {
        this.statusTiket = StatusTiket.SELESAI;
    }

    public String getKodeTiket() {
        return kodeTiket;
    }

    public LocalDateTime getWaktuMasuk() {
        return waktuMasuk;
    }

    public LocalDateTime getWaktuKeluar() {
        return waktuKeluar;
    }

    public int getDurasiJam() {
        return durasiJam;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public StatusTiket getStatusTiket() {
        return statusTiket;
    }

    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    public SlotParkir getSlot() {
        return slot;
    }
}

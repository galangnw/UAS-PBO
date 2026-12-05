package smartpark.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Pengguna dengan hak akses Administrator Kampus untuk mengelola zona, kapasitas, dan tarif.
 */
public class AdminKampus extends Pengguna {
    private String jabatan;
    private final List<ZonaParkir> daftarZona;

    /**
     * Konstruktor standar tanpa daftar zona bersama.
     */
    public AdminKampus(String idPengguna, String nama, String username, String password, String jabatan) {
        this(idPengguna, nama, username, password, jabatan, new ArrayList<>());
    }

    /**
     * Konstruktor dengan injeksi daftar zona bersama agar perubahan zona terlihat oleh ParkingService.
     */
    public AdminKampus(String idPengguna, String nama, String username, String password,
                       String jabatan, List<ZonaParkir> daftarZona) {
        super(idPengguna, nama, username, password);
        if (jabatan == null || jabatan.isBlank()) {
            throw new IllegalArgumentException("Jabatan tidak boleh kosong");
        }
        if (daftarZona == null) {
            throw new IllegalArgumentException("Daftar zona tidak boleh null");
        }
        this.jabatan = jabatan.trim();
        this.daftarZona = daftarZona;
    }

    @Override
    public String getHakAkses() {
        return "ADMIN";
    }

    @Override
    public List<String> getMenuAkses() {
        return List.of(
            "Monitoring Slot",
            "Pengaturan Master Parkir",
            "Laporan Transaksi & Pendapatan"
        );
    }

    public String getJabatan() {
        return jabatan;
    }

    /**
     * Menambahkan zona parkir baru ke daftar zona yang dikelola sistem.
     */
    public void tambahZona(ZonaParkir z) {
        if (z == null) {
            throw new IllegalArgumentException("Zona parkir tidak boleh null");
        }
        for (ZonaParkir zona : daftarZona) {
            if (zona.getKodeZona().equalsIgnoreCase(z.getKodeZona())) {
                throw new IllegalArgumentException("Kode zona sudah terdaftar: " + z.getKodeZona());
            }
        }
        daftarZona.add(z);
    }

    /**
     * Mengubah kapasitas maksimal suatu zona parkir beserta daftar slotnya.
     */
    public void ubahKapasitas(ZonaParkir z, int kapasitas) {
        if (z == null) {
            throw new IllegalArgumentException("Zona parkir tidak boleh null");
        }
        z.ubahKapasitas(kapasitas);
    }

    /**
     * Mengubah tarif progresif untuk suatu jenis kendaraan.
     */
    public void ubahTarif(TarifProgresif t, double tarifJamPertama, double tarifJamBerikutnya) {
        if (t == null) {
            throw new IllegalArgumentException("Objek tarif tidak boleh null");
        }
        if (tarifJamPertama < 0 || tarifJamBerikutnya < 0) {
            throw new IllegalArgumentException("Nominal tidak boleh negatif");
        }
        t.setTarifJamPertama(tarifJamPertama);
        t.setTarifJamBerikutnya(tarifJamBerikutnya);
    }
}

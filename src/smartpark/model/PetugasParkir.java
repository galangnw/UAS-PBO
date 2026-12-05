package smartpark.model;

import java.util.List;

/**
 * Pengguna dengan hak akses Petugas Parkir untuk mencatat kendaraan masuk dan keluar.
 */
public class PetugasParkir extends Pengguna {
    private String shiftKerja;

    /**
     * Membuat instance PetugasParkir dengan validasi shift kerja.
     */
    public PetugasParkir(String idPengguna, String nama, String username, String password, String shiftKerja) {
        super(idPengguna, nama, username, password);
        if (shiftKerja == null || shiftKerja.isBlank()) {
            throw new IllegalArgumentException("Shift kerja tidak boleh kosong");
        }
        this.shiftKerja = shiftKerja.trim();
    }

    @Override
    public String getHakAkses() {
        return "PETUGAS";
    }

    @Override
    public List<String> getMenuAkses() {
        return List.of(
            "Monitoring Slot",
            "Kendaraan Masuk",
            "Kendaraan Keluar",
            "Laporan Transaksi & Pendapatan"
        );
    }

    public String getShiftKerja() {
        return shiftKerja;
    }
}

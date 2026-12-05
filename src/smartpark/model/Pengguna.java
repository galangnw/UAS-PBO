package smartpark.model;

import java.util.List;

/**
 * Kelas abstrak yang merepresentasikan pengguna sistem SmartPark UNSIL.
 */
public abstract class Pengguna {
    private String idPengguna;
    private String nama;
    private String username;
    private String password;

    /**
     * Membuat instance pengguna dengan validasi input dasar.
     */
    public Pengguna(String idPengguna, String nama, String username, String password) {
        if (idPengguna == null || idPengguna.isBlank()) {
            throw new IllegalArgumentException("ID pengguna tidak boleh kosong");
        }
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username tidak boleh kosong");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password tidak boleh kosong");
        }
        this.idPengguna = idPengguna.trim();
        this.nama = nama.trim();
        this.username = username.trim();
        this.password = password;
    }

    /**
     * Memverifikasi kecocokan username dan password pengguna.
     */
    public boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        return this.username.equals(username.trim()) && this.password.equals(password);
    }

    /**
     * Mengembalikan hak akses pengguna ("ADMIN" atau "PETUGAS").
     */
    public abstract String getHakAkses();

    /**
     * Mengembalikan daftar nama menu yang dapat diakses oleh peran pengguna ini.
     */
    public abstract List<String> getMenuAkses();

    public String getIdPengguna() {
        return idPengguna;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }
}

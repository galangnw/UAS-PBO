package smartpark.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Mengelola konfigurasi koneksi MySQL JDBC dan inisialisasi skema database SmartPark UNSIL.
 */
public class KoneksiDatabase {
    public static final String DEFAULT_HOST = "localhost";
    public static final int DEFAULT_PORT = 3306;
    public static final String DEFAULT_DATABASE = "smartpark_unsil";
    public static final String DEFAULT_USERNAME = "root";
    public static final String DEFAULT_PASSWORD = "";

    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;

    /**
     * Membuat konfigurasi koneksi memakai nilai default XAMPP atau properti sistem (-Dsmartpark.db.*).
     */
    public KoneksiDatabase() {
        this(
            System.getProperty("smartpark.db.host", DEFAULT_HOST),
            Integer.parseInt(System.getProperty("smartpark.db.port", String.valueOf(DEFAULT_PORT))),
            System.getProperty("smartpark.db.name", DEFAULT_DATABASE),
            System.getProperty("smartpark.db.user", DEFAULT_USERNAME),
            System.getProperty("smartpark.db.password", DEFAULT_PASSWORD)
        );
    }

    /**
     * Membuat konfigurasi koneksi database dengan parameter kustom.
     */
    public KoneksiDatabase(String host, int port, String database, String username, String password) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Host database tidak boleh kosong");
        }
        if (port <= 0) {
            throw new IllegalArgumentException("Port database harus lebih besar dari 0");
        }
        if (database == null || database.isBlank()) {
            throw new IllegalArgumentException("Nama database tidak boleh kosong");
        }
        if (username == null) {
            throw new IllegalArgumentException("Username database tidak boleh null");
        }
        this.host = host.trim();
        this.port = port;
        this.database = database.trim();
        this.username = username;
        this.password = (password == null) ? "" : password;
    }

    /**
     * Membuka koneksi JDBC ke database target.
     */
    public Connection bukaKoneksi() throws SQLException {
        String url = String.format(
            "jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta",
            host, port, database
        );
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Membuka koneksi JDBC ke server MySQL tanpa memilih database (untuk inisialisasi awal).
     */
    public Connection bukaKoneksiServer() throws SQLException {
        String url = String.format(
            "jdbc:mysql://%s:%d/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta",
            host, port
        );
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Memastikan database dan seluruh tabel SmartPark UNSIL sudah tersedia.
     */
    public void inisialisasiSkema() {
        try (Connection connServer = bukaKoneksiServer();
             Statement stmtServer = connServer.createStatement()) {
            stmtServer.executeUpdate(
                "CREATE DATABASE IF NOT EXISTS `" + database + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
            );
        } catch (SQLException e) {
            throw bungkusException("Gagal membuat database " + database, e);
        }

        try (Connection conn = bukaKoneksi();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS pengguna ("
                + "id_pengguna VARCHAR(20) PRIMARY KEY,"
                + "nama VARCHAR(100) NOT NULL,"
                + "username VARCHAR(50) NOT NULL UNIQUE,"
                + "password VARCHAR(100) NOT NULL,"
                + "hak_akses ENUM('ADMIN', 'PETUGAS') NOT NULL,"
                + "jabatan VARCHAR(100) NULL,"
                + "shift_kerja VARCHAR(50) NULL)"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS zona_parkir ("
                + "kode_zona VARCHAR(10) PRIMARY KEY,"
                + "nama_zona VARCHAR(100) NOT NULL,"
                + "jenis_kendaraan ENUM('MOTOR', 'MOBIL') NOT NULL,"
                + "kapasitas_maksimal INT NOT NULL)"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS slot_parkir ("
                + "nomor_slot VARCHAR(20) PRIMARY KEY,"
                + "kode_zona VARCHAR(10) NOT NULL,"
                + "status_terisi BOOLEAN NOT NULL DEFAULT FALSE,"
                + "urutan INT NOT NULL,"
                + "CONSTRAINT fk_slot_zona FOREIGN KEY (kode_zona) "
                + "REFERENCES zona_parkir(kode_zona) ON DELETE CASCADE ON UPDATE CASCADE)"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS tarif_progresif ("
                + "id_tarif VARCHAR(30) PRIMARY KEY,"
                + "jenis_kendaraan ENUM('MOTOR', 'MOBIL') NOT NULL UNIQUE,"
                + "tarif_jam_pertama DOUBLE NOT NULL,"
                + "tarif_jam_berikutnya DOUBLE NOT NULL)"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS tiket_parkir ("
                + "kode_tiket VARCHAR(30) PRIMARY KEY,"
                + "plat_nomor VARCHAR(20) NOT NULL,"
                + "jenis_kendaraan ENUM('MOTOR', 'MOBIL') NOT NULL,"
                + "nomor_slot VARCHAR(20) NOT NULL,"
                + "waktu_masuk DATETIME NOT NULL,"
                + "waktu_keluar DATETIME NULL,"
                + "durasi_jam INT NOT NULL DEFAULT 0,"
                + "total_biaya DOUBLE NOT NULL DEFAULT 0,"
                + "status_tiket ENUM('AKTIF', 'SELESAI') NOT NULL,"
                + "INDEX idx_tiket_status (status_tiket),"
                + "INDEX idx_tiket_waktu_keluar (waktu_keluar))"
            );
        } catch (SQLException e) {
            throw bungkusException("Gagal menginisialisasi tabel database", e);
        }
    }

    public static UncheckedIOException bungkusException(String pesan, SQLException e) {
        return new UncheckedIOException(new IOException(pesan + ": " + e.getMessage(), e));
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getDatabase() {
        return database;
    }
}

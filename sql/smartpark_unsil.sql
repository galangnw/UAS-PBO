-- Skema Database MySQL untuk SmartPark UNSIL
-- Default koneksi XAMPP: localhost:3306, user: root, password: (kosong)

CREATE DATABASE IF NOT EXISTS smartpark_unsil
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE smartpark_unsil;

CREATE TABLE IF NOT EXISTS pengguna (
    id_pengguna VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    hak_akses ENUM('ADMIN', 'PETUGAS') NOT NULL,
    jabatan VARCHAR(100) NULL,
    shift_kerja VARCHAR(50) NULL
);

CREATE TABLE IF NOT EXISTS zona_parkir (
    kode_zona VARCHAR(10) PRIMARY KEY,
    nama_zona VARCHAR(100) NOT NULL,
    jenis_kendaraan ENUM('MOTOR', 'MOBIL') NOT NULL,
    kapasitas_maksimal INT NOT NULL
);

CREATE TABLE IF NOT EXISTS slot_parkir (
    nomor_slot VARCHAR(20) PRIMARY KEY,
    kode_zona VARCHAR(10) NOT NULL,
    status_terisi BOOLEAN NOT NULL DEFAULT FALSE,
    urutan INT NOT NULL,
    CONSTRAINT fk_slot_zona FOREIGN KEY (kode_zona)
        REFERENCES zona_parkir(kode_zona)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);

CREATE TABLE IF NOT EXISTS tarif_progresif (
    id_tarif VARCHAR(30) PRIMARY KEY,
    jenis_kendaraan ENUM('MOTOR', 'MOBIL') NOT NULL UNIQUE,
    tarif_jam_pertama DOUBLE NOT NULL,
    tarif_jam_berikutnya DOUBLE NOT NULL
);

CREATE TABLE IF NOT EXISTS tiket_parkir (
    kode_tiket VARCHAR(30) PRIMARY KEY,
    plat_nomor VARCHAR(20) NOT NULL,
    jenis_kendaraan ENUM('MOTOR', 'MOBIL') NOT NULL,
    nomor_slot VARCHAR(20) NOT NULL,
    waktu_masuk DATETIME NOT NULL,
    waktu_keluar DATETIME NULL,
    durasi_jam INT NOT NULL DEFAULT 0,
    total_biaya DOUBLE NOT NULL DEFAULT 0,
    status_tiket ENUM('AKTIF', 'SELESAI') NOT NULL,
    INDEX idx_tiket_status (status_tiket),
    INDEX idx_tiket_waktu_keluar (waktu_keluar)
);

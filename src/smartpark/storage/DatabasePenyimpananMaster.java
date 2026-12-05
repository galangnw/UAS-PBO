package smartpark.storage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import smartpark.enums.JenisKendaraan;
import smartpark.model.AdminKampus;
import smartpark.model.Pengguna;
import smartpark.model.PetugasParkir;
import smartpark.model.SlotParkir;
import smartpark.model.TarifProgresif;
import smartpark.model.ZonaParkir;

/**
 * Mengelola penyimpanan dan pembacaan data master (pengguna, zona, slot, dan tarif) pada database MySQL.
 */
public class DatabasePenyimpananMaster {
    private final KoneksiDatabase koneksi;

    public DatabasePenyimpananMaster(KoneksiDatabase koneksi) {
        if (koneksi == null) {
            throw new IllegalArgumentException("Koneksi database tidak boleh null");
        }
        this.koneksi = koneksi;
    }

    /**
     * Mengisi data awal ke database apabila tabel master masih kosong.
     */
    public void pastikanDataAwal(List<ZonaParkir> zonaSeed,
                                 List<TarifProgresif> tarifSeed,
                                 List<PenggunaSeed> penggunaSeed) {
        try (Connection conn = koneksi.bukaKoneksi()) {
            boolean autoCommitSebelumnya = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (tabelKosong(conn, "zona_parkir")) {
                    for (ZonaParkir zona : zonaSeed) {
                        simpanZonaDanSlotInternal(conn, zona);
                    }
                }
                if (tabelKosong(conn, "tarif_progresif")) {
                    for (TarifProgresif tarif : tarifSeed) {
                        simpanTarifInternal(conn, tarif);
                    }
                }
                if (tabelKosong(conn, "pengguna")) {
                    String sqlUser =
                        "INSERT INTO pengguna (id_pengguna, nama, username, password, hak_akses, jabatan, shift_kerja) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(sqlUser)) {
                        for (PenggunaSeed u : penggunaSeed) {
                            ps.setString(1, u.idPengguna);
                            ps.setString(2, u.nama);
                            ps.setString(3, u.username);
                            ps.setString(4, u.password);
                            ps.setString(5, u.hakAkses);
                            if (u.jabatan != null) {
                                ps.setString(6, u.jabatan);
                            } else {
                                ps.setNull(6, Types.VARCHAR);
                            }
                            if (u.shiftKerja != null) {
                                ps.setString(7, u.shiftKerja);
                            } else {
                                ps.setNull(7, Types.VARCHAR);
                            }
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitSebelumnya);
            }
        } catch (SQLException e) {
            throw KoneksiDatabase.bungkusException("Gagal melakukan seeding data awal ke database", e);
        }
    }

    /**
     * Memuat seluruh zona parkir beserta daftar slot masing-masing dari database.
     */
    public List<ZonaParkir> muatSemuaZona() {
        List<ZonaParkir> daftarZona = new ArrayList<>();
        String sqlZona = "SELECT kode_zona, nama_zona, jenis_kendaraan, kapasitas_maksimal FROM zona_parkir ORDER BY kode_zona ASC";
        String sqlSlot = "SELECT nomor_slot, status_terisi FROM slot_parkir WHERE kode_zona = ? ORDER BY urutan ASC, nomor_slot ASC";

        try (Connection conn = koneksi.bukaKoneksi();
             PreparedStatement psZona = conn.prepareStatement(sqlZona);
             PreparedStatement psSlot = conn.prepareStatement(sqlSlot);
             ResultSet rsZona = psZona.executeQuery()) {
            while (rsZona.next()) {
                String kodeZona = rsZona.getString("kode_zona");
                String namaZona = rsZona.getString("nama_zona");
                JenisKendaraan jenis = JenisKendaraan.valueOf(rsZona.getString("jenis_kendaraan"));
                int kapasitas = rsZona.getInt("kapasitas_maksimal");

                ZonaParkir zona = new ZonaParkir(kodeZona, namaZona, jenis, kapasitas);
                psSlot.setString(1, kodeZona);
                try (ResultSet rsSlot = psSlot.executeQuery()) {
                    while (rsSlot.next()) {
                        zona.tambahSlot(new SlotParkir(
                            rsSlot.getString("nomor_slot"),
                            rsSlot.getBoolean("status_terisi")
                        ));
                    }
                }
                daftarZona.add(zona);
            }
            return daftarZona;
        } catch (SQLException e) {
            throw KoneksiDatabase.bungkusException("Gagal memuat data zona parkir dari database", e);
        }
    }

    /**
     * Memuat seluruh konfigurasi tarif progresif dari database.
     */
    public List<TarifProgresif> muatSemuaTarif() {
        List<TarifProgresif> daftarTarif = new ArrayList<>();
        String sql = "SELECT id_tarif, jenis_kendaraan, tarif_jam_pertama, tarif_jam_berikutnya "
            + "FROM tarif_progresif ORDER BY id_tarif ASC";
        try (Connection conn = koneksi.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftarTarif.add(new TarifProgresif(
                    rs.getString("id_tarif"),
                    JenisKendaraan.valueOf(rs.getString("jenis_kendaraan")),
                    rs.getDouble("tarif_jam_pertama"),
                    rs.getDouble("tarif_jam_berikutnya")
                ));
            }
            return daftarTarif;
        } catch (SQLException e) {
            throw KoneksiDatabase.bungkusException("Gagal memuat data tarif dari database", e);
        }
    }

    /**
     * Memuat seluruh pengguna sistem secara polimorfik dari database.
     */
    public List<Pengguna> muatSemuaPengguna(List<ZonaParkir> daftarZona) {
        List<Pengguna> daftarPengguna = new ArrayList<>();
        String sql = "SELECT id_pengguna, nama, username, password, hak_akses, jabatan, shift_kerja "
            + "FROM pengguna ORDER BY id_pengguna ASC";
        try (Connection conn = koneksi.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id_pengguna");
                String nama = rs.getString("nama");
                String username = rs.getString("username");
                String password = rs.getString("password");
                String hakAkses = rs.getString("hak_akses");
                if ("ADMIN".equalsIgnoreCase(hakAkses)) {
                    String jabatan = rs.getString("jabatan");
                    daftarPengguna.add(new AdminKampus(
                        id, nama, username, password,
                        (jabatan == null || jabatan.isBlank()) ? "Admin Kampus" : jabatan,
                        daftarZona
                    ));
                } else {
                    String shift = rs.getString("shift_kerja");
                    daftarPengguna.add(new PetugasParkir(
                        id, nama, username, password,
                        (shift == null || shift.isBlank()) ? "Pagi" : shift
                    ));
                }
            }
            return daftarPengguna;
        } catch (SQLException e) {
            throw KoneksiDatabase.bungkusException("Gagal memuat data pengguna dari database", e);
        }
    }

    /**
     * Menyimpan perubahan zona parkir dan menyinkronkan daftar slotnya ke database.
     */
    public void simpanZonaDanSlot(ZonaParkir zona) {
        if (zona == null) {
            throw new IllegalArgumentException("Zona tidak boleh null");
        }
        try (Connection conn = koneksi.bukaKoneksi()) {
            boolean autoCommitSebelumnya = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                simpanZonaDanSlotInternal(conn, zona);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitSebelumnya);
            }
        } catch (SQLException e) {
            throw KoneksiDatabase.bungkusException("Gagal menyimpan perubahan zona ke database", e);
        }
    }

    /**
     * Menyimpan perubahan tarif progresif ke database.
     */
    public void simpanTarif(TarifProgresif tarif) {
        if (tarif == null) {
            throw new IllegalArgumentException("Tarif tidak boleh null");
        }
        try (Connection conn = koneksi.bukaKoneksi()) {
            simpanTarifInternal(conn, tarif);
        } catch (SQLException e) {
            throw KoneksiDatabase.bungkusException("Gagal menyimpan perubahan tarif ke database", e);
        }
    }

    private void simpanZonaDanSlotInternal(Connection conn, ZonaParkir zona) throws SQLException {
        String sqlZona =
            "INSERT INTO zona_parkir (kode_zona, nama_zona, jenis_kendaraan, kapasitas_maksimal) "
            + "VALUES (?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE "
            + "nama_zona = VALUES(nama_zona), "
            + "jenis_kendaraan = VALUES(jenis_kendaraan), "
            + "kapasitas_maksimal = VALUES(kapasitas_maksimal)";
        try (PreparedStatement ps = conn.prepareStatement(sqlZona)) {
            ps.setString(1, zona.getKodeZona());
            ps.setString(2, zona.getNamaZona());
            ps.setString(3, zona.getJenisKendaraan().name());
            ps.setInt(4, zona.getKapasitasMaksimal());
            ps.executeUpdate();
        }

        try (PreparedStatement psHapus = conn.prepareStatement("DELETE FROM slot_parkir WHERE kode_zona = ?")) {
            psHapus.setString(1, zona.getKodeZona());
            psHapus.executeUpdate();
        }

        String sqlSlot =
            "INSERT INTO slot_parkir (nomor_slot, kode_zona, status_terisi, urutan) VALUES (?, ?, ?, ?)";
        try (PreparedStatement psSlot = conn.prepareStatement(sqlSlot)) {
            List<SlotParkir> slots = zona.getDaftarSlot();
            for (int i = 0; i < slots.size(); i++) {
                SlotParkir slot = slots.get(i);
                psSlot.setString(1, slot.getNomorSlot());
                psSlot.setString(2, zona.getKodeZona());
                psSlot.setBoolean(3, !slot.isKosong());
                psSlot.setInt(4, i + 1);
                psSlot.addBatch();
            }
            psSlot.executeBatch();
        }
    }

    private void simpanTarifInternal(Connection conn, TarifProgresif tarif) throws SQLException {
        String sql =
            "INSERT INTO tarif_progresif (id_tarif, jenis_kendaraan, tarif_jam_pertama, tarif_jam_berikutnya) "
            + "VALUES (?, ?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE "
            + "tarif_jam_pertama = VALUES(tarif_jam_pertama), "
            + "tarif_jam_berikutnya = VALUES(tarif_jam_berikutnya)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tarif.getIdTarif());
            ps.setString(2, tarif.getJenisKendaraan().name());
            ps.setDouble(3, tarif.getTarifJamPertama());
            ps.setDouble(4, tarif.getTarifJamBerikutnya());
            ps.executeUpdate();
        }
    }

    private boolean tabelKosong(Connection conn, String namaTabel) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + namaTabel)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    /**
     * Data DTO sederhana untuk melakukan seeding pengguna awal tanpa membuka getter password di model.
     */
    public static final class PenggunaSeed {
        private final String idPengguna;
        private final String nama;
        private final String username;
        private final String password;
        private final String hakAkses;
        private final String jabatan;
        private final String shiftKerja;

        public PenggunaSeed(String idPengguna, String nama, String username, String password,
                            String hakAkses, String jabatan, String shiftKerja) {
            this.idPengguna = idPengguna;
            this.nama = nama;
            this.username = username;
            this.password = password;
            this.hakAkses = hakAkses;
            this.jabatan = jabatan;
            this.shiftKerja = shiftKerja;
        }
    }
}

package smartpark.storage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import smartpark.enums.JenisKendaraan;
import smartpark.enums.StatusTiket;
import smartpark.model.Kendaraan;
import smartpark.model.Mobil;
import smartpark.model.Motor;
import smartpark.model.SlotParkir;
import smartpark.model.TiketParkir;

/**
 * Implementasi ketiga PenyimpananTiket menggunakan database MySQL via JDBC.
 */
public class DatabasePenyimpananTiket implements PenyimpananTiket {
    private static final String SQL_UPSERT_TIKET =
        "INSERT INTO tiket_parkir (kode_tiket, plat_nomor, jenis_kendaraan, nomor_slot, "
        + "waktu_masuk, waktu_keluar, durasi_jam, total_biaya, status_tiket) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) "
        + "ON DUPLICATE KEY UPDATE "
        + "plat_nomor = VALUES(plat_nomor), "
        + "jenis_kendaraan = VALUES(jenis_kendaraan), "
        + "nomor_slot = VALUES(nomor_slot), "
        + "waktu_masuk = VALUES(waktu_masuk), "
        + "waktu_keluar = VALUES(waktu_keluar), "
        + "durasi_jam = VALUES(durasi_jam), "
        + "total_biaya = VALUES(total_biaya), "
        + "status_tiket = VALUES(status_tiket)";

    private static final String SQL_UPDATE_SLOT =
        "UPDATE slot_parkir SET status_terisi = ? WHERE nomor_slot = ?";

    private static final String SQL_CARI_KODE =
        "SELECT kode_tiket, plat_nomor, jenis_kendaraan, nomor_slot, waktu_masuk, "
        + "waktu_keluar, durasi_jam, total_biaya, status_tiket "
        + "FROM tiket_parkir WHERE kode_tiket = ?";

    private static final String SQL_SEMUA =
        "SELECT kode_tiket, plat_nomor, jenis_kendaraan, nomor_slot, waktu_masuk, "
        + "waktu_keluar, durasi_jam, total_biaya, status_tiket "
        + "FROM tiket_parkir ORDER BY waktu_masuk ASC";

    private final KoneksiDatabase koneksi;

    public DatabasePenyimpananTiket(KoneksiDatabase koneksi) {
        if (koneksi == null) {
            throw new IllegalArgumentException("Koneksi database tidak boleh null");
        }
        this.koneksi = koneksi;
    }

    @Override
    public void simpan(TiketParkir t) {
        if (t == null) {
            throw new IllegalArgumentException("Tiket tidak boleh null");
        }
        try (Connection conn = koneksi.bukaKoneksi()) {
            boolean autoCommitSebelumnya = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement psTiket = conn.prepareStatement(SQL_UPSERT_TIKET);
                 PreparedStatement psSlot = conn.prepareStatement(SQL_UPDATE_SLOT)) {

                psTiket.setString(1, t.getKodeTiket());
                psTiket.setString(2, t.getKendaraan().getPlatNomor());
                psTiket.setString(3, t.getKendaraan().getJenis().name());
                psTiket.setString(4, t.getSlot().getNomorSlot());
                psTiket.setTimestamp(5, Timestamp.valueOf(t.getWaktuMasuk()));
                if (t.getWaktuKeluar() != null) {
                    psTiket.setTimestamp(6, Timestamp.valueOf(t.getWaktuKeluar()));
                } else {
                    psTiket.setNull(6, Types.TIMESTAMP);
                }
                psTiket.setInt(7, t.getDurasiJam());
                psTiket.setDouble(8, t.getTotalBiaya());
                psTiket.setString(9, t.getStatusTiket().name());
                psTiket.executeUpdate();

                psSlot.setBoolean(1, t.getStatusTiket() == StatusTiket.AKTIF);
                psSlot.setString(2, t.getSlot().getNomorSlot());
                psSlot.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(autoCommitSebelumnya);
            }
        } catch (SQLException e) {
            throw KoneksiDatabase.bungkusException("Gagal menyimpan tiket ke database", e);
        }
    }

    @Override
    public TiketParkir cariByKode(String kode) {
        if (kode == null || kode.isBlank()) {
            return null;
        }
        try (Connection conn = koneksi.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(SQL_CARI_KODE)) {
            ps.setString(1, kode.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return petakanTiket(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw KoneksiDatabase.bungkusException("Gagal mencari tiket di database", e);
        }
    }

    @Override
    public List<TiketParkir> semua() {
        List<TiketParkir> hasil = new ArrayList<>();
        try (Connection conn = koneksi.bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(SQL_SEMUA);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakanTiket(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw KoneksiDatabase.bungkusException("Gagal membaca daftar tiket dari database", e);
        }
    }

    private TiketParkir petakanTiket(ResultSet rs) throws SQLException {
        String kodeTiket = rs.getString("kode_tiket");
        String platNomor = rs.getString("plat_nomor");
        JenisKendaraan jenis = JenisKendaraan.valueOf(rs.getString("jenis_kendaraan"));
        String nomorSlot = rs.getString("nomor_slot");
        LocalDateTime waktuMasuk = rs.getTimestamp("waktu_masuk").toLocalDateTime();
        Timestamp tsKeluar = rs.getTimestamp("waktu_keluar");
        LocalDateTime waktuKeluar = (tsKeluar != null) ? tsKeluar.toLocalDateTime() : null;
        int durasiJam = rs.getInt("durasi_jam");
        double totalBiaya = rs.getDouble("total_biaya");
        StatusTiket status = StatusTiket.valueOf(rs.getString("status_tiket"));

        Kendaraan kendaraan = (jenis == JenisKendaraan.MOTOR)
            ? new Motor(platNomor)
            : new Mobil(platNomor);
        SlotParkir slot = new SlotParkir(nomorSlot, status == StatusTiket.AKTIF);

        return new TiketParkir(
            kodeTiket, waktuMasuk, waktuKeluar, durasiJam, totalBiaya, status, kendaraan, slot
        );
    }
}

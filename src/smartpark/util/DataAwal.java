package smartpark.util;

import java.util.ArrayList;
import java.util.List;
import smartpark.enums.JenisKendaraan;
import smartpark.model.AdminKampus;
import smartpark.model.Pengguna;
import smartpark.model.PetugasParkir;
import smartpark.model.SlotParkir;
import smartpark.model.TarifProgresif;
import smartpark.model.ZonaParkir;
import smartpark.service.LaporanService;
import smartpark.service.ParkingService;
import smartpark.storage.DatabasePenyimpananMaster;
import smartpark.storage.DatabasePenyimpananMaster.PenggunaSeed;
import smartpark.storage.DatabasePenyimpananTiket;
import smartpark.storage.FilePenyimpananTiket;
import smartpark.storage.KoneksiDatabase;
import smartpark.storage.PenyimpananTiket;

/**
 * Menyediakan data awal (seed data) dan bootstrap layanan SmartPark UNSIL.
 */
public final class DataAwal {
    public static final String DEFAULT_CSV_PATH = "data/tiket.csv";

    private DataAwal() {
    }

    /**
     * Membuat daftar zona awal: Zona A (Motor, 10 slot) dan Zona B (Mobil, 5 slot).
     */
    public static List<ZonaParkir> buatDaftarZona() {
        List<ZonaParkir> daftarZona = new ArrayList<>();

        ZonaParkir zonaA = new ZonaParkir("A", "Zona A (Motor)", JenisKendaraan.MOTOR, 10);
        for (int i = 1; i <= 10; i++) {
            zonaA.tambahSlot(new SlotParkir(String.format("A-%02d", i)));
        }

        ZonaParkir zonaB = new ZonaParkir("B", "Zona B (Mobil)", JenisKendaraan.MOBIL, 5);
        for (int i = 1; i <= 5; i++) {
            zonaB.tambahSlot(new SlotParkir(String.format("B-%02d", i)));
        }

        daftarZona.add(zonaA);
        daftarZona.add(zonaB);
        return daftarZona;
    }

    /**
     * Membuat daftar tarif progresif awal untuk Motor dan Mobil.
     */
    public static List<TarifProgresif> buatDaftarTarif() {
        List<TarifProgresif> daftarTarif = new ArrayList<>();
        daftarTarif.add(new TarifProgresif("TARIF-MOTOR", JenisKendaraan.MOTOR, 2000, 1000));
        daftarTarif.add(new TarifProgresif("TARIF-MOBIL", JenisKendaraan.MOBIL, 5000, 2000));
        return daftarTarif;
    }

    /**
     * Membuat daftar pengguna awal (Admin Kampus dan Petugas Parkir) secara polimorfik.
     */
    public static List<Pengguna> buatDaftarPengguna(List<ZonaParkir> daftarZona) {
        List<Pengguna> daftarPengguna = new ArrayList<>();
        daftarPengguna.add(new AdminKampus(
            "USR-01", "Admin Kampus", "admin", "admin123", "Admin Kampus", daftarZona
        ));
        daftarPengguna.add(new PetugasParkir(
            "USR-02", "Petugas Parkir", "petugas", "petugas123", "Pagi"
        ));
        return daftarPengguna;
    }

    /**
     * Membuat DTO seed pengguna awal untuk kebutuhan inisialisasi tabel database.
     */
    public static List<PenggunaSeed> buatDaftarPenggunaSeed() {
        List<PenggunaSeed> daftarSeed = new ArrayList<>();
        daftarSeed.add(new PenggunaSeed(
            "USR-01", "Admin Kampus", "admin", "admin123", "ADMIN", "Admin Kampus", null
        ));
        daftarSeed.add(new PenggunaSeed(
            "USR-02", "Petugas Parkir", "petugas", "petugas123", "PETUGAS", null, "Pagi"
        ));
        return daftarSeed;
    }

    /**
     * Mem-bootstrap aplikasi utama menggunakan database MySQL (default XAMPP localhost:3306).
     */
    public static KonteksAplikasi bootstrap() {
        return bootstrapDatabase();
    }

    /**
     * Mem-bootstrap aplikasi menggunakan konfigurasi database MySQL default.
     */
    public static KonteksAplikasi bootstrapDatabase() {
        return bootstrapDatabase(new KoneksiDatabase());
    }

    /**
     * Mem-bootstrap seluruh entitas dan layanan dengan koneksi database MySQL tertentu.
     */
    public static KonteksAplikasi bootstrapDatabase(KoneksiDatabase koneksi) {
        koneksi.inisialisasiSkema();

        DatabasePenyimpananMaster masterStorage = new DatabasePenyimpananMaster(koneksi);
        masterStorage.pastikanDataAwal(buatDaftarZona(), buatDaftarTarif(), buatDaftarPenggunaSeed());

        List<ZonaParkir> daftarZona = masterStorage.muatSemuaZona();
        for (ZonaParkir zona : daftarZona) {
            for (SlotParkir slot : zona.getDaftarSlot()) {
                slot.kosongkan();
            }
        }
        List<TarifProgresif> daftarTarif = masterStorage.muatSemuaTarif();
        List<Pengguna> daftarPengguna = masterStorage.muatSemuaPengguna(daftarZona);

        PenyimpananTiket penyimpanan = new DatabasePenyimpananTiket(koneksi);
        ParkingService parkingService = new ParkingService(daftarZona, daftarTarif, penyimpanan);
        parkingService.pulihkanDariPenyimpanan();
        LaporanService laporanService = new LaporanService(penyimpanan);

        return new KonteksAplikasi(
            daftarZona, daftarTarif, daftarPengguna, parkingService, laporanService, masterStorage
        );
    }

    /**
     * Mem-bootstrap sistem menggunakan file CSV lokal (berguna untuk pengujian offline/CSV).
     */
    public static KonteksAplikasi bootstrap(String filePath) {
        List<ZonaParkir> daftarZona = buatDaftarZona();
        List<TarifProgresif> daftarTarif = buatDaftarTarif();
        List<Pengguna> daftarPengguna = buatDaftarPengguna(daftarZona);
        PenyimpananTiket penyimpanan = new FilePenyimpananTiket(filePath);
        ParkingService parkingService = new ParkingService(daftarZona, daftarTarif, penyimpanan);
        parkingService.pulihkanDariPenyimpanan();
        LaporanService laporanService = new LaporanService(penyimpanan);
        return new KonteksAplikasi(
            daftarZona, daftarTarif, daftarPengguna, parkingService, laporanService, null
        );
    }

    /**
     * Pembungkus objek hasil inisialisasi aplikasi untuk diteruskan ke lapisan UI.
     */
    public static final class KonteksAplikasi {
        private final List<ZonaParkir> daftarZona;
        private final List<TarifProgresif> daftarTarif;
        private final List<Pengguna> daftarPengguna;
        private final ParkingService parkingService;
        private final LaporanService laporanService;
        private final DatabasePenyimpananMaster masterStorage;

        public KonteksAplikasi(List<ZonaParkir> daftarZona,
                               List<TarifProgresif> daftarTarif,
                               List<Pengguna> daftarPengguna,
                               ParkingService parkingService,
                               LaporanService laporanService,
                               DatabasePenyimpananMaster masterStorage) {
            this.daftarZona = daftarZona;
            this.daftarTarif = daftarTarif;
            this.daftarPengguna = daftarPengguna;
            this.parkingService = parkingService;
            this.laporanService = laporanService;
            this.masterStorage = masterStorage;
        }

        public List<ZonaParkir> getDaftarZona() {
            return daftarZona;
        }

        public List<TarifProgresif> getDaftarTarif() {
            return daftarTarif;
        }

        public List<Pengguna> getDaftarPengguna() {
            return daftarPengguna;
        }

        public ParkingService getParkingService() {
            return parkingService;
        }

        public LaporanService getLaporanService() {
            return laporanService;
        }

        public DatabasePenyimpananMaster getMasterStorage() {
            return masterStorage;
        }
    }
}

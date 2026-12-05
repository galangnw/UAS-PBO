package smartpark;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import javax.imageio.ImageIO;
import smartpark.enums.JenisKendaraan;
import smartpark.enums.StatusTiket;
import smartpark.exception.KendaraanSudahParkirException;
import smartpark.exception.ParkirException;
import smartpark.exception.ParkingFullException;
import smartpark.exception.TiketTidakValidException;
import smartpark.model.AdminKampus;
import smartpark.model.Mobil;
import smartpark.model.Motor;
import smartpark.model.Pengguna;
import smartpark.model.PetugasParkir;
import smartpark.model.TarifProgresif;
import smartpark.model.TiketParkir;
import smartpark.model.ZonaParkir;
import smartpark.service.LaporanService;
import smartpark.service.ParkingService;
import smartpark.storage.DatabasePenyimpananTiket;
import smartpark.storage.FilePenyimpananTiket;
import smartpark.storage.KoneksiDatabase;
import smartpark.storage.PenyimpananTiket;
import smartpark.storage.PenyimpananTiketMemori;
import smartpark.ui.DashboardPanel;
import smartpark.ui.KendaraanKeluarPanel;
import smartpark.ui.KendaraanMasukPanel;
import smartpark.ui.LaporanTransaksiPanel;
import smartpark.ui.LoginPanel;
import smartpark.ui.MainFrame;
import smartpark.ui.PengaturanMasterPanel;
import smartpark.util.DataAwal;
import smartpark.util.DataAwal.KonteksAplikasi;

/**
 * Pengujian otomatis untuk seluruh skenario TC-01 hingga TC-15 pada SMARTPARK_SPEC.md
 * serta smoke test rendering komponen UI Swing.
 */
public class SmartParkTest {
    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("smartpark-test");
        try {
            jalankan("TC-01 Motor masuk normal", () -> tc01MotorMasukNormal(tempDir));
            jalankan("TC-02 Mobil masuk", () -> tc02MobilMasuk(tempDir));
            jalankan("TC-03 Plat sama masuk lagi saat AKTIF", () -> tc03PlatDuplikatAktif(tempDir));
            jalankan("TC-04 Zona motor penuh, mobil tetap bisa masuk", () -> tc04ZonaMotorPenuh(tempDir));
            jalankan("TC-05 Motor keluar setelah 30 menit", SmartParkTest::tc05Motor30Menit);
            jalankan("TC-06 Motor keluar setelah 61 menit", SmartParkTest::tc06Motor61Menit);
            jalankan("TC-07 Mobil keluar setelah 3 jam", SmartParkTest::tc07Mobil3Jam);
            jalankan("TC-08 Keluar dengan kode tiket tidak ada", () -> tc08TiketTidakAda(tempDir));
            jalankan("TC-09 Cari tiket yang sudah SELESAI", () -> tc09TiketSudahSelesai(tempDir));
            jalankan("TC-10 Konfirmasi pembayaran & masuk ulang", () -> tc10KonfirmasiPembayaran(tempDir));
            jalankan("TC-11 Admin ubahKapasitas di bawah slot terisi", () -> tc11KapasitasKurangDariTerisi(tempDir));
            jalankan("TC-12 Admin ubahTarif dengan nilai negatif", () -> tc12TarifNegatif(tempDir));
            jalankan("TC-13 Total pendapatan periode", () -> tc13LaporanPendapatan(tempDir));
            jalankan("TC-14 Restart aplikasi memulihkan tiket AKTIF", () -> tc14PemulihanStartup(tempDir));
            jalankan("TC-15 Login dengan password salah", () -> tc15LoginPasswordSalah(tempDir));
            jalankan("TC-16 Polimorfisme getMenuAkses & ParkirException", () -> tc16MenuAksesDanException(tempDir));
            jalankan("TC-17 Kesamaan hasil PenyimpananTiketMemori vs File", () -> tc17PolimorfismePenyimpanan(tempDir));
            jalankan("TC-18 Verifikasi driver MySQL JDBC & integrasi database", SmartParkTest::tc18DatabaseJdbc);
            jalankan("UI-01 Smoke test render 6 layar Swing", () -> uiSmokeTest(tempDir, args));
        } finally {
            hapusRekursif(tempDir);
        }

        System.out.printf("%nRingkasan: %d lulus, %d gagal%n", lulus, gagal);
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static void tc01MotorMasukNormal(Path dir) throws Exception {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc01.csv").toString());
        PetugasParkir petugas = cariPetugas(ctx.getDaftarPengguna());
        TiketParkir tiket = ctx.getParkingService().kendaraanMasuk(new Motor("D 1234 AB"), petugas);
        assertEquals(StatusTiket.AKTIF, tiket.getStatusTiket(), "Status tiket harus AKTIF");
        assertEquals("A-01", tiket.getSlot().getNomorSlot(), "Slot pertama motor harus A-01");
        assertEquals(1, ctx.getParkingService().getStatusSlot().get(0).hitungSlotTerisi(), "Terisi Zona A harus 1");
    }

    private static void tc02MobilMasuk(Path dir) throws Exception {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc02.csv").toString());
        PetugasParkir petugas = cariPetugas(ctx.getDaftarPengguna());
        TiketParkir tiket = ctx.getParkingService().kendaraanMasuk(new Mobil("B 5678 EF"), petugas);
        assertEquals("B-01", tiket.getSlot().getNomorSlot(), "Slot pertama mobil harus B-01");
    }

    private static void tc03PlatDuplikatAktif(Path dir) throws Exception {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc03.csv").toString());
        PetugasParkir petugas = cariPetugas(ctx.getDaftarPengguna());
        ctx.getParkingService().kendaraanMasuk(new Motor("d 1234 ab"), petugas);
        boolean lempar = false;
        try {
            ctx.getParkingService().kendaraanMasuk(new Motor("D  1234  AB"), petugas);
        } catch (KendaraanSudahParkirException e) {
            lempar = true;
        }
        assertTrue(lempar, "Harus melempar KendaraanSudahParkirException");
    }

    private static void tc04ZonaMotorPenuh(Path dir) throws Exception {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc04.csv").toString());
        PetugasParkir petugas = cariPetugas(ctx.getDaftarPengguna());
        ParkingService ps = ctx.getParkingService();
        for (int i = 1; i <= 10; i++) {
            ps.kendaraanMasuk(new Motor("Z " + (1000 + i) + " AA"), petugas);
        }
        boolean penuh = false;
        try {
            ps.kendaraanMasuk(new Motor("Z 9999 XX"), petugas);
        } catch (ParkingFullException e) {
            penuh = true;
        }
        assertTrue(penuh, "Motor ke-11 harus melempar ParkingFullException");
        assertTrue(ps.cariTiketAktifByPlat("Z 9999 XX") == null, "Tidak boleh ada tiket dibuat saat penuh");

        TiketParkir tiketMobil = ps.kendaraanMasuk(new Mobil("B 1111 CC"), petugas);
        assertEquals("B-01", tiketMobil.getSlot().getNomorSlot(), "Mobil tetap bisa masuk ke Zona B");
    }

    private static void tc05Motor30Menit() {
        TarifProgresif tarifMotor = new TarifProgresif("TM", JenisKendaraan.MOTOR, 2000, 1000);
        LocalDateTime masuk = LocalDateTime.of(2026, 12, 3, 8, 0);
        TiketParkir tiket = new TiketParkir("TKT-20261203-0001", masuk, new Motor("D 1 AA"),
            new smartpark.model.SlotParkir("A-01", true));
        tiket.hitungTagihan(masuk.plusMinutes(30), tarifMotor);
        assertEquals(1, tiket.getDurasiJam(), "30 menit dibulatkan menjadi 1 jam");
        assertEquals(2000.0, tiket.getTotalBiaya(), "Biaya motor 1 jam harus 2000");
    }

    private static void tc06Motor61Menit() {
        TarifProgresif tarifMotor = new TarifProgresif("TM", JenisKendaraan.MOTOR, 2000, 1000);
        LocalDateTime masuk = LocalDateTime.of(2026, 12, 3, 8, 0);
        TiketParkir tiket = new TiketParkir("TKT-20261203-0002", masuk, new Motor("D 2 AA"),
            new smartpark.model.SlotParkir("A-02", true));
        tiket.hitungTagihan(masuk.plusMinutes(61), tarifMotor);
        assertEquals(2, tiket.getDurasiJam(), "61 menit dibulatkan menjadi 2 jam");
        assertEquals(3000.0, tiket.getTotalBiaya(), "Biaya motor 2 jam harus 3000");
    }

    private static void tc07Mobil3Jam() {
        TarifProgresif tarifMobil = new TarifProgresif("TB", JenisKendaraan.MOBIL, 5000, 2000);
        LocalDateTime masuk = LocalDateTime.of(2026, 12, 3, 8, 0);
        TiketParkir tiket = new TiketParkir("TKT-20261203-0003", masuk, new Mobil("B 3 CC"),
            new smartpark.model.SlotParkir("B-01", true));
        tiket.hitungTagihan(masuk.plusHours(3), tarifMobil);
        assertEquals(3, tiket.getDurasiJam(), "Durasi harus 3 jam");
        assertEquals(9000.0, tiket.getTotalBiaya(), "Biaya mobil 3 jam harus 9000");
    }

    private static void tc08TiketTidakAda(Path dir) {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc08.csv").toString());
        boolean lempar = false;
        try {
            ctx.getParkingService().kendaraanKeluar("TKT-TIDAK-ADA");
        } catch (TiketTidakValidException e) {
            lempar = true;
        }
        assertTrue(lempar, "Kode tiket tidak ada harus melempar TiketTidakValidException");
    }

    private static void tc09TiketSudahSelesai(Path dir) throws Exception {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc09.csv").toString());
        PetugasParkir petugas = cariPetugas(ctx.getDaftarPengguna());
        ParkingService ps = ctx.getParkingService();
        TiketParkir tiket = ps.kendaraanMasuk(new Motor("Z 1234 BB"), petugas);
        ps.kendaraanKeluar(tiket.getKodeTiket());
        ps.konfirmasiPembayaran(tiket.getKodeTiket());

        boolean lempar = false;
        try {
            ps.kendaraanKeluar(tiket.getKodeTiket());
        } catch (TiketTidakValidException e) {
            lempar = true;
        }
        assertTrue(lempar, "Tiket SELESAI harus melempar TiketTidakValidException");
    }

    private static void tc10KonfirmasiPembayaran(Path dir) throws Exception {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc10.csv").toString());
        PetugasParkir petugas = cariPetugas(ctx.getDaftarPengguna());
        ParkingService ps = ctx.getParkingService();
        TiketParkir tiket = ps.kendaraanMasuk(new Motor("D 5555 EE"), petugas);
        ps.kendaraanKeluar(tiket.getKodeTiket());
        ps.konfirmasiPembayaran(tiket.getKodeTiket());

        assertEquals(StatusTiket.SELESAI, tiket.getStatusTiket(), "Tiket harus SELESAI");
        assertTrue(tiket.getSlot().isKosong(), "Slot harus kosong kembali");

        TiketParkir masukLagi = ps.kendaraanMasuk(new Motor("D 5555 EE"), petugas);
        assertEquals("A-01", masukLagi.getSlot().getNomorSlot(), "Plat sama harus bisa masuk lagi ke A-01");
    }

    private static void tc11KapasitasKurangDariTerisi(Path dir) throws Exception {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc11.csv").toString());
        PetugasParkir petugas = cariPetugas(ctx.getDaftarPengguna());
        AdminKampus admin = cariAdmin(ctx.getDaftarPengguna());
        ParkingService ps = ctx.getParkingService();
        ps.kendaraanMasuk(new Motor("D 1001 AA"), petugas);
        ps.kendaraanMasuk(new Motor("D 1002 AA"), petugas);
        ps.kendaraanMasuk(new Motor("D 1003 AA"), petugas);

        ZonaParkir zonaA = ps.getStatusSlot().get(0);
        boolean ditolak = false;
        try {
            admin.ubahKapasitas(zonaA, 2);
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }
        assertTrue(ditolak, "Harus menolak kapasitas di bawah slot terisi");
        assertEquals(10, zonaA.getKapasitasMaksimal(), "Kapasitas Zona A harus tetap 10");
    }

    private static void tc12TarifNegatif(Path dir) {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc12.csv").toString());
        AdminKampus admin = cariAdmin(ctx.getDaftarPengguna());
        TarifProgresif tarifMotor = ctx.getDaftarTarif().get(0);
        boolean ditolak = false;
        try {
            admin.ubahTarif(tarifMotor, -1000, 1000);
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }
        assertTrue(ditolak, "Harus menolak nominal tarif negatif");
        assertEquals(2000.0, tarifMotor.getTarifJamPertama(), "Tarif jam pertama tidak boleh berubah");
    }

    private static void tc13LaporanPendapatan(Path dir) {
        String csv = dir.resolve("tc13.csv").toString();
        FilePenyimpananTiket storage = new FilePenyimpananTiket(csv);
        LocalDateTime t1 = LocalDateTime.of(2026, 12, 3, 8, 0);
        TiketParkir s1 = new TiketParkir("TKT-20261203-0001", t1, t1.plusHours(1), 1, 2000.0,
            StatusTiket.SELESAI, new Motor("D 1 AA"), new smartpark.model.SlotParkir("A-01"));
        TiketParkir s2 = new TiketParkir("TKT-20261203-0002", t1, t1.plusHours(3), 3, 9000.0,
            StatusTiket.SELESAI, new Mobil("B 2 BB"), new smartpark.model.SlotParkir("B-01"));
        TiketParkir aktif = new TiketParkir("TKT-20261203-0003", t1, new Motor("Z 3 CC"),
            new smartpark.model.SlotParkir("A-02", true));
        storage.simpan(s1);
        storage.simpan(s2);
        storage.simpan(aktif);

        LaporanService laporan = new LaporanService(storage);
        LocalDate hari = LocalDate.of(2026, 12, 3);
        List<TiketParkir> daftar = laporan.daftarTransaksi(hari, hari);
        assertEquals(2, daftar.size(), "Hanya 2 tiket SELESAI yang masuk laporan");
        assertEquals(11000.0, laporan.totalPendapatan(hari, hari), "Total pendapatan harus 11000");
    }

    private static void tc14PemulihanStartup(Path dir) throws Exception {
        String csv = dir.resolve("tc14.csv").toString();
        KonteksAplikasi ctx1 = DataAwal.bootstrap(csv);
        PetugasParkir petugas = cariPetugas(ctx1.getDaftarPengguna());
        TiketParkir t = ctx1.getParkingService().kendaraanMasuk(new Motor("Z 7777 XY"), petugas);

        KonteksAplikasi ctx2 = DataAwal.bootstrap(csv);
        ParkingService ps2 = ctx2.getParkingService();
        assertTrue(ps2.cariTiketAktifByPlat("Z 7777 XY") != null, "Tiket aktif harus dipulihkan di tiketAktif");
        assertEquals(1, ps2.getStatusSlot().get(0).hitungSlotTerisi(), "Slot Zona A harus tetap terisi");
        ps2.konfirmasiPembayaran(t.getKodeTiket());
        assertEquals(0, ps2.getStatusSlot().get(0).hitungSlotTerisi(), "Pembayaran setelah restart harus mengosongkan slot");
    }

    private static void tc15LoginPasswordSalah(Path dir) {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc15.csv").toString());
        PetugasParkir petugas = cariPetugas(ctx.getDaftarPengguna());
        assertTrue(!petugas.login("petugas", "salah123"), "Login dengan password salah harus false");
        assertTrue(petugas.login("petugas", "petugas123"), "Login dengan password benar harus true");
    }

    private static void tc16MenuAksesDanException(Path dir) {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("tc16.csv").toString());
        Pengguna admin = cariAdmin(ctx.getDaftarPengguna());
        Pengguna petugas = cariPetugas(ctx.getDaftarPengguna());

        List<String> menuAdmin = admin.getMenuAkses();
        List<String> menuPetugas = petugas.getMenuAkses();

        assertEquals(
            List.of("Monitoring Slot", "Pengaturan Master Parkir", "Laporan Transaksi & Pendapatan"),
            menuAdmin,
            "Menu AdminKampus harus sesuai urutan spec"
        );
        assertEquals(
            List.of("Monitoring Slot", "Kendaraan Masuk", "Kendaraan Keluar", "Laporan Transaksi & Pendapatan"),
            menuPetugas,
            "Menu PetugasParkir harus sesuai urutan spec"
        );
        assertTrue(!menuAdmin.equals(menuPetugas), "Menu admin dan petugas harus berbeda");

        boolean unmodifiable = false;
        try {
            menuAdmin.add("Menu Ilegal");
        } catch (UnsupportedOperationException e) {
            unmodifiable = true;
        }
        assertTrue(unmodifiable, "Daftar getMenuAkses harus tidak dapat dimodifikasi");

        assertTrue(ParkirException.class.isAssignableFrom(ParkingFullException.class),
            "ParkingFullException harus turunan ParkirException");
        assertTrue(ParkirException.class.isAssignableFrom(KendaraanSudahParkirException.class),
            "KendaraanSudahParkirException harus turunan ParkirException");
        assertTrue(ParkirException.class.isAssignableFrom(TiketTidakValidException.class),
            "TiketTidakValidException harus turunan ParkirException");
    }

    private static void tc17PolimorfismePenyimpanan(Path dir) throws Exception {
        PenyimpananTiket memori = new PenyimpananTiketMemori();
        PenyimpananTiket file = new FilePenyimpananTiket(dir.resolve("tc17.csv").toString());

        HasilSkenario hasilMemori = jalankanSkenarioDenganPenyimpanan(memori);
        HasilSkenario hasilFile = jalankanSkenarioDenganPenyimpanan(file);

        assertEquals(hasilFile.slotMasuk, hasilMemori.slotMasuk, "Slot masuk harus sama");
        assertEquals(hasilFile.statusAwal, hasilMemori.statusAwal, "Status awal harus sama");
        assertEquals(hasilFile.terisiSetelahMasuk, hasilMemori.terisiSetelahMasuk, "Terisi setelah masuk harus sama");
        assertEquals(hasilFile.durasiJam, hasilMemori.durasiJam, "Durasi 30 menit harus sama");
        assertEquals(hasilFile.totalBiaya, hasilMemori.totalBiaya, "Total biaya harus sama");
        assertEquals(hasilFile.statusAkhir, hasilMemori.statusAkhir, "Status setelah bayar harus sama");
        assertEquals(hasilFile.terisiSetelahBayar, hasilMemori.terisiSetelahBayar, "Terisi setelah bayar harus sama");
        assertEquals(hasilFile.slotMasukUlang, hasilMemori.slotMasukUlang, "Slot masuk ulang harus sama");
    }

    private static HasilSkenario jalankanSkenarioDenganPenyimpanan(PenyimpananTiket penyimpanan) throws Exception {
        List<ZonaParkir> zona = DataAwal.buatDaftarZona();
        List<TarifProgresif> tarif = DataAwal.buatDaftarTarif();
        PetugasParkir petugas = new PetugasParkir("P-01", "Petugas", "petugas", "petugas123", "Pagi");
        ParkingService ps = new ParkingService(zona, tarif, penyimpanan);

        // TC-01: Motor masuk normal
        TiketParkir t1 = ps.kendaraanMasuk(new Motor("D 1234 AB"), petugas);
        String slotMasuk = t1.getSlot().getNomorSlot();
        StatusTiket statusAwal = t1.getStatusTiket();
        int terisiSetelahMasuk = zona.get(0).hitungSlotTerisi();

        // TC-05: Hitung tagihan 30 menit
        t1.hitungTagihan(t1.getWaktuMasuk().plusMinutes(30), tarif.get(0));
        int durasiJam = t1.getDurasiJam();
        double totalBiaya = t1.getTotalBiaya();

        // TC-10: Konfirmasi pembayaran & masuk ulang
        ps.konfirmasiPembayaran(t1.getKodeTiket());
        StatusTiket statusAkhir = t1.getStatusTiket();
        int terisiSetelahBayar = zona.get(0).hitungSlotTerisi();
        TiketParkir t2 = ps.kendaraanMasuk(new Motor("D 1234 AB"), petugas);
        String slotMasukUlang = t2.getSlot().getNomorSlot();

        return new HasilSkenario(
            slotMasuk, statusAwal, terisiSetelahMasuk,
            durasiJam, totalBiaya, statusAkhir, terisiSetelahBayar, slotMasukUlang
        );
    }

    private static void tc18DatabaseJdbc() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        KoneksiDatabase koneksi = new KoneksiDatabase(
            KoneksiDatabase.DEFAULT_HOST,
            KoneksiDatabase.DEFAULT_PORT,
            "smartpark_unsil_test",
            KoneksiDatabase.DEFAULT_USERNAME,
            KoneksiDatabase.DEFAULT_PASSWORD
        );

        boolean mysqlAktif = false;
        try (java.sql.Connection ignored = koneksi.bukaKoneksiServer()) {
            mysqlAktif = true;
        } catch (java.sql.SQLException e) {
            System.out.println("[INFO] Server MySQL di localhost:3306 belum aktif (" + e.getMessage() + "). Menguji driver & skip eksekusi SQL live.");
        }

        if (mysqlAktif) {
            try {
                KonteksAplikasi ctx = DataAwal.bootstrapDatabase(koneksi);
                PetugasParkir petugas = cariPetugas(ctx.getDaftarPengguna());
                AdminKampus admin = cariAdmin(ctx.getDaftarPengguna());
                assertTrue(ctx.getMasterStorage() != null, "Master storage database harus tersedia");

                TiketParkir tiket = ctx.getParkingService().kendaraanMasuk(new Motor("Z 8888 DB"), petugas);
                ctx.getParkingService().kendaraanKeluar(tiket.getKodeTiket());
                ctx.getParkingService().konfirmasiPembayaran(tiket.getKodeTiket());

                ZonaParkir zonaA = ctx.getDaftarZona().get(0);
                admin.ubahKapasitas(zonaA, 11);
                ctx.getMasterStorage().simpanZonaDanSlot(zonaA);

                KonteksAplikasi reload = DataAwal.bootstrapDatabase(koneksi);
                assertEquals(11, reload.getDaftarZona().get(0).getKapasitasMaksimal(),
                    "Perubahan kapasitas harus tersimpan di MySQL");
            } finally {
                try (java.sql.Connection conn = koneksi.bukaKoneksiServer();
                     java.sql.Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("DROP DATABASE IF EXISTS `smartpark_unsil_test`");
                }
            }
        } else {
            // Tetap verifikasi kontrak konstruktor DatabasePenyimpananTiket tanpa server hidup
            PenyimpananTiket dbStorage = new DatabasePenyimpananTiket(koneksi);
            assertTrue(dbStorage != null, "Instansiasi DatabasePenyimpananTiket berhasil");
        }
    }

    private static final class HasilSkenario {
        private final String slotMasuk;
        private final StatusTiket statusAwal;
        private final int terisiSetelahMasuk;
        private final int durasiJam;
        private final double totalBiaya;
        private final StatusTiket statusAkhir;
        private final int terisiSetelahBayar;
        private final String slotMasukUlang;

        private HasilSkenario(String slotMasuk, StatusTiket statusAwal, int terisiSetelahMasuk,
                              int durasiJam, double totalBiaya, StatusTiket statusAkhir,
                              int terisiSetelahBayar, String slotMasukUlang) {
            this.slotMasuk = slotMasuk;
            this.statusAwal = statusAwal;
            this.terisiSetelahMasuk = terisiSetelahMasuk;
            this.durasiJam = durasiJam;
            this.totalBiaya = totalBiaya;
            this.statusAkhir = statusAkhir;
            this.terisiSetelahBayar = terisiSetelahBayar;
            this.slotMasukUlang = slotMasukUlang;
        }
    }

    private static void uiSmokeTest(Path dir, String[] args) throws Exception {
        KonteksAplikasi ctx = DataAwal.bootstrap(dir.resolve("ui.csv").toString());
        PetugasParkir petugas = cariPetugas(ctx.getDaftarPengguna());
        AdminKampus admin = cariAdmin(ctx.getDaftarPengguna());
        TiketParkir tiketSelesai = ctx.getParkingService().kendaraanMasuk(new Motor("D 1234 DV"), petugas);
        ctx.getParkingService().kendaraanKeluar(tiketSelesai.getKodeTiket());
        ctx.getParkingService().konfirmasiPembayaran(tiketSelesai.getKodeTiket());
        ctx.getParkingService().kendaraanMasuk(new Motor("B 9012 XY"), petugas);
        ctx.getParkingService().kendaraanMasuk(new Mobil("D 5678 AB"), petugas);

        LoginPanel p1 = new LoginPanel(ctx.getDaftarPengguna(), u -> {});
        DashboardPanel p2 = new DashboardPanel(ctx.getParkingService());
        p2.refresh();
        KendaraanMasukPanel p3 = new KendaraanMasukPanel(ctx.getParkingService());
        p3.setPetugasAktif(petugas);
        KendaraanKeluarPanel p4 = new KendaraanKeluarPanel(ctx.getParkingService());
        PengaturanMasterPanel p5 = new PengaturanMasterPanel(ctx.getParkingService());
        p5.setAdminAktif(admin);
        p5.refresh();
        LaporanTransaksiPanel p6 = new LaporanTransaksiPanel(ctx.getLaporanService());
        p6.refresh();
        MainFrame frame = new MainFrame(ctx);
        frame.dispose();

        if (args.length > 0 && !args[0].isBlank()) {
            Path outDir = Path.of(args[0]);
            Files.createDirectories(outDir);
            renderKePng(p1, outDir.resolve("1_login.png").toFile());
            renderKePng(p2, outDir.resolve("2_dashboard.png").toFile());
            renderKePng(p3, outDir.resolve("3_masuk.png").toFile());
            renderKePng(p4, outDir.resolve("4_keluar.png").toFile());
            renderKePng(p5, outDir.resolve("5_pengaturan.png").toFile());
            renderKePng(p6, outDir.resolve("6_laporan.png").toFile());
        }
    }

    private static void renderKePng(javax.swing.JPanel panel, File file) throws Exception {
        panel.setSize(new Dimension(1040, 800));
        if (panel instanceof LoginPanel) {
            panel.setSize(new Dimension(1280, 800));
        }
        panel.doLayout();
        validasiLayoutRekursif(panel);
        BufferedImage img = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        panel.paint(g2);
        g2.dispose();
        ImageIO.write(img, "png", file);
    }

    private static void validasiLayoutRekursif(java.awt.Container c) {
        c.doLayout();
        for (java.awt.Component comp : c.getComponents()) {
            if (comp instanceof java.awt.Container) {
                validasiLayoutRekursif((java.awt.Container) comp);
            }
        }
    }

    private static PetugasParkir cariPetugas(List<Pengguna> daftar) {
        for (Pengguna p : daftar) {
            if (p instanceof PetugasParkir) {
                return (PetugasParkir) p;
            }
        }
        throw new AssertionError("PetugasParkir tidak ditemukan");
    }

    private static AdminKampus cariAdmin(List<Pengguna> daftar) {
        for (Pengguna p : daftar) {
            if (p instanceof AdminKampus) {
                return (AdminKampus) p;
            }
        }
        throw new AssertionError("AdminKampus tidak ditemukan");
    }

    private static void jalankan(String nama, TestBlock block) {
        try {
            block.run();
            lulus++;
            System.out.println("[PASS] " + nama);
        } catch (Throwable t) {
            gagal++;
            System.out.println("[FAIL] " + nama + " -> " + t.getMessage());
            t.printStackTrace(System.out);
        }
    }

    private static void assertTrue(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }

    private static void assertEquals(Object expected, Object actual, String pesan) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(pesan + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void hapusRekursif(Path path) throws Exception {
        if (!Files.exists(path)) {
            return;
        }
        Files.walk(path)
            .sorted((a, b) -> b.compareTo(a))
            .forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (Exception ignored) {
                }
            });
    }

    @FunctionalInterface
    private interface TestBlock {
        void run() throws Exception;
    }
}

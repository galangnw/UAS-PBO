package smartpark.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import smartpark.enums.JenisKendaraan;
import smartpark.enums.StatusTiket;
import smartpark.exception.KendaraanSudahParkirException;
import smartpark.exception.ParkingFullException;
import smartpark.exception.TiketTidakValidException;
import smartpark.model.Kendaraan;
import smartpark.model.PetugasParkir;
import smartpark.model.SlotParkir;
import smartpark.model.TarifProgresif;
import smartpark.model.TiketParkir;
import smartpark.model.ZonaParkir;
import smartpark.storage.PenyimpananTiket;
import smartpark.util.KodeTiketGenerator;

/**
 * Layanan utama untuk mengelola operasi masuk, keluar, pembayaran, dan pemantauan slot parkir.
 */
public class ParkingService {
    private final List<ZonaParkir> daftarZona;
    private final List<TarifProgresif> daftarTarif;
    private final Map<String, TiketParkir> tiketAktif;
    private final PenyimpananTiket penyimpanan;
    private final KodeTiketGenerator kodeGenerator;

    /**
     * Membuat ParkingService dengan agregasi zona, tarif, dan injeksi penyimpanan tiket.
     */
    public ParkingService(List<ZonaParkir> daftarZona, List<TarifProgresif> daftarTarif,
                          PenyimpananTiket penyimpanan) {
        if (daftarZona == null) {
            throw new IllegalArgumentException("Daftar zona tidak boleh null");
        }
        if (daftarTarif == null) {
            throw new IllegalArgumentException("Daftar tarif tidak boleh null");
        }
        if (penyimpanan == null) {
            throw new IllegalArgumentException("Penyimpanan tiket tidak boleh null");
        }
        this.daftarZona = daftarZona;
        this.daftarTarif = daftarTarif;
        this.penyimpanan = penyimpanan;
        this.tiketAktif = new LinkedHashMap<>();
        this.kodeGenerator = new KodeTiketGenerator();
    }

    /**
     * Mengecek apakah masih tersedia slot kosong untuk jenis kendaraan tertentu.
     */
    public boolean cekKetersediaan(JenisKendaraan j) {
        if (j == null) {
            return false;
        }
        for (ZonaParkir zona : daftarZona) {
            if (zona.getJenisKendaraan() == j && !zona.isPenuh()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Mencari tiket aktif berdasarkan plat nomor kendaraan, atau null jika tidak ditemukan.
     */
    public TiketParkir cariTiketAktifByPlat(String plat) {
        if (plat == null || plat.isBlank()) {
            return null;
        }
        String target = plat.trim().replaceAll("\\s+", " ").toUpperCase();
        for (TiketParkir tiket : tiketAktif.values()) {
            if (tiket.getStatusTiket() == StatusTiket.AKTIF
                && tiket.getKendaraan().getPlatNomor().equals(target)) {
                return tiket;
            }
        }
        return null;
    }

    /**
     * Mencari tiket aktif berdasarkan kode tiket, atau null jika tidak ditemukan.
     */
    public TiketParkir cariTiketAktifByKode(String kodeTiket) {
        if (kodeTiket == null || kodeTiket.isBlank()) {
            return null;
        }
        return tiketAktif.get(kodeTiket.trim().toUpperCase());
    }

    /**
     * Mencatat kendaraan masuk, mengalokasikan slot kosong pertama, dan menerbitkan tiket AKTIF.
     */
    public TiketParkir kendaraanMasuk(Kendaraan k, PetugasParkir p)
            throws KendaraanSudahParkirException, ParkingFullException {
        if (k == null) {
            throw new IllegalArgumentException("Kendaraan tidak boleh null");
        }
        if (p == null) {
            throw new IllegalArgumentException("Petugas parkir tidak boleh null");
        }

        // BR-06: Plat dengan tiket AKTIF tidak boleh masuk lagi sebelum selesai
        if (cariTiketAktifByPlat(k.getPlatNomor()) != null) {
            throw new KendaraanSudahParkirException("Plat nomor masih aktif di area parkir");
        }

        // BR-01 & BR-02: Cari zona sesuai jenis kendaraan yang masih memiliki slot kosong
        ZonaParkir zonaTersedia = cariZonaTersedia(k.getJenis());
        if (zonaTersedia == null) {
            throw new ParkingFullException("Area Parkir Penuh untuk Jenis Kendaraan Ini");
        }

        // BR-03: Alokasikan slot kosong pertama dan tandai terisi
        SlotParkir slot = zonaTersedia.cariSlotKosong();
        slot.tandaiTerisi();

        String kodeBaru = kodeGenerator.generate(penyimpanan, tiketAktif.values());
        TiketParkir tiket = new TiketParkir(kodeBaru, LocalDateTime.now(), k, slot);
        tiketAktif.put(tiket.getKodeTiket(), tiket);
        penyimpanan.simpan(tiket);
        return tiket;
    }

    /**
     * Tahap 1 kendaraan keluar: menghitung durasi dan biaya tanpa mengubah status atau mengosongkan slot.
     */
    public TiketParkir kendaraanKeluar(String kodeTiket) throws TiketTidakValidException {
        TiketParkir tiket = ambilTiketAktif(kodeTiket);
        TarifProgresif tarif = cariTarifByJenis(tiket.getKendaraan().getJenis());
        tiket.hitungTagihan(LocalDateTime.now(), tarif);
        return tiket;
    }

    /**
     * Tahap 2 kendaraan keluar: konfirmasi pembayaran, ubah status SELESAI, kosongkan slot, dan simpan.
     */
    public void konfirmasiPembayaran(String kodeTiket) throws TiketTidakValidException {
        TiketParkir tiket = ambilTiketAktif(kodeTiket);
        if (tiket.getWaktuKeluar() == null) {
            TarifProgresif tarif = cariTarifByJenis(tiket.getKendaraan().getJenis());
            tiket.hitungTagihan(LocalDateTime.now(), tarif);
        }
        tiket.selesaikan();
        tiket.getSlot().kosongkan();
        tiketAktif.remove(tiket.getKodeTiket());
        penyimpanan.simpan(tiket);
    }

    /**
     * Mengembalikan daftar zona parkir beserta status setiap slotnya.
     */
    public List<ZonaParkir> getStatusSlot() {
        return Collections.unmodifiableList(new ArrayList<>(daftarZona));
    }

    /**
     * Mengembalikan daftar tarif progresif yang berlaku.
     */
    public List<TarifProgresif> getDaftarTarif() {
        return Collections.unmodifiableList(new ArrayList<>(daftarTarif));
    }

    /**
     * Memulihkan tiket AKTIF dan keterisian slot dari penyimpanan saat aplikasi dimulai.
     */
    public void pulihkanDariPenyimpanan() {
        tiketAktif.clear();
        List<TiketParkir> semuaTiket = penyimpanan.semua();
        for (TiketParkir t : semuaTiket) {
            if (t.getStatusTiket() == StatusTiket.AKTIF) {
                SlotParkir slotAsli = cariSlotDiZona(t.getSlot().getNomorSlot());
                if (slotAsli != null) {
                    slotAsli.tandaiTerisi();
                    TiketParkir tiketPulih = new TiketParkir(
                        t.getKodeTiket(),
                        t.getWaktuMasuk(),
                        t.getWaktuKeluar(),
                        t.getDurasiJam(),
                        t.getTotalBiaya(),
                        t.getStatusTiket(),
                        t.getKendaraan(),
                        slotAsli
                    );
                    tiketAktif.put(tiketPulih.getKodeTiket(), tiketPulih);
                }
            }
        }
    }

    /**
     * Mengembalikan salinan koleksi tiket yang sedang aktif (untuk keperluan inspeksi/pengujian).
     */
    public Collection<TiketParkir> getTiketAktif() {
        return Collections.unmodifiableCollection(new ArrayList<>(tiketAktif.values()));
    }

    private TiketParkir ambilTiketAktif(String kodeTiket) throws TiketTidakValidException {
        if (kodeTiket == null || kodeTiket.isBlank()) {
            throw new TiketTidakValidException("Data Kendaraan Aktif Tidak Ditemukan");
        }
        TiketParkir tiket = tiketAktif.get(kodeTiket.trim().toUpperCase());
        if (tiket == null || tiket.getStatusTiket() != StatusTiket.AKTIF) {
            throw new TiketTidakValidException("Data Kendaraan Aktif Tidak Ditemukan");
        }
        return tiket;
    }

    private ZonaParkir cariZonaTersedia(JenisKendaraan jenis) {
        for (ZonaParkir zona : daftarZona) {
            if (zona.getJenisKendaraan() == jenis && !zona.isPenuh()) {
                return zona;
            }
        }
        return null;
    }

    private TarifProgresif cariTarifByJenis(JenisKendaraan jenis) {
        for (TarifProgresif tarif : daftarTarif) {
            if (tarif.getJenisKendaraan() == jenis) {
                return tarif;
            }
        }
        throw new IllegalStateException("Tarif tidak ditemukan untuk jenis kendaraan: " + jenis);
    }

    private SlotParkir cariSlotDiZona(String nomorSlot) {
        for (ZonaParkir zona : daftarZona) {
            for (SlotParkir slot : zona.getDaftarSlot()) {
                if (slot.getNomorSlot().equalsIgnoreCase(nomorSlot)) {
                    return slot;
                }
            }
        }
        return null;
    }
}

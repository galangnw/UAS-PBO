package smartpark.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import smartpark.enums.StatusTiket;
import smartpark.model.TiketParkir;
import smartpark.storage.PenyimpananTiket;

/**
 * Layanan pelaporan transaksi parkir yang telah selesai dan total pendapatan.
 */
public class LaporanService {
    private final PenyimpananTiket penyimpanan;

    public LaporanService(PenyimpananTiket penyimpanan) {
        if (penyimpanan == null) {
            throw new IllegalArgumentException("Penyimpanan tiket tidak boleh null");
        }
        this.penyimpanan = penyimpanan;
    }

    /**
     * Mengembalikan daftar tiket berstatus SELESAI dalam rentang tanggal keluar [dari, sampai] inklusif,
     * diurutkan dari transaksi terbaru ke terlama.
     */
    public List<TiketParkir> daftarTransaksi(LocalDate dari, LocalDate sampai) {
        if (dari == null || sampai == null) {
            throw new IllegalArgumentException("Rentang tanggal laporan tidak boleh kosong");
        }
        if (dari.isAfter(sampai)) {
            throw new IllegalArgumentException("Tanggal awal tidak boleh melebihi tanggal akhir");
        }

        List<TiketParkir> hasil = new ArrayList<>();
        for (TiketParkir t : penyimpanan.semua()) {
            if (t.getStatusTiket() == StatusTiket.SELESAI && t.getWaktuKeluar() != null) {
                LocalDate tanggalKeluar = t.getWaktuKeluar().toLocalDate();
                if (!tanggalKeluar.isBefore(dari) && !tanggalKeluar.isAfter(sampai)) {
                    hasil.add(t);
                }
            }
        }
        hasil.sort(Comparator.comparing(TiketParkir::getWaktuKeluar).reversed());
        return hasil;
    }

    /**
     * Menghitung total pendapatan dari seluruh transaksi SELESAI pada rentang tanggal [dari, sampai].
     */
    public double totalPendapatan(LocalDate dari, LocalDate sampai) {
        double total = 0.0;
        for (TiketParkir t : daftarTransaksi(dari, sampai)) {
            total += t.getTotalBiaya();
        }
        return total;
    }
}

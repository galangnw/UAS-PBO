package smartpark.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import smartpark.enums.JenisKendaraan;

/**
 * Merepresentasikan zona parkir yang memiliki kumpulan SlotParkir (komposisi).
 */
public class ZonaParkir {
    private String kodeZona;
    private String namaZona;
    private JenisKendaraan jenisKendaraan;
    private int kapasitasMaksimal;
    private final List<SlotParkir> daftarSlot;

    /**
     * Membuat zona parkir baru dengan validasi atribut.
     */
    public ZonaParkir(String kodeZona, String namaZona, JenisKendaraan jenisKendaraan, int kapasitasMaksimal) {
        if (kodeZona == null || kodeZona.isBlank()) {
            throw new IllegalArgumentException("Kode zona tidak boleh kosong");
        }
        if (namaZona == null || namaZona.isBlank()) {
            throw new IllegalArgumentException("Nama zona tidak boleh kosong");
        }
        if (jenisKendaraan == null) {
            throw new IllegalArgumentException("Jenis kendaraan zona tidak boleh null");
        }
        if (kapasitasMaksimal < 0) {
            throw new IllegalArgumentException("Kapasitas maksimal tidak boleh negatif");
        }
        this.kodeZona = kodeZona.trim().toUpperCase();
        this.namaZona = namaZona.trim();
        this.jenisKendaraan = jenisKendaraan;
        this.kapasitasMaksimal = kapasitasMaksimal;
        this.daftarSlot = new ArrayList<>();
    }

    /**
     * Menambahkan slot parkir ke dalam zona ini.
     */
    public void tambahSlot(SlotParkir s) {
        if (s == null) {
            throw new IllegalArgumentException("Slot parkir tidak boleh null");
        }
        for (SlotParkir ada : daftarSlot) {
            if (ada.getNomorSlot().equalsIgnoreCase(s.getNomorSlot())) {
                throw new IllegalArgumentException("Nomor slot sudah ada di zona ini: " + s.getNomorSlot());
            }
        }
        if (daftarSlot.size() >= kapasitasMaksimal) {
            throw new IllegalStateException("Jumlah slot sudah mencapai kapasitas maksimal zona");
        }
        daftarSlot.add(s);
    }

    /**
     * Mencari slot kosong pertama dalam zona, atau null jika penuh.
     */
    public SlotParkir cariSlotKosong() {
        for (SlotParkir slot : daftarSlot) {
            if (slot.isKosong()) {
                return slot;
            }
        }
        return null;
    }

    /**
     * Menghitung jumlah slot yang sedang terisi pada zona ini.
     */
    public int hitungSlotTerisi() {
        int terisi = 0;
        for (SlotParkir slot : daftarSlot) {
            if (!slot.isKosong()) {
                terisi++;
            }
        }
        return terisi;
    }

    /**
     * Mengembalikan true jika tidak ada lagi slot kosong pada zona ini.
     */
    public boolean isPenuh() {
        return cariSlotKosong() == null;
    }

    /**
     * Menyesuaikan kapasitas maksimal zona beserta penambahan/pengurangan slot kosong.
     */
    public void ubahKapasitas(int kapasitasBaru) {
        if (kapasitasBaru < 0) {
            throw new IllegalArgumentException("Kapasitas tidak boleh negatif");
        }
        int terisi = hitungSlotTerisi();
        if (kapasitasBaru < terisi) {
            throw new IllegalArgumentException(
                "Kapasitas baru (" + kapasitasBaru + ") lebih kecil dari slot terisi (" + terisi + "). Tunggu hingga slot kosong."
            );
        }

        while (daftarSlot.size() < kapasitasBaru) {
            int nomorBerikutnya = cariNomorSlotBerikutnya();
            String nomorSlot = String.format("%s-%02d", kodeZona, nomorBerikutnya);
            daftarSlot.add(new SlotParkir(nomorSlot));
        }

        while (daftarSlot.size() > kapasitasBaru) {
            boolean terhapus = false;
            for (int i = daftarSlot.size() - 1; i >= 0; i--) {
                if (daftarSlot.get(i).isKosong()) {
                    daftarSlot.remove(i);
                    terhapus = true;
                    break;
                }
            }
            if (!terhapus) {
                throw new IllegalStateException("Tidak ada slot kosong yang dapat dihapus");
            }
        }

        this.kapasitasMaksimal = kapasitasBaru;
    }

    private int cariNomorSlotBerikutnya() {
        int maks = 0;
        String prefix = kodeZona + "-";
        for (SlotParkir slot : daftarSlot) {
            String nomor = slot.getNomorSlot();
            if (nomor.startsWith(prefix)) {
                try {
                    int angka = Integer.parseInt(nomor.substring(prefix.length()));
                    if (angka > maks) {
                        maks = angka;
                    }
                } catch (NumberFormatException ignored) {
                    // Abaikan format nomor kustom jika ada
                }
            }
        }
        return maks + 1;
    }

    public String getKodeZona() {
        return kodeZona;
    }

    public String getNamaZona() {
        return namaZona;
    }

    public JenisKendaraan getJenisKendaraan() {
        return jenisKendaraan;
    }

    public int getKapasitasMaksimal() {
        return kapasitasMaksimal;
    }

    /**
     * Mengembalikan salinan read-only daftar slot pada zona ini.
     */
    public List<SlotParkir> getDaftarSlot() {
        return Collections.unmodifiableList(new ArrayList<>(daftarSlot));
    }
}

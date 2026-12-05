package smartpark.storage;

import java.util.ArrayList;
import java.util.List;
import smartpark.model.TiketParkir;

/**
 * Implementasi kedua penyimpanan tiket berbasis memori (dipakai untuk pengujian).
 */
public class PenyimpananTiketMemori implements PenyimpananTiket {
    private final List<TiketParkir> daftarTiket = new ArrayList<>();

    @Override
    public void simpan(TiketParkir t) {
        if (t == null) {
            throw new IllegalArgumentException("Tiket tidak boleh null");
        }
        for (int i = 0; i < daftarTiket.size(); i++) {
            if (daftarTiket.get(i).getKodeTiket().equalsIgnoreCase(t.getKodeTiket())) {
                daftarTiket.set(i, t);
                return;
            }
        }
        daftarTiket.add(t);
    }

    @Override
    public TiketParkir cariByKode(String kode) {
        if (kode == null || kode.isBlank()) {
            return null;
        }
        String target = kode.trim();
        for (TiketParkir t : daftarTiket) {
            if (t.getKodeTiket().equalsIgnoreCase(target)) {
                return t;
            }
        }
        return null;
    }

    @Override
    public List<TiketParkir> semua() {
        return new ArrayList<>(daftarTiket);
    }
}

package smartpark.model;

/**
 * Merepresentasikan satu slot parkir fisik dengan nomor unik global (contoh: A-01).
 */
public class SlotParkir {
    private String nomorSlot;
    private boolean statusTerisi;

    /**
     * Membuat slot parkir baru dalam kondisi kosong.
     */
    public SlotParkir(String nomorSlot) {
        this(nomorSlot, false);
    }

    /**
     * Membuat slot parkir dengan status awal tertentu.
     */
    public SlotParkir(String nomorSlot, boolean statusTerisi) {
        if (nomorSlot == null || nomorSlot.isBlank()) {
            throw new IllegalArgumentException("Nomor slot tidak boleh kosong");
        }
        this.nomorSlot = nomorSlot.trim().toUpperCase();
        this.statusTerisi = statusTerisi;
    }

    public boolean isKosong() {
        return !statusTerisi;
    }

    public void tandaiTerisi() {
        this.statusTerisi = true;
    }

    public void kosongkan() {
        this.statusTerisi = false;
    }

    public String getNomorSlot() {
        return nomorSlot;
    }
}

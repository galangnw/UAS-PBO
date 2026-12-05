package smartpark.exception;

/**
 * Exception yang dilempar ketika kendaraan dengan plat nomor yang sama masih berstatus AKTIF di area parkir.
 */
public class KendaraanSudahParkirException extends ParkirException {
    public KendaraanSudahParkirException(String pesan) {
        super(pesan);
    }
}

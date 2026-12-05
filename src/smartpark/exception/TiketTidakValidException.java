package smartpark.exception;

/**
 * Exception yang dilempar ketika kode tiket tidak ditemukan di daftar aktif atau sudah selesai.
 */
public class TiketTidakValidException extends ParkirException {
    public TiketTidakValidException(String pesan) {
        super(pesan);
    }
}

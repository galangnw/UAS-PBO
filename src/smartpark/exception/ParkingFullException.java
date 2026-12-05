package smartpark.exception;

/**
 * Exception yang dilempar ketika zona parkir untuk jenis kendaraan tertentu sudah penuh.
 */
public class ParkingFullException extends ParkirException {
    public ParkingFullException(String pesan) {
        super(pesan);
    }
}

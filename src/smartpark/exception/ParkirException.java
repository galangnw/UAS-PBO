package smartpark.exception;

/**
 * Kelas induk untuk seluruh exception khusus pada sistem parkir SmartPark UNSIL.
 */
public class ParkirException extends Exception {
    public ParkirException(String pesan) {
        super(pesan);
    }
}

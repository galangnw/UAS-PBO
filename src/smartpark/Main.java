package smartpark;

import java.io.UncheckedIOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import smartpark.ui.MainFrame;
import smartpark.util.DataAwal;
import smartpark.util.DataAwal.KonteksAplikasi;

/**
 * Titik masuk utama aplikasi desktop SmartPark UNSIL.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Gunakan Look and Feel bawaan jika sistem tidak mendukung
            }

            try {
                KonteksAplikasi konteks = DataAwal.bootstrap();
                MainFrame frame = new MainFrame(konteks);
                frame.setVisible(true);
            } catch (UncheckedIOException e) {
                JOptionPane.showMessageDialog(
                    null,
                    "Gagal terhubung ke database MySQL (localhost:3306).\n"
                        + "Pastikan layanan MySQL pada XAMPP sudah aktif dan driver JDBC tersedia.",
                    "Kesalahan Koneksi Database",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}

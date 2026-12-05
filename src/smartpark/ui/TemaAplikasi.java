package smartpark.ui;

import java.awt.Color;
import java.awt.Font;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Token desain visual (warna, tipografi, dan pemformat) sesuai rancangan Figma SmartPark UNSIL.
 */
public final class TemaAplikasi {
    public static final Locale LOKAL_ID = Locale.of("id", "ID");

    // Palet warna sesuai Figma
    public static final Color BG_HALAMAN = new Color(0xF3, 0xF5, 0xF9);
    public static final Color BG_SIDEBAR = new Color(0x14, 0x35, 0x5F);
    public static final Color PRIMARY = new Color(0x1E, 0x4E, 0x8C);
    public static final Color PRIMARY_HOVER = new Color(0x18, 0x3F, 0x73);
    public static final Color SIDEBAR_USER_BG = new Color(0x1C, 0x44, 0x78);
    public static final Color SIDEBAR_HOVER = new Color(0x19, 0x41, 0x74);

    public static final Color PUTIH = Color.WHITE;
    public static final Color TEKS_UTAMA = new Color(0x1F, 0x29, 0x37);
    public static final Color TEKS_SEKUNDER = new Color(0x6B, 0x72, 0x80);
    public static final Color TEKS_SIDEBAR_SUB = new Color(0x9D, 0xB7, 0xD9);
    public static final Color TEKS_SIDEBAR_MENU = new Color(0xC7, 0xD6, 0xEC);
    public static final Color TEKS_SIDEBAR_BULLET = new Color(0xE5, 0xED, 0xF8);
    public static final Color TEKS_LOGOUT = new Color(0xFC, 0xA5, 0xA5);

    public static final Color BORDER_KARTU = new Color(0xE5, 0xE7, 0xEB);
    public static final Color BORDER_INPUT = new Color(0xD1, 0xD5, 0xDB);
    public static final Color HEADER_TABEL_BG = new Color(0xF3, 0xF4, 0xF6);

    public static final Color BADGE_BIRU_BG = new Color(0xE0, 0xEA, 0xF7);

    public static final Color SUKSES_BG = new Color(0xDC, 0xFC, 0xE7);
    public static final Color SUKSES_WARNA = new Color(0x16, 0xA3, 0x4A);

    public static final Color ERROR_BG = new Color(0xFE, 0xE2, 0xE2);
    public static final Color ERROR_WARNA = new Color(0xDC, 0x26, 0x26);

    public static final Color PERINGATAN_BG = new Color(0xFE, 0xF3, 0xC7);
    public static final Color PERINGATAN_WARNA = new Color(0xB4, 0x53, 0x09);

    // Tipografi
    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_BRAND_BESAR = new Font(FONT_FAMILY, Font.BOLD, 40);
    public static final Font FONT_BRAND_SUB = new Font(FONT_FAMILY, Font.PLAIN, 18);
    public static final Font FONT_BRAND_SIDEBAR = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_JUDUL_TOPBAR = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_JUDUL_LOGIN = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_JUDUL_KARTU = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_ANGKA_BESAR = new Font(FONT_FAMILY, Font.BOLD, 32);
    public static final Font FONT_ANGKA_TAGIHAN = new Font(FONT_FAMILY, Font.BOLD, 36);
    public static final Font FONT_KODE_TIKET = new Font(FONT_FAMILY, Font.BOLD, 26);
    public static final Font FONT_MENU = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_MENU_AKTIF = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_TOMBOL = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_INPUT = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_LABEL = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_KECIL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_KAPITAL_KECIL = new Font(FONT_FAMILY, Font.BOLD, 11);

    private static final DateTimeFormatter FORMAT_TANGGAL_LENGKAP =
        DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", LOKAL_ID);
    private static final DateTimeFormatter FORMAT_TANGGAL =
        DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter FORMAT_WAKTU =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private TemaAplikasi() {
    }

    /**
     * Memformat nominal rupiah tanpa desimal (contoh: Rp 4.000).
     */
    public static String formatRupiah(double nominal) {
        NumberFormat nf = NumberFormat.getIntegerInstance(LOKAL_ID);
        return "Rp " + nf.format(Math.round(nominal));
    }

    /**
     * Memformat tanggal hari ini untuk topbar (contoh: Kamis, 03 Desember 2026).
     */
    public static String formatTanggalTopbar(LocalDate tanggal) {
        String teks = tanggal.format(FORMAT_TANGGAL_LENGKAP);
        if (teks.isEmpty()) {
            return teks;
        }
        return Character.toUpperCase(teks.charAt(0)) + teks.substring(1);
    }

    public static String formatTanggal(LocalDate tanggal) {
        return tanggal.format(FORMAT_TANGGAL);
    }

    public static LocalDate parseTanggal(String teks) {
        return LocalDate.parse(teks.trim(), FORMAT_TANGGAL);
    }

    public static String formatWaktu(LocalDateTime waktu) {
        return (waktu == null) ? "-" : waktu.format(FORMAT_WAKTU);
    }
}

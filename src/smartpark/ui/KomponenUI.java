package smartpark.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Kumpulan komponen Swing kustom dengan sudut membulat agar selaras dengan desain Figma.
 */
public final class KomponenUI {
    private KomponenUI() {
    }

    public enum TipeAlert {
        SUKSES, ERROR, PERINGATAN
    }

    /**
     * Panel dengan latar belakang dan garis tepi membulat.
     */
    public static class PanelBulat extends JPanel {
        private Color warnaLatar;
        private Color warnaBorder;
        private int radius;

        public PanelBulat(Color warnaLatar, Color warnaBorder, int radius) {
            this.warnaLatar = warnaLatar;
            this.warnaBorder = warnaBorder;
            this.radius = radius;
            setOpaque(false);
        }

        public void setWarna(Color warnaLatar, Color warnaBorder) {
            this.warnaLatar = warnaLatar;
            this.warnaBorder = warnaBorder;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (warnaLatar != null) {
                g2.setColor(warnaLatar);
                g2.fillRoundRect(0, 0, w - 1, h - 1, radius * 2, radius * 2);
            }
            if (warnaBorder != null) {
                g2.setColor(warnaBorder);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius * 2, radius * 2);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Tombol membulat bergaya modern (primer atau sekunder).
     */
    public static class TombolBulat extends JButton {
        private Color warnaLatar;
        private Color warnaHover;
        private Color warnaBorder;
        private final int radius;

        public TombolBulat(String teks, Color warnaLatar, Color warnaHover,
                           Color warnaTeks, Color warnaBorder, int radius) {
            super(teks);
            this.warnaLatar = warnaLatar;
            this.warnaHover = warnaHover;
            this.warnaBorder = warnaBorder;
            this.radius = radius;
            setForeground(warnaTeks);
            setFont(TemaAplikasi.FONT_TOMBOL);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 20, 10, 20));
        }

        public void setGaya(Color warnaLatar, Color warnaHover, Color warnaTeks, Color warnaBorder) {
            this.warnaLatar = warnaLatar;
            this.warnaHover = warnaHover;
            this.warnaBorder = warnaBorder;
            setForeground(warnaTeks);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Color bg = getModel().isRollover() && warnaHover != null ? warnaHover : warnaLatar;
            if (bg != null) {
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, w - 1, h - 1, radius * 2, radius * 2);
            }
            if (warnaBorder != null) {
                g2.setColor(warnaBorder);
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius * 2, radius * 2);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Text field dengan tinggi 42px dan border membulat 8px.
     */
    public static class InputBulat extends JTextField {
        public InputBulat() {
            this("");
        }

        public InputBulat(String teksAwal) {
            super(teksAwal);
            setFont(TemaAplikasi.FONT_INPUT);
            setForeground(TemaAplikasi.TEKS_UTAMA);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setPreferredSize(new Dimension(200, 42));
            setMinimumSize(new Dimension(120, 42));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(TemaAplikasi.PUTIH);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(hasFocus() ? TemaAplikasi.PRIMARY : TemaAplikasi.BORDER_INPUT);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Password field dengan tinggi 42px dan border membulat 8px.
     */
    public static class PasswordBulat extends JPasswordField {
        public PasswordBulat() {
            setFont(TemaAplikasi.FONT_INPUT);
            setForeground(TemaAplikasi.TEKS_UTAMA);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setPreferredSize(new Dimension(200, 42));
            setMinimumSize(new Dimension(120, 42));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(TemaAplikasi.PUTIH);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(hasFocus() ? TemaAplikasi.PRIMARY : TemaAplikasi.BORDER_INPUT);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Banner notifikasi (Alert/ok, Alert/err, Alert/warn) sesuai desain Figma.
     */
    public static class BannerPesan extends PanelBulat {
        private final JLabel lblJudul;
        private final JLabel lblIsi;

        public BannerPesan() {
            super(TemaAplikasi.SUKSES_BG, TemaAplikasi.SUKSES_WARNA, 8);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(12, 16, 12, 16));
            lblJudul = new JLabel();
            lblJudul.setFont(TemaAplikasi.FONT_BODY_BOLD);
            lblIsi = new JLabel();
            lblIsi.setFont(TemaAplikasi.FONT_BODY);
            add(lblJudul);
            add(Box.createVerticalStrut(2));
            add(lblIsi);
            setVisible(false);
        }

        public void tampilkan(TipeAlert tipe, String judul, String pesan) {
            Color bg;
            Color warna;
            switch (tipe) {
                case ERROR:
                    bg = TemaAplikasi.ERROR_BG;
                    warna = TemaAplikasi.ERROR_WARNA;
                    break;
                case PERINGATAN:
                    bg = TemaAplikasi.PERINGATAN_BG;
                    warna = TemaAplikasi.PERINGATAN_WARNA;
                    break;
                case SUKSES:
                default:
                    bg = TemaAplikasi.SUKSES_BG;
                    warna = TemaAplikasi.SUKSES_WARNA;
                    break;
            }
            setWarna(bg, warna);
            lblJudul.setForeground(warna);
            lblIsi.setForeground(warna);
            lblJudul.setText(judul);
            lblIsi.setText(pesan);
            setVisible(true);
            revalidate();
            repaint();
        }

        public void sembunyikan() {
            setVisible(false);
        }
    }

    public static PanelBulat buatKartu(int paddingVertikal, int paddingHorizontal) {
        PanelBulat kartu = new PanelBulat(TemaAplikasi.PUTIH, TemaAplikasi.BORDER_KARTU, 12);
        kartu.setBorder(new EmptyBorder(paddingVertikal, paddingHorizontal, paddingVertikal, paddingHorizontal));
        return kartu;
    }

    public static TombolBulat buatTombolPrimer(String teks) {
        TombolBulat btn = new TombolBulat(
            teks, TemaAplikasi.PRIMARY, TemaAplikasi.PRIMARY_HOVER, TemaAplikasi.PUTIH, null, 8
        );
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 42));
        return btn;
    }

    public static TombolBulat buatTombolSekunder(String teks) {
        TombolBulat btn = new TombolBulat(
            teks, TemaAplikasi.PUTIH, TemaAplikasi.HEADER_TABEL_BG,
            TemaAplikasi.TEKS_UTAMA, TemaAplikasi.BORDER_INPUT, 8
        );
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 42));
        return btn;
    }

    public static JLabel buatLabelField(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(TemaAplikasi.FONT_LABEL);
        label.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static JPanel buatGrupField(String labelTeks, Component field) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(buatLabelField(labelTeks));
        panel.add(Box.createVerticalStrut(6));
        if (field instanceof javax.swing.JComponent) {
            ((javax.swing.JComponent) field).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        if (field instanceof JComboBox) {
            field.setPreferredSize(new Dimension(200, 42));
            field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            ((JComboBox<?>) field).setFont(TemaAplikasi.FONT_INPUT);
            ((JComboBox<?>) field).setBackground(TemaAplikasi.PUTIH);
            ((JComboBox<?>) field).setBorder(BorderFactory.createLineBorder(TemaAplikasi.BORDER_INPUT, 1));
        }
        panel.add(field);
        return panel;
    }

    public static JPanel buatBarisDetail(String label, JLabel nilaiLabel) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        JLabel kiri = new JLabel(label);
        kiri.setFont(TemaAplikasi.FONT_BODY);
        kiri.setForeground(TemaAplikasi.TEKS_SEKUNDER);

        nilaiLabel.setFont(TemaAplikasi.FONT_BODY_BOLD);
        nilaiLabel.setForeground(TemaAplikasi.TEKS_UTAMA);

        row.add(kiri, BorderLayout.WEST);
        row.add(nilaiLabel, BorderLayout.EAST);
        return row;
    }

    public static JPanel buatHeaderHalaman(String judul) {
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(TemaAplikasi.PUTIH);
        topbar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, TemaAplikasi.BORDER_KARTU),
            new EmptyBorder(18, 32, 18, 32)
        ));
        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(TemaAplikasi.FONT_JUDUL_TOPBAR);
        lblJudul.setForeground(TemaAplikasi.TEKS_UTAMA);

        JLabel lblTanggal = new JLabel(TemaAplikasi.formatTanggalTopbar(java.time.LocalDate.now()));
        lblTanggal.setFont(TemaAplikasi.FONT_BODY);
        lblTanggal.setForeground(TemaAplikasi.TEKS_SEKUNDER);

        topbar.add(lblJudul, BorderLayout.WEST);
        topbar.add(lblTanggal, BorderLayout.EAST);
        return topbar;
    }

    public static void aturGayaTombolPilihan(TombolBulat btn, boolean aktif) {
        if (aktif) {
            btn.setGaya(TemaAplikasi.PRIMARY, TemaAplikasi.PRIMARY_HOVER, TemaAplikasi.PUTIH, TemaAplikasi.PRIMARY);
        } else {
            btn.setGaya(TemaAplikasi.PUTIH, TemaAplikasi.HEADER_TABEL_BG, TemaAplikasi.TEKS_UTAMA, TemaAplikasi.BORDER_INPUT);
        }
    }

    public static JLabel buatJudulKartu(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(TemaAplikasi.FONT_JUDUL_KARTU);
        lbl.setForeground(TemaAplikasi.TEKS_UTAMA);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    public static Font font(int size, boolean bold) {
        return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size);
    }

    public static void tambahSpasiVertikal(JPanel panel, int tinggi) {
        panel.add(Box.createVerticalStrut(tinggi));
    }

    public static Insets padding(int top, int left, int bottom, int right) {
        return new Insets(top, left, bottom, right);
    }
}

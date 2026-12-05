package smartpark.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import smartpark.model.Pengguna;

/**
 * Layar 1: Halaman Login dengan panel merek di kiri dan kartu form login di kanan.
 */
public class LoginPanel extends JPanel {
    private final List<Pengguna> daftarPengguna;
    private final Consumer<Pengguna> onLoginBerhasil;

    private final KomponenUI.InputBulat txtUsername;
    private final KomponenUI.PasswordBulat txtPassword;
    private final KomponenUI.BannerPesan bannerError;

    public LoginPanel(List<Pengguna> daftarPengguna, Consumer<Pengguna> onLoginBerhasil) {
        this.daftarPengguna = daftarPengguna;
        this.onLoginBerhasil = onLoginBerhasil;
        this.txtUsername = new KomponenUI.InputBulat();
        this.txtPassword = new KomponenUI.PasswordBulat();
        this.bannerError = new KomponenUI.BannerPesan();

        setLayout(new BorderLayout());
        setBackground(TemaAplikasi.BG_HALAMAN);

        add(buatPanelMerek(), BorderLayout.WEST);
        add(buatPanelForm(), BorderLayout.CENTER);
    }

    private JPanel buatPanelMerek() {
        JPanel brandPanel = new JPanel();
        brandPanel.setBackground(TemaAplikasi.BG_SIDEBAR);
        brandPanel.setPreferredSize(new Dimension(640, 800));
        brandPanel.setLayout(new GridBagLayout());

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(new EmptyBorder(64, 64, 64, 64));
        isi.setPreferredSize(new Dimension(640, 320));

        JLabel lblJudul = new JLabel("SmartPark UNSIL");
        lblJudul.setFont(TemaAplikasi.FONT_BRAND_BESAR);
        lblJudul.setForeground(TemaAplikasi.PUTIH);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Sistem Manajemen Parkir Kampus Cerdas");
        lblSub.setFont(TemaAplikasi.FONT_BRAND_SUB);
        lblSub.setForeground(TemaAplikasi.TEKS_SIDEBAR_MENU);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        isi.add(lblJudul);
        isi.add(Box.createVerticalStrut(14));
        isi.add(lblSub);
        isi.add(Box.createVerticalStrut(38));

        String[] poin = {
            "\u2022  Alokasi slot otomatis sesuai jenis kendaraan",
            "\u2022  Tarif progresif dihitung otomatis",
            "\u2022  Pemantauan status slot parkir real-time"
        };
        for (int i = 0; i < poin.length; i++) {
            JLabel lblPoin = new JLabel(poin[i]);
            lblPoin.setFont(KomponenUI.font(15, false));
            lblPoin.setForeground(TemaAplikasi.TEKS_SIDEBAR_BULLET);
            lblPoin.setAlignmentX(Component.LEFT_ALIGNMENT);
            isi.add(lblPoin);
            if (i < poin.length - 1) {
                isi.add(Box.createVerticalStrut(14));
            }
        }

        brandPanel.add(isi);
        return brandPanel;
    }

    private JPanel buatPanelForm() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(TemaAplikasi.BG_HALAMAN);

        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(32, 32);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setPreferredSize(new Dimension(400, 420));

        JLabel lblJudul = new JLabel("Masuk ke Sistem");
        lblJudul.setFont(TemaAplikasi.FONT_JUDUL_LOGIN);
        lblJudul.setForeground(TemaAplikasi.TEKS_UTAMA);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblKet = new JLabel("Gunakan akun Petugas Parkir atau Admin Kampus");
        lblKet.setFont(TemaAplikasi.FONT_BODY);
        lblKet.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        lblKet.setAlignmentX(Component.LEFT_ALIGNMENT);

        KomponenUI.TombolBulat btnLogin = KomponenUI.buatTombolPrimer("Login");
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        ActionListener aksiLogin = e -> prosesLogin();
        btnLogin.addActionListener(aksiLogin);
        txtUsername.addActionListener(aksiLogin);
        txtPassword.addActionListener(aksiLogin);

        JLabel lblFooter = new JLabel("Menu yang tampil mengikuti hak akses akun.");
        lblFooter.setFont(TemaAplikasi.FONT_KECIL);
        lblFooter.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        lblFooter.setAlignmentX(Component.LEFT_ALIGNMENT);

        bannerError.setAlignmentX(Component.LEFT_ALIGNMENT);
        bannerError.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        kartu.add(lblJudul);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(lblKet);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(KomponenUI.buatGrupField("Username", txtUsername));
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(KomponenUI.buatGrupField("Password", txtPassword));
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(btnLogin);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(bannerError);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(lblFooter);

        formPanel.add(kartu);
        return formPanel;
    }

    private void prosesLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        for (Pengguna pengguna : daftarPengguna) {
            if (pengguna.login(username, password)) {
                bannerError.sembunyikan();
                txtPassword.setText("");
                onLoginBerhasil.accept(pengguna);
                return;
            }
        }
        bannerError.tampilkan(
            KomponenUI.TipeAlert.ERROR,
            "Login gagal",
            "Username atau password salah"
        );
    }

    /**
     * Mereset input form saat kembali ke layar login (misalnya setelah logout).
     */
    public void reset() {
        txtUsername.setText("");
        txtPassword.setText("");
        bannerError.sembunyikan();
        txtUsername.requestFocusInWindow();
    }
}

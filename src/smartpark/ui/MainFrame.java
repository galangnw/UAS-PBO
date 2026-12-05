package smartpark.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import smartpark.model.AdminKampus;
import smartpark.model.Pengguna;
import smartpark.model.PetugasParkir;
import smartpark.util.DataAwal.KonteksAplikasi;

/**
 * Jendela utama aplikasi SmartPark UNSIL (1280x800) dengan navigasi sidebar berbasis hak akses.
 */
public class MainFrame extends JFrame {
    private static final String LAYAR_LOGIN = "LOGIN";
    private static final String LAYAR_APP = "APP";

    private static final String MENU_DASHBOARD = "Monitoring Slot";
    private static final String MENU_MASUK = "Kendaraan Masuk";
    private static final String MENU_KELUAR = "Kendaraan Keluar";
    private static final String MENU_PENGATURAN = "Pengaturan Master Parkir";
    private static final String MENU_LAPORAN = "Laporan Transaksi & Pendapatan";

    private final CardLayout rootLayout;
    private final JPanel rootPanel;
    private final CardLayout kontenLayout;
    private final JPanel kontenPanel;

    private final LoginPanel loginPanel;
    private final DashboardPanel dashboardPanel;
    private final KendaraanMasukPanel masukPanel;
    private final KendaraanKeluarPanel keluarPanel;
    private final PengaturanMasterPanel pengaturanPanel;
    private final LaporanTransaksiPanel laporanPanel;

    private final JPanel panelMenuContainer;
    private final JLabel lblUserNama;
    private final JLabel lblUserRole;
    private final Map<String, KomponenUI.TombolBulat> tombolMenuMap;

    public MainFrame(KonteksAplikasi konteks) {
        super("SmartPark UNSIL - Manajemen Parkir Kampus");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        this.rootLayout = new CardLayout();
        this.rootPanel = new JPanel(rootLayout);
        this.kontenLayout = new CardLayout();
        this.kontenPanel = new JPanel(kontenLayout);
        this.tombolMenuMap = new LinkedHashMap<>();

        this.loginPanel = new LoginPanel(konteks.getDaftarPengguna(), this::saatLoginBerhasil);
        this.dashboardPanel = new DashboardPanel(konteks.getParkingService());
        this.masukPanel = new KendaraanMasukPanel(konteks.getParkingService());
        this.keluarPanel = new KendaraanKeluarPanel(konteks.getParkingService());
        this.pengaturanPanel = new PengaturanMasterPanel(
            konteks.getParkingService(),
            konteks.getMasterStorage()
        );
        this.laporanPanel = new LaporanTransaksiPanel(konteks.getLaporanService());

        this.panelMenuContainer = new JPanel();
        this.lblUserNama = new JLabel("-");
        this.lblUserRole = new JLabel("-");

        kontenPanel.add(dashboardPanel, MENU_DASHBOARD);
        kontenPanel.add(masukPanel, MENU_MASUK);
        kontenPanel.add(keluarPanel, MENU_KELUAR);
        kontenPanel.add(pengaturanPanel, MENU_PENGATURAN);
        kontenPanel.add(laporanPanel, MENU_LAPORAN);

        JPanel appShell = new JPanel(new BorderLayout());
        appShell.add(buatSidebar(), BorderLayout.WEST);
        appShell.add(kontenPanel, BorderLayout.CENTER);

        rootPanel.add(loginPanel, LAYAR_LOGIN);
        rootPanel.add(appShell, LAYAR_APP);
        setContentPane(rootPanel);

        rootLayout.show(rootPanel, LAYAR_LOGIN);
    }

    private JPanel buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(TemaAplikasi.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(264, 800));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(28, 18, 24, 18));

        JLabel lblBrand = new JLabel("SmartPark UNSIL");
        lblBrand.setFont(TemaAplikasi.FONT_BRAND_SIDEBAR);
        lblBrand.setForeground(TemaAplikasi.PUTIH);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel("Manajemen Parkir Kampus");
        lblSub.setFont(TemaAplikasi.FONT_KECIL);
        lblSub.setForeground(TemaAplikasi.TEKS_SIDEBAR_SUB);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelMenuContainer.setOpaque(false);
        panelMenuContainer.setLayout(new BoxLayout(panelMenuContainer, BoxLayout.Y_AXIS));
        panelMenuContainer.setAlignmentX(Component.LEFT_ALIGNMENT);

        KomponenUI.PanelBulat kartuUser = new KomponenUI.PanelBulat(TemaAplikasi.SIDEBAR_USER_BG, null, 8);
        kartuUser.setLayout(new BoxLayout(kartuUser, BoxLayout.Y_AXIS));
        kartuUser.setBorder(new EmptyBorder(12, 14, 12, 14));
        kartuUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartuUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        lblUserNama.setFont(TemaAplikasi.FONT_MENU_AKTIF);
        lblUserNama.setForeground(TemaAplikasi.PUTIH);
        lblUserNama.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblUserRole.setFont(TemaAplikasi.FONT_KECIL);
        lblUserRole.setForeground(TemaAplikasi.TEKS_SIDEBAR_SUB);
        lblUserRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        kartuUser.add(lblUserNama);
        kartuUser.add(Box.createVerticalStrut(2));
        kartuUser.add(lblUserRole);

        KomponenUI.TombolBulat btnLogout = new KomponenUI.TombolBulat(
            "Logout", TemaAplikasi.BG_SIDEBAR, TemaAplikasi.SIDEBAR_HOVER, TemaAplikasi.TEKS_LOGOUT, null, 8
        );
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.setBorder(new EmptyBorder(11, 14, 11, 14));
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogout.setFont(TemaAplikasi.FONT_MENU);
        btnLogout.addActionListener(e -> logout());

        sidebar.add(lblBrand);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(lblSub);
        sidebar.add(Box.createVerticalStrut(24));
        sidebar.add(panelMenuContainer);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(kartuUser);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(btnLogout);
        return sidebar;
    }

    private void saatLoginBerhasil(Pengguna pengguna) {
        lblUserNama.setText(pengguna.getNama());
        if (pengguna instanceof PetugasParkir) {
            PetugasParkir petugas = (PetugasParkir) pengguna;
            lblUserRole.setText("Shift " + petugas.getShiftKerja());
            masukPanel.setPetugasAktif(petugas);
        } else if (pengguna instanceof AdminKampus) {
            AdminKampus admin = (AdminKampus) pengguna;
            lblUserRole.setText("Administrator");
            pengaturanPanel.setAdminAktif(admin);
        }

        List<String> menuAkses = pengguna.getMenuAkses();
        bangunMenu(menuAkses);
        if (!menuAkses.isEmpty()) {
            bukaMenu(menuAkses.get(0));
        }
        rootLayout.show(rootPanel, LAYAR_APP);
    }

    private void bangunMenu(List<String> daftarMenu) {
        panelMenuContainer.removeAll();
        tombolMenuMap.clear();

        for (String namaMenu : daftarMenu) {
            tambahItemMenu(namaMenu);
        }

        panelMenuContainer.revalidate();
        panelMenuContainer.repaint();
    }

    private void tambahItemMenu(String namaMenu) {
        KomponenUI.TombolBulat btn = new KomponenUI.TombolBulat(
            namaMenu, TemaAplikasi.BG_SIDEBAR, TemaAplikasi.SIDEBAR_HOVER, TemaAplikasi.TEKS_SIDEBAR_MENU, null, 8
        );
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(11, 12, 11, 12));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(TemaAplikasi.FONT_MENU);
        btn.addActionListener(e -> bukaMenu(namaMenu));

        tombolMenuMap.put(namaMenu, btn);
        panelMenuContainer.add(btn);
        panelMenuContainer.add(Box.createVerticalStrut(6));
    }

    private void bukaMenu(String kunci) {
        for (Map.Entry<String, KomponenUI.TombolBulat> entry : tombolMenuMap.entrySet()) {
            boolean aktif = entry.getKey().equals(kunci);
            KomponenUI.TombolBulat btn = entry.getValue();
            Color bg = aktif ? TemaAplikasi.PRIMARY : TemaAplikasi.BG_SIDEBAR;
            Color hover = aktif ? TemaAplikasi.PRIMARY : TemaAplikasi.SIDEBAR_HOVER;
            Color fg = aktif ? TemaAplikasi.PUTIH : TemaAplikasi.TEKS_SIDEBAR_MENU;
            btn.setGaya(bg, hover, fg, null);
            btn.setFont(aktif ? TemaAplikasi.FONT_MENU_AKTIF : TemaAplikasi.FONT_MENU);
        }

        switch (kunci) {
            case MENU_DASHBOARD:
                dashboardPanel.refresh();
                break;
            case MENU_MASUK:
                masukPanel.reset();
                break;
            case MENU_KELUAR:
                keluarPanel.reset();
                break;
            case MENU_PENGATURAN:
                pengaturanPanel.refresh();
                break;
            case MENU_LAPORAN:
                laporanPanel.refresh();
                break;
            default:
                break;
        }
        kontenLayout.show(kontenPanel, kunci);
    }

    private void logout() {
        masukPanel.setPetugasAktif(null);
        pengaturanPanel.setAdminAktif(null);
        loginPanel.reset();
        rootLayout.show(rootPanel, LAYAR_LOGIN);
    }
}

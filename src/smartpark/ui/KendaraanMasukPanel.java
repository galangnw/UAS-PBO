package smartpark.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.UncheckedIOException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import smartpark.enums.JenisKendaraan;
import smartpark.exception.ParkirException;
import smartpark.exception.ParkingFullException;
import smartpark.model.Kendaraan;
import smartpark.model.Mobil;
import smartpark.model.Motor;
import smartpark.model.PetugasParkir;
import smartpark.model.TiketParkir;
import smartpark.service.ParkingService;

/**
 * Layar 3: Pencatatan Kendaraan Masuk (UC-02).
 */
public class KendaraanMasukPanel extends JPanel {
    private final ParkingService parkingService;
    private PetugasParkir petugasAktif;
    private JenisKendaraan jenisDipilih = JenisKendaraan.MOTOR;

    private final KomponenUI.InputBulat txtPlatNomor;
    private final KomponenUI.TombolBulat btnMotor;
    private final KomponenUI.TombolBulat btnMobil;

    private final KomponenUI.BannerPesan bannerTiket;
    private final JLabel lblKodeTiket;
    private final JLabel lblNomorSlot;
    private final JLabel lblPlatNomor;
    private final JLabel lblJenis;
    private final JLabel lblWaktuMasuk;
    private final JLabel lblStatusTiket;
    private final JPanel panelIsiTiket;
    private final JLabel lblTiketKosong;

    private final KomponenUI.BannerPesan bannerSistem;

    public KendaraanMasukPanel(ParkingService parkingService) {
        this.parkingService = parkingService;
        this.txtPlatNomor = new KomponenUI.InputBulat();
        this.btnMotor = KomponenUI.buatTombolPrimer("Motor");
        this.btnMobil = KomponenUI.buatTombolSekunder("Mobil");

        this.bannerTiket = new KomponenUI.BannerPesan();
        this.lblKodeTiket = new JLabel("-");
        this.lblNomorSlot = new JLabel("-");
        this.lblPlatNomor = new JLabel("-");
        this.lblJenis = new JLabel("-");
        this.lblWaktuMasuk = new JLabel("-");
        this.lblStatusTiket = new JLabel("-");
        this.panelIsiTiket = new JPanel();
        this.lblTiketKosong = new JLabel("Belum ada tiket diterbitkan.");
        this.bannerSistem = new KomponenUI.BannerPesan();

        setLayout(new BorderLayout());
        setBackground(TemaAplikasi.BG_HALAMAN);

        add(KomponenUI.buatHeaderHalaman("Kendaraan Masuk"), BorderLayout.NORTH);

        JPanel konten = new JPanel();
        konten.setBackground(TemaAplikasi.BG_HALAMAN);
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel barisAtas = new JPanel(new GridBagLayout());
        barisAtas.setOpaque(false);
        barisAtas.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 24);
        barisAtas.add(buatKartuForm(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        barisAtas.add(buatKartuHasilTiket(), gbc);

        bannerSistem.setAlignmentX(Component.LEFT_ALIGNMENT);
        bannerSistem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        konten.add(barisAtas);
        konten.add(Box.createVerticalStrut(24));
        konten.add(bannerSistem);

        JScrollPane scroll = new JScrollPane(konten);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(TemaAplikasi.BG_HALAMAN);
        add(scroll, BorderLayout.CENTER);

        pilihJenis(JenisKendaraan.MOTOR);
        tampilkanStateKosong();
    }

    public void setPetugasAktif(PetugasParkir petugas) {
        this.petugasAktif = petugas;
    }

    public void reset() {
        txtPlatNomor.setText("");
        pilihJenis(JenisKendaraan.MOTOR);
        bannerSistem.sembunyikan();
        tampilkanStateKosong();
    }

    private JPanel buatKartuForm() {
        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(22, 24);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));

        JLabel lblJudul = KomponenUI.buatJudulKartu("Input Kendaraan");

        JPanel panelJenis = new JPanel();
        panelJenis.setOpaque(false);
        panelJenis.setLayout(new BoxLayout(panelJenis, BoxLayout.Y_AXIS));
        panelJenis.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelJenis.add(KomponenUI.buatLabelField("Jenis Kendaraan"));
        panelJenis.add(Box.createVerticalStrut(6));

        JPanel gridOpsi = new JPanel(new GridLayout(1, 2, 10, 0));
        gridOpsi.setOpaque(false);
        gridOpsi.setAlignmentX(Component.LEFT_ALIGNMENT);
        gridOpsi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnMotor.addActionListener(e -> pilihJenis(JenisKendaraan.MOTOR));
        btnMobil.addActionListener(e -> pilihJenis(JenisKendaraan.MOBIL));
        gridOpsi.add(btnMotor);
        gridOpsi.add(btnMobil);
        panelJenis.add(gridOpsi);

        JPanel barisTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barisTombol.setOpaque(false);
        barisTombol.setAlignmentX(Component.LEFT_ALIGNMENT);
        KomponenUI.TombolBulat btnProses = KomponenUI.buatTombolPrimer("Proses Masuk");
        KomponenUI.TombolBulat btnBatal = KomponenUI.buatTombolSekunder("Batal");
        btnProses.addActionListener(e -> prosesMasuk());
        btnBatal.addActionListener(e -> reset());
        txtPlatNomor.addActionListener(e -> prosesMasuk());
        barisTombol.add(btnProses);
        barisTombol.add(btnBatal);

        kartu.add(lblJudul);
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(KomponenUI.buatGrupField("Plat Nomor", txtPlatNomor));
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(panelJenis);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(barisTombol);
        return kartu;
    }

    private JPanel buatKartuHasilTiket() {
        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(22, 24);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setPreferredSize(new Dimension(360, 342));

        lblTiketKosong.setFont(TemaAplikasi.FONT_BODY);
        lblTiketKosong.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        lblTiketKosong.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelIsiTiket.setOpaque(false);
        panelIsiTiket.setLayout(new BoxLayout(panelIsiTiket, BoxLayout.Y_AXIS));
        panelIsiTiket.setAlignmentX(Component.LEFT_ALIGNMENT);

        bannerTiket.setAlignmentX(Component.LEFT_ALIGNMENT);
        bannerTiket.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel lblLabelKode = new JLabel("KODE TIKET");
        lblLabelKode.setFont(TemaAplikasi.FONT_KAPITAL_KECIL);
        lblLabelKode.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        lblLabelKode.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblKodeTiket.setFont(TemaAplikasi.FONT_KODE_TIKET);
        lblKodeTiket.setForeground(TemaAplikasi.PRIMARY);
        lblKodeTiket.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelIsiTiket.add(bannerTiket);
        panelIsiTiket.add(Box.createVerticalStrut(14));
        panelIsiTiket.add(lblLabelKode);
        panelIsiTiket.add(Box.createVerticalStrut(6));
        panelIsiTiket.add(lblKodeTiket);
        panelIsiTiket.add(Box.createVerticalStrut(14));
        panelIsiTiket.add(KomponenUI.buatBarisDetail("Nomor Slot", lblNomorSlot));
        panelIsiTiket.add(Box.createVerticalStrut(10));
        panelIsiTiket.add(KomponenUI.buatBarisDetail("Plat Nomor", lblPlatNomor));
        panelIsiTiket.add(Box.createVerticalStrut(10));
        panelIsiTiket.add(KomponenUI.buatBarisDetail("Jenis", lblJenis));
        panelIsiTiket.add(Box.createVerticalStrut(10));
        panelIsiTiket.add(KomponenUI.buatBarisDetail("Waktu Masuk", lblWaktuMasuk));
        panelIsiTiket.add(Box.createVerticalStrut(10));
        panelIsiTiket.add(KomponenUI.buatBarisDetail("Status", lblStatusTiket));

        kartu.add(lblTiketKosong);
        kartu.add(panelIsiTiket);
        return kartu;
    }

    private void pilihJenis(JenisKendaraan jenis) {
        this.jenisDipilih = jenis;
        KomponenUI.aturGayaTombolPilihan(btnMotor, jenis == JenisKendaraan.MOTOR);
        KomponenUI.aturGayaTombolPilihan(btnMobil, jenis == JenisKendaraan.MOBIL);
    }

    private void tampilkanStateKosong() {
        lblTiketKosong.setVisible(true);
        panelIsiTiket.setVisible(false);
    }

    private void tampilkanTiket(TiketParkir tiket) {
        lblTiketKosong.setVisible(false);
        panelIsiTiket.setVisible(true);
        bannerTiket.tampilkan(
            KomponenUI.TipeAlert.SUKSES,
            "Kendaraan berhasil dicatat",
            "Berikan kode tiket kepada pengendara."
        );
        lblKodeTiket.setText(tiket.getKodeTiket());
        lblNomorSlot.setText(tiket.getSlot().getNomorSlot());
        lblPlatNomor.setText(tiket.getKendaraan().getPlatNomor());
        lblJenis.setText(tiket.getKendaraan().getJenis() == JenisKendaraan.MOTOR ? "Motor" : "Mobil");
        lblWaktuMasuk.setText(TemaAplikasi.formatWaktu(tiket.getWaktuMasuk()));
        lblStatusTiket.setText(tiket.getStatusTiket().name());
        lblStatusTiket.setForeground(TemaAplikasi.SUKSES_WARNA);
    }

    private void prosesMasuk() {
        bannerSistem.sembunyikan();
        try {
            if (petugasAktif == null) {
                throw new IllegalStateException("Sesi petugas parkir tidak valid");
            }
            String plat = txtPlatNomor.getText();
            Kendaraan kendaraan = (jenisDipilih == JenisKendaraan.MOTOR)
                ? new Motor(plat)
                : new Mobil(plat);

            TiketParkir tiket = parkingService.kendaraanMasuk(kendaraan, petugasAktif);
            tampilkanTiket(tiket);
            txtPlatNomor.setText("");
        } catch (ParkirException e) {
            tampilkanStateKosong();
            boolean penuh = e instanceof ParkingFullException;
            bannerSistem.tampilkan(
                penuh ? KomponenUI.TipeAlert.PERINGATAN : KomponenUI.TipeAlert.ERROR,
                penuh ? "Area parkir penuh" : "Validasi gagal",
                e.getMessage()
            );
        } catch (IllegalArgumentException e) {
            tampilkanStateKosong();
            bannerSistem.tampilkan(KomponenUI.TipeAlert.ERROR, "Input tidak valid", e.getMessage());
        } catch (UncheckedIOException e) {
            tampilkanStateKosong();
            bannerSistem.tampilkan(
                KomponenUI.TipeAlert.ERROR,
                "Kesalahan penyimpanan",
                "Gagal mengakses penyimpanan data"
            );
        }
    }
}

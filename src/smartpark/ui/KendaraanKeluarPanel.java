package smartpark.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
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
import smartpark.model.TarifProgresif;
import smartpark.model.TiketParkir;
import smartpark.service.ParkingService;

/**
 * Layar 4: Pencatatan Kendaraan Keluar dan Pembayaran Dua Tahap (UC-05).
 */
public class KendaraanKeluarPanel extends JPanel {
    private final ParkingService parkingService;
    private TiketParkir tiketSedangDiproses;

    private final KomponenUI.InputBulat txtCari;
    private final JLabel lblPlatNomor;
    private final JLabel lblJenis;
    private final JLabel lblSlot;
    private final JLabel lblWaktuMasuk;
    private final JLabel lblWaktuKeluar;
    private final JLabel lblDurasi;

    private final JLabel lblTotalBiaya;
    private final JLabel lblRincianTarif;
    private final KomponenUI.TombolBulat btnSelesaikan;
    private final KomponenUI.BannerPesan bannerSistem;

    public KendaraanKeluarPanel(ParkingService parkingService) {
        this.parkingService = parkingService;
        this.txtCari = new KomponenUI.InputBulat();
        this.lblPlatNomor = new JLabel("-");
        this.lblJenis = new JLabel("-");
        this.lblSlot = new JLabel("-");
        this.lblWaktuMasuk = new JLabel("-");
        this.lblWaktuKeluar = new JLabel("-");
        this.lblDurasi = new JLabel("-");
        this.lblTotalBiaya = new JLabel("Rp 0");
        this.lblRincianTarif = new JLabel("Cari tiket aktif untuk menghitung biaya parkir.");
        this.btnSelesaikan = KomponenUI.buatTombolPrimer("Selesaikan Transaksi");
        this.bannerSistem = new KomponenUI.BannerPesan();

        setLayout(new BorderLayout());
        setBackground(TemaAplikasi.BG_HALAMAN);

        add(KomponenUI.buatHeaderHalaman("Kendaraan Keluar"), BorderLayout.NORTH);

        JPanel konten = new JPanel();
        konten.setBackground(TemaAplikasi.BG_HALAMAN);
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel barisDetail = new JPanel(new GridBagLayout());
        barisDetail.setOpaque(false);
        barisDetail.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 24);
        barisDetail.add(buatKartuDetail(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        barisDetail.add(buatKartuPembayaran(), gbc);

        bannerSistem.setAlignmentX(Component.LEFT_ALIGNMENT);
        bannerSistem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        konten.add(buatKartuPencarian());
        konten.add(Box.createVerticalStrut(24));
        konten.add(barisDetail);
        konten.add(Box.createVerticalStrut(24));
        konten.add(bannerSistem);

        JScrollPane scroll = new JScrollPane(konten);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(TemaAplikasi.BG_HALAMAN);
        add(scroll, BorderLayout.CENTER);

        resetTampilan();
    }

    public void reset() {
        txtCari.setText("");
        bannerSistem.sembunyikan();
        resetTampilan();
    }

    private JPanel buatKartuPencarian() {
        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(22, 24);
        kartu.setLayout(new BorderLayout(12, 0));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        JPanel field = KomponenUI.buatGrupField("Kode Tiket / Plat Nomor", txtCari);
        KomponenUI.TombolBulat btnCari = KomponenUI.buatTombolPrimer("Cari");
        btnCari.setPreferredSize(new Dimension(92, 42));
        btnCari.addActionListener(e -> cariTiket());
        txtCari.addActionListener(e -> cariTiket());

        JPanel wrapperTombol = new JPanel(new BorderLayout());
        wrapperTombol.setOpaque(false);
        wrapperTombol.setBorder(new EmptyBorder(21, 0, 0, 0));
        wrapperTombol.add(btnCari, BorderLayout.SOUTH);

        kartu.add(field, BorderLayout.CENTER);
        kartu.add(wrapperTombol, BorderLayout.EAST);
        return kartu;
    }

    private JPanel buatKartuDetail() {
        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(22, 24);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));

        kartu.add(KomponenUI.buatJudulKartu("Detail Transaksi"));
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(KomponenUI.buatBarisDetail("Plat Nomor", lblPlatNomor));
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(KomponenUI.buatBarisDetail("Jenis Kendaraan", lblJenis));
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(KomponenUI.buatBarisDetail("Slot", lblSlot));
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(KomponenUI.buatBarisDetail("Waktu Masuk", lblWaktuMasuk));
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(KomponenUI.buatBarisDetail("Waktu Keluar", lblWaktuKeluar));
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(KomponenUI.buatBarisDetail("Durasi", lblDurasi));
        return kartu;
    }

    private JPanel buatKartuPembayaran() {
        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(22, 24);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setPreferredSize(new Dimension(340, 266));

        JLabel lblJudul = new JLabel("TOTAL BIAYA");
        lblJudul.setFont(TemaAplikasi.FONT_KAPITAL_KECIL);
        lblJudul.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTotalBiaya.setFont(TemaAplikasi.FONT_ANGKA_TAGIHAN);
        lblTotalBiaya.setForeground(TemaAplikasi.PRIMARY);
        lblTotalBiaya.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblRincianTarif.setFont(TemaAplikasi.FONT_KECIL);
        lblRincianTarif.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        lblRincianTarif.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnSelesaikan.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSelesaikan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSelesaikan.addActionListener(e -> selesaikanTransaksi());

        KomponenUI.TombolBulat btnBatal = KomponenUI.buatTombolSekunder("Batal");
        btnBatal.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnBatal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnBatal.addActionListener(e -> reset());

        kartu.add(lblJudul);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(lblTotalBiaya);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(lblRincianTarif);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(btnSelesaikan);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(btnBatal);
        return kartu;
    }

    private void cariTiket() {
        bannerSistem.sembunyikan();
        String query = txtCari.getText().trim();
        try {
            TiketParkir byPlat = parkingService.cariTiketAktifByPlat(query);
            String kodeTiket = (byPlat != null) ? byPlat.getKodeTiket() : query;
            TiketParkir tiket = parkingService.kendaraanKeluar(kodeTiket);
            tampilkanDetail(tiket);
        } catch (ParkirException e) {
            resetTampilan();
            bannerSistem.tampilkan(KomponenUI.TipeAlert.ERROR, "Data tidak ditemukan", e.getMessage());
        } catch (IllegalArgumentException e) {
            resetTampilan();
            bannerSistem.tampilkan(KomponenUI.TipeAlert.ERROR, "Input tidak valid", e.getMessage());
        }
    }

    private void selesaikanTransaksi() {
        if (tiketSedangDiproses == null) {
            return;
        }
        bannerSistem.sembunyikan();
        try {
            String kode = tiketSedangDiproses.getKodeTiket();
            String slot = tiketSedangDiproses.getSlot().getNomorSlot();
            parkingService.konfirmasiPembayaran(kode);
            txtCari.setText("");
            resetTampilan();
            bannerSistem.tampilkan(
                KomponenUI.TipeAlert.SUKSES,
                "Transaksi berhasil",
                "Pembayaran tiket " + kode + " dikonfirmasi dan slot " + slot + " telah dikosongkan."
            );
        } catch (ParkirException e) {
            resetTampilan();
            bannerSistem.tampilkan(KomponenUI.TipeAlert.ERROR, "Data tidak ditemukan", e.getMessage());
        } catch (UncheckedIOException e) {
            bannerSistem.tampilkan(
                KomponenUI.TipeAlert.ERROR,
                "Kesalahan penyimpanan",
                "Gagal mengakses penyimpanan data"
            );
        }
    }

    private void tampilkanDetail(TiketParkir tiket) {
        this.tiketSedangDiproses = tiket;
        JenisKendaraan jenis = tiket.getKendaraan().getJenis();
        String namaJenis = (jenis == JenisKendaraan.MOTOR) ? "Motor" : "Mobil";

        lblPlatNomor.setText(tiket.getKendaraan().getPlatNomor());
        lblJenis.setText(namaJenis);
        lblSlot.setText(tiket.getSlot().getNomorSlot());
        lblWaktuMasuk.setText(TemaAplikasi.formatWaktu(tiket.getWaktuMasuk()));
        lblWaktuKeluar.setText(TemaAplikasi.formatWaktu(tiket.getWaktuKeluar()));
        lblDurasi.setText(tiket.getDurasiJam() + " jam (dibulatkan ke atas)");
        lblTotalBiaya.setText(TemaAplikasi.formatRupiah(tiket.getTotalBiaya()));

        TarifProgresif tarif = cariTarif(jenis);
        if (tarif != null) {
            int jamBerikutnya = Math.max(0, tiket.getDurasiJam() - 1);
            lblRincianTarif.setText(String.format(
                "%s: %s jam pertama + %d \u00d7 %s",
                namaJenis,
                TemaAplikasi.formatRupiah(tarif.getTarifJamPertama()),
                jamBerikutnya,
                TemaAplikasi.formatRupiah(tarif.getTarifJamBerikutnya())
            ));
        }
        btnSelesaikan.setEnabled(true);
    }

    private TarifProgresif cariTarif(JenisKendaraan jenis) {
        for (TarifProgresif t : parkingService.getDaftarTarif()) {
            if (t.getJenisKendaraan() == jenis) {
                return t;
            }
        }
        return null;
    }

    private void resetTampilan() {
        this.tiketSedangDiproses = null;
        lblPlatNomor.setText("-");
        lblJenis.setText("-");
        lblSlot.setText("-");
        lblWaktuMasuk.setText("-");
        lblWaktuKeluar.setText("-");
        lblDurasi.setText("-");
        lblTotalBiaya.setText("Rp 0");
        lblRincianTarif.setText("Cari tiket aktif untuk menghitung biaya parkir.");
        btnSelesaikan.setEnabled(false);
    }
}

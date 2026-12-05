package smartpark.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.UncheckedIOException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import smartpark.enums.JenisKendaraan;
import smartpark.model.AdminKampus;
import smartpark.model.TarifProgresif;
import smartpark.model.ZonaParkir;
import smartpark.service.ParkingService;
import smartpark.storage.DatabasePenyimpananMaster;

/**
 * Layar 5: Pengaturan Master Parkir untuk Admin Kampus (UC-08, UC-09).
 */
public class PengaturanMasterPanel extends JPanel {
    private final ParkingService parkingService;
    private final DatabasePenyimpananMaster masterStorage;
    private AdminKampus adminAktif;

    private final JComboBox<OpsiZona> cbZona;
    private final JLabel lblKapasitasSaatIni;
    private final JLabel lblSlotTerisi;
    private final KomponenUI.InputBulat txtKapasitasBaru;

    private final JComboBox<OpsiTarif> cbTarif;
    private final KomponenUI.InputBulat txtTarifJamPertama;
    private final KomponenUI.InputBulat txtTarifJamBerikutnya;

    private final KomponenUI.BannerPesan bannerSistem;
    private boolean sedangMemuat = false;

    public PengaturanMasterPanel(ParkingService parkingService) {
        this(parkingService, null);
    }

    public PengaturanMasterPanel(ParkingService parkingService, DatabasePenyimpananMaster masterStorage) {
        this.parkingService = parkingService;
        this.masterStorage = masterStorage;
        this.cbZona = new JComboBox<>();
        this.lblKapasitasSaatIni = new JLabel("0 slot");
        this.lblSlotTerisi = new JLabel("0 slot");
        this.txtKapasitasBaru = new KomponenUI.InputBulat();

        this.cbTarif = new JComboBox<>();
        this.txtTarifJamPertama = new KomponenUI.InputBulat();
        this.txtTarifJamBerikutnya = new KomponenUI.InputBulat();
        this.bannerSistem = new KomponenUI.BannerPesan();

        setLayout(new BorderLayout());
        setBackground(TemaAplikasi.BG_HALAMAN);

        add(KomponenUI.buatHeaderHalaman("Pengaturan Master Parkir"), BorderLayout.NORTH);

        JPanel konten = new JPanel();
        konten.setBackground(TemaAplikasi.BG_HALAMAN);
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel duaKolom = new JPanel(new GridLayout(1, 2, 24, 0));
        duaKolom.setOpaque(false);
        duaKolom.setAlignmentX(Component.LEFT_ALIGNMENT);
        duaKolom.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));

        duaKolom.add(buatKartuKapasitas());
        duaKolom.add(buatKartuTarif());

        bannerSistem.setAlignmentX(Component.LEFT_ALIGNMENT);
        bannerSistem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        konten.add(duaKolom);
        konten.add(Box.createVerticalStrut(24));
        konten.add(bannerSistem);

        JScrollPane scroll = new JScrollPane(konten);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(TemaAplikasi.BG_HALAMAN);
        add(scroll, BorderLayout.CENTER);
    }

    public void setAdminAktif(AdminKampus admin) {
        this.adminAktif = admin;
    }

    /**
     * Memuat ulang daftar zona dan tarif terkini saat layar dibuka.
     */
    public void refresh() {
        sedangMemuat = true;
        try {
            int idxZona = cbZona.getSelectedIndex();
            cbZona.removeAllItems();
            for (ZonaParkir z : parkingService.getStatusSlot()) {
                cbZona.addItem(new OpsiZona(z));
            }
            if (cbZona.getItemCount() > 0) {
                cbZona.setSelectedIndex(Math.max(0, Math.min(idxZona, cbZona.getItemCount() - 1)));
            }

            int idxTarif = cbTarif.getSelectedIndex();
            cbTarif.removeAllItems();
            for (TarifProgresif t : parkingService.getDaftarTarif()) {
                cbTarif.addItem(new OpsiTarif(t));
            }
            if (cbTarif.getItemCount() > 0) {
                cbTarif.setSelectedIndex(Math.max(0, Math.min(idxTarif, cbTarif.getItemCount() - 1)));
            }
        } finally {
            sedangMemuat = false;
        }
        perbaruiDetailZona();
        perbaruiDetailTarif();
        bannerSistem.sembunyikan();
    }

    private JPanel buatKartuKapasitas() {
        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(22, 24);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));

        cbZona.addActionListener(e -> {
            if (!sedangMemuat) {
                perbaruiDetailZona();
            }
        });

        JLabel lblHint = new JLabel("Tidak boleh negatif dan tidak boleh kurang dari jumlah slot terisi.");
        lblHint.setFont(TemaAplikasi.FONT_KECIL);
        lblHint.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        lblHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        KomponenUI.TombolBulat btnSimpan = KomponenUI.buatTombolPrimer("Simpan Perubahan");
        btnSimpan.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSimpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSimpan.addActionListener(e -> simpanKapasitas());

        kartu.add(KomponenUI.buatJudulKartu("Kapasitas Zona"));
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(KomponenUI.buatGrupField("Zona", cbZona));
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(KomponenUI.buatBarisDetail("Kapasitas saat ini", lblKapasitasSaatIni));
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(KomponenUI.buatBarisDetail("Slot sedang terisi", lblSlotTerisi));
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(KomponenUI.buatGrupField("Kapasitas Baru", txtKapasitasBaru));
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(lblHint);
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(btnSimpan);
        return kartu;
    }

    private JPanel buatKartuTarif() {
        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(22, 24);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));

        cbTarif.addActionListener(e -> {
            if (!sedangMemuat) {
                perbaruiDetailTarif();
            }
        });

        JLabel lblHint = new JLabel("Biaya = tarif jam pertama + (durasi \u2212 1) \u00d7 tarif jam berikutnya.");
        lblHint.setFont(TemaAplikasi.FONT_KECIL);
        lblHint.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        lblHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        KomponenUI.TombolBulat btnSimpan = KomponenUI.buatTombolPrimer("Simpan Perubahan");
        btnSimpan.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSimpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSimpan.addActionListener(e -> simpanTarif());

        kartu.add(KomponenUI.buatJudulKartu("Tarif Progresif"));
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(KomponenUI.buatGrupField("Jenis Kendaraan", cbTarif));
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(KomponenUI.buatGrupField("Tarif Jam Pertama (Rp)", txtTarifJamPertama));
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(KomponenUI.buatGrupField("Tarif Jam Berikutnya (Rp)", txtTarifJamBerikutnya));
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(lblHint);
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(btnSimpan);
        return kartu;
    }

    private void perbaruiDetailZona() {
        OpsiZona opsi = (OpsiZona) cbZona.getSelectedItem();
        if (opsi == null) {
            return;
        }
        ZonaParkir z = opsi.zona;
        lblKapasitasSaatIni.setText(z.getKapasitasMaksimal() + " slot");
        lblSlotTerisi.setText(z.hitungSlotTerisi() + " slot");
        txtKapasitasBaru.setText(String.valueOf(z.getKapasitasMaksimal()));
    }

    private void perbaruiDetailTarif() {
        OpsiTarif opsi = (OpsiTarif) cbTarif.getSelectedItem();
        if (opsi == null) {
            return;
        }
        TarifProgresif t = opsi.tarif;
        txtTarifJamPertama.setText(String.valueOf(Math.round(t.getTarifJamPertama())));
        txtTarifJamBerikutnya.setText(String.valueOf(Math.round(t.getTarifJamBerikutnya())));
    }

    private void simpanKapasitas() {
        bannerSistem.sembunyikan();
        OpsiZona opsi = (OpsiZona) cbZona.getSelectedItem();
        if (opsi == null || adminAktif == null) {
            return;
        }
        try {
            int kapasitasBaru = Integer.parseInt(txtKapasitasBaru.getText().trim());
            adminAktif.ubahKapasitas(opsi.zona, kapasitasBaru);
            if (masterStorage != null) {
                masterStorage.simpanZonaDanSlot(opsi.zona);
            }
            perbaruiDetailZona();
            bannerSistem.tampilkan(
                KomponenUI.TipeAlert.SUKSES,
                "Perubahan tersimpan",
                "Kapasitas " + opsi.zona.getNamaZona() + " berhasil diperbarui menjadi " + kapasitasBaru + " slot."
            );
        } catch (NumberFormatException e) {
            bannerSistem.tampilkan(
                KomponenUI.TipeAlert.ERROR,
                "Perubahan ditolak",
                "Kapasitas baru harus berupa angka bulat yang valid."
            );
        } catch (IllegalArgumentException e) {
            bannerSistem.tampilkan(KomponenUI.TipeAlert.ERROR, "Perubahan ditolak", e.getMessage());
        } catch (UncheckedIOException e) {
            bannerSistem.tampilkan(
                KomponenUI.TipeAlert.ERROR,
                "Kesalahan penyimpanan",
                "Gagal mengakses penyimpanan data"
            );
        }
    }

    private void simpanTarif() {
        bannerSistem.sembunyikan();
        OpsiTarif opsi = (OpsiTarif) cbTarif.getSelectedItem();
        if (opsi == null || adminAktif == null) {
            return;
        }
        try {
            double jamPertama = Double.parseDouble(txtTarifJamPertama.getText().trim());
            double jamBerikutnya = Double.parseDouble(txtTarifJamBerikutnya.getText().trim());
            adminAktif.ubahTarif(opsi.tarif, jamPertama, jamBerikutnya);
            if (masterStorage != null) {
                masterStorage.simpanTarif(opsi.tarif);
            }
            perbaruiDetailTarif();
            bannerSistem.tampilkan(
                KomponenUI.TipeAlert.SUKSES,
                "Perubahan tersimpan",
                "Konfigurasi baru langsung berlaku pada transaksi berikutnya."
            );
        } catch (NumberFormatException e) {
            bannerSistem.tampilkan(
                KomponenUI.TipeAlert.ERROR,
                "Perubahan ditolak",
                "Nominal tarif harus berupa angka yang valid."
            );
        } catch (IllegalArgumentException e) {
            bannerSistem.tampilkan(KomponenUI.TipeAlert.ERROR, "Perubahan ditolak", e.getMessage());
        } catch (UncheckedIOException e) {
            bannerSistem.tampilkan(
                KomponenUI.TipeAlert.ERROR,
                "Kesalahan penyimpanan",
                "Gagal mengakses penyimpanan data"
            );
        }
    }

    private static final class OpsiZona {
        private final ZonaParkir zona;

        private OpsiZona(ZonaParkir zona) {
            this.zona = zona;
        }

        @Override
        public String toString() {
            return zona.getNamaZona();
        }
    }

    private static final class OpsiTarif {
        private final TarifProgresif tarif;

        private OpsiTarif(TarifProgresif tarif) {
            this.tarif = tarif;
        }

        @Override
        public String toString() {
            return tarif.getJenisKendaraan() == JenisKendaraan.MOTOR ? "Motor" : "Mobil";
        }
    }
}

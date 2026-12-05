package smartpark.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import smartpark.model.SlotParkir;
import smartpark.model.ZonaParkir;
import smartpark.service.ParkingService;

/**
 * Layar 2: Dashboard Monitoring Slot real-time per zona.
 */
public class DashboardPanel extends JPanel {
    private final ParkingService parkingService;

    private final JLabel lblTotalSlot;
    private final JLabel lblSlotTerisi;
    private final JLabel lblSlotTersedia;
    private final JPanel panelDaftarZona;

    public DashboardPanel(ParkingService parkingService) {
        this.parkingService = parkingService;
        this.lblTotalSlot = new JLabel("0");
        this.lblSlotTerisi = new JLabel("0");
        this.lblSlotTersedia = new JLabel("0");
        this.panelDaftarZona = new JPanel();

        setLayout(new BorderLayout());
        setBackground(TemaAplikasi.BG_HALAMAN);

        add(KomponenUI.buatHeaderHalaman("Dashboard Monitoring Slot"), BorderLayout.NORTH);

        JPanel konten = new JPanel();
        konten.setBackground(TemaAplikasi.BG_HALAMAN);
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel barisRingkasan = new JPanel(new GridLayout(1, 3, 16, 0));
        barisRingkasan.setOpaque(false);
        barisRingkasan.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisRingkasan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));

        barisRingkasan.add(buatKartuStatistik("Total Slot", lblTotalSlot, TemaAplikasi.TEKS_UTAMA));
        barisRingkasan.add(buatKartuStatistik("Slot Terisi", lblSlotTerisi, TemaAplikasi.ERROR_WARNA));
        barisRingkasan.add(buatKartuStatistik("Slot Tersedia", lblSlotTersedia, TemaAplikasi.SUKSES_WARNA));

        panelDaftarZona.setOpaque(false);
        panelDaftarZona.setLayout(new BoxLayout(panelDaftarZona, BoxLayout.Y_AXIS));
        panelDaftarZona.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLegenda = new JLabel("Hijau = slot kosong   |   Merah = slot terisi");
        lblLegenda.setFont(TemaAplikasi.FONT_KECIL);
        lblLegenda.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        lblLegenda.setAlignmentX(Component.LEFT_ALIGNMENT);

        konten.add(barisRingkasan);
        konten.add(Box.createVerticalStrut(24));
        konten.add(panelDaftarZona);
        konten.add(Box.createVerticalStrut(8));
        konten.add(lblLegenda);

        JScrollPane scroll = new JScrollPane(konten);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(TemaAplikasi.BG_HALAMAN);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buatKartuStatistik(String judul, JLabel nilaiLabel, Color warnaAngka) {
        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(18, 20);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(TemaAplikasi.FONT_BODY_BOLD);
        lblJudul.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        lblJudul.setAlignmentX(Component.LEFT_ALIGNMENT);

        nilaiLabel.setFont(TemaAplikasi.FONT_ANGKA_BESAR);
        nilaiLabel.setForeground(warnaAngka);
        nilaiLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        kartu.add(lblJudul);
        kartu.add(Box.createVerticalStrut(6));
        kartu.add(nilaiLabel);
        return kartu;
    }

    /**
     * Memperbarui seluruh ringkasan slot dan peta slot per zona dari ParkingService.
     */
    public void refresh() {
        List<ZonaParkir> daftarZona = parkingService.getStatusSlot();
        int total = 0;
        int terisi = 0;

        panelDaftarZona.removeAll();
        for (ZonaParkir zona : daftarZona) {
            int kapasitas = zona.getDaftarSlot().size();
            int zonaTerisi = zona.hitungSlotTerisi();
            total += kapasitas;
            terisi += zonaTerisi;

            panelDaftarZona.add(buatKartuZona(zona));
            panelDaftarZona.add(Box.createVerticalStrut(20));
        }

        int tersedia = Math.max(0, total - terisi);
        lblTotalSlot.setText(String.valueOf(total));
        lblSlotTerisi.setText(String.valueOf(terisi));
        lblSlotTersedia.setText(String.valueOf(tersedia));

        panelDaftarZona.revalidate();
        panelDaftarZona.repaint();
    }

    private JPanel buatKartuZona(ZonaParkir zona) {
        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(22, 24);
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 600));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel lblNama = new JLabel(zona.getNamaZona());
        lblNama.setFont(TemaAplikasi.FONT_JUDUL_KARTU);
        lblNama.setForeground(TemaAplikasi.TEKS_UTAMA);

        boolean penuh = zona.isPenuh();
        int terisi = zona.hitungSlotTerisi();
        int kapasitas = zona.getDaftarSlot().size();
        String teksBadge = penuh
            ? String.format("PENUH  %d / %d", terisi, kapasitas)
            : String.format("Terisi %d / %d", terisi, kapasitas);

        KomponenUI.PanelBulat badge = new KomponenUI.PanelBulat(
            penuh ? TemaAplikasi.ERROR_BG : TemaAplikasi.BADGE_BIRU_BG,
            null,
            12
        );
        badge.setLayout(new BorderLayout());
        badge.setBorder(new EmptyBorder(4, 12, 4, 12));
        JLabel lblBadge = new JLabel(teksBadge);
        lblBadge.setFont(TemaAplikasi.FONT_LABEL);
        lblBadge.setForeground(penuh ? TemaAplikasi.ERROR_WARNA : TemaAplikasi.PRIMARY);
        badge.add(lblBadge, BorderLayout.CENTER);

        header.add(lblNama, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);

        List<SlotParkir> slots = zona.getDaftarSlot();
        int kolom = slots.size() <= 5 ? Math.max(1, slots.size()) : 10;
        int baris = Math.max(1, (int) Math.ceil(slots.size() / (double) kolom));
        int tinggiGrid = baris * 64 + Math.max(0, baris - 1) * 10;

        JPanel gridSlot = new JPanel(new GridLayout(0, kolom, 10, 10));
        gridSlot.setOpaque(false);
        gridSlot.setAlignmentX(Component.LEFT_ALIGNMENT);
        gridSlot.setPreferredSize(new Dimension(800, tinggiGrid));
        gridSlot.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggiGrid));

        for (SlotParkir slot : slots) {
            gridSlot.add(buatKartuSlot(slot));
        }

        kartu.add(header);
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(gridSlot);
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88 + tinggiGrid));
        return kartu;
    }

    private JPanel buatKartuSlot(SlotParkir slot) {
        boolean kosong = slot.isKosong();
        Color bg = kosong ? TemaAplikasi.SUKSES_BG : TemaAplikasi.ERROR_BG;
        Color border = kosong ? TemaAplikasi.SUKSES_WARNA : TemaAplikasi.ERROR_WARNA;

        KomponenUI.PanelBulat tile = new KomponenUI.PanelBulat(bg, border, 8);
        tile.setLayout(new GridLayout(2, 1, 0, 2));
        tile.setBorder(new EmptyBorder(10, 6, 10, 6));
        tile.setPreferredSize(new Dimension(80, 64));

        JLabel lblNomor = new JLabel(slot.getNomorSlot(), SwingConstants.CENTER);
        lblNomor.setFont(TemaAplikasi.FONT_BODY_BOLD);
        lblNomor.setForeground(TemaAplikasi.TEKS_UTAMA);

        JLabel lblStatus = new JLabel(kosong ? "Kosong" : "Terisi", SwingConstants.CENTER);
        lblStatus.setFont(KomponenUI.font(11, true));
        lblStatus.setForeground(border);

        tile.add(lblNomor);
        tile.add(lblStatus);
        return tile;
    }
}

package smartpark.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import smartpark.enums.JenisKendaraan;
import smartpark.model.TiketParkir;
import smartpark.service.LaporanService;

/**
 * Layar 6: Laporan Transaksi dan Pendapatan berdasarkan rentang tanggal.
 */
public class LaporanTransaksiPanel extends JPanel {
    private final LaporanService laporanService;

    private final KomponenUI.InputBulat txtDariTanggal;
    private final KomponenUI.InputBulat txtSampaiTanggal;
    private final JLabel lblTotalPendapatan;
    private final JLabel lblJumlahTransaksi;
    private final DefaultTableModel tableModel;
    private final KomponenUI.BannerPesan bannerError;

    public LaporanTransaksiPanel(LaporanService laporanService) {
        this.laporanService = laporanService;
        LocalDate hariIni = LocalDate.now();
        this.txtDariTanggal = new KomponenUI.InputBulat(TemaAplikasi.formatTanggal(hariIni.withDayOfMonth(1)));
        this.txtSampaiTanggal = new KomponenUI.InputBulat(TemaAplikasi.formatTanggal(hariIni));
        this.lblTotalPendapatan = new JLabel("Rp 0");
        this.lblJumlahTransaksi = new JLabel("0");
        this.bannerError = new KomponenUI.BannerPesan();

        String[] kolom = {"Kode Tiket", "Plat Nomor", "Jenis", "Slot", "Durasi", "Biaya"};
        this.tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        setLayout(new BorderLayout());
        setBackground(TemaAplikasi.BG_HALAMAN);

        add(KomponenUI.buatHeaderHalaman("Laporan Transaksi dan Pendapatan"), BorderLayout.NORTH);

        JPanel konten = new JPanel();
        konten.setBackground(TemaAplikasi.BG_HALAMAN);
        konten.setLayout(new BoxLayout(konten, BoxLayout.Y_AXIS));
        konten.setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel barisStat = new JPanel(new GridLayout(1, 2, 16, 0));
        barisStat.setOpaque(false);
        barisStat.setAlignmentX(Component.LEFT_ALIGNMENT);
        barisStat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));
        barisStat.add(buatKartuStat("Total Pendapatan", lblTotalPendapatan, TemaAplikasi.PRIMARY));
        barisStat.add(buatKartuStat("Jumlah Transaksi", lblJumlahTransaksi, TemaAplikasi.TEKS_UTAMA));

        bannerError.setAlignmentX(Component.LEFT_ALIGNMENT);
        bannerError.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        konten.add(buatKartuFilter());
        konten.add(Box.createVerticalStrut(24));
        konten.add(barisStat);
        konten.add(Box.createVerticalStrut(24));
        konten.add(buatKartuTabel());
        konten.add(Box.createVerticalStrut(16));
        konten.add(bannerError);

        JScrollPane scroll = new JScrollPane(konten);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(TemaAplikasi.BG_HALAMAN);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buatKartuFilter() {
        KomponenUI.PanelBulat kartu = KomponenUI.buatKartu(22, 24);
        kartu.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 0));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        txtDariTanggal.setPreferredSize(new Dimension(200, 42));
        txtSampaiTanggal.setPreferredSize(new Dimension(200, 42));

        JPanel fDari = KomponenUI.buatGrupField("Dari Tanggal", txtDariTanggal);
        JPanel fSampai = KomponenUI.buatGrupField("Sampai Tanggal", txtSampaiTanggal);

        KomponenUI.TombolBulat btnTampilkan = KomponenUI.buatTombolPrimer("Tampilkan");
        btnTampilkan.setPreferredSize(new Dimension(120, 42));
        btnTampilkan.addActionListener(e -> refresh());

        JPanel wrapTombol = new JPanel(new BorderLayout());
        wrapTombol.setOpaque(false);
        wrapTombol.setBorder(new EmptyBorder(21, 0, 0, 0));
        wrapTombol.add(btnTampilkan, BorderLayout.SOUTH);

        kartu.add(fDari);
        kartu.add(fSampai);
        kartu.add(wrapTombol);
        return kartu;
    }

    private JPanel buatKartuStat(String judul, JLabel nilaiLabel, Color warnaAngka) {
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

    private JPanel buatKartuTabel() {
        KomponenUI.PanelBulat kartu = new KomponenUI.PanelBulat(TemaAplikasi.PUTIH, TemaAplikasi.BORDER_KARTU, 12);
        kartu.setLayout(new BorderLayout());
        kartu.setBorder(new EmptyBorder(1, 1, 1, 1));
        kartu.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTable tabel = new JTable(tableModel);
        tabel.setFont(TemaAplikasi.FONT_BODY);
        tabel.setForeground(TemaAplikasi.TEKS_UTAMA);
        tabel.setBackground(TemaAplikasi.PUTIH);
        tabel.setRowHeight(44);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(TemaAplikasi.BORDER_KARTU);
        tabel.setFillsViewportHeight(true);
        tabel.setRowSelectionAllowed(false);

        JTableHeader header = tabel.getTableHeader();
        header.setBackground(TemaAplikasi.HEADER_TABEL_BG);
        header.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        header.setFont(TemaAplikasi.FONT_BODY_BOLD);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, TemaAplikasi.BORDER_KARTU));

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(TemaAplikasi.HEADER_TABEL_BG);
        headerRenderer.setForeground(TemaAplikasi.TEKS_SEKUNDER);
        headerRenderer.setFont(TemaAplikasi.FONT_BODY_BOLD);
        headerRenderer.setBorder(new EmptyBorder(0, 20, 0, 12));
        headerRenderer.setHorizontalAlignment(SwingConstants.LEFT);
        header.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBorder(new EmptyBorder(0, 20, 0, 12));
        cellRenderer.setForeground(TemaAplikasi.TEKS_UTAMA);
        cellRenderer.setBackground(TemaAplikasi.PUTIH);
        tabel.setDefaultRenderer(Object.class, cellRenderer);

        TableColumnModel cm = tabel.getColumnModel();
        cm.getColumn(0).setPreferredWidth(200);
        cm.getColumn(1).setPreferredWidth(150);
        cm.getColumn(2).setPreferredWidth(110);
        cm.getColumn(3).setPreferredWidth(90);
        cm.getColumn(4).setPreferredWidth(110);
        cm.getColumn(5).setPreferredWidth(180);

        JScrollPane scrollTabel = new JScrollPane(tabel);
        scrollTabel.setColumnHeaderView(tabel.getTableHeader());
        scrollTabel.setBorder(null);
        scrollTabel.setPreferredSize(new Dimension(0, 280));
        scrollTabel.getViewport().setBackground(TemaAplikasi.PUTIH);

        kartu.add(scrollTabel, BorderLayout.CENTER);
        return kartu;
    }

    /**
     * Memuat ulang daftar transaksi dan total pendapatan berdasarkan filter tanggal.
     */
    public void refresh() {
        bannerError.sembunyikan();
        try {
            LocalDate dari = TemaAplikasi.parseTanggal(txtDariTanggal.getText());
            LocalDate sampai = TemaAplikasi.parseTanggal(txtSampaiTanggal.getText());

            List<TiketParkir> daftar = laporanService.daftarTransaksi(dari, sampai);
            double total = laporanService.totalPendapatan(dari, sampai);

            tableModel.setRowCount(0);
            for (TiketParkir t : daftar) {
                tableModel.addRow(new Object[]{
                    t.getKodeTiket(),
                    t.getKendaraan().getPlatNomor(),
                    t.getKendaraan().getJenis() == JenisKendaraan.MOTOR ? "Motor" : "Mobil",
                    t.getSlot().getNomorSlot(),
                    t.getDurasiJam() + " jam",
                    TemaAplikasi.formatRupiah(t.getTotalBiaya())
                });
            }

            lblTotalPendapatan.setText(TemaAplikasi.formatRupiah(total));
            lblJumlahTransaksi.setText(String.valueOf(daftar.size()));
        } catch (DateTimeParseException e) {
            bannerError.tampilkan(
                KomponenUI.TipeAlert.ERROR,
                "Format tanggal tidak valid",
                "Gunakan format tanggal dd-MM-yyyy (contoh: 03-12-2026)."
            );
        } catch (IllegalArgumentException e) {
            bannerError.tampilkan(KomponenUI.TipeAlert.ERROR, "Rentang tanggal tidak valid", e.getMessage());
        } catch (UncheckedIOException e) {
            bannerError.tampilkan(
                KomponenUI.TipeAlert.ERROR,
                "Kesalahan penyimpanan",
                "Gagal mengakses penyimpanan data"
            );
        }
    }
}

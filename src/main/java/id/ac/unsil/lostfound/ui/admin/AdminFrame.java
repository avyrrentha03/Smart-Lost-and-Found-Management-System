package id.ac.unsil.lostfound.ui.admin;

import id.ac.unsil.lostfound.AppContext;
import id.ac.unsil.lostfound.model.*;
import id.ac.unsil.lostfound.service.FilterAdmin;
import id.ac.unsil.lostfound.ui.UiUtil;
import id.ac.unsil.lostfound.verification.HasilVerifikasi;
import java.awt.*;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Jendela admin: penerimaan, verifikasi & serah terima, semua laporan, notifikasi, log, konfigurasi & akun. */
public class AdminFrame extends JFrame {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private final Admin admin;
    private final AppContext ctx = AppContext.get();

    // penerimaan
    private final DefaultTableModel mTerima = model("ID", "Kode", "Barang", "Kategori", "Penemu", "Kontak", "Waktu ditemukan", "Status");
    private final JTable tTerima = new JTable(mTerima);
    private final JTextField lokasiSimpan = new JTextField("Pos Barang Temuan", 18);
    // pencocokan
    private final DefaultTableModel mCocok = model("ID", "Hilang", "Temuan", "Barang", "Skor", "Label", "Status", "Via", "Barang di pos");
    private final JTable tCocok = new JTable(mCocok);
    private final JTextArea rincian = UiUtil.area(4, 60);
    private List<Pencocokan> daftarCocok = new ArrayList<>();
    // laporan
    private final DefaultTableModel mLap = model("ID", "Kode", "Jenis", "Status", "Nama", "NIM/NIP", "Kontak", "Barang", "Kategori", "Ciri khusus", "No. seri", "Lokasi", "Waktu");
    private final JTable tLap = new JTable(mLap);
    private final JTextField cariLap = new JTextField(14);
    private final JComboBox<String> jenisLap = new JComboBox<>(new String[]{"(Semua)", "KEHILANGAN", "PENEMUAN"});
    private final JComboBox<Object> statusLap = new JComboBox<>();
    private List<Laporan> daftarLap = new ArrayList<>();
    // notifikasi, log
    private final DefaultTableModel mNotif = model("Waktu", "Tipe", "Judul", "Pesan");
    private final DefaultTableModel mLog = model("Waktu", "Peran", "Pelaku", "Aksi", "Entitas", "ID", "Detail");
    private final JTextField logDari = new JTextField(9), logSampai = new JTextField(9), logAksi = new JTextField(12);
    // konfigurasi, akun
    private final DefaultTableModel mKonf = model("Kunci", "Nilai");
    private final JTable tKonf = new JTable(mKonf);
    private final DefaultTableModel mAdmin = model("ID", "Nama", "Username", "Aktif");
    private final JTable tAdmin = new JTable(mAdmin);

    public AdminFrame(Admin admin, Runnable saatKeluar) {
        super("SLFMS - Admin: " + admin.getNama());
        this.admin = admin;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { saatKeluar.run(); }
        });
        statusLap.addItem("(Semua)");
        for (StatusLaporan s : StatusLaporan.values()) statusLap.addItem(s);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Penerimaan Barang", panelTerima());
        tab.addTab("Verifikasi & Serah Terima", panelCocok());
        tab.addTab("Semua Laporan", panelLaporan());
        tab.addTab("Notifikasi", panelNotif());
        tab.addTab("Log", panelLog());
        tab.addTab("Konfigurasi & Akun", panelKonfigurasi());
        tab.addChangeListener(e -> segarkan(tab.getSelectedIndex()));
        add(tab);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(UiUtil.tombol("Keluar (Logout)", this::dispose));
        add(bawah, BorderLayout.SOUTH);
        setSize(1150, 700);
        setLocationRelativeTo(null);
        segarkan(0);
    }

    private static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
    }

    private void segarkan(int idx) {
        switch (idx) {
            case 0: muatTerima(); break;
            case 1: muatCocok(); break;
            case 2: muatLaporan(); break;
            case 3: muatNotif(); break;
            case 4: muatLog(); break;
            default: muatKonfigurasi();
        }
    }

    private int pilihan(JTable t, DefaultTableModel m) {
        int v = t.getSelectedRow();
        if (v < 0) { UiUtil.info(this, "Pilih satu baris terlebih dahulu."); return -1; }
        return t.convertRowIndexToModel(v);
    }

    // ---------- 1. penerimaan ----------
    private JPanel panelTerima() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        tTerima.setAutoCreateRowSorter(true);
        p.add(new JScrollPane(tTerima), BorderLayout.CENTER);
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.add(new JLabel("Lokasi simpan:")); b.add(lokasiSimpan);
        b.add(UiUtil.tombol("Konfirmasi Penerimaan", () -> {
            int r = pilihan(tTerima, mTerima); if (r < 0) return;
            int id = (Integer) mTerima.getValueAt(r, 0);
            UiUtil.kerja(this, () -> { ctx.laporan().konfirmasiPenerimaan(id, admin, lokasiSimpan.getText()); return null; },
                (Object x) -> { UiUtil.info(this, "Penerimaan dikonfirmasi; pencocokan otomatis dijalankan."); muatTerima(); });
        }));
        b.add(UiUtil.tombol("Jalankan Pencocokan Semua", () -> UiUtil.kerja(this, () -> ctx.matching().jalankanSemua(admin),
            (Integer n) -> UiUtil.info(this, n + " kandidat baru terbentuk."))));
        b.add(UiUtil.tombol("Proses Kedaluwarsa", () -> UiUtil.kerja(this, () -> ctx.laporan().prosesKedaluwarsa(admin),
            (Integer n) -> UiUtil.info(this, n + " laporan penemuan ditutup (kedaluwarsa)."))));
        b.add(UiUtil.tombol("Muat Ulang", this::muatTerima));
        p.add(b, BorderLayout.SOUTH);
        return p;
    }

    private void muatTerima() {
        UiUtil.kerja(this, () -> ctx.laporan().penemuanBelumDiterima(admin), (List<LaporanPenemuan> d) -> {
            mTerima.setRowCount(0);
            for (LaporanPenemuan t : d)
                mTerima.addRow(new Object[]{t.getId(), t.getKode(), t.getBarang().getNama(), t.getBarang().getKategori(),
                        t.getPihak().getNama(), t.getPihak().getKontak(), t.getWaktuKejadian().format(FMT), t.getStatus()});
        });
    }

    // ---------- 2. verifikasi & serah terima ----------
    private JPanel panelCocok() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        tCocok.setAutoCreateRowSorter(true);
        tCocok.getSelectionModel().addListSelectionListener(e -> {
            int v = tCocok.getSelectedRow();
            if (e.getValueIsAdjusting() || v < 0) return;
            Pencocokan c = daftarCocok.get(tCocok.convertRowIndexToModel(v));
            StringBuilder sb = new StringBuilder("Rincian skor: ");
            for (Map.Entry<String, Double> en : c.getRincian().entrySet()) sb.append(en.getKey()).append("=").append(en.getValue()).append("  ");
            sb.append("\nCatatan: ").append(c.getCatatan() == null ? "-" : c.getCatatan());
            sb.append("\nPelapor: ").append(c.getHilang().getPihak().getNama()).append(" / ").append(c.getHilang().getPihak().getKontak())
              .append(" (").append(c.getHilang().getPihak().getIdentitas()).append(")");
            sb.append("\nPenemu: ").append(c.getTemuan().getPihak().getNama()).append(" / ").append(c.getTemuan().getPihak().getKontak());
            sb.append("\nBukti wajib diperiksa: ").append(c.getHilang().getBarang().isBerharga() ? "YA (barang berharga)" : "tidak (identitas saja)");
            rincian.setText(sb.toString());
        });
        rincian.setEditable(false);
        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tCocok), new JScrollPane(rincian));
        sp.setResizeWeight(0.8);
        p.add(sp, BorderLayout.CENTER);
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.add(UiUtil.tombol("Verifikasi di Pos", this::verifikasiPos));
        b.add(UiUtil.tombol("Verifikasi Manual", this::verifikasiManual));
        b.add(UiUtil.tombol("Serah Terima", this::serahTerima));
        b.add(UiUtil.tombol("Tolak Serah Terima", this::tolakSerahTerima));
        b.add(UiUtil.tombol("Muat Ulang", this::muatCocok));
        p.add(b, BorderLayout.SOUTH);
        return p;
    }

    private void muatCocok() {
        UiUtil.kerja(this, () -> ctx.matching().daftarAdmin(admin, StatusPencocokan.KANDIDAT, StatusPencocokan.TERVERIFIKASI), (List<Pencocokan> d) -> {
            daftarCocok = d;
            mCocok.setRowCount(0);
            for (Pencocokan c : d)
                mCocok.addRow(new Object[]{c.getId(), c.getHilang().getKode(), c.getTemuan().getKode(), c.getHilang().getBarang().getNama(),
                        c.getSkor(), c.getLabel(), c.getStatus(), c.getDiverifikasiVia() == null ? "-" : c.getDiverifikasiVia(),
                        c.getTemuan().isBarangDiterima() ? "ya" : "belum"});
            rincian.setText("");
        });
    }

    private Pencocokan cocokTerpilih() {
        int r = pilihan(tCocok, mCocok);
        return r < 0 ? null : daftarCocok.get(r);
    }

    private void verifikasiPos() {
        Pencocokan c = cocokTerpilih(); if (c == null) return;
        UiUtil.kerja(this, () -> ctx.verifikasi().pertanyaanUntukPencocokan(admin, c.getId()), (List<String> qs) -> {
            JPanel f = new JPanel(new GridLayout(0, 1, 4, 4));
            List<JTextField> jw = new ArrayList<>();
            f.add(new JLabel("Isi jawaban sesuai pemeriksaan barang fisik / keterangan penemu:"));
            for (String q : qs) { f.add(new JLabel(q)); JTextField t = new JTextField(28); jw.add(t); f.add(t); }
            if (JOptionPane.showConfirmDialog(this, f, "Verifikasi di Pos", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            List<String> jawaban = new ArrayList<>();
            for (JTextField t : jw) jawaban.add(t.getText());
            UiUtil.kerja(this, () -> ctx.verifikasi().verifikasiDiPos(c.getId(), admin, jawaban), (HasilVerifikasi h) -> {
                UiUtil.info(this, h.isLolos() ? "Verifikasi lolos. Pencocokan TERVERIFIKASI; lanjutkan ke serah terima." :
                        "Jawaban belum sesuai. Anda dapat melakukan Verifikasi Manual dengan catatan.");
                muatCocok();
            });
        });
    }

    private void verifikasiManual() {
        Pencocokan c = cocokTerpilih(); if (c == null) return;
        JTextField cat = new JTextField(30);
        Object[] pilihan = {"Setujui", "Tolak", "Batal"};
        int k = JOptionPane.showOptionDialog(this, new Object[]{"Catatan keputusan (wajib):", cat}, "Verifikasi Manual",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, pilihan, pilihan[2]);
        if (k != 0 && k != 1) return;
        boolean setuju = k == 0;
        UiUtil.kerja(this, () -> { ctx.verifikasi().verifikasiManual(c.getId(), admin, setuju, cat.getText()); return null; },
            (Object x) -> { UiUtil.info(this, setuju ? "Disetujui (TERVERIFIKASI)." : "Ditolak."); muatCocok(); });
    }

    private void serahTerima() {
        Pencocokan c = cocokTerpilih(); if (c == null) return;
        JPasswordField pin = new JPasswordField(10);
        JCheckBox bukti = new JCheckBox("Identitas pelapor (KTM/NIM)" + (c.getHilang().getBarang().isBerharga() ? " dan bukti kepemilikan" : "") + " sudah diperiksa");
        JTextField cat = new JTextField(24);
        if (JOptionPane.showConfirmDialog(this, new Object[]{"PIN yang disebutkan pelapor:", pin, bukti, "Catatan:", cat},
                "Serah Terima " + c.getHilang().getKode(), JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String p = new String(pin.getPassword());
        UiUtil.kerja(this, () -> { ctx.serahTerima().selesaikan(c.getId(), admin, p, bukti.isSelected(), cat.getText()); return null; },
            (Object x) -> { UiUtil.info(this, "Serah terima selesai. Kedua laporan ditutup (DIKEMBALIKAN)."); muatCocok(); });
    }

    private void tolakSerahTerima() {
        Pencocokan c = cocokTerpilih(); if (c == null) return;
        String cat = JOptionPane.showInputDialog(this, "Alasan penolakan (wajib):");
        if (cat == null) return;
        UiUtil.kerja(this, () -> { ctx.serahTerima().tolak(c.getId(), admin, cat); return null; },
            (Object x) -> { UiUtil.info(this, "Serah terima ditolak."); muatCocok(); });
    }

    // ---------- 3. semua laporan ----------
    private JPanel panelLaporan() {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT));
        f.add(new JLabel("Cari:")); f.add(cariLap); f.add(jenisLap); f.add(statusLap);
        f.add(UiUtil.tombol("Terapkan", this::muatLaporan));
        f.add(UiUtil.tombol("Ekspor CSV", this::ekspor));
        f.add(UiUtil.tombol("Buka Kunci Verifikasi", this::bukaKunci));
        p.add(f, BorderLayout.NORTH);
        tLap.setAutoCreateRowSorter(true);
        p.add(new JScrollPane(tLap), BorderLayout.CENTER);
        return p;
    }

    private void muatLaporan() {
        FilterAdmin f = new FilterAdmin(cariLap.getText(), jenisLap.getSelectedIndex() == 0 ? null : (String) jenisLap.getSelectedItem(),
                statusLap.getSelectedItem() instanceof StatusLaporan ? (StatusLaporan) statusLap.getSelectedItem() : null);
        UiUtil.kerja(this, () -> ctx.laporan().cariSemua(f, admin), (List<Laporan> d) -> {
            daftarLap = d;
            mLap.setRowCount(0);
            for (Laporan l : d) {
                Barang b = l.getBarang();
                mLap.addRow(new Object[]{l.getId(), l.getKode(), l.getJenis(), l.getStatus(), l.getPihak().getNama(),
                        l.getPihak().getIdentitas(), l.getPihak().getKontak(), b.getNama(), b.getKategori(), b.getCiriKhusus(),
                        b.getNomorSeri(), l.getLokasi().getNama(), l.getWaktuKejadian().format(FMT)});
            }
        });
    }

    private void ekspor() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laporan_slfms.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File tujuan = fc.getSelectedFile();
        List<Laporan> data = new ArrayList<>(daftarLap);
        UiUtil.kerja(this, () -> { ctx.ekspor().eksporLaporan(admin, data, tujuan); return null; },
            (Object x) -> UiUtil.info(this, data.size() + " baris diekspor ke " + tujuan.getAbsolutePath()));
    }

    private void bukaKunci() {
        int r = pilihan(tLap, mLap); if (r < 0) return;
        int id = (Integer) mLap.getValueAt(r, 0);
        UiUtil.kerja(this, () -> { ctx.verifikasi().bukaKunci(admin, id); return null; },
            (Object x) -> { UiUtil.info(this, "Kunci verifikasi dibuka dan percobaan direset."); muatLaporan(); });
    }

    // ---------- 4. notifikasi ----------
    private JPanel panelNotif() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JScrollPane(new JTable(mNotif)), BorderLayout.CENTER);
        p.add(UiUtil.tombol("Muat Ulang", this::muatNotif), BorderLayout.SOUTH);
        return p;
    }

    private void muatNotif() {
        UiUtil.kerja(this, () -> ctx.notifikasi().daftarAdmin(admin), (List<Notifikasi> d) -> {
            mNotif.setRowCount(0);
            for (Notifikasi n : d) mNotif.addRow(new Object[]{n.getWaktu().format(FMT), n.getTipe(), n.getJudul(), n.getPesan()});
        });
    }

    // ---------- 5. log ----------
    private JPanel panelLog() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel f = new JPanel(new FlowLayout(FlowLayout.LEFT));
        f.add(new JLabel("Dari (yyyy-MM-dd):")); f.add(logDari);
        f.add(new JLabel("Sampai:")); f.add(logSampai);
        f.add(new JLabel("Aksi:")); f.add(logAksi);
        f.add(UiUtil.tombol("Terapkan", this::muatLog));
        p.add(f, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(mLog)), BorderLayout.CENTER);
        return p;
    }

    private void muatLog() {
        java.time.LocalDate dari, sampai;
        try { dari = UiUtil.parseTanggal(logDari.getText()); sampai = UiUtil.parseTanggal(logSampai.getText()); }
        catch (RuntimeException e) { UiUtil.galat(this, e); return; }
        UiUtil.kerja(this, () -> ctx.log().cari(admin, dari, sampai, logAksi.getText()), (List<LogAktivitas> d) -> {
            mLog.setRowCount(0);
            for (LogAktivitas l : d)
                mLog.addRow(new Object[]{l.getWaktu() == null ? "" : l.getWaktu().format(FMT), l.getPeran(), l.getPelaku(), l.getAksi(),
                        l.getEntitas(), l.getEntitasId(), l.getDetail()});
        });
    }

    // ---------- 6. konfigurasi & akun ----------
    private JPanel panelKonfigurasi() {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 8));
        JPanel atas = new JPanel(new BorderLayout());
        atas.setBorder(BorderFactory.createTitledBorder("Konfigurasi aturan bisnis (BR-11)"));
        atas.add(new JScrollPane(tKonf), BorderLayout.CENTER);
        atas.add(UiUtil.tombol("Ubah Nilai Terpilih", () -> {
            int r = pilihan(tKonf, mKonf); if (r < 0) return;
            String kunci = (String) mKonf.getValueAt(r, 0);
            String baru = JOptionPane.showInputDialog(this, "Nilai baru untuk " + kunci + ":", mKonf.getValueAt(r, 1));
            if (baru == null) return;
            UiUtil.kerja(this, () -> { ctx.konfigurasi().simpan(admin, kunci, baru); return null; }, (Object x) -> muatKonfigurasi());
        }), BorderLayout.SOUTH);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createTitledBorder("Akun admin"));
        bawah.add(new JScrollPane(tAdmin), BorderLayout.CENTER);
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT));
        b.add(UiUtil.tombol("Tambah Admin", () -> {
            JTextField n = new JTextField(16), u = new JTextField(16); JPasswordField s = new JPasswordField(16);
            if (JOptionPane.showConfirmDialog(this, new Object[]{"Nama:", n, "Username:", u, "Sandi (min. 6):", s}, "Admin Baru",
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            String sandi = new String(s.getPassword());
            UiUtil.kerja(this, () -> { ctx.auth().buatAdmin(admin, n.getText(), u.getText(), sandi); return null; }, (Object x) -> muatKonfigurasi());
        }));
        b.add(UiUtil.tombol("Aktif/Nonaktif", () -> {
            int r = pilihan(tAdmin, mAdmin); if (r < 0) return;
            int id = (Integer) mAdmin.getValueAt(r, 0);
            boolean aktif = (Boolean) mAdmin.getValueAt(r, 3);
            UiUtil.kerja(this, () -> { ctx.auth().ubahAktif(admin, id, !aktif); return null; }, (Object x) -> muatKonfigurasi());
        }));
        bawah.add(b, BorderLayout.SOUTH);
        p.add(atas);
        p.add(bawah);
        return p;
    }

    private void muatKonfigurasi() {
        UiUtil.kerja(this, () -> new Object[]{ctx.konfigurasi().semua(admin), ctx.auth().daftarAdmin(admin)}, (Object[] r) -> {
            @SuppressWarnings("unchecked") Map<String, String> k = (Map<String, String>) r[0];
            @SuppressWarnings("unchecked") List<Admin> a = (List<Admin>) r[1];
            mKonf.setRowCount(0);
            for (Map.Entry<String, String> e : k.entrySet()) mKonf.addRow(new Object[]{e.getKey(), e.getValue()});
            mAdmin.setRowCount(0);
            for (Admin x : a) mAdmin.addRow(new Object[]{x.getId(), x.getNama(), x.getUsername(), x.isAktif()});
        });
    }
}

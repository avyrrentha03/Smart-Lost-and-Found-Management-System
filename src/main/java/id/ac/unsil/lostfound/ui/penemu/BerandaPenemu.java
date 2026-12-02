package id.ac.unsil.lostfound.ui.penemu;

import id.ac.unsil.lostfound.AppContext;
import id.ac.unsil.lostfound.model.KategoriBarang;
import id.ac.unsil.lostfound.model.Lokasi;
import id.ac.unsil.lostfound.model.WarnaBarang;
import id.ac.unsil.lostfound.service.FilterPublik;
import id.ac.unsil.lostfound.ui.UiUtil;
import java.awt.*;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** UC-03: beranda daftar laporan kehilangan (data publik saja, BR-12). */
public class BerandaPenemu extends JPanel {
    private static final String[] KOLOM = {"Kode", "Barang", "Kategori", "Warna", "Merek", "Lokasi", "Waktu hilang", "Status"};
    private static final String SEMUA = "(Semua)";

    private final Runnable kembali;
    private final Runnable keFormBaru;
    private final JTextField kata = new JTextField(14);
    private final JComboBox<Object> kategori = new JComboBox<>();
    private final JComboBox<Object> warna = new JComboBox<>();
    private final JComboBox<Object> lokasi = new JComboBox<>();
    private final JTextField tanggal = new JTextField(9);
    private final DefaultTableModel model = new DefaultTableModel(KOLOM, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tabel = new JTable(model);
    private final JTextArea detail = UiUtil.area(8, 28);
    private final JButton tombolVerifikasi = new JButton("Ini Barang yang Saya Temukan");
    private List<Map<String, String>> data = List.of();

    public BerandaPenemu(Runnable kembali, Runnable keFormBaru) {
        super(new BorderLayout(0, 6));
        this.kembali = kembali;
        this.keFormBaru = keFormBaru;
        JLabel judul = new JLabel("  Daftar Laporan Kehilangan");
        judul.setFont(UiUtil.JUDUL);
        judul.setBorder(BorderFactory.createEmptyBorder(10, 8, 0, 8));

        kategori.addItem(SEMUA);
        for (KategoriBarang k : KategoriBarang.values()) kategori.addItem(k);
        warna.addItem(SEMUA);
        for (WarnaBarang w : WarnaBarang.values()) warna.addItem(w);
        lokasi.addItem(SEMUA);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        filter.add(new JLabel("Cari:")); filter.add(kata);
        filter.add(new JLabel("Kategori:")); filter.add(kategori);
        filter.add(new JLabel("Warna:")); filter.add(warna);
        filter.add(new JLabel("Lokasi:")); filter.add(lokasi);
        filter.add(new JLabel("Hilang s.d. (yyyy-MM-dd):")); filter.add(tanggal);
        filter.add(UiUtil.tombol("Cari", this::muat));
        filter.add(UiUtil.tombol("Reset", () -> { kata.setText(""); kategori.setSelectedIndex(0); warna.setSelectedIndex(0);
            lokasi.setSelectedIndex(0); tanggal.setText(""); muat(); }));
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(judul, BorderLayout.NORTH);
        atas.add(filter, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
        tabel.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) tampilDetail(); });
        detail.setEditable(false);
        JPanel kanan = new JPanel(new BorderLayout());
        kanan.setBorder(BorderFactory.createTitledBorder("Detail (data publik)"));
        kanan.add(new JScrollPane(detail), BorderLayout.CENTER);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(tabel), kanan);
        split.setResizeWeight(0.72);
        add(split, BorderLayout.CENTER);

        tombolVerifikasi.setEnabled(false);
        tombolVerifikasi.addActionListener(e -> verifikasi());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(UiUtil.tombol("Kembali", kembali));
        bawah.add(UiUtil.tombol("Lapor Penemuan Baru", keFormBaru));
        bawah.add(tombolVerifikasi);
        add(bawah, BorderLayout.SOUTH);
    }

    /** Dipanggil setiap beranda ini ditampilkan. */
    public void muat() {
        FilterPublik f;
        try {
            f = new FilterPublik(kata.getText(),
                    kategori.getSelectedItem() instanceof KategoriBarang ? (KategoriBarang) kategori.getSelectedItem() : null,
                    warna.getSelectedItem() instanceof WarnaBarang ? (WarnaBarang) warna.getSelectedItem() : null,
                    lokasi.getSelectedItem() instanceof Lokasi ? ((Lokasi) lokasi.getSelectedItem()).getId() : null,
                    UiUtil.parseTanggal(tanggal.getText()));
        } catch (RuntimeException e) {
            UiUtil.galat(this, e);
            return;
        }
        UiUtil.kerja(this, () -> new Object[]{AppContext.get().laporan().daftarPublikKehilangan(f), AppContext.get().laporan().daftarLokasi()},
            (Object[] r) -> {
                @SuppressWarnings("unchecked") List<Map<String, String>> d = (List<Map<String, String>>) r[0];
                @SuppressWarnings("unchecked") List<Lokasi> lok = (List<Lokasi>) r[1];
                if (lokasi.getItemCount() == 1) for (Lokasi l : lok) lokasi.addItem(l);
                data = d;
                model.setRowCount(0);
                for (Map<String, String> m : d)
                    model.addRow(new Object[]{m.get("kode"), m.get("nama"), m.get("kategori"), m.get("warna"), m.get("merek"),
                            m.get("lokasi"), m.get("waktu"), m.get("status")});
                detail.setText(d.isEmpty() ? "Tidak ada laporan kehilangan yang sesuai." : "Pilih laporan untuk melihat detail.");
                tombolVerifikasi.setEnabled(false);
            });
    }

    private Map<String, String> terpilih() {
        int v = tabel.getSelectedRow();
        if (v < 0) return null;
        String kode = (String) model.getValueAt(tabel.convertRowIndexToModel(v), 0);
        for (Map<String, String> m : data) if (m.get("kode").equals(kode)) return m;
        return null;
    }

    private void tampilDetail() {
        Map<String, String> m = terpilih();
        if (m == null) { tombolVerifikasi.setEnabled(false); return; }
        detail.setText("Kode: " + m.get("kode") + "\nBarang: " + m.get("nama") + "\nKategori: " + m.get("kategori")
                + "\nWarna: " + m.get("warna") + "\nMerek: " + m.get("merek") + "\nDeskripsi: " + m.get("deskripsi")
                + "\nLokasi hilang: " + m.get("lokasi") + "\nWaktu hilang: " + m.get("waktu") + "\nStatus: " + m.get("status")
                + ("ya".equals(m.get("terkunci")) ? "\n\nVerifikasi online terkunci. Serahkan barang ke admin." : ""));
        detail.setCaretPosition(0);
        tombolVerifikasi.setEnabled(!"ya".equals(m.get("terkunci")));
    }

    private void verifikasi() {
        Map<String, String> m = terpilih();
        if (m == null) return;
        new DialogVerifikasi(SwingUtilities.getWindowAncestor(this), m.get("kode")).setVisible(true);
        muat();
    }
}

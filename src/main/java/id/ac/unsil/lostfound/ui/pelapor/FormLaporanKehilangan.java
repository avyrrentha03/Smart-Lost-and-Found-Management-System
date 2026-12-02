package id.ac.unsil.lostfound.ui.pelapor;

import id.ac.unsil.lostfound.AppContext;
import id.ac.unsil.lostfound.model.Barang;
import id.ac.unsil.lostfound.model.KategoriBarang;
import id.ac.unsil.lostfound.service.DataLaporan;
import id.ac.unsil.lostfound.service.HasilBuat;
import id.ac.unsil.lostfound.ui.FormBarang;
import id.ac.unsil.lostfound.ui.UiUtil;
import id.ac.unsil.lostfound.ui.umum.DialogKodePin;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** UC-02: form laporan kehilangan langsung dari beranda, tanpa login. */
public class FormLaporanKehilangan extends JPanel {
    private final Runnable kembali;
    private final JTextField nama = new JTextField(24);
    private final JTextField nim = new JTextField(24);
    private final JTextField kontak = new JTextField(24);
    private final FormBarang barang = new FormBarang();
    private final JPanel blokPertanyaan = new JPanel();
    private final List<JTextField> tfTanya = new ArrayList<>();
    private final List<JTextField> tfJawab = new ArrayList<>();

    public FormLaporanKehilangan(Runnable kembali) {
        super(new BorderLayout());
        this.kembali = kembali;
        JLabel judul = new JLabel("  Laporan Kehilangan Barang");
        judul.setFont(UiUtil.JUDUL);
        judul.setBorder(BorderFactory.createEmptyBorder(10, 8, 6, 8));
        add(judul, BorderLayout.NORTH);

        UiUtil.Form f = new UiUtil.Form();
        f.judul("Data diri pelapor");
        f.tambah("Nama *", nama);
        f.tambah("NIM/NIP *", nim);
        f.tambah("Kontak (HP/email) *", kontak);
        f.judul("Data barang yang hilang");
        barang.tambahKe(f, "Lokasi kehilangan", "Perkiraan waktu hilang");
        f.judul("Pertanyaan rahasia (jawabannya hanya diketahui pemilik)");
        blokPertanyaan.setLayout(new BoxLayout(blokPertanyaan, BoxLayout.Y_AXIS));
        f.tambahPenuh(blokPertanyaan);
        barang.kategori.addActionListener(e -> bangunPertanyaan());
        bangunPertanyaan();
        add(new JScrollPane(f), BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(UiUtil.tombol("Kembali", kembali));
        bawah.add(UiUtil.tombol("Simpan Laporan", this::simpan));
        add(bawah, BorderLayout.SOUTH);
    }

    public void muat() { barang.muatLokasi(this); }

    /** Blok pertanyaan dinamis: 2 atau 3 pasang sesuai kategori (BR-04). */
    private void bangunPertanyaan() {
        int n = Barang.jumlahPertanyaanUntuk((KategoriBarang) barang.kategori.getSelectedItem());
        List<String> lamaT = new ArrayList<>(), lamaJ = new ArrayList<>();
        for (JTextField t : tfTanya) lamaT.add(t.getText());
        for (JTextField t : tfJawab) lamaJ.add(t.getText());
        blokPertanyaan.removeAll();
        tfTanya.clear();
        tfJawab.clear();
        JLabel info = new JLabel(n == 3 ? "Barang berharga: wajib 3 pertanyaan." : "Wajib 2 pertanyaan.");
        info.setAlignmentX(LEFT_ALIGNMENT);
        blokPertanyaan.add(info);
        for (int i = 0; i < n; i++) {
            JTextField t = new JTextField(i < lamaT.size() ? lamaT.get(i) : "", 30);
            JTextField j = new JTextField(i < lamaJ.size() ? lamaJ.get(i) : "", 30);
            tfTanya.add(t);
            tfJawab.add(j);
            JPanel baris = new JPanel(new GridLayout(2, 2, 6, 2));
            baris.setAlignmentX(LEFT_ALIGNMENT);
            baris.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            baris.add(new JLabel("Pertanyaan " + (i + 1) + " *"));
            baris.add(new JLabel("Jawaban " + (i + 1) + " *"));
            baris.add(t);
            baris.add(j);
            blokPertanyaan.add(baris);
        }
        blokPertanyaan.revalidate();
        blokPertanyaan.repaint();
    }

    private void simpan() {
        DataLaporan d = new DataLaporan();
        d.nama = nama.getText();
        d.identitas = nim.getText();
        d.kontak = kontak.getText();
        barang.isiKe(d);
        for (JTextField t : tfTanya) d.pertanyaan.add(t.getText());
        for (JTextField t : tfJawab) d.jawaban.add(t.getText());
        UiUtil.kerja(this, () -> AppContext.get().laporan().buatKehilangan(d), (HasilBuat h) -> {
            String info = "Laporan kehilangan Anda tersimpan." + (h.jumlahKandidat() > 0
                    ? " Sudah ada " + h.jumlahKandidat() + " barang temuan yang mirip; admin akan memverifikasinya."
                    : " Kami akan memberi tahu jika ada barang yang cocok. Cek berkala lewat 'Cek Status Laporan'.");
            new DialogKodePin(SwingUtilities.getWindowAncestor(this), "Laporan Tersimpan", h.kode(), h.pin(), info).setVisible(true);
            reset();
            kembali.run();
        });
    }

    private void reset() {
        nama.setText(""); nim.setText(""); kontak.setText("");
        barang.reset();
        bangunPertanyaan();
        for (JTextField t : tfTanya) t.setText("");
        for (JTextField t : tfJawab) t.setText("");
    }
}

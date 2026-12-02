package id.ac.unsil.lostfound.ui.umum;

import id.ac.unsil.lostfound.AppContext;
import id.ac.unsil.lostfound.model.*;
import id.ac.unsil.lostfound.service.DataLaporan;
import id.ac.unsil.lostfound.ui.FormBarang;
import id.ac.unsil.lostfound.ui.UiUtil;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** UC-06/UC-07: cek status, notifikasi, ubah/batalkan memakai kode + PIN. */
public class CekStatusPanel extends JPanel {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    private final Runnable kembali;
    private final JTextField kode = new JTextField(16);
    private final JPasswordField pin = new JPasswordField(8);
    private final JTextArea hasil = UiUtil.area(18, 60);
    private final JButton ubah = new JButton("Ubah Laporan");
    private final JButton batal = new JButton("Batalkan Laporan");
    private Laporan aktif;
    private String pinAktif;

    public CekStatusPanel(Runnable kembali) {
        super(new BorderLayout(0, 6));
        this.kembali = kembali;
        JLabel judul = new JLabel("  Cek Status Laporan");
        judul.setFont(UiUtil.JUDUL);
        judul.setBorder(BorderFactory.createEmptyBorder(10, 8, 0, 8));
        JPanel input = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        input.add(new JLabel("Kode laporan:")); input.add(kode);
        input.add(new JLabel("PIN:")); input.add(pin);
        input.add(UiUtil.tombol("Buka", this::buka));
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(judul, BorderLayout.NORTH);
        atas.add(input, BorderLayout.CENTER);
        add(atas, BorderLayout.NORTH);
        hasil.setEditable(false);
        hasil.setText("Masukkan kode laporan dan PIN yang Anda terima saat membuat laporan.");
        add(new JScrollPane(hasil), BorderLayout.CENTER);
        ubah.setEnabled(false);
        batal.setEnabled(false);
        ubah.addActionListener(e -> ubah());
        batal.addActionListener(e -> batalkan());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(UiUtil.tombol("Kembali", kembali));
        bawah.add(ubah);
        bawah.add(batal);
        add(bawah, BorderLayout.SOUTH);
    }

    public void reset() {
        kode.setText(""); pin.setText(""); aktif = null; pinAktif = null;
        hasil.setText("Masukkan kode laporan dan PIN yang Anda terima saat membuat laporan.");
        ubah.setEnabled(false); batal.setEnabled(false);
    }

    private void buka() {
        String k = kode.getText(), p = new String(pin.getPassword());
        UiUtil.kerja(this, () -> {
            Laporan l = AppContext.get().laporan().bukaLaporan(k, p);
            return new Object[]{l, AppContext.get().notifikasi().daftarUntuk(l), AppContext.get().matching().ringkasan(l)};
        }, (Object[] r) -> {
            aktif = (Laporan) r[0];
            pinAktif = p;
            @SuppressWarnings("unchecked") List<Notifikasi> n = (List<Notifikasi>) r[1];
            @SuppressWarnings("unchecked") List<String> kec = (List<String>) r[2];
            tampil(aktif, n, kec);
        });
    }

    private void tampil(Laporan l, List<Notifikasi> notif, List<String> kecocokan) {
        Barang b = l.getBarang();
        StringBuilder sb = new StringBuilder();
        sb.append("Kode: ").append(l.getKode()).append("  (").append(l.getJenis()).append(")\n");
        sb.append("STATUS: ").append(l.getStatus());
        if (l.getAlasanTutup() != null) sb.append(" - ").append(l.getAlasanTutup());
        sb.append("\n\nPihak: ").append(l.getPihak().getNama()).append(" / ").append(l.getPihak().getKontak()).append("\n");
        sb.append("Barang: ").append(b.getNama()).append(" (").append(b.getKategori()).append(", ").append(b.getWarna()).append(")\n");
        sb.append("Merek: ").append(b.getMerek() == null ? "-" : b.getMerek()).append("\n");
        sb.append("Deskripsi: ").append(b.getDeskripsi() == null ? "-" : b.getDeskripsi()).append("\n");
        sb.append("Ciri khusus: ").append(b.getCiriKhusus() == null ? "-" : b.getCiriKhusus()).append("\n");
        sb.append("Lokasi: ").append(l.getLokasi().getNama()).append("\nWaktu: ").append(l.getWaktuKejadian().format(FMT)).append("\n");
        if (l instanceof LaporanKehilangan) {
            LaporanKehilangan h = (LaporanKehilangan) l;
            sb.append("Percobaan verifikasi online: ").append(h.getPercobaanVerifikasi()).append(h.isTerkunci() ? " (TERKUNCI)" : "").append("\n");
        } else {
            LaporanPenemuan t = (LaporanPenemuan) l;
            sb.append("Barang diterima di pos: ").append(t.isBarangDiterima() ? "ya, batas simpan " + t.getBatasSimpan() : "belum - harap serahkan ke pos admin").append("\n");
        }
        sb.append("\nKECOCOKAN\n");
        if (kecocokan.isEmpty()) sb.append("  (belum ada)\n"); else for (String s : kecocokan) sb.append("  - ").append(s).append("\n");
        sb.append("\nNOTIFIKASI\n");
        if (notif.isEmpty()) sb.append("  (belum ada)\n");
        for (Notifikasi n : notif) sb.append("  [").append(n.getWaktu().format(FMT)).append("] ").append(n.getJudul()).append(": ").append(n.getPesan()).append("\n");
        hasil.setText(sb.toString());
        hasil.setCaretPosition(0);
        ubah.setEnabled(l.bisaDiubah());
        batal.setEnabled(l.bisaDiubah());
    }

    private void ubah() {
        if (aktif == null) return;
        Laporan l = aktif;
        boolean kh = l instanceof LaporanKehilangan;
        JTextField nama = new JTextField(l.getPihak().getNama(), 22);
        JTextField nim = new JTextField(l.getPihak().getIdentitas() == null ? "" : l.getPihak().getIdentitas(), 22);
        JTextField kontak = new JTextField(l.getPihak().getKontak(), 22);
        FormBarang fb = new FormBarang();
        UiUtil.Form f = new UiUtil.Form();
        f.tambah("Nama *", nama);
        if (kh) f.tambah("NIM/NIP *", nim);
        f.tambah("Kontak *", kontak);
        fb.tambahKe(f, "Lokasi", "Waktu");
        fb.kategori.setEnabled(false);
        java.util.concurrent.atomic.AtomicBoolean siap = new java.util.concurrent.atomic.AtomicBoolean();
        UiUtil.kerja(this, () -> AppContext.get().laporan().daftarLokasi(), (List<Lokasi> lok) -> {
            for (Lokasi x : lok) fb.lokasi.addItem(x);
            fb.isiDari(l);
            JScrollPane sp = new JScrollPane(f);
            sp.setPreferredSize(new Dimension(560, 440));
            if (JOptionPane.showConfirmDialog(this, sp, "Ubah Laporan " + l.getKode(), JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            DataLaporan d = new DataLaporan();
            d.nama = nama.getText(); d.identitas = nim.getText(); d.kontak = kontak.getText();
            fb.isiKe(d);
            UiUtil.kerja(this, () -> AppContext.get().laporan().ubah(l.getKode(), pinAktif, d), (Laporan baru) -> {
                UiUtil.info(this, "Laporan berhasil diperbarui.");
                buka();
            });
        });
    }

    private void batalkan() {
        if (aktif == null) return;
        if (JOptionPane.showConfirmDialog(this, "Batalkan laporan " + aktif.getKode() + "? Tindakan ini tidak dapat diurungkan.",
                "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        String k = aktif.getKode();
        UiUtil.kerja(this, () -> { AppContext.get().laporan().batalkan(k, pinAktif); return null; }, (Object x) -> {
            UiUtil.info(this, "Laporan dibatalkan.");
            buka();
        });
    }
}

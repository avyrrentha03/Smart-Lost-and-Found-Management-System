package id.ac.unsil.lostfound.ui.penemu;

import id.ac.unsil.lostfound.AppContext;
import id.ac.unsil.lostfound.service.DataLaporan;
import id.ac.unsil.lostfound.service.HasilBuat;
import id.ac.unsil.lostfound.ui.FormBarang;
import id.ac.unsil.lostfound.ui.UiUtil;
import id.ac.unsil.lostfound.ui.umum.DialogKodePin;
import java.awt.*;
import javax.swing.*;

/** UC-05: laporan penemuan baru (jalur otomatis). */
public class FormPenemuanBaru extends JPanel {
    private final Runnable kembali;
    private final JTextField nama = new JTextField(24);
    private final JTextField kontak = new JTextField(24);
    private final FormBarang barang = new FormBarang();

    public FormPenemuanBaru(Runnable kembali) {
        super(new BorderLayout());
        this.kembali = kembali;
        JLabel judul = new JLabel("  Laporan Penemuan Barang Baru");
        judul.setFont(UiUtil.JUDUL);
        judul.setBorder(BorderFactory.createEmptyBorder(10, 8, 6, 8));
        add(judul, BorderLayout.NORTH);
        UiUtil.Form f = new UiUtil.Form();
        f.judul("Data penemu");
        f.tambah("Nama *", nama);
        f.tambah("Kontak (HP/email) *", kontak);
        f.judul("Data barang yang ditemukan");
        barang.tambahKe(f, "Lokasi ditemukan", "Waktu ditemukan");
        add(new JScrollPane(f), BorderLayout.CENTER);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(UiUtil.tombol("Kembali", kembali));
        bawah.add(UiUtil.tombol("Simpan Laporan", this::simpan));
        add(bawah, BorderLayout.SOUTH);
    }

    public void muat() { barang.muatLokasi(this); }

    private void simpan() {
        DataLaporan d = new DataLaporan();
        d.nama = nama.getText();
        d.kontak = kontak.getText();
        barang.isiKe(d);
        UiUtil.kerja(this, () -> AppContext.get().laporan().buatPenemuanBaru(d), (HasilBuat h) -> {
            new DialogKodePin(SwingUtilities.getWindowAncestor(this), "Laporan Penemuan Tersimpan", h.kode(), h.pin(),
                    "Terima kasih. Mohon SERAHKAN barang ke pos admin barang temuan agar penerimaannya dikonfirmasi dan dicocokkan dengan laporan kehilangan.")
                    .setVisible(true);
            nama.setText(""); kontak.setText(""); barang.reset();
            kembali.run();
        });
    }
}

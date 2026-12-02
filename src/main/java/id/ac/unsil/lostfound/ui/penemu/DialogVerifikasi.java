package id.ac.unsil.lostfound.ui.penemu;

import id.ac.unsil.lostfound.AppContext;
import id.ac.unsil.lostfound.model.Lokasi;
import id.ac.unsil.lostfound.service.DataPenemu;
import id.ac.unsil.lostfound.service.InfoVerifikasi;
import id.ac.unsil.lostfound.ui.UiUtil;
import id.ac.unsil.lostfound.ui.umum.DialogKodePin;
import id.ac.unsil.lostfound.verification.HasilVerifikasi;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** UC-04: penemu menjawab pertanyaan rahasia buatan pelapor. */
public class DialogVerifikasi extends JDialog {
    private final String kode;
    private final JTextField nama = new JTextField(22);
    private final JTextField kontak = new JTextField(22);
    private final JComboBox<Lokasi> lokasi = new JComboBox<>();
    private final JSpinner waktu = UiUtil.spinnerWaktu(LocalDateTime.now());
    private final List<JTextField> jawab = new ArrayList<>();
    private final JLabel sisa = new JLabel(" ");
    private final JPanel blokTanya = new JPanel();
    private final JButton kirim = new JButton("Verifikasi");

    public DialogVerifikasi(Window parent, String kode) {
        super(parent, "Verifikasi Barang " + kode, ModalityType.APPLICATION_MODAL);
        this.kode = kode;
        UiUtil.Form f = new UiUtil.Form();
        f.judul("Data penemu");
        f.tambah("Nama *", nama);
        f.tambah("Kontak *", kontak);
        f.tambah("Lokasi ditemukan *", lokasi);
        f.tambah("Waktu ditemukan *", waktu);
        f.judul("Jawab pertanyaan berdasarkan kondisi fisik barang di tangan Anda");
        blokTanya.setLayout(new BoxLayout(blokTanya, BoxLayout.Y_AXIS));
        f.tambahPenuh(blokTanya);
        f.tambahPenuh(sisa);
        setLayout(new BorderLayout());
        add(new JScrollPane(f), BorderLayout.CENTER);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(UiUtil.tombol("Batal", this::dispose));
        kirim.addActionListener(e -> kirim());
        bawah.add(kirim);
        add(bawah, BorderLayout.SOUTH);
        setSize(560, 560);
        setLocationRelativeTo(parent);
        muat();
    }

    private void muat() {
        kirim.setEnabled(false);
        UiUtil.kerja(this, () -> new Object[]{AppContext.get().laporan().daftarLokasi(), AppContext.get().verifikasi().ambilPertanyaan(kode)},
            (Object[] r) -> {
                @SuppressWarnings("unchecked") List<Lokasi> lok = (List<Lokasi>) r[0];
                for (Lokasi l : lok) lokasi.addItem(l);
                tampilPertanyaan((InfoVerifikasi) r[1]);
                kirim.setEnabled(true);
            });
    }

    private void tampilPertanyaan(InfoVerifikasi info) {
        blokTanya.removeAll();
        jawab.clear();
        int i = 1;
        for (String q : info.pertanyaan()) {
            JLabel l = new JLabel(i++ + ". " + q);
            l.setAlignmentX(LEFT_ALIGNMENT);
            JTextField t = new JTextField(30);
            t.setAlignmentX(LEFT_ALIGNMENT);
            t.setMaximumSize(new Dimension(Integer.MAX_VALUE, t.getPreferredSize().height));
            jawab.add(t);
            blokTanya.add(l);
            blokTanya.add(t);
            blokTanya.add(Box.createVerticalStrut(6));
        }
        sisa.setText("Sisa percobaan: " + info.sisaPercobaan()
                + (info.berharga() ? "  (barang berharga: verifikasi ketat)" : ""));
        blokTanya.revalidate();
        blokTanya.repaint();
    }

    private void kirim() {
        Lokasi lk = (Lokasi) lokasi.getSelectedItem();
        DataPenemu dp = new DataPenemu(nama.getText(), kontak.getText(), lk == null ? 0 : lk.getId(), UiUtil.nilai(waktu));
        List<String> jw = new ArrayList<>();
        for (JTextField t : jawab) jw.add(t.getText());
        UiUtil.kerja(this, () -> AppContext.get().verifikasi().verifikasiPenemu(kode, dp, jw), (HasilVerifikasi h) -> {
            if (h.isLolos()) {
                new DialogKodePin(this, "Verifikasi Berhasil", h.getKodePenemuan(), h.getPinPenemuan(),
                        "Verifikasi berhasil! Mohon SERAHKAN barang ke pos admin barang temuan. Simpan kode dan PIN laporan penemuan Anda.")
                        .setVisible(true);
                dispose();
            } else if (h.isTerkunci()) {
                UiUtil.info(this, "Jawaban belum sesuai dan batas percobaan habis. Verifikasi online untuk laporan ini dikunci.\n"
                        + "Silakan serahkan barang ke admin.");
                dispose();
            } else {
                sisa.setText("Sisa percobaan: " + h.getSisaPercobaan());
                UiUtil.info(this, "Jawaban belum sesuai. Sisa percobaan: " + h.getSisaPercobaan());
            }
        });
    }
}

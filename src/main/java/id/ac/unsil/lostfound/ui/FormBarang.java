package id.ac.unsil.lostfound.ui;

import id.ac.unsil.lostfound.AppContext;
import id.ac.unsil.lostfound.model.*;
import id.ac.unsil.lostfound.service.DataLaporan;
import java.awt.Window;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.*;

/** Kelompok komponen isian barang + lokasi + waktu yang dipakai bersama oleh beberapa form. */
public class FormBarang {
    public final JTextField namaBarang = new JTextField(24);
    public final JComboBox<KategoriBarang> kategori = new JComboBox<>(KategoriBarang.values());
    public final JComboBox<WarnaBarang> warna = new JComboBox<>(WarnaBarang.values());
    public final JTextField merek = new JTextField(24);
    public final JTextArea deskripsi = UiUtil.area(2, 24);
    public final JTextArea ciriKhusus = UiUtil.area(2, 24);
    public final JTextField nomorSeri = new JTextField(24);
    public final JTextField foto = new JTextField(24);
    public final JComboBox<Lokasi> lokasi = new JComboBox<>();
    public final JSpinner waktu = UiUtil.spinnerWaktu(LocalDateTime.now());

    public void tambahKe(UiUtil.Form f, String labelLokasi, String labelWaktu) {
        f.tambah("Nama barang *", namaBarang);
        f.tambah("Kategori *", kategori);
        f.tambah("Warna *", warna);
        f.tambah("Merek", merek);
        f.tambah("Deskripsi umum (publik)", deskripsi);
        f.tambah("Ciri khusus (privat)", ciriKhusus);
        f.tambah("Nomor seri (privat)", nomorSeri);
        JButton pilih = new JButton("Pilih...");
        pilih.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(foto) == JFileChooser.APPROVE_OPTION) foto.setText(fc.getSelectedFile().getAbsolutePath());
        });
        JPanel p = new JPanel(new java.awt.BorderLayout(6, 0));
        p.add(foto, java.awt.BorderLayout.CENTER);
        p.add(pilih, java.awt.BorderLayout.EAST);
        f.tambah("Foto (privat, opsional)", p);
        f.tambah(labelLokasi + " *", lokasi);
        f.tambah(labelWaktu + " *", waktu);
    }

    public void muatLokasi(java.awt.Component parent) {
        UiUtil.kerja(parent, () -> AppContext.get().laporan().daftarLokasi(), (List<Lokasi> daftar) -> {
            lokasi.removeAllItems();
            for (Lokasi l : daftar) lokasi.addItem(l);
        });
    }

    public void isiKe(DataLaporan d) {
        d.namaBarang = namaBarang.getText();
        d.kategori = (KategoriBarang) kategori.getSelectedItem();
        d.warna = (WarnaBarang) warna.getSelectedItem();
        d.merek = merek.getText();
        d.deskripsi = deskripsi.getText();
        d.ciriKhusus = ciriKhusus.getText();
        d.nomorSeri = nomorSeri.getText();
        d.fotoPath = foto.getText();
        Lokasi l = (Lokasi) lokasi.getSelectedItem();
        d.lokasiId = l == null ? 0 : l.getId();
        d.waktu = UiUtil.nilai(waktu);
    }

    public void isiDari(Laporan l) {
        Barang b = l.getBarang();
        namaBarang.setText(b.getNama());
        kategori.setSelectedItem(b.getKategori());
        warna.setSelectedItem(b.getWarna());
        merek.setText(b.getMerek() == null ? "" : b.getMerek());
        deskripsi.setText(b.getDeskripsi() == null ? "" : b.getDeskripsi());
        ciriKhusus.setText(b.getCiriKhusus() == null ? "" : b.getCiriKhusus());
        nomorSeri.setText(b.getNomorSeri() == null ? "" : b.getNomorSeri());
        foto.setText(b.getFotoPath() == null ? "" : b.getFotoPath());
        for (int i = 0; i < lokasi.getItemCount(); i++)
            if (lokasi.getItemAt(i).getId() == l.getLokasi().getId()) lokasi.setSelectedIndex(i);
        waktu.setValue(java.util.Date.from(l.getWaktuKejadian().atZone(java.time.ZoneId.systemDefault()).toInstant()));
    }

    public void reset() {
        namaBarang.setText(""); merek.setText(""); deskripsi.setText(""); ciriKhusus.setText("");
        nomorSeri.setText(""); foto.setText("");
        kategori.setSelectedIndex(0); warna.setSelectedIndex(0);
        waktu.setValue(new java.util.Date());
    }
}

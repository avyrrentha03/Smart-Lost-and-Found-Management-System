package id.ac.unsil.lostfound.ui;

import id.ac.unsil.lostfound.ui.admin.AdminFrame;
import id.ac.unsil.lostfound.ui.admin.LoginAdmin;
import id.ac.unsil.lostfound.ui.pelapor.FormLaporanKehilangan;
import id.ac.unsil.lostfound.ui.penemu.BerandaPenemu;
import id.ac.unsil.lostfound.ui.penemu.FormPenemuanBaru;
import id.ac.unsil.lostfound.ui.umum.CekStatusPanel;
import java.awt.*;
import javax.swing.*;

/** Jendela utama tanpa login: dua tombol peran, Cek Status, dan Masuk Admin. */
public class BerandaUtama extends JFrame {
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final FormLaporanKehilangan formKehilangan = new FormLaporanKehilangan(() -> tampil("home"));
    private final FormPenemuanBaru formPenemuan = new FormPenemuanBaru(() -> tampil("penemu"));
    private final BerandaPenemu berandaPenemu = new BerandaPenemu(() -> tampil("home"), () -> { formPenemuan.muat(); tampil("temuBaru"); });
    private final CekStatusPanel cek = new CekStatusPanel(() -> tampil("home"));

    public BerandaUtama() {
        super("SLFMS - Smart Lost & Found Kampus");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        isi.add(buatHome(), "home");
        isi.add(formKehilangan, "kehilangan");
        isi.add(berandaPenemu, "penemu");
        isi.add(formPenemuan, "temuBaru");
        isi.add(cek, "cek");
        setContentPane(isi);
        setSize(980, 680);
        setLocationRelativeTo(null);
    }

    private void tampil(String nama) { kartu.show(isi, nama); }

    private JPanel buatHome() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        JLabel judul = new JLabel("SLFMS - Smart Lost & Found Kampus");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 28f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        p.add(judul, g);
        JLabel sub = new JLabel("Tanpa login. Pilih kebutuhan Anda:");
        g.gridy = 1;
        p.add(sub, g);
        g.gridwidth = 1; g.gridy = 2; g.fill = GridBagConstraints.BOTH; g.ipadx = 40; g.ipady = 36;
        g.gridx = 0;
        p.add(besar("Saya Kehilangan Barang", () -> { formKehilangan.muat(); tampil("kehilangan"); }), g);
        g.gridx = 1;
        p.add(besar("Saya Menemukan Barang", () -> { berandaPenemu.muat(); tampil("penemu"); }), g);
        g.gridy = 3; g.ipady = 8; g.ipadx = 10; g.gridx = 0;
        p.add(UiUtil.tombol("Cek Status Laporan", () -> { cek.reset(); tampil("cek"); }), g);
        g.gridx = 1;
        p.add(UiUtil.tombol("Masuk Admin", this::masukAdmin), g);
        return p;
    }

    private JButton besar(String teks, Runnable aksi) {
        JButton b = UiUtil.tombol(teks, aksi);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 18f));
        return b;
    }

    private void masukAdmin() {
        new LoginAdmin(this, admin -> {
            setVisible(false);
            new AdminFrame(admin, () -> { tampil("home"); setVisible(true); }).setVisible(true);
        }).setVisible(true);
    }
}

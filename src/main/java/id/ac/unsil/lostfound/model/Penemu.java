package id.ac.unsil.lostfound.model;

import java.util.List;

public class Penemu extends Pengguna {
    public Penemu(String nama, String kontak, String identitas) { super(nama, kontak, identitas); }

    @Override public Role getRole() { return Role.PENEMU; }

    @Override public List<String> getMenuAkses() {
        return List.of("Beranda Laporan Kehilangan", "Verifikasi Barang", "Lapor Penemuan Baru", "Cek Status");
    }
}

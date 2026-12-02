package id.ac.unsil.lostfound.model;

import java.util.List;

public class Pelapor extends Pengguna {
    public Pelapor(String nama, String kontak, String identitas) { super(nama, kontak, identitas); }

    @Override public Role getRole() { return Role.PELAPOR; }

    @Override public List<String> getMenuAkses() {
        return List.of("Buat Laporan Kehilangan", "Cek Status", "Notifikasi");
    }
}

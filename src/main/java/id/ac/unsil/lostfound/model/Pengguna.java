package id.ac.unsil.lostfound.model;

import java.util.List;

/** Kelas abstrak pihak yang berinteraksi dengan sistem (Pelapor, Penemu, Admin). */
public abstract class Pengguna {
    private final String nama;
    private final String kontak;
    private final String identitas;

    protected Pengguna(String nama, String kontak, String identitas) {
        this.nama = nama;
        this.kontak = kontak;
        this.identitas = identitas;
    }

    public String getNama() { return nama; }
    public String getKontak() { return kontak; }
    public String getIdentitas() { return identitas; }

    public abstract Role getRole();

    /** Menu yang boleh diakses peran ini (polimorfisme / hak akses). */
    public abstract List<String> getMenuAkses();

    @Override public String toString() { return getRole() + ":" + nama; }
}

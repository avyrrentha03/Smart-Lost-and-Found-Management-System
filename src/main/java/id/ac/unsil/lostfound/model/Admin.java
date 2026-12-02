package id.ac.unsil.lostfound.model;

import id.ac.unsil.lostfound.util.HashUtil;
import java.util.List;

public class Admin extends Pengguna {
    private final int id;
    private final String username;
    private final String passwordHash;
    private boolean aktif;

    public Admin(int id, String nama, String username, String passwordHash, boolean aktif) {
        super(nama, "-", username);
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.aktif = aktif;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public boolean cekPassword(String plain) { return HashUtil.cocokSandi(plain, passwordHash); }

    @Override public Role getRole() { return Role.ADMIN; }

    @Override public List<String> getMenuAkses() {
        return List.of("Penerimaan Barang", "Verifikasi & Serah Terima", "Semua Laporan", "Notifikasi", "Log", "Konfigurasi & Akun");
    }
}

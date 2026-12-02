package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.exception.AutentikasiException;
import id.ac.unsil.lostfound.exception.ValidasiException;
import id.ac.unsil.lostfound.model.Admin;
import id.ac.unsil.lostfound.model.Role;
import id.ac.unsil.lostfound.repository.AdminRepository;
import id.ac.unsil.lostfound.util.DatabaseConnection;
import id.ac.unsil.lostfound.util.HashUtil;
import id.ac.unsil.lostfound.util.Validator;
import java.util.List;

public class AuthService {
    private final AdminRepository repo;
    private final LogService log;

    public AuthService(AdminRepository repo, LogService log) {
        this.repo = repo;
        this.log = log;
    }

    /** Membuat akun admin awal (admin / admin123) bila belum ada admin sama sekali. */
    public void seedAdminAwal() {
        DatabaseConnection.getInstance().tx(c -> {
            if (repo.semua(c).isEmpty()) {
                repo.simpan(c, new Admin(0, "Administrator", "admin", HashUtil.hashSandi("admin123"), true));
                log.catat(c, Role.SISTEM, "Sistem", null, "SEED_ADMIN", "admin", null, "Akun admin awal dibuat; segera ganti sandi.");
            }
            return null;
        });
    }

    /** FR-01: pesan galat sama untuk username salah maupun sandi salah. */
    public Admin loginAdmin(String username, String sandi) {
        if (username == null || username.isBlank() || sandi == null || sandi.isEmpty())
            throw new AutentikasiException("Username dan sandi wajib diisi.");
        Admin hasil = DatabaseConnection.getInstance().tx(c -> {
            Admin a = repo.cariByUsername(c, username.trim()).orElse(null);
            if (a == null || !a.isAktif() || !a.cekPassword(sandi)) {
                // dikembalikan null (bukan exception) agar transaksi tetap commit dan kegagalan tercatat
                log.catat(c, Role.SISTEM, username.trim(), null, "LOGIN_GAGAL", "admin", null, "Login admin gagal");
                return null;
            }
            log.catatAdmin(c, a, "LOGIN", "admin", a.getId(), "Login berhasil");
            return a;
        });
        if (hasil == null) throw new AutentikasiException("Username atau sandi salah.");
        return hasil;
    }

    public List<Admin> daftarAdmin(Admin admin) {
        Akses.pastikanAdmin(admin);
        return DatabaseConnection.getInstance().baca(repo::semua);
    }

    public void buatAdmin(Admin pelaku, String nama, String username, String sandi) {
        Akses.pastikanAdmin(pelaku);
        String n = Validator.wajib(nama, "Nama", 100);
        String u = Validator.wajib(username, "Username", 40);
        if (sandi == null || sandi.length() < 6) throw new ValidasiException("Sandi minimal 6 karakter.");
        DatabaseConnection.getInstance().tx(c -> {
            Admin baru = repo.simpan(c, new Admin(0, n, u, HashUtil.hashSandi(sandi), true));
            log.catatAdmin(c, pelaku, "BUAT_ADMIN", "admin", baru.getId(), "Admin baru: " + u);
            return null;
        });
    }

    public void ubahAktif(Admin pelaku, int adminId, boolean aktif) {
        Akses.pastikanAdmin(pelaku);
        if (adminId == pelaku.getId() && !aktif) throw new ValidasiException("Tidak dapat menonaktifkan akun sendiri.");
        DatabaseConnection.getInstance().tx(c -> {
            repo.ubahAktif(c, adminId, aktif);
            log.catatAdmin(c, pelaku, aktif ? "AKTIFKAN_ADMIN" : "NONAKTIFKAN_ADMIN", "admin", adminId, null);
            return null;
        });
    }
}

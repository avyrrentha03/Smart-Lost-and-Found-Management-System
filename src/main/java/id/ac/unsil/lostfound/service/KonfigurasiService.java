package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.exception.ValidasiException;
import id.ac.unsil.lostfound.model.Admin;
import id.ac.unsil.lostfound.repository.KonfigurasiRepository;
import id.ac.unsil.lostfound.util.DatabaseConnection;
import id.ac.unsil.lostfound.util.Konfigurasi;
import java.util.Map;

public class KonfigurasiService {
    private final KonfigurasiRepository repo;
    private final LogService log;

    public KonfigurasiService(KonfigurasiRepository repo, LogService log) {
        this.repo = repo;
        this.log = log;
    }

    public Konfigurasi muat(java.sql.Connection c) { return new Konfigurasi(repo.semua(c)); }

    public Map<String, String> semua(Admin admin) {
        Akses.pastikanAdmin(admin);
        return DatabaseConnection.getInstance().baca(repo::semua);
    }

    public void simpan(Admin admin, String kunci, String nilai) {
        Akses.pastikanAdmin(admin);
        try {
            double v = Double.parseDouble(nilai.trim());
            if (v < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            throw new ValidasiException("Nilai '" + kunci + "' harus angka tidak negatif.");
        }
        DatabaseConnection.getInstance().tx(c -> {
            repo.simpan(c, kunci, nilai.trim());
            log.catatAdmin(c, admin, "UBAH_KONFIGURASI", "konfigurasi", null, kunci + "=" + nilai.trim());
            return null;
        });
    }
}

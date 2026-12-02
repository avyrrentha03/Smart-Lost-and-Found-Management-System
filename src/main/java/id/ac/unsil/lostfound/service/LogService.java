package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.model.Admin;
import id.ac.unsil.lostfound.model.LogAktivitas;
import id.ac.unsil.lostfound.model.Role;
import id.ac.unsil.lostfound.repository.LogRepository;
import id.ac.unsil.lostfound.util.DatabaseConnection;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

/** Pencatatan log aktivitas (BR-10). */
public class LogService {
    private final LogRepository repo;

    public LogService(LogRepository repo) { this.repo = repo; }

    public void catat(Connection c, Role peran, String pelaku, Integer adminId, String aksi, String entitas, Integer entitasId, String detail) {
        String d = detail != null && detail.length() > 500 ? detail.substring(0, 500) : detail;
        repo.simpan(c, new LogAktivitas(0, adminId, peran, pelaku, aksi, entitas, entitasId, d, null));
    }

    public void catatAdmin(Connection c, Admin admin, String aksi, String entitas, Integer entitasId, String detail) {
        catat(c, Role.ADMIN, admin.getNama(), admin.getId(), aksi, entitas, entitasId, detail);
    }

    public void catatPublik(Connection c, Role peran, String pelaku, String aksi, String entitas, Integer entitasId, String detail) {
        catat(c, peran, pelaku, null, aksi, entitas, entitasId, detail);
    }

    public List<LogAktivitas> cari(Admin admin, LocalDate dari, LocalDate sampai, String aksi) {
        Akses.pastikanAdmin(admin);
        return DatabaseConnection.getInstance().baca(c -> repo.cari(c, dari, sampai, aksi));
    }
}

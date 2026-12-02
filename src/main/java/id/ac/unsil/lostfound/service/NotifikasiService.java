package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.model.Admin;
import id.ac.unsil.lostfound.model.Laporan;
import id.ac.unsil.lostfound.model.LaporanKehilangan;
import id.ac.unsil.lostfound.model.Notifikasi;
import id.ac.unsil.lostfound.model.TargetNotifikasi;
import id.ac.unsil.lostfound.model.TipeNotifikasi;
import id.ac.unsil.lostfound.notification.Notifier;
import id.ac.unsil.lostfound.repository.NotifikasiRepository;
import id.ac.unsil.lostfound.util.DatabaseConnection;
import java.sql.Connection;
import java.util.List;

public class NotifikasiService {
    private final Notifier notifier;
    private final NotifikasiRepository repo;

    public NotifikasiService(Notifier notifier, NotifikasiRepository repo) {
        this.notifier = notifier;
        this.repo = repo;
    }

    public void kirim(Connection c, Laporan laporan, TargetNotifikasi untuk, TipeNotifikasi tipe, String judul, String pesan) {
        Integer id = laporan == null ? null : laporan.getId();
        notifier.kirim(c, new Notifikasi(id, untuk, tipe, judul, pesan));
    }

    /** Notifikasi untuk pemilik laporan (Pelapor bila kehilangan, Penemu bila penemuan). */
    public List<Notifikasi> daftarUntuk(Laporan laporan) {
        TargetNotifikasi t = laporan instanceof LaporanKehilangan ? TargetNotifikasi.PELAPOR : TargetNotifikasi.PENEMU;
        return DatabaseConnection.getInstance().baca(c -> repo.untukLaporan(c, laporan.getId(), t));
    }

    public List<Notifikasi> daftarAdmin(Admin admin) {
        Akses.pastikanAdmin(admin);
        return DatabaseConnection.getInstance().baca(c -> repo.untukTarget(c, TargetNotifikasi.ADMIN));
    }
}

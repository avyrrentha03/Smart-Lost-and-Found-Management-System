package id.ac.unsil.lostfound.notification;

import id.ac.unsil.lostfound.model.Notifikasi;
import id.ac.unsil.lostfound.repository.NotifikasiRepository;
import java.sql.Connection;

/** Notifikasi in-app: disimpan ke DB dan ditampilkan saat Cek Status / panel admin. */
public class InAppNotifier implements Notifier {
    private final NotifikasiRepository repo;

    public InAppNotifier(NotifikasiRepository repo) { this.repo = repo; }

    @Override public void kirim(Connection c, Notifikasi n) { repo.simpan(c, n); }
}

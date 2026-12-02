package id.ac.unsil.lostfound.notification;

import id.ac.unsil.lostfound.model.Notifikasi;
import java.sql.Connection;

public interface Notifier {
    void kirim(Connection c, Notifikasi n);
}

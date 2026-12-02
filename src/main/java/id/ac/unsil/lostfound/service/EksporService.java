package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.export.Eksporter;
import id.ac.unsil.lostfound.model.Admin;
import id.ac.unsil.lostfound.model.Laporan;
import id.ac.unsil.lostfound.util.DatabaseConnection;
import java.io.File;
import java.util.List;

public class EksporService {
    private final Eksporter eksporter;
    private final LogService log;

    public EksporService(Eksporter eksporter, LogService log) {
        this.eksporter = eksporter;
        this.log = log;
    }

    public void eksporLaporan(Admin admin, List<Laporan> data, File tujuan) {
        Akses.pastikanAdmin(admin);
        eksporter.ekspor(data, tujuan);
        DatabaseConnection.getInstance().tx(c -> {
            log.catatAdmin(c, admin, "EKSPOR", "laporan", null, data.size() + " baris ke " + tujuan.getName());
            return null;
        });
    }
}

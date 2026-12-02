package id.ac.unsil.lostfound;

import id.ac.unsil.lostfound.export.CsvEksporter;
import id.ac.unsil.lostfound.notification.InAppNotifier;
import id.ac.unsil.lostfound.repository.*;
import id.ac.unsil.lostfound.service.*;

/** Perakitan dependensi (manual dependency injection). UI hanya memakai service dari sini. */
public final class AppContext {
    private static final AppContext INSTANCE = new AppContext();

    private final LogService logService;
    private final NotifikasiService notifikasiService;
    private final KonfigurasiService konfigurasiService;
    private final AuthService authService;
    private final MatchingService matchingService;
    private final LaporanService laporanService;
    private final VerifikasiService verifikasiService;
    private final SerahTerimaService serahTerimaService;
    private final EksporService eksporService;

    private AppContext() {
        AdminRepository adminRepo = new AdminRepository();
        LokasiRepository lokasiRepo = new LokasiRepository();
        LaporanRepository laporanRepo = new LaporanRepository();
        PencocokanRepository pencocokanRepo = new PencocokanRepository(laporanRepo);
        PercobaanRepository percobaanRepo = new PercobaanRepository();
        NotifikasiRepository notifikasiRepo = new NotifikasiRepository();
        LogRepository logRepo = new LogRepository();
        KonfigurasiRepository konfRepo = new KonfigurasiRepository();

        logService = new LogService(logRepo);
        notifikasiService = new NotifikasiService(new InAppNotifier(notifikasiRepo), notifikasiRepo);
        konfigurasiService = new KonfigurasiService(konfRepo, logService);
        authService = new AuthService(adminRepo, logService);
        matchingService = new MatchingService(pencocokanRepo, laporanRepo, notifikasiService, konfigurasiService, logService);
        laporanService = new LaporanService(laporanRepo, lokasiRepo, matchingService, notifikasiService, konfigurasiService, logService);
        verifikasiService = new VerifikasiService(laporanRepo, lokasiRepo, pencocokanRepo, percobaanRepo, matchingService,
                notifikasiService, konfigurasiService, logService);
        serahTerimaService = new SerahTerimaService(pencocokanRepo, laporanRepo, matchingService, notifikasiService, logService);
        eksporService = new EksporService(new CsvEksporter(), logService);
    }

    public static AppContext get() { return INSTANCE; }

    public LogService log() { return logService; }
    public NotifikasiService notifikasi() { return notifikasiService; }
    public KonfigurasiService konfigurasi() { return konfigurasiService; }
    public AuthService auth() { return authService; }
    public MatchingService matching() { return matchingService; }
    public LaporanService laporan() { return laporanService; }
    public VerifikasiService verifikasi() { return verifikasiService; }
    public SerahTerimaService serahTerima() { return serahTerimaService; }
    public EksporService ekspor() { return eksporService; }
}

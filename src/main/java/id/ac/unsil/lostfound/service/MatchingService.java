package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.exception.DataTidakDitemukanException;
import id.ac.unsil.lostfound.matching.HasilCocok;
import id.ac.unsil.lostfound.matching.MatchingEngine;
import id.ac.unsil.lostfound.model.*;
import id.ac.unsil.lostfound.repository.LaporanRepository;
import id.ac.unsil.lostfound.repository.PencocokanRepository;
import id.ac.unsil.lostfound.util.DatabaseConnection;
import id.ac.unsil.lostfound.util.Konfigurasi;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Pencocokan otomatis (UC-14) dan pemeliharaan status laporan terkait pencocokan. */
public class MatchingService {
    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private final PencocokanRepository pRepo;
    private final LaporanRepository lRepo;
    private final NotifikasiService notif;
    private final KonfigurasiService konf;
    private final LogService log;

    public MatchingService(PencocokanRepository pRepo, LaporanRepository lRepo, NotifikasiService notif,
                           KonfigurasiService konf, LogService log) {
        this.pRepo = pRepo;
        this.lRepo = lRepo;
        this.notif = notif;
        this.konf = konf;
        this.log = log;
    }

    public List<Pencocokan> jalankanUntuk(Laporan laporan) {
        return DatabaseConnection.getInstance().tx(c -> jalankanUntuk(c, laporan));
    }

    /** BR-03, BR-06, BR-08: hanya kategori sama, barang temuan sudah diterima, skor >= ambang. */
    public List<Pencocokan> jalankanUntuk(Connection c, Laporan laporan) {
        List<Pencocokan> baru = new ArrayList<>();
        MatchingEngine engine = MatchingEngine.dari(konf.muat(c));
        List<HasilCocok> hasil;
        if (laporan instanceof LaporanKehilangan) {
            LaporanKehilangan h = (LaporanKehilangan) laporan;
            if (h.getStatus() != StatusLaporan.OPEN && h.getStatus() != StatusLaporan.MATCHED) return baru;
            hasil = engine.cariKandidat(h, lRepo.penemuanAktifDiterima(c));
        } else {
            LaporanPenemuan t = (LaporanPenemuan) laporan;
            if (!t.isBarangDiterima() || (t.getStatus() != StatusLaporan.OPEN && t.getStatus() != StatusLaporan.MATCHED)) return baru;
            List<LaporanKehilangan> hilang = new ArrayList<>();
            for (Laporan l : lRepo.daftarByJenisStatus(c, "KEHILANGAN", StatusLaporan.OPEN, StatusLaporan.MATCHED))
                hilang.add((LaporanKehilangan) l);
            hasil = engine.cariKandidatUntukTemuan(t, hilang);
        }
        for (HasilCocok r : hasil) {
            LaporanKehilangan h = r.getHilang();
            LaporanPenemuan t = r.getTemuan();
            if (pRepo.adaPasangan(c, h.getId(), t.getId())) continue;
            Pencocokan p = new Pencocokan(h, t, r.getSkor(), r.getRincian(), StatusPencocokan.KANDIDAT, AsalPencocokan.OTOMATIS);
            pRepo.simpan(c, p);
            baru.add(p);
            if (h.getStatus() == StatusLaporan.OPEN) { h.ubahStatus(StatusLaporan.MATCHED); lRepo.update(c, h); }
            if (t.getStatus() == StatusLaporan.OPEN) { t.ubahStatus(StatusLaporan.MATCHED); lRepo.update(c, t); }
            String info = String.format(ID, "skor %.2f (%s)", r.getSkor(), r.getLabel());
            notif.kirim(c, h, TargetNotifikasi.PELAPOR, TipeNotifikasi.KECOCOKAN, "Ada kandidat kecocokan",
                    "Barang temuan yang mirip dengan laporan " + h.getKode() + " ditemukan (" + info
                    + "). Admin akan memverifikasi di pos barang temuan.");
            notif.kirim(c, t, TargetNotifikasi.PENEMU, TipeNotifikasi.KECOCOKAN, "Ada kandidat pemilik",
                    "Barang pada laporan " + t.getKode() + " memiliki kandidat pemilik (" + info + ").");
            notif.kirim(c, h, TargetNotifikasi.ADMIN, TipeNotifikasi.KECOCOKAN, "Kandidat kecocokan baru",
                    h.getKode() + " <-> " + t.getKode() + ", " + info);
            log.catat(c, Role.SISTEM, "Sistem", null, "PENCOCOKAN", "pencocokan", p.getId(), h.getKode() + " <-> " + t.getKode() + ", " + info);
        }
        return baru;
    }

    /** Tombol admin "Jalankan Pencocokan" untuk seluruh laporan kehilangan aktif. */
    public int jalankanSemua(Admin admin) {
        Akses.pastikanAdmin(admin);
        return DatabaseConnection.getInstance().tx(c -> {
            int total = 0;
            for (Laporan l : lRepo.daftarByJenisStatus(c, "KEHILANGAN", StatusLaporan.OPEN, StatusLaporan.MATCHED)) {
                LaporanKehilangan h = (LaporanKehilangan) lRepo.cariById(c, l.getId()).orElseThrow();
                total += jalankanUntuk(c, h).size();
            }
            log.catatAdmin(c, admin, "JALANKAN_PENCOCOKAN", "pencocokan", null, total + " kandidat baru");
            return total;
        });
    }

    // ---------- pemeliharaan status ----------
    public Pencocokan muat(Connection c, int id) {
        return pRepo.cariById(c, id).orElseThrow(() -> new DataTidakDitemukanException("Data pencocokan tidak ditemukan."));
    }

    public List<Pencocokan> aktifUntuk(Connection c, Laporan l) { return pRepo.aktifUntukLaporan(c, l.getId()); }

    /** Menyesuaikan status laporan: CLAIMED bila ada TERVERIFIKASI, MATCHED bila ada KANDIDAT, selain itu OPEN. */
    public void pulihkan(Connection c, Laporan l) {
        if (l.getStatus() == StatusLaporan.CLOSED) return;
        boolean verifikasi = false, kandidat = false;
        for (Pencocokan p : pRepo.aktifUntukLaporan(c, l.getId())) {
            if (p.getStatus() == StatusPencocokan.TERVERIFIKASI) verifikasi = true; else kandidat = true;
        }
        StatusLaporan target = verifikasi ? StatusLaporan.CLAIMED : (kandidat ? StatusLaporan.MATCHED : StatusLaporan.OPEN);
        if (l.getStatus() != target) {
            l.ubahStatus(target);
            lRepo.update(c, l);
        }
    }

    /** Menolak semua pencocokan aktif sebuah laporan; mengembalikan laporan lawan yang statusnya dipulihkan. */
    public List<Laporan> tolakSemuaAktif(Connection c, Laporan l, String catatan) {
        List<Laporan> lawan = new ArrayList<>();
        for (Pencocokan p : pRepo.aktifUntukLaporan(c, l.getId())) {
            p.ubahStatus(StatusPencocokan.DITOLAK);
            p.setCatatan(catatan);
            pRepo.update(c, p);
            Laporan other = p.getHilang().getId() == l.getId() ? p.getTemuan() : p.getHilang();
            pulihkan(c, other);
            lawan.add(other);
        }
        return lawan;
    }

    /** BR-08: setelah satu pasangan terverifikasi, kandidat lain pada kedua laporan ditolak. */
    public void tolakKandidatLain(Connection c, Pencocokan keep) {
        int h = keep.getHilang().getId(), t = keep.getTemuan().getId();
        Set<Integer> diproses = new HashSet<>();
        for (int id : new int[]{h, t}) {
            for (Pencocokan p : pRepo.aktifUntukLaporan(c, id)) {
                if (p.getId() == keep.getId() || p.getStatus() != StatusPencocokan.KANDIDAT || !diproses.add(p.getId())) continue;
                p.ubahStatus(StatusPencocokan.DITOLAK);
                p.setCatatan("Laporan terverifikasi dengan pasangan lain (BR-08)");
                pRepo.update(c, p);
                for (Laporan l : new Laporan[]{p.getHilang(), p.getTemuan()}) {
                    if (l.getId() != h && l.getId() != t) pulihkan(c, l);
                }
            }
        }
    }

    /** Ringkasan kecocokan untuk Cek Status; tidak membuka data pihak lain. */
    public List<String> ringkasan(Laporan l) {
        return DatabaseConnection.getInstance().baca(c -> {
            List<String> baris = new ArrayList<>();
            for (Pencocokan p : pRepo.semuaUntukLaporan(c, l.getId())) {
                StringBuilder sb = new StringBuilder(String.format(ID, "Skor %.2f (%s) - %s", p.getSkor(), p.getLabel(), p.getStatus()));
                sb.append(" [");
                boolean awal = true;
                for (Map.Entry<String, Double> e : p.getRincian().entrySet()) {
                    if (!awal) sb.append(", ");
                    sb.append(String.format(ID, "%s %.2f", e.getKey(), e.getValue()));
                    awal = false;
                }
                baris.add(sb.append("]").toString());
            }
            return baris;
        });
    }

    /** Daftar pencocokan untuk panel admin. */
    public List<Pencocokan> daftarAdmin(Admin admin, StatusPencocokan... status) {
        Akses.pastikanAdmin(admin);
        return DatabaseConnection.getInstance().baca(c -> pRepo.daftarByStatus(c, status));
    }
}

package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.exception.*;
import id.ac.unsil.lostfound.matching.HasilCocok;
import id.ac.unsil.lostfound.matching.MatchingEngine;
import id.ac.unsil.lostfound.model.*;
import id.ac.unsil.lostfound.repository.LaporanRepository;
import id.ac.unsil.lostfound.repository.LokasiRepository;
import id.ac.unsil.lostfound.repository.PencocokanRepository;
import id.ac.unsil.lostfound.repository.PercobaanRepository;
import id.ac.unsil.lostfound.util.DatabaseConnection;
import id.ac.unsil.lostfound.util.HashUtil;
import id.ac.unsil.lostfound.util.Konfigurasi;
import id.ac.unsil.lostfound.util.Validator;
import id.ac.unsil.lostfound.verification.HasilVerifikasi;
import id.ac.unsil.lostfound.verification.VerifikasiFactory;
import id.ac.unsil.lostfound.verification.VerifikasiStrategy;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Verifikasi barang: jalur penemu online (UC-04) serta admin di pos / manual (UC-09). */
public class VerifikasiService {
    private final LaporanRepository lRepo;
    private final LokasiRepository lokasiRepo;
    private final PencocokanRepository pRepo;
    private final PercobaanRepository percobaanRepo;
    private final MatchingService matching;
    private final NotifikasiService notif;
    private final KonfigurasiService konf;
    private final LogService log;

    public VerifikasiService(LaporanRepository lRepo, LokasiRepository lokasiRepo, PencocokanRepository pRepo,
                             PercobaanRepository percobaanRepo, MatchingService matching, NotifikasiService notif,
                             KonfigurasiService konf, LogService log) {
        this.lRepo = lRepo;
        this.lokasiRepo = lokasiRepo;
        this.pRepo = pRepo;
        this.percobaanRepo = percobaanRepo;
        this.matching = matching;
        this.notif = notif;
        this.konf = konf;
        this.log = log;
    }

    private DatabaseConnection db() { return DatabaseConnection.getInstance(); }

    public InfoVerifikasi ambilPertanyaan(String kodeHilang) {
        return db().baca(c -> {
            LaporanKehilangan h = muatKehilangan(c, kodeHilang);
            cekBisaDiverifikasi(h);
            List<String> qs = new ArrayList<>();
            for (PertanyaanVerifikasi q : h.getPertanyaan()) qs.add(q.getPertanyaan());
            return new InfoVerifikasi(h.getKode(), h.getBarang().getNama(), qs,
                    h.sisaPercobaan(konf.muat(c).maksPercobaan()), h.getBarang().isBerharga());
        });
    }

    /**
     * FR-05/06/12. Jawaban salah TIDAK melempar exception agar percobaan tetap tercatat (commit);
     * hasilnya membawa sisa percobaan dan status terkunci.
     */
    public HasilVerifikasi verifikasiPenemu(String kodeHilang, DataPenemu dp, List<String> jawaban) {
        String nama = Validator.wajib(dp.nama(), "Nama", 100);
        String kontak = Validator.wajib(dp.kontak(), "Kontak", 60);
        if (dp.lokasiId() <= 0) throw new ValidasiException("Lokasi ditemukan wajib dipilih.");
        if (dp.waktuDitemukan() == null) throw new ValidasiException("Waktu ditemukan wajib diisi.");
        if (dp.waktuDitemukan().isAfter(LocalDateTime.now().plusMinutes(1)))
            throw new ValidasiException("Waktu ditemukan tidak boleh di masa depan.");

        return db().tx(c -> {
            LaporanKehilangan h = muatKehilangan(c, kodeHilang);
            cekBisaDiverifikasi(h);
            if (dp.waktuDitemukan().isBefore(h.getWaktuKejadian()))   // BR-07
                throw new ValidasiException("Waktu ditemukan tidak boleh lebih awal dari waktu kehilangan.");
            Konfigurasi k = konf.muat(c);
            Lokasi lokTemu = lokasiRepo.cariById(c, dp.lokasiId()).orElseThrow(() -> new ValidasiException("Lokasi tidak ditemukan."));

            VerifikasiStrategy strategi = VerifikasiFactory.untuk(h.getBarang());
            HasilVerifikasi hasil = strategi.verifikasi(h.getPertanyaan(), petaJawaban(jawaban));
            percobaanRepo.simpan(c, new PercobaanVerifikasi(h.getId(), JalurVerifikasi.PENEMU_ONLINE, nama, kontak, hasil.isLolos()));

            if (!hasil.isLolos()) {
                h.tambahPercobaan();
                boolean kunci = h.getPercobaanVerifikasi() >= k.maksPercobaan();
                if (kunci) h.kunci();
                lRepo.update(c, h);
                log.catatPublik(c, Role.PENEMU, nama, "VERIFIKASI_GAGAL", "laporan", h.getId(),
                        h.getKode() + ", percobaan ke-" + h.getPercobaanVerifikasi() + ", kontak " + kontak);
                if (kunci) {
                    notif.kirim(c, h, TargetNotifikasi.ADMIN, TipeNotifikasi.VERIFIKASI, "Laporan terkunci",
                            h.getKode() + " terkunci setelah " + k.maksPercobaan() + " percobaan gagal (" + nama + ", " + kontak + ").");
                    notif.kirim(c, h, TargetNotifikasi.PELAPOR, TipeNotifikasi.VERIFIKASI, "Verifikasi online terkunci",
                            "Ada beberapa percobaan verifikasi gagal pada laporan " + h.getKode() + ". Verifikasi hanya dapat dilakukan admin.");
                }
                hasil.setSisaPercobaan(h.sisaPercobaan(k.maksPercobaan()));
                hasil.setTerkunci(kunci);
                return hasil;
            }

            // --- lolos: buat laporan penemuan (barang disalin), pencocokan TERVERIFIKASI, kedua laporan CLAIMED ---
            String pin = HashUtil.buatPin();
            LocalDate hari = LocalDate.now();
            String prefix = "TM-" + hari.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + "-";
            String kodeT = HashUtil.buatKode("TM", hari, lRepo.nomorBerikut(c, prefix));
            LaporanPenemuan t = new LaporanPenemuan(kodeT, new Penemu(nama, kontak, null), h.getBarang().salinUntukPenemuan(),
                    lokTemu, dp.waktuDitemukan(), HashUtil.hashSandi(pin), StatusLaporan.CLAIMED);
            lRepo.simpan(c, t);

            HasilCocok hc = MatchingEngine.dari(k).hitung(h, t);   // skor tetap dihitung untuk audit
            Pencocokan p = new Pencocokan(0, h, t, hc.getSkor(), hc.getRincian(), StatusPencocokan.TERVERIFIKASI,
                    AsalPencocokan.PENEMU_ONLINE, JalurVerifikasi.PENEMU_ONLINE, "Verifikasi online oleh penemu", null, LocalDateTime.now());
            pRepo.simpan(c, p);
            matching.tolakKandidatLain(c, p);
            h.ubahStatus(StatusLaporan.CLAIMED);
            lRepo.update(c, h);

            notif.kirim(c, h, TargetNotifikasi.PELAPOR, TipeNotifikasi.VERIFIKASI, "Barang Anda kemungkinan ditemukan",
                    "Penemu berhasil memverifikasi barang untuk laporan " + h.getKode() + ". Barang akan diserahkan ke pos admin; "
                    + "datang membawa identitas dan PIN laporan.");
            notif.kirim(c, t, TargetNotifikasi.PENEMU, TipeNotifikasi.VERIFIKASI, "Verifikasi berhasil",
                    "Serahkan barang ke pos admin. Kode laporan penemuan: " + kodeT + ".");
            notif.kirim(c, h, TargetNotifikasi.ADMIN, TipeNotifikasi.VERIFIKASI, "Verifikasi online berhasil",
                    h.getKode() + " <-> " + kodeT + " terverifikasi; menunggu barang diserahkan ke pos.");
            log.catatPublik(c, Role.PENEMU, nama, "VERIFIKASI_BERHASIL", "pencocokan", p.getId(), h.getKode() + " <-> " + kodeT);
            hasil.setKredensialPenemuan(kodeT, pin);
            return hasil;
        });
    }

    /** Pertanyaan untuk dialog verifikasi di pos. */
    public List<String> pertanyaanUntukPencocokan(Admin admin, int pencocokanId) {
        Akses.pastikanAdmin(admin);
        return db().baca(c -> {
            List<String> qs = new ArrayList<>();
            for (PertanyaanVerifikasi q : matching.muat(c, pencocokanId).getHilang().getPertanyaan()) qs.add(q.getPertanyaan());
            return qs;
        });
    }

    /** FR-13: admin mengisi jawaban penemu/barang fisik untuk kandidat otomatis. */
    public HasilVerifikasi verifikasiDiPos(int pencocokanId, Admin admin, List<String> jawaban) {
        Akses.pastikanAdmin(admin);
        return db().tx(c -> {
            Pencocokan p = matching.muat(c, pencocokanId);
            if (p.getStatus() != StatusPencocokan.KANDIDAT)
                throw new AturanBisnisException("Hanya kandidat berstatus KANDIDAT yang dapat diverifikasi.");
            if (!p.getTemuan().isBarangDiterima())
                throw new AturanBisnisException("Barang temuan belum dikonfirmasi diterima.");
            LaporanKehilangan h = p.getHilang();
            HasilVerifikasi hasil = VerifikasiFactory.untuk(h.getBarang()).verifikasi(h.getPertanyaan(), petaJawaban(jawaban));
            percobaanRepo.simpan(c, new PercobaanVerifikasi(h.getId(), JalurVerifikasi.ADMIN_POS, admin.getNama(), "-", hasil.isLolos()));
            log.catatAdmin(c, admin, hasil.isLolos() ? "VERIFIKASI_POS_BERHASIL" : "VERIFIKASI_POS_GAGAL", "pencocokan", p.getId(),
                    h.getKode() + " <-> " + p.getTemuan().getKode());
            if (hasil.isLolos()) setujui(c, p, JalurVerifikasi.ADMIN_POS, admin, "Verifikasi di pos");
            return hasil;
        });
    }

    /** FR-13: keputusan manual admin (override), wajib dengan catatan dan tercatat di log. */
    public void verifikasiManual(int pencocokanId, Admin admin, boolean setuju, String catatan) {
        Akses.pastikanAdmin(admin);
        String cat = Validator.wajib(catatan, "Catatan", 255);
        db().tx(c -> {
            Pencocokan p = matching.muat(c, pencocokanId);
            if (p.getStatus() != StatusPencocokan.KANDIDAT)
                throw new AturanBisnisException("Hanya kandidat berstatus KANDIDAT yang dapat diputuskan manual.");
            LaporanKehilangan h = p.getHilang();
            percobaanRepo.simpan(c, new PercobaanVerifikasi(h.getId(), JalurVerifikasi.ADMIN_MANUAL, admin.getNama(), "-", setuju));
            if (setuju) {
                setujui(c, p, JalurVerifikasi.ADMIN_MANUAL, admin, cat);
            } else {
                p.ubahStatus(StatusPencocokan.DITOLAK);
                p.setCatatan(cat);
                p.setDiprosesOleh(admin.getId());
                pRepo.update(c, p);
                matching.pulihkan(c, p.getHilang());
                matching.pulihkan(c, p.getTemuan());
            }
            log.catatAdmin(c, admin, setuju ? "VERIFIKASI_MANUAL_SETUJU" : "VERIFIKASI_MANUAL_TOLAK", "pencocokan", p.getId(), cat);
            return null;
        });
    }

    /** Admin membuka kunci verifikasi online (mitigasi penyalahgunaan penguncian). */
    public void bukaKunci(Admin admin, int laporanKehilanganId) {
        Akses.pastikanAdmin(admin);
        db().tx(c -> {
            Laporan l = lRepo.cariById(c, laporanKehilanganId).orElseThrow(() -> new DataTidakDitemukanException("Laporan tidak ditemukan."));
            if (!(l instanceof LaporanKehilangan)) throw new AturanBisnisException("Hanya laporan kehilangan yang dapat dibuka kuncinya.");
            ((LaporanKehilangan) l).bukaKunci();
            lRepo.update(c, l);
            log.catatAdmin(c, admin, "BUKA_KUNCI", "laporan", l.getId(), l.getKode());
            return null;
        });
    }

    // ---------- helper ----------
    private void setujui(Connection c, Pencocokan p, JalurVerifikasi via, Admin admin, String catatan) {
        p.tandaiTerverifikasi(via, admin.getId());
        p.setCatatan(catatan);
        pRepo.update(c, p);
        LaporanKehilangan h = p.getHilang();
        LaporanPenemuan t = p.getTemuan();
        h.ubahStatus(StatusLaporan.CLAIMED);
        t.ubahStatus(StatusLaporan.CLAIMED);
        lRepo.update(c, h);
        lRepo.update(c, t);
        matching.tolakKandidatLain(c, p);
        notif.kirim(c, h, TargetNotifikasi.PELAPOR, TipeNotifikasi.VERIFIKASI, "Barang Anda terverifikasi",
                "Barang untuk laporan " + h.getKode() + " terverifikasi. Datang ke pos membawa identitas dan PIN laporan.");
        notif.kirim(c, t, TargetNotifikasi.PENEMU, TipeNotifikasi.VERIFIKASI, "Barang terverifikasi",
                "Barang pada laporan " + t.getKode() + " terverifikasi cocok dengan laporan kehilangan.");
    }

    private Map<Integer, String> petaJawaban(List<String> jawaban) {
        Map<Integer, String> m = new HashMap<>();
        if (jawaban != null) for (int i = 0; i < jawaban.size(); i++) m.put(i, jawaban.get(i));
        return m;
    }

    private LaporanKehilangan muatKehilangan(Connection c, String kode) {
        Laporan l = kode == null ? null : lRepo.cariByKode(c, kode.trim().toUpperCase(Locale.ROOT)).orElse(null);
        if (!(l instanceof LaporanKehilangan)) throw new DataTidakDitemukanException("Laporan kehilangan tidak ditemukan.");
        return (LaporanKehilangan) l;
    }

    private void cekBisaDiverifikasi(LaporanKehilangan h) {
        if (h.getStatus() != StatusLaporan.OPEN && h.getStatus() != StatusLaporan.MATCHED)
            throw new AturanBisnisException("Laporan ini sudah tidak menerima verifikasi (status " + h.getStatus() + ").");
        if (h.isTerkunci())
            throw new BatasPercobaanException("Verifikasi online untuk laporan ini terkunci. Silakan serahkan barang ke admin.");
    }
}

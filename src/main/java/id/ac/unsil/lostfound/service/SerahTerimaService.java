package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.exception.AturanBisnisException;
import id.ac.unsil.lostfound.exception.AutentikasiException;
import id.ac.unsil.lostfound.model.*;
import id.ac.unsil.lostfound.repository.LaporanRepository;
import id.ac.unsil.lostfound.repository.PencocokanRepository;
import id.ac.unsil.lostfound.util.DatabaseConnection;
import id.ac.unsil.lostfound.util.Validator;
import id.ac.unsil.lostfound.verification.VerifikasiFactory;

/** UC-10: serah terima dan penutupan laporan (BR-14). */
public class SerahTerimaService {
    private final PencocokanRepository pRepo;
    private final LaporanRepository lRepo;
    private final MatchingService matching;
    private final NotifikasiService notif;
    private final LogService log;

    public SerahTerimaService(PencocokanRepository pRepo, LaporanRepository lRepo, MatchingService matching,
                              NotifikasiService notif, LogService log) {
        this.pRepo = pRepo;
        this.lRepo = lRepo;
        this.matching = matching;
        this.notif = notif;
        this.log = log;
    }

    /** Syarat BR-14: (a) TERVERIFIKASI, (b) barang diterima, (c) PIN pelapor benar, (d) identitas/bukti diperiksa. */
    public void selesaikan(int pencocokanId, Admin admin, String pin, boolean buktiDiperiksa, String catatan) {
        Akses.pastikanAdmin(admin);
        DatabaseConnection.getInstance().tx(c -> {
            Pencocokan p = matching.muat(c, pencocokanId);
            LaporanKehilangan h = p.getHilang();
            LaporanPenemuan t = p.getTemuan();
            if (p.getStatus() != StatusPencocokan.TERVERIFIKASI)
                throw new AturanBisnisException("Serah terima hanya untuk pencocokan berstatus TERVERIFIKASI (saat ini " + p.getStatus() + ").");
            if (!t.isBarangDiterima())
                throw new AturanBisnisException("Barang belum dikonfirmasi diterima di pos; konfirmasi penerimaan terlebih dahulu.");
            if (!h.cekPin(pin == null ? "" : pin.trim()))
                throw new AutentikasiException("PIN pelapor salah.");
            if (!buktiDiperiksa) {
                boolean berharga = VerifikasiFactory.untuk(h.getBarang()).butuhBukti();
                throw new AturanBisnisException(berharga
                        ? "Barang berharga: identitas dan bukti kepemilikan (nomor seri/foto/identitas) wajib diperiksa."
                        : "Identitas pelapor wajib diperiksa.");
            }
            p.ubahStatus(StatusPencocokan.SELESAI);
            p.setCatatan(Validator.opsional(catatan, "Catatan", 255));
            p.setDiprosesOleh(admin.getId());
            pRepo.update(c, p);
            h.tutup(AlasanTutup.DIKEMBALIKAN);
            t.tutup(AlasanTutup.DIKEMBALIKAN);
            lRepo.update(c, h);
            lRepo.update(c, t);
            notif.kirim(c, h, TargetNotifikasi.PELAPOR, TipeNotifikasi.SERAH_TERIMA, "Barang telah diserahkan",
                    "Laporan " + h.getKode() + " selesai: barang telah dikembalikan kepada pemiliknya.");
            notif.kirim(c, t, TargetNotifikasi.PENEMU, TipeNotifikasi.SERAH_TERIMA, "Terima kasih",
                    "Laporan " + t.getKode() + " selesai: barang telah dikembalikan kepada pemiliknya.");
            log.catatAdmin(c, admin, "SERAH_TERIMA", "pencocokan", p.getId(), h.getKode() + " <-> " + t.getKode());
            return null;
        });
    }

    /** Serah terima ditolak (bukti tidak memadai): pencocokan DITOLAK, laporan kembali MATCHED/OPEN. */
    public void tolak(int pencocokanId, Admin admin, String catatan) {
        Akses.pastikanAdmin(admin);
        String cat = Validator.wajib(catatan, "Catatan", 255);
        DatabaseConnection.getInstance().tx(c -> {
            Pencocokan p = matching.muat(c, pencocokanId);
            if (p.getStatus() != StatusPencocokan.TERVERIFIKASI)
                throw new AturanBisnisException("Hanya pencocokan TERVERIFIKASI yang dapat ditolak pada tahap serah terima.");
            p.ubahStatus(StatusPencocokan.DITOLAK);
            p.setCatatan(cat);
            p.setDiprosesOleh(admin.getId());
            pRepo.update(c, p);
            matching.pulihkan(c, p.getHilang());
            matching.pulihkan(c, p.getTemuan());
            notif.kirim(c, p.getHilang(), TargetNotifikasi.PELAPOR, TipeNotifikasi.SERAH_TERIMA, "Serah terima ditolak",
                    "Serah terima untuk laporan " + p.getHilang().getKode() + " ditolak admin: " + cat);
            log.catatAdmin(c, admin, "SERAH_TERIMA_DITOLAK", "pencocokan", p.getId(), cat);
            return null;
        });
    }
}

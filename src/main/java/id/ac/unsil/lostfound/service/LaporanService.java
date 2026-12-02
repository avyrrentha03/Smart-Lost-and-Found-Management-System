package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.exception.*;
import id.ac.unsil.lostfound.model.*;
import id.ac.unsil.lostfound.repository.LaporanRepository;
import id.ac.unsil.lostfound.repository.LokasiRepository;
import id.ac.unsil.lostfound.util.DatabaseConnection;
import id.ac.unsil.lostfound.util.HashUtil;
import id.ac.unsil.lostfound.util.Konfigurasi;
import id.ac.unsil.lostfound.util.Validator;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LaporanService {
    private final LaporanRepository repo;
    private final LokasiRepository lokasiRepo;
    private final MatchingService matching;
    private final NotifikasiService notif;
    private final KonfigurasiService konf;
    private final LogService log;

    public LaporanService(LaporanRepository repo, LokasiRepository lokasiRepo, MatchingService matching,
                          NotifikasiService notif, KonfigurasiService konf, LogService log) {
        this.repo = repo;
        this.lokasiRepo = lokasiRepo;
        this.matching = matching;
        this.notif = notif;
        this.konf = konf;
        this.log = log;
    }

    private DatabaseConnection db() { return DatabaseConnection.getInstance(); }

    public List<Lokasi> daftarLokasi() { return db().baca(lokasiRepo::semua); }

    // ---------- pembuatan ----------
    /** UC-02 / FR-03: laporan kehilangan, tanpa login; mengembalikan kode + PIN. */
    public HasilBuat buatKehilangan(DataLaporan d) {
        Validator.validasiKehilangan(d);
        return db().tx(c -> {
            Lokasi lok = lokasi(c, d.lokasiId);
            List<PertanyaanVerifikasi> qs = new ArrayList<>();
            for (int i = 0; i < d.pertanyaan.size(); i++)
                qs.add(PertanyaanVerifikasi.baru(d.pertanyaan.get(i), d.jawaban.get(i)));
            String pin = HashUtil.buatPin();
            String kode = kodeBaru(c, "LH");
            LaporanKehilangan l = new LaporanKehilangan(kode, new Pelapor(d.nama.trim(), d.kontak.trim(), d.identitas.trim()),
                    barang(d), lok, d.waktu, HashUtil.hashSandi(pin), qs);
            repo.simpan(c, l);
            log.catatPublik(c, Role.PELAPOR, l.getPihak().getNama(), "BUAT_KEHILANGAN", "laporan", l.getId(), kode);
            int kandidat = matching.jalankanUntuk(c, l).size();
            return new HasilBuat(kode, pin, kandidat);
        });
    }

    /** UC-05 / FR-07: laporan penemuan baru (jalur otomatis); menunggu konfirmasi penerimaan admin. */
    public HasilBuat buatPenemuanBaru(DataLaporan d) {
        Validator.validasiIsi(d, false);
        return db().tx(c -> {
            Lokasi lok = lokasi(c, d.lokasiId);
            String pin = HashUtil.buatPin();
            String kode = kodeBaru(c, "TM");
            LaporanPenemuan t = new LaporanPenemuan(kode, new Penemu(d.nama.trim(), d.kontak.trim(), null), barang(d), lok,
                    d.waktu, HashUtil.hashSandi(pin), StatusLaporan.OPEN);
            repo.simpan(c, t);
            log.catatPublik(c, Role.PENEMU, t.getPihak().getNama(), "BUAT_PENEMUAN", "laporan", t.getId(), kode);
            notif.kirim(c, t, TargetNotifikasi.ADMIN, TipeNotifikasi.SISTEM, "Laporan penemuan baru",
                    kode + " menunggu penyerahan dan konfirmasi penerimaan barang.");
            return new HasilBuat(kode, pin, 0);
        });
    }

    // ---------- akses dengan kode + PIN ----------
    /** FR-08: pesan galat sama untuk kode tidak ada dan PIN salah. */
    public Laporan bukaLaporan(String kode, String pin) {
        return db().baca(c -> terotentikasi(c, kode, pin));
    }

    public Laporan ubah(String kode, String pin, DataLaporan d) {
        return db().tx(c -> {
            Laporan l = terotentikasi(c, kode, pin);
            if (!l.bisaDiubah())
                throw new AturanBisnisException("Laporan berstatus " + l.getStatus() + " tidak dapat diubah; hanya laporan OPEN.");
            boolean kh = l instanceof LaporanKehilangan;
            Validator.validasiIsi(d, kh);
            if (kh && Barang.jumlahPertanyaanUntuk(d.kategori) != l.getBarang().getJumlahPertanyaan())
                throw new AturanBisnisException("Kategori tidak dapat diubah ke jenis dengan jumlah pertanyaan verifikasi berbeda; buat laporan baru.");
            Pengguna pihak = kh ? new Pelapor(d.nama.trim(), d.kontak.trim(), d.identitas.trim()) : new Penemu(d.nama.trim(), d.kontak.trim(), null);
            l.perbaruiData(pihak, barang(d), lokasi(c, d.lokasiId), d.waktu);
            repo.update(c, l);
            log.catatPublik(c, kh ? Role.PELAPOR : Role.PENEMU, pihak.getNama(), "UBAH_LAPORAN", "laporan", l.getId(), l.getKode());
            if (kh) matching.jalankanUntuk(c, l);
            return repo.cariById(c, l.getId()).orElseThrow();
        });
    }

    public void batalkan(String kode, String pin) {
        db().tx(c -> {
            Laporan l = terotentikasi(c, kode, pin);
            if (!l.bisaDiubah())
                throw new AturanBisnisException("Laporan berstatus " + l.getStatus() + " tidak dapat dibatalkan; hanya laporan OPEN.");
            l.tutup(AlasanTutup.DIBATALKAN);
            repo.update(c, l);
            matching.tolakSemuaAktif(c, l, "Laporan dibatalkan pemilik");
            log.catatPublik(c, l instanceof LaporanKehilangan ? Role.PELAPOR : Role.PENEMU, l.getPihak().getNama(),
                    "BATALKAN_LAPORAN", "laporan", l.getId(), l.getKode());
            return null;
        });
    }

    // ---------- beranda publik (BR-12) ----------
    public List<Map<String, String>> daftarPublikKehilangan(FilterPublik f) {
        FilterPublik filter = f == null ? FilterPublik.kosong() : f;
        return db().baca(c -> {
            List<Map<String, String>> hasil = new ArrayList<>();
            for (Laporan l : repo.daftarByJenisStatus(c, "KEHILANGAN", StatusLaporan.OPEN, StatusLaporan.MATCHED)) {
                LaporanKehilangan h = (LaporanKehilangan) l;
                if (cocokFilter(h, filter)) hasil.add(h.tampilanPublik());
            }
            return hasil;
        });
    }

    static boolean cocokFilter(LaporanKehilangan h, FilterPublik f) {
        Barang b = h.getBarang();
        if (f.kategori() != null && b.getKategori() != f.kategori()) return false;
        if (f.warna() != null && b.getWarna() != f.warna()) return false;
        if (f.lokasiId() != null && h.getLokasi().getId() != f.lokasiId()) return false;
        if (f.tanggal() != null && h.getWaktuKejadian().toLocalDate().isAfter(f.tanggal())) return false;
        if (f.kataKunci() != null && !f.kataKunci().isBlank()) {
            String kata = f.kataKunci().trim().toLowerCase(Locale.ROOT);
            String gabung = (h.getKode() + " " + b.getNama() + " " + nz(b.getMerek()) + " " + nz(b.getDeskripsi()) + " "
                    + b.getKategori() + " " + h.getLokasi().getNama()).toLowerCase(Locale.ROOT);
            if (!gabung.contains(kata)) return false;
        }
        return true;
    }

    // ---------- admin ----------
    public void konfirmasiPenerimaan(int laporanId, Admin admin, String lokasiSimpan) {
        Akses.pastikanAdmin(admin);
        db().tx(c -> {
            Laporan l = repo.cariById(c, laporanId).orElseThrow(() -> new DataTidakDitemukanException("Laporan tidak ditemukan."));
            if (!(l instanceof LaporanPenemuan)) throw new AturanBisnisException("Hanya laporan penemuan yang dapat dikonfirmasi penerimaannya.");
            LaporanPenemuan t = (LaporanPenemuan) l;
            Konfigurasi k = konf.muat(c);
            t.konfirmasiDiterima(LocalDate.now(), k.batasSimpanHari(), Validator.opsional(lokasiSimpan, "Lokasi simpan", 100));
            repo.update(c, t);
            log.catatAdmin(c, admin, "TERIMA_BARANG", "laporan", t.getId(), t.getKode() + ", batas simpan " + t.getBatasSimpan());
            notif.kirim(c, t, TargetNotifikasi.PENEMU, TipeNotifikasi.SERAH_TERIMA, "Barang diterima",
                    "Barang pada laporan " + t.getKode() + " telah diterima di pos. Disimpan sampai " + t.getBatasSimpan() + ".");
            if (t.getStatus() == StatusLaporan.CLAIMED) {
                for (Pencocokan p : matching.aktifUntuk(c, t)) {
                    notif.kirim(c, p.getHilang(), TargetNotifikasi.PELAPOR, TipeNotifikasi.SERAH_TERIMA, "Barang siap diambil",
                            "Barang untuk laporan " + p.getHilang().getKode() + " sudah ada di pos. Datang membawa identitas dan PIN laporan.");
                }
            } else {
                matching.jalankanUntuk(c, t);
            }
            return null;
        });
    }

    public List<LaporanPenemuan> penemuanBelumDiterima(Admin admin) {
        Akses.pastikanAdmin(admin);
        return db().baca(repo::penemuanBelumDiterima);
    }

    /** BR-01 (dipanggil otomatis saat aplikasi mulai). */
    public int prosesKedaluwarsa() { return prosesKedaluwarsa(null); }

    public int prosesKedaluwarsa(Admin admin) {
        if (admin != null) Akses.pastikanAdmin(admin);
        return db().tx(c -> {
            int n = 0;
            for (LaporanPenemuan t : repo.penemuanKedaluwarsa(c, LocalDate.now())) {
                List<Laporan> lawan = matching.tolakSemuaAktif(c, t, "Barang temuan kedaluwarsa");
                t.tutup(AlasanTutup.KEDALUWARSA);
                repo.update(c, t);
                notif.kirim(c, t, TargetNotifikasi.PENEMU, TipeNotifikasi.SISTEM, "Laporan kedaluwarsa",
                        "Laporan " + t.getKode() + " ditutup karena melewati batas simpan.");
                for (Laporan o : lawan) {
                    if (o instanceof LaporanKehilangan)
                        notif.kirim(c, o, TargetNotifikasi.PELAPOR, TipeNotifikasi.SISTEM, "Kandidat kedaluwarsa",
                                "Barang kandidat untuk laporan " + o.getKode() + " telah melewati batas simpan.");
                }
                String detail = t.getKode() + " kedaluwarsa";
                if (admin != null) log.catatAdmin(c, admin, "KEDALUWARSA", "laporan", t.getId(), detail);
                else log.catat(c, Role.SISTEM, "Sistem", null, "KEDALUWARSA", "laporan", t.getId(), detail);
                n++;
            }
            return n;
        });
    }

    /** FR-19: seluruh laporan dengan data privat; hanya admin. */
    public List<Laporan> cariSemua(FilterAdmin f, Admin admin) {
        Akses.pastikanAdmin(admin);
        FilterAdmin filter = f == null ? new FilterAdmin(null, null, null) : f;
        return db().baca(c -> {
            List<Laporan> hasil = new ArrayList<>();
            for (Laporan l : repo.semua(c)) {
                if (filter.jenis() != null && !filter.jenis().equals(l.getJenis())) continue;
                if (filter.status() != null && l.getStatus() != filter.status()) continue;
                if (filter.kata() != null && !filter.kata().isBlank()) {
                    String kata = filter.kata().trim().toLowerCase(Locale.ROOT);
                    String gabung = (l.getKode() + " " + l.getPihak().getNama() + " " + l.getPihak().getKontak() + " "
                            + nz(l.getPihak().getIdentitas()) + " " + l.getBarang().getNama()).toLowerCase(Locale.ROOT);
                    if (!gabung.contains(kata)) continue;
                }
                hasil.add(l);
            }
            return hasil;
        });
    }

    // ---------- helper ----------
    private Laporan terotentikasi(Connection c, String kode, String pin) {
        Laporan l = kode == null ? null : repo.cariByKode(c, kode.trim().toUpperCase(Locale.ROOT)).orElse(null);
        if (l == null || !l.cekPin(pin == null ? "" : pin.trim())) throw new AutentikasiException("Kode atau PIN salah.");
        return l;
    }

    private Lokasi lokasi(Connection c, int id) {
        return lokasiRepo.cariById(c, id).orElseThrow(() -> new ValidasiException("Lokasi tidak ditemukan."));
    }

    private Barang barang(DataLaporan d) {
        return Barang.buat(0, d.namaBarang.trim(), d.kategori, d.warna, Validator.opsional(d.merek, "Merek", 60),
                Validator.opsional(d.deskripsi, "Deskripsi", 2000), Validator.opsional(d.ciriKhusus, "Ciri khusus", 2000),
                Validator.opsional(d.nomorSeri, "Nomor seri", 60), Validator.opsional(d.fotoPath, "Path foto", 255));
    }

    private String kodeBaru(Connection c, String awalan) {
        LocalDate hari = LocalDate.now();
        String prefix = awalan + "-" + hari.format(java.time.format.DateTimeFormatter.BASIC_ISO_DATE) + "-";
        return HashUtil.buatKode(awalan, hari, repo.nomorBerikut(c, prefix));
    }

    private static String nz(String s) { return s == null ? "" : s; }
}

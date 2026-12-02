package id.ac.unsil.lostfound.model;

import id.ac.unsil.lostfound.exception.ValidasiException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LaporanKehilangan extends Laporan {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private int percobaanVerifikasi;
    private boolean terkunci;
    private final List<PertanyaanVerifikasi> pertanyaan = new ArrayList<>();

    /** Laporan baru: jumlah pertanyaan wajib sesuai jenis barang (komposisi, BR-04). */
    public LaporanKehilangan(String kode, Pengguna pihak, Barang barang, Lokasi lokasi, LocalDateTime waktu,
                             String pinHash, List<PertanyaanVerifikasi> pertanyaan) {
        super(kode, pihak, barang, lokasi, waktu, pinHash, StatusLaporan.OPEN);
        if (pertanyaan == null || pertanyaan.size() != barang.getJumlahPertanyaan())
            throw new ValidasiException("Barang ini wajib memiliki " + barang.getJumlahPertanyaan() + " pertanyaan verifikasi.");
        this.pertanyaan.addAll(pertanyaan);
    }

    /** Laporan hasil query. */
    public LaporanKehilangan(int id, String kode, Pengguna pihak, Barang barang, Lokasi lokasi, LocalDateTime waktu,
                             String pinHash, StatusLaporan status, AlasanTutup alasan, LocalDateTime dibuatPada,
                             int percobaan, boolean terkunci, List<PertanyaanVerifikasi> pertanyaan) {
        super(id, kode, pihak, barang, lokasi, waktu, pinHash, status, alasan, dibuatPada);
        this.percobaanVerifikasi = percobaan;
        this.terkunci = terkunci;
        if (pertanyaan != null) this.pertanyaan.addAll(pertanyaan);
    }

    @Override public String getJenis() { return "KEHILANGAN"; }

    public int getPercobaanVerifikasi() { return percobaanVerifikasi; }
    public boolean isTerkunci() { return terkunci; }
    public List<PertanyaanVerifikasi> getPertanyaan() { return Collections.unmodifiableList(pertanyaan); }

    /** Satu-satunya cara menaikkan jumlah percobaan (enkapsulasi). */
    public void tambahPercobaan() { percobaanVerifikasi++; }
    public void kunci() { terkunci = true; }

    /** Admin membuka kunci verifikasi online (mitigasi penyalahgunaan). */
    public void bukaKunci() {
        terkunci = false;
        percobaanVerifikasi = 0;
    }

    public int sisaPercobaan(int maks) { return Math.max(0, maks - percobaanVerifikasi); }

    /** BR-12: hanya data publik. Ciri khusus, nomor seri, pertanyaan/jawaban, foto, identitas, kontak TIDAK disertakan. */
    public Map<String, String> tampilanPublik() {
        Map<String, String> m = new LinkedHashMap<>();
        Barang b = getBarang();
        m.put("kode", getKode());
        m.put("nama", b.getNama());
        m.put("kategori", b.getKategori().toString());
        m.put("warna", b.getWarna().toString());
        m.put("merek", b.getMerek() == null ? "-" : b.getMerek());
        m.put("deskripsi", b.getDeskripsi() == null ? "-" : b.getDeskripsi());
        m.put("lokasi", getLokasi().getNama());
        m.put("waktu", getWaktuKejadian().format(FMT));
        m.put("status", getStatus().toString());
        m.put("terkunci", terkunci ? "ya" : "tidak");
        return m;
    }
}

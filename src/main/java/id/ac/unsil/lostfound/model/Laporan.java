package id.ac.unsil.lostfound.model;

import id.ac.unsil.lostfound.exception.AturanBisnisException;
import id.ac.unsil.lostfound.exception.StatusTidakValidException;
import id.ac.unsil.lostfound.util.HashUtil;
import java.time.LocalDateTime;

/** Kelas abstrak laporan (kehilangan/penemuan). Status hanya berubah lewat {@link #ubahStatus}. */
public abstract class Laporan {
    private int id;
    private final String kode;
    private Pengguna pihak;
    private Barang barang;
    private Lokasi lokasi;
    private LocalDateTime waktuKejadian;
    private StatusLaporan status;
    private AlasanTutup alasanTutup;
    private final String pinHash;
    private final LocalDateTime dibuatPada;

    /** Konstruktor untuk laporan baru (belum punya id). */
    protected Laporan(String kode, Pengguna pihak, Barang barang, Lokasi lokasi, LocalDateTime waktuKejadian,
                      String pinHash, StatusLaporan statusAwal) {
        this(0, kode, pihak, barang, lokasi, waktuKejadian, pinHash, statusAwal, null, LocalDateTime.now());
    }

    /** Konstruktor untuk data hasil query (dengan id). */
    protected Laporan(int id, String kode, Pengguna pihak, Barang barang, Lokasi lokasi, LocalDateTime waktuKejadian,
                      String pinHash, StatusLaporan status, AlasanTutup alasanTutup, LocalDateTime dibuatPada) {
        this.id = id;
        this.kode = kode;
        this.pihak = pihak;
        this.barang = barang;
        this.lokasi = lokasi;
        this.waktuKejadian = waktuKejadian;
        this.pinHash = pinHash;
        this.status = status;
        this.alasanTutup = alasanTutup;
        this.dibuatPada = dibuatPada;
    }

    public abstract String getJenis();

    public boolean cekPin(String pin) { return pin != null && HashUtil.cocokSandi(pin, pinHash); }

    /** Mengubah status dengan validasi transisi (PRD Bagian 9). */
    public void ubahStatus(StatusLaporan baru) {
        if (baru == status) return;
        if (!status.bolehKe(baru))
            throw new StatusTidakValidException("Status tidak dapat diubah dari " + status + " ke " + baru + ".");
        status = baru;
    }

    public void tutup(AlasanTutup alasan) {
        ubahStatus(StatusLaporan.CLOSED);
        this.alasanTutup = alasan;
    }

    /** BR-05: hanya laporan berstatus OPEN yang dapat diubah/dibatalkan. */
    public boolean bisaDiubah() { return status == StatusLaporan.OPEN; }

    public void perbaruiData(Pengguna pihakBaru, Barang barangBaru, Lokasi lokasiBaru, LocalDateTime waktuBaru) {
        if (!bisaDiubah())
            throw new AturanBisnisException("Laporan berstatus " + status + " tidak dapat diubah; hanya laporan OPEN.");
        barangBaru.setId(barang.getId());
        this.pihak = pihakBaru;
        this.barang = barangBaru;
        this.lokasi = lokasiBaru;
        this.waktuKejadian = waktuBaru;
    }

    public int getId() { return id; }
    public void setId(int id) { if (this.id == 0) this.id = id; }
    public String getKode() { return kode; }
    public Pengguna getPihak() { return pihak; }
    public Barang getBarang() { return barang; }
    public Lokasi getLokasi() { return lokasi; }
    public LocalDateTime getWaktuKejadian() { return waktuKejadian; }
    public StatusLaporan getStatus() { return status; }
    public AlasanTutup getAlasanTutup() { return alasanTutup; }
    public String getPinHash() { return pinHash; }
    public LocalDateTime getDibuatPada() { return dibuatPada; }

    @Override public String toString() { return kode + " [" + status + "] " + barang.getNama(); }
}

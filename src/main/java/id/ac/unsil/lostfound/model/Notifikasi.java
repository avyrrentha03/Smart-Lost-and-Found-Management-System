package id.ac.unsil.lostfound.model;

import java.time.LocalDateTime;

public class Notifikasi {
    private int id;
    private final Integer laporanId;
    private final TargetNotifikasi untuk;
    private final TipeNotifikasi tipe;
    private final String judul;
    private final String pesan;
    private boolean dibaca;
    private final LocalDateTime waktu;

    public Notifikasi(int id, Integer laporanId, TargetNotifikasi untuk, TipeNotifikasi tipe, String judul,
                      String pesan, boolean dibaca, LocalDateTime waktu) {
        this.id = id;
        this.laporanId = laporanId;
        this.untuk = untuk;
        this.tipe = tipe;
        this.judul = judul;
        this.pesan = pesan;
        this.dibaca = dibaca;
        this.waktu = waktu;
    }

    public Notifikasi(Integer laporanId, TargetNotifikasi untuk, TipeNotifikasi tipe, String judul, String pesan) {
        this(0, laporanId, untuk, tipe, judul, pesan, false, LocalDateTime.now());
    }

    public int getId() { return id; }
    public void setId(int id) { if (this.id == 0) this.id = id; }
    public Integer getLaporanId() { return laporanId; }
    public TargetNotifikasi getUntuk() { return untuk; }
    public TipeNotifikasi getTipe() { return tipe; }
    public String getJudul() { return judul; }
    public String getPesan() { return pesan; }
    public boolean isDibaca() { return dibaca; }
    public LocalDateTime getWaktu() { return waktu; }
}

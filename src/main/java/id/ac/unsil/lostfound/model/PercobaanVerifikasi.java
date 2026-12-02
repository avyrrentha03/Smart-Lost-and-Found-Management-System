package id.ac.unsil.lostfound.model;

import java.time.LocalDateTime;

public class PercobaanVerifikasi {
    private int id;
    private final int laporanHilangId;
    private final JalurVerifikasi jalur;
    private final String namaPelaku;
    private final String kontakPelaku;
    private final boolean berhasil;
    private final LocalDateTime waktu;

    public PercobaanVerifikasi(int laporanHilangId, JalurVerifikasi jalur, String namaPelaku, String kontakPelaku, boolean berhasil) {
        this.laporanHilangId = laporanHilangId;
        this.jalur = jalur;
        this.namaPelaku = namaPelaku;
        this.kontakPelaku = kontakPelaku;
        this.berhasil = berhasil;
        this.waktu = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { if (this.id == 0) this.id = id; }
    public int getLaporanHilangId() { return laporanHilangId; }
    public JalurVerifikasi getJalur() { return jalur; }
    public String getNamaPelaku() { return namaPelaku; }
    public String getKontakPelaku() { return kontakPelaku; }
    public boolean isBerhasil() { return berhasil; }
    public LocalDateTime getWaktu() { return waktu; }
}

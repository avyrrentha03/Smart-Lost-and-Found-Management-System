package id.ac.unsil.lostfound.model;

import java.time.LocalDateTime;

public class LogAktivitas {
    private int id;
    private final Integer adminId;
    private final Role peran;
    private final String pelaku;
    private final String aksi;
    private final String entitas;
    private final Integer entitasId;
    private final String detail;
    private final LocalDateTime waktu;

    public LogAktivitas(int id, Integer adminId, Role peran, String pelaku, String aksi, String entitas,
                        Integer entitasId, String detail, LocalDateTime waktu) {
        this.id = id;
        this.adminId = adminId;
        this.peran = peran;
        this.pelaku = pelaku;
        this.aksi = aksi;
        this.entitas = entitas;
        this.entitasId = entitasId;
        this.detail = detail;
        this.waktu = waktu;
    }

    public int getId() { return id; }
    public Integer getAdminId() { return adminId; }
    public Role getPeran() { return peran; }
    public String getPelaku() { return pelaku; }
    public String getAksi() { return aksi; }
    public String getEntitas() { return entitas; }
    public Integer getEntitasId() { return entitasId; }
    public String getDetail() { return detail; }
    public LocalDateTime getWaktu() { return waktu; }
}

package id.ac.unsil.lostfound.model;

import id.ac.unsil.lostfound.exception.StatusTidakValidException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class Pencocokan {
    private int id;
    private final LaporanKehilangan hilang;
    private final LaporanPenemuan temuan;
    private final double skor;
    private final Map<String, Double> rincian = new LinkedHashMap<>();
    private StatusPencocokan status;
    private final AsalPencocokan asal;
    private JalurVerifikasi diverifikasiVia;
    private String catatan;
    private Integer diprosesOleh;
    private final LocalDateTime dibuat;

    public Pencocokan(int id, LaporanKehilangan hilang, LaporanPenemuan temuan, double skor, Map<String, Double> rincian,
                      StatusPencocokan status, AsalPencocokan asal, JalurVerifikasi via, String catatan,
                      Integer diprosesOleh, LocalDateTime dibuat) {
        this.id = id;
        this.hilang = hilang;
        this.temuan = temuan;
        this.skor = skor;
        if (rincian != null) this.rincian.putAll(rincian);
        this.status = status;
        this.asal = asal;
        this.diverifikasiVia = via;
        this.catatan = catatan;
        this.diprosesOleh = diprosesOleh;
        this.dibuat = dibuat;
    }

    public Pencocokan(LaporanKehilangan hilang, LaporanPenemuan temuan, double skor, Map<String, Double> rincian,
                      StatusPencocokan status, AsalPencocokan asal) {
        this(0, hilang, temuan, skor, rincian, status, asal, null, null, null, LocalDateTime.now());
    }

    /** KANDIDAT -> TERVERIFIKASI -> SELESAI; DITOLAK dari KANDIDAT/TERVERIFIKASI. */
    public void ubahStatus(StatusPencocokan baru) {
        boolean ok = (status == StatusPencocokan.KANDIDAT && (baru == StatusPencocokan.TERVERIFIKASI || baru == StatusPencocokan.DITOLAK))
                || (status == StatusPencocokan.TERVERIFIKASI && (baru == StatusPencocokan.SELESAI || baru == StatusPencocokan.DITOLAK));
        if (!ok) throw new StatusTidakValidException("Status pencocokan tidak dapat diubah dari " + status + " ke " + baru + ".");
        status = baru;
    }

    public void tandaiTerverifikasi(JalurVerifikasi via, Integer adminId) {
        ubahStatus(StatusPencocokan.TERVERIFIKASI);
        this.diverifikasiVia = via;
        this.diprosesOleh = adminId;
    }

    public boolean aktif() { return status == StatusPencocokan.KANDIDAT || status == StatusPencocokan.TERVERIFIKASI; }

    public String getLabel() {
        if (skor >= 80) return "Sangat mirip";
        if (skor >= 60) return "Mirip";
        return "Rendah";
    }

    public int getId() { return id; }
    public void setId(int id) { if (this.id == 0) this.id = id; }
    public LaporanKehilangan getHilang() { return hilang; }
    public LaporanPenemuan getTemuan() { return temuan; }
    public double getSkor() { return skor; }
    public Map<String, Double> getRincian() { return rincian; }
    public StatusPencocokan getStatus() { return status; }
    public AsalPencocokan getAsal() { return asal; }
    public JalurVerifikasi getDiverifikasiVia() { return diverifikasiVia; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public Integer getDiprosesOleh() { return diprosesOleh; }
    public void setDiprosesOleh(Integer id) { this.diprosesOleh = id; }
    public LocalDateTime getDibuat() { return dibuat; }
}

package id.ac.unsil.lostfound.matching;

import id.ac.unsil.lostfound.model.LaporanKehilangan;
import id.ac.unsil.lostfound.model.LaporanPenemuan;
import java.util.LinkedHashMap;
import java.util.Map;

/** Hasil penilaian satu pasangan laporan. Urutan alami: skor menaik (gunakan reversed untuk menurun). */
public class HasilCocok implements Comparable<HasilCocok> {
    private final LaporanKehilangan hilang;
    private final LaporanPenemuan temuan;
    private final double skor;
    private final Map<String, Double> rincian;
    private final boolean layak;

    public HasilCocok(LaporanKehilangan hilang, LaporanPenemuan temuan, double skor, Map<String, Double> rincian, boolean layak) {
        this.hilang = hilang;
        this.temuan = temuan;
        this.skor = skor;
        this.rincian = new LinkedHashMap<>(rincian);
        this.layak = layak;
    }

    public LaporanKehilangan getHilang() { return hilang; }
    public LaporanPenemuan getTemuan() { return temuan; }
    public double getSkor() { return skor; }
    public Map<String, Double> getRincian() { return rincian; }
    /** false bila syarat mutlak (kategori sama) tidak terpenuhi. */
    public boolean isLayak() { return layak; }

    public String getLabel() {
        if (skor >= 80) return "Sangat mirip";
        if (skor >= 60) return "Mirip";
        return "Rendah";
    }

    @Override public int compareTo(HasilCocok o) { return Double.compare(skor, o.skor); }
}

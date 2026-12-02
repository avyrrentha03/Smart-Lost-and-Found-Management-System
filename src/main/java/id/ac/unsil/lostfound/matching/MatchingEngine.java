package id.ac.unsil.lostfound.matching;

import id.ac.unsil.lostfound.model.LaporanKehilangan;
import id.ac.unsil.lostfound.model.LaporanPenemuan;
import id.ac.unsil.lostfound.util.Konfigurasi;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Menghitung skor kecocokan berbobot. Agregasi: penilai dapat dipakai ulang di luar engine. */
public class MatchingEngine {
    private final List<PenilaiKriteria> penilai;
    private final double ambang;

    public MatchingEngine(List<PenilaiKriteria> penilai, double ambang) {
        this.penilai = new ArrayList<>(penilai);
        this.ambang = ambang;
    }

    /** Membangun engine dengan bobot dan ambang dari konfigurasi (BR-11). */
    public static MatchingEngine dari(Konfigurasi k) {
        return new MatchingEngine(List.of(
                new KategoriPenilai(k.getDouble("bobot_kategori")),
                new WarnaPenilai(k.getDouble("bobot_warna")),
                new LokasiPenilai(k.getDouble("bobot_lokasi")),
                new WaktuPenilai(k.getDouble("bobot_waktu"))), k.ambangSkor());
    }

    public double getAmbang() { return ambang; }

    public HasilCocok hitung(LaporanKehilangan h, LaporanPenemuan t) {
        Map<String, Double> rincian = new LinkedHashMap<>();
        boolean layak = h.getBarang().getKategori() == t.getBarang().getKategori(); // BR-06
        double total = 0;
        for (PenilaiKriteria p : penilai) {
            double s = layak ? p.hitungSkor(h, t) : 0.0;
            rincian.put(p.getNama(), s);
            total += s;
        }
        return new HasilCocok(h, t, layak ? total : 0.0, rincian, layak);
    }

    public boolean lolosAmbang(HasilCocok r) { return r.isLayak() && r.getSkor() >= ambang; }

    public List<HasilCocok> cariKandidat(LaporanKehilangan h, List<LaporanPenemuan> daftarTemuan) {
        List<HasilCocok> hasil = new ArrayList<>();
        for (LaporanPenemuan t : daftarTemuan) {
            HasilCocok r = hitung(h, t);
            if (lolosAmbang(r)) hasil.add(r);
        }
        hasil.sort(Comparator.<HasilCocok>naturalOrder().reversed());
        return hasil;
    }

    public List<HasilCocok> cariKandidatUntukTemuan(LaporanPenemuan t, List<LaporanKehilangan> daftarHilang) {
        List<HasilCocok> hasil = new ArrayList<>();
        for (LaporanKehilangan h : daftarHilang) {
            HasilCocok r = hitung(h, t);
            if (lolosAmbang(r)) hasil.add(r);
        }
        hasil.sort(Comparator.<HasilCocok>naturalOrder().reversed());
        return hasil;
    }
}

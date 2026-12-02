package id.ac.unsil.lostfound.matching;

import id.ac.unsil.lostfound.model.LaporanKehilangan;
import id.ac.unsil.lostfound.model.LaporanPenemuan;

/** Strategi penilaian satu kriteria. Skor = nilaiRelatif (0..1) x bobot. */
public abstract class PenilaiKriteria {
    private final double bobot;

    protected PenilaiKriteria(double bobot) { this.bobot = bobot; }

    public double getBobot() { return bobot; }

    public double hitungSkor(LaporanKehilangan h, LaporanPenemuan t) {
        return nilaiRelatif(h, t) * bobot;
    }

    protected abstract double nilaiRelatif(LaporanKehilangan h, LaporanPenemuan t);

    public abstract String getNama();
}

package id.ac.unsil.lostfound.matching;

import id.ac.unsil.lostfound.model.LaporanKehilangan;
import id.ac.unsil.lostfound.model.LaporanPenemuan;

/** Kategori sama = 1; beda = 0 (dan pasangan tidak dicocokkan, BR-06). */
public class KategoriPenilai extends PenilaiKriteria {
    public KategoriPenilai(double bobot) { super(bobot); }

    @Override protected double nilaiRelatif(LaporanKehilangan h, LaporanPenemuan t) {
        return h.getBarang().getKategori() == t.getBarang().getKategori() ? 1.0 : 0.0;
    }

    @Override public String getNama() { return "Kategori"; }
}

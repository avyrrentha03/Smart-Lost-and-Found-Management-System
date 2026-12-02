package id.ac.unsil.lostfound.matching;

import id.ac.unsil.lostfound.model.LaporanKehilangan;
import id.ac.unsil.lostfound.model.LaporanPenemuan;

/** Lokasi sama = 1; area sama = 0,5; lainnya = 0. */
public class LokasiPenilai extends PenilaiKriteria {
    public LokasiPenilai(double bobot) { super(bobot); }

    @Override protected double nilaiRelatif(LaporanKehilangan h, LaporanPenemuan t) {
        if (h.getLokasi().sama(t.getLokasi())) return 1.0;
        return h.getLokasi().sesamaArea(t.getLokasi()) ? 0.5 : 0.0;
    }

    @Override public String getNama() { return "Lokasi"; }
}

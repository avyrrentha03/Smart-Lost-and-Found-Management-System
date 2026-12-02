package id.ac.unsil.lostfound.matching;

import id.ac.unsil.lostfound.model.LaporanKehilangan;
import id.ac.unsil.lostfound.model.LaporanPenemuan;
import java.time.temporal.ChronoUnit;

/** Selisih hari (penemuan - kehilangan): <=1:1; <=3:0,75; <=7:0,5; <=14:0,25; lainnya atau negatif: 0 (BR-07). */
public class WaktuPenilai extends PenilaiKriteria {
    public WaktuPenilai(double bobot) { super(bobot); }

    @Override protected double nilaiRelatif(LaporanKehilangan h, LaporanPenemuan t) {
        long selisih = ChronoUnit.DAYS.between(h.getWaktuKejadian().toLocalDate(), t.getWaktuKejadian().toLocalDate());
        if (selisih < 0) return 0.0;
        if (selisih <= 1) return 1.0;
        if (selisih <= 3) return 0.75;
        if (selisih <= 7) return 0.5;
        if (selisih <= 14) return 0.25;
        return 0.0;
    }

    @Override public String getNama() { return "Waktu"; }
}

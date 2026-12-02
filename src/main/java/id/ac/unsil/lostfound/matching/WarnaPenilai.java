package id.ac.unsil.lostfound.matching;

import id.ac.unsil.lostfound.model.LaporanKehilangan;
import id.ac.unsil.lostfound.model.LaporanPenemuan;
import id.ac.unsil.lostfound.model.WarnaBarang;
import java.util.List;
import java.util.Set;

/** Sama = 1; mirip = 0,5; lainnya = 0. */
public class WarnaPenilai extends PenilaiKriteria {
    private static final List<Set<WarnaBarang>> MIRIP = List.of(
            Set.of(WarnaBarang.HITAM, WarnaBarang.ABU_ABU),
            Set.of(WarnaBarang.PUTIH, WarnaBarang.ABU_ABU),
            Set.of(WarnaBarang.COKELAT, WarnaBarang.ORANYE),
            Set.of(WarnaBarang.MERAH, WarnaBarang.PINK),
            Set.of(WarnaBarang.BIRU, WarnaBarang.UNGU));

    public WarnaPenilai(double bobot) { super(bobot); }

    @Override protected double nilaiRelatif(LaporanKehilangan h, LaporanPenemuan t) {
        WarnaBarang a = h.getBarang().getWarna();
        WarnaBarang b = t.getBarang().getWarna();
        if (a == b) return 1.0;
        for (Set<WarnaBarang> s : MIRIP) if (s.contains(a) && s.contains(b)) return 0.5;
        return 0.0;
    }

    @Override public String getNama() { return "Warna"; }
}

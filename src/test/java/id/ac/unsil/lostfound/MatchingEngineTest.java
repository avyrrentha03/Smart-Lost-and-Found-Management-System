package id.ac.unsil.lostfound;

import static org.junit.jupiter.api.Assertions.*;

import id.ac.unsil.lostfound.matching.HasilCocok;
import id.ac.unsil.lostfound.matching.MatchingEngine;
import id.ac.unsil.lostfound.model.*;
import id.ac.unsil.lostfound.util.Konfigurasi;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class MatchingEngineTest {
    private final MatchingEngine engine = MatchingEngine.dari(Konfigurasi.bawaan());
    private final LocalDateTime t0 = LocalDateTime.of(2026, 12, 1, 10, 0);

    @Test void tc06_skorContohPrd_81_25() {
        LaporanKehilangan h = TestData.hilang(KategoriBarang.ELEKTRONIK, WarnaBarang.HITAM, TestData.INFORMATIKA, t0);
        LaporanPenemuan t = TestData.temu(KategoriBarang.ELEKTRONIK, WarnaBarang.HITAM, TestData.LAB, t0.plusDays(3));
        assertEquals(81.25, engine.hitung(h, t).getSkor(), 0.0001);
        assertEquals("Sangat mirip", engine.hitung(h, t).getLabel());
    }

    @Test void tc07_kategoriBeda_tidakAdaKandidat() {
        LaporanKehilangan h = TestData.hilang(KategoriBarang.ELEKTRONIK, WarnaBarang.HITAM, TestData.INFORMATIKA, t0);
        LaporanPenemuan t = TestData.temu(KategoriBarang.DOKUMEN, WarnaBarang.HITAM, TestData.INFORMATIKA, t0);
        HasilCocok r = engine.hitung(h, t);
        assertFalse(r.isLayak());
        assertEquals(0.0, r.getSkor());
        assertTrue(engine.cariKandidat(h, List.of(t)).isEmpty());
    }

    @Test void tc08_dibawahAmbang_tidakAdaKandidat() {
        LaporanKehilangan h = TestData.hilang(KategoriBarang.KUNCI, WarnaBarang.MERAH, TestData.INFORMATIKA, t0);
        LaporanPenemuan t = TestData.temu(KategoriBarang.KUNCI, WarnaBarang.HIJAU, TestData.PERPUS, t0.plusDays(20));
        assertEquals(30.0, engine.hitung(h, t).getSkor(), 0.0001);
        assertTrue(engine.cariKandidat(h, List.of(t)).isEmpty());
    }

    @Test void tc09_diAtasAmbang_menjadiKandidat() {
        LaporanKehilangan h = TestData.hilang(KategoriBarang.KUNCI, WarnaBarang.MERAH, TestData.INFORMATIKA, t0);
        LaporanPenemuan t = TestData.temu(KategoriBarang.KUNCI, WarnaBarang.MERAH, TestData.INFORMATIKA, t0.plusDays(1));
        assertEquals(100.0, engine.hitung(h, t).getSkor(), 0.0001);
        assertEquals(1, engine.cariKandidat(h, List.of(t)).size());
    }

    @Test void waktuNegatif_bernilaiNol_danWarnaMirip() {
        LaporanKehilangan h = TestData.hilang(KategoriBarang.KUNCI, WarnaBarang.HITAM, TestData.INFORMATIKA, t0);
        LaporanPenemuan t = TestData.temu(KategoriBarang.KUNCI, WarnaBarang.ABU_ABU, TestData.INFORMATIKA, t0.minusDays(2));
        HasilCocok r = engine.hitung(h, t);
        assertEquals(0.0, r.getRincian().get("Waktu"), 0.0001);
        assertEquals(10.0, r.getRincian().get("Warna"), 0.0001);
    }

    @Test void kandidatTerurutSkorMenurun() {
        LaporanKehilangan h = TestData.hilang(KategoriBarang.KUNCI, WarnaBarang.MERAH, TestData.INFORMATIKA, t0);
        LaporanPenemuan bagus = TestData.temu(KategoriBarang.KUNCI, WarnaBarang.MERAH, TestData.INFORMATIKA, t0);
        LaporanPenemuan sedang = TestData.temu(KategoriBarang.KUNCI, WarnaBarang.MERAH, TestData.LAB, t0.plusDays(6));
        List<HasilCocok> r = engine.cariKandidat(h, List.of(sedang, bagus));
        assertEquals(2, r.size());
        assertTrue(r.get(0).getSkor() > r.get(1).getSkor());
    }
}

package id.ac.unsil.lostfound;

import static org.junit.jupiter.api.Assertions.*;

import id.ac.unsil.lostfound.model.*;
import id.ac.unsil.lostfound.verification.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class VerifikasiTest {
    private Map<Integer, String> jawaban(String... j) {
        Map<Integer, String> m = new HashMap<>();
        for (int i = 0; i < j.length; i++) m.put(i, j[i]);
        return m;
    }

    @Test void tc11_semuaBenar_lolos_normalisasiJawaban() {
        List<PertanyaanVerifikasi> q = TestData.tanya(2);
        assertTrue(new VerifikasiStandar().verifikasi(q, jawaban("  JAWABAN   1 ", "jawaban 2")).isLolos());
    }

    @Test void tc12_salahSatu_gagal() {
        List<PertanyaanVerifikasi> q = TestData.tanya(2);
        HasilVerifikasi h = new VerifikasiStandar().verifikasi(q, jawaban("Jawaban 1", "salah"));
        assertFalse(h.isLolos());
        assertEquals(1, h.getJumlahBenar());
    }

    @Test void jawabanKosong_gagal() {
        assertFalse(new VerifikasiStandar().verifikasi(TestData.tanya(2), new HashMap<>()).isLolos());
    }

    @Test void tc14_barangBerharga_tigaPertanyaan_ketat() {
        Barang elektronik = Barang.buat(0, "Laptop", KategoriBarang.ELEKTRONIK, WarnaBarang.HITAM, null, null, null, null, null);
        VerifikasiStrategy s = VerifikasiFactory.untuk(elektronik);
        assertTrue(s instanceof VerifikasiKetat);
        assertEquals(3, s.getJumlahPertanyaan());
        assertTrue(s.butuhBukti());
        assertEquals(3, elektronik.getJumlahPertanyaan());
        assertFalse(s.verifikasi(TestData.tanya(2), jawaban("Jawaban 1", "Jawaban 2")).isLolos());
        assertTrue(s.verifikasi(TestData.tanya(3), jawaban("Jawaban 1", "Jawaban 2", "Jawaban 3")).isLolos());
    }

    @Test void barangBiasa_duaPertanyaan_standar() {
        Barang kunci = Barang.buat(0, "Kunci", KategoriBarang.KUNCI, WarnaBarang.HITAM, null, null, null, null, null);
        assertTrue(VerifikasiFactory.untuk(kunci) instanceof VerifikasiStandar);
        assertEquals(2, kunci.getJumlahPertanyaan());
        assertFalse(kunci.isBerharga());
    }

    @Test void tc13_kunciSetelahTigaGagal_padaModel() {
        LaporanKehilangan h = TestData.hilang(KategoriBarang.KUNCI, WarnaBarang.HITAM, TestData.LAB, java.time.LocalDateTime.now());
        for (int i = 0; i < 3; i++) h.tambahPercobaan();
        assertEquals(0, h.sisaPercobaan(3));
        h.kunci();
        assertTrue(h.isTerkunci());
        h.bukaKunci();
        assertFalse(h.isTerkunci());
        assertEquals(3, h.sisaPercobaan(3));
    }
}

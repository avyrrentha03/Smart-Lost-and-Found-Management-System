package id.ac.unsil.lostfound;

import static org.junit.jupiter.api.Assertions.*;

import id.ac.unsil.lostfound.model.*;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PublikTest {
    @Test void tc10_tampilanPublikTidakMemuatDataPrivat() {
        LaporanKehilangan l = TestData.hilang(KategoriBarang.ELEKTRONIK, WarnaBarang.HITAM, TestData.LAB, LocalDateTime.now());
        Map<String, String> m = l.tampilanPublik();
        String semua = m.toString();
        assertFalse(semua.contains("stiker rahasia"));   // ciri khusus
        assertFalse(semua.contains("SN123"));            // nomor seri
        assertFalse(semua.contains("/foto.jpg"));        // foto
        assertFalse(semua.contains("0812"));             // kontak
        assertFalse(semua.contains("2570001"));          // NIM
        assertFalse(semua.contains("Jawaban 1"));        // jawaban
        assertFalse(semua.contains("Pertanyaan 1"));     // pertanyaan
        assertTrue(m.containsKey("kode") && m.containsKey("nama") && m.containsKey("deskripsi"));
    }
}

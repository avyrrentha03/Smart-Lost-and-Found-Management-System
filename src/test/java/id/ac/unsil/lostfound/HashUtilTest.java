package id.ac.unsil.lostfound;

import static org.junit.jupiter.api.Assertions.*;

import id.ac.unsil.lostfound.util.HashUtil;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class HashUtilTest {
    @Test void sandiDiHashDenganSaltAcak() {
        String a = HashUtil.hashSandi("rahasia"), b = HashUtil.hashSandi("rahasia");
        assertNotEquals(a, b);
        assertTrue(HashUtil.cocokSandi("rahasia", a));
        assertFalse(HashUtil.cocokSandi("salah", a));
        assertFalse(HashUtil.cocokSandi("x", "bukan-format"));
    }

    @Test void normalisasiDanHashJawaban() {
        assertEquals("merah  muda".replaceAll("\\s+", " "), HashUtil.normalisasi("  MERAH   Muda "));
        assertEquals(HashUtil.hashJawaban("Merah Muda"), HashUtil.hashJawaban("  merah   muda"));
        assertEquals(64, HashUtil.hashJawaban("a").length());
    }

    @Test void pinEnamDigitDanKode() {
        for (int i = 0; i < 50; i++) assertTrue(HashUtil.buatPin().matches("\\d{6}"));
        assertEquals("LH-20261202-007", HashUtil.buatKode("LH", LocalDate.of(2026, 12, 2), 7));
    }
}

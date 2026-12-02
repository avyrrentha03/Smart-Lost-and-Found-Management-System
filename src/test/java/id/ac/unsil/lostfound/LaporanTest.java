package id.ac.unsil.lostfound;

import static org.junit.jupiter.api.Assertions.*;

import id.ac.unsil.lostfound.exception.*;
import id.ac.unsil.lostfound.model.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class LaporanTest {
    private LaporanKehilangan lap() {
        return TestData.hilang(KategoriBarang.KUNCI, WarnaBarang.HITAM, TestData.LAB, LocalDateTime.now());
    }

    @Test void transisiStatusValid() {
        LaporanKehilangan l = lap();
        l.ubahStatus(StatusLaporan.MATCHED);
        l.ubahStatus(StatusLaporan.CLAIMED);
        l.tutup(AlasanTutup.DIKEMBALIKAN);
        assertEquals(StatusLaporan.CLOSED, l.getStatus());
        assertEquals(AlasanTutup.DIKEMBALIKAN, l.getAlasanTutup());
    }

    @Test void closedTidakBisaKembali() {
        LaporanKehilangan l = lap();
        l.tutup(AlasanTutup.DIBATALKAN);
        assertThrows(StatusTidakValidException.class, () -> l.ubahStatus(StatusLaporan.OPEN));
    }

    @Test void tc20_ubahLaporanBukanOpen_ditolak() {
        LaporanKehilangan l = lap();
        l.ubahStatus(StatusLaporan.MATCHED);
        assertFalse(l.bisaDiubah());
        Barang b = Barang.buat(0, "X", KategoriBarang.KUNCI, WarnaBarang.MERAH, null, null, null, null, null);
        assertThrows(AturanBisnisException.class, () -> l.perbaruiData(l.getPihak(), b, l.getLokasi(), l.getWaktuKejadian()));
    }

    @Test void tc05_jumlahPertanyaanHarusSesuaiJenisBarang() {
        Barang elektronik = Barang.buat(0, "HP", KategoriBarang.ELEKTRONIK, WarnaBarang.HITAM, null, null, null, null, null);
        assertThrows(ValidasiException.class, () -> new LaporanKehilangan("LH-1", new Pelapor("A", "1", "2"), elektronik,
                TestData.LAB, LocalDateTime.now(), "x", TestData.tanya(2)));
    }

    @Test void cekPin_benarDanSalah() {
        LaporanKehilangan l = lap();
        assertTrue(l.cekPin("123456"));
        assertFalse(l.cekPin("000000"));
        assertFalse(l.cekPin(null));
    }

    @Test void tc16_batasSimpan30Hari_dan_tc19_kedaluwarsa() {
        LaporanPenemuan t = TestData.temu(KategoriBarang.KUNCI, WarnaBarang.HITAM, TestData.LAB, LocalDateTime.now());
        assertFalse(t.sudahKedaluwarsa(LocalDate.now().plusDays(100)));   // belum diterima
        t.konfirmasiDiterima(LocalDate.of(2026, 12, 1), 30);
        assertEquals(LocalDate.of(2026, 12, 31), t.getBatasSimpan());
        assertFalse(t.sudahKedaluwarsa(LocalDate.of(2026, 12, 31)));
        assertTrue(t.sudahKedaluwarsa(LocalDate.of(2027, 1, 1)));
        assertThrows(AturanBisnisException.class, () -> t.konfirmasiDiterima(LocalDate.now(), 30));
    }

    @Test void statusPencocokanTransisi() {
        Pencocokan p = new Pencocokan(lap(), TestData.temu(KategoriBarang.KUNCI, WarnaBarang.HITAM, TestData.LAB, LocalDateTime.now()),
                70, null, StatusPencocokan.KANDIDAT, AsalPencocokan.OTOMATIS);
        assertThrows(StatusTidakValidException.class, () -> p.ubahStatus(StatusPencocokan.SELESAI));
        p.ubahStatus(StatusPencocokan.TERVERIFIKASI);
        p.ubahStatus(StatusPencocokan.SELESAI);
        assertEquals("Mirip", p.getLabel());
    }

    @Test void polimorfismeMenuAkses() {
        assertNotEquals(new Pelapor("a", "b", "c").getMenuAkses(), new Penemu("a", "b", null).getMenuAkses());
        assertEquals(Role.ADMIN, new Admin(1, "n", "u", "h", true).getRole());
    }
}

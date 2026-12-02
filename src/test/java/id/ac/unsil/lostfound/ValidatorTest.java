package id.ac.unsil.lostfound;

import static org.junit.jupiter.api.Assertions.*;

import id.ac.unsil.lostfound.exception.ValidasiException;
import id.ac.unsil.lostfound.model.*;
import id.ac.unsil.lostfound.service.DataLaporan;
import id.ac.unsil.lostfound.util.Validator;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ValidatorTest {
    private DataLaporan data(KategoriBarang k, int nTanya) {
        DataLaporan d = new DataLaporan();
        d.nama = "Ani"; d.identitas = "2570001"; d.kontak = "0812";
        d.namaBarang = "Barang"; d.kategori = k; d.warna = WarnaBarang.HITAM;
        d.lokasiId = 1; d.waktu = LocalDateTime.now().minusHours(1);
        for (int i = 0; i < nTanya; i++) { d.pertanyaan.add("P" + i); d.jawaban.add("J" + i); }
        return d;
    }

    @Test void valid() { assertDoesNotThrow(() -> Validator.validasiKehilangan(data(KategoriBarang.KUNCI, 2))); }

    @Test void tc04_namaBarangKosong() {
        DataLaporan d = data(KategoriBarang.KUNCI, 2);
        d.namaBarang = "  ";
        assertThrows(ValidasiException.class, () -> Validator.validasiKehilangan(d));
    }

    @Test void tc05_elektronikDuaPertanyaan_ditolak() {
        assertThrows(ValidasiException.class, () -> Validator.validasiKehilangan(data(KategoriBarang.ELEKTRONIK, 2)));
        assertDoesNotThrow(() -> Validator.validasiKehilangan(data(KategoriBarang.ELEKTRONIK, 3)));
    }

    @Test void identitasWajibUntukPelapor_br13() {
        DataLaporan d = data(KategoriBarang.KUNCI, 2);
        d.identitas = "";
        assertThrows(ValidasiException.class, () -> Validator.validasiKehilangan(d));
    }

    @Test void waktuDiMasaDepanDitolak() {
        DataLaporan d = data(KategoriBarang.KUNCI, 2);
        d.waktu = LocalDateTime.now().plusDays(1);
        assertThrows(ValidasiException.class, () -> Validator.validasiKehilangan(d));
    }
}

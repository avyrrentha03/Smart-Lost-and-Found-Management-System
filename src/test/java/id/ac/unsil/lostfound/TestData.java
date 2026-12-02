package id.ac.unsil.lostfound;

import id.ac.unsil.lostfound.model.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Pembuat data uji (tanpa DB). */
public final class TestData {
    private TestData() { }

    public static final Lokasi INFORMATIKA = new Lokasi(1, "Gedung Informatika", "Fakultas Teknik");
    public static final Lokasi LAB = new Lokasi(2, "Laboratorium Komputer", "Fakultas Teknik");
    public static final Lokasi PERPUS = new Lokasi(3, "Perpustakaan", "Pusat");

    public static List<PertanyaanVerifikasi> tanya(int n) {
        List<PertanyaanVerifikasi> l = new ArrayList<>();
        for (int i = 1; i <= n; i++) l.add(PertanyaanVerifikasi.baru("Pertanyaan " + i, "Jawaban " + i));
        return l;
    }

    public static LaporanKehilangan hilang(KategoriBarang k, WarnaBarang w, Lokasi lok, LocalDateTime waktu) {
        Barang b = Barang.buat(0, "Barang", k, w, "Merek", "deskripsi umum", "stiker rahasia", "SN123", "/foto.jpg");
        return new LaporanKehilangan("LH-20261202-001", new Pelapor("Ani", "0812", "2570001"), b, lok, waktu,
                id.ac.unsil.lostfound.util.HashUtil.hashSandi("123456"), tanya(b.getJumlahPertanyaan()));
    }

    public static LaporanPenemuan temu(KategoriBarang k, WarnaBarang w, Lokasi lok, LocalDateTime waktu) {
        Barang b = Barang.buat(0, "Barang", k, w, null, null, null, null, null);
        return new LaporanPenemuan("TM-20261202-001", new Penemu("Budi", "0813", null), b, lok, waktu,
                id.ac.unsil.lostfound.util.HashUtil.hashSandi("654321"), StatusLaporan.OPEN);
    }
}

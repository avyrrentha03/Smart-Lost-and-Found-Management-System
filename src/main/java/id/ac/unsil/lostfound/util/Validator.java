package id.ac.unsil.lostfound.util;

import id.ac.unsil.lostfound.exception.ValidasiException;
import id.ac.unsil.lostfound.model.Barang;
import id.ac.unsil.lostfound.service.DataLaporan;
import java.time.LocalDateTime;

/** Validasi input form (BR-04, BR-07, BR-13). */
public final class Validator {
    private Validator() { }

    public static String wajib(String nilai, String namaField, int maks) {
        if (nilai == null || nilai.trim().isEmpty()) throw new ValidasiException(namaField + " wajib diisi.");
        String t = nilai.trim();
        if (t.length() > maks) throw new ValidasiException(namaField + " maksimal " + maks + " karakter.");
        return t;
    }

    public static String opsional(String nilai, String namaField, int maks) {
        if (nilai == null || nilai.trim().isEmpty()) return null;
        String t = nilai.trim();
        if (t.length() > maks) throw new ValidasiException(namaField + " maksimal " + maks + " karakter.");
        return t;
    }

    /** Validasi isi laporan (tanpa pertanyaan). */
    public static void validasiIsi(DataLaporan d, boolean kehilangan) {
        wajib(d.nama, "Nama", 100);
        wajib(d.kontak, "Kontak", 60);
        if (kehilangan) wajib(d.identitas, "NIM/NIP", 30);
        wajib(d.namaBarang, "Nama barang", 100);
        if (d.kategori == null) throw new ValidasiException("Kategori wajib dipilih.");
        if (d.warna == null) throw new ValidasiException("Warna wajib dipilih.");
        opsional(d.merek, "Merek", 60);
        opsional(d.nomorSeri, "Nomor seri", 60);
        opsional(d.fotoPath, "Path foto", 255);
        if (d.lokasiId <= 0) throw new ValidasiException("Lokasi wajib dipilih.");
        if (d.waktu == null) throw new ValidasiException("Waktu wajib diisi.");
        if (d.waktu.isAfter(LocalDateTime.now().plusMinutes(1)))
            throw new ValidasiException("Waktu tidak boleh di masa depan.");
    }

    /** Validasi laporan kehilangan lengkap, termasuk 2/3 pertanyaan rahasia (BR-04). */
    public static void validasiKehilangan(DataLaporan d) {
        validasiIsi(d, true);
        int perlu = jumlahPertanyaan(d);
        if (d.pertanyaan.size() != perlu || d.jawaban.size() != perlu)
            throw new ValidasiException("Barang kategori " + d.kategori + " wajib memiliki tepat " + perlu + " pertanyaan verifikasi.");
        for (int i = 0; i < perlu; i++) {
            wajib(d.pertanyaan.get(i), "Pertanyaan " + (i + 1), 255);
            wajib(d.jawaban.get(i), "Jawaban " + (i + 1), 255);
        }
    }

    public static int jumlahPertanyaan(DataLaporan d) {
        return Barang.jumlahPertanyaanUntuk(d.kategori);
    }
}

package id.ac.unsil.lostfound.verification;

import id.ac.unsil.lostfound.model.PertanyaanVerifikasi;
import java.util.Map;
import java.util.List;

/** Strategi verifikasi; jawaban dipetakan berdasarkan nomor urut pertanyaan (0..n-1). */
public interface VerifikasiStrategy {
    HasilVerifikasi verifikasi(List<PertanyaanVerifikasi> pertanyaan, Map<Integer, String> jawaban);

    int getJumlahPertanyaan();

    /** Apakah admin wajib memeriksa bukti kepemilikan saat serah terima (BR-04). */
    boolean butuhBukti();
}

package id.ac.unsil.lostfound.verification;

import id.ac.unsil.lostfound.model.PertanyaanVerifikasi;
import java.util.List;
import java.util.Map;

/** Barang berharga: 3 pertanyaan, semua benar, dan admin wajib memeriksa bukti. */
public class VerifikasiKetat extends VerifikasiStandar {
    @Override public HasilVerifikasi verifikasi(List<PertanyaanVerifikasi> pertanyaan, Map<Integer, String> jawaban) {
        if (pertanyaan.size() != getJumlahPertanyaan())
            return new HasilVerifikasi(false, 0, pertanyaan.size(), "Barang berharga memerlukan " + getJumlahPertanyaan() + " pertanyaan.");
        return super.verifikasi(pertanyaan, jawaban);
    }

    @Override public int getJumlahPertanyaan() { return 3; }
    @Override public boolean butuhBukti() { return true; }
}

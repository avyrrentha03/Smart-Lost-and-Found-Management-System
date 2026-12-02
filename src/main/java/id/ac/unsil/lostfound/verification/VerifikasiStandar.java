package id.ac.unsil.lostfound.verification;

import id.ac.unsil.lostfound.model.PertanyaanVerifikasi;
import java.util.List;
import java.util.Map;

/** Barang biasa: 2 pertanyaan, semua jawaban harus benar. */
public class VerifikasiStandar implements VerifikasiStrategy {
    @Override public HasilVerifikasi verifikasi(List<PertanyaanVerifikasi> pertanyaan, Map<Integer, String> jawaban) {
        int benar = 0;
        for (int i = 0; i < pertanyaan.size(); i++) {
            if (pertanyaan.get(i).cocok(jawaban.get(i))) benar++;
        }
        boolean lolos = !pertanyaan.isEmpty() && benar == pertanyaan.size();
        return new HasilVerifikasi(lolos, benar, pertanyaan.size(),
                lolos ? "Verifikasi berhasil." : "Jawaban belum sesuai.");
    }

    @Override public int getJumlahPertanyaan() { return 2; }
    @Override public boolean butuhBukti() { return false; }
}

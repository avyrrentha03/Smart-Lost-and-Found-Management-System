package id.ac.unsil.lostfound.model;

import id.ac.unsil.lostfound.util.HashUtil;

/** Pertanyaan rahasia buatan Pelapor; jawaban hanya disimpan sebagai hash (BR-09). */
public class PertanyaanVerifikasi {
    private int id;
    private final String pertanyaan;
    private final String jawabanHash;

    public PertanyaanVerifikasi(int id, String pertanyaan, String jawabanHash) {
        this.id = id;
        this.pertanyaan = pertanyaan;
        this.jawabanHash = jawabanHash;
    }

    /** Membuat pertanyaan baru dari jawaban teks biasa (langsung di-hash). */
    public static PertanyaanVerifikasi baru(String pertanyaan, String jawabanPlain) {
        return new PertanyaanVerifikasi(0, pertanyaan.trim(), HashUtil.hashJawaban(jawabanPlain));
    }

    public int getId() { return id; }
    public void setId(int id) { if (this.id == 0) this.id = id; }
    public String getPertanyaan() { return pertanyaan; }
    public String getJawabanHash() { return jawabanHash; }

    public boolean cocok(String jawaban) {
        return jawaban != null && jawabanHash.equals(HashUtil.hashJawaban(jawaban));
    }
}

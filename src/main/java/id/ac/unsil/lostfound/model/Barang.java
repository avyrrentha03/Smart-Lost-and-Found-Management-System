package id.ac.unsil.lostfound.model;

/** Kelas abstrak barang. Subkelas menentukan apakah barang "berharga" (BR-04). */
public abstract class Barang {
    private int id;
    private final String nama;
    private final KategoriBarang kategori;
    private final WarnaBarang warna;
    private final String merek;
    private final String deskripsi;     // PUBLIK
    private final String ciriKhusus;    // PRIVAT
    private final String nomorSeri;     // PRIVAT
    private final String fotoPath;      // PRIVAT

    protected Barang(int id, String nama, KategoriBarang kategori, WarnaBarang warna, String merek,
                     String deskripsi, String ciriKhusus, String nomorSeri, String fotoPath) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.warna = warna;
        this.merek = merek;
        this.deskripsi = deskripsi;
        this.ciriKhusus = ciriKhusus;
        this.nomorSeri = nomorSeri;
        this.fotoPath = fotoPath;
    }

    public abstract boolean isBerharga();
    public abstract int getJumlahPertanyaan();

    /** Factory: memilih subkelas sesuai kategori. */
    public static Barang buat(int id, String nama, KategoriBarang k, WarnaBarang w, String merek,
                              String deskripsi, String ciri, String seri, String foto) {
        switch (k) {
            case ELEKTRONIK: return new BarangElektronik(id, nama, w, merek, deskripsi, ciri, seri, foto);
            case DOKUMEN:    return new BarangDokumen(id, nama, w, merek, deskripsi, ciri, seri, foto);
            case DOMPET_TAS: return new BarangPribadi(id, nama, w, merek, deskripsi, ciri, seri, foto);
            default:         return new BarangUmum(id, nama, k, w, merek, deskripsi, ciri, seri, foto);
        }
    }

    /** Jumlah pertanyaan verifikasi yang wajib untuk sebuah kategori. */
    public static int jumlahPertanyaanUntuk(KategoriBarang k) {
        return buat(0, "-", k, WarnaBarang.LAINNYA, null, null, null, null, null).getJumlahPertanyaan();
    }

    /** Salinan untuk laporan penemuan (jalur verifikasi online). */
    public Barang salinUntukPenemuan() {
        return buat(0, nama, kategori, warna, merek, deskripsi, ciriKhusus, nomorSeri, fotoPath);
    }

    public int getId() { return id; }
    /** Id hanya dapat diisi sekali (setelah INSERT). */
    public void setId(int id) { if (this.id == 0) this.id = id; }
    public String getNama() { return nama; }
    public KategoriBarang getKategori() { return kategori; }
    public WarnaBarang getWarna() { return warna; }
    public String getMerek() { return merek; }
    public String getDeskripsi() { return deskripsi; }
    public String getCiriKhusus() { return ciriKhusus; }
    public String getNomorSeri() { return nomorSeri; }
    public String getFotoPath() { return fotoPath; }

    @Override public String toString() { return nama + " (" + kategori + ")"; }
}

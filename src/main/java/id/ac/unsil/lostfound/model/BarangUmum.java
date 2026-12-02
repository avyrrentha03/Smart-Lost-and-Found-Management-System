package id.ac.unsil.lostfound.model;

public class BarangUmum extends Barang {
    public BarangUmum(int id, String nama, KategoriBarang kategori, WarnaBarang warna, String merek, String deskripsi,
              String ciriKhusus, String nomorSeri, String fotoPath) {
        super(id, nama, kategori, warna, merek, deskripsi, ciriKhusus, nomorSeri, fotoPath);
    }

    @Override public boolean isBerharga() { return false; }
    @Override public int getJumlahPertanyaan() { return 2; }
}

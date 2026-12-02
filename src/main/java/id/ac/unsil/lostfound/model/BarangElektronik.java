package id.ac.unsil.lostfound.model;

public class BarangElektronik extends Barang {
    public BarangElektronik(int id, String nama,  WarnaBarang warna, String merek, String deskripsi,
              String ciriKhusus, String nomorSeri, String fotoPath) {
        super(id, nama, KategoriBarang.ELEKTRONIK, warna, merek, deskripsi, ciriKhusus, nomorSeri, fotoPath);
    }

    @Override public boolean isBerharga() { return true; }
    @Override public int getJumlahPertanyaan() { return 3; }
}

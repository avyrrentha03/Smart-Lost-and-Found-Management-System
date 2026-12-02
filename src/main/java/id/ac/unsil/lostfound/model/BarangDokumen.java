package id.ac.unsil.lostfound.model;

public class BarangDokumen extends Barang {
    public BarangDokumen(int id, String nama,  WarnaBarang warna, String merek, String deskripsi,
              String ciriKhusus, String nomorSeri, String fotoPath) {
        super(id, nama, KategoriBarang.DOKUMEN, warna, merek, deskripsi, ciriKhusus, nomorSeri, fotoPath);
    }

    @Override public boolean isBerharga() { return true; }
    @Override public int getJumlahPertanyaan() { return 3; }
}

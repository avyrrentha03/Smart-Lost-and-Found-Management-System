package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.model.KategoriBarang;
import id.ac.unsil.lostfound.model.WarnaBarang;
import java.time.LocalDate;

/** Filter beranda penemu; nilai null = tidak difilter. */
public record FilterPublik(String kataKunci, KategoriBarang kategori, WarnaBarang warna, Integer lokasiId, LocalDate tanggal) {
    public static FilterPublik kosong() { return new FilterPublik(null, null, null, null, null); }
}

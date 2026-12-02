package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.model.KategoriBarang;
import id.ac.unsil.lostfound.model.WarnaBarang;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Data Transfer Object input form laporan (kehilangan maupun penemuan). */
public class DataLaporan {
    public String nama;
    public String identitas;
    public String kontak;
    public String namaBarang;
    public KategoriBarang kategori;
    public WarnaBarang warna;
    public String merek;
    public String deskripsi;
    public String ciriKhusus;
    public String nomorSeri;
    public String fotoPath;
    public int lokasiId;
    public LocalDateTime waktu;
    public List<String> pertanyaan = new ArrayList<>();
    public List<String> jawaban = new ArrayList<>();
}

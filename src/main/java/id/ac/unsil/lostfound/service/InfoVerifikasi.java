package id.ac.unsil.lostfound.service;

import java.util.List;

public record InfoVerifikasi(String kode, String namaBarang, List<String> pertanyaan, int sisaPercobaan, boolean berharga) { }

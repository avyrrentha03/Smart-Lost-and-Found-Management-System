package id.ac.unsil.lostfound.service;

import java.time.LocalDateTime;

/** Data penemu saat verifikasi (BR-13). */
public record DataPenemu(String nama, String kontak, int lokasiId, LocalDateTime waktuDitemukan) { }

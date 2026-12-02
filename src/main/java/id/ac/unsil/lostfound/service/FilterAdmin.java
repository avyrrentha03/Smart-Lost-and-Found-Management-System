package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.model.StatusLaporan;

/** Filter "Semua Laporan" admin; jenis: "KEHILANGAN"/"PENEMUAN"/null. */
public record FilterAdmin(String kata, String jenis, StatusLaporan status) { }

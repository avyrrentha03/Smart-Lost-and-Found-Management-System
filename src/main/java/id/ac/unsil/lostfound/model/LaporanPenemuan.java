package id.ac.unsil.lostfound.model;

import id.ac.unsil.lostfound.exception.AturanBisnisException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class LaporanPenemuan extends Laporan {
    private boolean barangDiterima;
    private LocalDate tanggalTerima;
    private LocalDate batasSimpan;
    private String lokasiSimpan;

    public LaporanPenemuan(String kode, Pengguna pihak, Barang barang, Lokasi lokasi, LocalDateTime waktu,
                           String pinHash, StatusLaporan statusAwal) {
        super(kode, pihak, barang, lokasi, waktu, pinHash, statusAwal);
    }

    public LaporanPenemuan(int id, String kode, Pengguna pihak, Barang barang, Lokasi lokasi, LocalDateTime waktu,
                           String pinHash, StatusLaporan status, AlasanTutup alasan, LocalDateTime dibuatPada,
                           boolean diterima, LocalDate tanggalTerima, LocalDate batasSimpan, String lokasiSimpan) {
        super(id, kode, pihak, barang, lokasi, waktu, pinHash, status, alasan, dibuatPada);
        this.barangDiterima = diterima;
        this.tanggalTerima = tanggalTerima;
        this.batasSimpan = batasSimpan;
        this.lokasiSimpan = lokasiSimpan;
    }

    @Override public String getJenis() { return "PENEMUAN"; }

    public boolean isBarangDiterima() { return barangDiterima; }
    public LocalDate getTanggalTerima() { return tanggalTerima; }
    public LocalDate getBatasSimpan() { return batasSimpan; }
    public String getLokasiSimpan() { return lokasiSimpan; }

    /** BR-01: batas simpan = tanggal terima + hariSimpan. */
    public void konfirmasiDiterima(LocalDate tgl, int hariSimpan) {
        if (barangDiterima) throw new AturanBisnisException("Penerimaan barang sudah dikonfirmasi.");
        if (getStatus() == StatusLaporan.CLOSED) throw new AturanBisnisException("Laporan sudah ditutup.");
        this.barangDiterima = true;
        this.tanggalTerima = tgl;
        this.batasSimpan = tgl.plusDays(hariSimpan);
    }

    public void konfirmasiDiterima(LocalDate tgl, int hariSimpan, String lokasiSimpan) {
        konfirmasiDiterima(tgl, hariSimpan);
        this.lokasiSimpan = lokasiSimpan;
    }

    public boolean sudahKedaluwarsa(LocalDate hariIni) {
        return barangDiterima && batasSimpan != null && hariIni.isAfter(batasSimpan);
    }
}

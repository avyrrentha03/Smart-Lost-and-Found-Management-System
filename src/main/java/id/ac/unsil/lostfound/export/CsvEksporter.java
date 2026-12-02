package id.ac.unsil.lostfound.export;

import id.ac.unsil.lostfound.exception.SlfException;
import id.ac.unsil.lostfound.model.Barang;
import id.ac.unsil.lostfound.model.Laporan;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Ekspor CSV (UTF-8 dengan BOM agar terbaca benar di Excel). */
public class CsvEksporter implements Eksporter {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override public void ekspor(List<Laporan> data, File tujuan) {
        try (BufferedWriter w = Files.newBufferedWriter(tujuan.toPath(), StandardCharsets.UTF_8)) {
            w.write('﻿');
            w.write("kode,jenis,status,alasan_tutup,nama_pihak,identitas,kontak,barang,kategori,warna,merek,ciri_khusus,nomor_seri,lokasi,waktu_kejadian,dibuat");
            w.newLine();
            for (Laporan l : data) {
                Barang b = l.getBarang();
                String[] k = {
                    l.getKode(), l.getJenis(), l.getStatus().toString(),
                    l.getAlasanTutup() == null ? "" : l.getAlasanTutup().toString(),
                    l.getPihak().getNama(), nz(l.getPihak().getIdentitas()), l.getPihak().getKontak(),
                    b.getNama(), b.getKategori().toString(), b.getWarna().toString(), nz(b.getMerek()),
                    nz(b.getCiriKhusus()), nz(b.getNomorSeri()), l.getLokasi().getNama(),
                    l.getWaktuKejadian().format(FMT), l.getDibuatPada() == null ? "" : l.getDibuatPada().format(FMT)};
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < k.length; i++) {
                    if (i > 0) sb.append(',');
                    sb.append(esc(k[i]));
                }
                w.write(sb.toString());
                w.newLine();
            }
        } catch (IOException e) {
            throw new SlfException("Gagal menulis berkas ekspor: " + e.getMessage(), e);
        }
    }

    private static String nz(String s) { return s == null ? "" : s; }

    static String esc(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r"))
            return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }
}

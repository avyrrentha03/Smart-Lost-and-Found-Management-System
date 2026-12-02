package id.ac.unsil.lostfound.util;

import java.util.HashMap;
import java.util.Map;

/** Nilai konfigurasi aturan bisnis (BR-11) yang dimuat dari tabel konfigurasi. */
public class Konfigurasi {
    private final Map<String, String> nilai = new HashMap<>();

    public Konfigurasi(Map<String, String> dariDb) {
        nilai.putAll(bawaanMap());
        if (dariDb != null) nilai.putAll(dariDb);
    }

    public static Konfigurasi bawaan() { return new Konfigurasi(null); }

    private static Map<String, String> bawaanMap() {
        Map<String, String> m = new HashMap<>();
        m.put("ambang_skor", "60");
        m.put("batas_simpan_hari", "30");
        m.put("maks_percobaan", "3");
        m.put("bobot_kategori", "30");
        m.put("bobot_warna", "20");
        m.put("bobot_lokasi", "25");
        m.put("bobot_waktu", "25");
        return m;
    }

    public double getDouble(String kunci) { return Double.parseDouble(nilai.get(kunci).trim()); }
    public int getInt(String kunci) { return (int) Math.round(getDouble(kunci)); }
    public double ambangSkor() { return getDouble("ambang_skor"); }
    public int batasSimpanHari() { return getInt("batas_simpan_hari"); }
    public int maksPercobaan() { return getInt("maks_percobaan"); }
}

package id.ac.unsil.lostfound.repository;

import id.ac.unsil.lostfound.exception.DatabaseException;
import id.ac.unsil.lostfound.model.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PencocokanRepository implements Repository<Pencocokan, Integer> {
    private final LaporanRepository laporanRepo;

    public PencocokanRepository(LaporanRepository laporanRepo) { this.laporanRepo = laporanRepo; }

    @Override public Pencocokan simpan(Connection c, Pencocokan p) {
        try {
            Map<String, Double> r = p.getRincian();
            p.setId(SqlUtil.insert(c,
                "INSERT INTO pencocokan (laporan_hilang_id, laporan_temu_id, skor, skor_kategori, skor_warna, skor_lokasi, skor_waktu, "
              + "status, asal, diverifikasi_via, catatan, diproses_oleh) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)",
                p.getHilang().getId(), p.getTemuan().getId(), p.getSkor(), r.getOrDefault("Kategori", 0.0), r.getOrDefault("Warna", 0.0),
                r.getOrDefault("Lokasi", 0.0), r.getOrDefault("Waktu", 0.0), p.getStatus(), p.getAsal(),
                p.getDiverifikasiVia(), p.getCatatan(), p.getDiprosesOleh()));
            return p;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan pencocokan: " + e.getMessage(), e);
        }
    }

    public void update(Connection c, Pencocokan p) {
        try {
            SqlUtil.update(c, "UPDATE pencocokan SET status=?, diverifikasi_via=?, catatan=?, diproses_oleh=? WHERE id=?",
                    p.getStatus(), p.getDiverifikasiVia(), p.getCatatan(), p.getDiprosesOleh(), p.getId());
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui pencocokan.", e);
        }
    }

    @Override public Optional<Pencocokan> cariById(Connection c, Integer id) {
        List<Pencocokan> h = query(c, "SELECT * FROM pencocokan WHERE id=?", id);
        return h.isEmpty() ? Optional.empty() : Optional.of(h.get(0));
    }

    @Override public List<Pencocokan> semua(Connection c) {
        return query(c, "SELECT * FROM pencocokan ORDER BY skor DESC, id");
    }

    public List<Pencocokan> daftarByStatus(Connection c, StatusPencocokan... status) {
        Object[] p = status;
        return query(c, "SELECT * FROM pencocokan WHERE status IN (" + SqlUtil.marks(status.length) + ") ORDER BY skor DESC, id", p);
    }

    /** Pencocokan aktif (KANDIDAT/TERVERIFIKASI) yang melibatkan sebuah laporan (sebagai hilang atau temu). */
    public List<Pencocokan> aktifUntukLaporan(Connection c, int laporanId) {
        return query(c, "SELECT * FROM pencocokan WHERE (laporan_hilang_id=? OR laporan_temu_id=?) AND status IN ('KANDIDAT','TERVERIFIKASI') ORDER BY skor DESC, id",
                laporanId, laporanId);
    }

    public List<Pencocokan> semuaUntukLaporan(Connection c, int laporanId) {
        return query(c, "SELECT * FROM pencocokan WHERE laporan_hilang_id=? OR laporan_temu_id=? ORDER BY skor DESC, id", laporanId, laporanId);
    }

    public boolean adaPasangan(Connection c, int hilangId, int temuId) {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM pencocokan WHERE laporan_hilang_id=? AND laporan_temu_id=?")) {
            ps.setInt(1, hilangId);
            ps.setInt(2, temuId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memeriksa pencocokan.", e);
        }
    }

    private List<Pencocokan> query(Connection c, String sql, Object... p) {
        List<Pencocokan> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            SqlUtil.isi(ps, p);
            List<int[]> ids = new ArrayList<>();
            List<Object[]> baris = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Double> rin = new LinkedHashMap<>();
                    rin.put("Kategori", rs.getDouble("skor_kategori"));
                    rin.put("Warna", rs.getDouble("skor_warna"));
                    rin.put("Lokasi", rs.getDouble("skor_lokasi"));
                    rin.put("Waktu", rs.getDouble("skor_waktu"));
                    String via = rs.getString("diverifikasi_via");
                    baris.add(new Object[]{rs.getInt("id"), rs.getDouble("skor"), rin,
                            StatusPencocokan.valueOf(rs.getString("status")), AsalPencocokan.valueOf(rs.getString("asal")),
                            via == null ? null : JalurVerifikasi.valueOf(via), rs.getString("catatan"),
                            SqlUtil.intNull(rs, "diproses_oleh"), SqlUtil.dt(rs, "created_at")});
                    ids.add(new int[]{rs.getInt("laporan_hilang_id"), rs.getInt("laporan_temu_id")});
                }
            }
            for (int i = 0; i < baris.size(); i++) {
                Object[] b = baris.get(i);
                Laporan h = laporanRepo.cariById(c, ids.get(i)[0]).orElseThrow();
                Laporan t = laporanRepo.cariById(c, ids.get(i)[1]).orElseThrow();
                @SuppressWarnings("unchecked") Map<String, Double> rin = (Map<String, Double>) b[2];
                hasil.add(new Pencocokan((Integer) b[0], (LaporanKehilangan) h, (LaporanPenemuan) t, (Double) b[1], rin,
                        (StatusPencocokan) b[3], (AsalPencocokan) b[4], (JalurVerifikasi) b[5], (String) b[6],
                        (Integer) b[7], (java.time.LocalDateTime) b[8]));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca pencocokan: " + e.getMessage(), e);
        }
    }
}

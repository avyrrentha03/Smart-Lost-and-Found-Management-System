package id.ac.unsil.lostfound.repository;

import id.ac.unsil.lostfound.exception.DatabaseException;
import id.ac.unsil.lostfound.model.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LaporanRepository implements Repository<Laporan, Integer> {
    private static final String SEL =
            "SELECT l.*, b.id AS b_id, b.nama AS b_nama, b.kategori, b.warna, b.merek, b.deskripsi, b.ciri_khusus, "
          + "b.nomor_seri, b.foto_path, lo.nama AS lo_nama, lo.area AS lo_area "
          + "FROM laporan l JOIN barang b ON b.laporan_id = l.id JOIN lokasi lo ON lo.id = l.lokasi_id ";

    // ---------- simpan / ubah ----------
    @Override public Laporan simpan(Connection c, Laporan l) {
        try {
            Pengguna p = l.getPihak();
            LaporanKehilangan k = l instanceof LaporanKehilangan ? (LaporanKehilangan) l : null;
            LaporanPenemuan t = l instanceof LaporanPenemuan ? (LaporanPenemuan) l : null;
            int id = SqlUtil.insert(c,
                "INSERT INTO laporan (kode, jenis, nama_pihak, identitas_pihak, kontak_pihak, pin_hash, lokasi_id, waktu_kejadian, "
              + "status, alasan_tutup, percobaan_verifikasi, terkunci, barang_diterima, tanggal_terima, batas_simpan, lokasi_simpan) "
              + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                l.getKode(), l.getJenis(), p.getNama(), p.getIdentitas(), p.getKontak(), l.getPinHash(),
                l.getLokasi().getId(), l.getWaktuKejadian(), l.getStatus(), l.getAlasanTutup(),
                k == null ? 0 : k.getPercobaanVerifikasi(), k != null && k.isTerkunci(),
                t != null && t.isBarangDiterima(), t == null ? null : t.getTanggalTerima(),
                t == null ? null : t.getBatasSimpan(), t == null ? null : t.getLokasiSimpan());
            l.setId(id);
            Barang b = l.getBarang();
            int bid = SqlUtil.insert(c,
                "INSERT INTO barang (laporan_id, nama, kategori, warna, merek, deskripsi, ciri_khusus, nomor_seri, foto_path) VALUES (?,?,?,?,?,?,?,?,?)",
                id, b.getNama(), b.getKategori(), b.getWarna(), b.getMerek(), b.getDeskripsi(), b.getCiriKhusus(), b.getNomorSeri(), b.getFotoPath());
            b.setId(bid);
            if (k != null) {
                for (PertanyaanVerifikasi q : k.getPertanyaan()) {
                    q.setId(SqlUtil.insert(c, "INSERT INTO pertanyaan_verifikasi (laporan_id, pertanyaan, jawaban_hash) VALUES (?,?,?)",
                            id, q.getPertanyaan(), q.getJawabanHash()));
                }
            }
            return l;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan laporan: " + e.getMessage(), e);
        }
    }

    /** Memperbarui data laporan + barang (pertanyaan tidak diubah). */
    public void update(Connection c, Laporan l) {
        try {
            Pengguna p = l.getPihak();
            LaporanKehilangan k = l instanceof LaporanKehilangan ? (LaporanKehilangan) l : null;
            LaporanPenemuan t = l instanceof LaporanPenemuan ? (LaporanPenemuan) l : null;
            SqlUtil.update(c,
                "UPDATE laporan SET nama_pihak=?, identitas_pihak=?, kontak_pihak=?, lokasi_id=?, waktu_kejadian=?, status=?, "
              + "alasan_tutup=?, percobaan_verifikasi=?, terkunci=?, barang_diterima=?, tanggal_terima=?, batas_simpan=?, lokasi_simpan=? WHERE id=?",
                p.getNama(), p.getIdentitas(), p.getKontak(), l.getLokasi().getId(), l.getWaktuKejadian(), l.getStatus(),
                l.getAlasanTutup(), k == null ? 0 : k.getPercobaanVerifikasi(), k != null && k.isTerkunci(),
                t != null && t.isBarangDiterima(), t == null ? null : t.getTanggalTerima(),
                t == null ? null : t.getBatasSimpan(), t == null ? null : t.getLokasiSimpan(), l.getId());
            Barang b = l.getBarang();
            SqlUtil.update(c,
                "UPDATE barang SET nama=?, kategori=?, warna=?, merek=?, deskripsi=?, ciri_khusus=?, nomor_seri=?, foto_path=? WHERE laporan_id=?",
                b.getNama(), b.getKategori(), b.getWarna(), b.getMerek(), b.getDeskripsi(), b.getCiriKhusus(), b.getNomorSeri(), b.getFotoPath(), l.getId());
        } catch (SQLException e) {
            throw new DatabaseException("Gagal memperbarui laporan: " + e.getMessage(), e);
        }
    }

    // ---------- baca ----------
    public Optional<Laporan> cariByKode(Connection c, String kode) {
        return satu(c, SEL + "WHERE l.kode=?", true, kode);
    }

    @Override public Optional<Laporan> cariById(Connection c, Integer id) {
        return satu(c, SEL + "WHERE l.id=?", true, id);
    }

    @Override public List<Laporan> semua(Connection c) {
        return daftar(c, SEL + "ORDER BY l.created_at DESC, l.id DESC", false);
    }

    /** Daftar laporan menurut jenis dan status (tanpa memuat pertanyaan). */
    public List<Laporan> daftarByJenisStatus(Connection c, String jenis, StatusLaporan... status) {
        String in = SqlUtil.marks(status.length);
        Object[] p = new Object[status.length + 1];
        p[0] = jenis;
        for (int i = 0; i < status.length; i++) p[i + 1] = status[i];
        return daftar(c, SEL + "WHERE l.jenis=? AND l.status IN (" + in + ") ORDER BY l.created_at DESC, l.id DESC", false, p);
    }

    public List<LaporanPenemuan> penemuanBelumDiterima(Connection c) {
        List<LaporanPenemuan> hasil = new ArrayList<>();
        for (Laporan l : daftar(c, SEL + "WHERE l.jenis='PENEMUAN' AND l.barang_diterima=FALSE AND l.status<>'CLOSED' ORDER BY l.created_at", false))
            hasil.add((LaporanPenemuan) l);
        return hasil;
    }

    public List<LaporanPenemuan> penemuanAktifDiterima(Connection c) {
        List<LaporanPenemuan> hasil = new ArrayList<>();
        for (Laporan l : daftar(c, SEL + "WHERE l.jenis='PENEMUAN' AND l.barang_diterima=TRUE AND l.status IN ('OPEN','MATCHED') ORDER BY l.created_at", false))
            hasil.add((LaporanPenemuan) l);
        return hasil;
    }

    public List<LaporanPenemuan> penemuanKedaluwarsa(Connection c, LocalDate hariIni) {
        List<LaporanPenemuan> hasil = new ArrayList<>();
        for (Laporan l : daftar(c, SEL + "WHERE l.jenis='PENEMUAN' AND l.barang_diterima=TRUE AND l.status<>'CLOSED' AND l.batas_simpan < ?", false, hariIni))
            hasil.add((LaporanPenemuan) l);
        return hasil;
    }

    /** Nomor urut berikutnya untuk kode dengan awalan tertentu (mis. LH-20261202-). */
    public int nomorBerikut(Connection c, String awalan) {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM laporan WHERE kode LIKE ?")) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) + 1;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membuat kode laporan.", e);
        }
    }

    // ---------- internal ----------
    private Optional<Laporan> satu(Connection c, String sql, boolean denganPertanyaan, Object p) {
        List<Laporan> h = daftar(c, sql, denganPertanyaan, p);
        return h.isEmpty() ? Optional.empty() : Optional.of(h.get(0));
    }

    private List<Laporan> daftar(Connection c, String sql, boolean denganPertanyaan, Object... p) {
        List<Laporan> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            SqlUtil.isi(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) hasil.add(map(c, rs, denganPertanyaan));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca laporan: " + e.getMessage(), e);
        }
    }

    private Laporan map(Connection c, ResultSet rs, boolean denganPertanyaan) throws SQLException {
        int id = rs.getInt("id");
        String jenis = rs.getString("jenis");
        Barang barang = Barang.buat(rs.getInt("b_id"), rs.getString("b_nama"), KategoriBarang.valueOf(rs.getString("kategori")),
                WarnaBarang.valueOf(rs.getString("warna")), rs.getString("merek"), rs.getString("deskripsi"),
                rs.getString("ciri_khusus"), rs.getString("nomor_seri"), rs.getString("foto_path"));
        Lokasi lokasi = new Lokasi(rs.getInt("lokasi_id"), rs.getString("lo_nama"), rs.getString("lo_area"));
        StatusLaporan status = StatusLaporan.valueOf(rs.getString("status"));
        String at = rs.getString("alasan_tutup");
        AlasanTutup alasan = at == null ? null : AlasanTutup.valueOf(at);
        if ("KEHILANGAN".equals(jenis)) {
            Pengguna pihak = new Pelapor(rs.getString("nama_pihak"), rs.getString("kontak_pihak"), rs.getString("identitas_pihak"));
            List<PertanyaanVerifikasi> qs = denganPertanyaan ? pertanyaan(c, id) : new ArrayList<>();
            return new LaporanKehilangan(id, rs.getString("kode"), pihak, barang, lokasi, SqlUtil.dt(rs, "waktu_kejadian"),
                    rs.getString("pin_hash"), status, alasan, SqlUtil.dt(rs, "created_at"),
                    rs.getInt("percobaan_verifikasi"), rs.getBoolean("terkunci"), qs);
        }
        Pengguna pihak = new Penemu(rs.getString("nama_pihak"), rs.getString("kontak_pihak"), rs.getString("identitas_pihak"));
        return new LaporanPenemuan(id, rs.getString("kode"), pihak, barang, lokasi, SqlUtil.dt(rs, "waktu_kejadian"),
                rs.getString("pin_hash"), status, alasan, SqlUtil.dt(rs, "created_at"), rs.getBoolean("barang_diterima"),
                SqlUtil.d(rs, "tanggal_terima"), SqlUtil.d(rs, "batas_simpan"), rs.getString("lokasi_simpan"));
    }

    private List<PertanyaanVerifikasi> pertanyaan(Connection c, int laporanId) throws SQLException {
        List<PertanyaanVerifikasi> qs = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT id, pertanyaan, jawaban_hash FROM pertanyaan_verifikasi WHERE laporan_id=? ORDER BY id")) {
            ps.setInt(1, laporanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) qs.add(new PertanyaanVerifikasi(rs.getInt(1), rs.getString(2), rs.getString(3)));
            }
        }
        return qs;
    }
}

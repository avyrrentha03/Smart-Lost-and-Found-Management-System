package id.ac.unsil.lostfound.repository;

import id.ac.unsil.lostfound.exception.DatabaseException;
import id.ac.unsil.lostfound.model.Notifikasi;
import id.ac.unsil.lostfound.model.TargetNotifikasi;
import id.ac.unsil.lostfound.model.TipeNotifikasi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotifikasiRepository {
    public Notifikasi simpan(Connection c, Notifikasi n) {
        try {
            n.setId(SqlUtil.insert(c, "INSERT INTO notifikasi (laporan_id, untuk, tipe, judul, pesan, dibaca) VALUES (?,?,?,?,?,?)",
                    n.getLaporanId(), n.getUntuk(), n.getTipe(), n.getJudul(), n.getPesan(), n.isDibaca()));
            return n;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan notifikasi.", e);
        }
    }

    public List<Notifikasi> untukLaporan(Connection c, int laporanId, TargetNotifikasi untuk) {
        return query(c, "SELECT * FROM notifikasi WHERE laporan_id=? AND untuk=? ORDER BY created_at DESC, id DESC", laporanId, untuk);
    }

    public List<Notifikasi> untukTarget(Connection c, TargetNotifikasi untuk) {
        return query(c, "SELECT * FROM notifikasi WHERE untuk=? ORDER BY created_at DESC, id DESC LIMIT 500", untuk);
    }

    private List<Notifikasi> query(Connection c, String sql, Object... p) {
        List<Notifikasi> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            SqlUtil.isi(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Notifikasi(rs.getInt("id"), SqlUtil.intNull(rs, "laporan_id"),
                            TargetNotifikasi.valueOf(rs.getString("untuk")), TipeNotifikasi.valueOf(rs.getString("tipe")),
                            rs.getString("judul"), rs.getString("pesan"), rs.getBoolean("dibaca"), SqlUtil.dt(rs, "created_at")));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca notifikasi.", e);
        }
    }
}

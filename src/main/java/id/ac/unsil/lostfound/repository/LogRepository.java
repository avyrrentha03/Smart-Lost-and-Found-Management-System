package id.ac.unsil.lostfound.repository;

import id.ac.unsil.lostfound.exception.DatabaseException;
import id.ac.unsil.lostfound.model.LogAktivitas;
import id.ac.unsil.lostfound.model.Role;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LogRepository {
    public void simpan(Connection c, LogAktivitas l) {
        try {
            SqlUtil.insert(c, "INSERT INTO log_aktivitas (admin_id, peran, pelaku, aksi, entitas, entitas_id, detail) VALUES (?,?,?,?,?,?,?)",
                    l.getAdminId(), l.getPeran(), l.getPelaku(), l.getAksi(), l.getEntitas(), l.getEntitasId(), l.getDetail());
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencatat log.", e);
        }
    }

    /** Filter tanggal (inklusif) dan kata aksi; parameter null berarti tidak difilter. */
    public List<LogAktivitas> cari(Connection c, LocalDate dari, LocalDate sampai, String aksi) {
        StringBuilder sql = new StringBuilder("SELECT * FROM log_aktivitas WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (dari != null) { sql.append(" AND created_at >= ?"); p.add(dari.atStartOfDay()); }
        if (sampai != null) { sql.append(" AND created_at < ?"); p.add(sampai.plusDays(1).atStartOfDay()); }
        if (aksi != null && !aksi.isBlank()) { sql.append(" AND aksi LIKE ?"); p.add("%" + aksi.trim() + "%"); }
        sql.append(" ORDER BY created_at DESC, id DESC LIMIT 1000");
        List<LogAktivitas> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            SqlUtil.isi(ps, p.toArray());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new LogAktivitas(rs.getInt("id"), SqlUtil.intNull(rs, "admin_id"), Role.valueOf(rs.getString("peran")),
                            rs.getString("pelaku"), rs.getString("aksi"), rs.getString("entitas"), SqlUtil.intNull(rs, "entitas_id"),
                            rs.getString("detail"), SqlUtil.dt(rs, "created_at")));
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca log.", e);
        }
    }
}

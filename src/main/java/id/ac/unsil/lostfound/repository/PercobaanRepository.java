package id.ac.unsil.lostfound.repository;

import id.ac.unsil.lostfound.exception.DatabaseException;
import id.ac.unsil.lostfound.model.PercobaanVerifikasi;
import java.sql.Connection;
import java.sql.SQLException;

public class PercobaanRepository {
    public PercobaanVerifikasi simpan(Connection c, PercobaanVerifikasi p) {
        try {
            p.setId(SqlUtil.insert(c,
                "INSERT INTO percobaan_verifikasi (laporan_hilang_id, jalur, nama_pelaku, kontak_pelaku, berhasil) VALUES (?,?,?,?,?)",
                p.getLaporanHilangId(), p.getJalur(), p.getNamaPelaku(), p.getKontakPelaku(), p.isBerhasil()));
            return p;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencatat percobaan verifikasi.", e);
        }
    }
}

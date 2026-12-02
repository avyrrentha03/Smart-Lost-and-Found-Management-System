package id.ac.unsil.lostfound.repository;

import id.ac.unsil.lostfound.exception.DatabaseException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class KonfigurasiRepository {
    public Map<String, String> semua(Connection c) {
        Map<String, String> m = new LinkedHashMap<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT kunci, nilai FROM konfigurasi ORDER BY kunci");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) m.put(rs.getString(1), rs.getString(2));
            return m;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca konfigurasi.", e);
        }
    }

    public Map<String, String> keterangan(Connection c) {
        Map<String, String> m = new LinkedHashMap<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT kunci, keterangan FROM konfigurasi ORDER BY kunci");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) m.put(rs.getString(1), rs.getString(2));
            return m;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca konfigurasi.", e);
        }
    }

    public void simpan(Connection c, String kunci, String nilai) {
        try {
            SqlUtil.update(c, "INSERT INTO konfigurasi (kunci, nilai) VALUES (?, ?) ON DUPLICATE KEY UPDATE nilai=VALUES(nilai)", kunci, nilai);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan konfigurasi.", e);
        }
    }
}

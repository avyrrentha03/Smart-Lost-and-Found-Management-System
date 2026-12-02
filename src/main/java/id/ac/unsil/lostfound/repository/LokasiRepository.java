package id.ac.unsil.lostfound.repository;

import id.ac.unsil.lostfound.exception.DatabaseException;
import id.ac.unsil.lostfound.model.Lokasi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LokasiRepository {
    public List<Lokasi> semua(Connection c) {
        List<Lokasi> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT id, nama, area FROM lokasi ORDER BY area, nama");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(new Lokasi(rs.getInt("id"), rs.getString("nama"), rs.getString("area")));
            return hasil;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca lokasi.", e);
        }
    }

    public Optional<Lokasi> cariById(Connection c, int id) {
        try (PreparedStatement ps = c.prepareStatement("SELECT id, nama, area FROM lokasi WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(new Lokasi(rs.getInt("id"), rs.getString("nama"), rs.getString("area"))) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca lokasi.", e);
        }
    }
}

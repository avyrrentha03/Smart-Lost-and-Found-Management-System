package id.ac.unsil.lostfound.repository;

import id.ac.unsil.lostfound.exception.DatabaseException;
import id.ac.unsil.lostfound.model.Admin;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AdminRepository implements Repository<Admin, Integer> {
    private static final String SEL = "SELECT id, nama, username, password_hash, aktif FROM admin ";

    private Admin map(ResultSet rs) throws SQLException {
        return new Admin(rs.getInt("id"), rs.getString("nama"), rs.getString("username"),
                rs.getString("password_hash"), rs.getBoolean("aktif"));
    }

    @Override public Admin simpan(Connection c, Admin a) {
        try {
            int id = SqlUtil.insert(c, "INSERT INTO admin (nama, username, password_hash, aktif) VALUES (?,?,?,?)",
                    a.getNama(), a.getUsername(), a.getPasswordHash(), a.isAktif());
            return new Admin(id, a.getNama(), a.getUsername(), a.getPasswordHash(), a.isAktif());
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menyimpan admin (username mungkin sudah dipakai).", e);
        }
    }

    public void ubahAktif(Connection c, int id, boolean aktif) {
        try {
            SqlUtil.update(c, "UPDATE admin SET aktif=? WHERE id=?", aktif, id);
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengubah admin.", e);
        }
    }

    public Optional<Admin> cariByUsername(Connection c, String username) {
        return satu(c, SEL + "WHERE username=?", username);
    }

    @Override public Optional<Admin> cariById(Connection c, Integer id) {
        return satu(c, SEL + "WHERE id=?", id);
    }

    @Override public List<Admin> semua(Connection c) {
        List<Admin> hasil = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(SEL + "ORDER BY id"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.add(map(rs));
            return hasil;
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca admin.", e);
        }
    }

    private Optional<Admin> satu(Connection c, String sql, Object p) {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            SqlUtil.isi(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal membaca admin.", e);
        }
    }
}

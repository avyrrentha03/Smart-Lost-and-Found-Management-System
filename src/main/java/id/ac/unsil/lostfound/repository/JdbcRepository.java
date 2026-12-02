package id.ac.unsil.lostfound.repository;

import id.ac.unsil.lostfound.exception.DatabaseException;
import id.ac.unsil.lostfound.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Dasar semua repository: PreparedStatement, try-with-resources, dan pembungkusan SQLException. */
public abstract class JdbcRepository {
    protected final DatabaseConnection db;

    protected JdbcRepository(DatabaseConnection db) { this.db = db; }

    @FunctionalInterface
    protected interface Pemeta<R> {
        R petakan(ResultSet rs) throws SQLException;
    }

    protected <R> List<R> daftar(String sql, Pemeta<R> pemeta, Object... argumen) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, argumen);
            try (ResultSet rs = ps.executeQuery()) {
                List<R> hasil = new ArrayList<>();
                while (rs.next()) hasil.add(pemeta.petakan(rs));
                return hasil;
            }
        } catch (SQLException e) {
            throw galat(e);
        }
    }

    protected <R> Optional<R> satu(String sql, Pemeta<R> pemeta, Object... argumen) {
        return daftar(sql, pemeta, argumen).stream().findFirst();
    }

    /** Menjalankan INSERT dan mengembalikan id baru. */
    protected int sisip(String sql, Object... argumen) {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, argumen);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                return kunci.next() ? kunci.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw galat(e);
        }
    }

    protected int ubah(String sql, Object... argumen) {
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, argumen);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw galat(e);
        }
    }

    private void isi(PreparedStatement ps, Object[] argumen) throws SQLException {
        for (int i = 0; i < argumen.length; i++) {
            Object nilai = argumen[i] instanceof Enum<?> e ? e.name() : argumen[i];
            ps.setObject(i + 1, nilai);
        }
    }

    private DatabaseException galat(SQLException e) {
        System.err.println("SQLException: " + e.getMessage());
        return new DatabaseException(
                "Tidak dapat mengakses database. Pastikan MySQL aktif dan config.properties benar.", e);
    }

    protected static <E extends Enum<E>> E enumAtauNull(Class<E> tipe, String nilai) {
        return nilai == null ? null : Enum.valueOf(tipe, nilai);
    }
}

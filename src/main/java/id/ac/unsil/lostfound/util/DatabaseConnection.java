package id.ac.unsil.lostfound.util;

import id.ac.unsil.lostfound.exception.DatabaseException;
import id.ac.unsil.lostfound.exception.SlfException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Singleton akses database; menyediakan pembungkus transaksi. */
public final class DatabaseConnection {
    private static DatabaseConnection instance;

    private DatabaseConnection() { }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(AppConfig.get("db.url"), AppConfig.get("db.user"), AppConfig.get("db.password"));
        } catch (SQLException e) {
            throw new DatabaseException("Database tidak dapat diakses. Pastikan MySQL berjalan dan config.properties benar.", e);
        }
    }

    /** Menjalankan pekerjaan dalam satu transaksi (commit/rollback otomatis). */
    public <T> T tx(SqlWork<T> kerja) {
        Connection c = getConnection();
        try {
            c.setAutoCommit(false);
            T hasil = kerja.jalankan(c);
            c.commit();
            return hasil;
        } catch (SQLException e) {
            batal(c);
            throw new DatabaseException("Terjadi kesalahan pada database: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            batal(c);
            throw e;
        } finally {
            try { c.close(); } catch (SQLException ignored) { }
        }
    }

    /** Pekerjaan baca saja (tetap memakai transaksi agar konsisten). */
    public <T> T baca(SqlWork<T> kerja) { return tx(kerja); }

    private void batal(Connection c) {
        try { c.rollback(); } catch (SQLException ignored) { }
    }
}

package id.ac.unsil.lostfound.util;

import java.sql.Connection;
import java.sql.SQLException;

@FunctionalInterface
public interface SqlWork<T> {
    T jalankan(Connection c) throws SQLException;
}

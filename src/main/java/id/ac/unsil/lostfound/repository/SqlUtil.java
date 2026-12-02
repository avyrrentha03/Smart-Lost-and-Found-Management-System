package id.ac.unsil.lostfound.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;

final class SqlUtil {
    private SqlUtil() { }

    static int insert(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, p);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    static int update(Connection c, String sql, Object... p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            return ps.executeUpdate();
        }
    }

    static void isi(PreparedStatement ps, Object... p) throws SQLException {
        for (int i = 0; i < p.length; i++) {
            Object v = p[i];
            if (v instanceof LocalDateTime) ps.setTimestamp(i + 1, Timestamp.valueOf((LocalDateTime) v));
            else if (v instanceof LocalDate) ps.setDate(i + 1, Date.valueOf((LocalDate) v));
            else if (v instanceof Enum) ps.setString(i + 1, ((Enum<?>) v).name());
            else ps.setObject(i + 1, v);
        }
    }

    static LocalDateTime dt(ResultSet rs, String kol) throws SQLException {
        Timestamp t = rs.getTimestamp(kol);
        return t == null ? null : t.toLocalDateTime();
    }

    static LocalDate d(ResultSet rs, String kol) throws SQLException {
        Date t = rs.getDate(kol);
        return t == null ? null : t.toLocalDate();
    }

    static Integer intNull(ResultSet rs, String kol) throws SQLException {
        int v = rs.getInt(kol);
        return rs.wasNull() ? null : v;
    }

    static String marks(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(i == 0 ? "?" : ",?");
        return sb.toString();
    }
}

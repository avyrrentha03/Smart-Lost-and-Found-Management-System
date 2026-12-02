package id.ac.unsil.lostfound.repository;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/** Kontrak umum repository. Connection diberikan pemanggil agar beberapa operasi dapat satu transaksi. */
public interface Repository<T, ID> {
    T simpan(Connection c, T t);

    Optional<T> cariById(Connection c, ID id);

    List<T> semua(Connection c);
}

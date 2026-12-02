package id.ac.unsil.lostfound.util;

import java.util.function.Supplier;

/** Menjalankan sekumpulan operasi secara atomik. */
public interface Transaksi {
    <T> T jalankan(Supplier<T> aksi);

    default void jalankanTanpaHasil(Runnable aksi) {
        jalankan(() -> {
            aksi.run();
            return null;
        });
    }
}

package id.ac.unsil.lostfound.service;

import id.ac.unsil.lostfound.exception.AutentikasiException;
import id.ac.unsil.lostfound.model.Admin;

/** Pemeriksaan hak akses di lapisan service (bukan sekadar menyembunyikan tombol). */
final class Akses {
    private Akses() { }

    static Admin pastikanAdmin(Admin a) {
        if (a == null || !a.isAktif()) throw new AutentikasiException("Aksi ini hanya untuk admin yang sedang login.");
        return a;
    }
}

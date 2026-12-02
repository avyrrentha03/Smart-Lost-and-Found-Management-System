package id.ac.unsil.lostfound.verification;

import id.ac.unsil.lostfound.model.Barang;

public final class VerifikasiFactory {
    private VerifikasiFactory() { }

    public static VerifikasiStrategy untuk(Barang b) {
        return b.isBerharga() ? new VerifikasiKetat() : new VerifikasiStandar();
    }
}

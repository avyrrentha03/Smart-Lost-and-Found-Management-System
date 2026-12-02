package id.ac.unsil.lostfound.model.enums;

public enum KategoriBarang {
    ELEKTRONIK("Elektronik"), DOKUMEN("Dokumen"), DOMPET_TAS("Dompet/Tas"), KUNCI("Kunci"),
    PAKAIAN("Pakaian"), ALAT_TULIS("Alat Tulis"), LAINNYA("Lainnya");

    private final String label;

    KategoriBarang(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}

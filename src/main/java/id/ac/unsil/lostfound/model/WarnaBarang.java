package id.ac.unsil.lostfound.model;

public enum WarnaBarang {
    HITAM("Hitam"), PUTIH("Putih"), ABU_ABU("Abu-abu"), MERAH("Merah"), PINK("Pink"), BIRU("Biru"),
    UNGU("Ungu"), HIJAU("Hijau"), KUNING("Kuning"), ORANYE("Oranye"), COKELAT("Cokelat"), LAINNYA("Lainnya");

    private final String label;
    WarnaBarang(String label) { this.label = label; }
    @Override public String toString() { return label; }
}

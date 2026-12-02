package id.ac.unsil.lostfound.model.enums;

public enum WarnaBarang {
    HITAM("Hitam"), PUTIH("Putih"), ABU_ABU("Abu-abu"), MERAH("Merah"), PINK("Pink"), BIRU("Biru"),
    UNGU("Ungu"), HIJAU("Hijau"), KUNING("Kuning"), ORANYE("Oranye"), COKELAT("Cokelat"), LAINNYA("Lainnya");

    private final String label;

    WarnaBarang(String label) { this.label = label; }

    /** Pasangan warna mirip menurut PRD bagian 10. */
    public boolean mirip(WarnaBarang lain) {
        return pasangan(HITAM, ABU_ABU, lain) || pasangan(PUTIH, ABU_ABU, lain)
                || pasangan(COKELAT, ORANYE, lain) || pasangan(MERAH, PINK, lain)
                || pasangan(BIRU, UNGU, lain);
    }

    private boolean pasangan(WarnaBarang a, WarnaBarang b, WarnaBarang lain) {
        return (this == a && lain == b) || (this == b && lain == a);
    }

    @Override
    public String toString() { return label; }
}

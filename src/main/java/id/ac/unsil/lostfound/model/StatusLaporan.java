package id.ac.unsil.lostfound.model;

public enum StatusLaporan {
    OPEN, MATCHED, CLAIMED, CLOSED;

    /** Transisi yang diizinkan (PRD Bagian 9). */
    public boolean bolehKe(StatusLaporan baru) {
        if (this == baru) return true;
        switch (this) {
            case OPEN:    return baru == MATCHED || baru == CLAIMED || baru == CLOSED;
            case MATCHED: return baru == OPEN || baru == CLAIMED || baru == CLOSED;
            case CLAIMED: return baru == OPEN || baru == MATCHED || baru == CLOSED;
            default:      return false;
        }
    }
}

package id.ac.unsil.lostfound.verification;

/** Hasil verifikasi jawaban; juga membawa info tindak lanjut (sisa percobaan, kode penemuan). */
public class HasilVerifikasi {
    private final boolean lolos;
    private final int jumlahBenar;
    private final int total;
    private final String pesan;
    private int sisaPercobaan = -1;
    private boolean terkunci;
    private String kodePenemuan;
    private String pinPenemuan;

    public HasilVerifikasi(boolean lolos, int jumlahBenar, int total, String pesan) {
        this.lolos = lolos;
        this.jumlahBenar = jumlahBenar;
        this.total = total;
        this.pesan = pesan;
    }

    public boolean isLolos() { return lolos; }
    public int getJumlahBenar() { return jumlahBenar; }
    public int getTotal() { return total; }
    public String getPesan() { return pesan; }
    public int getSisaPercobaan() { return sisaPercobaan; }
    public boolean isTerkunci() { return terkunci; }
    public String getKodePenemuan() { return kodePenemuan; }
    public String getPinPenemuan() { return pinPenemuan; }

    public void setSisaPercobaan(int s) { this.sisaPercobaan = s; }
    public void setTerkunci(boolean t) { this.terkunci = t; }
    public void setKredensialPenemuan(String kode, String pin) { this.kodePenemuan = kode; this.pinPenemuan = pin; }
}

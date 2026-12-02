package id.ac.unsil.lostfound.exception;

public class SlfException extends RuntimeException {
    public SlfException(String pesan) { super(pesan); }
    public SlfException(String pesan, Throwable sebab) { super(pesan, sebab); }
}

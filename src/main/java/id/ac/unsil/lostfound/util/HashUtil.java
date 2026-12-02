package id.ac.unsil.lostfound.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Locale;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Utilitas hashing: PBKDF2 (sandi/PIN), SHA-256 (jawaban), generator PIN dan kode laporan. */
public final class HashUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERASI = 65_536;
    private static final int PANJANG_KUNCI = 256;

    private HashUtil() { }

    /** Hash PBKDF2WithHmacSHA256 dengan salt acak; format "salt:hash" (Base64). */
    public static String hashSandi(String plain) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(pbkdf2(plain, salt));
    }

    public static boolean cocokSandi(String plain, String tersimpan) {
        if (plain == null || tersimpan == null || !tersimpan.contains(":")) return false;
        String[] bagian = tersimpan.split(":", 2);
        try {
            byte[] salt = Base64.getDecoder().decode(bagian[0]);
            byte[] harapan = Base64.getDecoder().decode(bagian[1]);
            return MessageDigest.isEqual(harapan, pbkdf2(plain, salt));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] pbkdf2(String plain, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(plain.toCharArray(), salt, ITERASI, PANJANG_KUNCI);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 tidak tersedia", e);
        }
    }

    /** BR-09: huruf kecil, trim, spasi ganda dihapus. */
    public static String normalisasi(String s) {
        if (s == null) return "";
        return s.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    /** SHA-256 (hex) dari jawaban yang sudah dinormalisasi. */
    public static String hashJawaban(String jawaban) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(normalisasi(jawaban).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    /** PIN acak 6 digit. */
    public static String buatPin() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    /** Kode laporan, mis. LH-20261202-001. */
    public static String buatKode(String awalan, LocalDate tanggal, int urutan) {
        return String.format("%s-%s-%03d", awalan, tanggal.format(DateTimeFormatter.BASIC_ISO_DATE), urutan);
    }
}

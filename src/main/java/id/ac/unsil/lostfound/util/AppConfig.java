package id.ac.unsil.lostfound.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Membaca config.properties (berkas di folder kerja, lalu classpath, lalu bawaan). */
public final class AppConfig {
    private static final Properties PROPS = muat();

    private AppConfig() { }

    private static Properties muat() {
        Properties p = new Properties();
        p.setProperty("db.url", "jdbc:mysql://localhost:3306/slfms?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Jakarta");
        p.setProperty("db.user", "root");
        p.setProperty("db.password", "");
        File f = new File("config.properties");
        try {
            if (f.exists()) {
                try (InputStream in = new FileInputStream(f)) { p.load(in); }
            } else {
                try (InputStream in = AppConfig.class.getResourceAsStream("/config.properties")) {
                    if (in != null) p.load(in);
                }
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca config.properties: " + e.getMessage());
        }
        return p;
    }

    public static String get(String kunci) { return PROPS.getProperty(kunci); }
}

package id.ac.unsil.lostfound;

import id.ac.unsil.lostfound.ui.BerandaUtama;
import javax.swing.*;

/** Titik masuk aplikasi. */
public class App {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");   // opsional (FlatLaf)
        } catch (Exception e) {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) { }
        }
        // Tugas awal di thread latar: akun admin awal + penutupan laporan kedaluwarsa (BR-01).
        new Thread(() -> {
            try {
                AppContext.get().auth().seedAdminAwal();
                int n = AppContext.get().laporan().prosesKedaluwarsa();
                if (n > 0) System.out.println(n + " laporan penemuan ditutup karena kedaluwarsa.");
            } catch (RuntimeException e) {
                System.err.println("Inisialisasi: " + e.getMessage());
            }
        }, "init").start();
        SwingUtilities.invokeLater(() -> new BerandaUtama().setVisible(true));
    }
}

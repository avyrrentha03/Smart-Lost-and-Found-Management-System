package id.ac.unsil.lostfound.ui;

import id.ac.unsil.lostfound.exception.DatabaseException;
import id.ac.unsil.lostfound.exception.SlfException;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.*;

/** Pembantu UI: operasi DB lewat SwingWorker, dialog galat, dan pembangun form. */
public final class UiUtil {
    private UiUtil() { }

    public static final Font JUDUL = new Font(Font.SANS_SERIF, Font.BOLD, 20);

    /** Menjalankan pekerjaan di thread latar; hasil/galat ditangani di EDT agar UI tidak membeku. */
    public static <T> void kerja(Component parent, Callable<T> pekerjaan, Consumer<T> selesai) {
        Cursor lama = parent == null ? null : parent.getCursor();
        if (parent != null) parent.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return pekerjaan.call(); }

            @Override protected void done() {
                if (parent != null) parent.setCursor(lama);
                try {
                    selesai.accept(get());
                } catch (ExecutionException e) {
                    galat(parent, e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    public static void galat(Component parent, Throwable t) {
        String pesan;
        int jenis = JOptionPane.WARNING_MESSAGE;
        if (t instanceof DatabaseException) {
            pesan = t.getMessage();
            jenis = JOptionPane.ERROR_MESSAGE;
            System.err.println("[DB] " + t.getMessage() + (t.getCause() != null ? " <- " + t.getCause().getMessage() : ""));
        } else if (t instanceof SlfException) {
            pesan = t.getMessage();
        } else {
            pesan = "Terjadi kesalahan tak terduga. Silakan coba lagi.";
            jenis = JOptionPane.ERROR_MESSAGE;
            if (t != null) t.printStackTrace();
        }
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", jenis);
    }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static JSpinner spinnerWaktu(LocalDateTime awal) {
        JSpinner s = new JSpinner(new SpinnerDateModel(Date.from(awal.atZone(ZoneId.systemDefault()).toInstant()), null, null, java.util.Calendar.MINUTE));
        s.setEditor(new JSpinner.DateEditor(s, "dd-MM-yyyy HH:mm"));
        return s;
    }

    public static LocalDateTime nilai(JSpinner s) {
        return LocalDateTime.ofInstant(((Date) s.getValue()).toInstant(), ZoneId.systemDefault()).withSecond(0).withNano(0);
    }

    public static JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> aksi.run());
        return b;
    }

    public static JTextArea area(int baris, int kolom) {
        JTextArea a = new JTextArea(baris, kolom);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        return a;
    }

    /** Pembangun form dua kolom (label - komponen) dengan GridBagLayout. */
    public static class Form extends JPanel {
        private int baris = 0;

        public Form() { super(new GridBagLayout()); setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12)); }

        public void judul(String teks) {
            JLabel l = new JLabel(teks);
            l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
            l.setBorder(BorderFactory.createEmptyBorder(10, 0, 2, 0));
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = 0; g.gridy = baris++; g.gridwidth = 2; g.anchor = GridBagConstraints.WEST;
            add(l, g);
        }

        public void tambah(String label, JComponent c) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = 0; g.gridy = baris; g.anchor = GridBagConstraints.NORTHWEST; g.insets = new Insets(3, 0, 3, 10);
            add(new JLabel(label), g);
            g = new GridBagConstraints();
            g.gridx = 1; g.gridy = baris++; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(3, 0, 3, 0);
            add(c instanceof JTextArea ? new JScrollPane(c) : c, g);
        }

        public void tambahPenuh(JComponent c) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = 0; g.gridy = baris++; g.gridwidth = 2; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
            add(c, g);
        }
    }

    public static LocalDate parseTanggal(String s) {
        if (s == null || s.isBlank()) return null;
        try {
            return LocalDate.parse(s.trim());
        } catch (java.time.format.DateTimeParseException e) {
            throw new id.ac.unsil.lostfound.exception.ValidasiException("Format tanggal harus yyyy-MM-dd (contoh 2026-12-02).");
        }
    }
}

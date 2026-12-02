package id.ac.unsil.lostfound.ui.umum;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import javax.swing.*;

/** Menampilkan kode laporan + PIN sekali saja, dengan tombol salin. */
public class DialogKodePin extends JDialog {
    public DialogKodePin(Window parent, String judul, String kode, String pin, String catatan) {
        super(parent, judul, ModalityType.APPLICATION_MODAL);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.anchor = GridBagConstraints.WEST; g.insets = new Insets(2, 0, 8, 0);
        JTextArea c = new JTextArea(catatan);
        c.setEditable(false); c.setOpaque(false); c.setLineWrap(true); c.setWrapStyleWord(true); c.setColumns(36);
        c.setRows(Math.max(2, catatan.length() / 38 + 1));
        p.add(c, g);

        baris(p, 1, "Kode laporan", kode);
        baris(p, 2, "PIN (6 digit)", pin);

        JLabel w = new JLabel("<html><b>Catat kode dan PIN ini sekarang.</b> PIN hanya ditampilkan satu kali.</html>");
        w.setForeground(new Color(0xB00020));
        g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2; g.insets = new Insets(12, 0, 8, 0); g.anchor = GridBagConstraints.WEST;
        p.add(w, g);

        JButton salin = new JButton("Salin kode + PIN");
        salin.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection("Kode: " + kode + "\nPIN: " + pin), null);
            salin.setText("Tersalin");
        });
        JButton tutup = new JButton("Sudah saya catat");
        tutup.addActionListener(e -> dispose());
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(salin);
        bawah.add(tutup);
        g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL;
        p.add(bawah, g);

        setContentPane(p);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                if (JOptionPane.showConfirmDialog(DialogKodePin.this, "Apakah Anda sudah mencatat kode dan PIN?", "Konfirmasi",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) dispose();
            }
        });
        pack();
        setLocationRelativeTo(parent);
    }

    private static void baris(JPanel p, int y, String label, String nilai) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = y; g.anchor = GridBagConstraints.WEST; g.insets = new Insets(4, 0, 4, 16);
        p.add(new JLabel(label), g);
        JTextField f = new JTextField(nilai, 14);
        f.setEditable(false);
        f.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        g = new GridBagConstraints();
        g.gridx = 1; g.gridy = y; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        p.add(f, g);
    }
}

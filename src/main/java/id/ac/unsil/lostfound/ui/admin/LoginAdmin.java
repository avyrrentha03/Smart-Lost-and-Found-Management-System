package id.ac.unsil.lostfound.ui.admin;

import id.ac.unsil.lostfound.AppContext;
import id.ac.unsil.lostfound.model.Admin;
import id.ac.unsil.lostfound.ui.UiUtil;
import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;

public class LoginAdmin extends JDialog {
    private final JTextField user = new JTextField(18);
    private final JPasswordField sandi = new JPasswordField(18);

    public LoginAdmin(Window parent, Consumer<Admin> berhasil) {
        super(parent, "Login Admin", ModalityType.APPLICATION_MODAL);
        UiUtil.Form f = new UiUtil.Form();
        f.tambah("Username", user);
        f.tambah("Sandi", sandi);
        setLayout(new BorderLayout());
        add(f, BorderLayout.CENTER);
        JButton masuk = new JButton("Masuk");
        masuk.addActionListener(e -> UiUtil.kerja(this, () -> AppContext.get().auth().loginAdmin(user.getText(), new String(sandi.getPassword())),
            (Admin a) -> { dispose(); berhasil.accept(a); }));
        getRootPane().setDefaultButton(masuk);
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.add(UiUtil.tombol("Batal", this::dispose));
        bawah.add(masuk);
        add(bawah, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(parent);
    }
}

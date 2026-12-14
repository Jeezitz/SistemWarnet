package com.mycompany.sistemwarnet.controller;

import com.mycompany.sistemwarnet.view.DialogHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/** Controller untuk form login petugas. */
public class LoginController {
    private static final String USERNAME_DEMO = "warnet";
    private static final String PASSWORD_DEMO = "warnet123";
    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblPesan;
    private Runnable aksiLoginBerhasil;

    public void setAksiLoginBerhasil(Runnable aksi) { this.aksiLoginBerhasil = aksi; }

    @FXML private void handleLogin() {
        String username = tfUsername.getText() == null ? "" : tfUsername.getText().trim();
        String password = pfPassword.getText() == null ? "" : pfPassword.getText();
        if (username.isEmpty() || password.isEmpty()) {
            lblPesan.setText("Username dan password wajib diisi.");
            DialogHelper.peringatan("Login Belum Lengkap", "Isi username dan password terlebih dahulu.");
            return;
        }
        if (username.equalsIgnoreCase(USERNAME_DEMO) && password.equals(PASSWORD_DEMO)) {
            lblPesan.setText("Login berhasil.");
            if (aksiLoginBerhasil != null) aksiLoginBerhasil.run();
        } else {
            lblPesan.setText("Username atau password tidak sesuai.");
            DialogHelper.error("Login Gagal", "Username atau password salah.");
        }
    }

    @FXML private void handleEnter(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) { handleLogin(); event.consume(); }
    }
}

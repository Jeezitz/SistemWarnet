package com.mycompany.sistemwarnet;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;

/** Launcher JavaFX: Login dibuat programmatic, dashboard menggunakan FXML. */
public class SistemWarnetFX extends Application {
    private Stage stage;
    private Warnet warnet;

    @Override public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Sistem Warnet Gaming");
        stage.setMinWidth(980); stage.setMinHeight(680);
        stage.setWidth(1180); stage.setHeight(780);
        try {
            warnet = Warnet.muatData();
            if (warnet == null) {
                warnet = dataAwal(); warnet.simpanData();
                Warnet.catatLog("Aplikasi dibuka dan data awal dibuat.");
            }
        } catch (Exception ex) {
            DialogHelper.error("Gagal Memuat Data", ex.getMessage() == null ? ex.toString() : ex.getMessage());
            warnet = dataAwal();
        }
        stage.setOnCloseRequest(event -> {
            if (!DialogHelper.konfirmasi("Konfirmasi Keluar", "Apakah Anda yakin ingin menutup aplikasi?")) {
                event.consume(); // WindowEvent: batalkan penutupan jika pengguna memilih Cancel.
            } else {
                warnet.simpanData(); Warnet.catatLog("Aplikasi ditutup.");
            }
        });
        stage.setScene(sceneLogin()); stage.centerOnScreen(); stage.show();
    }

    private Scene sceneLogin() {
        Label brand = new Label("WARNET");
        brand.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #f5c542;");
        Label subtitle = new Label("Sistem Pengelolaan Warnet Gaming");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #cbd5e1;");
        TextField username = new TextField(); username.setPromptText("Username petugas"); username.setMaxWidth(300);
        PasswordField password = new PasswordField(); password.setPromptText("Password"); password.setMaxWidth(300);
        Label message = new Label("Masuk menggunakan akun petugas."); message.setStyle("-fx-text-fill: #cbd5e1;");
        Button login = new Button("Masuk"); login.setMaxWidth(300);
        login.setStyle("-fx-background-color: #eab308; -fx-font-weight: bold; -fx-background-radius: 8;");
        login.setOnAction(event -> {
            String user = username.getText() == null ? "" : username.getText().trim();
            String pass = password.getText() == null ? "" : password.getText();
            if (user.isEmpty() || pass.isEmpty()) {
                message.setText("Username dan password wajib diisi.");
                DialogHelper.peringatan("Login Belum Lengkap", "Isi username dan password terlebih dahulu.");
            } else if (user.equalsIgnoreCase("warnet") && pass.equals("warnet123")) {
                Warnet.catatLog("Petugas berhasil login.");
                try { tampilkanDashboard(); }
                catch (IOException ex) {
                    DialogHelper.error("Dashboard Gagal Dibuka", "FXML tidak dapat dimuat: " + ex.getMessage());
                    ex.printStackTrace();
                }
            } else {
                message.setText("Username atau password tidak sesuai.");
                DialogHelper.error("Login Gagal", "Username atau password salah.");
            }
        });
        password.setOnKeyPressed(event -> { if (event.getCode() == KeyCode.ENTER) { login.fire(); event.consume(); } });
        VBox form = new VBox(12, brand, subtitle, username, password, login, message);
        form.setAlignment(Pos.CENTER); form.setPadding(new Insets(35)); form.setMaxWidth(390);
        form.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 18;");
        StackPane root = new StackPane(form); root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #334155);");
        return new Scene(root, 1000, 700);
    }

    private void tampilkanDashboard() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/mycompany/sistemwarnet/DashboardView.fxml"));
        Parent root = loader.load();
        DashboardController controller = loader.getController();
        controller.setWarnet(warnet);
        controller.setAksiLogout(() -> { stage.setScene(sceneLogin()); stage.setTitle("Sistem Warnet Gaming"); });
        stage.setScene(new Scene(root, 1180, 780));
        stage.setTitle("Dashboard - " + warnet.getNamaWarnet());
        stage.centerOnScreen();
    }

    private Warnet dataAwal() {
        Warnet w = new Warnet("Sistem Warnet Gaming");
        w.tambahPerangkat(new PC(1, "PC-01", 5000, "Tersedia", "Intel Core i5", "RTX 3060"));
        w.tambahPerangkat(new PC(2, "PC-02", 5000, "Digunakan", "Ryzen 5", "GTX 1660"));
        w.tambahPerangkat(new Konsol(3, "PS-01", 10000, "Tersedia", "PlayStation 5", 2));
        w.tambahPerangkat(new Konsol(4, "PS-02", 8000, "Tersedia", "PlayStation 4", 2));
        w.tambahPerangkat(new Laptop(5, "LAP-01", 7000, "Tersedia", "Ryzen 5", "15.6 Inch"));
        w.tambahPelanggan(new Pelanggan("PLG001", "Andi"));
        w.tambahPelanggan(new Pelanggan("PLG002", "Budi"));
        w.tambahPelanggan(new Pelanggan("PLG003", "Citra"));
        return w;
    }

    public static void main(String[] args) { launch(args); }
}

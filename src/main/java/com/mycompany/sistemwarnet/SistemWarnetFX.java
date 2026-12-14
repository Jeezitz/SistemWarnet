package com.mycompany.sistemwarnet;

import com.mycompany.sistemwarnet.model.*;
import com.mycompany.sistemwarnet.controller.LoginController;
import com.mycompany.sistemwarnet.controller.DashboardController;
import com.mycompany.sistemwarnet.view.DialogHelper;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/** Bootstrap aplikasi JavaFX: memuat View dan menghubungkan Controller dengan Model. */
public class SistemWarnetFX extends Application {
    private Stage stage;
    private Warnet warnet;
    private static final String LOGIN_FXML = "/com/mycompany/sistemwarnet/LoginView.fxml";
    private static final String DASHBOARD_FXML = "/com/mycompany/sistemwarnet/DashboardView.fxml";

    @Override public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Sistem Warnet Gaming");
        stage.setMinWidth(980); stage.setMinHeight(680); stage.setWidth(1180); stage.setHeight(780);
        try {
            warnet = Warnet.muatData();
            if (warnet == null) { warnet = dataAwal(); warnet.simpanData(); Warnet.catatLog("Aplikasi dibuka dan data awal dibuat."); }
        } catch (Exception ex) {
            DialogHelper.error("Gagal Memuat Data", ex.getMessage() == null ? ex.toString() : ex.getMessage());
            warnet = dataAwal();
        }
        stage.setOnCloseRequest(event -> {
            if (!DialogHelper.konfirmasi("Konfirmasi Keluar", "Apakah Anda yakin ingin menutup aplikasi?")) event.consume();
            else { warnet.simpanData(); Warnet.catatLog("Aplikasi ditutup."); }
        });
        tampilkanLogin(); stage.centerOnScreen(); stage.show();
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(LOGIN_FXML));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setAksiLoginBerhasil(() -> { Warnet.catatLog("Petugas berhasil login."); try { tampilkanDashboard(); } catch (IOException ex) { DialogHelper.error("Dashboard Gagal Dibuka", ex.getMessage()); } });
            stage.setScene(new Scene(root, 1000, 700));
            stage.setTitle("Sistem Warnet Gaming");
        } catch (IOException ex) { DialogHelper.error("Login Gagal Dibuka", ex.getMessage()); }
    }

    private void tampilkanDashboard() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(DASHBOARD_FXML));
        Parent root = loader.load();
        DashboardController controller = loader.getController();
        controller.setWarnet(warnet);
        controller.setAksiLogout(this::tampilkanLogin);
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
        w.tambahPelanggan(new Pelanggan("PLG001", "Andi")); w.tambahPelanggan(new Pelanggan("PLG002", "Budi")); w.tambahPelanggan(new Pelanggan("PLG003", "Citra"));
        return w;
    }
    public static void main(String[] args) { launch(args); }
}

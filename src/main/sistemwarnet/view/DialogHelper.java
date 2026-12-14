package com.mycompany.sistemwarnet.view;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

/** Kumpulan Alert dan Dialog reusable untuk aplikasi Sistem Warnet. */
public final class DialogHelper {
    private DialogHelper() { }

    private static void tampilkan(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void informasi(String judul, String pesan) {
        tampilkan(Alert.AlertType.INFORMATION, judul, pesan);
    }

    public static void peringatan(String judul, String pesan) {
        tampilkan(Alert.AlertType.WARNING, judul, pesan);
    }

    public static void error(String judul, String pesan) {
        tampilkan(Alert.AlertType.ERROR, judul, pesan);
    }

    public static boolean konfirmasi(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> inputTeks(String judul, String header,
                                              String pesan, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(pesan);
        return dialog.showAndWait();
    }

    public static Optional<String> pilihOpsi(String judul, String header,
                                              String pesan, String awal,
                                              List<String> pilihan) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(awal, pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(pesan);
        return dialog.showAndWait();
    }
}

package com.mycompany.sistemwarnet;

import java.util.ArrayList;
import java.util.Optional;
import javafx.application.Application;
import static javafx.application.Application.launch;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleStringProperty;

public class SistemWarnetFX extends Application {
    private Stage stage;
    private Warnet warnet;
    private BorderPane dashboardRoot;
    private final ObservableList<Perangkat> perangkatTampil = FXCollections.observableArrayList();
    private TableView<Perangkat> tabel;
    private TextField cariField;
    private ComboBox<String> tipeField;
    private TextField namaField, hargaField, detailSatuField, detailDuaField;
    private ComboBox<String> statusField;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Sistem Warnet Gaming");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setWidth(1120);
        stage.setHeight(720);
        stage.centerOnScreen();

        warnet = Warnet.muatData();
        if (warnet == null) {
            warnet = dataAwal();
            warnet.simpanData();
            Warnet.catatLog("Aplikasi JavaFX dibuka dan data awal dibuat.");
        }

        stage.setScene(sceneLogin());
        stage.show();
    }

    private Scene sceneLogin() {
        Label brand = new Label("WARNET");
        brand.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #f5c542;");
        Label subtitle = new Label("Sistem Pengelolaan Warnet Gaming");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #cbd5e1;");

        TextField username = new TextField();
        username.setPromptText("Username petugas");
        username.setMaxWidth(300);
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.setMaxWidth(300);

        Label message = new Label("Masuk menggunakan akun petugas.");
        message.setStyle("-fx-text-fill: #cbd5e1;");

        Button loginButton = button("Masuk", true);
        loginButton.setMaxWidth(300);
        loginButton.setOnAction(event -> {
            if (username.getText().trim().equalsIgnoreCase("warnet")
                    && password.getText().equals("warnet123")) {
                message.setText("Login berhasil.");
                Warnet.catatLog("Petugas login ke aplikasi.");
                stage.setScene(sceneDashboard());
            } else {
                message.setText("Username atau password tidak sesuai.");
            }
        });
        password.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                loginButton.fire();
            }
        });

        VBox form = new VBox(12, brand, subtitle, username, password, loginButton, message);
        form.setAlignment(Pos.CENTER);
        form.setPadding(new Insets(35));
        form.setMaxWidth(390);
        form.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 18;");

        StackPane root = new StackPane(form);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #334155);");
        Scene scene = new Scene(root, 900, 600);
        return scene;
    }

    private Scene sceneDashboard() {
        Label title = new Label("Dashboard Sistem Warnet");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        Label subtitle = new Label("Kelola perangkat dan data warnet dari satu halaman.");
        subtitle.setStyle("-fx-text-fill: #cbd5e1;");

        VBox heading = new VBox(4, title, subtitle);
        heading.setPadding(new Insets(16));
        HBox top = new HBox(heading);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setStyle("-fx-background-color: #1e293b;");

        Button perangkatButton = button("Daftar Perangkat", false);
        Button pelangganButton = button("Data Pelanggan", false);
        Button infoButton = button("Info Warnet", false);
        Button logButton = button("Riwayat Log", false);
        Button logoutButton = button("Logout", false);

        VBox sidebar = new VBox(10, perangkatButton, pelangganButton, infoButton, logButton, logoutButton);
        sidebar.setPadding(new Insets(18));
        sidebar.setPrefWidth(190);
        sidebar.setStyle("-fx-background-color: #0f172a;");

        perangkatButton.setOnAction(e -> showDeviceView());
        pelangganButton.setOnAction(e -> showCustomers());
        infoButton.setOnAction(e -> showInfo());
        logButton.setOnAction(e -> showLogs());
        logoutButton.setOnAction(e -> {
            warnet.simpanData();
            Warnet.catatLog("Petugas logout dari aplikasi.");
            stage.setScene(sceneLogin());
        });

        dashboardRoot = new BorderPane();
        dashboardRoot.setTop(top);
        dashboardRoot.setLeft(sidebar);
        dashboardRoot.setCenter(buildDeviceView());
        dashboardRoot.setStyle("-fx-background-color: #f1f5f9;");

        Scene scene = new Scene(dashboardRoot, 1120, 720);
        return scene;
    }

    // Menampilkan kembali halaman daftar perangkat pada area utama dashboard.
    private void showDeviceView() {
        if (dashboardRoot != null) {
            dashboardRoot.setCenter(buildDeviceView());
        }
    }

    private VBox buildDeviceView() {
        Label sectionTitle = new Label("Data Perangkat");
        sectionTitle.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        cariField = new TextField();
        cariField.setPromptText("Cari perangkat berdasarkan nama atau ID...");
        cariField.setMaxWidth(Double.MAX_VALUE);
        cariField.setOnKeyReleased(e -> filterPerangkat());

        HBox searchRow = new HBox(10, new Label("Pencarian:"), cariField);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(cariField, Priority.ALWAYS);

        tabel = new TableView<>();
        tabel.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabel.setPlaceholder(new Label("Data perangkat tidak ditemukan."));
        TableColumn<Perangkat, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getId())));
        TableColumn<Perangkat, String> namaCol = new TableColumn<>("Nama Perangkat");
        namaCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNamaPerangkat()));
        TableColumn<Perangkat, String> tipeCol = new TableColumn<>("Jenis");
        tipeCol.setCellValueFactory(data -> new SimpleStringProperty(jenisPerangkat(data.getValue())));
        TableColumn<Perangkat, String> hargaCol = new TableColumn<>("Tarif/Jam");
        hargaCol.setCellValueFactory(data -> new SimpleStringProperty("Rp" + data.getValue().getHargaPerJam()));
        TableColumn<Perangkat, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        TableColumn<Perangkat, String> detailCol = new TableColumn<>("Spesifikasi");
        detailCol.setCellValueFactory(data -> new SimpleStringProperty(detailPerangkat(data.getValue())));
        tabel.getColumns().addAll(idCol, namaCol, tipeCol, hargaCol, statusCol, detailCol);
        tabel.setRowFactory(tv -> {
            TableRow<Perangkat> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 2) {
                    Perangkat d = row.getItem();
                    new Alert(Alert.AlertType.INFORMATION, detailPerangkat(d),
                            ButtonType.OK).showAndWait();
                }
            });
            return row;
        });

        Label formTitle = new Label("Tambah Perangkat");
        formTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        tipeField = new ComboBox<>(FXCollections.observableArrayList("PC", "Konsol", "Laptop"));
        tipeField.getSelectionModel().selectFirst();
        namaField = new TextField(); namaField.setPromptText("Nama perangkat");
        hargaField = new TextField(); hargaField.setPromptText("Tarif per jam");
        statusField = new ComboBox<>(FXCollections.observableArrayList("Tersedia", "Digunakan"));
        statusField.getSelectionModel().select("Tersedia");
        detailSatuField = new TextField(); detailSatuField.setPromptText("Processor / jenis konsol");
        detailDuaField = new TextField(); detailDuaField.setPromptText("GPU / layar / jumlah controller");

        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(8);
        form.add(new Label("Jenis"), 0, 0); form.add(tipeField, 1, 0);
        form.add(new Label("Nama"), 2, 0); form.add(namaField, 3, 0);
        form.add(new Label("Tarif (Rp)"), 0, 1); form.add(hargaField, 1, 1);
        form.add(new Label("Status"), 2, 1); form.add(statusField, 3, 1);
        form.add(new Label("Spesifikasi 1"), 0, 2); form.add(detailSatuField, 1, 2);
        form.add(new Label("Spesifikasi 2"), 2, 2); form.add(detailDuaField, 3, 2);
        for (int i = 1; i <= 3; i++) GridPane.setHgrow(form.getChildren().get(i), Priority.ALWAYS);
        form.setPadding(new Insets(12));
        form.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Button addButton = button("Tambah Data", true);
        Button saveButton = button("Simpan Data", false);
        Button refreshButton = button("Refresh", false);
        HBox actions = new HBox(10, addButton, saveButton, refreshButton);
        actions.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("Data perangkat dimuat.");
        statusLabel.setStyle("-fx-text-fill: #475569;");
        addButton.setOnAction(e -> addDevice());
        saveButton.setOnAction(e -> saveData());
        refreshButton.setOnAction(e -> refreshTable());

        VBox content = new VBox(12, sectionTitle, searchRow, tabel, formTitle, form, actions, statusLabel);
        content.setPadding(new Insets(18));
        VBox.setVgrow(tabel, Priority.ALWAYS);
        refreshTable();
        return content;
    }

    private void addDevice() {
        try {
            String nama = namaField.getText().trim();
            String hargaText = hargaField.getText().trim().replace(',', '.');
            if (nama.isEmpty() || hargaText.isEmpty() || detailSatuField.getText().trim().isEmpty()) {
                statusLabel.setText("Lengkapi nama, tarif, dan spesifikasi perangkat.");
                return;
            }
            double harga = Double.parseDouble(hargaText);
            if (harga <= 0) {
                statusLabel.setText("Tarif harus lebih besar dari 0.");
                return;
            }
            int id = warnet.getDaftarPerangkat().stream().mapToInt(Perangkat::getId).max().orElse(0) + 1;
            String status = statusField.getValue();
            String jenis = tipeField.getValue();
            Perangkat perangkat;
            if ("PC".equals(jenis)) {
                perangkat = new PC(id, nama, harga, status, detailSatuField.getText().trim(), detailDuaField.getText().trim());
            } else if ("Konsol".equals(jenis)) {
                int controller = Integer.parseInt(detailDuaField.getText().trim());
                perangkat = new Konsol(id, nama, harga, status, detailSatuField.getText().trim(), controller);
            } else {
                perangkat = new Laptop(id, nama, harga, status, detailSatuField.getText().trim(), detailDuaField.getText().trim());
            }
            warnet.tambahPerangkat(perangkat);
            Warnet.catatLog("Perangkat ditambahkan melalui GUI: " + nama);
            refreshTable();
            namaField.clear(); hargaField.clear(); detailSatuField.clear(); detailDuaField.clear();
            statusLabel.setText("Perangkat berhasil ditambahkan. Klik Simpan Data untuk menyimpan.");
        } catch (NumberFormatException ex) {
            statusLabel.setText("Tarif dan jumlah controller harus berupa angka yang valid.");
        } catch (Exception ex) {
            statusLabel.setText("Gagal menambahkan perangkat: " + ex.getMessage());
        }
    }

    private void saveData() {
        try {
            warnet.simpanData();
            Warnet.catatLog("Data warnet disimpan melalui GUI.");
            statusLabel.setText("Data berhasil disimpan ke data_warnet.ser.");
        } catch (Exception e) {
            statusLabel.setText("Penyimpanan gagal: " + e.getMessage());
        }
    }

    private void refreshTable() {
        perangkatTampil.setAll(warnet.getDaftarPerangkat());
        if (tabel != null) tabel.setItems(perangkatTampil);
        filterPerangkat();
    }

    private void filterPerangkat() {
        if (tabel == null || cariField == null) return;
        String keyword = cariField.getText() == null ? "" : cariField.getText().trim().toLowerCase();
        ArrayList<Perangkat> hasil = new ArrayList<>();
        for (Perangkat p : warnet.getDaftarPerangkat()) {
            if (String.valueOf(p.getId()).contains(keyword)
                    || p.getNamaPerangkat().toLowerCase().contains(keyword)
                    || jenisPerangkat(p).toLowerCase().contains(keyword)) {
                hasil.add(p);
            }
        }
        perangkatTampil.setAll(hasil);
    }

    private void showCustomers() {
        TextArea area = new TextArea();
        area.setEditable(false);
        StringBuilder text = new StringBuilder();
        warnet.getDataPelanggan().values().forEach(p ->
                text.append(p.getIdPelanggan()).append(" — ").append(p.getNama()).append("\n"));
        area.setText(text.length() == 0 ? "Belum ada data pelanggan." : text.toString());
        showDialog("Data Pelanggan", area);
    }

    private void showInfo() {
        TextArea area = new TextArea("Nama Warnet: " + warnet.getNamaWarnet()
                + "\nRuangan: " + warnet.getRuangan().getNamaRuangan()
                + "\nKapasitas: " + warnet.getRuangan().getKapasitas()
                + "\nJumlah perangkat: " + warnet.getDaftarPerangkat().size()
                + "\nJumlah pelanggan: " + warnet.getDataPelanggan().size());
        area.setEditable(false);
        showDialog("Informasi Warnet", area);
    }

    private void showLogs() {
        TextArea area = new TextArea(Warnet.bacaLog());
        area.setEditable(false);
        area.setWrapText(true);
        showDialog("Riwayat Aktivitas", area);
    }

    private void showDialog(String title, TextArea area) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().setContent(area);
        dialog.getDialogPane().setPrefSize(520, 360);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private Button button(String text, boolean primary) {
        Button button = new Button(text);
        String base = primary
                ? "-fx-background-color: #eab308; -fx-text-fill: #111827; -fx-font-weight: bold; -fx-background-radius: 8;"
                : "-fx-background-color: #334155; -fx-text-fill: white; -fx-background-radius: 8;";
        String hover = primary
                ? "-fx-background-color: #facc15; -fx-text-fill: #111827; -fx-font-weight: bold; -fx-background-radius: 8;"
                : "-fx-background-color: #475569; -fx-text-fill: white; -fx-background-radius: 8;";
        button.setStyle(base);
        button.setPadding(new Insets(9, 14, 9, 14));
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(base));
        return button;
    }

    private String jenisPerangkat(Perangkat p) {
        if (p instanceof PC) return "PC";
        if (p instanceof Konsol) return "Konsol";
        if (p instanceof Laptop) return "Laptop";
        return "Perangkat";
    }

    private String detailPerangkat(Perangkat p) {
        if (p instanceof PC) {
            PC pc = (PC) p;
            return pc.getProcessor() + " / " + pc.getKartuGrafis();
        }
        if (p instanceof Konsol) {
            Konsol k = (Konsol) p;
            return k.getJenisKonsol() + " / " + k.getJumlahController() + " controller";
        }
        if (p instanceof Laptop) {
            Laptop l = (Laptop) p;
            return l.getProcessor() + " / " + l.getUkuranLayar();
        }
        return "-";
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

    public static void main(String[] args) {
        launch(args);
    }
}

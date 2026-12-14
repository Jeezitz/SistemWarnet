package com.mycompany.sistemwarnet.controller;

import com.mycompany.sistemwarnet.model.*;
import com.mycompany.sistemwarnet.view.DialogHelper;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

/** Controller untuk DashboardView.fxml. */
public class DashboardController {
    @FXML private Label lblNamaWarnet, lblStatus;
    @FXML private TextField tfCari, tfNama, tfHarga, tfDetailSatu, tfDetailDua;
    @FXML private ComboBox<String> cbStatus;
    @FXML private DatePicker dpTanggal;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkKonfirmasi;
    @FXML private RadioButton rbPC, rbKonsol, rbLaptop;
    @FXML private TableView<Perangkat> tabelPerangkat;
    @FXML private TableColumn<Perangkat, String> colId, colNama, colJenis, colHarga, colStatus, colDetail;
    @FXML private ListView<String> lvRingkasan;

    private Warnet warnet;
    private Runnable aksiLogout;
    private final ObservableList<Perangkat> dataTampil = FXCollections.observableArrayList();

    public void setWarnet(Warnet warnet) {
        if (warnet == null) throw new IllegalArgumentException("Objek Warnet tidak boleh null.");
        this.warnet = warnet;
        lblNamaWarnet.setText(warnet.getNamaWarnet());
        refreshTable();
    }

    public void setAksiLogout(Runnable aksiLogout) { this.aksiLogout = aksiLogout; }

    @FXML
    public void initialize() {
        cbStatus.setItems(FXCollections.observableArrayList("Tersedia", "Digunakan"));
        cbStatus.getSelectionModel().select("Tersedia");
        dpTanggal.setValue(LocalDate.now());
        tabelPerangkat.setItems(dataTampil);
        colId.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        colNama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNamaPerangkat()));
        colJenis.setCellValueFactory(d -> new SimpleStringProperty(jenisPerangkat(d.getValue())));
        colHarga.setCellValueFactory(d -> new SimpleStringProperty("Rp" + d.getValue().getHargaPerJam()));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));
        colDetail.setCellValueFactory(d -> new SimpleStringProperty(detailPerangkat(d.getValue())));
        lblStatus.setText("Pilih jenis perangkat dan lengkapi formulir.");
        perbaruiPetunjuk();
    }

    private String jenisTerpilih() {
        if (rbKonsol.isSelected()) return "Konsol";
        if (rbLaptop.isSelected()) return "Laptop";
        return "PC";
    }

    @FXML private void handleJenisBerubah(ActionEvent event) {
        perbaruiPetunjuk();
        Object sumber = event.getSource(); // contoh penggunaan event.getSource()
        lblStatus.setText("Jenis perangkat dipilih: " + jenisTerpilih()
                + " (pemicu: " + sumber.getClass().getSimpleName() + ")");
    }

    private void perbaruiPetunjuk() {
        if (tfDetailSatu == null || tfDetailDua == null) return;
        if ("Konsol".equals(jenisTerpilih())) {
            tfDetailSatu.setPromptText("Contoh: PlayStation 5");
            tfDetailDua.setPromptText("Jumlah controller (angka)");
        } else if ("Laptop".equals(jenisTerpilih())) {
            tfDetailSatu.setPromptText("Contoh: Ryzen 5");
            tfDetailDua.setPromptText("Contoh: 15.6 Inch");
        } else {
            tfDetailSatu.setPromptText("Contoh: Intel Core i5");
            tfDetailDua.setPromptText("Contoh: RTX 3060");
        }
    }

    private boolean validasiInput() {
        tfNama.setStyle(""); tfHarga.setStyle("");
        tfDetailSatu.setStyle(""); tfDetailDua.setStyle("");
        String nama = tfNama.getText() == null ? "" : tfNama.getText().trim();
        String harga = tfHarga.getText() == null ? "" : tfHarga.getText().trim();
        String d1 = tfDetailSatu.getText() == null ? "" : tfDetailSatu.getText().trim();
        String d2 = tfDetailDua.getText() == null ? "" : tfDetailDua.getText().trim();

        // Validasi 1: kolom wajib dan trim().isEmpty().
        if (nama.isEmpty() || harga.isEmpty() || d1.isEmpty() || d2.isEmpty()) {
            if (nama.isEmpty()) tfNama.setStyle("-fx-border-color: #dc2626;");
            if (harga.isEmpty()) tfHarga.setStyle("-fx-border-color: #dc2626;");
            if (d1.isEmpty()) tfDetailSatu.setStyle("-fx-border-color: #dc2626;");
            if (d2.isEmpty()) tfDetailDua.setStyle("-fx-border-color: #dc2626;");
            DialogHelper.peringatan("Input Belum Lengkap", "Nama, tarif, dan kedua spesifikasi wajib diisi.");
            return false;
        }

        // Validasi 2: tipe dan rentang angka.
        try {
            double tarif = Double.parseDouble(harga.replace(',', '.'));
            if (!Double.isFinite(tarif) || tarif <= 0) {
                DialogHelper.peringatan("Tarif Tidak Valid", "Tarif harus berupa angka lebih besar dari nol.");
                tfHarga.setStyle("-fx-border-color: #dc2626;");
                return false;
            }
        } catch (NumberFormatException ex) {
            DialogHelper.error("Format Tarif Salah", "Tarif harus berupa angka, misalnya 5000.");
            tfHarga.setStyle("-fx-border-color: #dc2626;");
            return false;
        }

        // Validasi 3: jumlah controller wajib bilangan bulat positif untuk Konsol.
        if ("Konsol".equals(jenisTerpilih())) {
            try {
                if (Integer.parseInt(d2) <= 0) {
                    DialogHelper.peringatan("Jumlah Controller Tidak Valid", "Jumlah controller harus lebih dari nol.");
                    return false;
                }
            } catch (NumberFormatException ex) {
                DialogHelper.error("Format Controller Salah", "Jumlah controller harus berupa bilangan bulat.");
                tfDetailDua.setStyle("-fx-border-color: #dc2626;");
                return false;
            }
        }

        // Validasi 4: nama tidak boleh duplikat.
        for (Perangkat perangkat : warnet.getDaftarPerangkat()) {
            if (perangkat.getNamaPerangkat().equalsIgnoreCase(nama)) {
                DialogHelper.peringatan("Data Duplikat", "Nama perangkat sudah terdaftar.");
                tfNama.setStyle("-fx-border-color: #dc2626;");
                return false;
            }
        }

        // Validasi 5: tanggal dan persetujuan.
        if (dpTanggal.getValue() == null) {
            DialogHelper.peringatan("Tanggal Belum Dipilih", "Pilih tanggal input perangkat.");
            return false;
        }
        if (dpTanggal.getValue().isAfter(LocalDate.now())) {
            DialogHelper.peringatan("Tanggal Tidak Valid", "Tanggal input tidak boleh di masa depan.");
            return false;
        }
        if (cbStatus.getValue() == null) {
            DialogHelper.peringatan("Status Belum Dipilih", "Pilih status perangkat.");
            return false;
        }
        if (!chkKonfirmasi.isSelected()) {
            DialogHelper.peringatan("Konfirmasi Diperlukan", "Centang persetujuan sebelum menyimpan data.");
            return false;
        }
        return true;
    }

    @FXML private void handleTambahPerangkat(ActionEvent event) {
        try {
            if (warnet == null) throw new IllegalStateException("Data warnet belum dimuat.");
            if (!validasiInput()) return;
            String nama = tfNama.getText().trim();
            double harga = Double.parseDouble(tfHarga.getText().trim().replace(',', '.'));
            String jenis = jenisTerpilih();
            String status = cbStatus.getValue();
            String d1 = tfDetailSatu.getText().trim();
            String d2 = tfDetailDua.getText().trim();
            int id = warnet.getDaftarPerangkat().stream().mapToInt(Perangkat::getId).max().orElse(0) + 1;
            Perangkat perangkat;
            switch (jenis) {
                case "Konsol" -> perangkat = new Konsol(id, nama, harga, status, d1, Integer.parseInt(d2));
                case "Laptop" -> perangkat = new Laptop(id, nama, harga, status, d1, d2);
                default -> perangkat = new PC(id, nama, harga, status, d1, d2);
            }
            warnet.tambahPerangkat(perangkat);
            String catatan = taCatatan.getText() == null ? "" : taCatatan.getText().trim();
            Warnet.catatLog("Perangkat ditambahkan: " + nama + " | Jenis: " + jenis
                    + " | Tanggal: " + dpTanggal.getValue() + " | Catatan: " + (catatan.isEmpty() ? "-" : catatan));
            refreshTable();
            lblStatus.setText("Perangkat " + nama + " berhasil ditambahkan. Klik Simpan Data untuk menyimpan permanen.");
            DialogHelper.informasi("Berhasil", "Perangkat " + nama + " berhasil ditambahkan ke daftar.");
            bersihkanForm();
        } catch (NumberFormatException ex) {
            DialogHelper.error("Format Angka Salah", "Periksa tarif atau jumlah controller.");
        } catch (NullPointerException ex) {
            DialogHelper.error("Data Tidak Lengkap", "Ada komponen atau pilihan yang belum memiliki nilai.");
        } catch (Exception ex) {
            DialogHelper.error("Gagal Menambahkan Perangkat", ex.getMessage() == null ? ex.toString() : ex.getMessage());
            ex.printStackTrace();
        }
    }

    @FXML private void handleSimpanData(ActionEvent event) {
        try {
            if (warnet.getDaftarPerangkat().isEmpty()) {
                DialogHelper.peringatan("Data Kosong", "Belum ada perangkat untuk disimpan.");
                return;
            }
            warnet.simpanData(); // Method model saat ini menangani IOException secara internal.
            Warnet.catatLog("Data warnet disimpan melalui Dashboard FXML.");
            lblStatus.setText("Perintah penyimpanan telah dijalankan. Periksa data_warnet.ser.");
            DialogHelper.informasi("Simpan Data", "Proses penyimpanan data telah dijalankan.");
        } catch (Exception ex) {
            DialogHelper.error("Penyimpanan Gagal", ex.getMessage());
        }
    }

    @FXML private void handleBersihkanForm(ActionEvent event) { bersihkanForm(); }
    private void bersihkanForm() {
        tfNama.clear(); tfHarga.clear(); tfDetailSatu.clear(); tfDetailDua.clear(); taCatatan.clear();
        rbPC.setSelected(true); cbStatus.getSelectionModel().select("Tersedia");
        dpTanggal.setValue(LocalDate.now()); chkKonfirmasi.setSelected(false); perbaruiPetunjuk();
        lblStatus.setText("Form telah dibersihkan.");
    }

    @FXML private void handleRefresh(ActionEvent event) {
        tfCari.clear(); refreshTable();
        lblStatus.setText("Seluruh perangkat ditampilkan.");
    }

    private void refreshTable() {
        if (warnet == null || tabelPerangkat == null) return;
        dataTampil.setAll(warnet.getDaftarPerangkat());
        if (lvRingkasan != null) {
            lvRingkasan.getItems().setAll(warnet.getDaftarPerangkat().stream()
                    .map(p -> p.getNamaPerangkat() + " — " + jenisPerangkat(p) + " — " + p.getStatus()).toList());
        }
    }

    @FXML private void handleCariKeyReleased(KeyEvent event) {
        filterPerangkat();
        if (event.getCode() == KeyCode.ESCAPE) {
            tfCari.clear(); filterPerangkat();
        }
    }

    @FXML private void handleCariKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            filterPerangkat();
            lblStatus.setText("Pencarian dijalankan dengan tombol ENTER.");
            event.consume();
        }
    }

    private void filterPerangkat() {
        if (warnet == null) return;
        String kata = tfCari.getText() == null ? "" : tfCari.getText().trim().toLowerCase();
        ArrayList<Perangkat> hasil = new ArrayList<>();
        for (Perangkat p : warnet.getDaftarPerangkat()) {
            if (String.valueOf(p.getId()).contains(kata)
                    || p.getNamaPerangkat().toLowerCase().contains(kata)
                    || jenisPerangkat(p).toLowerCase().contains(kata)) hasil.add(p);
        }
        dataTampil.setAll(hasil);
    }

    @FXML private void handleKlikTabel(MouseEvent event) {
        if (event.getClickCount() == 2) {
            Perangkat p = tabelPerangkat.getSelectionModel().getSelectedItem();
            if (p != null) DialogHelper.informasi("Detail Perangkat", "ID: " + p.getId()
                    + "\nNama: " + p.getNamaPerangkat() + "\nJenis: " + jenisPerangkat(p)
                    + "\nTarif/Jam: Rp" + p.getHargaPerJam() + "\nStatus: " + p.getStatus()
                    + "\nSpesifikasi: " + detailPerangkat(p));
        }
    }

    @FXML private void handleHapusPerangkat(ActionEvent event) {
        Perangkat p = tabelPerangkat.getSelectionModel().getSelectedItem();
        if (p == null) { DialogHelper.peringatan("Belum Memilih Data", "Pilih satu perangkat pada tabel."); return; }
        if (DialogHelper.konfirmasi("Konfirmasi Hapus", "Hapus perangkat " + p.getNamaPerangkat() + "?")) {
            warnet.hapusPerangkat(p.getId());
            Warnet.catatLog("Perangkat dihapus: " + p.getNamaPerangkat());
            refreshTable();
            DialogHelper.informasi("Berhasil", "Perangkat berhasil dihapus dari daftar.");
        }
    }

    @FXML private void handleFilterJenis(ActionEvent event) {
        Optional<String> pilihan = DialogHelper.pilihOpsi("Filter Jenis", "Penyaringan Perangkat",
                "Pilih jenis yang ditampilkan:", "Semua", Arrays.asList("Semua", "PC", "Konsol", "Laptop"));
        pilihan.ifPresent(jenis -> {
            if ("Semua".equals(jenis)) refreshTable();
            else dataTampil.setAll(warnet.getDaftarPerangkat().stream().filter(p -> jenis.equals(jenisPerangkat(p))).toList());
            lblStatus.setText("Filter aktif: " + jenis);
        });
    }

    @FXML private void handleUbahNama(ActionEvent event) {
        Optional<String> hasil = DialogHelper.inputTeks("Ubah Nama Warnet", "Identitas Warnet",
                "Masukkan nama warnet baru:", warnet.getNamaWarnet());
        hasil.ifPresent(nama -> {
            if (nama.trim().isEmpty()) { DialogHelper.peringatan("Nama Kosong", "Nama warnet tidak boleh kosong."); return; }
            warnet.setNamaWarnet(nama.trim()); lblNamaWarnet.setText(nama.trim());
            Warnet.catatLog("Nama warnet diubah menjadi: " + nama.trim());
            DialogHelper.informasi("Berhasil", "Nama warnet berhasil diperbarui.");
        });
    }

    @FXML private void handleDataPelanggan(ActionEvent event) {
        StringBuilder isi = new StringBuilder();
        if (warnet.getDataPelanggan().isEmpty()) isi.append("Belum ada data pelanggan.");
        else warnet.getDataPelanggan().values().forEach(p -> isi.append(p.getIdPelanggan()).append(" — ").append(p.getNama()).append("\n"));
        tampilkanTeks("Data Pelanggan", isi.toString());
    }

    @FXML private void handleInfoWarnet(ActionEvent event) {
        tampilkanTeks("Informasi Warnet", "Nama: " + warnet.getNamaWarnet()
                + "\nRuangan: " + warnet.getRuangan().getNamaRuangan()
                + "\nKapasitas: " + warnet.getRuangan().getKapasitas()
                + "\nJumlah perangkat: " + warnet.getDaftarPerangkat().size()
                + "\nJumlah pelanggan: " + warnet.getDataPelanggan().size());
    }

    @FXML private void handleRiwayatLog(ActionEvent event) { tampilkanTeks("Riwayat Aktivitas", Warnet.bacaLog()); }

    private void tampilkanTeks(String judul, String isi) {
        TextArea area = new TextArea(isi); area.setEditable(false); area.setWrapText(true);
        Dialog<Void> dialog = new Dialog<>(); dialog.setTitle(judul);
        dialog.getDialogPane().setContent(area); dialog.getDialogPane().setPrefSize(520, 360);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE); dialog.showAndWait();
    }

    @FXML private void handleMenuPerangkat(ActionEvent event) { handleRefresh(event); }

    @FXML private void handleLogout(ActionEvent event) {
        if (DialogHelper.konfirmasi("Konfirmasi Logout", "Simpan data dan keluar dari akun petugas?")) {
            warnet.simpanData(); Warnet.catatLog("Petugas logout dari aplikasi.");
            if (aksiLogout != null) aksiLogout.run();
        }
    }

    private String jenisPerangkat(Perangkat p) {
        if (p instanceof PC) return "PC";
        if (p instanceof Konsol) return "Konsol";
        if (p instanceof Laptop) return "Laptop";
        return "Perangkat";
    }

    private String detailPerangkat(Perangkat p) {
        if (p instanceof PC pc) return pc.getProcessor() + " / " + pc.getKartuGrafis();
        if (p instanceof Konsol k) return k.getJenisKonsol() + " / " + k.getJumlahController() + " controller";
        if (p instanceof Laptop l) return l.getProcessor() + " / " + l.getUkuranLayar();
        return "-";
    }
}

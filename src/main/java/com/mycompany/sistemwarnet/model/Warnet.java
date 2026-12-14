package com.mycompany.sistemwarnet.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Scanner;

public class Warnet implements Serializable {
    private static final long serialVersionUID = 1L;

    private String namaWarnet;
    private ArrayList<Perangkat> daftarPerangkat;
    private HashMap<String, Pelanggan> dataPelanggan;
    private RuanganWarnet ruangan;

    private static final String FILE_DATA = "data_warnet.ser";
    private static final String FILE_LOG = "log_aktivitas_warnet.txt";

    public Warnet(String namaWarnet) {
        this.namaWarnet = namaWarnet;
        this.daftarPerangkat = new ArrayList<>();
        this.dataPelanggan = new HashMap<>();
        this.ruangan = new RuanganWarnet("Ruang Utama", 20);
    }

    public String getNamaWarnet() {
        return namaWarnet;
    }

    public void setNamaWarnet(String namaWarnet) {
        if (namaWarnet != null && !namaWarnet.isEmpty()) {
            this.namaWarnet = namaWarnet;
        }
    }

    public RuanganWarnet getRuangan() {
        return ruangan;
    }

    public void tambahPerangkat(Perangkat perangkat) {
        if (perangkat != null) {
            daftarPerangkat.add(perangkat);
        }
    }

    public void tambahPelanggan(Pelanggan pelanggan) {
        if (pelanggan != null) {
            dataPelanggan.put(pelanggan.getIdPelanggan(), pelanggan);
        }
    }

    public List<Perangkat> getDaftarPerangkat() {
        return Collections.unmodifiableList(daftarPerangkat);
    }

    /** Menghapus perangkat berdasarkan ID. */
    public boolean hapusPerangkat(int id) {
        return daftarPerangkat.removeIf(perangkat -> perangkat.getId() == id);
    }

    public Map<String, Pelanggan> getDataPelanggan() {
        return Collections.unmodifiableMap(dataPelanggan);
    }

    // Serialization: menyimpan seluruh objek Warnet beserta daftar perangkat,
    // pelanggan, dan ruangan ke file biner.
    public void simpanData() {
        try (FileOutputStream file = new FileOutputStream(FILE_DATA);
             ObjectOutputStream output = new ObjectOutputStream(file)) {
            output.writeObject(this);
            System.out.println("[SUKSES] Data berhasil disimpan ke " + FILE_DATA + ".");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    // Deserialization: membaca objek Warnet dari file biner.
    public static Warnet muatData() {
        File file = new File(FILE_DATA);
        if (!file.exists()) {
            System.out.println("[INFO] File " + FILE_DATA + " belum ada. Data awal akan dibuat.");
            return null;
        }

        try (FileInputStream fileMasuk = new FileInputStream(file);
             ObjectInputStream input = new ObjectInputStream(fileMasuk)) {
            Warnet warnet = (Warnet) input.readObject();
            System.out.println("[SUKSES] Data berhasil dimuat dari " + FILE_DATA + ".");
            return warnet;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[ERROR] Gagal memuat data: " + e.getMessage());
            return null;
        }
    }

    // File I/O teks: menambahkan aktivitas ke file log tanpa menghapus isi lama.
    public static void catatLog(String aktivitas) {
        String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        try (FileWriter writer = new FileWriter(FILE_LOG, true)) {
            writer.write("[" + waktu + "] " + aktivitas + System.lineSeparator());
            System.out.println("[LOG] Aktivitas dicatat ke " + FILE_LOG + ".");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menulis log: " + e.getMessage());
        }
    }

    // Membaca log menggunakan File dan Scanner.
    
    public static String bacaLog() {
        File file = new File(FILE_LOG);
        StringBuilder hasil = new StringBuilder();

        hasil.append("========== RIWAYAT AKTIVITAS ==========\n");

        if (!file.exists()) {
            return "File log belum tersedia.";
        }

        try (Scanner reader = new Scanner(file)) {
            if (!reader.hasNextLine()) {
                hasil.append("File log masih kosong.");
            }

            while (reader.hasNextLine()) {
                hasil.append(reader.nextLine()).append("\n");
            }
        } catch (IOException e) {
            return "[ERROR] Gagal membaca log: " + e.getMessage();
        }

        return hasil.toString();
    }


    public Perangkat cariPerangkat(int id) throws PerangkatTidakDitemukanException {
        for (Perangkat perangkat : daftarPerangkat) {
            if (perangkat.getId() == id) {
                return perangkat;
            }
        }
        throw new PerangkatTidakDitemukanException("Perangkat dengan ID tersebut tidak ditemukan.");
    }

    public Pelanggan cariPelanggan(String id) throws PerangkatTidakDitemukanException {
        if (dataPelanggan.containsKey(id)) {
            return dataPelanggan.get(id);
        }
        throw new PerangkatTidakDitemukanException("Pelanggan dengan ID tersebut tidak ditemukan.");
    }

    public void tampilkanPerangkat() {
        if (daftarPerangkat.isEmpty()) {
            System.out.println("Belum ada data perangkat.");
            return;
        }

        System.out.println("\n========== DAFTAR PERANGKAT ==========");
        for (int i = 0; i < daftarPerangkat.size(); i++) {
            System.out.println("\nData ke-" + (i + 1));
            System.out.println("--------------------------------------");
            daftarPerangkat.get(i).tampilkanInfo();
        }
    }

    public void tampilkanPelanggan() {
        if (dataPelanggan.isEmpty()) {
            System.out.println("Belum ada data pelanggan.");
            return;
        }

        System.out.println("\n========== DAFTAR PELANGGAN ==========");
        for (Pelanggan pelanggan : dataPelanggan.values()) {
            pelanggan.tampilkanInfo();
            System.out.println("----------------------");
        }
    }

    public void tampilkanInfoWarnet() {
        System.out.println("\n========== INFORMASI WARNET ==========");
        System.out.println("Nama Warnet       : " + namaWarnet);
        ruangan.tampilkanInfo();
        System.out.println("Jumlah Perangkat  : " + daftarPerangkat.size());
        System.out.println("Jumlah Pelanggan  : " + dataPelanggan.size());
    }
}

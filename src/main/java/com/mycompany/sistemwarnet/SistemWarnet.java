package com.mycompany.sistemwarnet;

import java.util.Scanner;

public class SistemWarnet {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Warnet warnet = Warnet.muatData();
        TransaksiWarnet transaksi = new TransaksiWarnet();

        // Data awal hanya dibuat jika file penyimpanan belum tersedia.
        if (warnet == null) {
            warnet = buatDataAwal();
            warnet.simpanData();
            Warnet.catatLog("Program pertama kali dijalankan. Data awal warnet dibuat.");
        }

        boolean berjalan = true;
        System.out.println("==========================================");
        System.out.println("       SISTEM PENGELOLAAN WARNET");
        System.out.println("==========================================");

        while (berjalan) {
            tampilkanMenu();
            int pilihan = bacaInt(scanner, "Pilih menu: ");

            try {
                switch (pilihan) {
                    case 1:
                        tambahPerangkat(scanner, warnet);
                        break;
                    case 2:
                        warnet.tampilkanPerangkat();
                        break;
                    case 3:
                        int idCari = bacaInt(scanner, "Masukkan ID perangkat: ");
                        Perangkat perangkat = warnet.cariPerangkat(idCari);
                        System.out.println("\nPerangkat ditemukan:");
                        perangkat.tampilkanInfo();
                        break;
                    case 4:
                        kelolaPelanggan(scanner, warnet);
                        break;
                    case 5:
                        warnet.tampilkanInfoWarnet();
                        break;
                    case 6:
                        simulasiPenggunaan(scanner, warnet);
                        break;
                    case 7:
                        jalankanTransaksi(scanner, warnet, transaksi);
                        break;
                    case 8:
                        warnet.simpanData();
                        break;
                    case 9:
                        Warnet dataMuat = Warnet.muatData();
                        if (dataMuat != null) {
                            warnet = dataMuat;
                        } else {
                            System.out.println("Data tidak dimuat. Data yang sedang digunakan tetap dipertahankan.");
                        }
                        break;
                    case 10:
                        Warnet.bacaLog();
                        break;
                    case 11:
                        warnet.simpanData();
                        Warnet.catatLog("Program ditutup. Data warnet disimpan.");
                        berjalan = false;
                        System.out.println("Terima kasih telah menggunakan Sistem Warnet.");
                        break;
                    default:
                        System.out.println("Pilihan menu tidak tersedia.");
                }
            } catch (PerangkatTidakDitemukanException e) {
                System.out.println("Error: " + e.getMessage());
            }

            if (berjalan) {
                System.out.println("\nProgram selesai memproses pilihan.");
            }
        }

        scanner.close();
    }

    private static Warnet buatDataAwal() {
        Warnet warnet = new Warnet("Sistem Warnet Gaming");

        warnet.tambahPerangkat(new PC(1, "PC-01", 5000,
                "Tersedia", "Intel Core i5", "RTX 3060"));
        warnet.tambahPerangkat(new PC(2, "PC-02", 5000,
                "Digunakan", "Ryzen 5", "GTX 1660"));
        warnet.tambahPerangkat(new Konsol(3, "PS-01", 10000,
                "Tersedia", "PlayStation 5", 2));
        warnet.tambahPerangkat(new Konsol(4, "PS-02", 8000,
                "Tersedia", "PlayStation 4", 2));
        warnet.tambahPerangkat(new Laptop(5, "LAP-01", 7000,
                "Tersedia", "Ryzen 5", "15.6 Inch"));

        warnet.tambahPelanggan(new Pelanggan("PLG001", "Andi"));
        warnet.tambahPelanggan(new Pelanggan("PLG002", "Budi"));
        warnet.tambahPelanggan(new Pelanggan("PLG003", "Citra"));

        return warnet;
    }

    private static void tampilkanMenu() {
        System.out.println("\n------------ MENU UTAMA ------------");
        System.out.println("1. Tambah Data Perangkat");
        System.out.println("2. Tampilkan Seluruh Perangkat");
        System.out.println("3. Cari Perangkat");
        System.out.println("4. Kelola Data Pelanggan");
        System.out.println("5. Informasi Warnet dan Ruangan");
        System.out.println("6. Simulasi Penggunaan");
        System.out.println("7. Jalankan Transaksi Warnet");
        System.out.println("8. Simpan Data (Serialization)");
        System.out.println("9. Muat Data (Deserialization)");
        System.out.println("10. Tampilkan Log Aktivitas");
        System.out.println("11. Simpan & Keluar");
        System.out.println("------------------------------------");
    }

    public static void tambahPerangkat(Scanner scanner, Warnet warnet) {
        System.out.println("\n=== TAMBAH DATA PERANGKAT ===");
        System.out.println("1. PC");
        System.out.println("2. Konsol");
        System.out.println("3. Laptop");
        int tipe = bacaInt(scanner, "Pilih tipe: ");

        int id = bacaInt(scanner, "ID perangkat: ");
        for (Perangkat perangkat : warnet.getDaftarPerangkat()) {
            if (perangkat.getId() == id) {
                System.out.println("ID perangkat sudah digunakan. Data tidak ditambahkan.");
                return;
            }
        }

        System.out.print("Nama perangkat: ");
        String nama = scanner.nextLine();
        double harga = bacaDouble(scanner, "Harga per jam: ");
        System.out.print("Status (Tersedia/Digunakan): ");
        String status = scanner.nextLine();

        if (!status.equalsIgnoreCase("Tersedia")
                && !status.equalsIgnoreCase("Digunakan")) {
            System.out.println("Status tidak valid. Gunakan Tersedia atau Digunakan.");
            return;
        }

        if (tipe == 1) {
            System.out.print("Processor: ");
            String processor = scanner.nextLine();
            System.out.print("Kartu grafis: ");
            String gpu = scanner.nextLine();
            warnet.tambahPerangkat(new PC(id, nama, harga, status, processor, gpu));
            System.out.println("Data PC berhasil ditambahkan.");
        } else if (tipe == 2) {
            System.out.print("Jenis konsol: ");
            String jenis = scanner.nextLine();
            int controller = bacaInt(scanner, "Jumlah controller: ");
            warnet.tambahPerangkat(new Konsol(id, nama, harga, status, jenis, controller));
            System.out.println("Data Konsol berhasil ditambahkan.");
        } else if (tipe == 3) {
            System.out.print("Processor: ");
            String processor = scanner.nextLine();
            System.out.print("Ukuran layar: ");
            String layar = scanner.nextLine();
            warnet.tambahPerangkat(new Laptop(id, nama, harga, status, processor, layar));
            System.out.println("Data Laptop berhasil ditambahkan.");
        } else {
            System.out.println("Tipe perangkat tidak valid.");
            return;
        }

        Warnet.catatLog("DATA PERANGKAT DITAMBAHKAN | ID: " + id
                + " | Nama: " + nama + " | Tipe: " + tipe);
    }

    public static void kelolaPelanggan(Scanner scanner, Warnet warnet)
            throws PerangkatTidakDitemukanException {
        System.out.println("\n===== KELOLA DATA PELANGGAN =====");
        System.out.println("1. Tambah Pelanggan");
        System.out.println("2. Cari Pelanggan");
        System.out.println("3. Tampilkan Semua Pelanggan");
        int pilihan = bacaInt(scanner, "Pilih menu: ");

        switch (pilihan) {
            case 1:
                System.out.print("Masukkan ID pelanggan: ");
                String id = scanner.nextLine();
                System.out.print("Masukkan nama pelanggan: ");
                String nama = scanner.nextLine();

                if (id.isEmpty() || nama.isEmpty()) {
                    System.out.println("Data pelanggan tidak boleh kosong.");
                } else if (warnet.getDataPelanggan().containsKey(id)) {
                    System.out.println("ID pelanggan sudah terdaftar.");
                } else {
                    warnet.tambahPelanggan(new Pelanggan(id, nama));
                    System.out.println("Data pelanggan berhasil ditambahkan.");
                    Warnet.catatLog("PELANGGAN DITAMBAHKAN | ID: " + id + " | Nama: " + nama);
                }
                break;
            case 2:
                System.out.print("Masukkan ID pelanggan: ");
                String idCari = scanner.nextLine();
                Pelanggan pelanggan = warnet.cariPelanggan(idCari);
                System.out.println("\nPelanggan ditemukan:");
                pelanggan.tampilkanInfo();
                break;
            case 3:
                warnet.tampilkanPelanggan();
                break;
            default:
                System.out.println("Pilihan tidak tersedia.");
        }
    }

    public static void simulasiPenggunaan(Scanner scanner, Warnet warnet)
            throws PerangkatTidakDitemukanException {
        int id = bacaInt(scanner, "Masukkan ID perangkat yang akan digunakan: ");
        Perangkat perangkat = warnet.cariPerangkat(id);

        System.out.println("\n========== SIMULASI PENGGUNAAN ==========");
        System.out.println("Perangkat yang dipilih: " + perangkat.getNamaPerangkat());
        perangkat.mulaiLayanan();
        Warnet.catatLog("SIMULASI PENGGUNAAN | Perangkat: " + perangkat.getNamaPerangkat());
    }

    public static void jalankanTransaksi(Scanner scanner, Warnet warnet,
            TransaksiWarnet transaksi) throws PerangkatTidakDitemukanException {
        System.out.print("Masukkan ID pelanggan: ");
        String idPelanggan = scanner.nextLine();
        int idPerangkat = bacaInt(scanner, "Masukkan ID perangkat: ");

        Pelanggan pelanggan = warnet.cariPelanggan(idPelanggan);
        Perangkat perangkat = warnet.cariPerangkat(idPerangkat);
        transaksi.prosesTransaksi(pelanggan, perangkat);
    }

    private static int bacaInt(Scanner scanner, String pesan) {
        while (true) {
            System.out.print(pesan);
            String input = scanner.nextLine();
            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa bilangan bulat. Coba lagi.");
            }
        }
    }

    private static double bacaDouble(Scanner scanner, String pesan) {
        while (true) {
            System.out.print(pesan);
            String input = scanner.nextLine().replace(',', '.').trim();
            try {
                double nilai = Double.parseDouble(input);
                if (nilai > 0) {
                    return nilai;
                }
                System.out.println("Nilai harus lebih besar dari 0.");
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka. Coba lagi.");
            }
        }
    }
}

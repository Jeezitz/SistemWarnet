package com.mycompany.sistemwarnet.model;

public class Konsol extends Perangkat implements DapatDisewa {
    private String jenisKonsol;
    private int jumlahController;

    public Konsol(int id, String namaPerangkat, double hargaPerJam,
                  String status, String jenisKonsol, int jumlahController) {
        super(id, namaPerangkat, hargaPerJam, status);
        this.jenisKonsol = jenisKonsol;
        this.jumlahController = jumlahController;
    }

    public String getJenisKonsol() {
        return jenisKonsol;
    }

    public void setJenisKonsol(String jenisKonsol) {
        if (!jenisKonsol.isEmpty()) {
            this.jenisKonsol = jenisKonsol;
        }
    }

    public int getJumlahController() {
        return jumlahController;
    }

    public void setJumlahController(int jumlahController) {
        if (jumlahController > 0) {
            this.jumlahController = jumlahController;
        }
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.println("Jenis      : " + jenisKonsol);
        System.out.println("Controller : " + jumlahController);
        System.out.println("Tipe       : Konsol");
    }

    @Override
    public void mulaiLayanan() {
        System.out.println("Konsol siap digunakan untuk bermain.");
    }

    @Override
    public void prosesPenyewaan() {
        System.out.println("Proses penyewaan konsol berhasil.");
    }
}
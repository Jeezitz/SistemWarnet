package com.mycompany.sistemwarnet.test;

import com.mycompany.sistemwarnet.model.*;
import java.util.List;

/** Manual unit/integration test harness. Run with -ea. */
public class ModelTest {
    public static void main(String[] args) throws Exception {
        Warnet model = new Warnet("Test Warnet");
        PC pc = new PC(11, "PC-Test", 5000, "Tersedia", "Core i5", "RTX");
        model.tambahPerangkat(pc);
        assert model.getDaftarPerangkat().size() == 1 : "Data perangkat tidak masuk";
        assert model.cariPerangkat(11).getNamaPerangkat().equals("PC-Test") : "Pencarian perangkat gagal";
        boolean unmodifiable = false;
        try { model.getDaftarPerangkat().clear(); } catch (UnsupportedOperationException e) { unmodifiable = true; }
        assert unmodifiable : "List harus tidak dapat dimodifikasi dari luar Model";
        model.tambahPelanggan(new Pelanggan("T001", "Test User"));
        assert model.getDataPelanggan().containsKey("T001") : "Data pelanggan gagal";
        assert model.hapusPerangkat(11) : "Penghapusan perangkat gagal";
        assert model.getDaftarPerangkat().isEmpty() : "Perangkat seharusnya terhapus";
        System.out.println("[PASS] ModelTest: entity, koleksi unmodifiable, pelanggan, cari, hapus.");
    }
}

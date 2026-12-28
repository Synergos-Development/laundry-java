package com.laundry.service;

import com.laundry.dao.TransaksiDAO;
import com.laundry.dao.TransaksiDAOImpl;
import com.laundry.model.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransaksiService {
    private static final BigDecimal BATAS_NOMINAL = new BigDecimal("9999999999.99");
    private final TransaksiDAO transaksiDAO = new TransaksiDAOImpl();

    public ItemTransaksi buatItem(Layanan layanan, String input) {
        String nilai = input == null ? "" : input.strip().replace(',', '.');
        if (!nilai.matches("[0-9]{1,8}([.][0-9]{1,2})?")) {
            throw new IllegalArgumentException("Masukkan kuantitas dengan maksimal dua desimal, misalnya 1,25.");
        }
        ItemTransaksi item = new ItemTransaksi(layanan, new BigDecimal(nilai));
        if (item.getSubtotal().compareTo(BATAS_NOMINAL) > 0) {
            throw new IllegalArgumentException("Subtotal terlalu besar. Kurangi kuantitas.");
        }
        return item;
    }

    public BigDecimal hitungTotal(List<ItemTransaksi> keranjang) {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemTransaksi item : keranjang) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public Transaksi simpanTransaksi(User user, Pelanggan pelanggan, List<ItemTransaksi> keranjang)
            throws IOException, SQLException {
        if (user == null || user.getId() == null || user.getId() <= 0) {
            throw new IllegalArgumentException("Silakan login terlebih dahulu.");
        }
        if (pelanggan == null || pelanggan.getId() == null || pelanggan.getId() <= 0) {
            throw new IllegalArgumentException("Pilih pelanggan terlebih dahulu.");
        }
        if (keranjang == null || keranjang.isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu layanan.");
        }
        BigDecimal total = hitungTotal(keranjang);
        if (total.compareTo(BATAS_NOMINAL) > 0) {
            throw new IllegalArgumentException("Total melebihi batas transaksi. Kurangi isi keranjang.");
        }

        // Semua layanan mulai dikerjakan bersamaan, jadi gunakan estimasi terlama.
        int estimasiHari = 0;
        List<DetailTransaksi> daftar = new ArrayList<>();
        for (ItemTransaksi item : keranjang) {
            Layanan layanan = item.getLayanan();
            estimasiHari = Math.max(estimasiHari, layanan.getEstimasiHari());
            DetailTransaksi detail = new DetailTransaksi();
            detail.setLayananId(layanan.getId());
            detail.setKuantitas(item.getKuantitas());
            detail.setHargaSatuan(item.getHargaSatuan());
            detail.setSubtotal(item.getSubtotal());
            daftar.add(detail);
        }

        LocalDateTime masuk = LocalDateTime.now().withNano(0);
        Transaksi transaksi = new Transaksi(null, null, pelanggan.getId(), user.getId(),
                masuk, masuk.plusDays(estimasiHari), "DITERIMA", total);
        transaksiDAO.simpan(transaksi, daftar);
        return transaksi;
    }
}

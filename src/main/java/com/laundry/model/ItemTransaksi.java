package com.laundry.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Data sementara di keranjang. Harga mengikuti saat layanan ditambahkan.
public class ItemTransaksi {
    private final Layanan layanan;
    private final BigDecimal kuantitas;
    private final BigDecimal hargaSatuan;
    private final BigDecimal subtotal;

    public ItemTransaksi(Layanan layanan, BigDecimal kuantitas) {
        if (layanan == null || layanan.getId() == null || layanan.getId() <= 0) {
            throw new IllegalArgumentException("Pilih layanan terlebih dahulu.");
        }
        if (layanan.getHarga() == null || layanan.getHarga().signum() < 0 || layanan.getEstimasiHari() < 0) {
            throw new IllegalArgumentException("Periksa harga dan estimasi layanan.");
        }
        if (kuantitas == null || kuantitas.signum() <= 0 || kuantitas.scale() > 2
                || kuantitas.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new IllegalArgumentException("Kuantitas harus lebih dari 0 dan maksimal 99999999,99.");
        }
        this.layanan = layanan;
        this.kuantitas = kuantitas;
        this.hargaSatuan = layanan.getHarga().setScale(2, RoundingMode.HALF_UP);
        this.subtotal = kuantitas.multiply(hargaSatuan).setScale(2, RoundingMode.HALF_UP);
    }

    public Layanan getLayanan() {
        return layanan;
    }

    public BigDecimal getKuantitas() {
        return kuantitas;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}

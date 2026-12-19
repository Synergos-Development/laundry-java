package com.laundry.model;

import java.math.BigDecimal;

public class Layanan {
    private Integer id;
    private String namaLayanan;
    private BigDecimal harga;
    private String satuan;
    private int estimasiHari;

    public Layanan() {
    }

    public Layanan(Integer id, String namaLayanan, BigDecimal harga, String satuan,
            int estimasiHari) {
        this.id = id;
        this.namaLayanan = namaLayanan;
        this.harga = harga;
        this.satuan = satuan;
        this.estimasiHari = estimasiHari;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNamaLayanan() {
        return namaLayanan;
    }

    public void setNamaLayanan(String namaLayanan) {
        this.namaLayanan = namaLayanan;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {
        this.harga = harga;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public int getEstimasiHari() {
        return estimasiHari;
    }

    public void setEstimasiHari(int estimasiHari) {
        this.estimasiHari = estimasiHari;
    }
}

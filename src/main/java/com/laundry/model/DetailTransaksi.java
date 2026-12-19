package com.laundry.model;

import java.math.BigDecimal;

public class DetailTransaksi {
    private Integer id;
    private int transaksiId;
    private int layananId;
    private BigDecimal kuantitas;
    private BigDecimal hargaSatuan;
    private BigDecimal subtotal;

    public DetailTransaksi() {
    }

    public DetailTransaksi(Integer id, int transaksiId, int layananId, BigDecimal kuantitas,
            BigDecimal hargaSatuan, BigDecimal subtotal) {
        this.id = id;
        this.transaksiId = transaksiId;
        this.layananId = layananId;
        this.kuantitas = kuantitas;
        this.hargaSatuan = hargaSatuan;
        this.subtotal = subtotal;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getTransaksiId() {
        return transaksiId;
    }

    public void setTransaksiId(int transaksiId) {
        this.transaksiId = transaksiId;
    }

    public int getLayananId() {
        return layananId;
    }

    public void setLayananId(int layananId) {
        this.layananId = layananId;
    }

    public BigDecimal getKuantitas() {
        return kuantitas;
    }

    public void setKuantitas(BigDecimal kuantitas) {
        this.kuantitas = kuantitas;
    }

    public BigDecimal getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(BigDecimal hargaSatuan) {
        this.hargaSatuan = hargaSatuan;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}

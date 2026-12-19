package com.laundry.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaksi {
    private Integer id;
    private String kodeTransaksi;
    private int pelangganId;
    private int userId;
    private LocalDateTime tanggalMasuk;
    private LocalDateTime estimasiSelesai;
    private String status;
    private BigDecimal totalHarga;

    public Transaksi() {
    }

    public Transaksi(Integer id, String kodeTransaksi, int pelangganId, int userId,
            LocalDateTime tanggalMasuk, LocalDateTime estimasiSelesai, String status,
            BigDecimal totalHarga) {
        this.id = id;
        this.kodeTransaksi = kodeTransaksi;
        this.pelangganId = pelangganId;
        this.userId = userId;
        this.tanggalMasuk = tanggalMasuk;
        this.estimasiSelesai = estimasiSelesai;
        this.status = status;
        this.totalHarga = totalHarga;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public void setKodeTransaksi(String kodeTransaksi) {
        this.kodeTransaksi = kodeTransaksi;
    }

    public int getPelangganId() {
        return pelangganId;
    }

    public void setPelangganId(int pelangganId) {
        this.pelangganId = pelangganId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public LocalDateTime getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDateTime tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public LocalDateTime getEstimasiSelesai() {
        return estimasiSelesai;
    }

    public void setEstimasiSelesai(LocalDateTime estimasiSelesai) {
        this.estimasiSelesai = estimasiSelesai;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(BigDecimal totalHarga) {
        this.totalHarga = totalHarga;
    }
}

package com.laundry.model;

import java.time.LocalDateTime;

public class RiwayatStatus {
    private Integer id;
    private int transaksiId;
    private int userId;
    private String status;
    private LocalDateTime waktuStatus;
    private String keterangan;

    public RiwayatStatus() {
    }

    public RiwayatStatus(Integer id, int transaksiId, int userId, String status,
            LocalDateTime waktuStatus, String keterangan) {
        this.id = id;
        this.transaksiId = transaksiId;
        this.userId = userId;
        this.status = status;
        this.waktuStatus = waktuStatus;
        this.keterangan = keterangan;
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

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getWaktuStatus() {
        return waktuStatus;
    }

    public void setWaktuStatus(LocalDateTime waktuStatus) {
        this.waktuStatus = waktuStatus;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}

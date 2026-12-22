package com.laundry.model;

public class Pelanggan extends Orang {
    private String noHp;
    private String alamat;

    public Pelanggan() {
    }

    public Pelanggan(Integer id, String nama, String noHp, String alamat) {
        super(id, nama);
        this.noHp = noHp;
        this.alamat = alamat;
    }

    @Override
    public String getIdentitas() {
        return noHp;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}

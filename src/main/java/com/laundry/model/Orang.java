package com.laundry.model;

public abstract class Orang {
    private Integer id;
    private String nama;

    protected Orang() {}

    protected Orang(Integer id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public abstract String getIdentitas();
}

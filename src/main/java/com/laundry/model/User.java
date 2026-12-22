package com.laundry.model;

public class User extends Orang {
    private String username;
    private String password;
    private String role;

    public User() {
    }

    public User(Integer id, String nama, String username, String password, String role) {
        super(id, nama);
        this.username = username;
        this.password = password;
        this.role = role;
    }

    @Override
    public String getIdentitas() {
        return username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}

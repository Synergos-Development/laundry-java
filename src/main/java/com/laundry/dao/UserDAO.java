package com.laundry.dao;

import com.laundry.model.User;
import java.io.IOException;
import java.sql.SQLException;

public interface UserDAO {
    java.util.List<User> daftarPegawai() throws IOException, SQLException;
    boolean tambahPegawai(String nama, String username, String hash) throws IOException, SQLException;
    boolean ubahPegawai(int id, String nama, String username) throws IOException, SQLException;
    boolean hapusPegawai(int id) throws IOException, SQLException;
    User findByUsername(String username) throws IOException, SQLException;
}

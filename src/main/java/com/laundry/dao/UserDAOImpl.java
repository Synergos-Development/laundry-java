package com.laundry.dao;

import com.laundry.util.KoneksiDB;
import com.laundry.model.User;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAOImpl implements UserDAO {
    @Override
    public java.util.List<User> daftarPegawai() throws IOException, SQLException {
        var daftar = new java.util.ArrayList<User>();
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT id, nama, username FROM users WHERE role = 'PEGAWAI' ORDER BY nama, id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new User(rs.getInt("id"), rs.getString("nama"), rs.getString("username"), null, "PEGAWAI"));
            }
        }
        return daftar;
    }

    @Override
    public boolean tambahPegawai(String nama, String username, String hash) throws IOException, SQLException {
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement("INSERT INTO users (nama, username, password, role) VALUES (?, ?, ?, 'PEGAWAI')")) {
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3, hash);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean ubahPegawai(int id, String nama, String username) throws IOException, SQLException {
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET nama = ?, username = ? WHERE id = ? AND role = 'PEGAWAI'")) {
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setInt(3, id);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean hapusPegawai(int id) throws IOException, SQLException {
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id = ? AND role = 'PEGAWAI'")) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public User findByUsername(String username) throws IOException, SQLException {
        String sql = "SELECT id, nama, username, password, role FROM users WHERE username = ?";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                return new User(
                        result.getInt("id"),
                        result.getString("nama"),
                        result.getString("username"),
                        result.getString("password"),
                        result.getString("role")
                );
            }
        }
    }
}

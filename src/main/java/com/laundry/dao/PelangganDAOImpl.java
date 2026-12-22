package com.laundry.dao;

import com.laundry.util.KoneksiDB;
import com.laundry.model.Pelanggan;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PelangganDAOImpl implements PelangganDAO {
    private static final String SELECT_SQL =
            "SELECT id, nama, no_hp, alamat FROM pelanggan";

    @Override
    public List<Pelanggan> findAll() throws IOException, SQLException {
        List<Pelanggan> daftar = new ArrayList<>();
        String sql = SELECT_SQL + " ORDER BY id";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                daftar.add(bacaPelanggan(result));
            }
        }
        return daftar;
    }

    @Override
    public Pelanggan findById(int id) throws IOException, SQLException {
        String sql = SELECT_SQL + " WHERE id = ?";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? bacaPelanggan(result) : null;
            }
        }
    }

    @Override
    public boolean insert(Pelanggan pelanggan) throws IOException, SQLException {
        validasi(pelanggan);
        String sql = "INSERT INTO pelanggan (nama, no_hp, alamat) "
                + "VALUES (?, ?, ?)";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, new String[]{"id"})) {
            isiParameter(statement, pelanggan);
            if (statement.executeUpdate() == 0) {
                return false;
            }

            // Simpan ID yang dibuat PostgreSQL ke objek yang sama.
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    pelanggan.setId(keys.getInt(1));
                }
            }
            return true;
        }
    }

    @Override
    public boolean update(Pelanggan pelanggan) throws IOException, SQLException {
        validasi(pelanggan);
        if (pelanggan.getId() == null || pelanggan.getId() <= 0) {
            throw new IllegalArgumentException("ID pelanggan tidak valid.");
        }

        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, alamat = ? "
                + "WHERE id = ?";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            isiParameter(statement, pelanggan);
            statement.setInt(4, pelanggan.getId());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean delete(int id) throws IOException, SQLException {
        // Hapus hanya jika pelanggan belum digunakan dalam transaksi.
        String sql = "DELETE FROM pelanggan WHERE id = ? "
                + "AND NOT EXISTS (SELECT 1 FROM transaksi WHERE pelanggan_id = pelanggan.id)";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private Pelanggan bacaPelanggan(ResultSet result) throws SQLException {
        return new Pelanggan(
                result.getInt("id"),
                result.getString("nama"),
                result.getString("no_hp"),
                result.getString("alamat")
        );
    }

    private void isiParameter(PreparedStatement statement, Pelanggan pelanggan) throws SQLException {
        statement.setString(1, pelanggan.getNama());
        statement.setString(2, pelanggan.getNoHp());
        statement.setString(3, pelanggan.getAlamat());
    }

    private void validasi(Pelanggan pelanggan) {
        if (pelanggan == null || pelanggan.getNama() == null || pelanggan.getNama().isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        if (pelanggan.getNoHp() == null || pelanggan.getNoHp().isBlank()) {
            throw new IllegalArgumentException("Nomor HP wajib diisi.");
        }
    }
}

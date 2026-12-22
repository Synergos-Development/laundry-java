package com.laundry.dao;

import com.laundry.util.KoneksiDB;
import com.laundry.model.Layanan;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LayananDAOImpl implements LayananDAO {
    private static final String SELECT_SQL =
            "SELECT id, nama_layanan, harga, satuan, estimasi_hari FROM layanan";

    @Override
    public List<Layanan> findAll() throws IOException, SQLException {
        List<Layanan> daftar = new ArrayList<>();
        String sql = SELECT_SQL + " ORDER BY id";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                daftar.add(bacaLayanan(result));
            }
        }
        return daftar;
    }

    @Override
    public Layanan findById(int id) throws IOException, SQLException {
        String sql = SELECT_SQL + " WHERE id = ?";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? bacaLayanan(result) : null;
            }
        }
    }

    @Override
    public boolean insert(Layanan layanan) throws IOException, SQLException {
        validasi(layanan);
        String sql = "INSERT INTO layanan (nama_layanan, harga, satuan, estimasi_hari) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, new String[]{"id"})) {
            isiParameter(statement, layanan);
            if (statement.executeUpdate() == 0) {
                return false;
            }

            // Simpan ID yang dibuat PostgreSQL ke objek yang sama.
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    layanan.setId(keys.getInt(1));
                }
            }
            return true;
        }
    }

    @Override
    public boolean update(Layanan layanan) throws IOException, SQLException {
        validasi(layanan);
        if (layanan.getId() == null || layanan.getId() <= 0) {
            throw new IllegalArgumentException("ID layanan tidak valid.");
        }

        String sql = "UPDATE layanan SET nama_layanan = ?, harga = ?, satuan = ?, estimasi_hari = ? "
                + "WHERE id = ?";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            isiParameter(statement, layanan);
            statement.setInt(5, layanan.getId());
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public boolean delete(int id) throws IOException, SQLException {
        // Hapus hanya jika layanan belum digunakan dalam transaksi.
        String sql = "DELETE FROM layanan WHERE id = ? "
                + "AND NOT EXISTS (SELECT 1 FROM detail_transaksi WHERE layanan_id = layanan.id)";

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private Layanan bacaLayanan(ResultSet result) throws SQLException {
        return new Layanan(
                result.getInt("id"),
                result.getString("nama_layanan"),
                result.getBigDecimal("harga"),
                result.getString("satuan"),
                result.getInt("estimasi_hari")
        );
    }

    private void isiParameter(PreparedStatement statement, Layanan layanan) throws SQLException {
        statement.setString(1, layanan.getNamaLayanan());
        statement.setBigDecimal(2, layanan.getHarga());
        statement.setString(3, layanan.getSatuan());
        statement.setInt(4, layanan.getEstimasiHari());
    }

    private void validasi(Layanan layanan) {
        if (layanan == null || layanan.getNamaLayanan() == null || layanan.getNamaLayanan().isBlank()) {
            throw new IllegalArgumentException("Nama layanan wajib diisi.");
        }
        if (layanan.getHarga() == null || layanan.getHarga().signum() < 0) {
            throw new IllegalArgumentException("Harga wajib diisi dan tidak boleh negatif.");
        }
        if (layanan.getSatuan() == null || layanan.getSatuan().isBlank()) {
            throw new IllegalArgumentException("Satuan wajib diisi.");
        }
        if (layanan.getEstimasiHari() < 0) {
            throw new IllegalArgumentException("Estimasi hari tidak boleh negatif.");
        }
    }
}

package com.laundry.dao;

import com.laundry.config.DatabaseConnection;
import com.laundry.model.RiwayatStatus;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RiwayatStatusDAO {
    // Gunakan koneksi yang sama dengan penyimpanan atau perubahan transaksi.
    public void tambahRiwayat(Connection connection, RiwayatStatus riwayat) throws SQLException {
        String sql = "INSERT INTO riwayat_status (transaksi_id, user_id, status, waktu_status, keterangan) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, riwayat.getTransaksiId());
            statement.setInt(2, riwayat.getUserId());
            statement.setString(3, riwayat.getStatus());
            statement.setObject(4, riwayat.getWaktuStatus());
            statement.setString(5, riwayat.getKeterangan());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Riwayat gagal disimpan.");
            }
        }
    }

    public record Entri(LocalDateTime waktu, String status, String petugas, String keterangan) {}

    public List<Entri> getRiwayatByTransaksi(int transaksiId) throws IOException, SQLException {
        String sql = """
                SELECT r.waktu_status, r.status, u.nama, r.keterangan
                FROM riwayat_status r JOIN users u ON u.id = r.user_id
                WHERE r.transaksi_id = ? ORDER BY r.waktu_status, r.id
                """;
        List<Entri> daftar = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, transaksiId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    daftar.add(new Entri(result.getObject("waktu_status", LocalDateTime.class),
                            result.getString("status"), result.getString("nama"), result.getString("keterangan")));
                }
            }
        }
        return daftar;
    }
}

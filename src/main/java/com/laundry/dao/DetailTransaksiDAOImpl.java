package com.laundry.dao;

import com.laundry.util.KoneksiDB;
import com.laundry.model.DetailTransaksi;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DetailTransaksiDAOImpl implements DetailTransaksiDAO {
    // Pakai koneksi transaksi induk agar semua detail ikut di-rollback bila gagal.
    @Override
    public void simpanDetailBatch(Connection connection, int transaksiId, List<DetailTransaksi> daftar)
            throws SQLException {
        String sql = "INSERT INTO detail_transaksi "
                + "(transaksi_id, layanan_id, kuantitas, harga_satuan, subtotal) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (DetailTransaksi detail : daftar) {
                statement.setInt(1, transaksiId);
                statement.setInt(2, detail.getLayananId());
                statement.setBigDecimal(3, detail.getKuantitas());
                statement.setBigDecimal(4, detail.getHargaSatuan());
                statement.setBigDecimal(5, detail.getSubtotal());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    @Override
    public List<DetailTransaksi> findByTransaksiId(int transaksiId) throws IOException, SQLException {
        String sql = "SELECT id, transaksi_id, layanan_id, kuantitas, harga_satuan, subtotal "
                + "FROM detail_transaksi WHERE transaksi_id = ? ORDER BY id";
        List<DetailTransaksi> daftar = new ArrayList<>();

        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, transaksiId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    // Harga satuan lama bisa null. Subtotal tetap mengikuti catatan asli.
                    daftar.add(new DetailTransaksi(
                            result.getInt("id"), result.getInt("transaksi_id"),
                            result.getInt("layanan_id"), result.getBigDecimal("kuantitas"),
                            result.getBigDecimal("harga_satuan"), result.getBigDecimal("subtotal")
                    ));
                }
            }
        }
        return daftar;
    }
}

package com.laundry.dao;

import com.laundry.config.DatabaseConnection;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DashboardDAO {
    public record Ringkasan(long pelanggan, long transaksi, long siapDiambil, long diambil,
                            BigDecimal nilaiTransaksi) {}

    public Ringkasan muat() throws IOException, SQLException {
        String sql = """
                SELECT (SELECT COUNT(*) FROM pelanggan) AS pelanggan,
                       COUNT(*) AS transaksi,
                       COUNT(*) FILTER (WHERE status = 'SIAP_DIAMBIL') AS siap,
                       COUNT(*) FILTER (WHERE status = 'DIAMBIL') AS diambil,
                       COALESCE(SUM(total_harga), 0) AS nilai
                FROM transaksi
                """;
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            result.next();
            return new Ringkasan(result.getLong("pelanggan"), result.getLong("transaksi"),
                    result.getLong("siap"), result.getLong("diambil"), result.getBigDecimal("nilai"));
        }
    }
}

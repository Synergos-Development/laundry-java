package com.laundry.dao;

import com.laundry.config.DatabaseConnection;
import com.laundry.model.DetailTransaksi;
import com.laundry.model.RiwayatStatus;
import com.laundry.model.Transaksi;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransaksiDAO {
    private final DetailTransaksiDAO detailDAO = new DetailTransaksiDAO();
    private final RiwayatStatusDAO riwayatDAO = new RiwayatStatusDAO();

    public void simpan(Transaksi transaksi, List<DetailTransaksi> daftar) throws IOException, SQLException {
        if (daftar == null || daftar.isEmpty()) {
            throw new IllegalArgumentException("Tambahkan minimal satu layanan.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int id = ambilIdBaru(connection);
                String tanggal = transaksi.getTanggalMasuk().format(DateTimeFormatter.BASIC_ISO_DATE);
                String kode = String.format(Locale.ROOT, "LND-%s-%03d", tanggal, id);

                simpanTransaksi(connection, transaksi, id, kode);
                detailDAO.simpanDetailBatch(connection, id, daftar);
                riwayatDAO.tambahRiwayat(connection, new RiwayatStatus(null, id, transaksi.getUserId(),
                        transaksi.getStatus(), transaksi.getTanggalMasuk(), "Transaksi diterima"));
                connection.commit();

                transaksi.setId(id);
                transaksi.setKodeTransaksi(kode);
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private int ambilIdBaru(Connection connection) throws SQLException {
        // Satu nomor dari sequence dipakai untuk ID dan kode, termasuk saat kasir menyimpan bersamaan.
        String sql = "SELECT nextval('transaksi_id_seq')";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("ID transaksi tidak tersedia.");
            }
            return result.getInt(1);
        }
    }

    private void simpanTransaksi(Connection connection, Transaksi transaksi, int id, String kode)
            throws SQLException {
        String sql = "INSERT INTO transaksi (id, kode_transaksi, pelanggan_id, user_id, "
                + "tanggal_masuk, estimasi_selesai, status, total_harga) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            statement.setString(2, kode);
            statement.setInt(3, transaksi.getPelangganId());
            statement.setInt(4, transaksi.getUserId());
            statement.setObject(5, transaksi.getTanggalMasuk());
            statement.setObject(6, transaksi.getEstimasiSelesai());
            statement.setString(7, transaksi.getStatus());
            statement.setBigDecimal(8, transaksi.getTotalHarga());
            statement.executeUpdate();
        }
    }

    // Hasil gabungan transaksi dan pelanggan untuk monitoring dan pengambilan.
    public record Baris(int id, String kode, String pelanggan, String noHp, LocalDateTime masuk,
                        LocalDateTime estimasi, BigDecimal total, String status) {}

    public List<Baris> daftarTransaksi(String kode, boolean siapDiambil) throws IOException, SQLException {
        String sql = """
                SELECT t.id, t.kode_transaksi, p.nama, p.no_hp, t.tanggal_masuk,
                       t.estimasi_selesai, t.total_harga, t.status
                FROM transaksi t JOIN pelanggan p ON p.id = t.pelanggan_id
                WHERE t.kode_transaksi ILIKE ?
                """;
        if (siapDiambil) {
            sql += " AND t.status = 'SIAP_DIAMBIL'";
        }
        sql += " ORDER BY t.tanggal_masuk DESC, t.id DESC";

        List<Baris> daftar = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + kode.strip() + "%");
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    daftar.add(new Baris(result.getInt("id"), result.getString("kode_transaksi"),
                            result.getString("nama"), result.getString("no_hp"),
                            result.getObject("tanggal_masuk", LocalDateTime.class),
                            result.getObject("estimasi_selesai", LocalDateTime.class),
                            result.getBigDecimal("total_harga"), result.getString("status")));
                }
            }
        }
        return daftar;
    }

    public boolean ubahStatus(Connection connection, int id, String lama, String baru) throws SQLException {
        // Jika petugas lain sudah mengubah status, tidak ada baris yang diperbarui.
        String sql = "UPDATE transaksi SET status = ? WHERE id = ? AND status = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, baru);
            statement.setInt(2, id);
            statement.setString(3, lama);
            return statement.executeUpdate() == 1;
        }
    }
}

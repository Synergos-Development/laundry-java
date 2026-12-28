package com.laundry.dao;

import com.laundry.model.RiwayatStatus;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public interface RiwayatStatusDAO {
    public record Entri(LocalDateTime waktu, String status, String petugas, String keterangan) {}

    void tambahRiwayat(Connection connection, RiwayatStatus riwayat) throws SQLException;

    List<Entri> getRiwayatByTransaksi(int transaksiId) throws IOException, SQLException;
}

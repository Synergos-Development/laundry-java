package com.laundry.dao;

import com.laundry.model.DetailTransaksi;
import com.laundry.model.Transaksi;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public interface TransaksiDAO {
    public record Baris(int id, String kode, String pelanggan, String noHp, LocalDateTime masuk,
                        LocalDateTime estimasi, BigDecimal total, String status) {}

    void simpan(Transaksi transaksi, List<DetailTransaksi> daftar) throws IOException, SQLException;

    List<Baris> daftarTransaksi(String kode, boolean siapDiambil) throws IOException, SQLException;

    boolean ubahStatus(Connection connection, int id, String lama, String baru) throws SQLException;
}

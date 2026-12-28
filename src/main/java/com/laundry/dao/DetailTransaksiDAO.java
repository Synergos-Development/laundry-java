package com.laundry.dao;

import com.laundry.model.DetailTransaksi;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface DetailTransaksiDAO {
    void simpanDetailBatch(Connection connection, int transaksiId, List<DetailTransaksi> daftar)
            throws SQLException;

    List<DetailTransaksi> findByTransaksiId(int transaksiId) throws IOException, SQLException;
}

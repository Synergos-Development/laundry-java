package com.laundry.service;

import com.laundry.util.KoneksiDB;
import com.laundry.dao.RiwayatStatusDAO;
import com.laundry.dao.RiwayatStatusDAOImpl;
import com.laundry.dao.TransaksiDAO;
import com.laundry.dao.TransaksiDAOImpl;
import com.laundry.model.RiwayatStatus;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class StatusService {
    private static final List<String> URUTAN = List.of("DITERIMA", "DIPROSES", "SIAP_DIAMBIL", "DIAMBIL");
    private final TransaksiDAO transaksiDAO = new TransaksiDAOImpl();
    private final RiwayatStatusDAO riwayatDAO = new RiwayatStatusDAOImpl();

    public String statusBerikutnya(String status) {
        int index = status == null ? -1 : URUTAN.indexOf(status);
        if (index < 0 || index == URUTAN.size() - 1) {
            return null;
        }
        return URUTAN.get(index + 1);
    }

    public boolean validasiPerubahanStatus(String lama, String baru) {
        return lama != null && baru != null && baru.equals(statusBerikutnya(lama));
    }

    public boolean ubahStatus(int transaksiId, int userId, String statusBaru, String keterangan)
            throws IOException, SQLException {
        int tujuan = statusBaru == null ? -1 : URUTAN.indexOf(statusBaru);
        if (tujuan <= 0) {
            throw new IllegalArgumentException("Status tujuan tidak valid.");
        }
        String statusLama = URUTAN.get(tujuan - 1);
        try (Connection connection = KoneksiDB.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!transaksiDAO.ubahStatus(connection, transaksiId, statusLama, statusBaru)) {
                    throw new IllegalArgumentException("Transaksi tidak ditemukan atau status sudah berubah. Muat ulang data.");
                }
                RiwayatStatus riwayat = new RiwayatStatus(null, transaksiId, userId, statusBaru,
                        LocalDateTime.now(), keterangan);
                riwayatDAO.tambahRiwayat(connection, riwayat);
                connection.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}

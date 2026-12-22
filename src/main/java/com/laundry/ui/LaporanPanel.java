package com.laundry.ui;

import com.laundry.dao.TransaksiDAO;
import com.laundry.dao.TransaksiDAOImpl;
import java.awt.BorderLayout;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class LaporanPanel extends JPanel {
    private final TransaksiDAO dao = new TransaksiDAOImpl();
    private final JTable tabel = TampilanMaster.buatTabel("ID", "Kode", "Pelanggan", "Tanggal masuk", "Status", "Total (Rp)");
    private final JTextField filter = new JTextField(15);

    LaporanPanel() {
        JButton cari = Theme.button("Cari");
        JPanel form = new JPanel();
        form.add(new JLabel("Kode transaksi"));
        form.add(filter);
        form.add(cari);
        Theme.halaman(this, "Laporan Transaksi", form);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        cari.addActionListener(e -> muat());
        filter.addActionListener(e -> muat());
        muat();
    }

    private void muat() {
        try {
            var hasil = dao.daftarTransaksi(filter.getText(), false);
            var model = (DefaultTableModel) tabel.getModel();
            model.setRowCount(0);
            for (var t : hasil) {
                model.addRow(new Object[]{t.id(), t.kode(), t.pelanggan(), Theme.waktu(t.masuk()), t.status(), t.total()});
            }
        } catch (IOException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Laporan gagal dimuat. Periksa koneksi database.");
        }
    }
}

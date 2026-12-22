package com.laundry.ui;

import com.laundry.dao.TransaksiDAO;
import com.laundry.dao.TransaksiDAOImpl;
import com.laundry.service.StatusService;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PengambilanPanel extends JPanel {
    private final int userId;
    private final TransaksiDAO transaksiDAO = new TransaksiDAOImpl();
    private final StatusService service = new StatusService();
    private final JTextField kode = new JTextField();
    private final JTable tabel = TampilanMaster.buatTabel(
            "ID", "Kode transaksi", "Pelanggan", "Nomor HP", "Masuk", "Total");
    private final DefaultTableModel data = (DefaultTableModel) tabel.getModel();
    private final JButton konfirmasi = Theme.button("Konfirmasi Pengambilan");
    private final JLabel detail = new JLabel();

    public PengambilanPanel(int userId) {
        this.userId = userId;
        JButton muatUlang = new JButton("Muat Ulang");
        Theme.halaman(this, "Pengambilan Laundry", muatUlang);
        tabel.setFillsViewportHeight(true);
        JButton cari = Theme.button("Cari");
        JPanel pencarian = Theme.baris();
        pencarian.add(new JLabel("Kode transaksi"), BorderLayout.WEST);
        kode.setMargin(new Insets(6, 8, 6, 8));
        pencarian.add(kode, BorderLayout.CENTER);
        pencarian.add(cari, BorderLayout.EAST);

        JPanel tengah = Theme.baris();
        tengah.add(pencarian, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        JPanel bawah = Theme.baris();
        detail.setForeground(Theme.MUTED);
        bawah.add(detail, BorderLayout.CENTER);
        bawah.add(konfirmasi, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);
        kode.addActionListener(e -> refreshTable());
        cari.addActionListener(e -> refreshTable());
        muatUlang.addActionListener(e -> {
            kode.setText("");
            refreshTable();
        });
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            konfirmasi.setEnabled(baris >= 0);
            if (baris < 0) {
                detail.setText("Pilih pesanan yang siap diambil.");
            } else {
                detail.setText(data.getValueAt(baris, 1) + "   ·   " + data.getValueAt(baris, 2)
                        + "   ·   " + data.getValueAt(baris, 5));
            }
        });
        konfirmasi.addActionListener(e -> konfirmasiPengambilan());
        refreshTable();
    }

    public void refreshTable() {
        tabel.clearSelection();
        data.setRowCount(0);
        konfirmasi.setEnabled(false);
        try {
            for (TransaksiDAO.Baris t : transaksiDAO.daftarTransaksi(kode.getText(), true)) {
                data.addRow(new Object[]{t.id(), t.kode(), t.pelanggan(), t.noHp(),
                        Theme.waktu(t.masuk()), NotaDialog.rupiah(t.total())});
            }
            detail.setText(data.getRowCount() == 0 ? "Tidak ada pesanan siap diambil yang cocok."
                    : "Pilih pesanan yang siap diambil.");
        } catch (IOException | SQLException e) {
            detail.setText("Pesanan gagal dimuat. Periksa koneksi lalu muat ulang.");
        }
    }

    private void konfirmasiPengambilan() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        int id = (int) data.getValueAt(baris, 0);
        String pesan = "Serahkan pesanan " + data.getValueAt(baris, 1) + " kepada "
                + data.getValueAt(baris, 2) + " (" + data.getValueAt(baris, 3) + ")?";
        if (JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi Pengambilan",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.ubahStatus(id, userId, "DIAMBIL", "Laundry telah diambil pelanggan.");
            refreshTable();
            JOptionPane.showMessageDialog(this, "Pengambilan berhasil dicatat.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Periksa status", JOptionPane.WARNING_MESSAGE);
            refreshTable();
        } catch (IOException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Pengambilan gagal dicatat. Periksa koneksi database.",
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
}

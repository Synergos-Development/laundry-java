package com.laundry.ui;

import com.laundry.dao.RiwayatStatusDAO;
import com.laundry.dao.RiwayatStatusDAOImpl;
import com.laundry.dao.TransaksiDAO;
import com.laundry.dao.TransaksiDAOImpl;
import com.laundry.service.StatusService;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class StatusPanel extends JPanel {
    private final int userId;
    private final TransaksiDAO transaksiDAO = new TransaksiDAOImpl();
    private final RiwayatStatusDAO riwayatDAO = new RiwayatStatusDAOImpl();
    private final StatusService service = new StatusService();
    private final JTable tabel = TampilanMaster.buatTabel(
            "ID", "Kode transaksi", "Pelanggan", "Masuk", "Estimasi selesai", "Status");
    private final JTable riwayat = TampilanMaster.buatTabel(
            "No.", "Waktu", "Status", "Petugas", "Keterangan");
    private final DefaultTableModel data = (DefaultTableModel) tabel.getModel();
    private final DefaultTableModel catatan = (DefaultTableModel) riwayat.getModel();
    private final JButton ubah = Theme.button("Ubah Status");
    private final JLabel petunjuk = new JLabel();

    public StatusPanel(int userId) {
        this.userId = userId;
        JButton muatUlang = new JButton("Muat Ulang");
        Theme.halaman(this, "Monitoring Status Laundry", muatUlang);
        tabel.setFillsViewportHeight(true);
        riwayat.setFillsViewportHeight(true);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        JPanel aksi = Theme.baris();
        petunjuk.setForeground(Theme.MUTED);
        aksi.add(petunjuk, BorderLayout.CENTER);
        aksi.add(ubah, BorderLayout.EAST);
        JPanel bawah = Theme.baris();
        bawah.add(aksi, BorderLayout.NORTH);
        riwayat.setPreferredScrollableViewportSize(new Dimension(720, 132));
        riwayat.getColumnModel().getColumn(4).setPreferredWidth(180);
        JScrollPane daftar = new JScrollPane(riwayat);
        daftar.setBorder(BorderFactory.createTitledBorder("Riwayat status"));
        bawah.add(daftar, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanRiwayat();
            }
        });
        muatUlang.addActionListener(e -> refreshTable());
        ubah.addActionListener(e -> ubahStatus());
        refreshTable();
    }

    public void refreshTable() {
        int pilihan = tabel.getSelectedRow();
        int id = pilihan < 0 ? -1 : (int) data.getValueAt(pilihan, 0);
        tabel.clearSelection();
        data.setRowCount(0);
        ubah.setEnabled(false);
        petunjuk.setText("Pilih transaksi untuk melihat riwayat.");
        try {
            for (TransaksiDAO.Baris t : transaksiDAO.daftarTransaksi("", false)) {
                data.addRow(new Object[]{t.id(), t.kode(), t.pelanggan(), Theme.waktu(t.masuk()),
                        Theme.waktu(t.estimasi()), t.status()});
                if (t.id() == id) {
                    int baris = data.getRowCount() - 1;
                    tabel.setRowSelectionInterval(baris, baris);
                }
            }
            if (data.getRowCount() == 0) {
                petunjuk.setText("Belum ada transaksi.");
            }
        } catch (IOException | SQLException e) {
            petunjuk.setText("Transaksi gagal dimuat. Periksa koneksi lalu muat ulang.");
        }
    }

    private void tampilkanRiwayat() {
        catatan.setRowCount(0);
        int baris = tabel.getSelectedRow();
        ubah.setEnabled(false);
        if (baris < 0) {
            petunjuk.setText("Pilih transaksi untuk melihat riwayat.");
            return;
        }
        int id = (int) data.getValueAt(baris, 0);
        String status = (String) data.getValueAt(baris, 5);
        String berikutnya = service.statusBerikutnya(status);
        if ("DIAMBIL".equals(berikutnya)) {
            petunjuk.setText("Konfirmasi serah terima melalui menu Pengambilan.");
        } else if (berikutnya == null) {
            petunjuk.setText("Tidak ada perubahan status berikutnya.");
        } else {
            petunjuk.setText("Status berikutnya  " + berikutnya.replace('_', ' '));
            ubah.setEnabled(true);
        }
        try {
            for (RiwayatStatusDAO.Entri r : riwayatDAO.getRiwayatByTransaksi(id)) {
                catatan.addRow(new Object[]{catatan.getRowCount() + 1, Theme.waktu(r.waktu()),
                        r.status(), r.petugas(), r.keterangan()});
            }
        } catch (IOException | SQLException e) {
            ubah.setEnabled(false);
            petunjuk.setText("Riwayat gagal dimuat. Periksa koneksi lalu muat ulang.");
        }
    }

    private void ubahStatus() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        int id = (int) data.getValueAt(baris, 0);
        String tujuan = service.statusBerikutnya((String) data.getValueAt(baris, 5));
        if (tujuan == null || tujuan.equals("DIAMBIL")) {
            return;
        }
        String keterangan = JOptionPane.showInputDialog(this,
                "Ubah " + data.getValueAt(baris, 1) + " menjadi " + tujuan.replace('_', ' ')
                        + "?\nKeterangan (opsional)");
        if (keterangan == null) {
            return;
        }
        try {
            service.ubahStatus(id, userId, tujuan, keterangan.strip());
            refreshTable();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Periksa status", JOptionPane.WARNING_MESSAGE);
            refreshTable();
        } catch (IOException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Status gagal diperbarui. Periksa koneksi database.",
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }
}

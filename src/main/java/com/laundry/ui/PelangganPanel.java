package com.laundry.ui;

import com.laundry.dao.PelangganDAO;
import com.laundry.dao.PelangganDAOImpl;
import com.laundry.model.Pelanggan;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PelangganPanel extends JPanel {
    private final PelangganDAO dao = new PelangganDAOImpl();
    private final JTextField nama = new JTextField();
    private final JTextField noHp = new JTextField();
    private final JTextArea alamat = new JTextArea(2, 20);
    private final JButton tambah = new JButton("Tambah");
    private final JButton ubah = new JButton("Ubah");
    private final JButton hapus = new JButton("Hapus");
    private final JButton reset = new JButton("Reset");
    private final JTable tabel = TampilanMaster.buatTabel(
            "ID", "Nama pelanggan", "Nomor HP", "Alamat");
    private final DefaultTableModel model = (DefaultTableModel) tabel.getModel();

    public PelangganPanel() {
        JPanel identitas = new JPanel(new GridLayout(1, 2, 16, 0));
        identitas.setBackground(Color.WHITE);
        identitas.add(TampilanMaster.buatInput("Nama pelanggan", nama));
        identitas.add(TampilanMaster.buatInput("Nomor HP", noHp));

        alamat.setLineWrap(true);
        alamat.setWrapStyleWord(true);
        alamat.setMargin(new Insets(0, 8, 0, 8));
        JPanel form = new JPanel(new GridLayout(2, 1, 0, 12));
        form.add(identitas);
        form.add(TampilanMaster.buatInput("Alamat (opsional)", new JScrollPane(alamat)));
        TampilanMaster.susunPanel(this, "Kelola Data Pelanggan", form, tabel, tambah, ubah, hapus, reset);

        tambah.addActionListener(e -> simpan());
        ubah.addActionListener(e -> simpan());
        hapus.addActionListener(e -> hapusData());
        reset.addActionListener(e -> resetForm());
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiForm();
            }
        });
        refreshTable();
    }

    public void refreshTable() {
        resetForm();
        try {
            var daftar = dao.findAll();
            model.setRowCount(0);
            for (Pelanggan pelanggan : daftar) {
                model.addRow(new Object[]{
                        pelanggan.getId(), pelanggan.getNama(), pelanggan.getNoHp(), pelanggan.getAlamat()
                });
            }
        } catch (IOException | SQLException e) {
            tampilkanError("Data pelanggan gagal dimuat. Periksa koneksi database.");
        }
    }

    private void isiForm() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            resetForm();
            return;
        }

        nama.setText(tabel.getValueAt(baris, 1).toString());
        noHp.setText(tabel.getValueAt(baris, 2).toString());
        alamat.setText((String) tabel.getValueAt(baris, 3));
        TampilanMaster.aturTombol(tambah, ubah, hapus, true);
    }

    private void resetForm() {
        tabel.clearSelection();
        nama.setText("");
        noHp.setText("");
        alamat.setText("");
        TampilanMaster.aturTombol(tambah, ubah, hapus, false);
    }

    private void simpan() {
        int baris = tabel.getSelectedRow();
        Integer id = baris < 0 ? null : (Integer) tabel.getValueAt(baris, 0);
        try {
            String nomor = noHp.getText().strip();
            if (nama.getText().strip().length() > 100 || nomor.length() > 20) {
                throw new IllegalArgumentException("Nama maksimal 100 karakter dan nomor HP maksimal 20 karakter.");
            }
            if (!nomor.isEmpty() && !nomor.matches("[+]?[0-9][0-9 ()-]*")) {
                throw new IllegalArgumentException("Masukkan nomor HP yang valid.");
            }

            String lokasi = alamat.getText().strip();
            Pelanggan pelanggan = new Pelanggan(id, nama.getText().strip(), nomor,
                    lokasi.isEmpty() ? null : lokasi);

            // Tanpa baris terpilih, data disimpan sebagai pelanggan baru.
            boolean berhasil = id == null ? dao.insert(pelanggan) : dao.update(pelanggan);
            if (berhasil) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Data pelanggan berhasil disimpan.");
            } else {
                tampilkanError("Data pelanggan tidak ditemukan. Muat ulang tabel.");
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Periksa input", JOptionPane.WARNING_MESSAGE);
        } catch (IOException | SQLException e) {
            tampilkanError("Data pelanggan gagal disimpan. Periksa koneksi database.");
        }
    }

    private void hapusData() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }

        int id = (int) tabel.getValueAt(baris, 0);
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus pelanggan \"" + tabel.getValueAt(baris, 1) + "\"?",
                "Konfirmasi hapus", JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (dao.delete(id)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Data pelanggan berhasil dihapus.");
            } else {
                tampilkanError("Pelanggan sudah digunakan dalam transaksi atau tidak ditemukan.");
            }
        } catch (IOException | SQLException e) {
            tampilkanError("Data pelanggan gagal dihapus. Periksa koneksi database.");
        }
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}

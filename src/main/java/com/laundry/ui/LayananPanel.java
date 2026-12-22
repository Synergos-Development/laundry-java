package com.laundry.ui;

import com.laundry.dao.LayananDAO;
import com.laundry.dao.LayananDAOImpl;
import com.laundry.model.Layanan;
import java.awt.GridLayout;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class LayananPanel extends JPanel {
    private final LayananDAO dao = new LayananDAOImpl();
    private final JTextField nama = new JTextField();
    private final JTextField harga = new JTextField();
    private final JTextField satuan = new JTextField();
    private final JTextField estimasi = new JTextField();
    private final JButton tambah = new JButton("Tambah");
    private final JButton ubah = new JButton("Ubah");
    private final JButton hapus = new JButton("Hapus");
    private final JButton reset = new JButton("Reset");
    private final JTable tabel = TampilanMaster.buatTabel(
            "ID", "Nama layanan", "Harga (Rp)", "Satuan", "Estimasi (hari)");
    private final DefaultTableModel model = (DefaultTableModel) tabel.getModel();

    public LayananPanel() {
        JPanel form = new JPanel(new GridLayout(2, 2, 16, 12));
        form.add(TampilanMaster.buatInput("Nama layanan", nama));
        form.add(TampilanMaster.buatInput("Harga (Rp)", harga));
        form.add(TampilanMaster.buatInput("Satuan", satuan));
        form.add(TampilanMaster.buatInput("Estimasi (hari)", estimasi));
        TampilanMaster.susunPanel(this, "Kelola Data Layanan", form, tabel, tambah, ubah, hapus, reset);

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
            for (Layanan layanan : daftar) {
                model.addRow(new Object[]{
                        layanan.getId(), layanan.getNamaLayanan(), layanan.getHarga(),
                        layanan.getSatuan(), layanan.getEstimasiHari()
                });
            }
        } catch (IOException | SQLException e) {
            tampilkanError("Data layanan gagal dimuat. Periksa koneksi database.");
        }
    }

    private void isiForm() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            resetForm();
            return;
        }

        nama.setText(tabel.getValueAt(baris, 1).toString());
        harga.setText(tabel.getValueAt(baris, 2).toString());
        satuan.setText(tabel.getValueAt(baris, 3).toString());
        estimasi.setText(tabel.getValueAt(baris, 4).toString());
        TampilanMaster.aturTombol(tambah, ubah, hapus, true);
    }

    private void resetForm() {
        tabel.clearSelection();
        nama.setText("");
        harga.setText("");
        satuan.setText("");
        estimasi.setText("");
        TampilanMaster.aturTombol(tambah, ubah, hapus, false);
    }

    private void simpan() {
        int baris = tabel.getSelectedRow();
        Integer id = baris < 0 ? null : (Integer) tabel.getValueAt(baris, 0);
        try {
            if (nama.getText().strip().length() > 100 || satuan.getText().strip().length() > 20) {
                throw new IllegalArgumentException("Nama maksimal 100 karakter dan satuan maksimal 20 karakter.");
            }

            // Kolom harga di database menampung 10 digit utuh dan 2 angka desimal.
            String nilaiHarga = harga.getText().strip().replace(',', '.');
            if (!nilaiHarga.matches("[0-9]{1,10}([.][0-9]{1,2})?")) {
                throw new IllegalArgumentException(
                        "Masukkan harga dari 0 hingga 9999999999,99 tanpa pemisah ribuan.\n"
                        + "Gunakan maksimal 2 angka desimal, misalnya 7500,50.");
            }
            BigDecimal hargaLayanan = new BigDecimal(nilaiHarga);
            int hari = Integer.parseInt(estimasi.getText().strip());
            Layanan layanan = new Layanan(id, nama.getText().strip(), hargaLayanan,
                    satuan.getText().strip(), hari);

            // Tanpa baris terpilih, data disimpan sebagai layanan baru.
            boolean berhasil = id == null ? dao.insert(layanan) : dao.update(layanan);
            if (berhasil) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Data layanan berhasil disimpan.");
            } else {
                tampilkanError("Data layanan tidak ditemukan. Muat ulang tabel.");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Estimasi hari harus berupa bilangan bulat.",
                    "Periksa input", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Periksa input", JOptionPane.WARNING_MESSAGE);
        } catch (IOException | SQLException e) {
            tampilkanError("Data layanan gagal disimpan. Periksa koneksi database.");
        }
    }

    private void hapusData() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }

        int id = (int) tabel.getValueAt(baris, 0);
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus layanan \"" + tabel.getValueAt(baris, 1) + "\"?",
                "Konfirmasi hapus", JOptionPane.YES_NO_OPTION);
        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (dao.delete(id)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Data layanan berhasil dihapus.");
            } else {
                tampilkanError("Layanan sudah digunakan dalam transaksi atau tidak ditemukan.");
            }
        } catch (IOException | SQLException e) {
            tampilkanError("Data layanan gagal dihapus. Periksa koneksi database.");
        }
    }

    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}

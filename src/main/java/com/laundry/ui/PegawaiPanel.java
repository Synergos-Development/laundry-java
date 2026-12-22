package com.laundry.ui;

import com.laundry.dao.UserDAO;
import com.laundry.dao.UserDAOImpl;
import com.laundry.model.User;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.mindrot.jbcrypt.BCrypt;

class PegawaiPanel extends JPanel {
    private final UserDAO dao = new UserDAOImpl();
    private final JTable tabel = TampilanMaster.buatTabel("ID", "Nama", "Username");

    PegawaiPanel() {
        super(new BorderLayout());
        JPanel aksi = new JPanel();
        for (String nama : new String[]{"Tambah", "Ubah", "Hapus"}) {
            JButton tombol = Theme.button(nama);
            tombol.addActionListener(e -> jalankan(nama));
            aksi.add(tombol);
        }
        add(Theme.heading("Kelola pegawai"), BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(aksi, BorderLayout.SOUTH);
        jalankan("Muat");
    }

    private void jalankan(String aksi) {
        try {
            if (!aksi.equals("Muat")) {
                int baris = tabel.getSelectedRow();
                boolean baru = aksi.equals("Tambah");
                if (!baru && baris < 0) {
                    pesan("Pilih pegawai terlebih dahulu.");
                    return;
                }
                int id = baru ? 0 : (Integer) tabel.getValueAt(baris, 0);
                if (aksi.equals("Hapus")) {
                    if (JOptionPane.showConfirmDialog(this, "Hapus akun pegawai terpilih?", "Hapus pegawai",
                            JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                    if (!dao.hapusPegawai(id)) pesan("Akun sudah berubah.");
                } else if (!form(baru, baris, id)) return;
            }
            var daftar = dao.daftarPegawai();
            var model = (DefaultTableModel) tabel.getModel();
            model.setRowCount(0);
            for (User u : daftar) model.addRow(new Object[]{u.getId(), u.getNama(), u.getIdentitas()});
        } catch (SQLException e) {
            pesan(switch (String.valueOf(e.getSQLState())) {
                case "23505" -> "Username sudah digunakan.";
                case "23503" -> "Akun dipakai pada transaksi atau riwayat laundry.";
                default -> "Gagal mengakses data pegawai. Periksa koneksi database.";
            });
        } catch (IOException e) {
            pesan("Periksa konfigurasi database.");
        }
    }

    private boolean form(boolean baru, int baris, int id) throws IOException, SQLException {
        JTextField nama = new JTextField(baru ? "" : tabel.getValueAt(baris, 1).toString());
        JTextField akun = new JTextField(baru ? "" : tabel.getValueAt(baris, 2).toString());
        JPasswordField sandi = new JPasswordField();
        JPanel form = new JPanel(new GridLayout(0, 1));
        form.add(TampilanMaster.buatInput("Nama", nama));
        form.add(TampilanMaster.buatInput("Username", akun));
        if (baru) form.add(TampilanMaster.buatInput("Password", sandi));
        if (JOptionPane.showConfirmDialog(this, form, "Data pegawai", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return false;
        String n = nama.getText().strip();
        String a = akun.getText().strip();
        if (n.isEmpty() || n.length() > 100 || a.isEmpty() || a.length() > 50) {
            pesan("Isi nama (maksimal 100 karakter) dan username (maksimal 50 karakter).");
            return false;
        }
        if (baru) {
            String password = new String(sandi.getPassword());
            if (password.isBlank() || password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
                pesan("Isi password hingga 72 byte.");
                return false;
            }
            return dao.tambahPegawai(n, a, BCrypt.hashpw(password, BCrypt.gensalt()));
        }
        if (!dao.ubahPegawai(id, n, a)) pesan("Akun sudah berubah.");
        return true;
    }

    private void pesan(String teks) {
        JOptionPane.showMessageDialog(this, teks);
    }
}

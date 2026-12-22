package com.laundry.ui;

import com.laundry.dao.LayananDAO;
import com.laundry.dao.LayananDAOImpl;
import com.laundry.dao.PelangganDAO;
import com.laundry.dao.PelangganDAOImpl;
import com.laundry.model.*;
import com.laundry.service.TransaksiService;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TransaksiPanel extends JPanel {
    private final User userLogin;
    private final PelangganDAO pelangganDAO = new PelangganDAOImpl();
    private final LayananDAO layananDAO = new LayananDAOImpl();
    private final TransaksiService service = new TransaksiService();
    private final List<ItemTransaksi> keranjang = new ArrayList<>();

    private final JComboBox<Pelanggan> pelanggan = new JComboBox<>();
    private final JComboBox<Layanan> layanan = new JComboBox<>();
    private final JTextField kuantitas = new JTextField();
    private final JTable tabel = TampilanMaster.buatTabel(
            "No.", "Layanan", "Satuan", "Kuantitas", "Harga satuan", "Subtotal");
    private final DefaultTableModel model = (DefaultTableModel) tabel.getModel();
    private final JLabel total = new JLabel("Total   Rp 0,00");
    private final JLabel petunjuk = new JLabel("Lengkapi data pelanggan dan layanan, lalu klik Muat Ulang Data.");
    private final JButton tambah = new JButton("Tambah Item");
    private final JButton hapus = new JButton("Hapus Item");
    private final JButton simpan = new JButton("Simpan & Lihat Nota");

    public TransaksiPanel(User userLogin) {
        this.userLogin = userLogin;
        setLayout(new BorderLayout(0, 18));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        add(buatForm(), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.getViewport().setBackground(Color.WHITE);
        JPanel daftar = new JPanel(new BorderLayout(0, 8));
        daftar.setBackground(Color.WHITE);
        petunjuk.setForeground(new Color(74, 93, 111));
        daftar.add(petunjuk, BorderLayout.NORTH);
        daftar.add(scroll, BorderLayout.CENTER);
        add(daftar, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBackground(Color.WHITE);
        total.setFont(total.getFont().deriveFont(Font.BOLD, 18f));
        simpan.setBackground(new Color(22, 99, 184));
        simpan.setForeground(Color.WHITE);
        simpan.setMargin(new Insets(8, 16, 8, 16));
        bawah.add(total, BorderLayout.WEST);
        bawah.add(simpan, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        tambah.addActionListener(e -> tambahItem());
        kuantitas.addActionListener(e -> tambah.doClick());
        hapus.addActionListener(e -> hapusItem());
        simpan.addActionListener(e -> simpanTransaksi());
        refreshDataMaster();
    }

    private JPanel buatForm() {
        JLabel judul = new JLabel("Transaksi Laundry");
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 22f));
        judul.setForeground(new Color(24, 51, 78));
        JButton muatUlang = new JButton("Muat Ulang Data");
        muatUlang.addActionListener(e -> refreshDataMaster());
        JPanel atas = new JPanel(new BorderLayout());
        atas.setBackground(Color.WHITE);
        atas.add(judul, BorderLayout.WEST);
        atas.add(muatUlang, BorderLayout.EAST);

        // Tampilkan nama di pilihan tanpa mengubah model milik modul lain.
        DefaultListCellRenderer label = new DefaultListCellRenderer();
        pelanggan.setRenderer((list, p, index, selected, focus) -> {
            String teks = p == null ? "Pilih pelanggan" : p.getNama() + " (" + p.getNoHp() + ")";
            return label.getListCellRendererComponent(list, teks, index, selected, focus);
        });
        layanan.setRenderer((list, l, index, selected, focus) -> {
            String teks = l == null ? "Pilih layanan" : l.getNamaLayanan() + " — "
                    + NotaDialog.rupiah(l.getHarga()) + "/" + l.getSatuan();
            return label.getListCellRendererComponent(list, teks, index, selected, focus);
        });

        JPanel input = new JPanel(new GridLayout(1, 2, 16, 0));
        input.setBackground(Color.WHITE);
        input.add(TampilanMaster.buatInput("Pelanggan", pelanggan));
        input.add(TampilanMaster.buatInput("Layanan", layanan));

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setBackground(Color.WHITE);
        tambah.setMargin(new Insets(7, 12, 7, 12));
        hapus.setMargin(new Insets(7, 12, 7, 12));
        hapus.setForeground(new Color(173, 39, 39));
        aksi.add(tambah);
        aksi.add(hapus);

        JPanel baris = new JPanel(new BorderLayout(8, 0));
        baris.setBackground(Color.WHITE);
        baris.add(new JLabel("Kuantitas / berat"), BorderLayout.WEST);
        kuantitas.setMargin(new Insets(6, 8, 6, 8));
        baris.add(kuantitas, BorderLayout.CENTER);
        baris.add(aksi, BorderLayout.EAST);

        JPanel form = new JPanel(new BorderLayout(0, 16));
        form.setBackground(Color.WHITE);
        form.add(atas, BorderLayout.NORTH);
        form.add(input, BorderLayout.CENTER);
        form.add(baris, BorderLayout.SOUTH);
        return form;
    }

    // Panggil juga saat MainFrame membuka kembali menu transaksi.
    public void refreshDataMaster() {
        Pelanggan pilihan = (Pelanggan) pelanggan.getSelectedItem();
        try {
            List<Pelanggan> daftarPelanggan = pelangganDAO.findAll();
            List<Layanan> daftarLayanan = layananDAO.findAll();
            pelanggan.removeAllItems();
            layanan.removeAllItems();
            Pelanggan terpilih = null;
            for (Pelanggan p : daftarPelanggan) {
                pelanggan.addItem(p);
                if (pilihan != null && p.getId().equals(pilihan.getId())) {
                    terpilih = p;
                }
            }
            pelanggan.setSelectedItem(terpilih);
            for (Layanan l : daftarLayanan) {
                layanan.addItem(l);
            }
            layanan.setSelectedIndex(-1);
            boolean siap = !daftarPelanggan.isEmpty() && !daftarLayanan.isEmpty();
            petunjuk.setVisible(!siap);
            tambah.setEnabled(siap);
            simpan.setEnabled(siap);
        } catch (IOException | SQLException e) {
            tambah.setEnabled(false);
            simpan.setEnabled(false);
            error("Data pelanggan dan layanan gagal dimuat. Periksa koneksi lalu muat ulang.");
        }
    }

    private void tambahItem() {
        try {
            Layanan pilihan = (Layanan) layanan.getSelectedItem();
            keranjang.add(service.buatItem(pilihan, kuantitas.getText()));
            kuantitas.setText("");
            refreshTable();
        } catch (IllegalArgumentException e) {
            peringatan(e.getMessage());
        }
    }

    private void hapusItem() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            peringatan("Pilih item yang ingin dihapus.");
            return;
        }
        keranjang.remove(baris);
        refreshTable();
    }

    public void refreshTable() {
        model.setRowCount(0);
        for (ItemTransaksi item : keranjang) {
            Layanan l = item.getLayanan();
            model.addRow(new Object[]{
                    model.getRowCount() + 1, l.getNamaLayanan(), l.getSatuan(),
                    item.getKuantitas().toPlainString().replace('.', ','),
                    NotaDialog.rupiah(item.getHargaSatuan()), NotaDialog.rupiah(item.getSubtotal())
            });
        }
        total.setText("Total   " + NotaDialog.rupiah(service.hitungTotal(keranjang)));
    }

    private void simpanTransaksi() {
        Pelanggan pilihan = (Pelanggan) pelanggan.getSelectedItem();
        Transaksi transaksi;
        try {
            transaksi = service.simpanTransaksi(userLogin, pilihan, keranjang);
        } catch (IllegalArgumentException e) {
            peringatan(e.getMessage());
            return;
        } catch (IOException | SQLException e) {
            error("Transaksi gagal disimpan. Periksa koneksi dan muat ulang data.");
            return;
        }

        // Setelah commit, kosongkan keranjang agar transaksi tidak tersimpan dua kali.
        List<ItemTransaksi> isiNota = List.copyOf(keranjang);
        keranjang.clear();
        pelanggan.setSelectedIndex(-1);
        layanan.setSelectedIndex(-1);
        kuantitas.setText("");
        refreshTable();
        Window pemilik = SwingUtilities.getWindowAncestor(this);
        new NotaDialog(pemilik, transaksi, pilihan, isiNota).setVisible(true);
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Periksa data", JOptionPane.WARNING_MESSAGE);
    }

    private void error(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}

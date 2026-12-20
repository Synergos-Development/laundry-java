package com.laundry.view;

import com.laundry.dao.DashboardDAO;
import java.awt.*;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public class DashboardPanel extends JPanel {
    private final DashboardDAO dao = new DashboardDAO();
    private final JButton muatUlang = Theme.button("Muat Ulang");
    private final JLabel pelanggan = Theme.heading("—");
    private final JLabel transaksi = Theme.heading("—");
    private final JLabel siap = Theme.heading("—");
    private final JLabel diambil = Theme.heading("—");
    private final JLabel nilai = Theme.heading("—");
    private final JLabel pesan = new JLabel(" ");
    private int permintaan;

    public DashboardPanel() {
        Theme.halaman(this, "Dashboard", muatUlang);
        setBackground(Theme.BG);
        muatUlang.addActionListener(e -> refresh());
        JPanel angka = new JPanel(new GridLayout(2, 2, 16, 16));
        angka.setOpaque(false);
        angka.add(kartu("Pelanggan", pelanggan));
        angka.add(kartu("Transaksi", transaksi));
        angka.add(kartu("Siap diambil", siap));
        angka.add(kartu("Sudah diambil", diambil));
        JPanel ringkasan = Theme.baris();
        ringkasan.add(angka, BorderLayout.CENTER);
        nilai.setForeground(Theme.ACCENT);
        ringkasan.add(kartu("Nilai seluruh transaksi", nilai), BorderLayout.SOUTH);
        add(ringkasan, BorderLayout.CENTER);
        pesan.setForeground(Theme.MUTED);
        add(pesan, BorderLayout.SOUTH);
    }

    private JPanel kartu(String judul, JLabel angka) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        JLabel label = new JLabel(judul);
        label.setForeground(Theme.MUTED);
        angka.setFont(angka.getFont().deriveFont(30f));
        panel.add(label, BorderLayout.NORTH);
        panel.add(angka, BorderLayout.CENTER);
        return panel;
    }

    public void refresh() {
        int nomor = ++permintaan;
        muatUlang.setEnabled(false);
        pesan.setText("Memuat data...");
        new SwingWorker<DashboardDAO.Ringkasan, Void>() {
            @Override
            protected DashboardDAO.Ringkasan doInBackground() throws Exception {
                return dao.muat();
            }

            @Override
            protected void done() {
                // Hasil lama bisa tiba setelah petugas kembali ke dashboard.
                if (nomor != permintaan) {
                    return;
                }
                muatUlang.setEnabled(true);
                try {
                    DashboardDAO.Ringkasan data = get();
                    pelanggan.setText(String.valueOf(data.pelanggan()));
                    transaksi.setText(String.valueOf(data.transaksi()));
                    siap.setText(String.valueOf(data.siapDiambil()));
                    diambil.setText(String.valueOf(data.diambil()));
                    nilai.setText(NotaDialog.rupiah(data.nilaiTransaksi()));
                    pesan.setText("Nilai transaksi mencakup semua pesanan, termasuk yang masih diproses.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    pesan.setText("Ringkasan gagal diperbarui. Periksa koneksi lalu muat ulang.");
                }
            }
        }.execute();
    }
}

package com.laundry.ui;

import com.laundry.model.User;
import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {
    private final User user;
    private final JPanel konten = new JPanel(new BorderLayout());
    private final DashboardPanel dashboard = new DashboardPanel();
    private TransaksiPanel transaksi;
    private JButton aktif;

    public MainFrame(User user) {
        super("Laundry | " + user.getNama());
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1090, 700);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(Theme.NAV);
        nav.setPreferredSize(new Dimension(212, 0));
        nav.setBorder(BorderFactory.createEmptyBorder(24, 14, 18, 14));
        JLabel judul = Theme.heading("Laundry");
        judul.setForeground(Color.WHITE);
        nav.add(judul);
        nav.add(Box.createVerticalStrut(24));
        String[] menu = {"Dashboard", "Pelanggan", "Layanan", "Transaksi", "Monitoring Status", "Pengambilan", "Laporan"};
        for (String nama : menu) {
            JButton tombol = Theme.button(nama);
            tombol.setHorizontalAlignment(SwingConstants.LEFT);
            tombol.setAlignmentX(LEFT_ALIGNMENT);
            tombol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            tombol.setBackground(Theme.NAV);
            tombol.addActionListener(e -> bukaMenu(tombol));
            nav.add(tombol);
            nav.add(Box.createVerticalStrut(4));
            if (nama.equals("Dashboard")) {
                aktif = tombol;
            }
        }
        if ("ADMIN".equals(user.getRole())) {
            JButton pegawai = Theme.button("Pegawai");
            pegawai.addActionListener(e -> bukaMenu(pegawai));
            nav.add(pegawai);
        }
        nav.add(Box.createVerticalGlue());
        JLabel akun = new JLabel(user.getNama());
        akun.setForeground(Color.WHITE);
        nav.add(akun);
        JLabel peran = new JLabel(user.getRole());
        peran.setForeground(new Color(182, 208, 219));
        nav.add(peran);
        nav.add(Box.createVerticalStrut(16));
        JButton logout = Theme.button("Logout");
        logout.setAlignmentX(LEFT_ALIGNMENT);
        logout.addActionListener(e -> logout());
        nav.add(logout);
        add(nav, BorderLayout.WEST);
        add(konten, BorderLayout.CENTER);
        bukaMenu(aktif);
    }

    private void bukaMenu(JButton tombol) {
        if (aktif == tombol && konten.getComponentCount() > 0) {
            return;
        }
        aktif.setBackground(Theme.NAV);
        aktif = tombol;
        aktif.setBackground(Theme.ACCENT);
        JPanel panel = switch (tombol.getText()) {
            case "Pegawai" -> new PegawaiPanel();
            case "Laporan" -> new LaporanPanel();
            case "Pelanggan" -> new PelangganPanel();
            case "Layanan" -> new LayananPanel();
            case "Transaksi" -> {
                // Pertahankan keranjang saat petugas membuka menu lain.
                if (transaksi == null) {
                    transaksi = new TransaksiPanel(user);
                } else {
                    transaksi.refreshDataMaster();
                }
                yield transaksi;
            }
            case "Monitoring Status" -> new StatusPanel(user.getId());
            case "Pengambilan" -> new PengambilanPanel(user.getId());
            default -> {
                dashboard.refresh();
                yield dashboard;
            }
        };
        konten.removeAll();
        konten.add(panel, BorderLayout.CENTER);
        konten.revalidate();
        konten.repaint();
    }

    private void logout() {
        int pilihan = JOptionPane.showConfirmDialog(this, "Keluar dari akun ini?", "Logout",
                JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}

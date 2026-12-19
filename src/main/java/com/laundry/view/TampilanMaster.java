package com.laundry.view;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Pengaturan tampilan yang sama untuk panel pelanggan dan layanan.
class TampilanMaster {
    static JPanel buatInput(String label, JComponent input) {
        if (input instanceof JTextField field) {
            field.setMargin(new Insets(8, 8, 8, 8));
        }
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setBackground(Color.WHITE);
        JLabel judul = new JLabel(label);
        judul.setLabelFor(input);
        panel.add(judul, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);
        return panel;
    }

    static JTable buatTabel(String... kolom) {
        DefaultTableModel model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolom) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setPreferredScrollableViewportSize(new Dimension(720, 240));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(32);
        tabel.setIntercellSpacing(new Dimension(14, 1));
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(new Color(225, 231, 237));
        tabel.setSelectionBackground(new Color(216, 235, 255));
        tabel.setSelectionForeground(Color.BLACK);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 32));
        tabel.getTableHeader().setFont(tabel.getFont().deriveFont(Font.BOLD));
        tabel.getColumnModel().getColumn(0).setMaxWidth(65);
        return tabel;
    }

    static void aturTombol(JButton tambah, JButton ubah, JButton hapus, boolean adaPilihan) {
        tambah.setEnabled(!adaPilihan);
        ubah.setEnabled(adaPilihan);
        hapus.setEnabled(adaPilihan);

        // Sorot tombol simpan yang bisa digunakan saat ini.
        for (JButton tombol : new JButton[]{tambah, ubah}) {
            tombol.setBackground(tombol.isEnabled() ? new Color(22, 99, 184) : new Color(238, 238, 238));
            tombol.setForeground(tombol.isEnabled() ? Color.WHITE : Color.GRAY);
        }
    }

    static void susunPanel(JPanel panel, String judul, JPanel form, JTable tabel,
                           JButton tambah, JButton ubah, JButton hapus, JButton reset) {
        panel.setLayout(new BorderLayout(0, 20));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JLabel judulPanel = new JLabel(judul);
        judulPanel.setFont(judulPanel.getFont().deriveFont(Font.BOLD, 22f));
        judulPanel.setForeground(new Color(24, 51, 78));

        JPanel tombol = new JPanel(new GridLayout(1, 4, 10, 0));
        tombol.setBackground(Color.WHITE);
        for (JButton aksi : new JButton[]{tambah, ubah, hapus, reset}) {
            aksi.setMargin(new Insets(7, 16, 7, 16));
            tombol.add(aksi);
        }
        hapus.setForeground(new Color(173, 39, 39));

        JPanel atas = new JPanel(new BorderLayout(0, 16));
        atas.setBackground(Color.WHITE);
        form.setBackground(Color.WHITE);
        atas.add(judulPanel, BorderLayout.NORTH);
        atas.add(form, BorderLayout.CENTER);
        JPanel barisTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barisTombol.setBackground(Color.WHITE);
        barisTombol.add(tombol);
        atas.add(barisTombol, BorderLayout.SOUTH);

        JPanel daftar = new JPanel(new BorderLayout(0, 8));
        daftar.setBackground(Color.WHITE);
        JLabel petunjuk = new JLabel("Pilih baris untuk mengubah atau menghapus data.");
        petunjuk.setForeground(new Color(74, 93, 111));
        daftar.add(petunjuk, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.getViewport().setBackground(Color.WHITE);
        daftar.add(scroll, BorderLayout.CENTER);

        panel.add(atas, BorderLayout.NORTH);
        panel.add(daftar, BorderLayout.CENTER);
    }
}

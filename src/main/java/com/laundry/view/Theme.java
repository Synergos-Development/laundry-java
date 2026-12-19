package com.laundry.view;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

class Theme {
    static final Color NAV = new Color(24, 48, 65);
    static final Color ACCENT = new Color(0, 117, 125);
    static final Color BG = new Color(243, 247, 250);
    static final Color MUTED = new Color(74, 93, 111);
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    static String waktu(LocalDateTime tanggal) {
        return tanggal == null ? "—" : tanggal.format(WAKTU);
    }

    static JLabel heading(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 22f));
        label.setForeground(NAV);
        return label;
    }

    static JButton button(String teks) {
        JButton tombol = new JButton(teks);
        tombol.setForeground(Color.WHITE);
        tombol.setBackground(ACCENT);
        tombol.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        tombol.addPropertyChangeListener("enabled", e ->
                tombol.setBackground(tombol.isEnabled() ? ACCENT : new Color(231, 236, 240)));
        return tombol;
    }

    static JPanel baris() {
        JPanel panel = new JPanel(new BorderLayout(12, 8));
        panel.setOpaque(false);
        return panel;
    }

    static void halaman(JPanel panel, String judul, JButton muatUlang) {
        panel.setLayout(new BorderLayout(0, 18));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JPanel atas = baris();
        atas.add(heading(judul), BorderLayout.WEST);
        atas.add(muatUlang, BorderLayout.EAST);
        panel.add(atas, BorderLayout.NORTH);
    }
}

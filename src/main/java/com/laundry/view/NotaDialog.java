package com.laundry.view;

import com.laundry.model.ItemTransaksi;
import com.laundry.model.Pelanggan;
import com.laundry.model.Transaksi;
import java.awt.*;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.*;

public class NotaDialog extends JDialog {
    public NotaDialog(Window pemilik, Transaksi transaksi, Pelanggan pelanggan, List<ItemTransaksi> daftar) {
        super(pemilik, "Nota " + transaksi.getKodeTransaksi(), ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTextArea nota = new JTextArea(buatNota(transaksi, pelanggan, daftar), 18, 44);
        nota.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        nota.setMargin(new Insets(16, 18, 16, 18));
        nota.setEditable(false);
        nota.setLineWrap(true);
        nota.setWrapStyleWord(true);
        nota.setCaretPosition(0);
        add(new JScrollPane(nota), BorderLayout.CENTER);

        JButton cetak = new JButton("Cetak");
        cetak.addActionListener(e -> {
            try {
                nota.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Nota gagal dicetak. Periksa printer.",
                        "Kesalahan cetak", JOptionPane.ERROR_MESSAGE);
            }
        });
        JButton tutup = new JButton("Tutup");
        tutup.addActionListener(e -> dispose());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        tombol.add(cetak);
        tombol.add(tutup);
        add(tombol, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(pemilik);
    }

    static String rupiah(BigDecimal nilai) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"));
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return "Rp " + format.format(nilai);
    }

    private String buatNota(Transaksi transaksi, Pelanggan pelanggan, List<ItemTransaksi> daftar) {
        // Waktu, estimasi, dan total berasal dari transaksi yang sudah disimpan.
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        StringBuilder teks = new StringBuilder("NOTA LAUNDRY\n");
        teks.append(transaksi.getKodeTransaksi()).append("\n\n");
        teks.append("Pelanggan  ").append(pelanggan.getNama()).append("\n");
        teks.append("Nomor HP   ").append(pelanggan.getNoHp()).append("\n");
        teks.append("Masuk      ").append(transaksi.getTanggalMasuk().format(format)).append("\n");
        teks.append("Estimasi   ").append(transaksi.getEstimasiSelesai().format(format)).append("\n");
        teks.append("Status     ").append(transaksi.getStatus()).append("\n");
        teks.append("------------------------------------------\n");
        for (ItemTransaksi item : daftar) {
            teks.append(item.getLayanan().getNamaLayanan()).append("\n");
            teks.append(item.getKuantitas().toPlainString().replace('.', ',')).append(" ")
                    .append(item.getLayanan().getSatuan()).append(" x ")
                    .append(rupiah(item.getHargaSatuan())).append(" = ")
                    .append(rupiah(item.getSubtotal())).append("\n");
        }
        teks.append("------------------------------------------\n");
        teks.append("TOTAL      ").append(rupiah(transaksi.getTotalHarga()));
        return teks.toString();
    }
}

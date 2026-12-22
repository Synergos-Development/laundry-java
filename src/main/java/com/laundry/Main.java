package com.laundry;

import com.laundry.util.KoneksiDB;
import com.laundry.ui.LoginFrame;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        if (args.length == 0 || !args[0].equals("--cek-db")) {
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            return;
        }

        // Uji koneksi tanpa mengubah data. Semua sumber daya ditutup otomatis.
        try (Connection connection = KoneksiDB.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT 1");
             ResultSet result = statement.executeQuery()) {

            if (!result.next() || result.getInt(1) != 1) {
                throw new SQLException("Hasil SELECT 1 tidak sesuai.");
            }
            System.out.println("Koneksi database berhasil. SELECT 1 menghasilkan 1.");
        }
    }
}

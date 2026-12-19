package com.laundry;

import com.laundry.config.DatabaseConnection;
import com.laundry.view.LoginFrame;
import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) throws IOException, SQLException {
        if (args.length == 0 || !args[0].equals("--cek-db")) {
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            return;
        }

        // Uji koneksi tanpa mengubah data. Semua sumber daya ditutup otomatis.
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT 1")) {

            if (!result.next() || result.getInt(1) != 1) {
                throw new SQLException("Hasil SELECT 1 tidak sesuai.");
            }
            System.out.println("Koneksi database berhasil. SELECT 1 menghasilkan 1.");
        }
    }
}

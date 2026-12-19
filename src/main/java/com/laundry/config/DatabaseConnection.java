package com.laundry.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    public static Connection getConnection() throws IOException, SQLException {
        // Baca konfigurasi dari folder utama proyek.
        Properties config = new Properties();
        try (Reader file = Files.newBufferedReader(Path.of("db.properties"))) {
            config.load(file);
        }

        String url = config.getProperty("db.url");
        String user = config.getProperty("db.user");
        String password = config.getProperty("db.password");

        return DriverManager.getConnection(url, user, password);
    }
}

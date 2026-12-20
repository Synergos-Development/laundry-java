package com.laundry.dao;

import com.laundry.config.DatabaseConnection;
import com.laundry.model.User;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {
    public User findByUsername(String username) throws IOException, SQLException {
        String sql = "SELECT id, nama, username, password, role FROM users WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                return new User(
                        result.getInt("id"),
                        result.getString("nama"),
                        result.getString("username"),
                        result.getString("password"),
                        result.getString("role")
                );
            }
        }
    }
}

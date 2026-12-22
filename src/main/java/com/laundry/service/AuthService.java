package com.laundry.service;

import com.laundry.dao.UserDAO;
import com.laundry.dao.UserDAOImpl;
import com.laundry.model.User;
import java.io.IOException;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {
    private final UserDAO userDAO = new UserDAOImpl();

    public User login(String username, String password) throws IOException, SQLException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return null;
        }

        User user = userDAO.findByUsername(username);
        if (user == null) {
            return null;
        }

        // Periksa format hash yang dihasilkan jBCrypt sebelum verifikasi.
        String hash = user.getPassword();
        if (hash == null || !hash.matches("[$]2a[$][0-9]{2}[$][./A-Za-z0-9]{53}")) {
            return null;
        }

        try {
            if (!BCrypt.checkpw(password, hash)) {
                return null;
            }
        } catch (IllegalArgumentException e) {
            // jBCrypt menolak hash dengan jumlah putaran yang tidak valid.
            return null;
        }

        // Pemanggil hanya membutuhkan identitas pengguna.
        user.setPassword(null);
        return user;
    }
}

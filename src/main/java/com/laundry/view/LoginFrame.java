package com.laundry.view;

import com.laundry.model.User;
import com.laundry.service.AuthService;
import java.awt.*;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private final AuthService auth = new AuthService();
    private final JTextField username = new JTextField(24);
    private final JPasswordField password = new JPasswordField(24);
    private final JButton masuk = Theme.button("Masuk");

    public LoginFrame() {
        super("Laundry | Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel judul = new JPanel(new GridLayout(2, 1, 0, 4));
        judul.setBackground(Theme.NAV);
        judul.setBorder(BorderFactory.createEmptyBorder(24, 30, 18, 30));
        JLabel nama = Theme.heading("Sistem Laundry");
        nama.setForeground(Color.WHITE);
        JLabel petunjuk = new JLabel("Masuk dengan akun petugas");
        petunjuk.setForeground(new Color(205, 227, 235));
        judul.add(nama);
        judul.add(petunjuk);

        JPanel input = new JPanel(new GridLayout(2, 1, 0, 16));
        input.setBackground(Color.WHITE);
        input.add(TampilanMaster.buatInput("Username", username));
        input.add(TampilanMaster.buatInput("Password", password));
        JPanel form = new JPanel(new BorderLayout(0, 22));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(22, 30, 30, 30));
        form.add(input, BorderLayout.CENTER);
        form.add(masuk, BorderLayout.SOUTH);
        add(judul, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        masuk.addActionListener(e -> login());
        getRootPane().setDefaultButton(masuk);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void login() {
        String nama = username.getText().strip();
        char[] sandi = password.getPassword();
        password.setText("");
        if (nama.isEmpty() || sandi.length == 0) {
            Arrays.fill(sandi, '\0');
            JOptionPane.showMessageDialog(this, "Isi username dan password.");
            return;
        }

        // Verifikasi BCrypt dan koneksi database berjalan di luar thread tampilan.
        masuk.setEnabled(false);
        masuk.setText("Memeriksa akun...");
        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                try {
                    return auth.login(nama, new String(sandi));
                } finally {
                    Arrays.fill(sandi, '\0');
                }
            }

            @Override
            protected void done() {
                masuk.setEnabled(true);
                masuk.setText("Masuk");
                try {
                    User user = get();
                    if (user == null) {
                        JOptionPane.showMessageDialog(LoginFrame.this, "Username atau password salah.",
                                "Login gagal", JOptionPane.WARNING_MESSAGE);
                        password.requestFocusInWindow();
                        return;
                    }
                    new MainFrame(user).setVisible(true);
                    dispose();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(LoginFrame.this, "Periksa koneksi dan konfigurasi database.",
                            "Login gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}

package service;

import dao.userDao;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;
import model.user;

public class authService {

    private final userDao userDao = new userDao();

    public void register(String nama, String email, String passwordPlain) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama wajib diisi!");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email wajib diisi!");
        }

        // validasi email sederhana
        if (!Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$").matcher(email.trim()).matches()) {
            throw new IllegalArgumentException("Format email tidak valid!");
        }

        if (passwordPlain == null || passwordPlain.length() < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter!");
        }

        if (userDao.isEmailTerdaftar(email.trim())) {
            throw new IllegalArgumentException("Email sudah terdaftar!");
        }

        user u = new user();
        u.setNama(nama.trim());
        u.setEmail(email.trim());
        u.setPassword(sha256(passwordPlain)); // simpan hash
        u.setRole("user");
        u.setSaldo(0);

        boolean ok = userDao.insert(u);
        if (!ok) {
            throw new RuntimeException("Registrasi gagal (insert tidak masuk).");
        }
    }

    private String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("Gagal hash password: " + e.getMessage(), e);
        }
    }

    public model.user login(String email, String passwordPlain) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email wajib diisi!");
        }
        if (passwordPlain == null || passwordPlain.isEmpty()) {
            throw new IllegalArgumentException("Password wajib diisi!");
        }

        String hash = sha256(passwordPlain);
        model.user u = userDao.loginByEmailAndPasswordHash(email.trim(), hash);

        if (u == null) {
            throw new IllegalArgumentException("Email atau password salah!");
        }
        return u;
    }
}

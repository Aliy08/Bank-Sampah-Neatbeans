package dao;

import config.koneksi;
import model.user;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class userDao {

    // ====== REGISTER ======
    public boolean isEmailTerdaftar(String email) {
        String sql = "SELECT 1 FROM users WHERE email = ? LIMIT 1";
        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            throw new RuntimeException("Gagal cek email: " + e.getMessage(), e);
        }
    }

    public boolean insert(user u) {
        String sql = "INSERT INTO users (nama, email, password, role, saldo) VALUES (?,?,?,?,?)";
        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, u.getNama());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getRole());
            ps.setDouble(5, u.getSaldo());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            throw new RuntimeException("Gagal register user: " + e.getMessage(), e);
        }
    }

    // ====== LOGIN ======
    public user loginByEmailAndPasswordHash(String email, String passwordHash) {
        String sql = "SELECT id, nama, email, password, role, saldo, last_login "
                + "FROM users WHERE email = ? AND password = ? LIMIT 1";

        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, passwordHash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    user u = new user();
                    u.setId(rs.getInt("id"));
                    u.setNama(rs.getString("nama"));
                    u.setEmail(rs.getString("email"));
                    u.setPassword(rs.getString("password"));
                    u.setRole(rs.getString("role"));
                    u.setSaldo(rs.getDouble("saldo"));

                    // update last_login setelah login sukses
                    updateLastLogin(u.getId());

                    return u;
                }
                return null;
            }

        } catch (Exception e) {
            throw new RuntimeException("Gagal login: " + e.getMessage(), e);
        }
    }

    public void updateLastLogin(int userId) {
        String sql = "UPDATE users SET last_login = NOW() WHERE id = ?";
        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.executeUpdate();

        } catch (Exception e) {
            // jangan bikin login gagal hanya karena last_login gagal
            System.out.println("Gagal update last_login: " + e.getMessage());
        }
    }

    // ====== ADMIN: LIST USER + STAT ======
    // return per baris: {id, nama, email, role, saldo, last_login, total_transaksi, total_kg, pengirim_terakhir}
    public List<Object[]> getUsersForAdmin(String keyword) throws SQLException {
        List<Object[]> rows = new ArrayList<>();

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();

        String sql
                = "SELECT "
                + " u.id, u.nama, u.email, u.role, u.saldo, u.last_login, "
                + " (SELECT COUNT(*) FROM transaksi t WHERE t.user_id = u.id) AS total_transaksi, "
                + " (SELECT IFNULL(SUM(t.berat),0) FROM transaksi t WHERE t.user_id = u.id) AS total_kg, "
                + " (SELECT t2.nama_user FROM transaksi t2 WHERE t2.user_id = u.id ORDER BY t2.tanggal DESC LIMIT 1) AS pengirim_terakhir "
                + "FROM users u "
                + (hasKeyword ? "WHERE u.nama LIKE ? OR u.email LIKE ? " : "")
                + "ORDER BY u.last_login DESC, u.id DESC";

        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql)) {

            if (hasKeyword) {
                String k = "%" + keyword.trim() + "%";
                ps.setString(1, k);
                ps.setString(2, k);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getDouble("saldo"),
                        rs.getTimestamp("last_login"),
                        rs.getInt("total_transaksi"),
                        rs.getDouble("total_kg"),
                        rs.getString("pengirim_terakhir")
                    });
                }
            }
        }

        return rows;
    }

    // ====== ADMIN: HAPUS USER (CASCADE MANUAL) ======
    // Menghapus transaksi user dan usernya. (Tambah tabel lain kalau ada relasi lain)
    public boolean deleteUserCascade(int userId) throws SQLException {
        String delTransaksi = "DELETE FROM transaksi WHERE user_id=?";
        String delPenarikan = "DELETE FROM penarikan_saldo WHERE user_id=?"; // kalau tabel ini ada
        String delUser = "DELETE FROM users WHERE id=?";

        try (Connection c = koneksi.configDB()) {
            c.setAutoCommit(false);
            try {
                // transaksi
                try (PreparedStatement ps = c.prepareStatement(delTransaksi)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }

                // penarikan (kalau tabel ada, kalau belum ada akan error -> boleh kamu hapus blok ini)
                try (PreparedStatement ps = c.prepareStatement(delPenarikan)) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                } catch (SQLException ignored) {
                    // jika tabel penarikan_saldo belum ada, abaikan
                }

                // user
                int affected;
                try (PreparedStatement ps = c.prepareStatement(delUser)) {
                    ps.setInt(1, userId);
                    affected = ps.executeUpdate();
                }

                c.commit();
                return affected > 0;

            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}

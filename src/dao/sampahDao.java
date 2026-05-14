package dao;

import config.koneksi;
import model.jenisSampah;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class sampahDao {

    private String getStringSafe(ResultSet rs, String col) {
        try {
            return rs.getString(col);
        } catch (SQLException e) {
            return null;
        }
    }

    public List<jenisSampah> findAll() throws SQLException {
        List<jenisSampah> list = new ArrayList<>();

        String sql
                = "SELECT js.id, js.nama_sampah, js.kategori_id, js.harga_per_kg, "
                + "       ks.nama_kategori AS kategori_nama "
                + "FROM jenis_sampah js "
                + "LEFT JOIN kategori_sampah ks ON ks.id = js.kategori_id "
                + "ORDER BY js.id DESC";

        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                jenisSampah js = new jenisSampah();
                js.setId(rs.getInt("id"));
                js.setNamaSampah(rs.getString("nama_sampah"));
                js.setKategoriId(rs.getInt("kategori_id"));
                js.setHargaPerKg(rs.getDouble("harga_per_kg"));
                js.setKategoriNama(getStringSafe(rs, "kategori_nama"));
                list.add(js);
            }
        }
        return list;
    }

    public List<jenisSampah> findByKategoriId(int kategoriId) throws SQLException {
        List<jenisSampah> list = new ArrayList<>();

        String sql
                = "SELECT id, nama_sampah, kategori_id, harga_per_kg "
                + "FROM jenis_sampah "
                + "WHERE kategori_id=? "
                + "ORDER BY nama_sampah ASC";

        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, kategoriId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jenisSampah js = new jenisSampah();
                    js.setId(rs.getInt("id"));
                    js.setNamaSampah(rs.getString("nama_sampah"));
                    js.setKategoriId(rs.getInt("kategori_id"));
                    js.setHargaPerKg(rs.getDouble("harga_per_kg"));
                    js.setKategoriNama(null);
                    list.add(js);
                }
            }
        }
        return list;
    }

    public boolean insert(jenisSampah js) throws SQLException {
        String sql = "INSERT INTO jenis_sampah (nama_sampah, kategori_id, harga_per_kg) VALUES (?,?,?)";

        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, js.getNamaSampah());
            ps.setInt(2, js.getKategoriId());
            ps.setDouble(3, js.getHargaPerKg());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean update(jenisSampah js) throws SQLException {
        String sql = "UPDATE jenis_sampah SET nama_sampah=?, kategori_id=?, harga_per_kg=? WHERE id=?";

        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, js.getNamaSampah());
            ps.setInt(2, js.getKategoriId());
            ps.setDouble(3, js.getHargaPerKg());
            ps.setInt(4, js.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM jenis_sampah WHERE id=?";

        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public double getHargaById(int id) throws SQLException {
        String sql = "SELECT harga_per_kg FROM jenis_sampah WHERE id=?";

        try (Connection c = koneksi.configDB(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("harga_per_kg");
                }
            }
        }
        return 0;
    }
}

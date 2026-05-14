package view.panel;

import dao.sampahDao;
import model.jenisSampah;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import config.koneksi;

import utils.Sessions;
import model.user;

public class nonOrganicPanel extends javax.swing.JPanel {

    private static final int KATEGORI_NON_ORGANIC_ID = 2;

    private final sampahDao dao = new sampahDao();
    private final riwayatPanel riwayat;

    private JTextField txtNama, txtHarga, txtJumlah, txtTotal;
    private JComboBox<jenisSampah> comboJenis;
    private JButton btnSimpan, btnRefreshJenis;

    public nonOrganicPanel(riwayatPanel r) {
        this.riwayat = r;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Input Sampah Non Organik");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(7, 2, 15, 15));
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        form.setBackground(Color.WHITE);

        txtNama = new JTextField();

        comboJenis = new JComboBox<>();
        btnRefreshJenis = new JButton("Refresh Jenis");

        txtHarga = new JTextField();
        txtHarga.setEditable(false);

        txtJumlah = new JTextField();

        txtTotal = new JTextField();
        txtTotal.setEditable(false);

        btnSimpan = new JButton("Simpan");

        // event
        btnRefreshJenis.addActionListener(e -> {
            loadJenisFromDB();
            setHargaFromSelected();
            hitungTotal();
        });

        comboJenis.addActionListener(e -> {
            setHargaFromSelected();
            hitungTotal();
        });

        txtJumlah.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                hitungTotal();
            }
        });

        btnSimpan.addActionListener(e -> simpanData());

        // layout form
        form.add(new JLabel("Nama Pengirim"));
        form.add(txtNama);

        form.add(new JLabel("Jenis Sampah"));
        form.add(comboJenis);

        form.add(new JLabel(""));
        form.add(btnRefreshJenis);

        form.add(new JLabel("Harga / Kg"));
        form.add(txtHarga);

        form.add(new JLabel("Jumlah (Kg)"));
        form.add(txtJumlah);

        form.add(new JLabel("Total Harga"));
        form.add(txtTotal);

        form.add(new JLabel(""));
        form.add(btnSimpan);

        add(form, BorderLayout.CENTER);

        // load awal
        loadJenisFromDB();
        setHargaFromSelected();
        hitungTotal();
    }

    private void loadJenisFromDB() {
        try {
            comboJenis.removeAllItems();
            List<jenisSampah> list = dao.findByKategoriId(KATEGORI_NON_ORGANIC_ID);

            for (jenisSampah item : list) {
                comboJenis.addItem(item);
            }

            if (comboJenis.getItemCount() == 0) {
                txtHarga.setText("0");
                JOptionPane.showMessageDialog(this,
                        "Belum ada Jenis Sampah NON ORGANIC di Admin.\nTambahkan dulu di Admin > Sampah.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal load jenis sampah: " + ex.getMessage());
        }
    }

    private void setHargaFromSelected() {
        jenisSampah selected = (jenisSampah) comboJenis.getSelectedItem();
        if (selected == null) {
            txtHarga.setText("0");
            return;
        }

        try {

            double harga = dao.getHargaById(selected.getId());
            txtHarga.setText(String.valueOf(harga));
        } catch (Exception e) {

            txtHarga.setText(String.valueOf(selected.getHargaPerKg()));
        }
    }

    private void hitungTotal() {
        try {
            double harga = parseNumber(txtHarga.getText());
            double jumlah = parseNumber(txtJumlah.getText());
            txtTotal.setText(String.valueOf(harga * jumlah));
        } catch (Exception e) {
            txtTotal.setText("0");
        }
    }

    private void simpanData() {
        String namaPengirim = txtNama.getText().trim();
        if (namaPengirim.isEmpty() || txtJumlah.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi data dulu!");
            return;
        }

        jenisSampah selected = (jenisSampah) comboJenis.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Jenis sampah belum tersedia. Tambahkan dari admin dulu.");
            return;
        }

        setHargaFromSelected();
        hitungTotal();

        double berat = parseNumber(txtJumlah.getText());
        double harga = parseNumber(txtHarga.getText());
        double total = parseNumber(txtTotal.getText());

        model.user u = utils.Sessions.get();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "Session login tidak ditemukan. Silakan login ulang.");
            return;
        }
        int userId = u.getId();

        Connection conn = null;
        try {
            conn = koneksi.configDB();
            conn.setAutoCommit(false);

            String sqlT = "INSERT INTO transaksi (user_id, nama_user, jenis, kategori, berat, harga, total) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlT)) {
                ps.setInt(1, userId);
                ps.setString(2, namaPengirim);
                ps.setString(3, selected.getNamaSampah());
                ps.setString(4, "Non Organic");
                ps.setDouble(5, berat);
                ps.setDouble(6, harga);
                ps.setDouble(7, total);
                ps.executeUpdate();
            }

            String sqlU = "UPDATE users SET saldo = saldo + ? WHERE id = ?";
            try (PreparedStatement psU = conn.prepareStatement(sqlU)) {
                psU.setDouble(1, total);
                psU.setInt(2, userId);
                psU.executeUpdate();
            }

            conn.commit();

            JOptionPane.showMessageDialog(this, "Berhasil disimpan!");
            if (riwayat != null) {
                riwayat.loadData();
            }

            if (getParent() != null && getParent().getLayout() instanceof CardLayout) {
                CardLayout cl = (CardLayout) getParent().getLayout();
                cl.show(getParent(), "riwayat");
            }

            txtNama.setText("");
            txtJumlah.setText("");
            txtTotal.setText("");

        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (Exception ignored) {
            }
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal simpan: " + e.getMessage());
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true);
                }
            } catch (Exception ignored) {
            }
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (Exception ignored) {
            }

        }
    }

    private double parseNumber(String s) {
        String raw = s.trim()
                .replace("Rp", "")
                .replace(" ", "")
                .replace(".", "")
                .replace(",", ".");
        if (raw.isEmpty()) {
            return 0;
        }
        return Double.parseDouble(raw);
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}

package view.admin;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import config.koneksi;
import java.text.DecimalFormat;

public class adminDashboardPanel extends javax.swing.JPanel {

    private JLabel lblTotalTransaksi;
    private JLabel lblTotalSampah;
    private JLabel lblTotalSaldo;
    private JTable table;

    public adminDashboardPanel() {
        initComponents();

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ===== TOP CARD =====
        JPanel topPanel = new JPanel(new GridLayout(1, 3, 15, 15));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        topPanel.setBackground(Color.WHITE);

        lblTotalTransaksi = new JLabel("0");
        lblTotalSampah = new JLabel("0 Kg");
        lblTotalSaldo = new JLabel("Rp 0");

        topPanel.add(createCard("Total Transaksi", lblTotalTransaksi));
        topPanel.add(createCard("Total Sampah", lblTotalSampah));
        topPanel.add(createCard("Total Saldo", lblTotalSaldo));

        add(topPanel, BorderLayout.NORTH);

        // ===== TABLE =====
        table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Transaksi Terbaru"));

        add(scroll, BorderLayout.CENTER);

        // LOAD DATA
        loadDashboard();
        loadTable();
    }

    // ===== CARD DESIGN =====
    private JPanel createCard(String title, JLabel value) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(new Color(245, 245, 245));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        value.setFont(new Font("Segoe UI", Font.BOLD, 22));
        value.setForeground(new Color(33, 150, 243));

        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);

        return panel;
    }

    // ===== LOAD DATA CARD =====
    private void loadDashboard() {
        try {
            Connection conn = koneksi.configDB();

            // total transaksi
            String q1 = "SELECT COUNT(*) as total FROM transaksi";
            ResultSet r1 = conn.createStatement().executeQuery(q1);
            if (r1.next()) {
                lblTotalTransaksi.setText(r1.getString("total"));
            }

            // total sampah
            String q2 = "SELECT SUM(berat) as total FROM transaksi";
            ResultSet r2 = conn.createStatement().executeQuery(q2);
            if (r2.next()) {
                lblTotalSampah.setText(r2.getDouble("total") + " Kg");
            }

            // total saldo
            String q3 = "SELECT SUM(total) as total FROM transaksi";
            ResultSet r3 = conn.createStatement().executeQuery(q3);
            if (r3.next()) {
                double saldo = r3.getDouble("total");

                DecimalFormat df = new DecimalFormat("#,###");

                lblTotalSaldo.setText("Rp " + df.format(saldo));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== LOAD TABLE =====
    private void loadTable() {
        try {
            Connection conn = koneksi.configDB();

            String sql = "SELECT * FROM transaksi ORDER BY tanggal DESC LIMIT 5";
            ResultSet rs = conn.createStatement().executeQuery(sql);

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Nama");
            model.addColumn("Jenis");
            model.addColumn("Kategori");
            model.addColumn("Berat");
            model.addColumn("Total");
            model.addColumn("Tanggal");

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("nama_user"),
                    rs.getString("jenis"),
                    rs.getString("kategori"),
                    rs.getDouble("berat"),
                    rs.getDouble("total"),
                    rs.getTimestamp("tanggal")
                });
            }

            table.setModel(model);

        } catch (Exception e) {
            e.printStackTrace();
        }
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

package view.panel;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import config.koneksi;

public class dashboardPanel extends javax.swing.JPanel {

    private JTable tableRingkasan;
    private JLabel lblSaldo;
    private JLabel lblTotalSampah;

    public dashboardPanel() {
        initComponents();
        setupUI();
        loadRingkasan();
        loadSummaryCard();
    }

    private void setupUI() {
        removeAll();
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ===== TOP PANEL =====
        JPanel topPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        topPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        topPanel.setBackground(Color.WHITE);

        lblSaldo = new JLabel("Rp 0");
        lblTotalSampah = new JLabel("0 Kg");

        topPanel.add(createCard("Saldo", lblSaldo));
        topPanel.add(createCard("Total Sampah", lblTotalSampah));

        add(topPanel, BorderLayout.NORTH);

        // ===== TABEL RINGKASAN =====
        tableRingkasan = new JTable();
        JScrollPane scroll = new JScrollPane(tableRingkasan);

        JPanel panelRingkasan = new JPanel(new BorderLayout());
        panelRingkasan.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        panelRingkasan.setBackground(Color.WHITE);

        JLabel title = new JLabel("Ringkasan Sampah");
        title.setFont(new Font("Arial", Font.BOLD, 16));

        panelRingkasan.add(title, BorderLayout.NORTH);
        panelRingkasan.add(scroll, BorderLayout.CENTER);

        add(panelRingkasan, BorderLayout.CENTER);
    }

    private JPanel createCard(String title, JLabel valueLabel) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 248, 240));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));

        valueLabel.setFont(new Font("Arial Black", Font.BOLD, 18));

        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);

        return panel;
    }

    private void loadRingkasan() {
        try (Connection conn = koneksi.configDB()) {

            String sql
                    = "SELECT "
                    + "  CASE "
                    + "    WHEN LOWER(REPLACE(REPLACE(kategori,' ',''),'-','')) = 'organik' THEN 'Organik' "
                    + "    WHEN LOWER(REPLACE(REPLACE(kategori,' ',''),'-','')) = 'nonorganik' THEN 'Non Organik' "
                    + "    ELSE kategori "
                    + "  END AS kategori_view, "
                    + "  IFNULL(SUM(berat),0) AS total_berat "
                    + "FROM transaksi "
                    + "GROUP BY kategori_view "
                    + "ORDER BY kategori_view ASC";

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Jenis Sampah");
            model.addColumn("Total (Kg)");

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("kategori_view"),
                    rs.getDouble("total_berat") + " Kg"
                });
            }

            tableRingkasan.setModel(model);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadSummaryCard() {
        try {
            Connection conn = koneksi.configDB();

            String sql = "SELECT SUM(berat) as total_kg, SUM(total) as total_saldo FROM transaksi";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double totalKg = rs.getDouble("total_kg");
                double totalSaldo = rs.getDouble("total_saldo");

                lblTotalSampah.setText(totalKg + " Kg");
                DecimalFormatSymbols idSym = new DecimalFormatSymbols(new Locale("id", "ID"));
                idSym.setGroupingSeparator('.');
                idSym.setDecimalSeparator(',');
                DecimalFormat rupiahFmt = new DecimalFormat("#,##0", idSym);

                lblSaldo.setText("Rp " + rupiahFmt.format(totalSaldo));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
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

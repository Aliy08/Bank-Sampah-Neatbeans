package view.panel;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import config.koneksi;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class penarikanPanel extends javax.swing.JPanel {

    private JLabel lblSaldo;
    private JLabel lblOrganik;
    private JLabel lblNonOrganik;

    public penarikanPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        //judul
        JLabel title = new JLabel("Saldo Saya");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 20));
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JPanel saldoCard = new JPanel();
        saldoCard.setLayout(new BorderLayout());
        saldoCard.setBackground(new Color(232, 245, 233));
        saldoCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblText = new JLabel("Total Saldo");
        lblText.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        lblSaldo = new JLabel("Rp 0");
        lblSaldo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblSaldo.setForeground(new Color(46, 125, 50));

        saldoCard.add(lblText, BorderLayout.NORTH);
        saldoCard.add(lblSaldo, BorderLayout.CENTER);

        JPanel infoBox = new JPanel();
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setBackground(new Color(250, 250, 250));
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel infoTitle = new JLabel("Sumber Saldo");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel info1 = new JLabel("✔ Setoran sampah organik");
        JLabel info2 = new JLabel("✔ Setoran sampah non-organik");

        infoBox.add(infoTitle);
        infoBox.add(Box.createVerticalStrut(5));
        infoBox.add(info1);
        infoBox.add(info2);

        JPanel ringkasan = new JPanel(new GridLayout(1, 2, 15, 15));
        ringkasan.setBackground(Color.WHITE);

        ringkasan.add(createMiniCardPanel("Organik (Kg)", new Color(200, 230, 201), true));
        ringkasan.add(createMiniCardPanel("Non Organik (Kg)", new Color(187, 222, 251), false));

        content.add(saldoCard);
        content.add(Box.createVerticalStrut(15));
        content.add(infoBox);
        content.add(Box.createVerticalStrut(15));
        content.add(ringkasan);

        add(content, BorderLayout.CENTER);

        loadData();
    }

    private JLabel createMiniCard(String title, Color bg) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bg);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel lblValue = new JLabel("0");
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 18));

        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(lblValue, BorderLayout.CENTER);

        return lblValue;
    }

    public void loadData() {
        DecimalFormatSymbols idSym = new DecimalFormatSymbols(new Locale("id", "ID"));
        idSym.setGroupingSeparator('.');
        idSym.setDecimalSeparator(',');
        DecimalFormat rupiahFmt = new DecimalFormat("#,##0", idSym);
        DecimalFormat kgFmt = new DecimalFormat("#,##0.##", idSym);

        String sql
                = "SELECT "
                + "  IFNULL(SUM(total),0) AS saldo, "
                + "  IFNULL(SUM(CASE "
                + "       WHEN LOWER(REPLACE(REPLACE(kategori,' ',''),'-',''))='organik' THEN berat "
                + "       ELSE 0 END),0) AS organik_kg, "
                + "  IFNULL(SUM(CASE "
                + "       WHEN LOWER(REPLACE(REPLACE(kategori,' ',''),'-',''))='nonorganik' THEN berat "
                + "       ELSE 0 END),0) AS non_kg "
                + "FROM transaksi";

        try (Connection conn = koneksi.configDB(); PreparedStatement ps = conn.prepareStatement(sql)) {

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double saldo = rs.getDouble("saldo");
                    double orgKg = rs.getDouble("organik_kg");
                    double nonKg = rs.getDouble("non_kg");

                    lblSaldo.setText("Rp " + rupiahFmt.format(saldo));
                    lblOrganik.setText(kgFmt.format(orgKg) + " Kg");
                    lblNonOrganik.setText(kgFmt.format(nonKg) + " Kg");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal load saldo: " + e.getMessage());
        }
    }

    private JPanel createMiniCardPanel(String title, Color bg, boolean isOrganik) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bg);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel lblValue = new JLabel("0 Kg");
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 18));

        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(lblValue, BorderLayout.CENTER);

        if (isOrganik) {
            lblOrganik = lblValue;
        } else {
            lblNonOrganik = lblValue;
        }

        return panel;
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

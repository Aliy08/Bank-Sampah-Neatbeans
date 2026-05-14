package view.panel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import config.koneksi;

// IMPORT PDF (iText)
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;

public class riwayatPanel extends javax.swing.JPanel {

    private JTable table;
    private JButton btnCetak;

    public riwayatPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ===== TITLE =====
        JLabel title = new JLabel("Riwayat Sampah");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        add(title, BorderLayout.NORTH);

        // ===== TABLE =====
        table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // ===== BUTTON =====
        btnCetak = new JButton("Cetak PDF");
        btnCetak.setBackground(new Color(76, 175, 80));
        btnCetak.setForeground(Color.WHITE);
        btnCetak.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCetak.setPreferredSize(new Dimension(150, 40));

        JPanel bottom = new JPanel();
        bottom.setBackground(Color.WHITE);
        bottom.add(btnCetak);

        add(bottom, BorderLayout.SOUTH);

        // ===== EVENT BUTTON =====
        btnCetak.addActionListener(e -> cetakData());

        // LOAD DATA AWAL
        loadData();
    }

    // ===== LOAD DATA =====
    public void loadData() {
        try {
            Connection conn = koneksi.configDB();
            String sql = "SELECT * FROM transaksi ORDER BY tanggal DESC";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("ID");
            model.addColumn("Nama");
            model.addColumn("Jenis");
            model.addColumn("Kategori");
            model.addColumn("Berat");
            model.addColumn("Harga");
            model.addColumn("Total");
            model.addColumn("Tanggal");

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("nama_user"),
                    rs.getString("jenis"),
                    rs.getString("kategori"),
                    rs.getDouble("berat"),
                    rs.getDouble("harga"),
                    rs.getDouble("total"),
                    rs.getTimestamp("tanggal")
                });
            }

            table.setModel(model);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load data!");
            e.printStackTrace();
        }
    }

    // ===== AMBIL DATA DARI TABEL =====
    private void cetakData() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data dulu!");
            return;
        }

        String nama = table.getValueAt(row, 1).toString();
        String jenis = table.getValueAt(row, 2).toString();
        String kategori = table.getValueAt(row, 3).toString();
        double berat = Double.parseDouble(table.getValueAt(row, 4).toString());
        double harga = Double.parseDouble(table.getValueAt(row, 5).toString());
        double total = Double.parseDouble(table.getValueAt(row, 6).toString());

        cetakPDF(nama, jenis, kategori, berat, harga, total);
    }

    // ===== CETAK PDF =====
    private void cetakPDF(String nama, String jenis, String kategori,
            double berat, double harga, double total) {

        try {
            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream("struk.pdf"));
            doc.open();

            doc.add(new Paragraph("=== STRUK BANK SAMPAH ===\n"));
            doc.add(new Paragraph("Nama        : " + nama));
            doc.add(new Paragraph("Jenis       : " + jenis));
            doc.add(new Paragraph("Kategori    : " + kategori));
            doc.add(new Paragraph("Berat       : " + berat + " Kg"));
            doc.add(new Paragraph("Harga/Kg    : Rp " + harga));
            doc.add(new Paragraph("Total       : Rp " + total));
            doc.add(new Paragraph("\n-----------------------------"));
            doc.add(new Paragraph("Terima kasih telah menjaga lingkungan!"));

            doc.close();

            JOptionPane.showMessageDialog(this, "Struk PDF berhasil dibuat!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membuat PDF!");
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

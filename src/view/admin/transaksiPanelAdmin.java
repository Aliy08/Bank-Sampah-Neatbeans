package view.admin;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import config.koneksi;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;

public class transaksiPanelAdmin extends javax.swing.JPanel {

    private JTable table;
    private DefaultTableModel model;

    public transaksiPanelAdmin() {
        initComponents();
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ===== HEADER =====
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel title = new JLabel("Manajemen Transaksi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));

        header.add(title, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // ===== TABLE =====
        model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Nama");
        model.addColumn("Jenis");
        model.addColumn("Kategori");
        model.addColumn("Berat");
        model.addColumn("Harga");
        model.addColumn("Total");
        model.addColumn("Tanggal");

        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        add(scroll, BorderLayout.CENTER);

        // ===== BUTTON AREA =====
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);

        JButton btnRefresh = new JButton("Refresh");
        JButton btnCetak = new JButton("Cetak PDF");

        styleButton(btnRefresh, new Color(33, 150, 243));
        styleButton(btnCetak, new Color(76, 175, 80));

        bottom.add(btnRefresh);
        bottom.add(btnCetak);

        add(bottom, BorderLayout.SOUTH);

        // ===== ACTION =====
        btnRefresh.addActionListener(e -> loadData());
        btnCetak.addActionListener(e -> cetakPDF());

        // LOAD DATA
        loadData();
    }

    // ===== STYLE BUTTON =====
    private void styleButton(JButton btn, Color color) {
        btn.setFocusPainted(false);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setPreferredSize(new Dimension(120, 35));
    }

    // ===== LOAD DATA =====
    private void loadData() {
        model.setRowCount(0);

        try {
            Connection conn = koneksi.configDB();
            String sql = "SELECT * FROM transaksi ORDER BY tanggal DESC";
            ResultSet rs = conn.createStatement().executeQuery(sql);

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

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== CETAK PDF =====
    private void cetakPDF() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data dulu!");
            return;
        }

        try {
            String nama = model.getValueAt(row, 1).toString();
            String jenis = model.getValueAt(row, 2).toString();
            String kategori = model.getValueAt(row, 3).toString();
            String berat = model.getValueAt(row, 4).toString();
            String harga = model.getValueAt(row, 5).toString();
            String total = model.getValueAt(row, 6).toString();

            Document doc = new Document();
            PdfWriter.getInstance(doc, new FileOutputStream("struk_transaksi.pdf"));
            doc.open();

            doc.add(new Paragraph("=== STRUK BANK SAMPAH ===\n\n"));
            doc.add(new Paragraph("Nama        : " + nama));
            doc.add(new Paragraph("Jenis       : " + jenis));
            doc.add(new Paragraph("Kategori    : " + kategori));
            doc.add(new Paragraph("Berat       : " + berat + " Kg"));
            doc.add(new Paragraph("Harga/Kg    : Rp " + harga));
            doc.add(new Paragraph("Total       : Rp " + total));
            doc.add(new Paragraph("\n-----------------------------"));
            doc.add(new Paragraph("Terima kasih!"));

            doc.close();

            JOptionPane.showMessageDialog(this, "PDF berhasil dibuat!");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal membuat PDF!");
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

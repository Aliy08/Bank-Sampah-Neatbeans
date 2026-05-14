package view.admin;

import dao.userDao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class userPanel extends javax.swing.JPanel {

    private final userDao dao = new userDao();

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtSearch;
    private Integer selectedId = null;

    public userPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        initUI();
        loadData("");
    }

    private void initUI() {
        JLabel title = new JLabel("Cek User (Email, Last Login, Pengirim)");
        title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        header.add(title, BorderLayout.WEST);

        txtSearch = new JTextField(20);
        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnHapus = new JButton("Hapus");

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setBackground(Color.WHITE);
        right.add(new JLabel("Cari:"));
        right.add(txtSearch);
        right.add(btnCari);
        right.add(btnRefresh);
        right.add(btnHapus);

        header.add(right, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{
            "ID", "Nama", "Email", "Role", "Saldo", "Last Login", "Total Transaksi", "Total Kg", "Pengirim Terakhir"
        }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(26);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        btnCari.addActionListener(e -> loadData(txtSearch.getText()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadData("");
        });
        btnHapus.addActionListener(e -> onHapus());
    }

    private void loadData(String keyword) {
        model.setRowCount(0);
        try {
            List<Object[]> rows = dao.getUsersForAdmin(keyword);
            for (Object[] r : rows) {
                model.addRow(r);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal load user: " + ex.getMessage());
        }
    }

    private void onHapus() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih user dulu di tabel.");
            return;
        }

        int ok = JOptionPane.showConfirmDialog(
                this,
                "Hapus user ini?\nTransaksi user akan ikut terhapus.",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean sukses = dao.deleteUserCascade(selectedId);
            if (sukses) {
                JOptionPane.showMessageDialog(this, "User berhasil dihapus.");
                selectedId = null;
                loadData(txtSearch.getText());
            } else {
                JOptionPane.showMessageDialog(this, "User gagal dihapus.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage());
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

package view.admin;

import dao.sampahDao;
import model.jenisSampah;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import javax.swing.table.TableColumn;

public class sampahPanel extends javax.swing.JPanel {

    private final sampahDao dao = new sampahDao();

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtNama;
    private JComboBox<String> cmbKategori;
    private JTextField txtHarga;
    private JButton btnTambah, btnUpdate, btnHapus, btnReset;

    private Integer selectedId = null;

    public sampahPanel() {

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        initUI();
        loadData();
    }

    private void initUI() {
        // Header
        JLabel title = new JLabel("Jenis Sampah (Set Harga / Kg)");
        title.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Table (tambahkan kategori_id sebagai kolom tersembunyi biar update aman)
        model = new DefaultTableModel(new Object[]{"ID", "Nama", "KategoriID", "Kategori", "Harga/Kg"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        table.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));

        // Hide column "KategoriID" (index 2)
        TableColumn hiddenCol = table.getColumnModel().getColumn(2);
        hiddenCol.setMinWidth(0);
        hiddenCol.setMaxWidth(0);
        hiddenCol.setPreferredWidth(0);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }

            int row = table.getSelectedRow();
            if (row >= 0) {
                selectedId = Integer.parseInt(model.getValueAt(row, 0).toString());

                txtNama.setText(model.getValueAt(row, 1).toString());

                // kolom 3 adalah kategori nama ("Organic"/"Non Organic")
                String kategoriNama = model.getValueAt(row, 3).toString();
                cmbKategori.setSelectedItem(kategoriNama);

                txtHarga.setText(model.getValueAt(row, 4).toString());
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Form input
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder("Form Jenis Sampah"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 10, 6, 10);
        gc.fill = GridBagConstraints.HORIZONTAL;

        txtNama = new JTextField(20);
        cmbKategori = new JComboBox<>(new String[]{"Organic", "Non Organic"});
        txtHarga = new JTextField(20);

        gc.gridx = 0;
        gc.gridy = 0;
        form.add(new JLabel("Nama Jenis"), gc);
        gc.gridx = 1;
        gc.gridy = 0;
        form.add(txtNama, gc);

        gc.gridx = 0;
        gc.gridy = 1;
        form.add(new JLabel("Kategori"), gc);
        gc.gridx = 1;
        gc.gridy = 1;
        form.add(cmbKategori, gc);

        gc.gridx = 0;
        gc.gridy = 2;
        form.add(new JLabel("Harga / Kg"), gc);
        gc.gridx = 1;
        gc.gridy = 2;
        form.add(txtHarga, gc);

        // Buttons
        btnTambah = new JButton("Tambah");
        btnUpdate = new JButton("Update");
        btnHapus = new JButton("Hapus");
        btnReset = new JButton("Reset");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(btnReset);
        btnPanel.add(btnHapus);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnTambah);

        JPanel south = new JPanel(new BorderLayout());
        south.setBackground(Color.WHITE);
        south.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        south.add(form, BorderLayout.CENTER);
        south.add(btnPanel, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Color.WHITE);
        center.add(scroll, BorderLayout.CENTER);
        center.add(south, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);

        // Actions
        btnTambah.addActionListener(e -> onTambah());
        btnUpdate.addActionListener(e -> onUpdate());
        btnHapus.addActionListener(e -> onHapus());
        btnReset.addActionListener(e -> resetForm());
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            List<jenisSampah> list = dao.findAll();

            for (jenisSampah js : list) {
                String kategoriNama = js.getKategoriNama();
                if (kategoriNama == null || kategoriNama.isBlank()) {
                    // fallback kalau kategori nama tidak ada (misal join gagal)
                    kategoriNama = (js.getKategoriId() == 1) ? "Organic" : "Non Organic";
                }

                model.addRow(new Object[]{
                    js.getId(),
                    js.getNamaSampah(),
                    js.getKategoriId(), // hidden
                    kategoriNama,
                    js.getHargaPerKg()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal load data: " + ex.getMessage());
        }
    }

    private void onTambah() {
        String nama = txtNama.getText().trim();
        Integer kategoriId = kategoriIdFromCombo();
        Double harga = parseHarga();

        if (nama.isEmpty() || kategoriId == null || harga == null) {
            return;
        }

        jenisSampah js = new jenisSampah();
        js.setNamaSampah(nama);
        js.setKategoriId(kategoriId);
        js.setHargaPerKg(harga);

        try {
            dao.insert(js);
            loadData();
            resetForm();
            JOptionPane.showMessageDialog(this, "Berhasil tambah jenis sampah.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal tambah: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu.");
            return;
        }

        String nama = txtNama.getText().trim();
        Integer kategoriId = kategoriIdFromCombo();
        Double harga = parseHarga();

        if (nama.isEmpty() || kategoriId == null || harga == null) {
            return;
        }

        jenisSampah js = new jenisSampah();
        js.setId(selectedId);
        js.setNamaSampah(nama);
        js.setKategoriId(kategoriId);
        js.setHargaPerKg(harga);

        try {
            dao.update(js);
            loadData();
            resetForm();
            JOptionPane.showMessageDialog(this, "Berhasil update harga/jenis.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal update: " + ex.getMessage());
        }
    }

    private void onHapus() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel dulu.");
            return;
        }

        int ok = JOptionPane.showConfirmDialog(this, "Hapus jenis sampah ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.delete(selectedId);
            loadData();
            resetForm();
            JOptionPane.showMessageDialog(this, "Berhasil hapus.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal hapus: " + ex.getMessage());
        }
    }

    private void resetForm() {
        selectedId = null;
        txtNama.setText("");
        txtHarga.setText("");
        cmbKategori.setSelectedIndex(0);
        table.clearSelection();
    }

    private Double parseHarga() {
        try {
            String raw = txtHarga.getText().trim()
                    .replace("Rp", "")
                    .replace(" ", "")
                    .replace(".", "") // hilangkan pemisah ribuan
                    .replace(",", ".");   // koma jadi titik desimal

            double harga = Double.parseDouble(raw);
            if (harga < 0) {
                JOptionPane.showMessageDialog(this, "Harga tidak boleh negatif.");
                return null;
            }
            return harga;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Harga harus angka. Contoh: 1500 atau 1500.5");
            return null;
        }
    }

    // Mapping combo -> kategori_id (ubah jika id kategori di DB kamu berbeda)
    private Integer kategoriIdFromCombo() {
        String kategori = cmbKategori.getSelectedItem().toString();
        if (kategori.equalsIgnoreCase("Organic")) {
            return 1;
        }
        if (kategori.equalsIgnoreCase("Non Organic")) {
            return 2;
        }
        return null;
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

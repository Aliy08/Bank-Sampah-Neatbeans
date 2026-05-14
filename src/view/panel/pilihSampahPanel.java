package view.panel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class pilihSampahPanel extends javax.swing.JPanel {

    private JPanel mainPanel;

    public pilihSampahPanel(JPanel panelUtama) {
        this.mainPanel = panelUtama;

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Pilih Jenis Sampah");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 20));

        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 25, 25));
        content.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        content.setBackground(Color.WHITE);

        content.add(createCard(
                "Sampah Organik",
                "Sampah mudah terurai seperti daun & sisa makanan",
                new Color(232, 245, 233),
                new Color(67, 160, 71),
                "/assets/organic.png", // ICON
                "organic"
        ));

        content.add(createCard(
                "Sampah Non Organik",
                "Sampah sulit terurai seperti plastik & kaca",
                new Color(227, 242, 253),
                new Color(30, 136, 229),
                "/assets/nonorganic.png", // ICON
                "nonorganic"
        ));

        add(content, BorderLayout.CENTER);
    }

    private JLabel loadIcon(String path, int width, int height) {
        JLabel label = new JLabel();
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource(path));
            Image img = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            label.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            System.out.println("Icon tidak ditemukan: " + path);
        }
        label.setHorizontalAlignment(JLabel.CENTER);
        return label;
    }

    private JPanel createCard(String title, String desc, Color bgColor, Color btnColor, String iconPath, String tujuan) {

        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setBackground(bgColor);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel icon = loadIcon(iconPath, 70, 70);

        JLabel lblTitle = new JLabel(title, JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(40, 40, 40));

        JLabel lblDesc = new JLabel("<html><div style='text-align:center;'>" + desc + "</div></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(90, 90, 90));

        JButton btn = new JButton("Pilih");
        btn.setFocusPainted(false);
        btn.setBackground(btnColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setPreferredSize(new Dimension(140, 40));

        btn.addActionListener(e -> pindahHalaman(tujuan));

        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                pindahHalaman(tujuan);
            }
        });

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        center.add(icon);
        center.add(Box.createVerticalStrut(10));
        center.add(lblTitle);
        center.add(Box.createVerticalStrut(8));
        center.add(lblDesc);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        bottom.add(btn);

        panel.add(center, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private void pindahHalaman(String tujuan) {
        CardLayout cl = (CardLayout) mainPanel.getLayout();
        cl.show(mainPanel, tujuan);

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

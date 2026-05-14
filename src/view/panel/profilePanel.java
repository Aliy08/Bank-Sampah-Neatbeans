package view.panel;

import javax.swing.*;
import java.awt.*;

public class profilePanel extends javax.swing.JPanel {

    public profilePanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // ===== TITLE =====
        JLabel title = new JLabel("Profil Saya");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 20));
        add(title, BorderLayout.NORTH);

        // ===== MAIN CONTENT =====
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        // ===== AVATAR =====
        JLabel avatar = new JLabel();
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/assets/profilePanel.png"));
            Image img = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
            avatar.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            System.out.println("Gambar profile tidak ditemukan");
        }

        // ===== CARD PROFILE =====
        JPanel card = new JPanel();
        card.setLayout(new GridLayout(2, 1, 10, 10));
        card.setMaximumSize(new Dimension(300, 120));
        card.setBackground(new Color(245, 245, 245));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblNama = new JLabel("Lunairo", JLabel.CENTER);
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 16));

        JLabel lblRole = new JLabel("User", JLabel.CENTER);
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblRole.setForeground(new Color(100, 100, 100));

        card.add(lblNama);
        card.add(lblRole);

        // ===== QUOTE / INFO =====
        JLabel info = new JLabel(
                "<html><center>“Menjaga lingkungan dimulai dari hal kecil 🌱”</center></html>",
                JLabel.CENTER
        );
        info.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        info.setForeground(new Color(120, 120, 120));
        info.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ===== SUSUN =====
        content.add(avatar);
        content.add(Box.createVerticalStrut(15));
        content.add(card);
        content.add(Box.createVerticalStrut(15));
        content.add(info);

        add(content, BorderLayout.CENTER);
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





package com.client.view;

import com.client.controller.LoginController;
import javax.swing.*;
import java.awt.*;

public class RegisterView extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JTextField txtEmail;
    private JButton btnRegister;
    private JButton btnBackToLogin;
    private LoginController controller;

    public RegisterView() {
        setTitle("Student Registration System - Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 550);
        setLocationRelativeTo(null);
        setResizable(false);
        this.controller = new LoginController(this);
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(40, 110, 100)); // Dark Teal/Green background
        
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(60, 40, 40, 40));
        
        JLabel lblTitle = new JLabel("Register");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        centerPanel.add(lblTitle);
        
        // Username Field
        txtUsername = new JTextField(20);
        txtUsername.setMaximumSize(new Dimension(300, 40));
        txtUsername.setBorder(BorderFactory.createTitledBorder("Username"));
        centerPanel.add(txtUsername);
        centerPanel.add(Box.createVerticalStrut(10));

        // Password Field
        txtPassword = new JPasswordField(20);
        txtPassword.setMaximumSize(new Dimension(300, 40));
        txtPassword.setBorder(BorderFactory.createTitledBorder("Password"));
        centerPanel.add(txtPassword);
        centerPanel.add(Box.createVerticalStrut(10));

        // Confirm Password Field
        txtConfirmPassword = new JPasswordField(20);
        txtConfirmPassword.setMaximumSize(new Dimension(300, 40));
        txtConfirmPassword.setBorder(BorderFactory.createTitledBorder("Confirm Password"));
        centerPanel.add(txtConfirmPassword);
        centerPanel.add(Box.createVerticalStrut(10));

        // Email Field
        txtEmail = new JTextField(20);
        txtEmail.setMaximumSize(new Dimension(300, 40));
        txtEmail.setBorder(BorderFactory.createTitledBorder("Email"));
        centerPanel.add(txtEmail);
        centerPanel.add(Box.createVerticalStrut(30));

        // Register Button
        btnRegister = new JButton("Register");
        btnRegister.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRegister.setBackground(new Color(40, 110, 100));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnRegister.setPreferredSize(new Dimension(300, 45));
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRegister.addActionListener(e -> controller.handleRegistration());
        centerPanel.add(btnRegister);
        centerPanel.add(Box.createVerticalStrut(15));
        
        // Back to Login Link
        btnBackToLogin = new JButton("Back to Login");
        btnBackToLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBackToLogin.setContentAreaFilled(false);
        btnBackToLogin.setBorderPainted(false);
        btnBackToLogin.setForeground(new Color(40, 110, 100));
        btnBackToLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBackToLogin.addActionListener(e -> controller.showLoginView());
        centerPanel.add(btnBackToLogin);

        JPanel wrapperPanel = new JPanel(new GridBagLayout());
        wrapperPanel.setBackground(new Color(40, 110, 100));
        wrapperPanel.add(centerPanel);

        getContentPane().add(wrapperPanel);
    }

    public String getUsername() {
        return txtUsername.getText();
    }

    public String getPassword() {
        return new String(txtPassword.getPassword());
    }

    public String getConfirmPassword() {
        return new String(txtConfirmPassword.getPassword());
    }

    public String getEmail() {
        return txtEmail.getText();
    }

    public void displayMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }
}

/*
 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     *
    public static void main(String args[]) {
        /* Set the Nimbus look and feel *
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         *
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(RegisterView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(RegisterView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(RegisterView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(RegisterView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form *
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new RegisterView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}*/

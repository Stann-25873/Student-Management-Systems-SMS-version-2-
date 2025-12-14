package com.client.view;

import com.client.controller.MainMenuController;
import com.client.util.SessionManager;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class MainMenuView extends JFrame {

    private JPanel cardPanel;
    private CardLayout cardLayout;
    private MainMenuController controller;
    
    // Map pour stocker et récupérer les vues (cartes)
    private Map<String, JPanel> viewMap = new HashMap<>();

    public MainMenuView() {
        setTitle("Student Registration System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Full Screen
        setMinimumSize(new Dimension(1000, 700));
        
        this.controller = new MainMenuController(this);
        initComponents();
        
        // Initialiser avec la vue du Dashboard
        controller.showView("DashboardView");
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        
        // --- 1. Top Panel (Header/Branding) ---
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(40, 110, 100)); // Dark Teal/Green background
        JLabel lblWelcome = new JLabel("Welcome, " + SessionManager.getInstance().getCurrentUser().getUsername() + " | Role: " + SessionManager.getInstance().getCurrentUser().getUserRole());
        lblWelcome.setForeground(Color.WHITE);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerPanel.add(lblWelcome);
        add(headerPanel, BorderLayout.NORTH);

        // --- 2. Side Panel (Navigation) ---
        JPanel navPanel = createNavigationPanel();
        add(navPanel, BorderLayout.WEST);

        // --- 3. Center Panel (CardLayout) ---
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        
        // --- Initialize Views (All views added to CardLayout) ---
        
        // 1. Dashboard 
        DashboardView dashboardView = new DashboardView();
        cardPanel.add(dashboardView, "DashboardView");
        viewMap.put("DashboardView", dashboardView);

        // 2. Student Management 
        StudentView studentView = new StudentView();
        cardPanel.add(studentView, "StudentView");
        viewMap.put("StudentView", studentView);

        // 3. Program Management 
        ProgramView programView = new ProgramView();
        cardPanel.add(programView, "ProgramView");
        viewMap.put("ProgramView", programView);
        
        // 4. Course Management 
        CourseView courseView = new CourseView();
        cardPanel.add(courseView, "CourseView");
        viewMap.put("CourseView", courseView);
        
        // 5. Department Management 
        DepartmentView departmentView = new DepartmentView();
        cardPanel.add(departmentView, "DepartmentView");
        viewMap.put("DepartmentView", departmentView);
        
        // 6. ENROLLMENT MANAGEMENT (Added)
        EnrollmentView enrollmentView = new EnrollmentView();
        cardPanel.add(enrollmentView, "EnrollmentView");
        viewMap.put("EnrollmentView", enrollmentView);

        add(cardPanel, BorderLayout.CENTER);
    }
    
    private JPanel createNavigationPanel() {
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(new Color(240, 240, 240));
        navPanel.setPreferredSize(new Dimension(250, 0));
        navPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Navigation Buttons
        addButton(navPanel, "Dashboard", "DashboardView");
        addButton(navPanel, "Manage Students", "StudentView");
        addButton(navPanel, "Manage Programs", "ProgramView");
        addButton(navPanel, "Manage Courses", "CourseView");
        addButton(navPanel, "Manage Departments", "DepartmentView");
        addButton(navPanel, "Manage Enrollment", "EnrollmentView"); // AJOUTE
        
        navPanel.add(Box.createVerticalGlue()); // Push Log Out to the bottom

        // Log Out Button
        JButton btnLogout = new JButton("Log Out");
        btnLogout.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(200, 40));
        btnLogout.setBackground(new Color(200, 50, 50)); // Red for warning
        btnLogout.setForeground(Color.WHITE);
        btnLogout.addActionListener(e -> controller.handleLogout());
        navPanel.add(btnLogout);
        
        return navPanel;
    }

    private void addButton(JPanel panel, String text, String viewName) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(200, 40));
        button.setMinimumSize(new Dimension(200, 40));
        button.setBackground(Color.LIGHT_GRAY);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.addActionListener(e -> controller.showView(viewName));
        panel.add(button);
        panel.add(Box.createVerticalStrut(10));
    }

    public CardLayout getCardLayout() {
        return cardLayout;
    }

    public JPanel getCardPanel() {
        return cardPanel;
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
            java.util.logging.Logger.getLogger(MainMenuView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MainMenuView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MainMenuView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MainMenuView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form *
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MainMenuView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}*/

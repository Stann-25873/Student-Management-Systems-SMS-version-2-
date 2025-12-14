





package com.client.view;

import com.client.controller.DashboardController;
import com.server.model.Student;
import com.server.model.Enrollment;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DashboardView extends JPanel {

    private JTable studentsTable;
    private DefaultTableModel tableModel;
    private DashboardController controller;
    
    // Noms des colonnes pour le Dashboard (doivent refléter les jointures)
    private static final String[] COLUMN_NAMES = {
        "ID", "First Name", "Last Name", "Program", "Department", "Courses Enrolled"
    };

    public DashboardView() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        controller = new DashboardController(this);
        
        JLabel lblTitle = new JLabel("Student Registration Dashboard (Overview)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(lblTitle, BorderLayout.NORTH);
        
        initComponents();
        
        // Load data immediately when the view is initialized
        controller.loadDashboardData();
    }

    private void initComponents() {
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table is read-only
            }
        };
        studentsTable = new JTable(tableModel);
        studentsTable.setFillsViewportHeight(true);
        studentsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        studentsTable.setRowHeight(25);
        studentsTable.getTableHeader().setBackground(new Color(40, 110, 100));
        studentsTable.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(studentsTable);
        add(scrollPane, BorderLayout.CENTER);
        
        // --- Control Panel ---
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnRefresh = new JButton("Refresh Data");
        btnRefresh.setBackground(new Color(40, 110, 100));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.addActionListener(e -> controller.loadDashboardData());
        
        // Placeholder for Reporting/Exporting (Point 8)
        JButton btnExport = new JButton("Export Report (PDF/Excel)");
        btnExport.setBackground(new Color(70, 140, 120));
        btnExport.setForeground(Color.WHITE);
        btnExport.addActionListener(e -> controller.handleExportReport());
        
        controlPanel.add(btnRefresh);
        controlPanel.add(btnExport);
        
        add(controlPanel, BorderLayout.SOUTH);
    }
    
    /**
     * Populates the JTable with data received from the RMI service.
     */
    public void populateTable(List<Student> students) {
        tableModel.setRowCount(0); // Clear existing data
        
        if (students == null || students.isEmpty()) {
            return;
        }

        for (Student student : students) {
            
            // Extracting deeply nested data (Program and Department)
            String programName = (student.getProgram() != null) 
                                ? student.getProgram().getProgramName() 
                                : "N/A";
            
            String departmentName = (student.getProgram() != null && student.getProgram().getDepartment() != null)
                                    ? student.getProgram().getDepartment().getDeptName()
                                    : "N/A";
            
            // Building the list of enrolled courses
            StringBuilder coursesList = new StringBuilder();
            if (student.getEnrollments() != null && !student.getEnrollments().isEmpty()) {
                for (Enrollment enrollment : student.getEnrollments()) {
                    if (enrollment.getCourse() != null) {
                        coursesList.append(enrollment.getCourse().getCourseName()).append(" (").append(enrollment.getCourse().getCredits()).append(" Cr), ");
                    }
                }
                if (coursesList.length() > 0) {
                    coursesList.setLength(coursesList.length() - 2); // Remove trailing comma and space
                }
            } else {
                coursesList.append("None");
            }
            
            Object[] rowData = {
                student.getStudentId(),
                student.getFirstName(),
                student.getLastName(),
                programName,
                departmentName,
                coursesList.toString()
            };
            tableModel.addRow(rowData);
        }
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
            java.util.logging.Logger.getLogger(DashboardView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DashboardView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DashboardView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DashboardView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form *
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new DashboardView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}*/

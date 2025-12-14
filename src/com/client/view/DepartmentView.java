




package com.client.view;

import com.client.controller.DepartmentController;
import com.server.model.Department;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DepartmentView extends JPanel {

    private JTextField txtDeptName;
    private JTextField txtLocation;
    private JTextField txtSelectedDeptId;
    private JButton btnRegister;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JTable departmentsTable;
    private DefaultTableModel tableModel;
    private DepartmentController controller;

    private static final String[] COLUMN_NAMES = {"ID", "Department Name", "Location"};

    public DepartmentView() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        controller = new DepartmentController(this);
        initComponents();
        controller.loadInitialData(); // Load all departments for the table
    }

    private void initComponents() {
        // --- Center: Input Panel ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Department Details (CRUD)"));
        inputPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // --- Components Initialization ---
        txtDeptName = new JTextField(20);
        txtLocation = new JTextField(20);
        txtSelectedDeptId = new JTextField(20);
        txtSelectedDeptId.setEditable(false); 
        txtSelectedDeptId.setBackground(Color.LIGHT_GRAY);

        // --- Layout Construction ---
        int row = 0;
        
        // Department Name
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Department Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtDeptName, gbc);

        // Location
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtLocation, gbc);
        
        // Selected Department ID
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Selected Dept ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtSelectedDeptId, gbc);
        
        // Spacer
        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2; inputPanel.add(Box.createVerticalStrut(20), gbc);

        // --- Buttons Panel ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRegister = createStyledButton("REGISTER", new Color(40, 110, 100));
        btnUpdate = createStyledButton("UPDATE", new Color(40, 110, 100));
        btnDelete = createStyledButton("DELETE", new Color(200, 50, 50));
        btnClear = createStyledButton("CLEAR", new Color(150, 150, 150));
        
        // Action Listeners
        btnRegister.addActionListener(e -> controller.handleRegister());
        btnUpdate.addActionListener(e -> controller.handleUpdate());
        btnDelete.addActionListener(e -> controller.handleDelete());
        btnClear.addActionListener(e -> clearFields());
        
        buttonPanel.add(btnRegister);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; inputPanel.add(buttonPanel, gbc);
        
        // --- East: Table Panel ---
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        departmentsTable = new JTable(tableModel);
        departmentsTable.setRowHeight(25);
        departmentsTable.getTableHeader().setBackground(new Color(40, 110, 100));
        departmentsTable.getTableHeader().setForeground(Color.WHITE);
        
        departmentsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && departmentsTable.getSelectedRow() != -1) {
                displaySelectedDepartmentDetails();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(departmentsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Registered Departments List"));
        
        // --- Assemble Final View ---
        add(inputPanel, BorderLayout.WEST);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return button;
    }
    
    // --- Public Methods for Controller Access ---

    public void populateDepartmentTable(List<Department> departments) {
        tableModel.setRowCount(0);
        if (departments != null) {
            for (Department department : departments) {
                tableModel.addRow(new Object[]{
                    department.getDeptId(),
                    department.getDeptName(),
                    department.getLocation()
                });
            }
        }
    }
    
    public void displaySelectedDepartmentDetails() {
        int selectedRow = departmentsTable.getSelectedRow();
        if (selectedRow != -1) {
            txtSelectedDeptId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtDeptName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtLocation.setText(tableModel.getValueAt(selectedRow, 2).toString());
        }
    }
    
    public void clearFields() {
        txtSelectedDeptId.setText("");
        txtDeptName.setText("");
        txtLocation.setText("");
        departmentsTable.clearSelection();
    }
    
    // Getters for Controller
    public String getDeptIdText() { return txtSelectedDeptId.getText(); }
    public String getDeptName() { return txtDeptName.getText(); }
    public String getLocationName() { return txtLocation.getText(); }
    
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
            java.util.logging.Logger.getLogger(DepartmentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(DepartmentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(DepartmentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DepartmentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form *
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new DepartmentView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}*/

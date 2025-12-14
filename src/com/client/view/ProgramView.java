





package com.client.view;

import com.client.controller.ProgramController;
import com.server.model.Department;
import com.server.model.Program;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProgramView extends JPanel {

    private JTextField txtProgramName;
    private JTextField txtDuration;
    private JCheckBox chkIsActive;
    private JComboBox<String> cbDepartment;
    private JTextField txtSelectedProgramId;
    private JButton btnRegister;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JTable programsTable;
    private DefaultTableModel tableModel;
    private ProgramController controller;

    private static final String[] COLUMN_NAMES = {"ID", "Program Name", "Duration (Years)", "Active", "Dept ID"};

    public ProgramView() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        controller = new ProgramController(this);
        initComponents();
        controller.loadInitialData(); // Load departments and programs
    }

    private void initComponents() {
        // --- Center: Input Panel ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Program Details (CRUD)"));
        inputPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // --- Components Initialization ---
        txtProgramName = new JTextField(20);
        txtDuration = new JTextField(20);
        chkIsActive = new JCheckBox("Is Active", true);
        cbDepartment = new JComboBox<>();
        txtSelectedProgramId = new JTextField(20);
        txtSelectedProgramId.setEditable(false); 
        txtSelectedProgramId.setBackground(Color.LIGHT_GRAY);

        // --- Layout Construction ---
        int row = 0;
        
        // Program Name
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Program Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtProgramName, gbc);

        // Duration
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Duration (Years):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtDuration, gbc);

        // Department ID (FK) - ComboBox
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(cbDepartment, gbc);
        
        // Is Active Checkbox
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2; inputPanel.add(chkIsActive, gbc);
        gbc.gridwidth = 1; row++;
        
        // Selected Program ID
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Selected Program ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtSelectedProgramId, gbc);
        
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
        programsTable = new JTable(tableModel);
        programsTable.setRowHeight(25);
        programsTable.getTableHeader().setBackground(new Color(40, 110, 100));
        programsTable.getTableHeader().setForeground(Color.WHITE);
        
        programsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && programsTable.getSelectedRow() != -1) {
                displaySelectedProgramDetails();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(programsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Registered Programs List"));
        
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

    public void populateProgramTable(List<Program> programs) {
        tableModel.setRowCount(0);
        if (programs != null) {
            for (Program program : programs) {
                String deptId = (program.getDepartment() != null) ? String.valueOf(program.getDepartment().getDeptId()) : "N/A";
                tableModel.addRow(new Object[]{
                    program.getProgramId(),
                    program.getProgramName(),
                    program.getDurationYears(),
                    program.isActive(),
                    deptId
                });
            }
        }
    }
    
    public void populateDepartmentComboBox(List<Department> departments) {
        cbDepartment.removeAllItems();
        if (departments != null) {
            for (Department d : departments) {
                cbDepartment.addItem(d.getDeptId() + " - " + d.getDeptName());
            }
        }
    }
    
    public void displaySelectedProgramDetails() {
        int selectedRow = programsTable.getSelectedRow();
        if (selectedRow != -1) {
            txtSelectedProgramId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtProgramName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtDuration.setText(tableModel.getValueAt(selectedRow, 2).toString());
            chkIsActive.setSelected((Boolean) tableModel.getValueAt(selectedRow, 3));
            
            // Set Department ComboBox selection based on Dept ID
            String deptId = tableModel.getValueAt(selectedRow, 4).toString();
            for (int i = 0; i < cbDepartment.getItemCount(); i++) {
                if (cbDepartment.getItemAt(i).startsWith(deptId + " -")) {
                    cbDepartment.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    public void clearFields() {
        txtSelectedProgramId.setText("");
        txtProgramName.setText("");
        txtDuration.setText("");
        chkIsActive.setSelected(true);
        cbDepartment.setSelectedIndex(-1);
        programsTable.clearSelection();
    }
    
    // Getters for Controller
    public String getProgramIdText() { return txtSelectedProgramId.getText(); }
    public String getProgramName() { return txtProgramName.getText(); }
    public String getDuration() { return txtDuration.getText(); }
    public boolean getIsActive() { return chkIsActive.isSelected(); }
    public String getSelectedDepartmentItem() { return (String) cbDepartment.getSelectedItem(); }
    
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
            java.util.logging.Logger.getLogger(ProgramView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(ProgramView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(ProgramView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(ProgramView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form *
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new ProgramView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}*/

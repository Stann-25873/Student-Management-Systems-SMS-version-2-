




package com.client.view;

import com.client.controller.StudentController;
import com.server.model.Student;
import com.server.model.Program;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class StudentView extends JPanel {

    private JTextField txtFirstName;
    private JTextField txtLastName;
    private JTextField txtPhone;
    private JTextField txtDOB; // YYYY-MM-DD
    private JComboBox<String> cbProgram;
    private JTextField txtSelectedStudentId;
    private JButton btnRegister;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JTable studentsTable;
    private DefaultTableModel tableModel;
    private StudentController controller;

    private static final String[] COLUMN_NAMES = {"ID", "First Name", "Last Name", "Phone", "DOB", "Reg Date", "Program ID"};
    private SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd");

    public StudentView() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        controller = new StudentController(this);
        initComponents();
        controller.loadInitialData(); // Load programs for ComboBox and all students for the table
    }

    private void initComponents() {
        // --- Center: Input Panel ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Student Details (Registration / Update)"));
        inputPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // --- Components Initialization ---
        txtFirstName = new JTextField(20);
        txtLastName = new JTextField(20);
        txtPhone = new JTextField(20);
        txtDOB = new JTextField("YYYY-MM-DD", 20); 
        cbProgram = new JComboBox<>();
        txtSelectedStudentId = new JTextField(20);
        txtSelectedStudentId.setEditable(false); 
        txtSelectedStudentId.setBackground(Color.LIGHT_GRAY);

        // --- Layout Construction ---
        int row = 0;
        
        // First Name
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("First Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtFirstName, gbc);

        // Last Name
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Last Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtLastName, gbc);

        // Phone
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Phone (###-###-####):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtPhone, gbc);

        // DOB
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("DOB (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtDOB, gbc);

        // Program ID (FK) - ComboBox
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Program:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(cbProgram, gbc);
        
        // Selected Student ID
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Selected Student ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtSelectedStudentId, gbc);
        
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
        studentsTable = new JTable(tableModel);
        studentsTable.setRowHeight(25);
        studentsTable.getTableHeader().setBackground(new Color(40, 110, 100));
        studentsTable.getTableHeader().setForeground(Color.WHITE);
        
        studentsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentsTable.getSelectedRow() != -1) {
                displaySelectedStudentDetails();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(studentsTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Registered Students List"));
        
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

    public void populateTable(List<Student> students) {
        tableModel.setRowCount(0);
        if (students != null) {
            for (Student student : students) {
                String programId = (student.getProgram() != null) ? String.valueOf(student.getProgram().getProgramId()) : "N/A";
                tableModel.addRow(new Object[]{
                    student.getStudentId(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getPhone(),
                    (student.getDob() != null) ? dateFormatter.format(student.getDob()) : "",
                    (student.getRegDate() != null) ? dateFormatter.format(student.getRegDate()) : "",
                    programId
                });
            }
        }
    }
    
    public void populateProgramComboBox(List<Program> programs) {
        cbProgram.removeAllItems();
        if (programs != null) {
            for (Program p : programs) {
                cbProgram.addItem(p.getProgramId() + " - " + p.getProgramName());
            }
        }
    }
    
    public void displaySelectedStudentDetails() {
        int selectedRow = studentsTable.getSelectedRow();
        if (selectedRow != -1) {
            txtSelectedStudentId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtFirstName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtLastName.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtPhone.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtDOB.setText(tableModel.getValueAt(selectedRow, 4).toString());
            
            // Set Program ComboBox selection based on Program ID
            String programId = tableModel.getValueAt(selectedRow, 6).toString();
            for (int i = 0; i < cbProgram.getItemCount(); i++) {
                if (cbProgram.getItemAt(i).startsWith(programId + " -")) {
                    cbProgram.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    public void clearFields() {
        txtSelectedStudentId.setText("");
        txtFirstName.setText("");
        txtLastName.setText("");
        txtPhone.setText("");
        txtDOB.setText("YYYY-MM-DD");
        cbProgram.setSelectedIndex(-1);
        studentsTable.clearSelection();
    }
    
    // Getters for Controller
    public String getStudentIdText() { return txtSelectedStudentId.getText(); }
    public String getFirstName() { return txtFirstName.getText(); }
    public String getLastName() { return txtLastName.getText(); }
    public String getPhone() { return txtPhone.getText(); }
    public String getDOB() { return txtDOB.getText(); }
    public String getSelectedProgramItem() { return (String) cbProgram.getSelectedItem(); }
    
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
            java.util.logging.Logger.getLogger(StudentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(StudentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(StudentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(StudentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form *
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new StudentView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}*/

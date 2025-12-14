




package com.client.view;

import com.client.controller.CourseController;
import com.server.model.Course;
import com.server.model.Program;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CourseView extends JPanel {

    private JTextField txtCourseName;
    private JTextField txtCredits;
    private JTextField txtSemesterOffered;
    private JComboBox<String> cbProgram;
    private JTextField txtSelectedCourseId;
    private JButton btnRegister;
    private JButton btnUpdate;
    private JButton btnDelete;
    private JButton btnClear;
    private JTable coursesTable;
    private DefaultTableModel tableModel;
    private CourseController controller;

    private static final String[] COLUMN_NAMES = {"ID", "Course Name", "Credits", "Semester", "Program ID"};

    public CourseView() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        controller = new CourseController(this);
        initComponents();
        controller.loadInitialData(); // Load programs and courses
    }

    private void initComponents() {
        // --- Center: Input Panel ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Course Details (CRUD)"));
        inputPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // --- Components Initialization ---
        txtCourseName = new JTextField(20);
        txtCredits = new JTextField(20);
        txtSemesterOffered = new JTextField(20);
        cbProgram = new JComboBox<>();
        txtSelectedCourseId = new JTextField(20);
        txtSelectedCourseId.setEditable(false); 
        txtSelectedCourseId.setBackground(Color.LIGHT_GRAY);

        // --- Layout Construction ---
        int row = 0;
        
        // Course Name
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Course Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtCourseName, gbc);

        // Credits
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Credits:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtCredits, gbc);

        // Semester Offered
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Semester Offered:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtSemesterOffered, gbc);

        // Program ID (FK) - ComboBox
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Program:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(cbProgram, gbc);
        
        // Selected Course ID
        gbc.gridx = 0; gbc.gridy = row; inputPanel.add(new JLabel("Selected Course ID:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++; inputPanel.add(txtSelectedCourseId, gbc);
        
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
        coursesTable = new JTable(tableModel);
        coursesTable.setRowHeight(25);
        coursesTable.getTableHeader().setBackground(new Color(40, 110, 100));
        coursesTable.getTableHeader().setForeground(Color.WHITE);
        
        coursesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && coursesTable.getSelectedRow() != -1) {
                displaySelectedCourseDetails();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(coursesTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Registered Courses List"));
        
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

    public void populateCourseTable(List<Course> courses) {
        tableModel.setRowCount(0);
        if (courses != null) {
            for (Course course : courses) {
                String programId = (course.getProgram() != null) ? String.valueOf(course.getProgram().getProgramId()) : "N/A";
                tableModel.addRow(new Object[]{
                    course.getCourseId(),
                    course.getCourseName(),
                    course.getCredits(),
                    course.getSemesterOffered(),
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
    
    public void displaySelectedCourseDetails() {
        int selectedRow = coursesTable.getSelectedRow();
        if (selectedRow != -1) {
            txtSelectedCourseId.setText(tableModel.getValueAt(selectedRow, 0).toString());
            txtCourseName.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtCredits.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtSemesterOffered.setText(tableModel.getValueAt(selectedRow, 3).toString());
            
            // Set Program ComboBox selection based on Program ID
            String programId = tableModel.getValueAt(selectedRow, 4).toString();
            for (int i = 0; i < cbProgram.getItemCount(); i++) {
                if (cbProgram.getItemAt(i).startsWith(programId + " -")) {
                    cbProgram.setSelectedIndex(i);
                    break;
                }
            }
        }
    }
    
    public void clearFields() {
        txtSelectedCourseId.setText("");
        txtCourseName.setText("");
        txtCredits.setText("");
        txtSemesterOffered.setText("");
        cbProgram.setSelectedIndex(-1);
        coursesTable.clearSelection();
    }
    
    // Getters for Controller
    public String getCourseIdText() { return txtSelectedCourseId.getText(); }
    public String getCourseName() { return txtCourseName.getText(); }
    public String getCredits() { return txtCredits.getText(); }
    public String getSemesterOffered() { return txtSemesterOffered.getText(); }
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
            java.util.logging.Logger.getLogger(CourseView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CourseView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CourseView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CourseView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form *
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CourseView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}*/

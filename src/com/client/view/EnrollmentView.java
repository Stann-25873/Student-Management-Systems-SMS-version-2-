




package com.client.view;

import com.client.controller.EnrollmentController;
import com.server.model.Course;
import com.server.model.Enrollment;
import com.server.model.Student;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EnrollmentView extends JPanel {

    private JComboBox<String> cbStudent;
    private JComboBox<String> cbCourse;
    private JButton btnEnroll;
    private JButton btnDropCourse;
    private JTable enrollmentTable;
    private DefaultTableModel tableModel;
    private EnrollmentController controller;

    private static final String[] COLUMN_NAMES = {"Enrollment ID", "Course Name", "Course Credits", "Enrollment Date"};

    public EnrollmentView() {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        controller = new EnrollmentController(this);
        initComponents();
        controller.loadInitialData(); 
    }

    private void initComponents() {
        // --- Top: Selection Panel ---
        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        selectionPanel.setBorder(BorderFactory.createTitledBorder("Enrollment / Drop Course"));
        selectionPanel.setBackground(new Color(245, 250, 245));
        
        cbStudent = new JComboBox<>();
        cbCourse = new JComboBox<>();
        
        cbStudent.setPreferredSize(new Dimension(200, 30));
        cbCourse.setPreferredSize(new Dimension(200, 30));
        
        selectionPanel.add(new JLabel("Select Student:"));
        selectionPanel.add(cbStudent);
        selectionPanel.add(new JLabel("Select Course:"));
        selectionPanel.add(cbCourse);
        
        btnEnroll = createStyledButton("ENROLL Student to Course", new Color(40, 110, 100));
        btnEnroll.addActionListener(e -> controller.handleEnrollment());
        selectionPanel.add(btnEnroll);
        
        // Listener to refresh table when student selection changes
        cbStudent.addActionListener(e -> controller.handleStudentSelectionChange());
        
        add(selectionPanel, BorderLayout.NORTH);

        // --- Center: Enrollment Table ---
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        enrollmentTable = new JTable(tableModel);
        enrollmentTable.setRowHeight(25);
        enrollmentTable.getTableHeader().setBackground(new Color(40, 110, 100));
        enrollmentTable.getTableHeader().setForeground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(enrollmentTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Courses Currently Enrolled by Selected Student"));
        add(scrollPane, BorderLayout.CENTER);
        
        // --- Bottom: Drop Course Button ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnDropCourse = createStyledButton("DROP Selected Course", new Color(200, 50, 50));
        btnDropCourse.addActionListener(e -> controller.handleDropCourse());
        bottomPanel.add(btnDropCourse);
        
        add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return button;
    }
    
    // --- Public Methods for Controller Access ---

    public void populateStudentComboBox(List<Student> students) {
        cbStudent.removeAllItems();
        if (students != null) {
            for (Student s : students) {
                cbStudent.addItem(s.getStudentId() + " - " + s.getFirstName() + " " + s.getLastName());
            }
        }
    }
    
    public void populateCourseComboBox(List<Course> courses) {
        cbCourse.removeAllItems();
        if (courses != null) {
            for (Course c : courses) {
                cbCourse.addItem(c.getCourseId() + " - " + c.getCourseName());
            }
        }
    }

    public void populateEnrollmentTable(List<Enrollment> enrollments) {
        tableModel.setRowCount(0);
        if (enrollments != null) {
            for (Enrollment e : enrollments) {
                String courseName = (e.getCourse() != null) ? e.getCourse().getCourseName() : "N/A";
                int credits = (e.getCourse() != null) ? e.getCourse().getCredits() : 0;
                tableModel.addRow(new Object[]{
                    e.getEnrollmentId(),
                    courseName,
                    credits,
                    e.getEnrollmentDate() // Assuming date format is handled by toString or a formatter
                });
            }
        }
    }
    
    // Getters for Controller
    public String getSelectedStudentItem() { return (String) cbStudent.getSelectedItem(); }
    public String getSelectedCourseItem() { return (String) cbCourse.getSelectedItem(); }
    
    public String getSelectedEnrollmentId() {
        int selectedRow = enrollmentTable.getSelectedRow();
        if (selectedRow != -1) {
            return tableModel.getValueAt(selectedRow, 0).toString();
        }
        return null;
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
            java.util.logging.Logger.getLogger(EnrollmentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(EnrollmentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(EnrollmentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(EnrollmentView.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form *
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new EnrollmentView().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}*/

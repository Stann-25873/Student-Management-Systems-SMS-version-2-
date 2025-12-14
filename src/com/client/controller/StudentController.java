package com.client.controller;

import com.client.view.StudentView;
import com.client.remote.RMIClient;
import com.client.util.ValidationUtil;
import com.server.model.Student;
import com.server.model.Program;
import com.server.remote.StudentServiceRemote;
import java.net.MalformedURLException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;

public class StudentController {

    private final StudentView view;
    private StudentServiceRemote remoteService;
    private final SimpleDateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd");

    public StudentController(StudentView view) {
        this.view = view;
        try {
            this.remoteService = RMIClient.getInstance().getRemoteService();
        } catch (RemoteException | NotBoundException | MalformedURLException e) {
            view.displayMessage("Connection error: Cannot connect to RMI Server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void loadInitialData() {
        if (remoteService == null) {
            view.displayMessage("RMI Service not available.", "System Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            // Load Programs for ComboBox
            List<Program> programs = remoteService.findAllPrograms();
            view.populateProgramComboBox(programs);
            
            // Load all Students for Table
            refreshStudentTable();
            
        } catch (RemoteException e) {
            view.displayMessage("Error loading initial data: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshStudentTable() {
        try {
            List<Student> students = remoteService.findAllStudents();
            view.populateTable(students);
        } catch (RemoteException e) {
            view.displayMessage("Error refreshing student list: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private Student getStudentFromView(boolean isUpdate) {
        String firstName = view.getFirstName();
        String lastName = view.getLastName();
        String phone = view.getPhone();
        String dobString = view.getDOB();
        String programItem = view.getSelectedProgramItem();

        // 1. Basic Field Validation
        if (!ValidationUtil.isFieldNotEmpty(firstName) || !ValidationUtil.isFieldNotEmpty(lastName) || programItem == null) {
            view.displayMessage("First Name, Last Name, and Program are mandatory.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        // 2. Format Validation
        if (!ValidationUtil.isValidPhone(phone)) {
            view.displayMessage("Invalid phone number format.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        Date dob = null;
        if (ValidationUtil.isFieldNotEmpty(dobString) && !dobString.equals("YYYY-MM-DD")) {
            if (!ValidationUtil.isValidDate(dobString)) {
                view.displayMessage("Invalid date format. Use YYYY-MM-DD.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            try {
                dob = dateFormatter.parse(dobString);
            } catch (ParseException e) {
                view.displayMessage("Date parsing failed. Use YYYY-MM-DD.", "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        
        // Extract Program ID
        int programId;
        try {
            programId = Integer.parseInt(programItem.split(" - ")[0]);
        } catch (NumberFormatException e) {
            view.displayMessage("Invalid Program selection.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        
        // Assemble Student object
        Student student = new Student();
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setPhone(phone);
        student.setDob(dob);
        
        Program program = new Program();
        program.setProgramId(programId);
        student.setProgram(program);
        
        if (isUpdate) {
            try {
                int studentId = Integer.parseInt(view.getStudentIdText());
                student.setStudentId(studentId);
            } catch (NumberFormatException e) {
                view.displayMessage("Student ID not selected for update.", "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        
        return student;
    }

    public void handleRegister() {
        Student student = getStudentFromView(false);
        if (student == null) return;
        
        try {
            remoteService.saveStudent(student);
            view.displayMessage("Student registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            view.clearFields();
            refreshStudentTable();
        } catch (RemoteException e) {
            view.displayMessage("Registration failed: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleUpdate() {
        if (view.getStudentIdText().isEmpty()) {
            view.displayMessage("Please select a student from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Student student = getStudentFromView(true);
        if (student == null) return;
        
        try {
            remoteService.updateStudent(student);
            view.displayMessage("Student updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            view.clearFields();
            refreshStudentTable();
        } catch (RemoteException e) {
            view.displayMessage("Update failed: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleDelete() {
        if (view.getStudentIdText().isEmpty()) {
            view.displayMessage("Please select a student from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int studentId;
        try {
            studentId = Integer.parseInt(view.getStudentIdText());
        } catch (NumberFormatException e) {
            view.displayMessage("Invalid Student ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view, 
                "Are you sure you want to delete student ID " + studentId + "?", "Confirm Deletion", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                remoteService.deleteStudent(studentId);
                view.displayMessage("Student deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                view.clearFields();
                refreshStudentTable();
            } catch (RemoteException e) {
                view.displayMessage("Deletion failed: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
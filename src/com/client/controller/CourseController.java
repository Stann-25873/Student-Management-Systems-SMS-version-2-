package com.client.controller;

import com.client.view.CourseView;
import com.client.remote.RMIClient;
import com.client.util.ValidationUtil;
import com.server.model.Course;
import com.server.model.Program;
import com.server.remote.StudentServiceRemote;
import java.net.MalformedURLException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.List;
import javax.swing.JOptionPane;

public class CourseController {

    private final CourseView view;
    private StudentServiceRemote remoteService;

    public CourseController(CourseView view) {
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
            
            // Load all Courses for Table
            refreshCourseTable();
            
        } catch (RemoteException e) {
            view.displayMessage("Error loading initial data: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshCourseTable() {
        try {
            List<Course> courses = remoteService.findAllCourses();
            view.populateCourseTable(courses);
        } catch (RemoteException e) {
            view.displayMessage("Error refreshing course list: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private Course getCourseFromView(boolean isUpdate) {
        String courseName = view.getCourseName();
        String creditsString = view.getCredits();
        String semesterOffered = view.getSemesterOffered();
        String programItem = view.getSelectedProgramItem();

        // 1. Basic Field Validation
        if (!ValidationUtil.isFieldNotEmpty(courseName) || !ValidationUtil.isFieldNotEmpty(creditsString) || programItem == null) {
            view.displayMessage("Course Name, Credits, and Program are mandatory.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        // 2. Credits Validation
        int credits;
        try {
            credits = Integer.parseInt(creditsString);
            if (credits <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            view.displayMessage("Credits must be a positive integer.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        // Extract Program ID
        int programId;
        try {
            programId = Integer.parseInt(programItem.split(" - ")[0]);
        } catch (NumberFormatException e) {
            view.displayMessage("Invalid Program selection.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        
        // Assemble Course object
        Course course = new Course();
        course.setCourseName(courseName);
        course.setCredits(credits);
        course.setSemesterOffered(semesterOffered);
        
        Program program = new Program();
        program.setProgramId(programId);
        course.setProgram(program);
        
        if (isUpdate) {
            try {
                int courseId = Integer.parseInt(view.getCourseIdText());
                course.setCourseId(courseId);
            } catch (NumberFormatException e) {
                view.displayMessage("Course ID not selected for update.", "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        
        return course;
    }

    public void handleRegister() {
        Course course = getCourseFromView(false);
        if (course == null) return;
        
        try {
            remoteService.saveCourse(course);
            view.displayMessage("Course registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            view.clearFields();
            refreshCourseTable();
        } catch (RemoteException e) {
            view.displayMessage("Registration failed (Name might exist): " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleUpdate() {
        if (view.getCourseIdText().isEmpty()) {
            view.displayMessage("Please select a course from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Course course = getCourseFromView(true);
        if (course == null) return;
        
        try {
            remoteService.updateCourse(course);
            view.displayMessage("Course updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            view.clearFields();
            refreshCourseTable();
        } catch (RemoteException e) {
            view.displayMessage("Update failed: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleDelete() {
        if (view.getCourseIdText().isEmpty()) {
            view.displayMessage("Please select a course from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int courseId;
        try {
            courseId = Integer.parseInt(view.getCourseIdText());
        } catch (NumberFormatException e) {
            view.displayMessage("Invalid Course ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view, 
                "Are you sure you want to delete Course ID " + courseId + "? Deleting a course will affect student enrollments.", "Confirm Deletion", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                remoteService.deleteCourse(courseId);
                view.displayMessage("Course deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                view.clearFields();
                refreshCourseTable();
            } catch (RemoteException e) {
                view.displayMessage("Deletion failed: This course might still have associated enrollments.", "RMI Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
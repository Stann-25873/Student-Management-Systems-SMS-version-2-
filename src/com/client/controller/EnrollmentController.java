package com.client.controller;

import com.client.view.EnrollmentView;
import com.client.remote.RMIClient;
import com.server.model.Course;
import com.server.model.Enrollment;
import com.server.model.Student;
import com.server.remote.StudentServiceRemote;
import java.net.MalformedURLException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;

public class EnrollmentController {

    private final EnrollmentView view;
    private StudentServiceRemote remoteService;

    public EnrollmentController(EnrollmentView view) {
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
            // Load Students and Courses for ComboBoxes
            List<Student> students = remoteService.findAllStudents();
            view.populateStudentComboBox(students);
            
            List<Course> courses = remoteService.findAllCourses();
            view.populateCourseComboBox(courses);
            
            // Load initial enrollment data (if a student is pre-selected)
            handleStudentSelectionChange();
            
        } catch (RemoteException e) {
            view.displayMessage("Error loading initial data: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void handleStudentSelectionChange() {
        String studentItem = view.getSelectedStudentItem();
        if (studentItem == null) {
            view.populateEnrollmentTable(null); // Clear table if no student selected
            return;
        }

        int studentId;
        try {
            studentId = Integer.parseInt(studentItem.split(" - ")[0]);
        } catch (NumberFormatException e) {
            return; 
        }

        try {
            // Fetch enrollments for the selected student
            List<Enrollment> enrollments = remoteService.findEnrollmentsByStudent(studentId);
            view.populateEnrollmentTable(enrollments);
        } catch (RemoteException e) {
            view.displayMessage("Error loading enrollments: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleEnrollment() {
        String studentItem = view.getSelectedStudentItem();
        String courseItem = view.getSelectedCourseItem();
        
        if (studentItem == null || courseItem == null) {
            view.displayMessage("Please select both a student and a course.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int studentId, courseId;
        try {
            studentId = Integer.parseInt(studentItem.split(" - ")[0]);
            courseId = Integer.parseInt(courseItem.split(" - ")[0]);
        } catch (NumberFormatException e) {
            view.displayMessage("Invalid Student or Course ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Enrollment enrollment = new Enrollment();
        Student student = new Student();
        student.setStudentId(studentId);
        Course course = new Course();
        course.setCourseId(courseId);
        
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setEnrollmentDate(new Date()); // Set registration date on client side

        try {
            remoteService.enrollStudent(enrollment);
            view.displayMessage("Enrollment successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
            handleStudentSelectionChange(); // Refresh table
        } catch (RemoteException e) {
            view.displayMessage("Enrollment failed (Student may already be enrolled in this course).", "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleDropCourse() {
        String enrollmentIdText = view.getSelectedEnrollmentId();

        if (enrollmentIdText == null) {
            view.displayMessage("Please select a course from the table below to drop.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int enrollmentId;
        try {
            enrollmentId = Integer.parseInt(enrollmentIdText);
        } catch (NumberFormatException e) {
            view.displayMessage("Invalid Enrollment ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view, 
                "Are you sure you want to drop Enrollment ID " + enrollmentId + "?", "Confirm Drop", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                remoteService.dropCourse(enrollmentId);
                view.displayMessage("Course dropped successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                handleStudentSelectionChange(); // Refresh table
            } catch (RemoteException e) {
                view.displayMessage("Drop failed: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
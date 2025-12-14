package com.client.controller;

import com.client.view.DashboardView;
import com.client.remote.RMIClient;
import com.server.model.Student;
import com.server.remote.StudentServiceRemote;
import java.net.MalformedURLException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.List;
import javax.swing.JOptionPane;

public class DashboardController {

    private final DashboardView view;
    private StudentServiceRemote remoteService;

    public DashboardController(DashboardView view) {
        this.view = view;
        try {
            this.remoteService = RMIClient.getInstance().getRemoteService();
        } catch (RemoteException | NotBoundException | MalformedURLException e) {
            view.displayMessage("Connection error: Cannot connect to RMI Server.", "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void loadDashboardData() {
        if (remoteService == null) {
            view.displayMessage("RMI Service is not available.", "System Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // CRITICAL: Call the specialized method that uses Hibernate FETCH JOIN
            List<Student> students = remoteService.findAllStudentsWithDetails();
            view.populateTable(students);
            view.displayMessage("Dashboard data loaded successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (RemoteException e) {
            view.displayMessage("Error loading data from server: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void handleExportReport() {
        // This will be implemented in Phase 3 (Step 15)
        view.displayMessage("Report generation feature coming soon. Requires JasperReports integration.", "Feature Not Ready", JOptionPane.WARNING_MESSAGE);
        
        // The final implementation will call a remote method:
        // try {
        //     byte[] pdfReport = remoteService.generateStudentReport("PDF");
        //     // Save pdfReport to a file on the client side
        // } catch (RemoteException e) { ... }
    }
}
package com.client.controller;

import com.client.view.DepartmentView;
import com.client.remote.RMIClient;
import com.client.util.ValidationUtil;
import com.server.model.Department;
import com.server.remote.StudentServiceRemote;
import java.net.MalformedURLException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.List;
import javax.swing.JOptionPane;

public class DepartmentController {

    private final DepartmentView view;
    private StudentServiceRemote remoteService;

    public DepartmentController(DepartmentView view) {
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
            refreshDepartmentTable();
        } catch (Exception e) {
            view.displayMessage("Error loading initial data: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshDepartmentTable() throws RemoteException {
        List<Department> departments = remoteService.findAllDepartments();
        view.populateDepartmentTable(departments);
    }
    
    private Department getDepartmentFromView(boolean isUpdate) {
        String deptName = view.getDeptName();
        String location = view.getLocationName();

        // 1. Basic Field Validation
        if (!ValidationUtil.isFieldNotEmpty(deptName) || !ValidationUtil.isFieldNotEmpty(location)) {
            view.displayMessage("Department Name and Location are mandatory.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        // Assemble Department object
        Department department = new Department();
        department.setDeptName(deptName);
        department.setLocation(location);
        
        if (isUpdate) {
            try {
                int deptId = Integer.parseInt(view.getDeptIdText());
                department.setDeptId(deptId);
            } catch (NumberFormatException e) {
                view.displayMessage("Department ID not selected for update.", "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        
        return department;
    }

    public void handleRegister() {
        Department department = getDepartmentFromView(false);
        if (department == null) return;
        
        try {
            remoteService.saveDepartment(department);
            view.displayMessage("Department registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            view.clearFields();
            refreshDepartmentTable();
        } catch (RemoteException e) {
            view.displayMessage("Registration failed (Name might exist): " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleUpdate() {
        if (view.getDeptIdText().isEmpty()) {
            view.displayMessage("Please select a department from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Department department = getDepartmentFromView(true);
        if (department == null) return;
        
        try {
            remoteService.updateDepartment(department);
            view.displayMessage("Department updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            view.clearFields();
            refreshDepartmentTable();
        } catch (RemoteException e) {
            view.displayMessage("Update failed: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleDelete() {
        if (view.getDeptIdText().isEmpty()) {
            view.displayMessage("Please select a department from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int deptId;
        try {
            deptId = Integer.parseInt(view.getDeptIdText());
        } catch (NumberFormatException e) {
            view.displayMessage("Invalid Department ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view, 
                "Are you sure you want to delete Department ID " + deptId + "? Deleting a department will affect all associated programs and their students/courses.", "Confirm Deletion", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                remoteService.deleteDepartment(deptId);
                view.displayMessage("Department deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                view.clearFields();
                refreshDepartmentTable();
            } catch (RemoteException e) {
                view.displayMessage("Deletion failed: This department might still have associated programs.", "RMI Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
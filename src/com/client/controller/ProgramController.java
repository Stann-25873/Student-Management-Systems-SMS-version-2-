package com.client.controller;

import com.client.view.ProgramView;
import com.client.remote.RMIClient;
import com.client.util.ValidationUtil;
import com.server.model.Department;
import com.server.model.Program;
import com.server.remote.StudentServiceRemote;
import java.net.MalformedURLException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.List;
import javax.swing.JOptionPane;

public class ProgramController {

    private final ProgramView view;
    private StudentServiceRemote remoteService;

    public ProgramController(ProgramView view) {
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
            // Load Departments for ComboBox
            List<Department> departments = remoteService.findAllDepartments();
            view.populateDepartmentComboBox(departments);
            
            // Load all Programs for Table
            refreshProgramTable();
            
        } catch (RemoteException e) {
            view.displayMessage("Error loading initial data: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshProgramTable() {
        try {
            List<Program> programs = remoteService.findAllPrograms();
            view.populateProgramTable(programs);
        } catch (RemoteException e) {
            view.displayMessage("Error refreshing program list: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private Program getProgramFromView(boolean isUpdate) {
        String programName = view.getProgramName();
        String durationString = view.getDuration();
        boolean isActive = view.getIsActive();
        String departmentItem = view.getSelectedDepartmentItem();

        // 1. Basic Field Validation
        if (!ValidationUtil.isFieldNotEmpty(programName) || !ValidationUtil.isFieldNotEmpty(durationString) || departmentItem == null) {
            view.displayMessage("Program Name, Duration, and Department are mandatory.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        
        // 2. Duration Validation
        int duration;
        try {
            duration = Integer.parseInt(durationString);
            if (duration <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            view.displayMessage("Duration must be a positive integer.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        // Extract Department ID
        int deptId;
        try {
            deptId = Integer.parseInt(departmentItem.split(" - ")[0]);
        } catch (NumberFormatException e) {
            view.displayMessage("Invalid Department selection.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        
        // Assemble Program object
        Program program = new Program();
        program.setProgramName(programName);
        program.setDurationYears(duration);
        program.setActive(isActive);
        
        Department department = new Department();
        department.setDeptId(deptId);
        program.setDepartment(department);
        
        if (isUpdate) {
            try {
                int programId = Integer.parseInt(view.getProgramIdText());
                program.setProgramId(programId);
            } catch (NumberFormatException e) {
                view.displayMessage("Program ID not selected for update.", "Error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        
        return program;
    }

    public void handleRegister() {
        Program program = getProgramFromView(false);
        if (program == null) return;
        
        try {
            remoteService.saveProgram(program);
            view.displayMessage("Program registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            view.clearFields();
            refreshProgramTable();
        } catch (RemoteException e) {
            view.displayMessage("Registration failed (Name might exist): " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleUpdate() {
        if (view.getProgramIdText().isEmpty()) {
            view.displayMessage("Please select a program from the table to update.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Program program = getProgramFromView(true);
        if (program == null) return;
        
        try {
            remoteService.updateProgram(program);
            view.displayMessage("Program updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            view.clearFields();
            refreshProgramTable();
        } catch (RemoteException e) {
            view.displayMessage("Update failed: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleDelete() {
        if (view.getProgramIdText().isEmpty()) {
            view.displayMessage("Please select a program from the table to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int programId;
        try {
            programId = Integer.parseInt(view.getProgramIdText());
        } catch (NumberFormatException e) {
            view.displayMessage("Invalid Program ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(view, 
                "Are you sure you want to delete Program ID " + programId + "? Deleting a program may affect students and courses.", "Confirm Deletion", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                remoteService.deleteProgram(programId);
                view.displayMessage("Program deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                view.clearFields();
                refreshProgramTable();
            } catch (RemoteException e) {
                view.displayMessage("Deletion failed: This program might still have associated records (students, courses).", "RMI Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
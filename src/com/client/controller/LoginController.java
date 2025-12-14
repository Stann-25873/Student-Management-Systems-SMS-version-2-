package com.client.controller;

import com.client.view.LoginView;
import com.client.view.MainMenuView;
import com.client.view.RegisterView;
import com.client.remote.RMIClient;
import com.client.util.SessionManager;
import com.client.util.ValidationUtil;
import com.server.model.User;
import com.server.remote.StudentServiceRemote;

import java.net.MalformedURLException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import javax.swing.JOptionPane;

public class LoginController {

    private final JFrame view; // Utiliser JFrame pour supporter LoginView et RegisterView
    private StudentServiceRemote remoteService;

    public LoginController(JFrame view) {
        this.view = view;
        try {
            this.remoteService = RMIClient.getInstance().getRemoteService();
        } catch (RemoteException | NotBoundException | MalformedURLException e) {
            JOptionPane.showMessageDialog(view, "Connection error: Cannot connect to RMI Server.\nPlease ensure the server is running on localhost:3000.", "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void handleLogin() {
        LoginView loginView = (LoginView) view;
        String username = loginView.getUsername();
        String password = loginView.getPassword();

        if (username.isEmpty() || password.isEmpty()) {
            loginView.displayMessage("Username and Password are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (remoteService == null) {
            loginView.displayMessage("RMI Service is not available.", "System Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User authenticatedUser = remoteService.authenticate(username, password);
            
            if (authenticatedUser != null) {
                SessionManager.getInstance().login(authenticatedUser);
                loginView.displayMessage("Welcome, " + authenticatedUser.getUsername() + "! Role: " + authenticatedUser.getUserRole(), "Login Success", JOptionPane.INFORMATION_MESSAGE);
                
                MainMenuView mainMenu = new MainMenuView();
                mainMenu.setVisible(true);
                loginView.dispose();
            } else {
                loginView.displayMessage("Invalid username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (RemoteException e) {
            loginView.displayMessage("Communication Error with Server: " + e.getMessage(), "RMI Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public void handleRegistration() {
        RegisterView registerView = (RegisterView) view;
        String username = registerView.getUsername();
        String password = registerView.getPassword();
        String confirmPassword = registerView.getConfirmPassword();
        String email = registerView.getEmail();

        if (!ValidationUtil.isFieldNotEmpty(username) || !ValidationUtil.isFieldNotEmpty(password) || !ValidationUtil.isFieldNotEmpty(email)) {
            registerView.displayMessage("All fields must be filled.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            registerView.displayMessage("Password and Confirm Password must match.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
             registerView.displayMessage("Invalid email format.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!ValidationUtil.isPasswordComplex(password)) {
             registerView.displayMessage("Password must be at least 8 characters long and contain uppercase, lowercase, and a number.", "Validation Error (Technical)", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (remoteService == null) {
            registerView.displayMessage("RMI Service is not available.", "System Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            // NOTE: The Server will hash the password before saving it.
            newUser.setPasswordHash(password); 
            newUser.setUserRole("User"); // Default role

            remoteService.registerUser(newUser);
            
            registerView.displayMessage("Registration successful! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
            showLoginView(); // Return to login screen
        } catch (RemoteException e) {
            // This usually catches database issues like "Username or Email already exists" 
            registerView.displayMessage("Registration failed: Username or Email may already exist.", "Registration Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void showRegisterView() {
        RegisterView registerView = new RegisterView();
        registerView.setVisible(true);
        view.dispose();
    }
    
    public void showLoginView() {
        LoginView loginView = new LoginView();
        loginView.setVisible(true);
        view.dispose();
    }
}
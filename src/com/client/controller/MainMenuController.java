package com.client.controller;

import com.client.view.LoginView;
import com.client.view.MainMenuView;
import com.client.util.SessionManager;
import javax.swing.JOptionPane;
import java.awt.CardLayout;

public class MainMenuController {

    private final MainMenuView view;

    public MainMenuController(MainMenuView view) {
        this.view = view;
    }
    
    public void showView(String viewName) {
        CardLayout cl = view.getCardLayout();
        cl.show(view.getCardPanel(), viewName);
        view.setTitle("Student Registration System - " + viewName.replace("View", ""));
        
        // Optional: Call specific controller to refresh data when view changes
        if ("DashboardView".equals(viewName)) {
            // new DashboardController(viewMap.get("DashboardView")).loadData(); 
            // This is how we'd trigger a data load in a real app
        }
    }

    public void handleLogout() {
        int confirmation = JOptionPane.showConfirmDialog(view, 
                "Are you sure you want to log out?", "Confirm Logout", 
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        
        if (confirmation == JOptionPane.YES_OPTION) {
            SessionManager.getInstance().logout();
            LoginView loginView = new LoginView();
            loginView.setVisible(true);
            view.dispose();
        }
    }
}
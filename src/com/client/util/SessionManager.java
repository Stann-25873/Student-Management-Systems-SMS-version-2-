package com.client.util;

import com.server.model.User;

public class SessionManager {

    private static User currentUser;
    private static SessionManager instance;

    private SessionManager() {
        // Private constructor for Singleton
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(User user) {
        currentUser = user;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return isLoggedIn() && "admin".equalsIgnoreCase(currentUser.getUserRole());
    }
}
package com.client.remote;

import com.server.remote.StudentServiceRemote;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.net.MalformedURLException;
import java.rmi.RemoteException;

public class RMIClient {

    private static final String SERVICE_NAME = "StudentRegistrationService";
    private static final String HOST = "localhost";
    private static final int PORT = 3000;
    private static StudentServiceRemote remoteService = null;
    private static RMIClient instance;

    private RMIClient() {
        // Private constructor for Singleton pattern
    }

    public static RMIClient getInstance() {
        if (instance == null) {
            instance = new RMIClient();
        }
        return instance;
    }

    public StudentServiceRemote getRemoteService() throws RemoteException, NotBoundException, MalformedURLException {
        if (remoteService == null) {
            String serviceURL = String.format("rmi://%s:%d/%s", HOST, PORT, SERVICE_NAME);
            System.out.println("Attempting to connect to: " + serviceURL);
            
            // Perform the RMI lookup
            remoteService = (StudentServiceRemote) Naming.lookup(serviceURL);
            System.out.println("RMI service connected successfully.");
        }
        return remoteService;
    }
}
package com.client.util;

import com.server.remote.StudentServiceRemote; // Assurez-vous que le .jar du Serveur est dans le classpath du Client!
import java.rmi.Naming;
import java.rmi.RemoteException;

public class ServiceFactory {

    private static final String RMI_HOST = "localhost"; 
    private static final int RMI_PORT = 3000;          
    private static final String RMI_NAME = "StudentRegistrationService";

    private static StudentServiceRemote remoteService;

    public static StudentServiceRemote getInstance() throws RemoteException {
        if (remoteService == null) {
            String rmiUrl = "rmi://" + RMI_HOST + ":" + RMI_PORT + "/" + RMI_NAME;
            try {
                System.out.println("Tentative de connexion au service RMI: " + rmiUrl);
                remoteService = (StudentServiceRemote) Naming.lookup(rmiUrl);
                System.out.println("Connexion RMI réussie.");
            } catch (Exception e) {
                String errorMessage = "Échec de la connexion au serveur RMI. Veuillez vérifier que le serveur est démarré. Erreur: " + e.getMessage();
                System.err.println(errorMessage);
                e.printStackTrace();
                throw new RemoteException(errorMessage);
            }
        }
        return remoteService;
    }
}
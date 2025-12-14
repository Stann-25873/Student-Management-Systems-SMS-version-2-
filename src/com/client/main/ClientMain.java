package com.client.main;

import com.client.util.ServiceFactory;
import com.client.view.StudentFrame; // Import de la première fenêtre Swing
import java.rmi.RemoteException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class ClientMain {

    public static void main(String[] args) {
        // 1. Initialisation RMI
        try {
            ServiceFactory.getInstance();
            System.out.println("Service RMI initialisé. Démarrage de l'interface Swing...");
            
            // 2. Démarrage de l'interface graphique (GUI)
            SwingUtilities.invokeLater(() -> {
                // Vous démarrez directement le premier écran de gestion (ex: Étudiants)
                StudentFrame studentFrame = new StudentFrame();
                studentFrame.setVisible(true); 
            });
            
        } catch (RemoteException e) {
            // Erreur fatale si le serveur n'est pas trouvé
            System.err.println("FATAL: Impossible de se connecter au serveur RMI.");
            JOptionPane.showMessageDialog(null, 
                "Impossible de se connecter au serveur RMI. Assurez-vous que le serveur est lancé.", 
                "Erreur FATALE", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
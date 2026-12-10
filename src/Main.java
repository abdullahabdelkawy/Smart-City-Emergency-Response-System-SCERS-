
import business.EmergencyManagementSystem;
import presentation.LoginFrame;

import javax.swing.*;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        try {

            EmergencyManagementSystem system =
                    new EmergencyManagementSystem();

            SwingUtilities.invokeLater(() -> {
                LoginFrame login = new LoginFrame(system);
                login.setVisible(true);
            });

        } catch (IOException e) {

            System.err.println(
                    "Application error: " + e.getMessage()
            );
        }
    }
}

import business.EmergencyManagementSystem;
import presentation.LoginFrame;

import javax.swing.*;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        try {
            EmergencyManagementSystem system =
                    new EmergencyManagementSystem();

            // Runs when the application exits.
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    system.close();
                    System.out.println(
                            "All ambulances released and data saved."
                    );
                } catch (IOException e) {
                    System.err.println(
                            "Error saving data during shutdown: "
                                    + e.getMessage()
                    );
                }
            }));

            SwingUtilities.invokeLater(() -> {
                LoginFrame login = new LoginFrame(system);

                // Ensure closing the login window exits the application.
                login.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                login.setVisible(true);
            });

        } catch (IOException e) {
            System.err.println(
                    "Application error: " + e.getMessage()
            );
        }
    }
}
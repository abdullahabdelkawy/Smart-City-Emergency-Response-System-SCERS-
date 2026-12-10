
import business.EmergencyManagementSystem;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        try {

            EmergencyManagementSystem system =
                    new EmergencyManagementSystem();

            System.out.println(
                    "Emergency Management System started successfully!"
            );

            // The GUI will be launched here.

        } catch (IOException e) {

            System.out.println(
                    "Application error: " + e.getMessage()
            );
        }
    }
}

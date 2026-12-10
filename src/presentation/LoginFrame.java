
package presentation;

import business.EmergencyManagementSystem;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final EmergencyManagementSystem system;
    private JComboBox<String> roleBox;

    public LoginFrame(EmergencyManagementSystem system) {

        this.system = system;

        setTitle("Emergency Management System");
        setSize(420, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridLayout(5, 1, 10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );

        JLabel title = new JLabel(
                "Emergency Management System",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 19));

        JLabel instruction = new JLabel(
                "Select your role:",
                SwingConstants.CENTER
        );

        roleBox = new JComboBox<>(new String[]{
                "Emergency Operator",
                "Reporter",
                "Ambulance Team"
        });

        JButton continueButton = new JButton("Continue");

        continueButton.addActionListener(e -> openSelectedScreen());

        mainPanel.add(title);
        mainPanel.add(instruction);
        mainPanel.add(roleBox);
        mainPanel.add(continueButton);

        add(mainPanel);
    }

    private void openSelectedScreen() {

        String selectedRole = (String) roleBox.getSelectedItem();

        switch (selectedRole) {

            case "Emergency Operator":
                new OperatorFrame(system).setVisible(true);
                break;

            case "Reporter":
                new ReporterFrame(system).setVisible(true);
                break;

            case "Ambulance Team":
                new AmbulanceTeamFrame(system).setVisible(true);
                break;
        }

        dispose();
    }
}

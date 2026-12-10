
package presentation;

import business.EmergencyManagementSystem;
import model.Emergency;
import model.Reporter;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;

public class ReporterFrame extends JFrame {

    private final EmergencyManagementSystem system;

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField reporterIDField;
    private JTextField emailField;
    private JTextField phoneField;

    private JTextField incidentIDField;
    private JTextField locationField;
    private JTextField patientsField;

    private JComboBox<String> injuryTypeBox;
    private JComboBox<String> severityBox;

    public ReporterFrame(EmergencyManagementSystem system) {

        this.system = system;

        setTitle("Emergency Reporter");
        setSize(650, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        // =========================
        // TITLE
        // =========================

        JLabel title = new JLabel(
                "Emergency Reporter",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel subtitle = new JLabel(
                "Enter the reporter and emergency information.",
                SwingConstants.CENTER
        );

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.add(title);
        headerPanel.add(subtitle);

        // =========================
        // FORM
        // =========================

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 12, 12));

        firstNameField = new JTextField();
        lastNameField = new JTextField();
        reporterIDField = new JTextField("R001");
        emailField = new JTextField();
        phoneField = new JTextField();

        incidentIDField = new JTextField(generateIncidentID());
        incidentIDField.setEditable(false);

        locationField = new JTextField();
        patientsField = new JTextField();

        injuryTypeBox = new JComboBox<>(new String[]{
                "Fracture",
                "Burn",
                "Cardiac",
                "Respiratory",
                "Accident",
                "Other"
        });

        severityBox = new JComboBox<>(new String[]{
                "Low",
                "Medium",
                "High",
                "Critical"
        });

        addField(formPanel, "First Name:", firstNameField);
        addField(formPanel, "Last Name:", lastNameField);
        addField(formPanel, "Reporter ID:", reporterIDField);
        addField(formPanel, "Email:", emailField);
        addField(formPanel, "Phone Number:", phoneField);

        addField(formPanel, "Incident ID:", incidentIDField);
        addField(formPanel, "Location:", locationField);
        addField(formPanel, "Number of Patients:", patientsField);
        addField(formPanel, "Injury Type:", injuryTypeBox);
        addField(formPanel, "Severity:", severityBox);

        // =========================
        // BUTTONS
        // =========================

        JButton submitButton = new JButton("Submit Emergency");
        JButton logoutButton = new JButton("Back to Role Selection");

        submitButton.addActionListener(e -> submitEmergency());

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame(system).setVisible(true);
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.add(submitButton);
        buttonPanel.add(logoutButton);

        // =========================
        // MAIN LAYOUT
        // =========================

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void addField(
            JPanel panel,
            String label,
            JComponent component
    ) {

        panel.add(new JLabel(label));
        panel.add(component);
    }

    private String generateIncidentID() {

        int number = 1;
        String incidentID;

        do {
            incidentID = String.format("E%03d", number);
            number++;

        } while (system.getEmergencyService()
                .findEmergency(incidentID) != null);

        return incidentID;
    }

    private void submitEmergency() {

        // =========================
        // GET FORM VALUES
        // =========================

        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String reporterID = reporterIDField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        String incidentID = incidentIDField.getText().trim();
        String location = locationField.getText().trim();

        // =========================
        // VALIDATE REQUIRED FIELDS
        // =========================

        if (firstName.isEmpty()
                || lastName.isEmpty()
                || reporterID.isEmpty()
                || email.isEmpty()
                || phone.isEmpty()
                || location.isEmpty()
                || patientsField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please complete all fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // =========================
        // VALIDATE EMAIL
        // =========================

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // =========================
        // VALIDATE PHONE NUMBER
        // =========================

        if (!phone.matches("\\d{11}")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Phone number must contain exactly 11 digits "
                            + "and numbers only.",
                    "Invalid Phone Number",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // =========================
        // VALIDATE PATIENT COUNT
        // =========================

        int numberOfPatients;

        try {

            numberOfPatients = Integer.parseInt(
                    patientsField.getText().trim()
            );

            if (numberOfPatients <= 0) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Number of patients must be a positive integer.",
                    "Invalid Patient Count",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // =========================
        // CREATE OBJECTS
        // =========================

        Reporter reporter = new Reporter(
                firstName,
                lastName,
                email,
                phone,
                reporterID
        );

        Emergency emergency = new Emergency(
                location,
                incidentID,
                numberOfPatients,
                (String) injuryTypeBox.getSelectedItem(),
                (String) severityBox.getSelectedItem(),
                "Pending"
        );

        // =========================
        // SUBMIT EMERGENCY
        // =========================

        Emergency submittedEmergency =
                system.getReporterService().submitEmergency(
                        reporter,
                        emergency
                );

        if (submittedEmergency == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Emergency submission failed. "
                            + "Please check whether the incident ID already exists.",
                    "Submission Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // =========================
        // SAVE DATA
        // =========================

        try {

            system.saveData();

            JOptionPane.showMessageDialog(
                    this,
                    "Emergency reported successfully!\n\n"
                            + "Incident ID: " + incidentID + "\n"
                            + "Location: " + location + "\n"
                            + "Status: Pending",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Emergency was submitted in memory, "
                            + "but could not be saved to the files.\n"
                            + e.getMessage(),
                    "Saving Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void clearForm() {

        firstNameField.setText("");
        lastNameField.setText("");
        reporterIDField.setText("R001");
        emailField.setText("");
        phoneField.setText("");

        incidentIDField.setText(generateIncidentID());
        locationField.setText("");
        patientsField.setText("");

        injuryTypeBox.setSelectedIndex(0);
        severityBox.setSelectedIndex(0);
    }
}

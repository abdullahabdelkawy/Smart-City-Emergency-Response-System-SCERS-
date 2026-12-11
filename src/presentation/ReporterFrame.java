
package presentation;

import business.EmergencyManagementSystem;
import model.Emergency;
import model.Patient;
import model.Reporter;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

public class ReporterFrame extends JFrame {

    private final EmergencyManagementSystem system;

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField reporterIDField;
    private JTextField emailField;
    private JTextField phoneField;

    private JTextField incidentIDField;
    private JComboBox<String> locationBox;
    private JTextField patientsField;

    private JPanel patientPanel;

    private final ArrayList<JComboBox<String>> injuryTypeBoxes =
            new ArrayList<>();

    private final ArrayList<JComboBox<String>> severityBoxes =
            new ArrayList<>();

    private int generatedPatientCount = 0;

    private final String[] locations = {
            "Mokattam",
            "Maadi",
            "Heliopolis",
            "Shorouk",
            "Madinaty"
    };

    private final String[] injuryTypes = {
            "Fracture",
            "Burn",
            "Cardiac",
            "Respiratory",
            "Accident",
            "Other"
    };

    private final String[] severityLevels = {
            "Low",
            "Medium",
            "High",
            "Critical"
    };

    public ReporterFrame(EmergencyManagementSystem system) {

        this.system = system;

        setTitle("Emergency Reporter");
        setSize(850, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(
                new BoxLayout(mainPanel, BoxLayout.Y_AXIS)
        );

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        // HEADER

        JLabel title = new JLabel(
                "Emergency Reporter",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
                "Enter emergency and individual patient information."
        );

        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(title);
        mainPanel.add(Box.createVerticalStrut(5));
        mainPanel.add(subtitle);
        mainPanel.add(Box.createVerticalStrut(20));

        // REPORTER INFORMATION

        JPanel reporterPanel =
                new JPanel(new GridLayout(0, 2, 10, 10));

        reporterPanel.setBorder(
                BorderFactory.createTitledBorder("Reporter Information")
        );

        firstNameField = new JTextField();
        lastNameField = new JTextField();

        reporterIDField = new JTextField(
                system.getReporterService().generateReporterID()
        );
        reporterIDField.setEditable(false);

        reporterIDField.setBackground(
                UIManager.getColor("TextField.inactiveBackground")
        );

        emailField = new JTextField();
        phoneField = new JTextField();

        addField(reporterPanel, "First Name:", firstNameField);
        addField(reporterPanel, "Last Name:", lastNameField);
        addField(reporterPanel, "Reporter ID:", reporterIDField);
        addField(reporterPanel, "Email:", emailField);
        addField(reporterPanel, "Phone Number:", phoneField);

        mainPanel.add(reporterPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // EMERGENCY INFORMATION

        JPanel emergencyPanel =
                new JPanel(new GridLayout(0, 2, 10, 10));

        emergencyPanel.setBorder(
                BorderFactory.createTitledBorder("Emergency Information")
        );

        incidentIDField = new JTextField(generateIncidentID());
        incidentIDField.setEditable(false);

        locationBox = new JComboBox<>(locations);
        locationBox.setSelectedIndex(-1);

        patientsField = new JTextField();

        addField(emergencyPanel, "Incident ID:", incidentIDField);
        addField(emergencyPanel, "Location:", locationBox);
        addField(emergencyPanel, "Number of Patients:", patientsField);

        JButton generateButton =
                new JButton("Generate Patient Fields");

        emergencyPanel.add(new JLabel("Patient Details:"));
        emergencyPanel.add(generateButton);

        mainPanel.add(emergencyPanel);
        mainPanel.add(Box.createVerticalStrut(15));

        // PATIENT DETAILS

        patientPanel = new JPanel();

        patientPanel.setLayout(
                new BoxLayout(patientPanel, BoxLayout.Y_AXIS)
        );

        patientPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Individual Patient Details"
                )
        );

        patientPanel.add(new JLabel(
                "Enter the number of patients and generate their fields."
        ));

        mainPanel.add(patientPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // BUTTONS

        JButton submitButton = new JButton("Submit Emergency");

        JButton logoutButton =
                new JButton("Back to Role Selection");

        generateButton.addActionListener(
                e -> generatePatientFields()
        );

        submitButton.addActionListener(
                e -> submitEmergency()
        );

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame(system).setVisible(true);
        });

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.add(submitButton);
        buttonPanel.add(logoutButton);

        mainPanel.add(buttonPanel);

        JScrollPane scrollPane = new JScrollPane(mainPanel);

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane);
    }

    // ADD FORM FIELD

    private void addField(
            JPanel panel,
            String label,
            JComponent component
    ) {

        panel.add(new JLabel(label));
        panel.add(component);
    }

    // GENERATE INCIDENT ID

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

    // GENERATE UNIQUE PATIENT ID

    private String generatePatientID(
            ArrayList<Patient> newPatients
    ) {

        int number = 1;
        String patientID;

        do {

            patientID = String.format("P%03d", number);
            number++;

        } while (
                system.getPatientService().findPatient(patientID) != null
                        || containsPatientID(newPatients, patientID)
        );

        return patientID;
    }

    // CHECK PATIENTS CREATED IN CURRENT EMERGENCY

    private boolean containsPatientID(
            ArrayList<Patient> patients,
            String patientID
    ) {

        for (Patient patient : patients) {

            if (patient.getPatient_ID().equals(patientID)) {
                return true;
            }
        }

        return false;
    }

    // GENERATE PATIENT FIELDS

    private void generatePatientFields() {

        int numberOfPatients;

        try {

            numberOfPatients = Integer.parseInt(
                    patientsField.getText().trim()
            );

            if (numberOfPatients <= 0 || numberOfPatients > 20) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid number of patients between 1 and 20.",
                    "Invalid Patient Count",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        injuryTypeBoxes.clear();
        severityBoxes.clear();

        patientPanel.removeAll();

        patientPanel.add(new JLabel(
                "Select the injury type and severity for each patient."
        ));

        patientPanel.add(Box.createVerticalStrut(10));

        for (int i = 0; i < numberOfPatients; i++) {

            JPanel individualPanel =
                    new JPanel(new GridLayout(2, 2, 10, 8));

            individualPanel.setBorder(
                    BorderFactory.createTitledBorder(
                            "Patient " + (i + 1)
                    )
            );

            JComboBox<String> injuryTypeBox =
                    new JComboBox<>(injuryTypes);

            JComboBox<String> severityBox =
                    new JComboBox<>(severityLevels);

            injuryTypeBoxes.add(injuryTypeBox);
            severityBoxes.add(severityBox);

            individualPanel.add(new JLabel("Injury Type:"));
            individualPanel.add(injuryTypeBox);

            individualPanel.add(new JLabel("Severity:"));
            individualPanel.add(severityBox);

            individualPanel.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 100)
            );

            patientPanel.add(individualPanel);
            patientPanel.add(Box.createVerticalStrut(8));
        }

        generatedPatientCount = numberOfPatients;

        patientPanel.revalidate();
        patientPanel.repaint();
    }

    // VALIDATE NAME

    private boolean isValidName(String name) {

        return name.matches(
                "^[\\p{L}]+(?:[ '\\u002D][\\p{L}]+)*$"
        );
    }

    // SUBMIT EMERGENCY

    private void submitEmergency() {

        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String reporterID = reporterIDField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        String incidentID = incidentIDField.getText().trim();

        String location = (String) locationBox.getSelectedItem();

        // Validate required fields.

        if (firstName.isEmpty()
                || lastName.isEmpty()
                || reporterID.isEmpty()
                || email.isEmpty()
                || phone.isEmpty()
                || location == null
                || patientsField.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please complete all fields and select a location.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Validate first name.

        if (!isValidName(firstName)) {

            JOptionPane.showMessageDialog(
                    this,
                    "First name must contain letters only.\n"
                            + "Spaces, hyphens and apostrophes are allowed.",
                    "Invalid First Name",
                    JOptionPane.WARNING_MESSAGE
            );

            firstNameField.requestFocus();
            return;
        }

        // Validate last name.

        if (!isValidName(lastName)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Last name must contain letters only.\n"
                            + "Spaces, hyphens and apostrophes are allowed.",
                    "Invalid Last Name",
                    JOptionPane.WARNING_MESSAGE
            );

            lastNameField.requestFocus();
            return;
        }

        // Validate email.

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.\\w{2,}$")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid email address.",
                    "Invalid Email",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Validate phone.

        if (!phone.matches("\\d{11}")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Phone number must contain exactly 11 digits.",
                    "Invalid Phone Number",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Validate patient count.

        int numberOfPatients;

        try {

            numberOfPatients = Integer.parseInt(
                    patientsField.getText().trim()
            );

            if (numberOfPatients <= 0 || numberOfPatients > 20) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter a valid number of patients between 1 and 20.",
                    "Invalid Patient Count",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Ensure patient fields were generated.

        if (generatedPatientCount != numberOfPatients
                || injuryTypeBoxes.size() != numberOfPatients
                || severityBoxes.size() != numberOfPatients) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please click Generate Patient Fields first.",
                    "Patient Details Missing",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Check reporter ID is still valid.

        if (system.getReporterService().findReporter(reporterID) != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Reporter ID already exists. Please reopen the form.",
                    "Duplicate Reporter ID",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Create reporter.

        Reporter reporter = new Reporter(
                firstName,
                lastName,
                email,
                phone,
                reporterID
        );

        // Create patients with unique IDs.

        ArrayList<Patient> patients = new ArrayList<>();

        for (int i = 0; i < numberOfPatients; i++) {

            String patientID = generatePatientID(patients);

            String injuryType =
                    (String) injuryTypeBoxes.get(i).getSelectedItem();

            String severity =
                    (String) severityBoxes.get(i).getSelectedItem();

            Patient patient = new Patient(
                    patientID,
                    injuryType,
                    severity
            );

            patients.add(patient);
        }

        // Create emergency.

        Emergency emergency = new Emergency(
                location,
                incidentID,
                numberOfPatients,
                "Multiple",
                "Multiple",
                "Pending"
        );

        // Submit emergency, reporter and patients.

        Emergency submittedEmergency =
                system.getReporterService().submitEmergency(
                        reporter,
                        emergency,
                        patients
                );

        if (submittedEmergency == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Emergency submission failed. Please check the IDs.",
                    "Submission Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Save data.

        try {

            system.saveData();

            StringBuilder confirmation = new StringBuilder();

            confirmation.append("Emergency reported successfully!\n\n");

            confirmation.append("Reporter ID: ")
                    .append(reporterID).append("\n");

            confirmation.append("Incident ID: ")
                    .append(incidentID).append("\n");

            confirmation.append("Location: ")
                    .append(location).append("\n");

            confirmation.append("Patients: ")
                    .append(numberOfPatients).append("\n\n");

            for (int i = 0; i < patients.size(); i++) {

                Patient patient = patients.get(i);

                confirmation.append("Patient ")
                        .append(i + 1).append(": ")
                        .append(patient.getPatient_ID()).append("\n");

                confirmation.append("Injury: ")
                        .append(patient.getInjuryType()).append("\n");

                confirmation.append("Severity: ")
                        .append(patient.getSeverity()).append("\n\n");
            }

            JOptionPane.showMessageDialog(
                    this,
                    confirmation.toString(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearForm();

        } catch (IOException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Emergency was submitted but could not be saved.\n"
                            + e.getMessage(),
                    "Saving Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // CLEAR FORM

    private void clearForm() {

        firstNameField.setText("");
        lastNameField.setText("");

        reporterIDField.setText(
                system.getReporterService().generateReporterID()
        );

        emailField.setText("");
        phoneField.setText("");

        incidentIDField.setText(generateIncidentID());
        locationBox.setSelectedIndex(-1);
        patientsField.setText("");

        injuryTypeBoxes.clear();
        severityBoxes.clear();

        generatedPatientCount = 0;

        patientPanel.removeAll();

        patientPanel.add(new JLabel(
                "Enter the number of patients and generate their fields."
        ));

        patientPanel.revalidate();
        patientPanel.repaint();
    }
}

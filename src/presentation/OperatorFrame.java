
package presentation;

import business.EmergencyManagementSystem;
import model.Ambulance;
import model.Emergency;
import model.Patient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class OperatorFrame extends JFrame {

    private final EmergencyManagementSystem system;

    private JTable emergencyTable;
    private DefaultTableModel tableModel;

    private JComboBox<AmbulanceOption> ambulanceBox;
    private JComboBox<String> statusBox;

    private String selectedIncidentID;

    public OperatorFrame(EmergencyManagementSystem system) {

        this.system = system;

        setTitle("Emergency Operator");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel title = new JLabel(
                "Emergency Operator Dashboard",
                SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel subtitle = new JLabel(
                "Review and manage active emergencies.",
                SwingConstants.CENTER
        );

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.add(title);
        headerPanel.add(subtitle);

        String[] columns = {
                "Incident ID",
                "Location",
                "Patients",
                "Injury Type",
                "Severity",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        emergencyTable = new JTable(tableModel);
        emergencyTable.setRowHeight(25);
        emergencyTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        emergencyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {

                int selectedRow = emergencyTable.getSelectedRow();

                if (selectedRow != -1) {
                    int modelRow =
                            emergencyTable.convertRowIndexToModel(selectedRow);

                    selectedIncidentID =
                            tableModel.getValueAt(modelRow, 0).toString();
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(emergencyTable);

        JButton reviewButton = new JButton("Review Details");
        JButton verifyButton = new JButton("Verify Emergency");
        JButton assignButton = new JButton("Assign Ambulance");
        JButton updateButton = new JButton("Update Status");
        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Back to Role Selection");

        ambulanceBox = new JComboBox<>();

        statusBox = new JComboBox<>(new String[]{
                "Pending",
                "Verified",
                "In Progress",
                "Completed"
        });

        reviewButton.addActionListener(e -> reviewEmergency());
        verifyButton.addActionListener(e -> verifyEmergency());
        assignButton.addActionListener(e -> assignAmbulance());
        updateButton.addActionListener(e -> updateStatus());
        refreshButton.addActionListener(e -> refreshData());

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame(system).setVisible(true);
        });

        JPanel leftPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        leftPanel.add(reviewButton);
        leftPanel.add(new JLabel("Assign Ambulance:"));
        leftPanel.add(ambulanceBox);
        leftPanel.add(assignButton);
        leftPanel.add(refreshButton);

        JPanel rightPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        rightPanel.add(verifyButton);
        rightPanel.add(new JLabel("Update Status:"));
        rightPanel.add(statusBox);
        rightPanel.add(updateButton);
        rightPanel.add(logoutButton);

        JPanel controlPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        controlPanel.add(leftPanel);
        controlPanel.add(rightPanel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tableScroll, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshData();
    }

    private static class AmbulanceOption {

        private final Ambulance ambulance;

        public AmbulanceOption(Ambulance ambulance) {
            this.ambulance = ambulance;
        }

        public String getAmbulanceID() {
            return ambulance.getAmbulance_ID();
        }

        @Override
        public String toString() {
            return ambulance.getAmbulance_ID()
                    + " - Capacity: "
                    + ambulance.getPatientCapacity()
                    + " patients";
        }
    }

    private String getSelectedIncidentID() {

        int selectedRow = emergencyTable.getSelectedRow();

        if (selectedRow != -1) {
            int modelRow =
                    emergencyTable.convertRowIndexToModel(selectedRow);

            selectedIncidentID =
                    tableModel.getValueAt(modelRow, 0).toString();
        }

        if (selectedIncidentID == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an emergency first.",
                    "No Emergency Selected",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        Emergency emergency =
                system.getEmergencyService().findEmergency(
                        selectedIncidentID
                );

        if (emergency == null) {
            selectedIncidentID = null;

            JOptionPane.showMessageDialog(
                    this,
                    "Emergency not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return null;
        }

        // Prevent actions on completed emergencies.
        if (emergency.getCurrentStatus().equalsIgnoreCase("Completed")) {

            selectedIncidentID = null;
            refreshData();

            JOptionPane.showMessageDialog(
                    this,
                    "This emergency is already completed and cannot be modified.",
                    "Completed Emergency",
                    JOptionPane.WARNING_MESSAGE
            );

            return null;
        }

        return selectedIncidentID;
    }

    // REVIEW EMERGENCY

    private void reviewEmergency() {

        String incidentID = getSelectedIncidentID();
        if (incidentID == null) return;

        Emergency emergency =
                system.getEmergencyOperatorService()
                        .reviewEmergency(incidentID);

        if (emergency == null) return;

        StringBuilder details = new StringBuilder();

        details.append("Incident ID: ")
                .append(emergency.getIncidentID())
                .append("\nLocation: ")
                .append(emergency.getLocation())
                .append("\nNumber of Patients: ")
                .append(emergency.getNumPatients())
                .append("\nStatus: ")
                .append(emergency.getCurrentStatus())
                .append("\n\nPATIENT DETAILS\n");

        if (emergency.getPatients() == null
                || emergency.getPatients().isEmpty()) {

            details.append("\nNo individual patient records found.");

        } else {

            int count = 1;

            for (Patient patient : emergency.getPatients()) {

                details.append("\nPatient ")
                        .append(count++)
                        .append("\nPatient ID: ")
                        .append(patient.getPatient_ID())
                        .append("\nInjury Type: ")
                        .append(patient.getInjuryType())
                        .append("\nSeverity: ")
                        .append(patient.getSeverity())
                        .append("\nHospital Required: ")
                        .append(patient.isRequires_hosp()
                                ? "Yes" : "Not yet decided")
                        .append("\n-------------------------");
            }
        }

        JTextArea detailsArea = new JTextArea(details.toString());
        detailsArea.setEditable(false);
        detailsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        detailsArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(detailsArea);
        scrollPane.setPreferredSize(new Dimension(450, 350));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Emergency Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // VERIFY EMERGENCY

    private void verifyEmergency() {

        String incidentID = getSelectedIncidentID();
        if (incidentID == null) return;

        boolean success =
                system.getEmergencyOperatorService()
                        .verifyEmergency(incidentID);

        if (success) {
            refreshData();
            saveChanges();

            JOptionPane.showMessageDialog(
                    this,
                    "Emergency verified successfully.\n"
                            + "Status has automatically changed to Verified."
            );

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Emergency verification failed.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ASSIGN AMBULANCE

    private void assignAmbulance() {

        String incidentID = getSelectedIncidentID();
        if (incidentID == null) return;

        AmbulanceOption selectedOption =
                (AmbulanceOption) ambulanceBox.getSelectedItem();

        if (selectedOption == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No available ambulance selected.",
                    "Assignment Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String ambulanceID = selectedOption.getAmbulanceID();

        boolean success =
                system.getEmergencyOperatorService().assignAmbulance(
                        incidentID,
                        ambulanceID
                );

        if (success) {
            saveChanges();
            refreshData();

            JOptionPane.showMessageDialog(
                    this,
                    "Ambulance " + ambulanceID
                            + " assigned successfully."
            );

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Ambulance assignment failed. "
                            + "Check availability and patient capacity.",
                    "Assignment Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // UPDATE STATUS

    private void updateStatus() {

        String incidentID = getSelectedIncidentID();
        if (incidentID == null) return;

        String status = (String) statusBox.getSelectedItem();

        boolean success =
                system.getEmergencyOperatorService().updateStatus(
                        incidentID,
                        status
                );

        if (success) {
            saveChanges();
            refreshData();

            JOptionPane.showMessageDialog(
                    this,
                    "Emergency status updated successfully."
            );

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not update emergency status.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // REFRESH TABLE AND PRESERVE SELECTION

    private void refreshData() {

        int selectedRow = emergencyTable.getSelectedRow();

        if (selectedRow != -1) {
            int modelRow =
                    emergencyTable.convertRowIndexToModel(selectedRow);

            selectedIncidentID =
                    tableModel.getValueAt(modelRow, 0).toString();
        }

        tableModel.setRowCount(0);

        for (Emergency emergency :
                system.getEmergencyService().getEmergencies()) {

            // Do not display completed emergencies.
            if (emergency.getCurrentStatus().equalsIgnoreCase("Completed")) {
                continue;
            }

            String injuryType = emergency.getInjuryType();
            String severity = emergency.getSeverity();

            if (emergency.getPatients() != null
                    && emergency.getPatients().size() == 1) {

                Patient patient = emergency.getPatients().get(0);

                injuryType = patient.getInjuryType();
                severity = patient.getSeverity();

            } else if (emergency.getPatients() != null
                    && emergency.getPatients().size() > 1) {

                injuryType = "Multiple";
                severity = "Multiple";
            }

            tableModel.addRow(new Object[]{
                    emergency.getIncidentID(),
                    emergency.getLocation(),
                    emergency.getNumPatients(),
                    injuryType,
                    severity,
                    emergency.getCurrentStatus()
            });
        }

        boolean selectionRestored = false;

        if (selectedIncidentID != null) {

            for (int row = 0; row < tableModel.getRowCount(); row++) {

                String incidentID =
                        tableModel.getValueAt(row, 0).toString();

                if (incidentID.equals(selectedIncidentID)) {
                    emergencyTable.setRowSelectionInterval(row, row);
                    selectionRestored = true;
                    break;
                }
            }
        }

        if (!selectionRestored) {
            emergencyTable.clearSelection();
            selectedIncidentID = null;
        }

        // Refresh available ambulances.
        String previousAmbulanceID = null;

        AmbulanceOption previousOption =
                (AmbulanceOption) ambulanceBox.getSelectedItem();

        if (previousOption != null) {
            previousAmbulanceID =
                    previousOption.getAmbulanceID();
        }

        ambulanceBox.removeAllItems();

        int restoredAmbulanceIndex = -1;

        for (Ambulance ambulance :
                system.getAmbulanceService().getAmbulances()) {

            if (ambulance.isAvailable()) {

                ambulanceBox.addItem(new AmbulanceOption(ambulance));

                if (ambulance.getAmbulance_ID()
                        .equals(previousAmbulanceID)) {

                    restoredAmbulanceIndex =
                            ambulanceBox.getItemCount() - 1;
                }
            }
        }

        if (restoredAmbulanceIndex != -1) {
            ambulanceBox.setSelectedIndex(restoredAmbulanceIndex);
        }
    }

    // SAVE CHANGES

    private void saveChanges() {

        try {
            system.saveData();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not save changes: " + e.getMessage(),
                    "Saving Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

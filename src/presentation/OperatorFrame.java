
package presentation;

import business.EmergencyManagementSystem;
import model.Ambulance;
import model.Emergency;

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

        // =========================
        // HEADER
        // =========================

        JLabel title = new JLabel(
                "Emergency Operator Dashboard",
                SwingConstants.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel subtitle = new JLabel(
                "Review and manage reported emergencies.",
                SwingConstants.CENTER
        );

        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        headerPanel.add(title);
        headerPanel.add(subtitle);

        // =========================
        // EMERGENCY TABLE
        // =========================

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

        JScrollPane tableScroll = new JScrollPane(emergencyTable);

        // =========================
        // BUTTONS AND DROPDOWNS
        // =========================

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

        // =========================
        // LEFT CONTROL PANEL
        // =========================

        JPanel leftPanel = new JPanel(
                new GridLayout(0, 1, 8, 8)
        );

        leftPanel.add(reviewButton);

        leftPanel.add(new JLabel("Assign Ambulance:"));
        leftPanel.add(ambulanceBox);
        leftPanel.add(assignButton);

        leftPanel.add(refreshButton);

        // =========================
        // RIGHT CONTROL PANEL
        // =========================

        JPanel rightPanel = new JPanel(
                new GridLayout(0, 1, 8, 8)
        );

        rightPanel.add(verifyButton);

        rightPanel.add(new JLabel("Update Status:"));
        rightPanel.add(statusBox);
        rightPanel.add(updateButton);

        rightPanel.add(logoutButton);

        // =========================
        // COMBINE CONTROL PANELS
        // =========================

        JPanel controlPanel = new JPanel(
                new GridLayout(1, 2, 15, 0)
        );

        controlPanel.add(leftPanel);
        controlPanel.add(rightPanel);

        // =========================
        // MAIN LAYOUT
        // =========================

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tableScroll, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshData();
    }

    // =========================
    // AMBULANCE DROPDOWN OPTION
    // =========================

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

    // =========================
    // GET SELECTED INCIDENT
    // =========================

    private String getSelectedIncidentID() {

        int selectedRow = emergencyTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an emergency first.",
                    "No Emergency Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return null;
        }

        int modelRow = emergencyTable.convertRowIndexToModel(selectedRow);

        return tableModel.getValueAt(modelRow, 0).toString();
    }

    // =========================
    // REVIEW EMERGENCY
    // =========================

    private void reviewEmergency() {

        String incidentID = getSelectedIncidentID();

        if (incidentID == null) {
            return;
        }

        Emergency emergency =
                system.getOperatorService().reviewEmergency(incidentID);

        if (emergency == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Emergency not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        String details =
                "Incident ID: " + emergency.getIncidentID()
                        + "\nLocation: " + emergency.getLocation()
                        + "\nNumber of Patients: " + emergency.getNumPatients()
                        + "\nInjury Type: " + emergency.getInjuryType()
                        + "\nSeverity: " + emergency.getSeverity()
                        + "\nStatus: " + emergency.getCurrentStatus();

        JOptionPane.showMessageDialog(
                this,
                details,
                "Emergency Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =========================
    // VERIFY EMERGENCY
    // =========================

    private void verifyEmergency() {

        String incidentID = getSelectedIncidentID();

        if (incidentID == null) {
            return;
        }

        boolean success =
                system.getOperatorService().verifyEmergency(incidentID);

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

    // =========================
    // ASSIGN AMBULANCE
    // =========================

    private void assignAmbulance() {

        String incidentID = getSelectedIncidentID();

        if (incidentID == null) {
            return;
        }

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
                system.getOperatorService().assignAmbulance(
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

    // =========================
    // UPDATE EMERGENCY STATUS
    // =========================

    private void updateStatus() {

        String incidentID = getSelectedIncidentID();

        if (incidentID == null) {
            return;
        }

        String status = (String) statusBox.getSelectedItem();

        boolean success =
                system.getOperatorService().updateStatus(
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

    // =========================
    // REFRESH TABLE AND AMBULANCES
    // =========================

    private void refreshData() {

        tableModel.setRowCount(0);

        for (Emergency emergency :
                system.getEmergencyService().getEmergencies()) {

            tableModel.addRow(new Object[]{
                    emergency.getIncidentID(),
                    emergency.getLocation(),
                    emergency.getNumPatients(),
                    emergency.getInjuryType(),
                    emergency.getSeverity(),
                    emergency.getCurrentStatus()
            });
        }

        ambulanceBox.removeAllItems();

        for (Ambulance ambulance :
                system.getAmbulanceService().getAmbulances()) {

            if (ambulance.isAvailable()) {
                ambulanceBox.addItem(new AmbulanceOption(ambulance));
            }
        }
    }

    // =========================
    // SAVE CHANGES
    // =========================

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

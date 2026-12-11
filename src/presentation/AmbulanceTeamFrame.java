
package presentation;

import business.EmergencyManagementSystem;
import model.Emergency;
import model.Hospital;
import model.Patient;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

public class AmbulanceTeamFrame extends JFrame {

    private final EmergencyManagementSystem system;

    private JTable emergencyTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusBox;

    private String selectedHospitalID;
    private String selectedHospitalIncidentID;
    private String selectedIncidentID;

    public AmbulanceTeamFrame(EmergencyManagementSystem system) {

        this.system = system;

        setTitle("Ambulance Team");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        JLabel title = new JLabel(
                "Ambulance Team Dashboard",
                SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel subtitle = new JLabel(
                "View emergencies and manage patient transportation.",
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
                "Status",
                "Hospital"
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
                int row = emergencyTable.getSelectedRow();

                if (row == -1) {
                    selectedIncidentID = null;
                } else {
                    int modelRow =
                            emergencyTable.convertRowIndexToModel(row);

                    selectedIncidentID =
                            tableModel.getValueAt(modelRow, 0).toString();
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(emergencyTable);

        JButton viewButton = new JButton("View Emergency Details");
        JButton hospitalButton = new JButton("View All Hospitals");
        JButton admitButton = new JButton("Admit Patients");
        JButton updateButton = new JButton("Update Status");
        JButton refreshButton = new JButton("Refresh");
        JButton logoutButton = new JButton("Back to Role Selection");

        statusBox = new JComboBox<>(new String[]{
                "Verified",
                "In Progress",
                "Completed"
        });

        viewButton.addActionListener(e -> viewEmergency());
        hospitalButton.addActionListener(e -> findHospital());
        admitButton.addActionListener(e -> admitPatients());
        updateButton.addActionListener(e -> updateStatus());
        refreshButton.addActionListener(e -> refreshData());

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame(system).setVisible(true);
        });

        JPanel leftPanel = new JPanel(new GridLayout(0, 1, 8, 8));

        leftPanel.add(viewButton);
        leftPanel.add(hospitalButton);
        leftPanel.add(admitButton);
        leftPanel.add(refreshButton);

        JPanel rightPanel = new JPanel(new GridLayout(0, 1, 8, 8));

        rightPanel.add(new JLabel("Update Emergency Status:"));
        rightPanel.add(statusBox);
        rightPanel.add(updateButton);
        rightPanel.add(logoutButton);

        JPanel controlPanel = new JPanel(
                new GridLayout(1, 2, 15, 0)
        );

        controlPanel.add(leftPanel);
        controlPanel.add(rightPanel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tableScroll, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);

        add(mainPanel);

        refreshData();
    }

    // GET SELECTED EMERGENCY AND CHECK ITS STATUS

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

        int modelRow =
                emergencyTable.convertRowIndexToModel(selectedRow);

        String incidentID =
                tableModel.getValueAt(modelRow, 0).toString();

        Emergency emergency =
                system.getAmbulanceTeamService().getIncident(incidentID);

        if (emergency == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Emergency not found. Please refresh the dashboard."
            );

            refreshData();
            return null;
        }

        if (emergency.getCurrentStatus() != null
                && emergency.getCurrentStatus().equalsIgnoreCase("Completed")) {

            selectedIncidentID = null;

            JOptionPane.showMessageDialog(
                    this,
                    "This emergency has already been completed and can no longer be managed.",
                    "Emergency Completed",
                    JOptionPane.WARNING_MESSAGE
            );

            refreshData();
            return null;
        }

        selectedIncidentID = incidentID;
        return incidentID;
    }

    // VIEW EMERGENCY AND INDIVIDUAL PATIENT DETAILS

    private void viewEmergency() {

        String incidentID = getSelectedIncidentID();

        if (incidentID == null) {
            return;
        }

        Emergency emergency =
                system.getAmbulanceTeamService().getIncident(incidentID);

        if (emergency == null) {
            return;
        }

        String hospitalName = "Not assigned";

        if (emergency.getHospital_ID() != null) {

            Hospital hospital =
                    system.getAmbulanceTeamService().getHospital(
                            emergency.getHospital_ID()
                    );

            if (hospital != null) {
                hospitalName = hospital.getHospital_name();
            }
        }

        StringBuilder details = new StringBuilder();

        details.append("Incident ID: ")
                .append(emergency.getIncidentID())
                .append("\nLocation: ")
                .append(emergency.getLocation())
                .append("\nNumber of Patients: ")
                .append(emergency.getNumPatients())
                .append("\nCurrent Status: ")
                .append(emergency.getCurrentStatus())
                .append("\nHospital: ")
                .append(hospitalName)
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

    // VIEW ALL HOSPITALS AND CHOOSE ONE

    private void findHospital() {

        String incidentID = getSelectedIncidentID();

        if (incidentID == null) {
            return;
        }

        Emergency emergency =
                system.getAmbulanceTeamService().getIncident(incidentID);

        if (emergency == null) {
            return;
        }

        if (emergency.getHospital_ID() != null) {

            Hospital assignedHospital =
                    system.getAmbulanceTeamService()
                            .getAssignedHospital(incidentID);

            String name = assignedHospital == null
                    ? "Unknown hospital"
                    : assignedHospital.getHospital_name();

            JOptionPane.showMessageDialog(
                    this,
                    "This emergency has already been admitted to:\n" + name,
                    "Already Admitted",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        if (!incidentID.equals(selectedHospitalIncidentID)) {
            selectedHospitalID = null;
            selectedHospitalIncidentID = incidentID;
        }

        StringBuilder requiredSpecialties = new StringBuilder();

        if (emergency.getPatients() != null) {

            for (Patient patient : emergency.getPatients()) {

                String injury = patient.getInjuryType();

                if (injury != null && !injury.trim().isEmpty()) {

                    if (requiredSpecialties.length() > 0) {
                        requiredSpecialties.append(", ");
                    }

                    requiredSpecialties.append(injury);
                }
            }
        }

        if (requiredSpecialties.length() == 0) {
            requiredSpecialties.append(emergency.getInjuryType());
        }

        JDialog dialog = new JDialog(
                this,
                "All Available Hospitals",
                true
        );

        dialog.setSize(1050, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel(
                "Hospitals in the System - Emergency: " + incidentID,
                SwingConstants.CENTER
        );
        heading.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel requirement = new JLabel(
                "Required beds: " + emergency.getNumPatients()
                        + " | Required specialties: " + requiredSpecialties,
                SwingConstants.CENTER
        );

        JPanel header = new JPanel(new GridLayout(2, 1, 5, 5));
        header.add(heading);
        header.add(requirement);

        String[] columns = {
                "Hospital ID",
                "Hospital Name",
                "Location",
                "Available Beds",
                "Emergency Capacity",
                "Specialties",
                "Suitability"
        };

        DefaultTableModel hospitalModel =
                new DefaultTableModel(columns, 0) {

                    @Override
                    public boolean isCellEditable(int row, int column) {
                        return false;
                    }
                };

        JTable hospitalTable = new JTable(hospitalModel);
        hospitalTable.setRowHeight(28);
        hospitalTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        for (Hospital hospital :
                system.getAmbulanceTeamService().getAllHospitals()) {

            String suitability =
                    system.getAmbulanceTeamService()
                            .getHospitalSuitabilityReason(
                                    incidentID,
                                    hospital.getHospital_ID()
                            );

            hospitalModel.addRow(new Object[]{
                    hospital.getHospital_ID(),
                    hospital.getHospital_name(),
                    hospital.getLocation(),
                    hospital.getAvailableBeds(),
                    hospital.getEmergencyCapacity(),
                    String.join(", ", hospital.getMedicalSpecialists()),
                    suitability
            });
        }

        JScrollPane scrollPane = new JScrollPane(hospitalTable);

        JButton detailsButton = new JButton("View Hospital Details");
        JButton chooseButton = new JButton("Choose Hospital");
        JButton closeButton = new JButton("Close");

        detailsButton.addActionListener(e -> {

            int row = hospitalTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Please select a hospital first."
                );
                return;
            }

            int modelRow = hospitalTable.convertRowIndexToModel(row);

            String hospitalID =
                    hospitalModel.getValueAt(modelRow, 0).toString();

            Hospital hospital =
                    system.getAmbulanceTeamService().getHospital(hospitalID);

            if (hospital == null) {
                return;
            }

            String suitability =
                    system.getAmbulanceTeamService()
                            .getHospitalSuitabilityReason(
                                    incidentID,
                                    hospitalID
                            );

            String details =
                    "Hospital ID: " + hospital.getHospital_ID()
                            + "\nHospital Name: " + hospital.getHospital_name()
                            + "\nLocation: " + hospital.getLocation()
                            + "\nAvailable Beds: " + hospital.getAvailableBeds()
                            + "\nEmergency Capacity: " + hospital.getEmergencyCapacity()
                            + "\nMedical Specialties: "
                            + String.join(", ", hospital.getMedicalSpecialists())
                            + "\n\nSuitability: " + suitability;

            JOptionPane.showMessageDialog(
                    dialog,
                    details,
                    "Hospital Details",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        chooseButton.addActionListener(e -> {

            // Recheck in case the emergency was completed while this
            // hospital-selection dialog was open.
            Emergency latestEmergency =
                    system.getAmbulanceTeamService().getIncident(incidentID);

            if (latestEmergency == null
                    || "Completed".equalsIgnoreCase(
                    latestEmergency.getCurrentStatus())) {

                JOptionPane.showMessageDialog(
                        dialog,
                        "This emergency has been completed and can no longer be managed.",
                        "Emergency Completed",
                        JOptionPane.WARNING_MESSAGE
                );

                dialog.dispose();
                refreshData();
                return;
            }

            int row = hospitalTable.getSelectedRow();

            if (row == -1) {
                JOptionPane.showMessageDialog(
                        dialog,
                        "Please select a hospital first."
                );
                return;
            }

            int modelRow = hospitalTable.convertRowIndexToModel(row);

            String hospitalID =
                    hospitalModel.getValueAt(modelRow, 0).toString();

            boolean suitable =
                    system.getAmbulanceTeamService()
                            .isHospitalSuitable(incidentID, hospitalID);

            if (!suitable) {

                String reason =
                        system.getAmbulanceTeamService()
                                .getHospitalSuitabilityReason(
                                        incidentID,
                                        hospitalID
                                );

                JOptionPane.showMessageDialog(
                        dialog,
                        "This hospital cannot receive this emergency.\n\n"
                                + reason,
                        "Hospital Not Suitable",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            selectedHospitalID = hospitalID;
            selectedHospitalIncidentID = incidentID;

            Hospital selectedHospital =
                    system.getAmbulanceTeamService().getHospital(hospitalID);

            JOptionPane.showMessageDialog(
                    dialog,
                    "Selected hospital: "
                            + selectedHospital.getHospital_name(),
                    "Hospital Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );

            dialog.dispose();
        });

        closeButton.addActionListener(e -> dialog.dispose());

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(detailsButton);
        buttons.add(chooseButton);
        buttons.add(closeButton);

        dialog.add(header, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    // ADMIT PATIENTS

    private void admitPatients() {

        String incidentID = getSelectedIncidentID();

        if (incidentID == null) {
            return;
        }

        Emergency emergency =
                system.getAmbulanceTeamService().getIncident(incidentID);

        if (emergency == null) {
            return;
        }

        if (emergency.getHospital_ID() != null) {

            JOptionPane.showMessageDialog(
                    this,
                    "This emergency has already been admitted to a hospital.",
                    "Already Admitted",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (selectedHospitalID == null
                || !incidentID.equals(selectedHospitalIncidentID)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please view the hospitals and choose a suitable hospital first.",
                    "No Hospital Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Hospital hospital =
                system.getAmbulanceTeamService()
                        .getHospital(selectedHospitalID);

        if (hospital == null) {

            selectedHospitalID = null;

            JOptionPane.showMessageDialog(
                    this,
                    "The selected hospital could not be found. Please choose again."
            );

            return;
        }

        boolean suitable =
                system.getAmbulanceTeamService()
                        .isHospitalSuitable(incidentID, selectedHospitalID);

        if (!suitable) {

            String reason =
                    system.getAmbulanceTeamService()
                            .getHospitalSuitabilityReason(
                                    incidentID,
                                    selectedHospitalID
                            );

            JOptionPane.showMessageDialog(
                    this,
                    "The selected hospital is no longer suitable.\n\n"
                            + reason
                            + "\n\nPlease choose another hospital.",
                    "Admission Not Possible",
                    JOptionPane.WARNING_MESSAGE
            );

            selectedHospitalID = null;
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Admit " + emergency.getNumPatients()
                        + " patients to " + hospital.getHospital_name()
                        + "?\n\nAvailable beds before admission: "
                        + hospital.getAvailableBeds(),
                "Confirm Patient Admission",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        // Check again after confirmation.
        if (getSelectedIncidentID() == null) {
            return;
        }

        boolean success =
                system.getAmbulanceTeamService()
                        .admitEmergency(incidentID, selectedHospitalID);

        if (success) {

            saveChanges();
            refreshData();

            Hospital assignedHospital =
                    system.getAmbulanceTeamService()
                            .getAssignedHospital(incidentID);

            selectedHospitalID = null;
            selectedHospitalIncidentID = null;

            JOptionPane.showMessageDialog(
                    this,
                    "Patients admitted successfully!\n\n"
                            + "Hospital: "
                            + (assignedHospital == null
                            ? "Unknown" : assignedHospital.getHospital_name())
                            + "\nPatients admitted: "
                            + emergency.getNumPatients()
                            + "\nRemaining beds: "
                            + (assignedHospital == null
                            ? "Unknown" : assignedHospital.getAvailableBeds()),
                    "Admission Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Patient admission failed.\n"
                            + "Please check the hospital's available beds and capacity.",
                    "Admission Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // UPDATE EMERGENCY STATUS

    private void updateStatus() {

        String incidentID = getSelectedIncidentID();

        if (incidentID == null) {
            return;
        }

        String status = (String) statusBox.getSelectedItem();

        boolean success =
                system.getAmbulanceTeamService().updateStatus(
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

    // REFRESH DATA AND PRESERVE SELECTION

    private void refreshData() {

        String previousSelection = selectedIncidentID;

        tableModel.setRowCount(0);

        for (Emergency emergency :
                system.getEmergencyService().getEmergencies()) {

            // Do not display completed emergencies.
            if (emergency.getCurrentStatus() != null
                    && emergency.getCurrentStatus()
                    .equalsIgnoreCase("Completed")) {
                continue;
            }

            String hospitalName = "Not assigned";

            if (emergency.getHospital_ID() != null) {

                Hospital hospital =
                        system.getHospitalService().findHospital(
                                emergency.getHospital_ID()
                        );

                if (hospital != null) {
                    hospitalName = hospital.getHospital_name();
                }
            }

            tableModel.addRow(new Object[]{
                    emergency.getIncidentID(),
                    emergency.getLocation(),
                    emergency.getNumPatients(),
                    emergency.getInjuryType(),
                    emergency.getSeverity(),
                    emergency.getCurrentStatus(),
                    hospitalName
            });
        }

        // Restore the previous selection if that emergency is still visible.
        selectedIncidentID = null;

        if (previousSelection != null) {

            for (int row = 0; row < tableModel.getRowCount(); row++) {

                String currentID =
                        tableModel.getValueAt(row, 0).toString();

                if (currentID.equals(previousSelection)) {

                    emergencyTable.setRowSelectionInterval(row, row);
                    selectedIncidentID = currentID;
                    break;
                }
            }
        }

        // Clear a hospital choice if its emergency is no longer selected.
        if (selectedHospitalIncidentID != null
                && !selectedHospitalIncidentID.equals(selectedIncidentID)) {

            selectedHospitalID = null;
            selectedHospitalIncidentID = null;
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

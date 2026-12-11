package business;

import model.Emergency;

import java.util.ArrayList;
import java.util.HashMap;

public class EmergencyService {

    private ArrayList<Emergency> emergencies;
    private AmbulanceService ambulanceService;
    private HashMap<String, String> ambulanceAssignments;

    public EmergencyService(ArrayList<Emergency> emergencies,
                            AmbulanceService ambulanceService) {
        this.emergencies = emergencies;
        this.ambulanceService = ambulanceService;
        this.ambulanceAssignments = new HashMap<>();
    }

    public Emergency reportEmergency(Emergency emergency) {
        if (emergency == null ||
                findEmergency(emergency.getIncidentID()) != null) {
            return null;
        }

        emergencies.add(emergency);
        return emergency;
    }

    public Emergency findEmergency(String incident_ID) {
        if (incident_ID == null) return null;

        for (Emergency emergency : emergencies) {
            if (emergency.getIncidentID().equals(incident_ID)) {
                return emergency;
            }
        }

        return null;
    }

    public boolean verifyEmergency(String incident_ID) {
        Emergency emergency = findEmergency(incident_ID);

        if (emergency == null) return false;

        emergency.setCurrentStatus("Verified");
        return true;
    }

    public boolean assignAmbulance(String incident_ID, String ambulance_ID) {
        Emergency emergency = findEmergency(incident_ID);

        if (emergency == null ||
                ambulanceAssignments.containsKey(incident_ID)) {
            return false;
        }

        boolean assigned = ambulanceService.assignAmbulance(
                ambulance_ID, emergency.getNumPatients()
        );

        if (assigned) {
            ambulanceAssignments.put(incident_ID, ambulance_ID);
        }

        return assigned;
    }

    public boolean updateStatus(String incident_ID, String status) {
        Emergency emergency = findEmergency(incident_ID);

        if (emergency == null || status == null ||
                status.trim().isEmpty()) {
            return false;
        }

        if (status.trim().equalsIgnoreCase("Completed")) {
            String ambulance_ID = ambulanceAssignments.get(incident_ID);

            if (ambulance_ID != null) {
                boolean released =
                        ambulanceService.releaseAmbulance(ambulance_ID);

                if (!released) return false;

                ambulanceAssignments.remove(incident_ID);
            }
        }

        emergency.setCurrentStatus(status.trim());
        return true;
    }

    // Release every ambulance still assigned when the application closes.
    public void releaseAllAssignments() {

        for (String ambulance_ID : ambulanceAssignments.values()) {
            ambulanceService.releaseAmbulance(ambulance_ID);
        }

        ambulanceAssignments.clear();
    }

    public String getAssignedAmbulance(String incident_ID) {
        return ambulanceAssignments.get(incident_ID);
    }

    public ArrayList<String> getSavedAssignments() {
        ArrayList<String> saved = new ArrayList<>();

        for (String incidentID : ambulanceAssignments.keySet()) {
            saved.add(incidentID + "|" +
                    ambulanceAssignments.get(incidentID));
        }

        return saved;
    }

    public void restoreAssignments(ArrayList<String> savedAssignments) {
        ambulanceAssignments.clear();

        for (String line : savedAssignments) {
            String[] parts = line.split("\\|", -1);

            if (parts.length == 2 &&
                    findEmergency(parts[0]) != null &&
                    ambulanceService.findAmbulance(parts[1]) != null) {

                ambulanceAssignments.put(parts[0], parts[1]);
            }
        }
    }

    public ArrayList<Emergency> getEmergencies() {
        return emergencies;
    }
}
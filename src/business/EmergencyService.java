
package business;

import model.Emergency;
import model.Ambulance;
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
        if (emergency == null || findEmergency(emergency.getIncidentID()) != null) {
            return null;
        }

        emergencies.add(emergency);
        return emergency;
    }

    public Emergency findEmergency(String incident_ID) {
        for (Emergency emergency : emergencies) {
            if (emergency.getIncidentID().equals(incident_ID)) {
                return emergency;
            }
        }
        return null;
    }

    public boolean verifyEmergency(String incident_ID) {
        return findEmergency(incident_ID) != null;
    }

    public boolean assignAmbulance(String incident_ID, String ambulance_ID) {
        Emergency emergency = findEmergency(incident_ID);

        if (emergency == null) {
            return false;
        }

        boolean assigned = ambulanceService.assignAmbulance(
                ambulance_ID,
                emergency.getNumPatients()
        );

        if (assigned) {
            ambulanceAssignments.put(incident_ID, ambulance_ID);
        }

        return assigned;
    }

    public boolean updateStatus(String incident_ID, String status) {
        Emergency emergency = findEmergency(incident_ID);

        if (emergency == null || status == null || status.trim().isEmpty()) {
            return false;
        }

        emergency.setCurrentStatus(status);
        return true;
    }

    public String getAssignedAmbulance(String incident_ID) {
        return ambulanceAssignments.get(incident_ID);
    }

    public ArrayList<Emergency> getEmergencies() {
        return emergencies;
    }
}

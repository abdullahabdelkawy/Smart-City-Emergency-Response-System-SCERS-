
package business;

import model.Emergency;

public class EmergencyOperatorService implements EmergencyStatusManager {

    private EmergencyService emergencyService;

    public EmergencyOperatorService(EmergencyService emergencyService) {
        this.emergencyService = emergencyService;
    }

    // Review an emergency using its incident ID.
    public Emergency reviewEmergency(String incident_ID) {
        return emergencyService.findEmergency(incident_ID);
    }

    // Verify whether an emergency exists.
    public boolean verifyEmergency(String incident_ID) {
        return emergencyService.verifyEmergency(incident_ID);
    }

    // Assign an ambulance to an emergency.
    public boolean assignAmbulance(String incident_ID,
                                   String ambulance_ID) {
        return emergencyService.assignAmbulance(
                incident_ID, ambulance_ID
        );
    }

    // Update the emergency status.
    @Override
    public boolean updateStatus(String incident_ID, String status) {
        return emergencyService.updateStatus(incident_ID, status);
    }
}

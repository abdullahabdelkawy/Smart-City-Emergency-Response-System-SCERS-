
package business;

import model.Emergency;
import model.Hospital;

public class AmbulanceTeamService implements EmergencyStatusManager {

    private EmergencyService emergencyService;
    private HospitalService hospitalService;

    public AmbulanceTeamService(EmergencyService emergencyService,
                                HospitalService hospitalService) {

        this.emergencyService = emergencyService;
        this.hospitalService = hospitalService;
    }

    // Retrieve the emergency assigned to the team.
    public Emergency getIncident(String incident_ID) {
        return emergencyService.findEmergency(incident_ID);
    }

    // Update the status of an emergency.
    @Override
    public boolean updateStatus(String incident_ID, String status) {
        return emergencyService.updateStatus(incident_ID, status);
    }

    // Select a suitable hospital for the emergency.
    public Hospital selectHospital(String incident_ID) {

        Emergency emergency = emergencyService.findEmergency(incident_ID);

        if (emergency == null) {
            return null;
        }

        return hospitalService.findSuitableHospital(
                emergency.getNumPatients(),
                emergency.getInjuryType()
        );
    }
}

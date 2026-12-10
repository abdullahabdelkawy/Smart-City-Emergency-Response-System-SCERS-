
package business;

import model.Emergency;
import model.Hospital;

import java.util.ArrayList;

public class AmbulanceTeamService implements EmergencyStatusManager {

    private EmergencyService emergencyService;
    private HospitalService hospitalService;

    public AmbulanceTeamService(EmergencyService emergencyService,
                                HospitalService hospitalService) {
        this.emergencyService = emergencyService;
        this.hospitalService = hospitalService;
    }

    public Emergency getIncident(String incident_ID) {
        return emergencyService.findEmergency(incident_ID);
    }

    @Override
    public boolean updateStatus(String incident_ID, String status) {
        return emergencyService.updateStatus(incident_ID, status);
    }

    // Return every hospital registered in the system.
    public ArrayList<Hospital> getAllHospitals() {
        return hospitalService.getHospitals();
    }

    public Hospital getHospital(String hospital_ID) {
        return hospitalService.findHospital(hospital_ID);
    }

    // Check whether a particular hospital can receive this emergency.
    public boolean isHospitalSuitable(String incident_ID, String hospital_ID) {

        Emergency emergency = emergencyService.findEmergency(incident_ID);
        Hospital hospital = hospitalService.findHospital(hospital_ID);

        if (emergency == null || hospital == null) {
            return false;
        }

        int requiredBeds = emergency.getNumPatients();
        String requiredSpecialty = emergency.getInjuryType();

        return requiredBeds > 0
                && hospital.getAvailableBeds() >= requiredBeds
                && hospital.getEmergencyCapacity() >= requiredBeds
                && hospital.getMedicalSpecialists().contains(requiredSpecialty);
    }

    // Explain why a hospital is unsuitable.
    public String getHospitalSuitabilityReason(String incident_ID,
                                               String hospital_ID) {

        Emergency emergency = emergencyService.findEmergency(incident_ID);
        Hospital hospital = hospitalService.findHospital(hospital_ID);

        if (emergency == null || hospital == null) {
            return "Emergency or hospital not found.";
        }

        int requiredBeds = emergency.getNumPatients();
        String specialty = emergency.getInjuryType();

        ArrayList<String> reasons = new ArrayList<>();

        if (requiredBeds <= 0) {
            reasons.add("Invalid number of patients");
        }

        if (hospital.getAvailableBeds() < requiredBeds) {
            reasons.add("Not enough available beds");
        }

        if (hospital.getEmergencyCapacity() < requiredBeds) {
            reasons.add("Insufficient emergency capacity");
        }

        if (!hospital.getMedicalSpecialists().contains(specialty)) {
            reasons.add("Required specialty unavailable: " + specialty);
        }

        if (reasons.isEmpty()) {
            return "Suitable";
        }

        return String.join(", ", reasons);
    }

    // Keep the existing method for compatibility with other classes.
    public Hospital selectHospital(String incident_ID) {

        Emergency emergency = emergencyService.findEmergency(incident_ID);

        if (emergency == null) {
            return null;
        }

        if (emergency.getHospital_ID() != null) {
            return hospitalService.findHospital(emergency.getHospital_ID());
        }

        return hospitalService.findSuitableHospital(
                emergency.getNumPatients(),
                emergency.getInjuryType()
        );
    }

    // Admit patients to the hospital explicitly selected by the team.
    public boolean admitEmergency(String incident_ID, String hospital_ID) {

        Emergency emergency = emergencyService.findEmergency(incident_ID);

        if (emergency == null || emergency.getHospital_ID() != null) {
            return false;
        }

        if (!isHospitalSuitable(incident_ID, hospital_ID)) {
            return false;
        }

        boolean admitted = hospitalService.admitPatients(
                hospital_ID,
                emergency.getNumPatients()
        );

        if (!admitted) {
            return false;
        }

        emergency.setHospital_ID(hospital_ID);
        return true;
    }

    public Hospital getAssignedHospital(String incident_ID) {

        Emergency emergency = emergencyService.findEmergency(incident_ID);

        if (emergency == null || emergency.getHospital_ID() == null) {
            return null;
        }

        return hospitalService.findHospital(emergency.getHospital_ID());
    }
}


package business;

import model.Emergency;
import model.Hospital;
import model.Patient;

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

    public ArrayList<Hospital> getAllHospitals() {
        return hospitalService.getHospitals();
    }

    public Hospital getHospital(String hospital_ID) {
        return hospitalService.findHospital(hospital_ID);
    }

    // Get the actual injury types from the emergency's patient records.
    private ArrayList<String> getRequiredSpecialties(Emergency emergency) {

        ArrayList<String> specialties = new ArrayList<>();

        if (emergency.getPatients() != null) {

            for (Patient patient : emergency.getPatients()) {

                String injuryType = patient.getInjuryType();

                if (injuryType != null && !injuryType.trim().isEmpty()) {

                    boolean alreadyAdded = false;

                    for (String existing : specialties) {
                        if (existing.equalsIgnoreCase(injuryType.trim())) {
                            alreadyAdded = true;
                            break;
                        }
                    }

                    if (!alreadyAdded) {
                        specialties.add(injuryType.trim());
                    }
                }
            }
        }

        // Compatibility with older emergency records without patient links.
        if (specialties.isEmpty()) {

            String injuryType = emergency.getInjuryType();

            if (injuryType != null
                    && !injuryType.trim().isEmpty()
                    && !injuryType.equalsIgnoreCase("Multiple")) {

                specialties.add(injuryType.trim());
            }
        }

        return specialties;
    }

    private boolean hospitalHasSpecialty(
            Hospital hospital, String requiredSpecialty) {

        for (String specialty : hospital.getMedicalSpecialists()) {

            if (specialty.equalsIgnoreCase(requiredSpecialty)) {
                return true;
            }
        }

        return false;
    }

    public boolean isHospitalSuitable(String incident_ID,
                                      String hospital_ID) {

        Emergency emergency = emergencyService.findEmergency(incident_ID);
        Hospital hospital = hospitalService.findHospital(hospital_ID);

        if (emergency == null || hospital == null) {
            return false;
        }

        int requiredBeds = emergency.getNumPatients();

        if (requiredBeds <= 0
                || hospital.getAvailableBeds() < requiredBeds
                || hospital.getEmergencyCapacity() < requiredBeds) {
            return false;
        }

        ArrayList<String> requiredSpecialties =
                getRequiredSpecialties(emergency);

        if (requiredSpecialties.isEmpty()) {
            return false;
        }

        for (String specialty : requiredSpecialties) {

            if (!hospitalHasSpecialty(hospital, specialty)) {
                return false;
            }
        }

        return true;
    }

    public String getHospitalSuitabilityReason(String incident_ID,
                                               String hospital_ID) {

        Emergency emergency = emergencyService.findEmergency(incident_ID);
        Hospital hospital = hospitalService.findHospital(hospital_ID);

        if (emergency == null || hospital == null) {
            return "Emergency or hospital not found.";
        }

        int requiredBeds = emergency.getNumPatients();

        ArrayList<String> reasons = new ArrayList<>();

        if (requiredBeds <= 0) {
            reasons.add("Invalid number of patients.");
        }

        if (hospital.getAvailableBeds() < requiredBeds) {
            reasons.add("Not enough available beds.");
        }

        if (hospital.getEmergencyCapacity() < requiredBeds) {
            reasons.add("Insufficient emergency capacity.");
        }

        ArrayList<String> requiredSpecialties =
                getRequiredSpecialties(emergency);

        if (requiredSpecialties.isEmpty()) {
            reasons.add("No individual patient injury information is available.");
        } else {

            for (String specialty : requiredSpecialties) {

                if (!hospitalHasSpecialty(hospital, specialty)) {
                    reasons.add("Required specialty unavailable: " + specialty);
                }
            }
        }

        if (reasons.isEmpty()) {
            return "Suitable";
        }

        return String.join(", ", reasons);
    }

    // Find the first hospital suitable for all patients.
    public Hospital selectHospital(String incident_ID) {

        Emergency emergency = emergencyService.findEmergency(incident_ID);

        if (emergency == null) {
            return null;
        }

        if (emergency.getHospital_ID() != null) {
            return hospitalService.findHospital(emergency.getHospital_ID());
        }

        for (Hospital hospital : hospitalService.getHospitals()) {

            if (isHospitalSuitable(
                    incident_ID, hospital.getHospital_ID())) {
                return hospital;
            }
        }

        return null;
    }

    // Admit the emergency to the explicitly selected hospital.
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

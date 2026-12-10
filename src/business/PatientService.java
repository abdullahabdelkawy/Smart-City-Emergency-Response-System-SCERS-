
package business;

import model.Patient;
import model.Emergency;

import java.util.ArrayList;
import java.util.HashMap;

public class PatientService {

    private ArrayList<Patient> patients;
    private HospitalService hospitalService;
    private EmergencyService emergencyService;
    private HashMap<String, String> patientHospitalAssignments;

    public PatientService(ArrayList<Patient> patients,
                          HospitalService hospitalService,
                          EmergencyService emergencyService) {

        this.patients = patients;
        this.hospitalService = hospitalService;
        this.emergencyService = emergencyService;

        this.patientHospitalAssignments = new HashMap<>();

        // Restore previous hospital assignments.
        for (Patient patient : patients) {

            if (patient.getHospital_ID() != null) {

                patientHospitalAssignments.put(
                        patient.getPatient_ID(),
                        patient.getHospital_ID()
                );
            }
        }
    }

    public boolean registerPatient(Patient patient) {

        if (patient == null ||
                findPatient(patient.getPatient_ID()) != null) {
            return false;
        }

        patients.add(patient);
        return true;
    }

    public Patient findPatient(String patient_ID) {

        for (Patient patient : patients) {

            if (patient.getPatient_ID().equals(patient_ID)) {
                return patient;
            }
        }

        return null;
    }

    public boolean addPatientToEmergency(String patient_ID,
                                         String incident_ID) {

        Patient patient = findPatient(patient_ID);
        Emergency emergency = emergencyService.findEmergency(incident_ID);

        if (patient == null || emergency == null) {
            return false;
        }

        for (Patient existingPatient : emergency.getPatients()) {

            if (existingPatient.getPatient_ID().equals(patient_ID)) {
                return false;
            }
        }

        emergency.addPatient(patient);
        return true;
    }

    public boolean assignPatientToHospital(String patient_ID,
                                           String hospital_ID,
                                           String incident_ID) {

        Patient patient = findPatient(patient_ID);
        Emergency emergency = emergencyService.findEmergency(incident_ID);

        if (patient == null ||
                emergency == null ||
                !patient.isRequires_hosp()) {
            return false;
        }

        boolean belongsToEmergency = false;

        for (Patient emergencyPatient : emergency.getPatients()) {

            if (emergencyPatient.getPatient_ID().equals(patient_ID)) {
                belongsToEmergency = true;
                break;
            }
        }

        if (!belongsToEmergency) {
            return false;
        }

        if (patientHospitalAssignments.containsKey(patient_ID)) {
            return false;
        }

        if (!hospitalService.hasAvailableBeds(hospital_ID, 1)) {
            return false;
        }

        if (!hospitalService.hasSpecialty(
                hospital_ID, patient.getCondition())) {
            return false;
        }

        if (!hospitalService.admitPatients(hospital_ID, 1)) {
            return false;
        }

        patient.assignHospital(hospital_ID);

        patientHospitalAssignments.put(patient_ID, hospital_ID);

        return true;
    }

    public String getAssignedHospital(String patient_ID) {
        return patientHospitalAssignments.get(patient_ID);
    }

    public ArrayList<Patient> getPatients() {
        return patients;
    }
}

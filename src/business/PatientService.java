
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

    // Register a new patient in the system.
    public boolean registerPatient(Patient patient) {

        if (patient == null
                || patient.getPatient_ID() == null
                || patient.getPatient_ID().trim().isEmpty()
                || findPatient(patient.getPatient_ID()) != null) {

            return false;
        }

        patients.add(patient);
        return true;
    }

    // Find a patient using their ID.
    public Patient findPatient(String patient_ID) {

        if (patient_ID == null) {
            return null;
        }

        for (Patient patient : patients) {

            if (patient.getPatient_ID().equals(patient_ID)) {
                return patient;
            }
        }

        return null;
    }

    // Attach a registered patient to an emergency.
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

    // Retrieve all patients belonging to an emergency.
    public ArrayList<Patient> getPatientsForEmergency(String incident_ID) {

        Emergency emergency = emergencyService.findEmergency(incident_ID);

        if (emergency == null) {
            return new ArrayList<>();
        }

        return emergency.getPatients();
    }

    // Check whether a patient belongs to an emergency.
    private boolean belongsToEmergency(String patient_ID,
                                       Emergency emergency) {

        for (Patient patient : emergency.getPatients()) {

            if (patient.getPatient_ID().equals(patient_ID)) {
                return true;
            }
        }

        return false;
    }

    // Ambulance Team decides whether a patient requires hospital admission.
    public boolean setHospitalRequirement(String patient_ID,
                                          String incident_ID,
                                          boolean requiresHospital) {

        Patient patient = findPatient(patient_ID);
        Emergency emergency = emergencyService.findEmergency(incident_ID);

        if (patient == null || emergency == null) {
            return false;
        }

        if (!belongsToEmergency(patient_ID, emergency)) {
            return false;
        }

        // Do not remove an existing admission through this method.
        if (patient.getHospital_ID() != null && !requiresHospital) {
            return false;
        }

        patient.setRequires_hosp(requiresHospital);
        return true;
    }

    // Assign an individual patient to a hospital.
    public boolean assignPatientToHospital(String patient_ID,
                                           String hospital_ID,
                                           String incident_ID) {

        Patient patient = findPatient(patient_ID);
        Emergency emergency = emergencyService.findEmergency(incident_ID);

        if (patient == null || emergency == null) {
            return false;
        }

        // The Ambulance Team must first mark the patient for admission.
        if (!patient.isRequires_hosp()) {
            return false;
        }

        if (!belongsToEmergency(patient_ID, emergency)) {
            return false;
        }

        // Prevent duplicate hospital assignments.
        if (patientHospitalAssignments.containsKey(patient_ID)) {
            return false;
        }

        // Check hospital beds.
        if (!hospitalService.hasAvailableBeds(hospital_ID, 1)) {
            return false;
        }

        // Match the patient's individual injury type with the specialty.
        if (!hospitalService.hasSpecialty(
                hospital_ID,
                patient.getInjuryType())) {

            return false;
        }

        // Admit one patient and reduce available beds.
        if (!hospitalService.admitPatients(hospital_ID, 1)) {
            return false;
        }

        patient.assignHospital(hospital_ID);

        patientHospitalAssignments.put(patient_ID, hospital_ID);

        return true;
    }

    // Retrieve the hospital assigned to a patient.
    public String getAssignedHospital(String patient_ID) {
        return patientHospitalAssignments.get(patient_ID);
    }

    // Retrieve all registered patients.
    public ArrayList<Patient> getPatients() {
        return patients;
    }
}

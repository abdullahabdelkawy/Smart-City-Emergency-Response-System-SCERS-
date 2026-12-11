
package model;

import java.util.ArrayList;

public class Emergency {

    private String location;
    private String IncidentID;
    private int numPatients;
    private String InjuryType;
    private String Severity;
    private String CurrentStatus;
    private String hospital_ID;

    private ArrayList<Patient> patients;

    public Emergency(String location, String IncidentID,
                     int numPatients, String InjuryType,
                     String Severity, String CurrentStatus) {

        this.location = location;
        this.IncidentID = IncidentID;
        this.numPatients = numPatients;
        this.InjuryType = InjuryType;
        this.Severity = Severity;
        this.CurrentStatus = CurrentStatus;
        this.hospital_ID = null;

        patients = new ArrayList<>();
    }

    // GETTERS

    public String getLocation() {
        return location;
    }

    public String getIncidentID() {
        return IncidentID;
    }

    public int getNumPatients() {

        if (!patients.isEmpty()) {
            return patients.size();
        }

        return numPatients;
    }

    // Retained for compatibility with older emergency records.
    public String getInjuryType() {
        return InjuryType;
    }

    public String getSeverity() {
        return Severity;
    }

    public String getCurrentStatus() {
        return CurrentStatus;
    }

    public ArrayList<Patient> getPatients() {
        return patients;
    }

    public String getHospital_ID() {
        return hospital_ID;
    }

    // SETTERS

    public void setLocation(String location) {
        this.location = location;
    }

    public void setIncidentID(String IncidentID) {
        this.IncidentID = IncidentID;
    }

    public void setNumPatients(int numPatients) {
        this.numPatients = numPatients;
    }

    public void setInjuryType(String InjuryType) {
        this.InjuryType = InjuryType;
    }

    public void setSeverity(String Severity) {
        this.Severity = Severity;
    }

    public void setCurrentStatus(String CurrentStatus) {
        this.CurrentStatus = CurrentStatus;
    }

    public void setHospital_ID(String hospital_ID) {
        this.hospital_ID = hospital_ID;
    }

    // PATIENT MANAGEMENT

    public void addPatient(Patient patient) {

        if (patient == null) {
            return;
        }

        patients.add(patient);
        numPatients = patients.size();
    }

    public boolean removePatient(String patient_ID) {

        for (Patient patient : patients) {

            if (patient.getPatient_ID().equals(patient_ID)) {

                patients.remove(patient);
                numPatients = patients.size();
                return true;
            }
        }

        return false;
    }

    // UML METHOD

    public Emergency getEmergencyDetails() {
        return this;
    }
}

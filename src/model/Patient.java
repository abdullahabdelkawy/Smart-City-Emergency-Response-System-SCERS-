
package model;

public class Patient {

    private String patient_ID;
    private String Condition;
    private String injuryType;
    private String severity;
    private boolean requires_hosp;
    private String hospital_ID;

    // New constructor for individual patient records.
    public Patient(String patient_ID, String injuryType, String severity) {

        this.patient_ID = patient_ID;
        this.injuryType = injuryType;
        this.severity = severity;

        this.Condition = injuryType;
        this.requires_hosp = false;
        this.hospital_ID = null;
    }

    // Old constructor retained for compatibility with existing data.
    public Patient(String patient_ID, String Condition,
                   boolean requires_hosp) {

        this.patient_ID = patient_ID;
        this.Condition = Condition;
        this.injuryType = Condition;
        this.severity = "Unknown";
        this.requires_hosp = requires_hosp;
        this.hospital_ID = null;
    }

    public String getPatient_ID() {
        return patient_ID;
    }

    public void setPatient_ID(String patient_ID) {
        this.patient_ID = patient_ID;
    }

    public String getCondition() {
        return Condition;
    }

    public void setCondition(String Condition) {
        this.Condition = Condition;
        this.injuryType = Condition;
    }

    public String getInjuryType() {
        return injuryType;
    }

    public void setInjuryType(String injuryType) {
        this.injuryType = injuryType;
        this.Condition = injuryType;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public boolean isRequires_hosp() {
        return requires_hosp;
    }

    public void setRequires_hosp(boolean requires_hosp) {
        this.requires_hosp = requires_hosp;
    }

    public void assignHospital(String hospital_ID) {
        this.hospital_ID = hospital_ID;
    }

    public String getHospital_ID() {
        return hospital_ID;
    }
}

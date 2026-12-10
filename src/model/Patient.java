
package model;

public class Patient {

    private String patient_ID;
    private String Condition;
    private boolean requires_hosp;
    private String hospital_ID;

    public Patient(String patient_ID, String Condition,
                   boolean requires_hosp) {

        this.patient_ID = patient_ID;
        this.Condition = Condition;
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


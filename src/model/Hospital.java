package model;

import java.util.ArrayList;
public class Hospital {
    private String hospital_ID;
    private String location;
    private String hospital_name;
    private int availableBeds;
    private int emergencyCapacity;
    private ArrayList<String> medicalSpecialists;

    public Hospital(String hospital_ID, String location,
                    String hospital_name, int availableBeds,
                    int emergencyCapacity,
                    ArrayList<String> medicalSpecialists) {

        this.hospital_ID = hospital_ID;
        this.location = location;
        this.hospital_name = hospital_name;
        this.availableBeds = availableBeds;
        this.emergencyCapacity = emergencyCapacity;
        this.medicalSpecialists = medicalSpecialists;
    }

    public String getHospital_ID() {
        return hospital_ID;
    }

    public String getLocation() {
        return location;
    }

    public String getHospital_name() {
        return hospital_name;
    }

    public int getAvailableBeds() {
        return availableBeds;
    }

    public int getEmergencyCapacity() {
        return emergencyCapacity;
    }

    public ArrayList<String> getMedicalSpecialists() {
        return medicalSpecialists;
    }

    public Hospital getHospitalDetails(String hospital_ID) {
        if (this.hospital_ID.equals(hospital_ID)) {
            return this;
        }

        return null;
    }

    public boolean bedAvailable(String hospital_ID) {
        return this.hospital_ID.equals(hospital_ID)
                && availableBeds > 0;
    }

    public boolean checkSpecialty(String specialty,
                                  String hospital_ID) {

        if (!this.hospital_ID.equals(hospital_ID)) {
            return false;
        }

        return medicalSpecialists.contains(specialty);
    }

    public void updateBeds(int numBeds, String hospital_ID) {
        if (this.hospital_ID.equals(hospital_ID)) {
            availableBeds = numBeds;
        }
    }
}

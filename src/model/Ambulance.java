
package model;

public class Ambulance {

    private String ambulance_ID;
    private int patientCapacity;
    private boolean isAvailable;

    public Ambulance(String ambulance_ID, int patientCapacity,
                     boolean isAvailable) {

        this.ambulance_ID = ambulance_ID;
        this.patientCapacity = patientCapacity;
        this.isAvailable = isAvailable;
    }

    public String getAmbulance_ID() {
        return ambulance_ID;
    }

    public int getPatientCapacity() {
        return patientCapacity;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public Ambulance getAmbulanceDetails(String ambulance_ID) {

        if (this.ambulance_ID.equals(ambulance_ID)) {
            return this;
        }

        return null;
    }

    public void UpdateAvailability(String ambulance_ID) {
        if (this.ambulance_ID.equals(ambulance_ID)) {
            isAvailable = true;
        }
    }

    public void setAvailability(boolean available) {
        this.isAvailable = available;
    }
}

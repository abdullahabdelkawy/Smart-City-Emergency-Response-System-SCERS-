package model;

import business.EmergencyStatusManager;

public class AmbulanceTeam extends Person {
    private String teamID;
    public AmbulanceTeam(String FirstName, String LastName,
                          String Email, String phoneNumber,
                          String teamID) {

        super(FirstName, LastName, Email, phoneNumber);
        this.teamID = teamID;
    }

    public String getTeamID() {
        return teamID;
    }

    public void setTeamID(String teamID) {
        this.teamID = teamID;
    }

    public Emergency get_Incident(String incident_ID) {
        // Searching for the incident will be connected
        // to the data access layer.
        return null;
    }

    public void updateStatus(String incident_ID, String Status) {
        // Status update logic will be connected later.
    }

    public Hospital selectHospital(String incident_ID) {
        // model.Hospital selection logic will be connected later.
        return null;
    }
}

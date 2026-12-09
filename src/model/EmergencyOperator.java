package model;

public class EmergencyOperator extends Person implements EmergencyStatusManager {

    private String operator_ID;

    public EmergencyOperator(String FirstName, String LastName,
                              String Email, String phoneNumber,
                              String operator_ID) {

        super(FirstName, LastName, Email, phoneNumber);
        this.operator_ID = operator_ID;
    }

    public String getOperator_ID() {
        return operator_ID;
    }

    public void setOperator_ID(String operator_ID) {
        this.operator_ID = operator_ID;
    }

    public Emergency reviewEmergency(String incident_ID) {
        // Searching for the emergency will be connected
        // to the data access layer.
        return null;
    }

    public boolean verifyEmergency(String incident_ID) {
        // Verification logic will be connected later.
        return false;
    }

    public void assignAmbulance(String incident_ID,
                                String ambulance_ID) {
        // model.Ambulance assignment logic will be connected later.
    }
@Override
    public void updateStatus(String incident_ID, String Status) {
        // Status update logic will be connected later.
    }
}


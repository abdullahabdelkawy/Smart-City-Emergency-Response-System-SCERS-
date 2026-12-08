package model;

public class Reporter extends Person {

    private String reporter_ID;

    public Reporter(String FirstName, String LastName,
                    String Email, String phoneNumber,
                    String reporter_ID) {

        super(FirstName, LastName, Email, phoneNumber);
        this.reporter_ID = reporter_ID;
    }

    public String getReporter_ID() {
        return reporter_ID;
    }

    public void setReporter_ID(String reporter_ID) {
        this.reporter_ID = reporter_ID;
    }

    public Emergency reportEmergency(Emergency emergency) {
        // The emergency will be saved through the data access layer.
        return emergency;
    }
}

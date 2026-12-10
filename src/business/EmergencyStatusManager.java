package business;

public interface EmergencyStatusManager {
    boolean updateStatus(String incident_ID, String Status);
}

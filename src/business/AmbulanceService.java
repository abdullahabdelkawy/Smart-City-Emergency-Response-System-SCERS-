package business;

import model.Ambulance;
import java.util.ArrayList;

public class AmbulanceService {

    private final ArrayList<Ambulance> ambulances;

    public AmbulanceService(ArrayList<Ambulance> ambulances) {
        this.ambulances = ambulances;

        if (this.ambulances.isEmpty()) {
            this.ambulances.add(new Ambulance("A001", 2, true));
            this.ambulances.add(new Ambulance("A002", 4, true));
            this.ambulances.add(new Ambulance("A003", 6, true));
        }
    }

    public Ambulance findAmbulance(String ambulance_ID) {
        for (Ambulance ambulance : ambulances) {
            if (ambulance.getAmbulance_ID().equals(ambulance_ID)) {
                return ambulance;
            }
        }
        return null;
    }

    public Ambulance findAvailableAmbulance(int requiredCapacity) {
        for (Ambulance ambulance : ambulances) {
            if (ambulance.isAvailable()
                    && ambulance.getPatientCapacity() >= requiredCapacity) {
                return ambulance;
            }
        }
        return null;
    }

    public boolean assignAmbulance(String ambulance_ID, int numPatients) {
        Ambulance ambulance = findAmbulance(ambulance_ID);

        if (ambulance == null
                || !ambulance.isAvailable()
                || ambulance.getPatientCapacity() < numPatients) {
            return false;
        }

        ambulance.UpdateAvailability(ambulance_ID);
        return true;
    }

    public boolean releaseAmbulance(String ambulance_ID) {
        Ambulance ambulance = findAmbulance(ambulance_ID);

        if (ambulance == null || ambulance.isAvailable()) {
            return false;
        }

        ambulance.UpdateAvailability(ambulance_ID);
        return true;
    }

    public ArrayList<Ambulance> getAmbulances() {
        return ambulances;
    }
}
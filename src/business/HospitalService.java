
package business;

import model.Hospital;
import java.util.ArrayList;

public class HospitalService {

    private ArrayList<Hospital> hospitals;

    public HospitalService(ArrayList<Hospital> hospitals) {
        this.hospitals = hospitals;
    }

    public Hospital findHospital(String hospital_ID) {
        for (Hospital hospital : hospitals) {
            if (hospital.getHospital_ID().equals(hospital_ID)) {
                return hospital;
            }
        }
        return null;
    }

    public boolean hasAvailableBeds(String hospital_ID, int requiredBeds) {
        Hospital hospital = findHospital(hospital_ID);

        return hospital != null
                && hospital.getAvailableBeds() >= requiredBeds;
    }

    public boolean hasSpecialty(String hospital_ID, String specialty) {
        Hospital hospital = findHospital(hospital_ID);

        return hospital != null
                && hospital.checkSpecialty(specialty, hospital_ID);
    }

    public Hospital findSuitableHospital(int requiredBeds, String specialty) {
        for (Hospital hospital : hospitals) {
            if (hospital.getAvailableBeds() >= requiredBeds
                    && hospital.getEmergencyCapacity() >= requiredBeds
                    && hospital.getMedicalSpecialists().contains(specialty)) {
                return hospital;
            }
        }
        return null;
    }

    public boolean admitPatients(String hospital_ID, int numPatients) {
        Hospital hospital = findHospital(hospital_ID);

        if (hospital == null || numPatients <= 0
                || hospital.getAvailableBeds() < numPatients) {
            return false;
        }

        hospital.updateBeds(
                hospital.getAvailableBeds() - numPatients,
                hospital_ID
        );

        return true;
    }

    public ArrayList<Hospital> getHospitals() {
        return hospitals;
    }
}

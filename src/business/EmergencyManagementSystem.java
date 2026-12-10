
package business;

import dataaccess.PersistenceManager;
import model.Ambulance;
import model.Hospital;

import java.io.IOException;
import java.util.ArrayList;

public class EmergencyManagementSystem {

    private final PersistenceManager data;

    private final AmbulanceService ambulanceService;
    private final HospitalService hospitalService;
    private final EmergencyService emergencyService;
    private final PatientService patientService;
    private final ReporterService reporterService;
    private final EmergencyOperatorService operatorService;
    private final AmbulanceTeamService ambulanceTeamService;

    public EmergencyManagementSystem() throws IOException {

        data = new PersistenceManager();
        data.loadAll();

        // Initialize ambulances if none exist.
        if (data.getAmbulances().isEmpty()) {

            data.getAmbulances().add(
                    new Ambulance("A001", 4, true)
            );

            data.getAmbulances().add(
                    new Ambulance("A002", 2, true)
            );

            data.getAmbulances().add(
                    new Ambulance("A003", 6, true)
            );
        }

        // Initialize hospitals if none exist.
        if (data.getHospitals().isEmpty()) {
            initializeHospitals();
        }

        ambulanceService = new AmbulanceService(data.getAmbulances());

        hospitalService = new HospitalService(data.getHospitals());

        emergencyService = new EmergencyService(
                data.getEmergencies(),
                ambulanceService
        );

        emergencyService.restoreAssignments(
                data.getAmbulanceAssignments()
        );

        patientService = new PatientService(
                data.getPatients(),
                hospitalService,
                emergencyService
        );

        reporterService = new ReporterService(emergencyService);

        operatorService = new EmergencyOperatorService(emergencyService);

        ambulanceTeamService = new AmbulanceTeamService(
                emergencyService,
                hospitalService
        );

        saveData();
    }

    // Initialize five demo hospitals with their specialties.
    private void initializeHospitals() {

        // H001: Al Shorouk General Hospital
        ArrayList<String> specialties1 = new ArrayList<>();
        specialties1.add("Accident");
        specialties1.add("Fracture");
        specialties1.add("Respiratory");
        specialties1.add("Other");

        // H002: New Cairo Cardiac Center
        ArrayList<String> specialties2 = new ArrayList<>();
        specialties2.add("Cardiac");
        specialties2.add("Respiratory");

        // H003: Shorouk Burn and Trauma Hospital
        ArrayList<String> specialties3 = new ArrayList<>();
        specialties3.add("Burn");
        specialties3.add("Fracture");
        specialties3.add("Accident");

        // H004: Capital Medical Center
        ArrayList<String> specialties4 = new ArrayList<>();
        specialties4.add("Cardiac");
        specialties4.add("Respiratory");
        specialties4.add("Fracture");
        specialties4.add("Burn");
        specialties4.add("Accident");
        specialties4.add("Other");

        // H005: Badr General Hospital
        ArrayList<String> specialties5 = new ArrayList<>();
        specialties5.add("Other");
        specialties5.add("Respiratory");
        specialties5.add("Accident");

        data.getHospitals().add(new Hospital(
                "H001",
                "El Shorouk City",
                "Al Shorouk General Hospital",
                20,
                15,
                specialties1
        ));

        data.getHospitals().add(new Hospital(
                "H002",
                "New Cairo",
                "New Cairo Cardiac Center",
                12,
                10,
                specialties2
        ));

        data.getHospitals().add(new Hospital(
                "H003",
                "El Shorouk City",
                "Shorouk Burn and Trauma Hospital",
                8,
                8,
                specialties3
        ));

        data.getHospitals().add(new Hospital(
                "H004",
                "New Administrative Capital",
                "Capital Medical Center",
                30,
                25,
                specialties4
        ));

        data.getHospitals().add(new Hospital(
                "H005",
                "Badr City",
                "Badr General Hospital",
                10,
                8,
                specialties5
        ));
    }

    // Save all system data.
    public void saveData() throws IOException {

        data.setAmbulanceAssignments(
                emergencyService.getSavedAssignments()
        );

        data.saveAll();
    }

    public AmbulanceService getAmbulanceService() {
        return ambulanceService;
    }

    public HospitalService getHospitalService() {
        return hospitalService;
    }

    public EmergencyService getEmergencyService() {
        return emergencyService;
    }

    public PatientService getPatientService() {
        return patientService;
    }

    public ReporterService getReporterService() {
        return reporterService;
    }

    public EmergencyOperatorService getOperatorService() {
        return operatorService;
    }

    public AmbulanceTeamService getAmbulanceTeamService() {
        return ambulanceTeamService;
    }
}

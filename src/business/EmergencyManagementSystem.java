
package business;

import dataaccess.PersistenceManager;
import model.Ambulance;
import model.Hospital;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

public class EmergencyManagementSystem {

    private PersistenceManager data;

    private AmbulanceService ambulanceService;
    private HospitalService hospitalService;
    private EmergencyService emergencyService;
    private PatientService patientService;
    private ReporterService reporterService;
    private EmergencyOperatorService emergencyOperatorService;
    private AmbulanceTeamService ambulanceTeamService;

    public EmergencyManagementSystem() throws IOException {

        data = new PersistenceManager();
        data.loadAll();

        // Initialize ambulances if no saved ambulances exist.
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

        // Initialize hospitals if no saved hospitals exist.
        if (data.getHospitals().isEmpty()) {
            initializeHospitals();
        }

        ambulanceService = new AmbulanceService(
                data.getAmbulances()
        );

        hospitalService = new HospitalService(
                data.getHospitals()
        );

        emergencyService = new EmergencyService(
                data.getEmergencies(),
                ambulanceService
        );

        // Restore existing ambulance assignments.
        emergencyService.restoreAssignments(
                data.getAmbulanceAssignments()
        );

        patientService = new PatientService(
                data.getPatients(),
                hospitalService,
                emergencyService
        );

        reporterService = new ReporterService(
                emergencyService,
                patientService,
                data.getReporters()
        );

        emergencyOperatorService =
                new EmergencyOperatorService(
                        emergencyService
                );

        ambulanceTeamService = new AmbulanceTeamService(
                emergencyService,
                hospitalService
        );
    }

    private void initializeHospitals() {

        ArrayList<Hospital> hospitals = data.getHospitals();

        hospitals.add(new Hospital(
                "H001",
                "El Shorouk City",
                "Al Shorouk General Hospital",
                20,
                15,
                new ArrayList<>(Arrays.asList(
                        "Accident", "Fracture",
                        "Respiratory", "Other"
                ))
        ));

        hospitals.add(new Hospital(
                "H002",
                "New Cairo",
                "New Cairo Cardiac Center",
                12,
                10,
                new ArrayList<>(Arrays.asList(
                        "Cardiac", "Respiratory"
                ))
        ));

        hospitals.add(new Hospital(
                "H003",
                "El Shorouk City",
                "Shorouk Burn and Trauma Hospital",
                8,
                8,
                new ArrayList<>(Arrays.asList(
                        "Burn", "Fracture", "Accident"
                ))
        ));

        hospitals.add(new Hospital(
                "H004",
                "New Administrative Capital",
                "Capital Medical Center",
                30,
                25,
                new ArrayList<>(Arrays.asList(
                        "Cardiac", "Respiratory",
                        "Fracture", "Burn",
                        "Accident", "Other"
                ))
        ));

        hospitals.add(new Hospital(
                "H005",
                "Badr City",
                "Badr General Hospital",
                10,
                8,
                new ArrayList<>(Arrays.asList(
                        "Other", "Respiratory", "Accident"
                ))
        ));
    }

    // Save all application data.
    public void saveData() throws IOException {

        data.setAmbulanceAssignments(
                emergencyService.getSavedAssignments()
        );

        data.saveAll();
    }

    // Release all assigned ambulances and save data on shutdown.
    public void close() throws IOException {

        emergencyService.releaseAllAssignments();

        saveData();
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

    public EmergencyOperatorService getEmergencyOperatorService() {
        return emergencyOperatorService;
    }

    public AmbulanceTeamService getAmbulanceTeamService() {
        return ambulanceTeamService;
    }
}

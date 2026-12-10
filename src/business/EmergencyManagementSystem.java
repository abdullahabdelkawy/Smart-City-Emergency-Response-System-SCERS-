
package business;

import dataaccess.PersistenceManager;
import java.io.IOException;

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

        // Load previously saved data.
        data.loadAll();

        // Initialize services.
        ambulanceService =
                new AmbulanceService(data.getAmbulances());

        hospitalService =
                new HospitalService(data.getHospitals());

        emergencyService =
                new EmergencyService(
                        data.getEmergencies(),
                        ambulanceService
                );

        // Restore ambulance assignments.
        emergencyService.restoreAssignments(
                data.getAmbulanceAssignments()
        );

        patientService =
                new PatientService(
                        data.getPatients(),
                        hospitalService,
                        emergencyService
                );

        reporterService =
                new ReporterService(emergencyService);

        operatorService =
                new EmergencyOperatorService(emergencyService);

        ambulanceTeamService =
                new AmbulanceTeamService(
                        emergencyService,
                        hospitalService
                );
    }

    // Save all application data.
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

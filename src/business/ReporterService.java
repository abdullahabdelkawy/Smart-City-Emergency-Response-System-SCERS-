
package business;

import model.Reporter;
import model.Emergency;
import model.Patient;

import java.util.ArrayList;

public class ReporterService {

    private EmergencyService emergencyService;
    private PatientService patientService;
    private ArrayList<Reporter> reporters;

    public ReporterService(
            EmergencyService emergencyService,
            PatientService patientService,
            ArrayList<Reporter> reporters) {

        this.emergencyService = emergencyService;
        this.patientService = patientService;
        this.reporters = reporters;
    }

    // Generate the next available reporter ID.
    public String generateReporterID() {

        int number = 1;
        String reporterID;

        do {
            reporterID = String.format("R%03d", number);
            number++;

        } while (findReporter(reporterID) != null);

        return reporterID;
    }

    // Find a reporter using their ID.
    public Reporter findReporter(String reporterID) {

        for (Reporter reporter : reporters) {

            if (reporter.getReporter_ID().equals(reporterID)) {
                return reporter;
            }
        }

        return null;
    }

    // Submit an emergency and register its reporter and patients.
    public Emergency submitEmergency(
            Reporter reporter,
            Emergency emergency,
            ArrayList<Patient> patients) {

        if (reporter == null || emergency == null || patients == null) {
            return null;
        }

        if (patients.size() != emergency.getNumPatients()) {
            return null;
        }

        if (findReporter(reporter.getReporter_ID()) != null) {
            return null;
        }

        // Check all patient IDs before registering anything.
        for (Patient patient : patients) {

            if (patient == null
                    || patientService.findPatient(
                    patient.getPatient_ID()) != null) {
                return null;
            }
        }

        // Register the emergency.
        Emergency reportedEmergency =
                emergencyService.reportEmergency(
                        reporter.reportEmergency(emergency)
                );

        if (reportedEmergency == null) {
            return null;
        }

        // Register each patient and link them to the emergency.
        for (Patient patient : patients) {

            patientService.registerPatient(patient);
            reportedEmergency.addPatient(patient);
        }

        // Store the reporter in the shared collection.
        reporters.add(reporter);

        return reportedEmergency;
    }

    // Keep the older method available for compatibility.
    public Emergency submitEmergency(
            Reporter reporter,
            Emergency emergency) {

        if (reporter == null || emergency == null) {
            return null;
        }

        Emergency reportedEmergency =
                emergencyService.reportEmergency(
                        reporter.reportEmergency(emergency)
                );

        if (reportedEmergency != null
                && findReporter(reporter.getReporter_ID()) == null) {
            reporters.add(reporter);
        }

        return reportedEmergency;
    }

    public ArrayList<Reporter> getReporters() {
        return reporters;
    }
}

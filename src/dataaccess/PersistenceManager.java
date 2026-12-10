
package dataaccess;

import model.*;

import java.io.IOException;
import java.util.ArrayList;

public class PersistenceManager {

    private ArrayList<Emergency> emergencies;
    private ArrayList<Patient> patients;
    private ArrayList<Ambulance> ambulances;
    private ArrayList<Hospital> hospitals;
    private ArrayList<Reporter> reporters;
    private ArrayList<EmergencyOperator> operators;
    private ArrayList<AmbulanceTeam> teams;
    private ArrayList<String> ambulanceAssignments;

    private FileManager<Emergency> emergencyFile;
    private FileManager<Patient> patientFile;
    private FileManager<Ambulance> ambulanceFile;
    private FileManager<Hospital> hospitalFile;
    private FileManager<Reporter> reporterFile;
    private FileManager<EmergencyOperator> operatorFile;
    private FileManager<AmbulanceTeam> teamFile;
    private FileManager<String> assignmentFile;

    public PersistenceManager() {

        emergencies = new ArrayList<>();
        patients = new ArrayList<>();
        ambulances = new ArrayList<>();
        hospitals = new ArrayList<>();
        reporters = new ArrayList<>();
        operators = new ArrayList<>();
        teams = new ArrayList<>();
        ambulanceAssignments = new ArrayList<>();

        emergencyFile = new FileManager<>("emergencies.txt");
        patientFile = new FileManager<>("patients.txt");
        ambulanceFile = new FileManager<>("ambulances.txt");
        hospitalFile = new FileManager<>("hospitals.txt");
        reporterFile = new FileManager<>("reporters.txt");
        operatorFile = new FileManager<>("operators.txt");
        teamFile = new FileManager<>("teams.txt");
        assignmentFile = new FileManager<>("assignments.txt");
    }

    public void loadAll() throws IOException {

        // Patients must be loaded before emergencies.
        patients = patientFile.loadData(
                TextConverter::textToPatient
        );

        emergencies = emergencyFile.loadData(
                line -> TextConverter.textToEmergency(line, patients)
        );

        ambulances = ambulanceFile.loadData(
                TextConverter::textToAmbulance
        );

        hospitals = hospitalFile.loadData(
                TextConverter::textToHospital
        );

        reporters = reporterFile.loadData(
                TextConverter::textToReporter
        );

        operators = operatorFile.loadData(
                TextConverter::textToOperator
        );

        teams = teamFile.loadData(
                TextConverter::textToTeam
        );

        ambulanceAssignments = assignmentFile.loadData(
                line -> line
        );
    }

    public void saveAll() throws IOException {

        patientFile.saveData(
                patients,
                TextConverter::patientToText
        );

        emergencyFile.saveData(
                emergencies,
                TextConverter::emergencyToText
        );

        ambulanceFile.saveData(
                ambulances,
                TextConverter::ambulanceToText
        );

        hospitalFile.saveData(
                hospitals,
                TextConverter::hospitalToText
        );

        reporterFile.saveData(
                reporters,
                TextConverter::reporterToText
        );

        operatorFile.saveData(
                operators,
                TextConverter::operatorToText
        );

        teamFile.saveData(
                teams,
                TextConverter::teamToText
        );

        assignmentFile.saveData(
                ambulanceAssignments,
                line -> line
        );
    }

    public ArrayList<Emergency> getEmergencies() {
        return emergencies;
    }

    public ArrayList<Patient> getPatients() {
        return patients;
    }

    public ArrayList<Ambulance> getAmbulances() {
        return ambulances;
    }

    public ArrayList<Hospital> getHospitals() {
        return hospitals;
    }

    public ArrayList<Reporter> getReporters() {
        return reporters;
    }

    public ArrayList<EmergencyOperator> getOperators() {
        return operators;
    }

    public ArrayList<AmbulanceTeam> getTeams() {
        return teams;
    }

    public ArrayList<String> getAmbulanceAssignments() {
        return ambulanceAssignments;
    }

    public void setAmbulanceAssignments(
            ArrayList<String> ambulanceAssignments) {

        this.ambulanceAssignments = ambulanceAssignments;
    }
}


package dataaccess;

import model.*;

import java.util.ArrayList;

public class TextConverter {

    // =========================
    // EMERGENCY CONVERSION
    // =========================

    public static String emergencyToText(Emergency e) {

        StringBuilder patientIDs = new StringBuilder();

        for (Patient p : e.getPatients()) {

            if (patientIDs.length() > 0) {
                patientIDs.append("~");
            }

            patientIDs.append(p.getPatient_ID());
        }

        String hospitalID = e.getHospital_ID() == null
                ? ""
                : e.getHospital_ID();

        return e.getLocation() + "|" +
                e.getIncidentID() + "|" +
                e.getNumPatients() + "|" +
                e.getInjuryType() + "|" +
                e.getSeverity() + "|" +
                e.getCurrentStatus() + "|" +
                patientIDs + "|" +
                hospitalID;
    }

    public static Emergency textToEmergency(String line) {

        String[] data = line.split("\\|", -1);

        Emergency emergency = new Emergency(
                data[0],
                data[1],
                Integer.parseInt(data[2]),
                data[3],
                data[4],
                data[5]
        );

        // Restore hospital assignment.
        if (data.length > 7 && !data[7].isEmpty()) {
            emergency.setHospital_ID(data[7]);
        }

        return emergency;
    }

    public static Emergency textToEmergency(
            String line, ArrayList<Patient> allPatients) {

        String[] data = line.split("\\|", -1);

        Emergency emergency = textToEmergency(line);

        // Restore patient relationships.
        if (data.length > 6 && !data[6].isEmpty()) {

            String[] patientIDs = data[6].split("~");

            for (String patientID : patientIDs) {

                for (Patient patient : allPatients) {

                    if (patient.getPatient_ID().equals(patientID)) {
                        emergency.addPatient(patient);
                        break;
                    }
                }
            }
        }

        return emergency;
    }

    // =========================
    // PATIENT CONVERSION
    // =========================

    public static String patientToText(Patient p) {

        String hospitalID = p.getHospital_ID() == null
                ? ""
                : p.getHospital_ID();

        return p.getPatient_ID() + "|" +
                p.getCondition() + "|" +
                p.getInjuryType() + "|" +
                p.getSeverity() + "|" +
                p.isRequires_hosp() + "|" +
                hospitalID;
    }

    public static Patient textToPatient(String line) {

        String[] data = line.split("\\|", -1);

        Patient patient;

        // New format:
        // ID | Condition | Injury Type | Severity | Requires Hospital | Hospital ID
        if (data.length >= 6) {

            patient = new Patient(
                    data[0],
                    data[2],
                    data[3]
            );

            patient.setRequires_hosp(
                    Boolean.parseBoolean(data[4])
            );

            if (!data[5].isEmpty()) {
                patient.assignHospital(data[5]);
            }
        }

        // Old format:
        // ID | Condition | Requires Hospital | Hospital ID
        else {

            patient = new Patient(
                    data[0],
                    data[1],
                    Boolean.parseBoolean(data[2])
            );

            if (data.length > 3 && !data[3].isEmpty()) {
                patient.assignHospital(data[3]);
            }
        }

        return patient;
    }

    // =========================
    // AMBULANCE CONVERSION
    // =========================

    public static String ambulanceToText(Ambulance a) {

        return a.getAmbulance_ID() + "|" +
                a.getPatientCapacity() + "|" +
                a.isAvailable();
    }

    public static Ambulance textToAmbulance(String line) {

        String[] data = line.split("\\|", -1);

        return new Ambulance(
                data[0],
                Integer.parseInt(data[1]),
                Boolean.parseBoolean(data[2])
        );
    }

    // =========================
    // HOSPITAL CONVERSION
    // =========================

    public static String hospitalToText(Hospital h) {

        return h.getHospital_ID() + "|" +
                h.getLocation() + "|" +
                h.getHospital_name() + "|" +
                h.getAvailableBeds() + "|" +
                h.getEmergencyCapacity() + "|" +
                String.join("~", h.getMedicalSpecialists());
    }

    public static Hospital textToHospital(String line) {

        String[] data = line.split("\\|", -1);

        ArrayList<String> specialists = new ArrayList<>();

        if (!data[5].isEmpty()) {

            String[] values = data[5].split("~");

            for (String value : values) {
                specialists.add(value);
            }
        }

        return new Hospital(
                data[0],
                data[1],
                data[2],
                Integer.parseInt(data[3]),
                Integer.parseInt(data[4]),
                specialists
        );
    }

    // =========================
    // REPORTER CONVERSION
    // =========================

    public static String reporterToText(Reporter r) {

        return r.getFirstName() + "|" +
                r.getLastName() + "|" +
                r.getEmail() + "|" +
                r.getPhoneNumber() + "|" +
                r.getReporter_ID();
    }

    public static Reporter textToReporter(String line) {

        String[] data = line.split("\\|", -1);

        return new Reporter(
                data[0],
                data[1],
                data[2],
                data[3],
                data[4]
        );
    }

    // =========================
    // EMERGENCY OPERATOR CONVERSION
    // =========================

    public static String operatorToText(EmergencyOperator op) {

        return op.getFirstName() + "|" +
                op.getLastName() + "|" +
                op.getEmail() + "|" +
                op.getPhoneNumber() + "|" +
                op.getOperator_ID();
    }

    public static EmergencyOperator textToOperator(String line) {

        String[] data = line.split("\\|", -1);

        return new EmergencyOperator(
                data[0],
                data[1],
                data[2],
                data[3],
                data[4]
        );
    }

    // =========================
    // AMBULANCE TEAM CONVERSION
    // =========================

    public static String teamToText(AmbulanceTeam t) {

        return t.getFirstName() + "|" +
                t.getLastName() + "|" +
                t.getEmail() + "|" +
                t.getPhoneNumber() + "|" +
                t.getTeamID();
    }

    public static AmbulanceTeam textToTeam(String line) {

        String[] data = line.split("\\|", -1);

        return new AmbulanceTeam(
                data[0],
                data[1],
                data[2],
                data[3],
                data[4]
        );
    }
}

package controller;

import model.Patient;
import util.CSVReader;
import util.CSVWriter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PatientController {

    private final List<Patient> patientRegistry = new ArrayList<>();
    private static final String PATIENT_FILE = "data/patients.csv";

    /* =====================
       LOAD / IMPORT
       ===================== */

    public void loadFromCsv(String path) {
        patientRegistry.clear();
        List<String[]> rows = CSVReader.readCSV(path);

        for (int i = 1; i < rows.size(); i++) {
            Patient parsed = mapRowToPatient(rows.get(i));
            if (parsed != null) {
                patientRegistry.add(parsed);
            }
        }
        System.out.println("Patients imported: " + patientRegistry.size());
    }

    private Patient mapRowToPatient(String[] row) {
        try {
            return new Patient(
                    row[0],
                    row[1],
                    row[2],
                    LocalDate.parse(row[3]),
                    row[4],
                    row[5],
                    row[6],
                    row[7],
                    row[8],
                    row[9],
                    row[10],
                    row[11],
                    LocalDate.parse(row[12]),
                    row[13]
            );
        } catch (Exception ex) {
            System.err.println("Invalid patient row skipped: " + ex.getMessage());
            return null;
        }
    }

    /* =====================
       CREATE / UPDATE / DELETE
       ===================== */

    public boolean registerPatient(Patient patient) {
        if (patient == null) return false;

        patient.register();
        patientRegistry.add(patient);
        persist();
        return true;
    }

    public boolean reviseContactDetails(String patientId, String address, String phone, String email) {
        Patient target = findById(patientId);
        if (target == null) return false;

        target.updateDetails(address, phone, email);
        persist();
        return true;
    }

    public boolean removePatient(String patientId) {
        boolean deleted = patientRegistry.removeIf(p -> p.getPatientID().equals(patientId));
        if (deleted) {
            persist();
        }
        return deleted;
    }

    /* =====================
       QUERY OPERATIONS
       ===================== */

    public Patient findById(String id) {
        for (Patient p : patientRegistry) {
            if (p.getPatientID().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public List<Patient> listAll() {
        return new ArrayList<>(patientRegistry);
    }

    public List<Patient> findByName(String keyword) {
        List<Patient> matches = new ArrayList<>();
        String token = keyword.toLowerCase();

        for (Patient p : patientRegistry) {
            if (p.getFirstName().toLowerCase().contains(token)
                    || p.getLastName().toLowerCase().contains(token)) {
                matches.add(p);
            }
        }
        return matches;
    }

    /* =====================
       CSV PERSISTENCE
       ===================== */

    private void persist() {
        List<String[]> rows = new ArrayList<>();
        rows.add(csvHeader());

        for (Patient p : patientRegistry) {
            rows.add(serialize(p));
        }

        CSVWriter.writeCSV(PATIENT_FILE, rows);
        System.out.println("Patient records saved");
    }

    private String[] csvHeader() {
        return new String[]{
                "patient_id", "first_name", "last_name", "date_of_birth",
                "nhs_number", "gender", "phone_number", "email",
                "address", "postcode", "emergency_contact_name",
                "emergency_contact_phone", "registration_date", "gp_surgery_id"
        };
    }

    private String[] serialize(Patient p) {
        return new String[]{
                p.getPatientID(),
                p.getFirstName(),
                p.getLastName(),
                p.getDateOfBirth().toString(),
                p.getNhsNumber(),
                p.getGender(),
                p.getPhoneNumber(),
                p.getEmail(),
                p.getAddress(),
                p.getPostcode(),
                p.getEmergencyContactName(),
                p.getEmergencyContactPhone(),
                p.getRegistrationDate().toString(),
                p.getGpSurgeryID()
        };
    }

    /* =====================
       ID GENERATION
       ===================== */

    public String nextPatientId() {
        int highest = patientRegistry.stream()
                .map(Patient::getPatientID)
                .filter(id -> id.startsWith("P"))
                .map(id -> id.substring(1))
                .filter(s -> s.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);

        return String.format("P%03d", highest + 1);
    }
}

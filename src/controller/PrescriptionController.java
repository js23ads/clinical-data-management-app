package controller;

import model.Prescription;
import util.CSVReader;
import util.CSVWriter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionController {

    private final List<Prescription> prescriptionLedger = new ArrayList<>();

    private static final String DATA_FILE = "data/prescriptions.csv";
    private static final String OUTPUT_FILE = "output/new_prescriptions.csv";

    /* =====================
       IMPORT
       ===================== */

    public void importFromCsv(String path) {
        prescriptionLedger.clear();
        List<String[]> rows = CSVReader.readCSV(path);

        for (int i = 1; i < rows.size(); i++) {
            Prescription parsed = mapRow(rows.get(i), i);
            if (parsed != null) {
                prescriptionLedger.add(parsed);
            }
        }

        System.out.println("Prescriptions imported: " + prescriptionLedger.size());
    }

    private Prescription mapRow(String[] row, int index) {
        try {
            LocalDate collection = resolveOptionalDate(row, 14);
            int quantity = parseQuantity(row[9]);

            return new Prescription(
                    row[0], row[1], row[2], row[3],
                    LocalDate.parse(row[4]),
                    row[5], row[6], row[7],
                    Integer.parseInt(row[8]),
                    quantity,
                    row[10], row[11], row[12],
                    LocalDate.parse(row[13]),
                    collection
            );
        } catch (Exception ex) {
            System.err.println("Invalid prescription row [" + index + "]");
            return null;
        }
    }

    private LocalDate resolveOptionalDate(String[] row, int idx) {
        if (row.length > idx && row[idx] != null && !row[idx].isBlank()) {
            return LocalDate.parse(row[idx]);
        }
        return null;
    }

    private int parseQuantity(String raw) {
        StringBuilder digits = new StringBuilder();
        for (char c : raw.toCharArray()) {
            if (Character.isDigit(c)) {
                digits.append(c);
            }
        }
        return digits.length() == 0 ? 0 : Integer.parseInt(digits.toString());
    }

    /* =====================
       CREATE / UPDATE / DELETE
       ===================== */

    public boolean issue(Prescription prescription) {
        if (prescription == null) return false;

        prescription.issuePrescription();
        prescriptionLedger.add(prescription);

        persist();
        appendNew(prescription);

        return true;
    }

    public boolean revise(String prescriptionId, String status, String notes) {
        Prescription target = findById(prescriptionId);
        if (target == null) return false;

        target.setStatus(status);
        target.setNotes(notes);
        persist();
        return true;
    }

    public boolean remove(String prescriptionId) {
        boolean deleted = prescriptionLedger.removeIf(
                p -> p.getPrescriptionID().equals(prescriptionId)
        );
        if (deleted) {
            persist();
        }
        return deleted;
    }

    /* =====================
       QUERIES
       ===================== */

    public Prescription findById(String id) {
        for (Prescription p : prescriptionLedger) {
            if (p.getPrescriptionID().equals(id)) {
                return p;
            }
        }
        return null;
    }

    public List<Prescription> listAll() {
        return new ArrayList<>(prescriptionLedger);
    }

    /* =====================
       CSV WRITE
       ===================== */

    private void persist() {
        List<String[]> rows = new ArrayList<>();
        rows.add(csvHeader());

        for (Prescription p : prescriptionLedger) {
            rows.add(serialize(p));
        }

        CSVWriter.writeCSV(DATA_FILE, rows);
        System.out.println("Prescription data saved");
    }

    private void appendNew(Prescription p) {
        List<String[]> single = new ArrayList<>();
        single.add(serialize(p));
        CSVWriter.appendCSV(OUTPUT_FILE, single);
    }

    private String[] csvHeader() {
        return new String[]{
                "prescription_id", "patient_id", "clinician_id", "appointment_id",
                "prescription_date", "medication_name", "dosage", "frequency",
                "duration_days", "quantity", "instructions", "pharmacy_name",
                "status", "issue_date", "collection_date"
        };
    }

    private String[] serialize(Prescription p) {
        String collection = p.getCollectionDate() == null
                ? ""
                : p.getCollectionDate().toString();

        return new String[]{
                p.getPrescriptionID(),
                p.getPatientID(),
                p.getClinicianID(),
                p.getAppointmentID(),
                p.getPrescriptionDate().toString(),
                p.getMedicationName(),
                p.getDosage(),
                p.getFrequency(),
                String.valueOf(p.getDurationDays()),
                String.valueOf(p.getQuantity()),
                p.getInstructions(),
                p.getPharmacyName(),
                p.getStatus(),
                p.getIssueDate().toString(),
                collection
        };
    }

    /* =====================
       ID GENERATION
       ===================== */

    public String nextPrescriptionId() {
        int highest = prescriptionLedger.stream()
                .map(Prescription::getPrescriptionID)
                .filter(id -> id.startsWith("RX"))
                .map(id -> id.substring(2))
                .filter(s -> s.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);

        return String.format("RX%03d", highest + 1);
    }
}

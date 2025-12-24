package controller;

import model.Appointment;
import util.CSVReader;
import util.CSVWriter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentController {

    private final List<Appointment> appointmentStore = new ArrayList<>();
    private static final String DEFAULT_PATH = "data/appointments.csv";

    /* =====================
       DATA LOADING
       ===================== */

    public void importFromCsv(String csvPath) {
        appointmentStore.clear();
        List<String[]> rows = CSVReader.readCSV(csvPath);

        for (int index = 1; index < rows.size(); index++) {
            Appointment parsed = parseRow(rows.get(index));
            if (parsed != null) {
                appointmentStore.add(parsed);
            }
        }
        System.out.println("Appointments imported: " + appointmentStore.size());
    }

    private Appointment parseRow(String[] row) {
        try {
            return new Appointment(
                    row[0], row[1], row[2], row[3],
                    LocalDate.parse(row[4]),
                    LocalTime.parse(row[5]),
                    Integer.parseInt(row[6]),
                    row[7], row[8], row[9], row[10],
                    LocalDate.parse(row[11]),
                    LocalDate.parse(row[12])
            );
        } catch (Exception ex) {
            System.err.println("Skipping invalid appointment row: " + ex.getMessage());
            return null;
        }
    }

    /* =====================
       CRUD OPERATIONS
       ===================== */

    public boolean createAppointment(Appointment appointment) {
        if (appointment == null) return false;

        appointment.book();
        appointmentStore.add(appointment);
        persist();
        return true;
    }

    public boolean reviseAppointment(String id, LocalDate date, LocalTime time, String status) {
        Appointment target = findById(id);
        if (target == null) return false;

        target.modify(date, time);
        target.setStatus(status);
        persist();
        return true;
    }

    public boolean cancelAppointment(String id) {
        Appointment target = findById(id);
        if (target == null) return false;

        target.cancel();
        boolean deleted = appointmentStore.removeIf(a -> a.getAppointmentID().equals(id));

        if (deleted) {
            persist();
        }
        return deleted;
    }

    /* =====================
       QUERY METHODS
       ===================== */

    public Appointment findById(String appointmentId) {
        for (Appointment a : appointmentStore) {
            if (a.getAppointmentID().equals(appointmentId)) {
                return a;
            }
        }
        return null;
    }

    public List<Appointment> fetchAll() {
        return new ArrayList<>(appointmentStore);
    }

    /* =====================
       PERSISTENCE
       ===================== */

    private void persist() {
        List<String[]> output = new ArrayList<>();
        output.add(csvHeader());

        for (Appointment a : appointmentStore) {
            output.add(serialize(a));
        }

        CSVWriter.writeCSV(DEFAULT_PATH, output);
        System.out.println("Appointments persisted to file");
    }

    private String[] csvHeader() {
        return new String[]{
                "appointment_id", "patient_id", "clinician_id", "facility_id",
                "appointment_date", "appointment_time", "duration_minutes",
                "appointment_type", "status", "reason_for_visit",
                "notes", "created_date", "last_modified"
        };
    }

    private String[] serialize(Appointment a) {
        return new String[]{
                a.getAppointmentID(),
                a.getPatientID(),
                a.getClinicianID(),
                a.getFacilityID(),
                a.getAppointmentDate().toString(),
                a.getAppointmentTime().toString(),
                String.valueOf(a.getDurationMinutes()),
                a.getAppointmentType(),
                a.getStatus(),
                a.getReasonForVisit(),
                a.getNotes(),
                a.getCreatedDate().toString(),
                a.getLastModified().toString()
        };
    }

    /* =====================
       ID GENERATION
       ===================== */

    public String nextAppointmentId() {
        int highest = appointmentStore.stream()
                .map(Appointment::getAppointmentID)
                .filter(id -> id.startsWith("A"))
                .map(id -> id.substring(1))
                .filter(num -> num.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);

        return String.format("A%03d", highest + 1);
    }
}

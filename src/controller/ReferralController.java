package controller;

import model.Referral;
import util.CSVReader;
import util.CSVWriter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReferralController {

    private final List<Referral> referralRegister = new ArrayList<>();
    private static final String REFERRAL_FILE = "data/referrals.csv";

    /* =====================
       IMPORT
       ===================== */

    public void importFromCsv(String path) {
        referralRegister.clear();
        List<String[]> rows = CSVReader.readCSV(path);

        for (int i = 1; i < rows.size(); i++) {
            Referral parsed = mapRow(rows.get(i));
            if (parsed != null) {
                referralRegister.add(parsed);
            }
        }

        System.out.println("Referrals imported: " + referralRegister.size());
    }

    private Referral mapRow(String[] row) {
        try {
            return new Referral(
                    row[0], row[1], row[2], row[3], row[4], row[5],
                    LocalDate.parse(row[6]),
                    row[7], row[8], row[9], row[10], row[11],
                    row[12], row[13],
                    LocalDate.parse(row[14]),
                    LocalDate.parse(row[15])
            );
        } catch (Exception ex) {
            System.err.println("Skipping invalid referral record");
            return null;
        }
    }

    /* =====================
       CREATE / UPDATE / DELETE
       ===================== */

    public boolean submitReferral(Referral referral) {
        if (referral == null) return false;

        referral.sendReferral();
        referralRegister.add(referral);

        // Queue for processing (unchanged behavior)
        ReferralManager.getInstance().enqueue(referral);

        persist();
        return true;
    }

    public boolean reviseReferral(String referralId, String status, String notes) {
        Referral target = findById(referralId);
        if (target == null) return false;

        target.setStatus(status);
        target.setNotes(notes);
        target.setLastUpdated(LocalDate.now());

        persist();
        return true;
    }

    public boolean removeReferral(String referralId) {
        boolean deleted = referralRegister.removeIf(
                r -> r.getReferralID().equals(referralId)
        );

        if (deleted) {
            persist();
        }
        return deleted;
    }

    /* =====================
       QUERY
       ===================== */

    public Referral findById(String id) {
        for (Referral r : referralRegister) {
            if (r.getReferralID().equals(id)) {
                return r;
            }
        }
        return null;
    }

    public List<Referral> listAll() {
        return new ArrayList<>(referralRegister);
    }

    /* =====================
       CSV WRITE
       ===================== */

    private void persist() {
        List<String[]> rows = new ArrayList<>();
        rows.add(csvHeader());

        for (Referral r : referralRegister) {
            rows.add(serialize(r));
        }

        CSVWriter.writeCSV(REFERRAL_FILE, rows);
        System.out.println("Referral data saved");
    }

    private String[] csvHeader() {
        return new String[]{
                "referral_id", "patient_id",
                "referring_clinician_id", "referred_to_clinician_id",
                "referring_facility_id", "referred_to_facility_id",
                "referral_date", "urgency_level",
                "referral_reason", "clinical_summary",
                "requested_investigations", "status",
                "appointment_id", "notes",
                "created_date", "last_updated"
        };
    }

    private String[] serialize(Referral r) {
        return new String[]{
                r.getReferralID(),
                r.getPatientID(),
                r.getReferringClinicianID(),
                r.getReferredToClinicianID(),
                r.getReferringFacilityID(),
                r.getReferredToFacilityID(),
                r.getReferralDate().toString(),
                r.getUrgencyLevel(),
                r.getReferralReason(),
                r.getClinicalSummary(),
                r.getRequestedInvestigations(),
                r.getStatus(),
                r.getAppointmentID(),
                r.getNotes(),
                r.getCreatedDate().toString(),
                r.getLastUpdated().toString()
        };
    }

    /* =====================
       ID GENERATION
       ===================== */

    public String nextReferralId() {
        int highest = referralRegister.stream()
                .map(Referral::getReferralID)
                .filter(id -> id.startsWith("R"))
                .map(id -> id.substring(1))
                .filter(s -> s.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);

        return String.format("R%03d", highest + 1);
    }
}

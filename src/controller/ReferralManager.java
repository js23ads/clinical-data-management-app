package controller;

import model.Referral;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ReferralManager {

    private static ReferralManager shared;

    private final Deque<Referral> pendingReferrals;
    private final List<String> auditLog;

    private static final String OUTPUT_FILE = "output/new_referrals.txt";
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ReferralManager() {
        this.pendingReferrals = new ArrayDeque<>();
        this.auditLog = new ArrayList<>();
        record("Referral manager started");
    }

    /* =====================
       SINGLETON ACCESS
       ===================== */

    public static synchronized ReferralManager getInstance() {
        if (shared == null) {
            shared = new ReferralManager();
        }
        return shared;
    }

    /* =====================
       QUEUE OPERATIONS
       ===================== */

    public void enqueue(Referral referral) {
        if (referral == null) return;

        pendingReferrals.addLast(referral);
        record("Queued referral: " + referral.getReferralID());
    }

    public Referral processNext() {
        Referral next = pendingReferrals.pollFirst();
        if (next != null) {
            record("Processing referral: " + next.getReferralID());
        }
        return next;
    }

    public int queueSize() {
        return pendingReferrals.size();
    }

    /* =====================
       EMAIL GENERATION
       ===================== */

    public String buildReferralEmail(
            Referral referral,
            String patientName,
            String senderName,
            String receiverName,
            String facility
    ) {
        String today = LocalDate.now().format(DATE_FMT);

        String email =
                "\n================== REFERRAL EMAIL ==================\n" +
                        "Date: " + today + "\n\n" +
                        "To: " + receiverName + "\n" +
                        "From: " + senderName + "\n" +
                        "Facility: " + facility + "\n\n" +
                        "Subject: Patient Referral - " + patientName + "\n" +
                        "----------------------------------------------------\n\n" +
                        "Referral ID: " + referral.getReferralID() + "\n" +
                        "Patient ID: " + referral.getPatientID() + "\n" +
                        "Patient Name: " + patientName + "\n\n" +
                        "Urgency Level: " + referral.getUrgencyLevel() + "\n" +
                        "Referral Reason: " + referral.getReferralReason() + "\n\n" +
                        "Clinical Summary:\n" + referral.getClinicalSummary() + "\n\n" +
                        "Requested Investigations:\n" + referral.getRequestedInvestigations() + "\n\n" +
                        "Notes: " + referral.getNotes() + "\n" +
                        "====================================================\n";

        record("Referral email prepared: " + referral.getReferralID());
        return email;
    }

    /* =====================
       FILE OUTPUT
       ===================== */

    public boolean persistEmail(String content, String referralId) {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(OUTPUT_FILE, true))) {

            writer.write(content);
            writer.newLine();
            writer.newLine();

            record("Referral email saved: " + referralId);
            return true;

        } catch (IOException ex) {
            record("ERROR writing referral " + referralId);
            return false;
        }
    }

    /* =====================
       EHR SYNC (SIMULATED)
       ===================== */

    public void syncEhr(Referral referral) {
        record("EHR synced for patient: " + referral.getPatientID());
    }

    /* =====================
       AUDIT LOG
       ===================== */

    private void record(String message) {
        String timestamp = LocalDate.now().format(DATE_FMT);
        auditLog.add("[" + timestamp + "] " + message);
    }

    public List<String> getAuditTrail() {
        return new ArrayList<>(auditLog);
    }
}

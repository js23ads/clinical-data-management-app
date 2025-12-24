package model;

public class MedicalRecord {

    private String recordID;
    private String diagnosis;
    private String treatmentHistory;

    public MedicalRecord(
            String recordID,
            String diagnosis,
            String treatmentHistory
    ) {
        this.recordID = recordID;
        this.diagnosis = diagnosis;
        this.treatmentHistory = treatmentHistory;
    }

    /* =====================
       RECORD OPERATIONS
       ===================== */

    public void viewRecord() {
        // intentionally left blank
    }

    public void updateRecord(String newDiagnosis, String newTreatment) {
        this.diagnosis = newDiagnosis;
        this.treatmentHistory = newTreatment;
    }

    /* =====================
       GETTERS
       ===================== */

    public String getRecordID() {
        return recordID;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public String getTreatmentHistory() {
        return treatmentHistory;
    }
}

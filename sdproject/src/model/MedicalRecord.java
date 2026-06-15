package model;

public class MedicalRecord {
    private String recordId;
    private String patientId;
    private String diagnosis;
    private String treatmentPlan;

    public MedicalRecord(String recordId, String patientId, String diagnosis, String treatmentPlan) {
        this.recordId = recordId;
        this.patientId = patientId;
        this.diagnosis = diagnosis;
        this.treatmentPlan = treatmentPlan;
    }

    public String getRecordId()      { return recordId; }
    public String getPatientId()     { return patientId; }
    public String getDiagnosis()     { return diagnosis; }
    public String getTreatmentPlan() { return treatmentPlan; }
}
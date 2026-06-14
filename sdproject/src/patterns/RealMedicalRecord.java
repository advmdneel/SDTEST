package patterns;

import model.MedicalRecord;

public class RealMedicalRecord implements MedicalRecordAccess {

    private MedicalRecord medicalRecord;

    public RealMedicalRecord(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
    }

    @Override
    public String viewRecord(String requesterRole, String requesterName, String patientName) {
        return "Record ID: " + medicalRecord.getRecordId() + "\n" +
               "Patient ID: " + medicalRecord.getPatientId() + "\n" +
               "Diagnosis: " + medicalRecord.getDiagnosis() + "\n" +
               "Treatment Plan: " + medicalRecord.getTreatmentPlan();
    }
}
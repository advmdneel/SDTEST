package patterns;

public interface MedicalRecordAccess {
    String viewRecord(String requesterRole, String requesterName, String patientName);
}
package patterns;

import model.MedicalRecord;

public class MedicalRecordProxy implements MedicalRecordAccess {

    private RealMedicalRecord realMedicalRecord;
    private MedicalRecord medicalRecord;

    public MedicalRecordProxy(MedicalRecord medicalRecord) {
        this.medicalRecord = medicalRecord;
    }

    @Override
    public String viewRecord(String requesterRole, String requesterName, String patientName) {

        if (!checkAccess(requesterRole, requesterName, patientName)) {
            return "Access Denied.\nYou are not authorized to view this medical record.";
        }

        if (realMedicalRecord == null) {
            realMedicalRecord = new RealMedicalRecord(medicalRecord);
        }

        return realMedicalRecord.viewRecord(requesterRole, requesterName, patientName);
    }

    private boolean checkAccess(String requesterRole, String requesterName, String patientName) {

        if (requesterRole.equalsIgnoreCase("Doctor")) {
            return true;
        }

        if (requesterRole.equalsIgnoreCase("Admin")) {
            return true;
        }

        if (requesterRole.equalsIgnoreCase("Patient")
                && requesterName.equalsIgnoreCase(patientName)) {
            return true;
        }

        return false;
    }
}
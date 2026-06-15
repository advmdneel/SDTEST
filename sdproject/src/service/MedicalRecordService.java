package service;

import model.MedicalRecord;
import repository.MedicalRecordRepository;

import java.util.List;

public class MedicalRecordService {

    private final MedicalRecordRepository repo;

    public MedicalRecordService() {
        this.repo = new MedicalRecordRepository();
    }

    // Patient: get their own single record
    public MedicalRecord getRecord(String patientId) {
        return repo.getByPatientId(patientId);
    }

    // Doctor: get all records for patients they have appointments with
    public List<MedicalRecord> getRecordsByDoctor(String doctorId) {
        return repo.getByDoctorId(doctorId);
    }

    // Admin: get all records in the system
    public List<MedicalRecord> getAllRecords() {
        return repo.getAllRecords();
    }

    public boolean updateRecord(String patientId, String diagnosis, String treatmentPlan) {
        return repo.update(patientId, diagnosis, treatmentPlan);
    }
}
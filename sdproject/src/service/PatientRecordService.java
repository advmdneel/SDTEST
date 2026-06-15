package service;

import model.PatientRecordDTO;
import repository.PatientRecordRepository;

import java.util.List;

public class PatientRecordService {

    private final PatientRecordRepository repo;

    public PatientRecordService() {
        this.repo = new PatientRecordRepository();
    }

    public List<PatientRecordDTO> getPatientRecordsByDoctor(String doctorUserId) {
        return repo.getPatientRecordsByDoctorUserId(doctorUserId);
    }
}
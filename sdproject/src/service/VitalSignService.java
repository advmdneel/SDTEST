package service;

import model.VitalSignRecord;
import repository.VitalSignRepository;

import java.util.List;

public class VitalSignService {

    private final VitalSignRepository repo;

    public VitalSignService() {
        this.repo = new VitalSignRepository();
    }

    public List<VitalSignRecord> getByDoctorUserId(String userId) {
        return repo.getByDoctorUserId(userId);
    }

    public List<VitalSignRecord> getByPatientUserId(String userId) {
        return repo.getByPatientUserId(userId);
    }
}
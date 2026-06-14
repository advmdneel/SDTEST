package service;

import model.Appointment;
import repository.AppointmentRepository;

import java.util.List;

public class AppointmentService {

    private final AppointmentRepository repo;

    public AppointmentService() {
        this.repo = new AppointmentRepository();
    }

    public Appointment getAppointmentById(String appointmentId) {
        return repo.getById(appointmentId);
    }

    public boolean bookAppointment(Appointment appointment) {
        return repo.save(appointment);
    }

    public List<Appointment> getAllAppointments() {
        return repo.getAllAppointments();
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return repo.getByPatient(patientId);
    }

    public List<Appointment> getActiveAppointmentsByPatient(String patientId) {
        return repo.getByPatient(patientId).stream()
                .filter(a -> !a.getStatus().equalsIgnoreCase("Cancelled")
                          && !a.getStatus().equalsIgnoreCase("Rejected"))
                .toList();
    }

    public List<Appointment> getPendingAppointments() {
        return repo.getByStatus("Pending");
    }

    public boolean updateAppointmentStatus(String appointmentId, String status) {
        return repo.updateStatus(appointmentId, status);
    }
}
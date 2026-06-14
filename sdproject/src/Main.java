import io.javalin.Javalin;
import service.*;
//import model.VitalSignRecord;
import model.User;
import model.Appointment;

import java.util.Map;
import java.util.UUID;

public class Main {

    public static void main(String[] args) {

        Javalin app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors -> {
                cors.addRule(it -> it.anyHost());
            });
        }).start(7070);

        MockLoginService    loginService        = new MockLoginService();
        UserService         userService         = new UserService();
        AppointmentService  appointmentService  = new AppointmentService();
        NotificationService notificationService = new NotificationService();
        MedicalRecordService medicalRecordService = new MedicalRecordService();
        VitalSignService vitalSignService = new VitalSignService();
        PatientRecordService patientRecordService = new PatientRecordService();
        

        // ── Health check ──────────────────────────────────────────────────────
        app.get("/", ctx -> ctx.json(Map.of(
                "status", "CPMS API is running",
                "port", 7070
        )));

        // ═════════════════════════════════════════════════════════════════════
        // AUTH
        // ═════════════════════════════════════════════════════════════════════

        // POST /api/login
        // Body: { "email": "...", "password": "..." }
        app.post("/api/login", ctx -> {
            var body  = ctx.bodyAsClass(LoginRequest.class);
            User user = loginService.login(body.email, body.password);

            if (user == null) {
                ctx.status(401).json(Map.of("error", "Invalid email or password"));
            } else {
                ctx.json(Map.of(
                        "message", "Login successful",
                        "user", Map.of(
                                "id",    user.getUserId(),
                                "name",  user.getName(),
                                "email", user.getEmail(),
                                "role",  user.getRole()
                        )
                ));
            }
        });

        // ═════════════════════════════════════════════════════════════════════
        // USERS
        // ═════════════════════════════════════════════════════════════════════

        // GET /api/users
        app.get("/api/users", ctx ->
                ctx.json(userService.getAllUsers()));

        // GET /api/users/{id}
        app.get("/api/users/{id}", ctx -> {
            String id   = ctx.pathParam("id");
            User   user = userService.getUserById(id);
            if (user == null) {
                ctx.status(404).json(Map.of("error", "User not found"));
            } else {
                ctx.json(user);
            }
        });

        // ═════════════════════════════════════════════════════════════════════
        // APPOINTMENTS
        // ═════════════════════════════════════════════════════════════════════

        // GET /api/appointments
        app.get("/api/appointments", ctx ->
                ctx.json(appointmentService.getAllAppointments()));

        // GET /api/appointments/pending
        app.get("/api/appointments/pending", ctx ->
                ctx.json(appointmentService.getPendingAppointments()));

        // GET /api/appointments/patient/{patientId}
        app.get("/api/appointments/patient/{patientId}", ctx -> {
            String patientId = ctx.pathParam("patientId");
            ctx.json(appointmentService.getAppointmentsByPatient(patientId));
        });

        // POST /api/appointments
        // Body: { "patientId": "U-101", "doctorId": "U-201", "date": "2026-07-01", "time": "10:00", "reason": "Checkup" }
        app.post("/api/appointments", ctx -> {
            var body = ctx.bodyAsClass(AppointmentRequest.class);
            String id = "A-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            Appointment appointment = new Appointment(
                    id, body.patientId, body.doctorId,
                    body.date, body.time, body.reason
            );
            boolean success = appointmentService.bookAppointment(appointment);
            if (success) {
                ctx.status(201).json(Map.of(
                        "message", "Appointment booked successfully",
                        "appointmentId", id
                ));
            } else {
                ctx.status(500).json(Map.of("error", "Failed to book appointment"));
            }
        });

        // PUT /api/appointments/{id}/status
        // Body: { "status": "Confirmed" }
        app.put("/api/appointments/{id}/status", ctx -> {
            String id    = ctx.pathParam("id");
            var    body  = ctx.bodyAsClass(StatusRequest.class);

            // Step 1 — fetch the appointment first so we know the patientId
            var appointment = appointmentService.getAppointmentById(id);
            if (appointment == null) {
                ctx.status(404).json(Map.of("error", "Appointment not found"));
                return;
            }

            // Step 2 — update the status
            boolean success = appointmentService.updateAppointmentStatus(id, body.status);
            if (!success) {
                ctx.status(500).json(Map.of("error", "Failed to update status"));
                return;
            }

            // Step 3 — push notification to the patient
            String newStatus = body.status;
            String patientId = appointment.getPatientId();
            String message   = switch (newStatus.toLowerCase()) {
                case "confirmed" -> "Your appointment on " + appointment.getDate() +
                                    " has been confirmed by your doctor.";
                case "rejected"  -> "Your appointment on " + appointment.getDate() +
                                    " has been rejected. Please book a new slot.";
                case "cancelled" -> "Your appointment on " + appointment.getDate() +
                                    " has been cancelled.";
                default          -> "Your appointment status has been updated to: " + newStatus;
            };

            notificationService.addNotification(patientId, newStatus, message);

            ctx.json(Map.of("message", "Appointment status updated to: " + newStatus));
        });

        // ═════════════════════════════════════════════════════════════════════
        // MEDICAL RECORDS
        // ═════════════════════════════════════════════════════════════════════

        // GET /api/medical-records
        // Admin: get all records in the system
        app.get("/api/medical-records", ctx ->
                ctx.json(medicalRecordService.getAllRecords()));

        // GET /api/medical-records/doctor/{doctorId}
        // Doctor: get all records for patients they have appointments with
        // GET /api/medical-records/doctor/{doctorId}
        // Doctor: get all records for patients they have appointments with
        app.get("/api/medical-records/doctor/{doctorId}", ctx -> {
            // Explicitly fetching the doctor_id (e.g., "DOC-A101")
            String doctorId = ctx.pathParam("doctorId"); 
            
            // MedicalRecordService naturally maps this to repo.getByDoctorId()
            var records = medicalRecordService.getRecordsByDoctor(doctorId);
            
            if (records.isEmpty()) {
                ctx.status(404).json(Map.of("error", "No medical records found for doctor ID: " + doctorId));
            } else {
                ctx.json(records);
            }
        });

        // GET /api/medical-records/{patientId}
        app.get("/api/medical-records/{patientId}", ctx -> {
            String patientId = ctx.pathParam("patientId");
            var record = medicalRecordService.getRecord(patientId);
            if (record == null) {
                ctx.status(404).json(Map.of("error", "No medical record found for patient: " + patientId));
            } else {
                ctx.json(record);
            }
        });

        // PUT /api/medical-records/{patientId}
        // Body: { "diagnosis": "...", "treatmentPlan": "..." }
        app.put("/api/medical-records/{patientId}", ctx -> {
            String patientId = ctx.pathParam("patientId");
            var body = ctx.bodyAsClass(MedicalRecordRequest.class);
            boolean success = medicalRecordService.updateRecord(
                    patientId, body.diagnosis, body.treatmentPlan
            );
            if (success) {
                ctx.json(Map.of("message", "Medical record updated successfully"));
            } else {
                ctx.status(500).json(Map.of("error", "Failed to update medical record"));
            }
        });

        // ═════════════════════════════════════════════════════════════════════
        // VITAL SIGN RECORDS
        // ═════════════════════════════════════════════════════════════════════

        // GET /api/vitals/doctor/{userId}
        // Doctor views all patient vitals under their care (resolves user_id → doctor_id internally)
        app.get("/api/vitals/doctor/{userId}", ctx -> {
            String userId = ctx.pathParam("userId");
            var records = vitalSignService.getByDoctorUserId(userId);
            ctx.json(records);
        });

        // GET /api/vitals/patient/{patientId}
        // View vitals for a specific patient
        app.get("/api/vitals/patient/{patientId}", ctx -> {
            String patientId = ctx.pathParam("patientId");
            var records = vitalSignService.getByPatientUserId(patientId);
            ctx.json(records);
        });


        // GET /api/patient-records/doctor/{userId}
        // Doctor views combined medical + vital records using their User ID (e.g., U-201)
        app.get("/api/patient-records/doctor/{userId}", ctx -> {
            String userId = ctx.pathParam("userId");
            var records = patientRecordService.getPatientRecordsByDoctor(userId);
            ctx.json(records);
        });

        // ═════════════════════════════════════════════════════════════════════
        // VITAL SIGNS
        // ═════════════════════════════════════════════════════════════════════

        // GET /api/vital-signs/doctor/{userId}
        // Doctor views all vital sign records for their patients
        app.get("/api/vital-signs/doctor/{userId}", ctx -> {
            String userId = ctx.pathParam("userId");
            var records = vitalSignService.getByDoctorUserId(userId);
            ctx.json(records);
        });

        // GET /api/vital-signs/patient/{userId}
        // Patient views their own vital sign history
        app.get("/api/vital-signs/patient/{userId}", ctx -> {
            String userId = ctx.pathParam("userId");
            var records = vitalSignService.getByPatientUserId(userId);
            ctx.json(records);
        });

        // ═════════════════════════════════════════════════════════════════════
        // NOTIFICATIONS
        // ═════════════════════════════════════════════════════════════════════

        // GET /api/notifications
        app.get("/api/notifications", ctx ->
                ctx.json(notificationService.getAllNotifications()));

        // GET /api/notifications/user/{userId}
        app.get("/api/notifications/user/{userId}", ctx -> {
            String userId = ctx.pathParam("userId");
            ctx.json(notificationService.getNotificationsByUser(userId));
        });

        // PUT /api/notifications/{id}/read
        app.put("/api/notifications/{id}/read", ctx -> {
            String id = ctx.pathParam("id");
            boolean success = notificationService.markAsRead(id);
            if (success) {
                ctx.json(Map.of("message", "Notification marked as read"));
            } else {
                ctx.status(500).json(Map.of("error", "Failed to mark notification as read"));
            }
        });

        System.out.println("CPMS API running at http://localhost:7070");
    }

    // ── Request body classes ──────────────────────────────────────────────────

    static class LoginRequest {
        public String email;
        public String password;
    }

    static class AppointmentRequest {
        public String patientId;
        public String doctorId;
        public String date;
        public String time;
        public String reason;
    }

    static class StatusRequest {
        public String status;
    }

    static class MedicalRecordRequest {
        public String diagnosis;
        public String treatmentPlan;
    }
}
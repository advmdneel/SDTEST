package model;

public class Appointment {
    private String appointmentId;
    private String patientId;
    private String doctorId;
    private String date;
    private String time;
    private String reason;
    private String status;

    public Appointment(String appointmentId, String patientId, String doctorId,
                       String date, String time, String reason) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = time;
        this.reason = reason;
        this.status = "Pending";
    }

    public String getAppointmentId() { return appointmentId; }
    public String getPatientId()     { return patientId; }
    public String getDoctorId()      { return doctorId; }
    public String getDate()          { return date; }
    public String getTime()          { return time; }
    public String getReason()        { return reason; }
    public String getStatus()        { return status; }

    public void setStatus(String status) { this.status = status; }
}
package model;

public class VitalSignRecord {
    private String vitalId;
    private String appointmentId;
    private String patientId;
    private String doctorId;
    private int heartRate;
    private String bloodPressure;
    private int oxygenLevel;
    private String recordedAt;
    private String patientName;

    public VitalSignRecord(String vitalId, String appointmentId, String patientId,
                           String doctorId, int heartRate, String bloodPressure,
                           int oxygenLevel, String recordedAt, String patientName) {
        this.vitalId = vitalId;
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.heartRate = heartRate;
        this.bloodPressure = bloodPressure;
        this.oxygenLevel = oxygenLevel;
        this.recordedAt = recordedAt;
        this.patientName = patientName;
    }

    public String getVitalId()       { return vitalId; }
    public String getAppointmentId() { return appointmentId; }
    public String getPatientId()     { return patientId; }
    public String getDoctorId()      { return doctorId; }
    public int getHeartRate()        { return heartRate; }
    public String getBloodPressure() { return bloodPressure; }
    public int getOxygenLevel()      { return oxygenLevel; }
    public String getRecordedAt()    { return recordedAt; }
    public String getPatientName()   { return patientName; }
}
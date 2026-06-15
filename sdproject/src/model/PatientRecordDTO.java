package model;

public class PatientRecordDTO {
    private String patientId;
    private String patientName;
    private String bloodGroup;
    private String dateOfBirth;

    // From medical_records
    private String recordId;
    private String diagnosis;
    private String treatmentPlan;

    // From vital_sign_records (latest)
    private String vitalId;
    private Integer heartRate;
    private String bloodPressure;
    private Integer oxygenLevel;
    private String recordedAt;

    public PatientRecordDTO(String patientId, String patientName, String bloodGroup,
                            String dateOfBirth, String recordId, String diagnosis,
                            String treatmentPlan, String vitalId, Integer heartRate,
                            String bloodPressure, Integer oxygenLevel, String recordedAt) {
        this.patientId     = patientId;
        this.patientName   = patientName;
        this.bloodGroup    = bloodGroup;
        this.dateOfBirth   = dateOfBirth;
        this.recordId      = recordId;
        this.diagnosis     = diagnosis;
        this.treatmentPlan = treatmentPlan;
        this.vitalId       = vitalId;
        this.heartRate     = heartRate;
        this.bloodPressure = bloodPressure;
        this.oxygenLevel   = oxygenLevel;
        this.recordedAt    = recordedAt;
    }

    public String getPatientId()     { return patientId; }
    public String getPatientName()   { return patientName; }
    public String getBloodGroup()    { return bloodGroup; }
    public String getDateOfBirth()   { return dateOfBirth; }
    public String getRecordId()      { return recordId; }
    public String getDiagnosis()     { return diagnosis; }
    public String getTreatmentPlan() { return treatmentPlan; }
    public String getVitalId()       { return vitalId; }
    public Integer getHeartRate()    { return heartRate; }
    public String getBloodPressure() { return bloodPressure; }
    public Integer getOxygenLevel()  { return oxygenLevel; }
    public String getRecordedAt()    { return recordedAt; }
}
package repository;

import com.google.cloud.bigquery.*;
import model.PatientRecordDTO;
import patterns.DatabaseConnector;

import java.util.ArrayList;
import java.util.List;

public class PatientRecordRepository {

    private final BigQuery bigQuery;
    private final String dataset = "cpms_assignment";
    private final String project = "sas-assignment";

    public PatientRecordRepository() {
        this.bigQuery = DatabaseConnector.getInstance().getBigQuery();
    }

    // Doctor views combined medical + vital records for all their patients
    public List<PatientRecordDTO> getPatientRecordsByDoctorUserId(String doctorUserId) {
        String query = String.format(
                "SELECT " +
                "  p.patient_id, " +
                "  u.full_name AS patient_name, " +
                "  p.blood_group, " +
                "  CAST(p.date_of_birth AS STRING) AS date_of_birth, " +
                "  mr.record_id, " +
                "  mr.diagnosis, " +
                "  mr.treatment_plan, " +
                "  v.vital_id, " +
                "  v.heart_rate, " +
                "  v.blood_pressure, " +
                "  v.oxygen_level, " +
                "  CAST(v.recorded_at AS STRING) AS recorded_at " +
                "FROM `%s.%s.doctors` d " +
                "JOIN `%s.%s.vital_sign_records` v ON d.doctor_id = v.doctor_id " +
                "JOIN `%s.%s.patients` p ON v.patient_id = p.patient_id " +
                "JOIN `%s.%s.users` u ON p.user_id = u.user_id " +
                "LEFT JOIN `%s.%s.medical_records` mr ON p.patient_id = mr.patient_id " +
                "WHERE d.user_id = @doctorUserId " +
                "ORDER BY v.recorded_at DESC",
                project, dataset,
                project, dataset,
                project, dataset,
                project, dataset,
                project, dataset
        );

        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("doctorUserId", QueryParameterValue.string(doctorUserId))
                .build();

        return runQuery(config);
    }

    private List<PatientRecordDTO> runQuery(QueryJobConfiguration config) {
        List<PatientRecordDTO> list = new ArrayList<>();
        try {
            TableResult result = bigQuery.query(config);
            for (FieldValueList row : result.iterateAll()) {
                list.add(mapRow(row));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("BigQuery query interrupted", e);
        }
        return list;
    }

    private PatientRecordDTO mapRow(FieldValueList row) {
        return new PatientRecordDTO(
                row.get("patient_id").getStringValue(),
                row.get("patient_name").getStringValue(),
                row.get("blood_group").isNull()    ? "N/A" : row.get("blood_group").getStringValue(),
                row.get("date_of_birth").isNull()  ? "N/A" : row.get("date_of_birth").getStringValue(),
                row.get("record_id").isNull()      ? null  : row.get("record_id").getStringValue(),
                row.get("diagnosis").isNull()      ? "No diagnosis recorded" : row.get("diagnosis").getStringValue(),
                row.get("treatment_plan").isNull() ? "No treatment plan recorded" : row.get("treatment_plan").getStringValue(),
                row.get("vital_id").isNull()       ? null  : row.get("vital_id").getStringValue(),
                row.get("heart_rate").isNull()     ? null  : (int) row.get("heart_rate").getLongValue(),
                row.get("blood_pressure").isNull() ? "N/A" : row.get("blood_pressure").getStringValue(),
                row.get("oxygen_level").isNull()   ? null  : (int) row.get("oxygen_level").getLongValue(),
                row.get("recorded_at").isNull()    ? "N/A" : row.get("recorded_at").getStringValue()
        );
    }
}
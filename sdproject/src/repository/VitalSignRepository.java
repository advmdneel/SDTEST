package repository;

import com.google.cloud.bigquery.*;
import model.VitalSignRecord;
import patterns.DatabaseConnector;

import java.util.ArrayList;
import java.util.List;

public class VitalSignRepository {

    private final BigQuery bigQuery;
    private final String dataset = "cpms_assignment";
    private final String project = "sas-assignment";

    public VitalSignRepository() {
        this.bigQuery = DatabaseConnector.getInstance().getBigQuery();
    }

    // Doctor views all vital signs for their patients
    // Joins doctors table to resolve user_id → doctor_id
    public List<VitalSignRecord> getByDoctorUserId(String userID) {
        String query = String.format(
                "SELECT v.vital_id, v.appointment_id, v.patient_id, v.doctor_id, " +
                "v.heart_rate, v.blood_pressure, v.oxygen_level, " +
                "CAST(v.recorded_at AS STRING) AS recorded_at, " +
                "u.full_name AS patient_name " +
                "FROM `%s.%s.vital_sign_records` v " +
                "JOIN `%s.%s.doctors` d ON v.doctor_id = d.doctor_id " +
                "JOIN `%s.%s.patients` p ON v.patient_id = p.patient_id " +
                "JOIN `%s.%s.users` u ON p.user_id = u.user_id " +
                "WHERE d.user_id = @userId " +
                "ORDER BY v.recorded_at DESC",
                project, dataset, project, dataset,
                project, dataset, project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("userId", QueryParameterValue.string(userID))
                .build();
        return runQuery(config);
    }

    // Patient views their own vital signs
    public List<VitalSignRecord> getByPatientUserId(String userId) {
        String query = String.format(
                "SELECT v.vital_id, v.appointment_id, v.patient_id, v.doctor_id, " +
                "v.heart_rate, v.blood_pressure, v.oxygen_level, " +
                "CAST(v.recorded_at AS STRING) AS recorded_at, " +
                "u.full_name AS patient_name " +
                "FROM `%s.%s.vital_sign_records` v " +
                "JOIN `%s.%s.patients` p ON v.patient_id = p.patient_id " +
                "JOIN `%s.%s.users` u ON p.user_id = u.user_id " +
                "WHERE p.user_id = @userId " +
                "ORDER BY v.recorded_at DESC",
                project, dataset, project, dataset, project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("userId", QueryParameterValue.string(userId))
                .build();
        return runQuery(config);
    }

    private List<VitalSignRecord> runQuery(QueryJobConfiguration config) {
        List<VitalSignRecord> list = new ArrayList<>();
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

    private VitalSignRecord mapRow(FieldValueList row) {
        return new VitalSignRecord(
                row.get("vital_id").getStringValue(),
                row.get("appointment_id").getStringValue(),
                row.get("patient_id").getStringValue(),
                row.get("doctor_id").getStringValue(),
                (int) row.get("heart_rate").getLongValue(),
                row.get("blood_pressure").isNull() ? "N/A" : row.get("blood_pressure").getStringValue(),
                row.get("oxygen_level").isNull() ? 0 : (int) row.get("oxygen_level").getLongValue(),
                row.get("recorded_at").getStringValue(),
                row.get("patient_name").getStringValue()
        );
    }
}
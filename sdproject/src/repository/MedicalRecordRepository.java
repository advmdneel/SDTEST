package repository;

import com.google.cloud.bigquery.*;
import model.MedicalRecord;
import patterns.DatabaseConnector;

import java.util.ArrayList;
import java.util.List;

public class MedicalRecordRepository {

    private final BigQuery bigQuery;
    private final String dataset = "cpms_assignment";
    private final String project = "sas-assignment";

    public MedicalRecordRepository() {
        this.bigQuery = DatabaseConnector.getInstance().getBigQuery();
    }

    public List<MedicalRecord> getAllRecords() {
        String query = String.format(
                "SELECT record_id, patient_id, diagnosis, treatment_plan, created_at, updated_at " +
                "FROM `%s.%s.medical_records`",
                project, dataset
        );
        return runQuery(QueryJobConfiguration.of(query));
    }

    public MedicalRecord getByPatientId(String userId) {
        String query = String.format(
                "SELECT mr.record_id, mr.patient_id, mr.diagnosis, mr.treatment_plan " +
                "FROM `%s.%s.medical_records` mr " +
                "JOIN `%s.%s.patients` p ON mr.patient_id = p.patient_id " +
                "WHERE p.user_id = @userId " +
                "ORDER BY mr.created_at DESC LIMIT 1",
                project, dataset, project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("userId", QueryParameterValue.string(userId))
                .build();
        List<MedicalRecord> results = runQuery(config);
        return results.isEmpty() ? null : results.get(0);
    }

    public List<MedicalRecord> getByDoctorId(String doctorId) {
        String query = String.format(
                "SELECT mr.record_id, mr.patient_id, mr.diagnosis, mr.treatment_plan, mr.created_at, mr.updated_at " +
                "FROM `%s.%s.medical_records` mr " +
                "JOIN `%s.%s.appointments` a ON mr.patient_id = a.patient_id " +
                "WHERE a.doctor_id = @doctorId " +
                "GROUP BY mr.record_id, mr.patient_id, mr.diagnosis, mr.treatment_plan, mr.created_at, mr.updated_at " +
                "ORDER BY mr.updated_at DESC",
                project, dataset, project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("doctorId", QueryParameterValue.string(doctorId))
                .build();
        return runQuery(config);
    }

    public boolean update(String patientId, String diagnosis, String treatmentPlan) {
        String query = String.format(
                "UPDATE `%s.%s.medical_records` " +
                "SET diagnosis = @diagnosis, treatment_plan = @treatmentPlan, updated_at = CURRENT_TIMESTAMP() " +
                "WHERE patient_id = @id",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("diagnosis",     QueryParameterValue.string(diagnosis))
                .addNamedParameter("treatmentPlan", QueryParameterValue.string(treatmentPlan))
                .addNamedParameter("id",            QueryParameterValue.string(patientId))
                .build();
        try {
            bigQuery.query(config);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private List<MedicalRecord> runQuery(QueryJobConfiguration config) {
        List<MedicalRecord> list = new ArrayList<>();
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

    private MedicalRecord mapRow(FieldValueList row) {
        return new MedicalRecord(
                row.get("record_id").getStringValue(),
                row.get("patient_id").getStringValue(),
                row.get("diagnosis").isNull() ? "" : row.get("diagnosis").getStringValue(),
                row.get("treatment_plan").isNull() ? "" : row.get("treatment_plan").getStringValue()
        );
    }
}
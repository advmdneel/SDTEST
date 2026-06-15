package repository;

import com.google.cloud.bigquery.*;
import model.Appointment;
import patterns.DatabaseConnector;

import java.util.ArrayList;
import java.util.List;

public class AppointmentRepository {

    private final BigQuery bigQuery;
    private final String dataset = "cpms_assignment";
    private final String project = "sas-assignment";

    public AppointmentRepository() {
        this.bigQuery = DatabaseConnector.getInstance().getBigQuery();
    }

    public List<Appointment> getAllAppointments() {
        String query = String.format(
                "SELECT appointment_id, patient_id, doctor_id, appointment_date, appointment_time, status, reason " +
                "FROM `%s.%s.appointments` ORDER BY appointment_date DESC",
                project, dataset
        );
        return runQuery(QueryJobConfiguration.of(query));
    }

    public List<Appointment> getByPatient(String patientId) {
        String query = String.format(
                "SELECT appointment_id, patient_id, doctor_id, appointment_date, appointment_time, status, reason " +
                "FROM `%s.%s.appointments` WHERE patient_id = @id ORDER BY appointment_date DESC",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("id", QueryParameterValue.string(patientId))
                .build();
        return runQuery(config);
    }

    public List<Appointment> getByStatus(String status) {
        String query = String.format(
                "SELECT appointment_id, patient_id, doctor_id, appointment_date, appointment_time, status, reason " +
                "FROM `%s.%s.appointments` WHERE LOWER(status) = LOWER(@status)",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("status", QueryParameterValue.string(status))
                .build();
        return runQuery(config);
    }

    public Appointment getById(String appointmentId) {
        String query = String.format(
                "SELECT appointment_id, patient_id, doctor_id, appointment_date, appointment_time, status, reason " +
                "FROM `%s.%s.appointments` WHERE appointment_id = @id LIMIT 1",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("id", QueryParameterValue.string(appointmentId))
                .build();
        List<Appointment> results = runQuery(config);
        return results.isEmpty() ? null : results.get(0);
    }

    public boolean updateStatus(String appointmentId, String status) {
        String query = String.format(
                "UPDATE `%s.%s.appointments` SET status = @status WHERE appointment_id = @id",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("status", QueryParameterValue.string(status))
                .addNamedParameter("id", QueryParameterValue.string(appointmentId))
                .build();
        try {
            bigQuery.query(config);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public boolean save(Appointment appointment) {
        String query = String.format(
                "INSERT INTO `%s.%s.appointments` " +
                "(appointment_id, patient_id, doctor_id, appointment_date, appointment_time, reason, status) " +
                "VALUES (@id, @patientId, @doctorId, @date, CAST(@time AS TIME), @reason, @status)",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("id",       QueryParameterValue.string(appointment.getAppointmentId()))
                .addNamedParameter("patientId",QueryParameterValue.string(appointment.getPatientId()))
                .addNamedParameter("doctorId", QueryParameterValue.string(appointment.getDoctorId()))
                .addNamedParameter("date", QueryParameterValue.date(appointment.getDate()))
                .addNamedParameter("time", QueryParameterValue.string(
                    appointment.getTime().length() == 5
                        ? appointment.getTime() + ":00"
                        : appointment.getTime()
                ))
                .addNamedParameter("reason",   QueryParameterValue.string(appointment.getReason()))
                .addNamedParameter("status",   QueryParameterValue.string(appointment.getStatus()))
                .build();
        try {
            bigQuery.query(config);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private List<Appointment> runQuery(QueryJobConfiguration config) {
        List<Appointment> list = new ArrayList<>();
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

    private Appointment mapRow(FieldValueList row) {
        String id        = row.get("appointment_id").getStringValue();
        String patientId = row.get("patient_id").getStringValue();
        String doctorId  = row.get("doctor_id").getStringValue();
        String date      = row.get("appointment_date").getStringValue();
        String time      = row.get("appointment_time").isNull() ? "" : row.get("appointment_time").getStringValue();
        String reason    = row.get("reason").isNull() ? "" : row.get("reason").getStringValue();
        String status    = row.get("status").isNull() ? "Pending" : row.get("status").getStringValue();

        Appointment a = new Appointment(id, patientId, doctorId, date, time, reason);
        a.setStatus(status);
        return a;
    }
}
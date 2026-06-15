package repository;

import com.google.cloud.bigquery.*;
import model.User;
import model.Patient;
import model.Doctor;
import model.Admin;
import patterns.DatabaseConnector;

import java.util.ArrayList;
import java.util.List;

public class UserRepository {

    private final BigQuery bigQuery;
    private final String dataset = "cpms_assignment";
    private final String project = "sas-assignment";

    public UserRepository() {
        this.bigQuery = DatabaseConnector.getInstance().getBigQuery();
    }

    public List<User> getAllUsers() {
        String query = String.format(
                "SELECT user_id, full_name, email, role FROM `%s.%s.users`",
                project, dataset
        );
        return runUserQuery(QueryJobConfiguration.of(query));
    }

    public User findByEmail(String email) {
        String query = String.format(
                "SELECT user_id, full_name, email, role FROM `%s.%s.users` WHERE email = @email",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("email", QueryParameterValue.string(email))
                .build();
        List<User> results = runUserQuery(config);
        return results.isEmpty() ? null : results.get(0);
    }

    public User findById(String userId) {
        String query = String.format(
                "SELECT user_id, full_name, email, role FROM `%s.%s.users` WHERE user_id = @id",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("id", QueryParameterValue.string(userId))
                .build();
        List<User> results = runUserQuery(config);
        return results.isEmpty() ? null : results.get(0);
    }

    public boolean validatePassword(String email, String password) {
        String query = String.format(
                "SELECT password_hash FROM `%s.%s.users` WHERE email = @email",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("email", QueryParameterValue.string(email))
                .build();
        try {
            TableResult result = bigQuery.query(config);
            for (FieldValueList row : result.iterateAll()) {
                String storedPassword = row.get("password_hash").getStringValue();
                return storedPassword.equals(password);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("BigQuery query interrupted", e);
        }
        return false;
    }

    private List<User> runUserQuery(QueryJobConfiguration config) {
        List<User> users = new ArrayList<>();
        try {
            TableResult result = bigQuery.query(config);
            for (FieldValueList row : result.iterateAll()) {
                users.add(mapRowToUser(row));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("BigQuery query interrupted", e);
        }
        return users;
    }

    private User mapRowToUser(FieldValueList row) {
        String userId   = row.get("user_id").getStringValue();
        String fullName = row.get("full_name").getStringValue();
        String email    = row.get("email").getStringValue();
        String role     = row.get("role").getStringValue().toUpperCase();

        return switch (role) {
            case "PATIENT" -> new Patient(userId, fullName, email);
            case "DOCTOR"  -> new Doctor(userId, fullName, email, "General Medicine");
            case "ADMIN"   -> new Admin(userId, fullName, email);
            default        -> throw new RuntimeException("Unknown role: " + role);
        };
    }
}
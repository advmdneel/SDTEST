package patterns;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.bigquery.BigQuery;
import com.google.cloud.bigquery.BigQueryOptions;

import java.io.FileInputStream;
import java.io.IOException;

public class DatabaseConnector {

    private static DatabaseConnector instance;
    private BigQuery bigQuery;

    // ─── Configure these two values ───────────────────────────────────────────
    private static final String PROJECT_ID  = "sas-assignment";
    private static final String KEY_FILE = "keys/sas-assignment-65192f294faf.json";
    // ──────────────────────────────────────────────────────────────────────────

    private DatabaseConnector() {
        try {
            GoogleCredentials credentials = GoogleCredentials
                    .fromStream(new FileInputStream(KEY_FILE))
                    .createScoped("https://www.googleapis.com/auth/bigquery");

            bigQuery = BigQueryOptions.newBuilder()
                    .setProjectId(PROJECT_ID)
                    .setCredentials(credentials)
                    .build()
                    .getService();

            System.out.println("BigQuery connection established successfully.");

        } catch (IOException e) {
            System.err.println("Failed to connect to BigQuery: " + e.getMessage());
            throw new RuntimeException("BigQuery connection failed.", e);
        }
    }

    public static DatabaseConnector getInstance() {
        if (instance == null) {
            instance = new DatabaseConnector();
        }
        return instance;
    }

    public BigQuery getBigQuery() {
        return bigQuery;
    }

    public String getProjectId() {
        return PROJECT_ID;
    }
}
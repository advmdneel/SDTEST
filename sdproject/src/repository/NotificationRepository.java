package repository;

import com.google.cloud.bigquery.*;
import model.Notification;
import patterns.DatabaseConnector;

import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    private final BigQuery bigQuery;
    private final String dataset = "cpms_assignment";
    private final String project = "sas-assignment";

    public NotificationRepository() {
        this.bigQuery = DatabaseConnector.getInstance().getBigQuery();
    }

    public List<Notification> getAllNotifications() {
        String query = String.format(
                "SELECT notification_id, user_id, notification_type, message, status, sent_at " +
                "FROM `%s.%s.notifications` ORDER BY sent_at DESC",
                project, dataset
        );
        return runQuery(QueryJobConfiguration.of(query));
    }

    public List<Notification> getByUser(String userId) {
        String query = String.format(
                "SELECT notification_id, user_id, notification_type, message, status, sent_at " +
                "FROM `%s.%s.notifications` WHERE user_id = @userId ORDER BY sent_at DESC",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("userId", QueryParameterValue.string(userId))
                .build();
        return runQuery(config);
    }

    public boolean save(Notification notification) {
        String query = String.format(
                "INSERT INTO `%s.%s.notifications` " +
                "(notification_id, user_id, notification_type, message, status, sent_at) " +
                "VALUES (@id, @userId, @type, @message, @status, CURRENT_TIMESTAMP())",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("id",      QueryParameterValue.string(notification.getNotificationId()))
                .addNamedParameter("userId",  QueryParameterValue.string(notification.getUserId()))
                .addNamedParameter("type",    QueryParameterValue.string(notification.getNotificationType()))
                .addNamedParameter("message", QueryParameterValue.string(notification.getMessage()))
                .addNamedParameter("status",  QueryParameterValue.string(notification.getStatus()))
                .build();
        try {
            bigQuery.query(config);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public boolean markAsRead(String notificationId) {
        String query = String.format(
                "UPDATE `%s.%s.notifications` SET status = 'Read' WHERE notification_id = @id",
                project, dataset
        );
        QueryJobConfiguration config = QueryJobConfiguration.newBuilder(query)
                .addNamedParameter("id", QueryParameterValue.string(notificationId))
                .build();
        try {
            bigQuery.query(config);
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private List<Notification> runQuery(QueryJobConfiguration config) {
        List<Notification> list = new ArrayList<>();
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

    private Notification mapRow(FieldValueList row) {
        String id     = row.get("notification_id").getStringValue();
        String userId = row.get("user_id").getStringValue();
        String type   = row.get("notification_type").isNull() ? "" : row.get("notification_type").getStringValue();
        String msg    = row.get("message").isNull() ? "" : row.get("message").getStringValue();
        String status = row.get("status").isNull() ? "Unread" : row.get("status").getStringValue();

        Notification n = new Notification(id, userId, type, msg);
        if (status.equalsIgnoreCase("Read")) n.markAsRead();
        return n;
    }
}
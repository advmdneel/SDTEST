package model;

public class Notification {
    private String notificationId;
    private String userId;
    private String notificationType;
    private String message;
    private String status;

    public Notification(String notificationId, String userId, String notificationType, String message) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.notificationType = notificationType;
        this.message = message;
        this.status = "Unread";
    }

    public String getNotificationId()   { return notificationId; }
    public String getUserId()           { return userId; }
    public String getNotificationType() { return notificationType; }
    public String getMessage()          { return message; }
    public String getStatus()           { return status; }

    public void markAsRead() { this.status = "Read"; }
}
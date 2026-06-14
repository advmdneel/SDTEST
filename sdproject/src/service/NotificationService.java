package service;

import model.Notification;
import repository.NotificationRepository;

import java.util.List;
import java.util.UUID;

public class NotificationService {

    private final NotificationRepository repo;

    public NotificationService() {
        this.repo = new NotificationRepository();
    }

    public boolean addNotification(String userId, String type, String message) {
        String id = "N-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Notification notification = new Notification(id, userId, type, message);
        return repo.save(notification);
    }

    public List<Notification> getNotificationsByUser(String userId) {
        return repo.getByUser(userId);
    }

    public List<Notification> getAllNotifications() {
        return repo.getAllNotifications();
    }

    public boolean markAsRead(String notificationId) {
        return repo.markAsRead(notificationId);
    }
}
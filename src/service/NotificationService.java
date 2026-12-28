package service;

import model.Notification;
import repository.NotificationRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class NotificationService {

    private final NotificationRepository notificationRepository;

    // Constructor
    public NotificationService() {
        this.notificationRepository = new NotificationRepository();
    }


    // ==========================================
    // SEND NOTIFICATION
    // ==========================================

    public void sendNotification(
            int accountNumber,
            String title,
            String message,
            String notificationType)
            throws SQLException {

        // Validate account number
        if (accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account number!"
            );
        }

        // Validate title
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Notification title cannot be empty!"
            );
        }

        // Validate message
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Notification message cannot be empty!"
            );
        }

        // Validate notification type
        if (notificationType == null ||
                notificationType.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Notification type cannot be empty!"
            );
        }

        // Create notification object
        Notification notification = new Notification(
                accountNumber,
                title.trim(),
                message.trim(),
                notificationType.trim()
        );

        // Save notification
        notificationRepository.save(notification);
    }


    // ==========================================
    // SEND NOTIFICATION USING EXISTING CONNECTION
    // ==========================================

    public void sendNotification(
            Connection conn,
            int accountNumber,
            String title,
            String message,
            String notificationType)
            throws SQLException {

        // Validate account number
        if (accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account number!"
            );
        }

        // Validate title
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Notification title cannot be empty!"
            );
        }

        // Validate message
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Notification message cannot be empty!"
            );
        }

        // Validate notification type
        if (notificationType == null ||
                notificationType.trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Notification type cannot be empty!"
            );
        }

        // Create notification object
        Notification notification = new Notification(
                accountNumber,
                title.trim(),
                message.trim(),
                notificationType.trim()
        );

        // Save using existing database connection
        notificationRepository.save(conn, notification);
    }


    // ==========================================
    // GET ACCOUNT NOTIFICATIONS
    // ==========================================

    public List<Notification> getAccountNotifications(
            int accountNumber) throws SQLException {

        if (accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account number!"
            );
        }

        return notificationRepository.findByAccountNumber(
                accountNumber
        );
    }


    // ==========================================
    // COUNT UNREAD NOTIFICATIONS
    // ==========================================

    public int getUnreadNotificationCount(
            int accountNumber) throws SQLException {

        if (accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account number!"
            );
        }

        return notificationRepository.countUnreadNotifications(
                accountNumber
        );
    }


    // ==========================================
    // MARK NOTIFICATION AS READ
    // ==========================================

    public void markAsRead(
            int notificationId,
            int accountNumber) throws SQLException {

        if (notificationId <= 0 || accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid notification or account number!"
            );
        }

        notificationRepository.markAsRead(
                notificationId,
                accountNumber
        );
    }


    // ==========================================
    // MARK ALL NOTIFICATIONS AS READ
    // ==========================================

    public void markAllAsRead(
            int accountNumber) throws SQLException {

        if (accountNumber <= 0) {
            throw new IllegalArgumentException(
                    "Invalid account number!"
            );
        }

        notificationRepository.markAllAsRead(
                accountNumber
        );
    }
}

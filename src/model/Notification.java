
package model;

import java.sql.Timestamp;

public class Notification {

    private int notificationId;
    private int accountNumber;
    private String title;
    private String message;
    private String notificationType;
    private boolean isRead;
    private Timestamp createdAt;

    // Create a notification
    public Notification(
            int accountNumber,
            String title,
            String message,
            String notificationType) {

        if (accountNumber <= 0) {
            throw new IllegalArgumentException("Invalid account number!");
        }

        this.accountNumber = accountNumber;
        this.title = title;
        this.message = message;
        this.notificationType = notificationType;
        this.isRead = false;
    }

    // Get notification ID
    public int getNotificationId() {
        return notificationId;
    }

    // Set notification ID
    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    // Get account number
    public int getAccountNumber() {
        return accountNumber;
    }

    // Get title
    public String getTitle() {
        return title;
    }

    // Get message
    public String getMessage() {
        return message;
    }

    // Get notification type
    public String getNotificationType() {
        return notificationType;
    }

    // Check if notification has been read
    public boolean isRead() {
        return isRead;
    }

    // Mark notification as read or unread
    public void setRead(boolean read) {
        isRead = read;
    }

    // Get creation date
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    // Set creation date
    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}

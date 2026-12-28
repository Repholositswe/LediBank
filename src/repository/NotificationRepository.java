package repository;

import database.DatabaseConnection;
import model.Notification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    // ==========================================
    // SAVE NOTIFICATION
    // ==========================================

    public void save(Notification notification)
            throws SQLException {

        String sql =
                "INSERT INTO notifications " +
                        "(account_number, title, message, notification_type) " +
                        "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS)) {

            pst.setInt(1, notification.getAccountNumber());
            pst.setString(2, notification.getTitle());
            pst.setString(3, notification.getMessage());
            pst.setString(4, notification.getNotificationType());

            pst.executeUpdate();

            try (ResultSet rs = pst.getGeneratedKeys()) {

                if (rs.next()) {

                    notification.setNotificationId(rs.getInt(1));

                } else {

                    throw new SQLException(
                            "Notification ID was not generated!"
                    );
                }
            }
        }
    }


    // ==========================================
    // SAVE NOTIFICATION USING EXISTING CONNECTION
    // ==========================================

    public void save(Connection conn, Notification notification)
            throws SQLException {

        String sql =
                "INSERT INTO notifications " +
                        "(account_number, title, message, notification_type) " +
                        "VALUES (?, ?, ?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, notification.getAccountNumber());
            pst.setString(2, notification.getTitle());
            pst.setString(3, notification.getMessage());
            pst.setString(4, notification.getNotificationType());

            pst.executeUpdate();
        }
    }


    // ==========================================
    // FIND ALL ACCOUNT NOTIFICATIONS
    // ==========================================

    public List<Notification> findByAccountNumber(int accountNumber)
            throws SQLException {

        String sql =
                "SELECT * FROM notifications " +
                        "WHERE account_number = ? " +
                        "ORDER BY created_at DESC";

        List<Notification> notifications = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, accountNumber);

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Notification notification = new Notification(
                            rs.getInt("account_number"),
                            rs.getString("title"),
                            rs.getString("message"),
                            rs.getString("notification_type")
                    );

                    notification.setNotificationId(
                            rs.getInt("notification_id")
                    );

                    notification.setRead(
                            rs.getBoolean("is_read")
                    );

                    notification.setCreatedAt(
                            rs.getTimestamp("created_at")
                    );

                    notifications.add(notification);
                }
            }
        }

        return notifications;
    }


    // ==========================================
    // COUNT UNREAD NOTIFICATIONS
    // ==========================================

    public int countUnreadNotifications(int accountNumber)
            throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM notifications " +
                        "WHERE account_number = ? AND is_read = FALSE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, accountNumber);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }


    // ==========================================
    // MARK NOTIFICATION AS READ
    // ==========================================

    public void markAsRead(
            int notificationId,
            int accountNumber) throws SQLException {

        String sql =
                "UPDATE notifications " +
                        "SET is_read = TRUE " +
                        "WHERE notification_id = ? " +
                        "AND account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, notificationId);
            pst.setInt(2, accountNumber);

            int rows = pst.executeUpdate();

            if (rows != 1) {

                throw new SQLException(
                        "Notification not found!"
                );
            }
        }
    }


    // ==========================================
    // MARK ALL NOTIFICATIONS AS READ
    // ==========================================

    public void markAllAsRead(int accountNumber)
            throws SQLException {

        String sql =
                "UPDATE notifications " +
                        "SET is_read = TRUE " +
                        "WHERE account_number = ? AND is_read = FALSE";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, accountNumber);

            pst.executeUpdate();
        }
    }

}

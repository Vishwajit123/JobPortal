
package com.jobportal.dao;

import com.jobportal.model.Notification;
import com.jobportal.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public boolean createNotification(int userId, String message)
            throws SQLException {

        String sql =
                "INSERT INTO NOTIFICATIONS " +
                        "(NOTIFICATION_ID, USER_ID, MESSAGE, IS_READ, CREATED_AT) " +
                        "VALUES (SEQ_NOTIFICATIONS.NEXTVAL, ?, ?, 'N', CURRENT_TIMESTAMP)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, message);

            return ps.executeUpdate() == 1;
        }
    }

    public List<Notification> getNotificationsByUserId(int userId)
            throws SQLException {

        List<Notification> notifications = new ArrayList<>();

        String sql =
                "SELECT NOTIFICATION_ID, USER_ID, MESSAGE, IS_READ, CREATED_AT " +
                        "FROM NOTIFICATIONS " +
                        "WHERE USER_ID = ? " +
                        "ORDER BY CREATED_AT DESC, NOTIFICATION_ID DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notification notification = new Notification();

                    notification.setNotificationId(
                            rs.getInt("NOTIFICATION_ID"));
                    notification.setUserId(rs.getInt("USER_ID"));
                    notification.setMessage(rs.getString("MESSAGE"));
                    notification.setIsRead(rs.getString("IS_READ"));
                    notification.setCreatedAt(
                            rs.getTimestamp("CREATED_AT"));

                    notifications.add(notification);
                }
            }
        }

        return notifications;
    }

    public int getUnreadCount(int userId) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM NOTIFICATIONS " +
                        "WHERE USER_ID = ? AND IS_READ = 'N'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    public boolean markAsRead(int notificationId, int userId)
            throws SQLException {

        String sql =
                "UPDATE NOTIFICATIONS " +
                        "SET IS_READ = 'Y' " +
                        "WHERE NOTIFICATION_ID = ? " +
                        "AND USER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, notificationId);
            ps.setInt(2, userId);

            return ps.executeUpdate() == 1;
        }
    }
}

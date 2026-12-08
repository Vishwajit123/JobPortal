
package com.jobportal.controller;

import com.jobportal.dao.NotificationDAO;
import com.jobportal.model.Notification;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/notifications")
public class NotificationsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        if (!"JOB_SEEKER".equals(session.getAttribute("role"))) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only job seekers can view these notifications.");
            return;
        }

        int userId =
                ((Number) session.getAttribute("userId")).intValue();

        try {
            NotificationDAO notificationDAO = new NotificationDAO();

            List<Notification> notifications =
                    notificationDAO.getNotificationsByUserId(userId);

            int unreadCount = notificationDAO.getUnreadCount(userId);

            request.setAttribute("notifications", notifications);
            request.setAttribute("unreadCount", unreadCount);

            request.getRequestDispatcher("/notifications.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to retrieve notifications.", e);
        }
    }
}

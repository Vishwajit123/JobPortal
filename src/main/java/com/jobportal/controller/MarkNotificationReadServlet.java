
package com.jobportal.controller;

import com.jobportal.dao.NotificationDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/mark-notification-read")
public class MarkNotificationReadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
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
                    "Only job seekers can update notifications.");
            return;
        }

        try {
            int userId =
                    ((Number) session.getAttribute("userId")).intValue();

            int notificationId =
                    Integer.parseInt(
                            request.getParameter("notificationId"));

            if (notificationId <= 0) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid notification ID.");
                return;
            }

            NotificationDAO notificationDAO = new NotificationDAO();

            notificationDAO.markAsRead(notificationId, userId);

            response.sendRedirect(
                    request.getContextPath() + "/notifications");

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid notification ID.");
        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to mark notification as read.", e);
        }
    }
}

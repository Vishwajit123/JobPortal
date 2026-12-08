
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

@WebServlet("/jobseeker/dashboard")
public class JobSeekerDashboardServlet extends HttpServlet {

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
                    "Only job seekers can access this dashboard.");
            return;
        }

        int userId =
                ((Number) session.getAttribute("userId")).intValue();

        try {
            NotificationDAO notificationDAO = new NotificationDAO();

            int unreadCount = notificationDAO.getUnreadCount(userId);

            request.setAttribute("unreadCount", unreadCount);

            request.getRequestDispatcher("/jobseeker-dashboard.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to load dashboard notifications.", e);
        }
    }
}

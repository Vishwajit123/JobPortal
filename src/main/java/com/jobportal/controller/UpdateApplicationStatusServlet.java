
package com.jobportal.controller;

import com.jobportal.dao.ApplicationDAO;
import com.jobportal.dao.NotificationDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/update-application-status")
public class UpdateApplicationStatusServlet extends HttpServlet {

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

        if (!"RECRUITER".equals(session.getAttribute("role"))) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only recruiters can update application status.");
            return;
        }

        try {
            int recruiterId =
                    ((Number) session.getAttribute("userId")).intValue();

            int applicationId =
                    Integer.parseInt(request.getParameter("applicationId"));

            String status = request.getParameter("status");

            if (applicationId <= 0
                    || (!"SHORTLISTED".equals(status)
                    && !"REJECTED".equals(status)
                    && !"HIRED".equals(status))) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid application ID or status.");
                return;
            }

            ApplicationDAO applicationDAO = new ApplicationDAO();

            // Find the applicant only if this recruiter manages the application.
            Integer applicantId =
                    applicationDAO.getApplicantIdForRecruiter(
                            applicationId, recruiterId);

            if (applicantId == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Application not found or not managed by you.");
                return;
            }

            boolean updated =
                    applicationDAO.updateApplicationStatus(
                            applicationId, recruiterId, status);

            if (!updated) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Unable to update application status.");
                return;
            }

            String message;

            switch (status) {
                case "SHORTLISTED":
                    message = "Congratulations! Your job application has been shortlisted.";
                    break;

                case "REJECTED":
                    message = "Your job application status has been updated to Rejected.";
                    break;

                case "HIRED":
                    message = "Congratulations! Your job application status has been updated to Hired.";
                    break;

                default:
                    throw new IllegalStateException("Unexpected status.");
            }

            try {
                NotificationDAO notificationDAO = new NotificationDAO();

                notificationDAO.createNotification(applicantId, message);

            } catch (SQLException notificationError) {
                // The application status was updated, but notification creation failed.
                getServletContext().log(
                        "Application status updated, but notification creation failed.",
                        notificationError);

                response.sendRedirect(
                        request.getContextPath()
                                + "/recruiter/applicants?success=updated&notificationError=true");
                return;
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/recruiter/applicants?success=updated");

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid application ID.");
        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to update application status.", e);
        }
    }
}

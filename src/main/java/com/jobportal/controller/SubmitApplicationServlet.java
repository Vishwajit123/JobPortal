
package com.jobportal.controller;

import com.jobportal.dao.ApplicationDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/submit-application")
public class SubmitApplicationServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // User must be logged in.
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        // Only Job Seekers can apply.
        String role = (String) session.getAttribute("role");

        if (!"JOB_SEEKER".equals(role)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only Job Seekers can apply for jobs.");
            return;
        }

        try {
            int applicantId =
                    ((Number) session.getAttribute("userId")).intValue();

            int jobId = Integer.parseInt(request.getParameter("jobId"));

            String coverLetter = request.getParameter("coverLetter");

            if (coverLetter == null || coverLetter.trim().isEmpty()) {
                showResult(request, response,
                        "Please enter a cover letter.");
                return;
            }

            if (coverLetter.length() > 5000) {
                showResult(request, response,
                        "Cover letter cannot exceed 5000 characters.");
                return;
            }

            ApplicationDAO dao = new ApplicationDAO();

            String result = dao.applyForJob(
                    jobId, applicantId, coverLetter.trim());

            switch (result) {
                case "SUCCESS":
                    showResult(request, response,
                            "Your application was submitted successfully!");
                    break;

                case "DUPLICATE":
                    showResult(request, response,
                            "You have already applied for this job.");
                    break;

                default:
                    showResult(request, response,
                            "This job is no longer available.");
            }

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid job ID.");
        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to submit your application.", e);
        }
    }

    private void showResult(HttpServletRequest request,
                            HttpServletResponse response,
                            String message)
            throws ServletException, IOException {

        request.setAttribute("message", message);

        request.getRequestDispatcher("/application-result.jsp")
                .forward(request, response);
    }
}


package com.jobportal.controller;

import com.jobportal.dao.ApplicationDAO;
import com.jobportal.model.Application;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/my-applications")
public class MyApplicationsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Get the existing session without creating a new one.
        HttpSession session = request.getSession(false);

        // Redirect to login if the user is not logged in.
        if (session == null ||
                session.getAttribute("userId") == null) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        // Only Job Seekers can view their own applications.
        String role = (String) session.getAttribute("role");

        if (!"JOB_SEEKER".equals(role)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only Job Seekers can view their applications.");
            return;
        }

        try {
            // Get the logged-in user's ID from the session.
            int applicantId =
                    ((Number) session.getAttribute("userId"))
                            .intValue();

            System.out.println("Logged-in applicant ID: " + applicantId);
            // Retrieve applications from Oracle Database.
            ApplicationDAO applicationDAO = new ApplicationDAO();


            List<Application> applications =
                    applicationDAO.getApplicationsByApplicantId(
                            applicantId);

            System.out.println("Logged-in applicant ID: " + applicantId);
            System.out.println("Applications found: " + applications.size());

            // Send the list to the JSP page.
            request.setAttribute("applications", applications);

            // Forward to the JSP page.
            request.getRequestDispatcher("/my-applications.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to load your applications.", e);
        }
    }
}

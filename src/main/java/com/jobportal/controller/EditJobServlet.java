
package com.jobportal.controller;

import com.jobportal.dao.JobDAO;
import com.jobportal.model.Job;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/edit-job")
public class EditJobServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        if (!"RECRUITER".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Only recruiters can edit jobs.");
            return;
        }

        try {
            int recruiterId =
                    ((Number) session.getAttribute("userId")).intValue();

            int jobId = Integer.parseInt(request.getParameter("id"));

            JobDAO jobDAO = new JobDAO();

            // This method must verify ownership and allow OPEN or CLOSED jobs.
            Job job = jobDAO.getJobByIdForRecruiter(jobId, recruiterId);

            if (job == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "Job not found or you do not own this job.");
                return;
            }

            request.setAttribute("job", job);

            request.getRequestDispatcher("/edit-job.jsp")
                    .forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid job ID.");
        } catch (SQLException e) {
            throw new ServletException("Unable to load job details.", e);
        }
    }
}


package com.jobportal.controller;

import com.jobportal.dao.JobDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/update-job-status")
public class UpdateJobStatusServlet extends HttpServlet {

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
                    "Only recruiters can update job status.");
            return;
        }

        try {
            int recruiterId =
                    ((Number) session.getAttribute("userId")).intValue();

            int jobId = Integer.parseInt(request.getParameter("jobId"));
            String status = request.getParameter("status");

            if (!"OPEN".equals(status) && !"CLOSED".equals(status)) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid job status.");
                return;
            }

            JobDAO jobDAO = new JobDAO();

            boolean updated = jobDAO.updateJobStatus(
                    jobId, recruiterId, status);

            if (!updated) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Job not found or you do not own this job.");
                return;
            }

            response.sendRedirect(
                    request.getContextPath() + "/my-jobs?updated=status");

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid job ID.");
        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to update job status.", e);
        }
    }
}

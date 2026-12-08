
package com.jobportal.controller;

import com.jobportal.dao.JobDAO;
import com.jobportal.model.Job;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/apply")
public class ApplyJobServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String id = request.getParameter("jobId");

        try {
            int jobId = Integer.parseInt(id);

            JobDAO jobDAO = new JobDAO();
            Job job = jobDAO.getOpenJobById(jobId);

            if (job == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Job not found or no longer open."
                );
                return;
            }

            request.setAttribute("job", job);

            request.getRequestDispatcher("/apply.jsp")
                    .forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid job ID."
            );
        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to load job details.", e
            );
        }
    }
}

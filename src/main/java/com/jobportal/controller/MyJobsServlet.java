
package com.jobportal.controller;

import com.jobportal.dao.JobDAO;
import com.jobportal.model.MyJob;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/my-jobs")
public class MyJobsServlet extends HttpServlet {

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

        if (!"RECRUITER".equals(session.getAttribute("role"))) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only recruiters can manage jobs.");
            return;
        }

        int recruiterId =
                ((Number) session.getAttribute("userId")).intValue();

        try {
            JobDAO jobDAO = new JobDAO();

            List<MyJob> jobs = jobDAO.getJobsByRecruiter(recruiterId);

            request.setAttribute("jobs", jobs);

            request.getRequestDispatcher("/my-jobs.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to retrieve your jobs.", e);
        }
    }
}

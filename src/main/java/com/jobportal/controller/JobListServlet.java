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
import java.util.List;

@WebServlet("/jobs")
public class JobListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        JobDAO jobDAO = new JobDAO();

        try {
            List<Job> jobs = jobDAO.getAllOpenJobs();

            request.setAttribute("jobs", jobs);

            request.getRequestDispatcher("/jobs.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Unable to load jobs.", e);
        }
    }
}
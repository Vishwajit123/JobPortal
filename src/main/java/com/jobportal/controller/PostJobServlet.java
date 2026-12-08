
package com.jobportal.controller;

import com.jobportal.dao.JobDAO;
import com.jobportal.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet("/post-job")
public class PostJobServlet extends HttpServlet {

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
                    "Only recruiters can post jobs.");
            return;
        }

        try {
            int recruiterId =
                    ((Number) session.getAttribute("userId")).intValue();

            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String location = request.getParameter("location");
            String jobType = request.getParameter("jobType");

            if (title == null || title.isBlank()
                    || description == null || description.isBlank()
                    || location == null || location.isBlank()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Please complete all required fields.");
                return;
            }

            int categoryId =
                    Integer.parseInt(request.getParameter("categoryId"));

            BigDecimal salaryMin =
                    new BigDecimal(request.getParameter("salaryMin"));

            BigDecimal salaryMax =
                    new BigDecimal(request.getParameter("salaryMax"));

            if (salaryMin.signum() < 0
                    || salaryMax.compareTo(salaryMin) < 0) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Please enter valid salary values.");
                return;
            }

            // Find the company belonging to the logged-in recruiter.
            int companyId = -1;

            String companySql =
                    "SELECT COMPANY_ID FROM COMPANIES WHERE RECRUITER_ID = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(companySql)) {

                ps.setInt(1, recruiterId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        companyId = rs.getInt("COMPANY_ID");
                    }
                }
            }

            if (companyId == -1) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "No company is registered for this recruiter.");
                return;
            }

            JobDAO jobDAO = new JobDAO();

            boolean created = jobDAO.createJob(
                    companyId,
                    categoryId,
                    title,
                    description,
                    location,
                    jobType,
                    salaryMin,
                    salaryMax);

            if (created) {
                response.sendRedirect(
                        request.getContextPath()
                                + "/jobs?jobPosted=success");
            } else {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "The job could not be created.");
            }

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Category and salary values must be valid numbers.");
        } catch (SQLException e) {
            throw new ServletException("Unable to post the job.", e);
        }
    }
}


package com.jobportal.controller;

import com.jobportal.dao.JobDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/update-job")
public class UpdateJobServlet extends HttpServlet {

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
                    "Only recruiters can update jobs.");
            return;
        }

        try {
            int recruiterId =
                    ((Number) session.getAttribute("userId")).intValue();

            int jobId = Integer.parseInt(request.getParameter("jobId"));
            int categoryId =
                    Integer.parseInt(request.getParameter("categoryId"));

            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String location = request.getParameter("location");
            String jobType = request.getParameter("jobType");

            String minValue = request.getParameter("salaryMin");
            String maxValue = request.getParameter("salaryMax");

            BigDecimal salaryMin = parseSalary(minValue);
            BigDecimal salaryMax = parseSalary(maxValue);

            if (jobId <= 0 || categoryId <= 0
                    || title == null || title.trim().isEmpty()
                    || description == null || description.trim().isEmpty()
                    || location == null || location.trim().isEmpty()
                    || jobType == null || jobType.trim().isEmpty()) {

                response.sendRedirect(
                        request.getContextPath() + "/edit-job?id="
                                + jobId + "&error=update");
                return;
            }

            if ((salaryMin != null && salaryMin.signum() < 0)
                    || (salaryMax != null && salaryMax.signum() < 0)
                    || (salaryMin != null && salaryMax != null
                    && salaryMin.compareTo(salaryMax) > 0)) {

                response.sendRedirect(
                        request.getContextPath() + "/edit-job?id="
                                + jobId + "&error=update");
                return;
            }

            if (!"FULL_TIME".equals(jobType)
                    && !"PART_TIME".equals(jobType)
                    && !"INTERNSHIP".equals(jobType)
                    && !"CONTRACT".equals(jobType)) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid job type.");
                return;
            }

            JobDAO jobDAO = new JobDAO();

            boolean updated = jobDAO.updateJob(
                    jobId,
                    recruiterId,
                    categoryId,
                    title,
                    description,
                    location,
                    jobType,
                    salaryMin,
                    salaryMax
            );

            if (!updated) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Job not found, category invalid, or you do not own this job.");
                return;
            }

            response.sendRedirect(
                    request.getContextPath() + "/my-jobs?updated=success");

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid job ID, category ID, or salary.");
        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to update job details.", e);
        }
    }

    private BigDecimal parseSalary(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return new BigDecimal(value.trim());
    }
}


package com.jobportal.controller;

import com.jobportal.dao.ApplicationDAO;
import com.jobportal.dao.JobDAO;
import com.jobportal.dao.UserDAO;
import com.jobportal.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;

@WebServlet("/download-resume")
public class DownloadResumeServlet extends HttpServlet {

    private static final Path UPLOAD_DIR =
            Paths.get("D:\\JobPortalUploads\\resumes")
                    .toAbsolutePath().normalize();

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

        int currentUserId =
                ((Number) session.getAttribute("userId")).intValue();

        String role = (String) session.getAttribute("role");

        String applicantIdParam = request.getParameter("applicantId");

        int applicantId;

        if ("JOB_SEEKER".equals(role)) {
            // Job seekers can download only their own resume.
            applicantId = currentUserId;

            if (applicantIdParam != null) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "You can download only your own resume.");
                return;
            }

        } else if ("RECRUITER".equals(role)) {

            if (applicantIdParam == null) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Applicant ID is required.");
                return;
            }

            try {
                applicantId = Integer.parseInt(applicantIdParam);
            } catch (NumberFormatException e) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid applicant ID.");
                return;
            }

            // Verify that this applicant applied to a job
            // owned by the current recruiter.
            ApplicationDAO applicationDAO = new ApplicationDAO();
            JobDAO jobDAO = new JobDAO();

            try {
                boolean authorized =
                        applicationDAO.hasApplicantAppliedToRecruiterJob(
                                applicantId, currentUserId);

                if (!authorized) {
                    response.sendError(
                            HttpServletResponse.SC_FORBIDDEN,
                            "You are not authorized to access this resume.");
                    return;
                }

            } catch (SQLException e) {
                throw new ServletException(
                        "Unable to verify resume access.", e);
            }

        } else {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You are not authorized to download resumes.");
            return;
        }

        try {
            UserDAO userDAO = new UserDAO();
            User resume = userDAO.getResumeDetails(applicantId);

            if (resume == null ||
                    resume.getResumeFilePath() == null ||
                    resume.getResumeFilePath().isBlank()) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Resume not found.");
                return;
            }

            // Database stores only the generated filename, not an arbitrary path.
            String storedName = resume.getResumeFilePath();

            if (!storedName.matches(
                    "[0-9a-fA-F-]{36}\\.pdf")) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Invalid stored resume reference.");
                return;
            }

            Path file = UPLOAD_DIR.resolve(storedName).normalize();

            if (!file.getParent().equals(UPLOAD_DIR) ||
                    !Files.isRegularFile(file)) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Resume file not found.");
                return;
            }

            String originalName = resume.getResumeFileName();

            if (originalName == null || originalName.isBlank()) {
                originalName = "resume.pdf";
            }

            // Prevent header injection through the original filename.
            originalName = originalName.replaceAll(
                    "[\\r\\n\"\\\\/]", "_");

            response.setContentType("application/pdf");
            response.setHeader(
                    "X-Content-Type-Options", "nosniff");
            response.setHeader(
                    "Content-Disposition",
                    "attachment; filename=\"resume.pdf\"; " +
                            "filename*=UTF-8''" +
                            java.net.URLEncoder.encode(
                                            originalName,
                                            java.nio.charset.StandardCharsets.UTF_8)
                                    .replace("+", "%20"));
            response.setContentLengthLong(Files.size(file));

            try (InputStream input = Files.newInputStream(file);
                 var output = response.getOutputStream()) {
                input.transferTo(output);
            }

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to retrieve resume details.", e);
        }
    }
}

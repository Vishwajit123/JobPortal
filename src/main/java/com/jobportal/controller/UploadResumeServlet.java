
package com.jobportal.controller;

import com.jobportal.dao.UserDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/upload-resume")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class UploadResumeServlet extends HttpServlet {

    private static final Path UPLOAD_DIR =
            Paths.get("D:\\JobPortalUploads\\resumes")
                    .toAbsolutePath().normalize();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String contextPath = request.getContextPath();

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(contextPath + "/login.jsp");
            return;
        }

        if (!"JOB_SEEKER".equals(session.getAttribute("role"))) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only job seekers can upload resumes.");
            return;
        }

        int userId =
                ((Number) session.getAttribute("userId")).intValue();

        Part filePart;

        try {
            filePart = request.getPart("resume");
        } catch (IllegalStateException e) {
            response.sendError(
                    HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "Resume must not exceed 5 MB.");
            return;
        }

        if (filePart == null || filePart.getSize() == 0) {
            response.sendRedirect(
                    contextPath + "/my-profile?resumeError=empty");
            return;
        }

        if (filePart.getSize() > 5L * 1024 * 1024) {
            response.sendError(
                    HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
                    "Resume must not exceed 5 MB.");
            return;
        }

        String submittedName = filePart.getSubmittedFileName();

        if (submittedName == null ||
                !submittedName.toLowerCase()
                        .endsWith(".pdf")) {
            response.sendRedirect(
                    contextPath + "/my-profile?resumeError=type");
            return;
        }

        Path savedFile = null;

        try (InputStream input = filePart.getInputStream()) {

            byte[] signature = input.readNBytes(5);

            if (signature.length != 5 ||
                    signature[0] != '%' ||
                    signature[1] != 'P' ||
                    signature[2] != 'D' ||
                    signature[3] != 'F' ||
                    signature[4] != '-') {

                response.sendRedirect(
                        contextPath + "/my-profile?resumeError=invalid");
                return;
            }

            Files.createDirectories(UPLOAD_DIR);

            String storedName = UUID.randomUUID() + ".pdf";
            savedFile = UPLOAD_DIR.resolve(storedName).normalize();

            if (!savedFile.getParent().equals(UPLOAD_DIR)) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid file location.");
                return;
            }

            try (InputStream fileInput = filePart.getInputStream()) {
                Files.copy(fileInput, savedFile,
                        StandardCopyOption.REPLACE_EXISTING);
            }

            // Store the generated filename, not the user's supplied path.
            UserDAO userDAO = new UserDAO();

            boolean saved = userDAO.saveResumeDetails(
                    userId,
                    Paths.get(submittedName).getFileName().toString(),
                    storedName
            );

            if (!saved) {
                Files.deleteIfExists(savedFile);

                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Unable to save resume details.");
                return;
            }

            response.sendRedirect(
                    contextPath + "/my-profile?resume=success");

        } catch (SQLException e) {
            if (savedFile != null) {
                Files.deleteIfExists(savedFile);
            }

            throw new ServletException(
                    "Unable to save resume information.", e);
        }
    }
}

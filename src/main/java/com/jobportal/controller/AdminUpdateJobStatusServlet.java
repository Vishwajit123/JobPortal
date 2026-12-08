
package com.jobportal.controller;

import com.jobportal.dao.AdminDAO;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/update-job-status")
public class AdminUpdateJobStatusServlet extends HttpServlet {

    private AdminDAO adminDAO;

    @Override
    public void init() {
        adminDAO = new AdminDAO();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        if (!"ADMIN".equals(session.getAttribute("role"))) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Admin access is required."
            );
            return;
        }

        String jobIdValue = request.getParameter("jobId");
        String status = request.getParameter("status");

        int jobId;

        try {
            jobId = Integer.parseInt(jobIdValue);
        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid job ID."
            );
            return;
        }

        if (!"OPEN".equals(status) && !"CLOSED".equals(status)) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid job status."
            );
            return;
        }

        try {
            boolean updated =
                    adminDAO.updateJobStatusByAdmin(jobId, status);

            if (updated) {
                response.sendRedirect(
                        request.getContextPath()
                                + "/admin/jobs?success=statusupdated"
                );
            } else {
                response.sendRedirect(
                        request.getContextPath()
                                + "/admin/jobs?error=updatefailed"
                );
            }

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to update job status.", e
            );
        }
    }
}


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

@WebServlet("/admin/statistics")
public class AdminStatisticsServlet extends HttpServlet {

    private AdminDAO adminDAO;

    @Override
    public void init() {
        adminDAO = new AdminDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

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

        try {
            request.setAttribute(
                    "totalUsers", adminDAO.getTotalUsers());

            request.setAttribute(
                    "totalJobs", adminDAO.getTotalJobs());

            request.setAttribute(
                    "totalCompanies", adminDAO.getTotalCompanies());

            request.setAttribute(
                    "totalApplications", adminDAO.getTotalApplications());

            request.setAttribute(
                    "openJobs", adminDAO.getOpenJobsCount());

            request.setAttribute(
                    "closedJobs", adminDAO.getClosedJobsCount());

            request.getRequestDispatcher("/admin-statistics.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to load admin statistics.", e);
        }
    }
}

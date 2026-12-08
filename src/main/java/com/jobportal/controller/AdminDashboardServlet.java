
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("AdminDashboardServlet is executing!");
        HttpSession session = request.getSession(false);

        // Check whether the user is logged in as an admin.
        if (session == null ||
                !"ADMIN".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/login.jsp?error=unauthorized");
            return;
        }

        String startDate = request.getParameter("startDate");
        String endDate = request.getParameter("endDate");

        try {
            if (startDate != null && !startDate.isBlank()) {
                LocalDate.parse(startDate);
            }

            if (endDate != null && !endDate.isBlank()) {
                LocalDate.parse(endDate);
            }

            if (startDate != null && !startDate.isBlank()
                    && endDate != null && !endDate.isBlank()
                    && LocalDate.parse(startDate).isAfter(
                    LocalDate.parse(endDate))) {

                throw new DateTimeParseException(
                        "Start date must not be after end date.",
                        startDate, 0);
            }

        } catch (DateTimeParseException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid date range. Select valid dates with the start date "
                            + "on or before the end date.");
            return;
        }

        request.setAttribute("startDate", startDate);
        request.setAttribute("endDate", endDate);

        try {
            // Dashboard statistics
            request.setAttribute(
                    "totalUsers", adminDAO.getTotalUsers());

            request.setAttribute(
                    "totalJobs", adminDAO.getTotalJobs());

            request.setAttribute(
                    "totalCompanies", adminDAO.getTotalCompanies());

            request.setAttribute(
                    "totalApplications",
                    adminDAO.getTotalApplications());

            System.out.println("========== ADMIN DASHBOARD DEBUG ==========");
            System.out.println("Total Users: "
                    + request.getAttribute("totalUsers"));
            System.out.println("Total Jobs: "
                    + request.getAttribute("totalJobs"));
            System.out.println("Total Companies: "
                    + request.getAttribute("totalCompanies"));
            System.out.println("Total Applications: "
                    + request.getAttribute("totalApplications"));
            System.out.println("===========================================");

            request.setAttribute(
                    "openJobs", adminDAO.getOpenJobsCount());

            request.setAttribute(
                    "closedJobs", adminDAO.getClosedJobsCount());

            // Chart data
            request.setAttribute(
                    "usersByRole", adminDAO.getUsersByRole());

            request.setAttribute(
                    "applicationsByStatus",
                    adminDAO.getApplicationsByStatus());

            // Recent Activity data
            request.setAttribute(
                    "recentUsers", adminDAO.getRecentUsers());

            request.setAttribute(
                    "recentJobs", adminDAO.getRecentJobs());

            request.setAttribute(
                    "recentApplications",
                    adminDAO.getRecentApplications());


//            request.setAttribute(
//    "totalUsers",
//    adminDAO.getTotalUsers(startDate, endDate)
//);
////
//           request.setAttribute(
//    "totalJobs",
//    adminDAO.getTotalJobs(startDate, endDate)
//);
//            request.setAttribute(
//                    "totalApplications",
//                    adminDAO.getTotalApplications(startDate, endDate)
//            );

//            request.setAttribute("openJobs",
//                    adminDAO.getOpenJobsCount(startDate, endDate));
//
//            request.setAttribute("closedJobs",
//                    adminDAO.getClosedJobsCount(startDate, endDate));

//            request.setAttribute("usersByRole",
//                    adminDAO.getUsersByRole(startDate, endDate));
////////
//            request.setAttribute("applicationsByStatus",
//                    adminDAO.getApplicationsByStatus(startDate, endDate));
//
//            request.setAttribute("recentUsers",
//                    adminDAO.getRecentUsers(startDate, endDate));
////
//            request.setAttribute("recentJobs",
//                    adminDAO.getRecentJobs(startDate, endDate));
//
//            request.setAttribute("recentApplications",
//                    adminDAO.getRecentApplications(startDate, endDate));

            request.setAttribute("dashboardLoaded", true);

        } catch (SQLException e) {
            getServletContext().log(
                    "Unable to load admin dashboard data.", e);

            request.setAttribute(
                    "dashboardError",
                    "Unable to load dashboard data: " + e.getMessage());
        }

        request.getRequestDispatcher("/admin-dashboard.jsp")
                .forward(request, response);
    }
}

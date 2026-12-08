
package com.jobportal.controller;

import com.jobportal.dao.AdminDAO;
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

@WebServlet("/admin/jobs")
public class AdminJobsServlet extends HttpServlet {

    private static final int PAGE_SIZE = 5;

    private final AdminDAO adminDAO = new AdminDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        // Check administrator session
        HttpSession session = request.getSession(false);

        if (session == null
                || !"ADMIN".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        // Read search and status filters
        String search = request.getParameter("search");
        String status = request.getParameter("status");

        if (search == null) {
            search = "";
        }

        if (status == null) {
            status = "";
        }

        // Read requested page number
        int currentPage = 1;

        try {
            String pageParameter = request.getParameter("page");

            if (pageParameter != null) {
                currentPage = Integer.parseInt(pageParameter);
            }
        } catch (NumberFormatException e) {
            currentPage = 1;
        }

        if (currentPage < 1) {
            currentPage = 1;
        }

        try {
            // Count jobs matching the selected filters
            int totalMatchingJobs =
                    adminDAO.getFilteredJobsCount(search, status);

            // Calculate total pages
            int totalPages = Math.max(
                    1,
                    (int) Math.ceil(
                            (double) totalMatchingJobs / PAGE_SIZE));

            // Prevent requesting a page beyond the last page
            if (currentPage > totalPages) {
                currentPage = totalPages;
            }

            // Fetch only the jobs for the current page
            List<MyJob> jobs = adminDAO.getFilteredJobsPage(
                    search,
                    status,
                    currentPage,
                    PAGE_SIZE);

            // Pass data to the JSP
            request.setAttribute("jobs", jobs);
            request.setAttribute("searchValue", search);
            request.setAttribute("selectedStatus", status);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute(
                    "totalMatchingJobs", totalMatchingJobs);

            request.getRequestDispatcher("/admin-jobs.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to load admin job management page.", e);
        }
    }
}


package com.jobportal.controller;

import com.jobportal.dao.AdminDAO;
import com.jobportal.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    private final AdminDAO adminDAO = new AdminDAO();

    private static final int PAGE_SIZE = 5;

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

        if (!"ADMIN".equals(session.getAttribute("role"))) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Access denied. Admin only.");
            return;
        }

        String search = request.getParameter("search");
        String role = request.getParameter("role");
        String status = request.getParameter("status");

        int page = 1;

        try {
            String pageParam = request.getParameter("page");

            if (pageParam != null && !pageParam.trim().isEmpty()) {
                page = Integer.parseInt(pageParam);
            }

            if (page < 1) {
                page = 1;
            }
        } catch (NumberFormatException e) {
            page = 1;
        }

        try {
            int totalUsers = adminDAO.getFilteredUsersCount(
                    search, role, status);

            int totalPages = Math.max(
                    1, (int) Math.ceil((double) totalUsers / PAGE_SIZE));

            if (page > totalPages) {
                page = totalPages;
            }

            List<User> users = adminDAO.getFilteredUsersPage(
                    search, role, status, page, PAGE_SIZE);

            request.setAttribute("users", users);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalMatchingUsers", totalUsers);

            request.setAttribute(
                    "searchValue", search == null ? "" : search);
            request.setAttribute(
                    "selectedRole", role == null ? "" : role);
            request.setAttribute(
                    "selectedStatus", status == null ? "" : status);

            request.getRequestDispatcher("/admin-users.jsp")
                    .forward(request, response);

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid search or filter parameter.");
        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to load paginated users.", e);
        }
    }
}

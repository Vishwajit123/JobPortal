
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

@WebServlet("/admin/update-user-status")
public class UpdateUserStatusServlet extends HttpServlet {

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

        try {
            int userId = Integer.parseInt(
                    request.getParameter("userId")
            );

            String status = request.getParameter("status");

            if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid account status."
                );
                return;
            }

            boolean updated =
                    adminDAO.updateAccountStatus(userId, status);

            if (!updated) {
                response.sendRedirect(
                        request.getContextPath()
                                + "/admin/users?error=updatefailed"
                );
                return;
            }

            response.sendRedirect(
                    request.getContextPath()
                            + "/admin/users?success=statusupdated"
            );

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid user ID."
            );
        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to update account status.", e
            );
        }
    }
}


package com.jobportal.controller;

import com.jobportal.dao.UserDAO;
import com.jobportal.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String role = request.getParameter("role");

        if (fullName == null || fullName.isBlank()
                || email == null || email.isBlank()
                || password == null || password.length() < 8
                || !("JOB_SEEKER".equals(role)
                || "RECRUITER".equals(role))) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Please provide valid registration details."
            );
            return;
        }

        User user = new User(fullName.trim(), email.trim(),
                password, role);

        try {
            if (userDAO.registerUser(user)) {
                response.sendRedirect(
                        request.getContextPath() + "/login.jsp?registered=1"
                );
            } else {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Registration failed."
                );
            }
        } catch (SQLException e) {
            log("Registration SQL error", e);

            response.setContentType("text/plain;charset=UTF-8");
            response.setStatus(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );

            response.getWriter().println("Registration failed.");
            response.getWriter().println("Oracle error code: " + e.getErrorCode());
            response.getWriter().println("Oracle message: " + e.getMessage());
        }
    }
}

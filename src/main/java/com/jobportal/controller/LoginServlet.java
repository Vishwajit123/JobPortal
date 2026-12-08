
package com.jobportal.controller;

import com.jobportal.dao.UserDAO;
import com.jobportal.model.User;
import com.jobportal.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final int SESSION_TIMEOUT = 30 * 60;

    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.sendRedirect(
                request.getContextPath() + "/login.jsp"
        );
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || password == null
                || email.trim().isEmpty()
                || password.isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/login.jsp?error=empty"
            );
            return;
        }

        email = email.trim();

        try {
            User user = userDAO.findByEmail(email);


            if (user != null
                    && "INACTIVE".equals(user.getAccountStatus())) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/login.jsp?error=inactive"
                );
                return;
            }


            if (user == null
                    || user.getPassword() == null
                    || !PasswordUtil.verifyPassword(
                    password, user.getPassword())) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/login.jsp?error=invalid"
                );
                return;
            }

            String role = user.getRole();

            if (role == null
                    || (!"ADMIN".equals(role)
                    && !"RECRUITER".equals(role)
                    && !"JOB_SEEKER".equals(role))) {

                response.sendRedirect(
                        request.getContextPath()
                                + "/login.jsp?error=invalidrole"
                );
                return;
            }

            HttpSession oldSession = request.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = request.getSession(true);

            session.setMaxInactiveInterval(SESSION_TIMEOUT);

            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getFullName());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("role", role);

            switch (role) {
                case "ADMIN":
                    response.sendRedirect(
                            request.getContextPath()
                                    + "/admin/dashboard"
                    );
                    break;

                case "RECRUITER":
                    response.sendRedirect(
                            request.getContextPath()
                                    + "/recruiter-dashboard.jsp"
                    );
                    break;

                case "JOB_SEEKER":
                    response.sendRedirect(
                            request.getContextPath()
                                    + "/jobseeker/dashboard"
                    );
                    break;

                default:
                    session.invalidate();
                    response.sendRedirect(
                            request.getContextPath()
                                    + "/login.jsp?error=invalidrole"
                    );
            }

        } catch (SQLException e) {
            log("Database error during login.", e);

            response.sendRedirect(
                    request.getContextPath()
                            + "/login.jsp?error=server"
            );
        }
    }
}

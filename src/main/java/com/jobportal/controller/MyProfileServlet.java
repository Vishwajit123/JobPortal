
package com.jobportal.controller;

import com.jobportal.dao.UserDAO;
import com.jobportal.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/my-profile")
public class MyProfileServlet extends HttpServlet {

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

        if (!"JOB_SEEKER".equals(session.getAttribute("role"))) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only job seekers can view this profile.");
            return;
        }

        int userId =
                ((Number) session.getAttribute("userId")).intValue();

        try {
            UserDAO userDAO = new UserDAO();

            User profile = userDAO.getProfileById(userId);

            if (profile == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Profile not found.");
                return;
            }

            // Load professional details, if a record exists.
            User professionalProfile =
                    userDAO.getProfessionalProfile(userId);

            if (professionalProfile != null) {
                profile.setSkills(professionalProfile.getSkills());
                profile.setEducation(professionalProfile.getEducation());
                profile.setExperienceYears(
                        professionalProfile.getExperienceYears());
                profile.setExperienceDetails(
                        professionalProfile.getExperienceDetails());
                profile.setResumeFileName(
                        professionalProfile.getResumeFileName());
                profile.setResumeFilePath(
                        professionalProfile.getResumeFilePath());
            }

            request.setAttribute("profile", profile);

            request.getRequestDispatcher("/my-profile.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to load your profile.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp");
            return;
        }

        if (!"JOB_SEEKER".equals(session.getAttribute("role"))) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only job seekers can update this profile.");
            return;
        }

        int userId =
                ((Number) session.getAttribute("userId")).intValue();

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");

        String skills = request.getParameter("skills");
        String education = request.getParameter("education");
        String experienceDetails =
                request.getParameter("experienceDetails");
        String experienceText =
                request.getParameter("experienceYears");

        if (fullName == null || fullName.isBlank()
                || email == null || email.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Name and email are required.");
            return;
        }

        email = email.trim();

        if (!email.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Please enter a valid email address.");
            return;
        }

        double experienceYears;

        try {
            experienceYears = (experienceText == null
                    || experienceText.isBlank())
                    ? 0.0
                    : Double.parseDouble(experienceText.trim());

            if (!Double.isFinite(experienceYears)
                    || experienceYears < 0
                    || experienceYears > 999.9) {
                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Experience must be a valid number between 0 and 999.9.");
            return;
        }

        try {
            UserDAO userDAO = new UserDAO();

            // Update the existing basic profile.
            boolean updated = userDAO.updateProfile(
                    userId, fullName, email, phone);

            if (!updated) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Profile could not be updated.");
                return;
            }

            // Save professional details in the separate table.
            User professionalProfile = new User();
            professionalProfile.setUserId(userId);
            professionalProfile.setSkills(
                    skills == null ? null : skills.trim());
            professionalProfile.setEducation(
                    education == null ? null : education.trim());
            professionalProfile.setExperienceYears(experienceYears);
            professionalProfile.setExperienceDetails(
                    experienceDetails == null
                            ? null : experienceDetails.trim());

            userDAO.saveProfessionalProfile(professionalProfile);

            session.setAttribute("userName", fullName.trim());
            session.setAttribute("userEmail", email.toLowerCase());

            response.sendRedirect(
                    request.getContextPath()
                            + "/my-profile?updated=success");

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to update your profile.", e);
        }
    }
}

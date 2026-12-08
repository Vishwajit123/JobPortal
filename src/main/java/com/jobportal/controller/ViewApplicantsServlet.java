
package com.jobportal.controller;

import com.jobportal.dao.ApplicationDAO;
import com.jobportal.model.Applicant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/view-applicants")
public class ViewApplicantsServlet extends HttpServlet {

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

        if (!"RECRUITER".equals(session.getAttribute("role"))) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Only recruiters can view applicants.");
            return;
        }

        int recruiterId =
                ((Number) session.getAttribute("userId")).intValue();

        try {
            ApplicationDAO applicationDAO = new ApplicationDAO();

            List<Applicant> applicants =
                    applicationDAO.getApplicantsByRecruiter(recruiterId);

            request.setAttribute("applicants", applicants);

            request.getRequestDispatcher("/view-applicants.jsp")
                    .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to retrieve applicants.", e);
        }
    }
}

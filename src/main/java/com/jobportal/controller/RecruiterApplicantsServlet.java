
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

@WebServlet("/recruiter/applicants")
public class RecruiterApplicantsServlet extends HttpServlet {

    private ApplicationDAO applicationDAO;

    @Override
    public void init() throws ServletException {
        applicationDAO = new ApplicationDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !"RECRUITER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        Object userId = session.getAttribute("userId");

        if (!(userId instanceof Number)) {
            response.sendRedirect(
                    request.getContextPath() + "/login.jsp"
            );
            return;
        }

        int recruiterId = ((Number) userId).intValue();

        try {
            List<Applicant> applicants =
                    applicationDAO.getApplicantsByRecruiter(recruiterId);

            request.setAttribute("applicants", applicants);

            request.getRequestDispatcher(
                    "/recruiter-applicants.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            getServletContext().log(
                    "Unable to load recruiter applicants.", e
            );

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load applicants. Please try again."
            );
        }
    }
}

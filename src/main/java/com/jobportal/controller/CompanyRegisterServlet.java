
package com.jobportal.controller;

import com.jobportal.dao.CompanyDAO;
import com.jobportal.model.Company;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/company/register")
public class CompanyRegisterServlet extends HttpServlet {

    private CompanyDAO companyDAO;

    @Override
    public void init() {
        companyDAO = new CompanyDAO();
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

        if (!"RECRUITER".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        request.getRequestDispatcher("/company-register.jsp")
                .forward(request, response);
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

        if (!"RECRUITER".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        int recruiterId;

        try {
            recruiterId = Integer.parseInt(
                    String.valueOf(session.getAttribute("userId"))
            );
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String companyName = request.getParameter("companyName");
        String website = request.getParameter("website");
        String location = request.getParameter("location");
        String description = request.getParameter("description");

        if (companyName == null || companyName.trim().isEmpty()
                || location == null || location.trim().isEmpty()) {

            response.sendRedirect(
                    request.getContextPath()
                            + "/company/register?status=error"
            );
            return;
        }

        companyName = companyName.trim();
        location = location.trim();

        Company company = new Company();
        company.setRecruiterId(recruiterId);
        company.setCompanyName(companyName);
        company.setWebsite(blankToNull(website));
        company.setLocation(location);
        company.setDescription(blankToNull(description));

        try {
            boolean registered = companyDAO.registerCompany(company);

            if (registered) {
                response.sendRedirect(
                        request.getContextPath()
                                + "/company/register?status=success"
                );
            } else {
                response.sendRedirect(
                        request.getContextPath()
                                + "/company/register?status=error"
                );
            }

        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to register company.", e
            );
        }
    }

    private String blankToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return value.trim();
    }
}

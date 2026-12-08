
        package com.jobportal.dao;

import com.jobportal.model.Company;
import com.jobportal.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CompanyDAO {

    public boolean companyExists(int recruiterId, String companyName)
            throws SQLException {

        String sql =
                "SELECT COMPANY_ID FROM COMPANIES " +
                        "WHERE RECRUITER_ID = ? " +
                        "AND LOWER(TRIM(COMPANY_NAME)) = LOWER(TRIM(?))";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, recruiterId);
            ps.setString(2, companyName.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean registerCompany(Company company)
            throws SQLException {

        // Prevent duplicate registration
        if (companyExists(
                company.getRecruiterId(),
                company.getCompanyName())) {
            return false;
        }

        String sql =
                "INSERT INTO COMPANIES " +
                        "(COMPANY_ID, RECRUITER_ID, COMPANY_NAME, " +
                        "DESCRIPTION, WEBSITE, LOCATION) " +
                        "VALUES (SEQ_COMPANIES.NEXTVAL, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, company.getRecruiterId());
            ps.setString(2, company.getCompanyName().trim());
            ps.setString(3, company.getDescription());
            ps.setString(4, company.getWebsite());
            ps.setString(5, company.getLocation());

            return ps.executeUpdate() == 1;
        }
    }
}

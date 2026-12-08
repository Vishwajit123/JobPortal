
package com.jobportal.dao;

import com.jobportal.model.Application;
import com.jobportal.util.DBConnection;
import com.jobportal.model.Applicant;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;


public class ApplicationDAO {

    // Submit an application for an open job
    public String applyForJob(int jobId, int applicantId,
                              String coverLetter) throws SQLException {

        String checkSql =
                "SELECT STATUS FROM JOBS WHERE JOB_ID = ?";

        String duplicateSql =
                "SELECT COUNT(*) FROM APPLICATIONS " +
                        "WHERE JOB_ID = ? AND APPLICANT_ID = ?";

        String insertSql =
                "INSERT INTO APPLICATIONS " +
                        "(APPLICATION_ID, JOB_ID, APPLICANT_ID, " +
                        "COVER_LETTER, STATUS, APPLIED_AT) " +
                        "SELECT SEQ_APPLICATIONS.NEXTVAL, JOB_ID, ?, ?, " +
                        "'APPLIED', SYSDATE " +
                        "FROM JOBS WHERE JOB_ID = ? AND STATUS = 'OPEN'";

        try (Connection con = DBConnection.getConnection()) {

            // Check whether the job is open
            try (PreparedStatement ps = con.prepareStatement(checkSql)) {
                ps.setInt(1, jobId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()
                            || !"OPEN".equals(rs.getString("STATUS"))) {
                        return "JOB_CLOSED";
                    }
                }
            }

            // Check whether the user already applied
            try (PreparedStatement ps = con.prepareStatement(duplicateSql)) {
                ps.setInt(1, jobId);
                ps.setInt(2, applicantId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "DUPLICATE";
                    }
                }
            }

            // Insert the new application
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, applicantId);
                ps.setString(2, coverLetter);
                ps.setInt(3, jobId);

                int rowsInserted = ps.executeUpdate();

                if (rowsInserted == 1) {
                    return "SUCCESS";
                }

                return "JOB_CLOSED";
            }
        }
    }

    // Retrieve all applications for one Job Seeker
    public List<Application> getApplicationsByApplicantId(int applicantId)
            throws SQLException {

        List<Application> applications = new ArrayList<>();

        String sql =
                "SELECT a.APPLICATION_ID, a.JOB_ID, j.TITLE AS JOB_TITLE, " +
                        "c.COMPANY_NAME, j.LOCATION, a.STATUS, a.APPLIED_AT " +
                        "FROM APPLICATIONS a " +
                        "INNER JOIN JOBS j ON a.JOB_ID = j.JOB_ID " +
                        "INNER JOIN COMPANIES c ON j.COMPANY_ID = c.COMPANY_ID " +
                        "WHERE a.APPLICANT_ID = ? " +
                        "ORDER BY a.APPLIED_AT DESC, a.APPLICATION_ID DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, applicantId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Application application = new Application();

                    application.setApplicationId(
                            rs.getInt("APPLICATION_ID"));

                    application.setJobId(
                            rs.getInt("JOB_ID"));

                    application.setJobTitle(
                            rs.getString("JOB_TITLE"));

                    application.setCompanyName(
                            rs.getString("COMPANY_NAME"));

                    application.setLocation(
                            rs.getString("LOCATION"));

                    application.setStatus(
                            rs.getString("STATUS"));

                    application.setAppliedAt(
                            rs.getDate("APPLIED_AT"));

                    applications.add(application);
                }
            }
        }

        return applications;
    }


    public List<Applicant> getApplicantsByRecruiter(int recruiterId)
            throws SQLException {

        List<Applicant> applicants = new ArrayList<>();

        String sql =
                "SELECT a.APPLICATION_ID, a.JOB_ID, a.APPLICANT_ID, " +
                        "j.TITLE AS JOB_TITLE, " +
                        "u.FULL_NAME AS APPLICANT_NAME, " +
                        "u.EMAIL AS APPLICANT_EMAIL, " +
                        "a.COVER_LETTER, a.STATUS, a.APPLIED_AT, " +
                        "CASE WHEN p.RESUME_FILE_PATH IS NOT NULL " +
                        "THEN 1 ELSE 0 END AS RESUME_AVAILABLE " +
                        "FROM APPLICATIONS a " +
                        "JOIN JOBS j ON a.JOB_ID = j.JOB_ID " +
                        "JOIN COMPANIES c ON j.COMPANY_ID = c.COMPANY_ID " +
                        "JOIN USERS u ON a.APPLICANT_ID = u.USER_ID " +
                        "LEFT JOIN JOB_SEEKER_PROFILES p " +
                        "ON p.USER_ID = a.APPLICANT_ID " +
                        "WHERE c.RECRUITER_ID = ? " +
                        "ORDER BY a.APPLIED_AT DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, recruiterId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Applicant applicant = new Applicant();

                    applicant.setApplicationId(
                            rs.getInt("APPLICATION_ID"));

                    applicant.setJobId(
                            rs.getInt("JOB_ID"));

                    applicant.setApplicantId(
                            rs.getInt("APPLICANT_ID"));

                    applicant.setJobTitle(
                            rs.getString("JOB_TITLE"));

                    applicant.setApplicantName(
                            rs.getString("APPLICANT_NAME"));

                    applicant.setEmail(
                            rs.getString("APPLICANT_EMAIL"));

                    applicant.setCoverLetter(
                            rs.getString("COVER_LETTER"));

                    applicant.setStatus(
                            rs.getString("STATUS"));

                    applicant.setAppliedAt(
                            rs.getDate("APPLIED_AT"));

                    applicant.setResumeAvailable(
                            rs.getInt("RESUME_AVAILABLE") == 1);

                    applicants.add(applicant);
                }
            }
        }

        return applicants;
    }



    public boolean updateApplicationStatus(
            int applicationId,
            int recruiterId,
            String newStatus) throws SQLException {

        if (!"SHORTLISTED".equals(newStatus)
                && !"REJECTED".equals(newStatus)
                && !"HIRED".equals(newStatus)) {
            return false;
        }

        String sql =
                "UPDATE APPLICATIONS a " +
                        "SET a.STATUS = ? " +
                        "WHERE a.APPLICATION_ID = ? " +
                        "AND EXISTS (" +
                        "    SELECT 1 " +
                        "    FROM JOBS j " +
                        "    JOIN COMPANIES c " +
                        "      ON j.COMPANY_ID = c.COMPANY_ID " +
                        "    WHERE j.JOB_ID = a.JOB_ID " +
                        "      AND c.RECRUITER_ID = ?" +
                        ")";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, applicationId);
            ps.setInt(3, recruiterId);

            return ps.executeUpdate() == 1;
        }
    }


    public Integer getApplicantIdForRecruiter(int applicationId, int recruiterId)
            throws SQLException {

        String sql =
                "SELECT a.APPLICANT_ID " +
                        "FROM APPLICATIONS a " +
                        "JOIN JOBS j ON a.JOB_ID = j.JOB_ID " +
                        "JOIN COMPANIES c ON j.COMPANY_ID = c.COMPANY_ID " +
                        "WHERE a.APPLICATION_ID = ? " +
                        "AND c.RECRUITER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, applicationId);
            ps.setInt(2, recruiterId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("APPLICANT_ID");
                }
            }
        }

        return null;
    }



    public boolean hasApplicantAppliedToRecruiterJob(
            int applicantId,
            int recruiterId) throws SQLException {

        String sql =
                "SELECT COUNT(*) " +
                        "FROM APPLICATIONS a " +
                        "JOIN JOBS j ON j.JOB_ID = a.JOB_ID " +
                        "JOIN COMPANIES c ON c.COMPANY_ID = j.COMPANY_ID " +
                        "WHERE a.APPLICANT_ID = ? " +
                        "AND c.RECRUITER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, applicantId);
            ps.setInt(2, recruiterId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }



}

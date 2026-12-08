
package com.jobportal.dao;

import com.jobportal.model.User;
import com.jobportal.model.MyJob;
import com.jobportal.model.Company;
import com.jobportal.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminDAO {

    // Get all users
    public List<User> getAllUsers() throws SQLException {
        return getFilteredUsers("", "", "");
    }

    // Search users and filter by role and account status
    public List<User> getFilteredUsers(
            String search, String role, String status) throws SQLException {

        List<User> users = new ArrayList<>();
        List<String> parameters = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT USER_ID, FULL_NAME, EMAIL, ROLE, PHONE, ACCOUNT_STATUS
                FROM USERS
                WHERE 1 = 1
                """);

        appendUserFilters(sql, parameters, search, role, status);
        sql.append(" ORDER BY USER_ID ");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            bindParameters(ps, parameters);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
        }

        return users;
    }

    // Count users matching search and filters
    public int getFilteredUsersCount(
            String search, String role, String status) throws SQLException {

        List<String> parameters = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM USERS
                WHERE 1 = 1
                """);

        appendUserFilters(sql, parameters, search, role, status);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            bindParameters(ps, parameters);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // Oracle 10g-compatible user pagination
    public List<User> getFilteredUsersPage(
            String search,
            String role,
            String status,
            int page,
            int pageSize) throws SQLException {

        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters");
        }

        List<User> users = new ArrayList<>();
        List<String> parameters = new ArrayList<>();

        StringBuilder innerSql = new StringBuilder("""
                SELECT USER_ID,
                       FULL_NAME,
                       EMAIL,
                       ROLE,
                       PHONE,
                       ACCOUNT_STATUS,
                       ROW_NUMBER() OVER (ORDER BY USER_ID) AS RN
                FROM USERS
                WHERE 1 = 1
                """);

        appendUserFilters(innerSql, parameters, search, role, status);

        int startRow = (page - 1) * pageSize + 1;
        int endRow = page * pageSize;

        String sql = """
                SELECT USER_ID,
                       FULL_NAME,
                       EMAIL,
                       ROLE,
                       PHONE,
                       ACCOUNT_STATUS
                FROM (
                """ + innerSql + """
                )
                WHERE RN BETWEEN ? AND ?
                ORDER BY RN
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int index = bindParameters(ps, parameters);
            ps.setInt(index++, startRow);
            ps.setInt(index, endRow);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapUser(rs));
                }
            }
        }

        return users;
    }

    // Shared user search and filter conditions
    private void appendUserFilters(
            StringBuilder sql,
            List<String> parameters,
            String search,
            String role,
            String status) {

        if (search != null && !search.trim().isEmpty()) {
            sql.append("""
                    AND (
                        LOWER(FULL_NAME) LIKE ?
                        OR LOWER(EMAIL) LIKE ?
                    )
                    """);

            String value = "%" + search.trim().toLowerCase() + "%";
            parameters.add(value);
            parameters.add(value);
        }

        if (role != null && !role.trim().isEmpty()) {
            String selectedRole = role.trim().toUpperCase();

            if (!List.of("ADMIN", "RECRUITER", "JOB_SEEKER")
                    .contains(selectedRole)) {
                throw new IllegalArgumentException("Invalid user role");
            }

            sql.append(" AND ROLE = ? ");
            parameters.add(selectedRole);
        }

        if (status != null && !status.trim().isEmpty()) {
            String selectedStatus = status.trim().toUpperCase();

            if (!List.of("ACTIVE", "INACTIVE").contains(selectedStatus)) {
                throw new IllegalArgumentException(
                        "Invalid account status");
            }

            sql.append(" AND ACCOUNT_STATUS = ? ");
            parameters.add(selectedStatus);
        }
    }

    // Bind parameters and return the next parameter index
    private int bindParameters(
            PreparedStatement ps, List<String> parameters)
            throws SQLException {

        int index = 1;

        for (String parameter : parameters) {
            ps.setString(index++, parameter);
        }

        return index;
    }

    // Convert a database row to a User object
    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();

        user.setUserId(rs.getInt("USER_ID"));
        user.setFullName(rs.getString("FULL_NAME"));
        user.setEmail(rs.getString("EMAIL"));
        user.setRole(rs.getString("ROLE"));
        user.setPhone(rs.getString("PHONE"));
        user.setAccountStatus(rs.getString("ACCOUNT_STATUS"));

        return user;
    }

    // Get all jobs
    public List<MyJob> getAllJobs() throws SQLException {
        return getFilteredJobs("", "");
    }

    // Search jobs by title, company, or location; filter by status
    public List<MyJob> getFilteredJobs(
            String search, String status) throws SQLException {

        List<MyJob> jobs = new ArrayList<>();
        List<String> parameters = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT j.JOB_ID,
                       j.TITLE,
                       j.LOCATION,
                       j.STATUS,
                       c.COMPANY_NAME
                FROM JOBS j
                LEFT JOIN COMPANIES c
                    ON j.COMPANY_ID = c.COMPANY_ID
                WHERE 1 = 1
                """);

        appendJobFilters(sql, parameters, search, status);
        sql.append(" ORDER BY j.JOB_ID DESC ");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            bindParameters(ps, parameters);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobs.add(mapJob(rs));
                }
            }
        }

        return jobs;
    }

    // Shared job search and filter conditions
    private void appendJobFilters(
            StringBuilder sql,
            List<String> parameters,
            String search,
            String status) {

        if (search != null && !search.trim().isEmpty()) {
            sql.append("""
                    AND (
                        LOWER(j.TITLE) LIKE ?
                        OR LOWER(c.COMPANY_NAME) LIKE ?
                        OR LOWER(j.LOCATION) LIKE ?
                    )
                    """);

            String value = "%" + search.trim().toLowerCase() + "%";
            parameters.add(value);
            parameters.add(value);
            parameters.add(value);
        }

        if (status != null && !status.trim().isEmpty()) {
            String selectedStatus = status.trim().toUpperCase();

            if (!List.of("OPEN", "CLOSED").contains(selectedStatus)) {
                throw new IllegalArgumentException("Invalid job status");
            }

            sql.append(" AND j.STATUS = ? ");
            parameters.add(selectedStatus);
        }
    }

    // Convert a database row to a MyJob object
    private MyJob mapJob(ResultSet rs) throws SQLException {
        MyJob job = new MyJob();

        job.setJobId(rs.getInt("JOB_ID"));
        job.setTitle(rs.getString("TITLE"));
        job.setLocation(rs.getString("LOCATION"));
        job.setStatus(rs.getString("STATUS"));
        job.setCompanyName(rs.getString("COMPANY_NAME"));

        return job;
    }

    // Get all companies
    public List<Company> getAllCompanies() throws SQLException {
        List<Company> companies = new ArrayList<>();

        String sql = """
                SELECT COMPANY_ID,
                       RECRUITER_ID,
                       COMPANY_NAME,
                       DESCRIPTION,
                       WEBSITE,
                       LOCATION
                FROM COMPANIES
                ORDER BY COMPANY_ID DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Company company = new Company();

                company.setCompanyId(rs.getInt("COMPANY_ID"));
                company.setRecruiterId(rs.getInt("RECRUITER_ID"));
                company.setCompanyName(rs.getString("COMPANY_NAME"));
                company.setDescription(rs.getString("DESCRIPTION"));
                company.setWebsite(rs.getString("WEBSITE"));
                company.setLocation(rs.getString("LOCATION"));

                companies.add(company);
            }
        }

        return companies;
    }

    // Dashboard statistics
    public int getTotalUsers() throws SQLException {
        return getCount("SELECT COUNT(*) FROM USERS");
    }

    public int getTotalJobs() throws SQLException {
        return getCount("SELECT COUNT(*) FROM JOBS");
    }

    public int getTotalCompanies() throws SQLException {
        return getCount("SELECT COUNT(*) FROM COMPANIES");
    }

    public int getTotalApplications() throws SQLException {
        return getCount("SELECT COUNT(*) FROM APPLICATIONS");
    }

    public int getOpenJobsCount() throws SQLException {
        return getCount(
                "SELECT COUNT(*) FROM JOBS WHERE STATUS = 'OPEN'");
    }

    public int getClosedJobsCount() throws SQLException {
        return getCount(
                "SELECT COUNT(*) FROM JOBS WHERE STATUS = 'CLOSED'");
    }

    private int getCount(String sql) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // Activate or deactivate a user; administrator accounts are protected
    public boolean updateAccountStatus(int userId, String status)
            throws SQLException {

        if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            return false;
        }

        String sql = """
                UPDATE USERS
                SET ACCOUNT_STATUS = ?
                WHERE USER_ID = ?
                  AND ROLE <> 'ADMIN'
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, userId);

            return ps.executeUpdate() == 1;
        }
    }

    // Admin can open or close any job
    public boolean updateJobStatusByAdmin(int jobId, String status)
            throws SQLException {

        if (!"OPEN".equals(status) && !"CLOSED".equals(status)) {
            return false;
        }

        String sql = """
                UPDATE JOBS
                SET STATUS = ?
                WHERE JOB_ID = ?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, jobId);

            return ps.executeUpdate() == 1;
        }
    }

    // Count jobs matching search and status filters
    public int getFilteredJobsCount(String search, String status)
            throws SQLException {

        List<String> parameters = new ArrayList<>();

        StringBuilder sql = new StringBuilder("""
                SELECT COUNT(*)
                FROM JOBS j
                LEFT JOIN COMPANIES c
                    ON j.COMPANY_ID = c.COMPANY_ID
                WHERE 1 = 1
                """);

        appendJobFilters(sql, parameters, search, status);

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            bindParameters(ps, parameters);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // Oracle 10g-compatible job pagination using ROW_NUMBER()
    public List<MyJob> getFilteredJobsPage(
            String search,
            String status,
            int page,
            int pageSize) throws SQLException {

        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters");
        }

        List<MyJob> jobs = new ArrayList<>();
        List<String> parameters = new ArrayList<>();

        StringBuilder innerSql = new StringBuilder("""
                SELECT j.JOB_ID,
                       j.TITLE,
                       j.LOCATION,
                       j.STATUS,
                       c.COMPANY_NAME,
                       ROW_NUMBER() OVER (
                           ORDER BY j.JOB_ID DESC
                       ) AS RN
                FROM JOBS j
                LEFT JOIN COMPANIES c
                    ON j.COMPANY_ID = c.COMPANY_ID
                WHERE 1 = 1
                """);

        appendJobFilters(innerSql, parameters, search, status);

        int startRow = (page - 1) * pageSize + 1;
        int endRow = page * pageSize;

        String sql = """
                SELECT JOB_ID,
                       TITLE,
                       LOCATION,
                       STATUS,
                       COMPANY_NAME
                FROM (
                """ + innerSql + """
                )
                WHERE RN BETWEEN ? AND ?
                ORDER BY RN
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int index = bindParameters(ps, parameters);
            ps.setInt(index++, startRow);
            ps.setInt(index, endRow);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    jobs.add(mapJob(rs));
                }
            }
        }

        return jobs;
    }


    public java.util.Map<String, Integer> getUsersByRole()
            throws java.sql.SQLException {

        java.util.Map<String, Integer> result =
                new java.util.LinkedHashMap<>();

        String sql = """
            SELECT ROLE, COUNT(*) AS TOTAL
            FROM USERS
            GROUP BY ROLE
            """;

        try (java.sql.Connection con =
                     com.jobportal.util.DBConnection.getConnection();
             java.sql.PreparedStatement ps =
                     con.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.put(
                        rs.getString("ROLE"),
                        rs.getInt("TOTAL")
                );
            }
        }

        return result;
    }

    public java.util.Map<String, Integer> getApplicationsByStatus()
            throws java.sql.SQLException {

        java.util.Map<String, Integer> result =
                new java.util.LinkedHashMap<>();

        String sql = """
            SELECT STATUS, COUNT(*) AS TOTAL
            FROM APPLICATIONS
            GROUP BY STATUS
            """;

        try (java.sql.Connection con =
                     com.jobportal.util.DBConnection.getConnection();
             java.sql.PreparedStatement ps =
                     con.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.put(
                        rs.getString("STATUS"),
                        rs.getInt("TOTAL")
                );
            }
        }

        return result;
    }


    public List<Map<String, Object>> getRecentUsers() throws SQLException {
        List<Map<String, Object>> users = new ArrayList<>();

        String sql =
                "SELECT USER_ID, FULL_NAME, EMAIL, ROLE, CREATED_AT " +
                        "FROM (" +
                        "  SELECT USER_ID, FULL_NAME, EMAIL, ROLE, CREATED_AT " +
                        "  FROM USERS ORDER BY CREATED_AT DESC" +
                        ") WHERE ROWNUM <= 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> user = new HashMap<>();
                user.put("userId", rs.getInt("USER_ID"));
                user.put("fullName", rs.getString("FULL_NAME"));
                user.put("email", rs.getString("EMAIL"));
                user.put("role", rs.getString("ROLE"));
                user.put("createdAt", rs.getTimestamp("CREATED_AT"));

                users.add(user);
            }
        }

        return users;
    }

    public List<Map<String, Object>> getRecentJobs() throws SQLException {
        List<Map<String, Object>> jobs = new ArrayList<>();

        String sql =
                "SELECT JOB_ID, TITLE, COMPANY_NAME, LOCATION, STATUS, POSTED_AT " +
                        "FROM (" +
                        "  SELECT j.JOB_ID, j.TITLE, c.COMPANY_NAME, j.LOCATION, " +
                        "         j.STATUS, j.POSTED_AT " +
                        "  FROM JOBS j " +
                        "  LEFT JOIN COMPANIES c ON j.COMPANY_ID = c.COMPANY_ID " +
                        "  ORDER BY j.POSTED_AT DESC" +
                        ") WHERE ROWNUM <= 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> job = new HashMap<>();
                job.put("jobId", rs.getInt("JOB_ID"));
                job.put("title", rs.getString("TITLE"));
                job.put("companyName", rs.getString("COMPANY_NAME"));
                job.put("location", rs.getString("LOCATION"));
                job.put("status", rs.getString("STATUS"));
                job.put("postedAt", rs.getTimestamp("POSTED_AT"));

                jobs.add(job);
            }
        }

        return jobs;
    }

    public List<Map<String, Object>> getRecentApplications()
            throws SQLException {

        List<Map<String, Object>> applications = new ArrayList<>();

        String sql =
                "SELECT APPLICATION_ID, APPLICANT_NAME, JOB_TITLE, " +
                        "       STATUS, APPLIED_AT " +
                        "FROM (" +
                        "  SELECT a.APPLICATION_ID, u.FULL_NAME AS APPLICANT_NAME, " +
                        "         j.TITLE AS JOB_TITLE, a.STATUS, a.APPLIED_AT " +
                        "  FROM APPLICATIONS a " +
                        "  JOIN USERS u ON a.APPLICANT_ID = u.USER_ID " +
                        "  JOIN JOBS j ON a.JOB_ID = j.JOB_ID " +
                        "  ORDER BY a.APPLIED_AT DESC" +
                        ") WHERE ROWNUM <= 5";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> application = new HashMap<>();
                application.put(
                        "applicationId", rs.getInt("APPLICATION_ID"));
                application.put(
                        "applicantName", rs.getString("APPLICANT_NAME"));
                application.put(
                        "jobTitle", rs.getString("JOB_TITLE"));
                application.put("status", rs.getString("STATUS"));
                application.put(
                        "appliedAt", rs.getTimestamp("APPLIED_AT"));

                applications.add(application);
            }
        }

        return applications;
    }


    // ==========================================
    // DATE-FILTERED DASHBOARD STATISTICS
    // ==========================================

//    private void appendDateRange(
//            StringBuilder sql,
//            List<String> parameters,
//            String dateColumn,
//            String startDate,
//            String endDate) {
//
//        if (startDate != null && !startDate.isBlank()) {
//            sql.append(" AND ").append(dateColumn)
//                    .append(" >= TO_DATE(?, 'YYYY-MM-DD') ");
//            parameters.add(startDate);
//        }
//
//        if (endDate != null && !endDate.isBlank()) {
//            sql.append(" AND ").append(dateColumn)
//                    .append(" < TO_DATE(?, 'YYYY-MM-DD') + 1 ");
//            parameters.add(endDate);
//        }
//    }
//
//    private int getDateFilteredCount(
//            String table,
//            String dateColumn,
//            String condition,
//            String startDate,
//            String endDate) throws SQLException {
//
//        List<String> parameters = new ArrayList<>();
//
//        StringBuilder sql = new StringBuilder(
//                "SELECT COUNT(*) FROM " + table + " WHERE 1 = 1 ");
//
//        if (condition != null && !condition.isBlank()) {
//            sql.append(" AND ").append(condition).append(" ");
//        }
//
//        appendDateRange(
//                sql, parameters, dateColumn, startDate, endDate);
//
//        try (Connection con = DBConnection.getConnection();
//             PreparedStatement ps =
//                     con.prepareStatement(sql.toString())) {
//
//            bindParameters(ps, parameters);
//
//            try (ResultSet rs = ps.executeQuery()) {
//                return rs.next() ? rs.getInt(1) : 0;
//            }
//        }
//    }
//
//    public int getTotalUsers(
//            String startDate, String endDate) throws SQLException {
//
//        return getDateFilteredCount(
//                "USERS", "CREATED_AT", null, startDate, endDate);
//    }
//
//    public int getTotalJobs(
//            String startDate, String endDate) throws SQLException {
//
//        return getDateFilteredCount(
//                "JOBS", "POSTED_AT", null, startDate, endDate);
//    }
//
//    public int getTotalApplications(
//            String startDate, String endDate) throws SQLException {
//
//        return getDateFilteredCount(
//                "APPLICATIONS", "APPLIED_AT", null,
//                startDate, endDate);
//    }
//
//    public int getOpenJobsCount(
//            String startDate, String endDate) throws SQLException {
//
//        return getDateFilteredCount(
//                "JOBS", "POSTED_AT", "STATUS = 'OPEN'",
//                startDate, endDate);
//    }
//
//    public int getClosedJobsCount(
//            String startDate, String endDate) throws SQLException {
//
//        return getDateFilteredCount(
//                "JOBS", "POSTED_AT", "STATUS = 'CLOSED'",
//                startDate, endDate);
//    }
//
//    // Companies with at least one job posted during the period.
//    public int getCompaniesWithJobsInDateRange(
//            String startDate, String endDate) throws SQLException {
//
//        List<String> parameters = new ArrayList<>();
//
//        StringBuilder sql = new StringBuilder("""
//                SELECT COUNT(DISTINCT c.COMPANY_ID)
//                FROM COMPANIES c
//                JOIN JOBS j ON j.COMPANY_ID = c.COMPANY_ID
//                WHERE 1 = 1
//                """);
//
//        appendDateRange(
//                sql, parameters, "j.POSTED_AT",
//                startDate, endDate);
//
//        try (Connection con = DBConnection.getConnection();
//             PreparedStatement ps =
//                     con.prepareStatement(sql.toString())) {
//
//            bindParameters(ps, parameters);
//
//            try (ResultSet rs = ps.executeQuery()) {
//                return rs.next() ? rs.getInt(1) : 0;
//            }
//        }
//    }
//
//    // ==========================================
//    // DATE-FILTERED CHART DATA
//    // ==========================================
//
//    public Map<String, Integer> getUsersByRole(
//            String startDate, String endDate) throws SQLException {
//
//        Map<String, Integer> result = new java.util.LinkedHashMap<>();
//        List<String> parameters = new ArrayList<>();
//
//        StringBuilder sql = new StringBuilder("""
//                SELECT ROLE, COUNT(*) AS TOTAL
//                FROM USERS
//                WHERE 1 = 1
//                """);
//
//        appendDateRange(
//                sql, parameters, "CREATED_AT", startDate, endDate);
//
//        sql.append(" GROUP BY ROLE ORDER BY ROLE ");
//
//        try (Connection con = DBConnection.getConnection();
//             PreparedStatement ps =
//                     con.prepareStatement(sql.toString())) {
//
//            bindParameters(ps, parameters);
//
//            try (ResultSet rs = ps.executeQuery()) {
//                while (rs.next()) {
//                    result.put(
//                            rs.getString("ROLE"),
//                            rs.getInt("TOTAL"));
//                }
//            }
//        }
//
//        return result;
//    }
//
//    public Map<String, Integer> getApplicationsByStatus(
//            String startDate, String endDate) throws SQLException {
//
//        Map<String, Integer> result = new java.util.LinkedHashMap<>();
//        List<String> parameters = new ArrayList<>();
//
//        StringBuilder sql = new StringBuilder("""
//                SELECT STATUS, COUNT(*) AS TOTAL
//                FROM APPLICATIONS
//                WHERE 1 = 1
//                """);
//
//        appendDateRange(
//                sql, parameters, "APPLIED_AT", startDate, endDate);
//
//        sql.append(" GROUP BY STATUS ORDER BY STATUS ");
//
//        try (Connection con = DBConnection.getConnection();
//             PreparedStatement ps =
//                     con.prepareStatement(sql.toString())) {
//
//            bindParameters(ps, parameters);
//
//            try (ResultSet rs = ps.executeQuery()) {
//                while (rs.next()) {
//                    result.put(
//                            rs.getString("STATUS"),
//                            rs.getInt("TOTAL"));
//                }
//            }
//        }
//
//        return result;
//    }
//
//    // ==========================================
//    // DATE-FILTERED RECENT ACTIVITY
//    // ==========================================
//
//    public List<Map<String, Object>> getRecentUsers(
//            String startDate, String endDate) throws SQLException {
//
//        List<Map<String, Object>> users = new ArrayList<>();
//        List<String> parameters = new ArrayList<>();
//
//        StringBuilder sql = new StringBuilder("""
//                SELECT USER_ID, FULL_NAME, EMAIL, ROLE, CREATED_AT
//                FROM (
//                    SELECT USER_ID, FULL_NAME, EMAIL, ROLE, CREATED_AT
//                    FROM USERS
//                    WHERE 1 = 1
//                """);
//
//        appendDateRange(
//                sql, parameters, "CREATED_AT", startDate, endDate);
//
//        sql.append("""
//                    ORDER BY CREATED_AT DESC
//                )
//                WHERE ROWNUM <= 5
//                """);
//
//        try (Connection con = DBConnection.getConnection();
//             PreparedStatement ps =
//                     con.prepareStatement(sql.toString())) {
//
//            bindParameters(ps, parameters);
//
//            try (ResultSet rs = ps.executeQuery()) {
//                while (rs.next()) {
//                    Map<String, Object> user = new HashMap<>();
//                    user.put("userId", rs.getInt("USER_ID"));
//                    user.put("fullName", rs.getString("FULL_NAME"));
//                    user.put("email", rs.getString("EMAIL"));
//                    user.put("role", rs.getString("ROLE"));
//                    user.put("createdAt", rs.getTimestamp("CREATED_AT"));
//                    users.add(user);
//                }
//            }
//        }
//
//        return users;
//    }
//
//    public List<Map<String, Object>> getRecentJobs(
//            String startDate, String endDate) throws SQLException {
//
//        List<Map<String, Object>> jobs = new ArrayList<>();
//        List<String> parameters = new ArrayList<>();
//
//        StringBuilder sql = new StringBuilder("""
//                SELECT JOB_ID, TITLE, COMPANY_NAME, LOCATION,
//                       STATUS, POSTED_AT
//                FROM (
//                    SELECT j.JOB_ID, j.TITLE, c.COMPANY_NAME,
//                           j.LOCATION, j.STATUS, j.POSTED_AT
//                    FROM JOBS j
//                    LEFT JOIN COMPANIES c
//                        ON j.COMPANY_ID = c.COMPANY_ID
//                    WHERE 1 = 1
//                """);
//
//        appendDateRange(
//                sql, parameters, "j.POSTED_AT", startDate, endDate);
//
//        sql.append("""
//                    ORDER BY j.POSTED_AT DESC
//                )
//                WHERE ROWNUM <= 5
//                """);
//
//        try (Connection con = DBConnection.getConnection();
//             PreparedStatement ps =
//                     con.prepareStatement(sql.toString())) {
//
//            bindParameters(ps, parameters);
//
//            try (ResultSet rs = ps.executeQuery()) {
//                while (rs.next()) {
//                    Map<String, Object> job = new HashMap<>();
//                    job.put("jobId", rs.getInt("JOB_ID"));
//                    job.put("title", rs.getString("TITLE"));
//                    job.put("companyName", rs.getString("COMPANY_NAME"));
//                    job.put("location", rs.getString("LOCATION"));
//                    job.put("status", rs.getString("STATUS"));
//                    job.put("postedAt", rs.getTimestamp("POSTED_AT"));
//                    jobs.add(job);
//                }
//            }
//        }
//
//        return jobs;
//    }
//
//    public List<Map<String, Object>> getRecentApplications(
//            String startDate, String endDate) throws SQLException {
//
//        List<Map<String, Object>> applications = new ArrayList<>();
//        List<String> parameters = new ArrayList<>();
//
//        StringBuilder sql = new StringBuilder("""
//                SELECT APPLICATION_ID, APPLICANT_NAME, JOB_TITLE,
//                       STATUS, APPLIED_AT
//                FROM (
//                    SELECT a.APPLICATION_ID,
//                           u.FULL_NAME AS APPLICANT_NAME,
//                           j.TITLE AS JOB_TITLE,
//                           a.STATUS, a.APPLIED_AT
//                    FROM APPLICATIONS a
//                    JOIN USERS u ON a.APPLICANT_ID = u.USER_ID
//                    JOIN JOBS j ON a.JOB_ID = j.JOB_ID
//                    WHERE 1 = 1
//                """);
//
//        appendDateRange(
//                sql, parameters, "a.APPLIED_AT", startDate, endDate);
//
//        sql.append("""
//                    ORDER BY a.APPLIED_AT DESC
//                )
//                WHERE ROWNUM <= 5
//                """);
//
//        try (Connection con = DBConnection.getConnection();
//             PreparedStatement ps =
//                     con.prepareStatement(sql.toString())) {
//
//            bindParameters(ps, parameters);
//
//            try (ResultSet rs = ps.executeQuery()) {
//                while (rs.next()) {
//                    Map<String, Object> application = new HashMap<>();
//                    application.put(
//                            "applicationId",
//                            rs.getInt("APPLICATION_ID"));
//                    application.put(
//                            "applicantName",
//                            rs.getString("APPLICANT_NAME"));
//                    application.put(
//                            "jobTitle", rs.getString("JOB_TITLE"));
//                    application.put("status", rs.getString("STATUS"));
//                    application.put(
//                            "appliedAt", rs.getTimestamp("APPLIED_AT"));
//                    applications.add(application);
//                }
//            }
//        }
//
//        return applications;
//    }


}

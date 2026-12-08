
package com.jobportal.dao;

import com.jobportal.model.Job;
import com.jobportal.util.DBConnection;
import com.jobportal.model.MyJob;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class JobDAO {

    public List<Job> getAllOpenJobs() throws SQLException {

        List<Job> jobs = new ArrayList<>();

        String sql = "SELECT JOB_ID, COMPANY_ID, CATEGORY_ID, " +
                "TITLE, DESCRIPTION, LOCATION, JOB_TYPE, " +
                "SALARY_MIN, SALARY_MAX, STATUS, POSTED_AT " +
                "FROM JOBS " +
                "WHERE STATUS = ? " +
                "ORDER BY POSTED_AT DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "OPEN");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Job job = new Job();

                    job.setJobId(rs.getInt("JOB_ID"));
                    job.setCompanyId(rs.getInt("COMPANY_ID"));

                    int categoryId = rs.getInt("CATEGORY_ID");
                    job.setCategoryId(
                            rs.wasNull() ? null : categoryId
                    );

                    job.setTitle(rs.getString("TITLE"));
                    job.setDescription(rs.getString("DESCRIPTION"));
                    job.setLocation(rs.getString("LOCATION"));
                    job.setJobType(rs.getString("JOB_TYPE"));

                    double salaryMin = rs.getDouble("SALARY_MIN");
                    job.setSalaryMin(
                            rs.wasNull() ? null : salaryMin
                    );

                    double salaryMax = rs.getDouble("SALARY_MAX");
                    job.setSalaryMax(
                            rs.wasNull() ? null : salaryMax
                    );

                    job.setStatus(rs.getString("STATUS"));
                    job.setPostedAt(rs.getDate("POSTED_AT"));

                    jobs.add(job);
                }
            }
        }

        return jobs;
    }


    public Job getOpenJobById(int jobId) throws SQLException {

        String sql = "SELECT JOB_ID, COMPANY_ID, CATEGORY_ID, " +
                "TITLE, DESCRIPTION, LOCATION, JOB_TYPE, " +
                "SALARY_MIN, SALARY_MAX, STATUS, POSTED_AT " +
                "FROM JOBS WHERE JOB_ID = ? AND STATUS = 'OPEN'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, jobId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Job job = new Job();

                    job.setJobId(rs.getInt("JOB_ID"));
                    job.setCompanyId(rs.getInt("COMPANY_ID"));

                    int categoryId = rs.getInt("CATEGORY_ID");
                    job.setCategoryId(
                            rs.wasNull() ? null : categoryId
                    );

                    job.setTitle(rs.getString("TITLE"));
                    job.setDescription(rs.getString("DESCRIPTION"));
                    job.setLocation(rs.getString("LOCATION"));
                    job.setJobType(rs.getString("JOB_TYPE"));

                    double min = rs.getDouble("SALARY_MIN");
                    job.setSalaryMin(rs.wasNull() ? null : min);

                    double max = rs.getDouble("SALARY_MAX");
                    job.setSalaryMax(rs.wasNull() ? null : max);

                    job.setStatus(rs.getString("STATUS"));
                    job.setPostedAt(rs.getDate("POSTED_AT"));

                    return job;
                }
            }
        }

        return null;
    }


    public boolean createJob(
            int companyId,
            int categoryId,
            String title,
            String description,
            String location,
            String jobType,
            BigDecimal salaryMin,
            BigDecimal salaryMax) throws SQLException {

        String sql =
                "INSERT INTO JOBS " +
                        "(JOB_ID, COMPANY_ID, CATEGORY_ID, TITLE, DESCRIPTION, " +
                        "LOCATION, JOB_TYPE, SALARY_MIN, SALARY_MAX, STATUS, POSTED_AT) " +
                        "VALUES (SEQ_JOBS.NEXTVAL, ?, ?, ?, ?, ?, ?, ?, ?, 'OPEN', SYSDATE)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, companyId);
            ps.setInt(2, categoryId);
            ps.setString(3, title.trim());
            ps.setString(4, description.trim());
            ps.setString(5, location.trim());
            ps.setString(6, jobType);
            ps.setBigDecimal(7, salaryMin);
            ps.setBigDecimal(8, salaryMax);

            return ps.executeUpdate() == 1;
        }
    }


    public List<MyJob> getJobsByRecruiter(int recruiterId)
            throws SQLException {

        List<MyJob> jobs = new ArrayList<>();

        String sql =
                "SELECT j.JOB_ID, j.TITLE, j.LOCATION, j.JOB_TYPE, " +
                        "j.SALARY_MIN, j.SALARY_MAX, j.STATUS, j.POSTED_AT " +
                        "FROM JOBS j " +
                        "JOIN COMPANIES c ON j.COMPANY_ID = c.COMPANY_ID " +
                        "WHERE c.RECRUITER_ID = ? " +
                        "ORDER BY j.POSTED_AT DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, recruiterId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    MyJob job = new MyJob();

                    job.setJobId(rs.getInt("JOB_ID"));
                    job.setTitle(rs.getString("TITLE"));
                    job.setLocation(rs.getString("LOCATION"));
                    job.setJobType(rs.getString("JOB_TYPE"));
                    job.setSalaryMin(rs.getDouble("SALARY_MIN"));
                    job.setSalaryMax(rs.getDouble("SALARY_MAX"));
                    job.setStatus(rs.getString("STATUS"));
                    job.setPostedAt(rs.getDate("POSTED_AT"));

                    jobs.add(job);
                }
            }
        }

        return jobs;
    }


    public boolean updateJobStatus(int jobId, int recruiterId, String newStatus)
            throws SQLException {

        if (!"OPEN".equals(newStatus) && !"CLOSED".equals(newStatus)) {
            return false;
        }

        String sql =
                "UPDATE JOBS j " +
                        "SET STATUS = ? " +
                        "WHERE j.JOB_ID = ? " +
                        "AND EXISTS (" +
                        "    SELECT 1 FROM COMPANIES c " +
                        "    WHERE c.COMPANY_ID = j.COMPANY_ID " +
                        "    AND c.RECRUITER_ID = ?" +
                        ")";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, jobId);
            ps.setInt(3, recruiterId);

            return ps.executeUpdate() == 1;
        }
    }

    public boolean updateJob(
            int jobId,
            int recruiterId,
            int categoryId,
            String title,
            String description,
            String location,
            String jobType,
            BigDecimal salaryMin,
            BigDecimal salaryMax) throws SQLException {

        if (title == null || title.trim().isEmpty()
                || description == null || description.trim().isEmpty()
                || location == null || location.trim().isEmpty()
                || jobType == null || jobType.trim().isEmpty()) {
            return false;
        }

        if (salaryMin != null && salaryMax != null
                && salaryMin.compareTo(salaryMax) > 0) {
            return false;
        }

        String sql =
                "UPDATE JOBS j SET " +
                        "CATEGORY_ID = ?, " +
                        "TITLE = ?, " +
                        "DESCRIPTION = ?, " +
                        "LOCATION = ?, " +
                        "JOB_TYPE = ?, " +
                        "SALARY_MIN = ?, " +
                        "SALARY_MAX = ? " +
                        "WHERE JOB_ID = ? " +
                        "AND EXISTS (" +
                        "    SELECT 1 FROM COMPANIES c " +
                        "    WHERE c.COMPANY_ID = j.COMPANY_ID " +
                        "    AND c.RECRUITER_ID = ?" +
                        ")";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, categoryId);
            ps.setString(2, title.trim());
            ps.setString(3, description.trim());
            ps.setString(4, location.trim());
            ps.setString(5, jobType);
            ps.setBigDecimal(6, salaryMin);
            ps.setBigDecimal(7, salaryMax);
            ps.setInt(8, jobId);
            ps.setInt(9, recruiterId);

            return ps.executeUpdate() == 1;
        }
    }


    public Job getJobByIdForRecruiter(int jobId, int recruiterId)
            throws SQLException {

        String sql =
                "SELECT j.JOB_ID, j.COMPANY_ID, j.CATEGORY_ID, " +
                        "j.TITLE, j.DESCRIPTION, j.LOCATION, j.JOB_TYPE, " +
                        "j.SALARY_MIN, j.SALARY_MAX, j.STATUS, j.POSTED_AT " +
                        "FROM JOBS j " +
                        "JOIN COMPANIES c ON j.COMPANY_ID = c.COMPANY_ID " +
                        "WHERE j.JOB_ID = ? AND c.RECRUITER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, jobId);
            ps.setInt(2, recruiterId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Job job = new Job();

                    job.setJobId(rs.getInt("JOB_ID"));
                    job.setCompanyId(rs.getInt("COMPANY_ID"));

                    int categoryId = rs.getInt("CATEGORY_ID");
                    job.setCategoryId(rs.wasNull() ? null : categoryId);

                    job.setTitle(rs.getString("TITLE"));
                    job.setDescription(rs.getString("DESCRIPTION"));
                    job.setLocation(rs.getString("LOCATION"));
                    job.setJobType(rs.getString("JOB_TYPE"));

                    double min = rs.getDouble("SALARY_MIN");
                    job.setSalaryMin(rs.wasNull() ? null : min);

                    double max = rs.getDouble("SALARY_MAX");
                    job.setSalaryMax(rs.wasNull() ? null : max);

                    job.setStatus(rs.getString("STATUS"));
                    job.setPostedAt(rs.getDate("POSTED_AT"));

                    return job;
                }
            }
        }

        return null;
    }



}

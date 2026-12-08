
package com.jobportal.dao;

import com.jobportal.model.User;
import com.jobportal.util.DBConnection;
import com.jobportal.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public boolean registerUser(User user) throws SQLException {

        String sql = "INSERT INTO USERS " +
                "(USER_ID, FULL_NAME, EMAIL, PASSWORD_HASH, ROLE) " +
                "VALUES (seq_users.NEXTVAL, ?, ?, ?, ?)";

        String hashedPassword =
                PasswordUtil.hashPassword(user.getPassword());

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getFullName().trim());
            ps.setString(2, user.getEmail().trim().toLowerCase());
            ps.setString(3, hashedPassword);
            ps.setString(4, user.getRole());

            return ps.executeUpdate() == 1;
        }
    }

    public User findByEmail(String email) throws SQLException {

        String sql = "SELECT USER_ID, FULL_NAME, EMAIL, " +
                "PASSWORD_HASH, ROLE, ACCOUNT_STATUS " +
                "FROM USERS WHERE LOWER(EMAIL) = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    User user = new User();

                    user.setUserId(rs.getInt("USER_ID"));
                    user.setFullName(rs.getString("FULL_NAME"));
                    user.setEmail(rs.getString("EMAIL"));

                    // Store the hash in the existing password property.
                    user.setPassword(rs.getString("PASSWORD_HASH"));
                    user.setRole(rs.getString("ROLE"));
                    user.setAccountStatus(rs.getString("ACCOUNT_STATUS"));

                    return user;
                }
            }
        }

        return null;
    }


    public User getProfileById(int userId) throws SQLException {

        String sql =
                "SELECT USER_ID, FULL_NAME, EMAIL, PHONE, ROLE " +
                        "FROM USERS " +
                        "WHERE USER_ID = ? AND ROLE = 'JOB_SEEKER'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    User user = new User();

                    user.setUserId(rs.getInt("USER_ID"));
                    user.setFullName(rs.getString("FULL_NAME"));
                    user.setEmail(rs.getString("EMAIL"));
                    user.setPhone(rs.getString("PHONE"));
                    user.setRole(rs.getString("ROLE"));

                    return user;
                }
            }
        }

        return null;
    }

    public boolean updateProfile(
            int userId,
            String fullName,
            String email,
            String phone) throws SQLException {

        String sql =
                "UPDATE USERS " +
                        "SET FULL_NAME = ?, EMAIL = ?, PHONE = ? " +
                        "WHERE USER_ID = ? AND ROLE = 'JOB_SEEKER'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, fullName.trim());
            ps.setString(2, email.trim());
            ps.setString(3, phone == null || phone.isBlank()
                    ? null : phone.trim());
            ps.setInt(4, userId);

            return ps.executeUpdate() == 1;
        }
    }

    public User getProfessionalProfile(int userId) throws SQLException {

        String sql = "SELECT SKILLS, EDUCATION, EXPERIENCE_YEARS, " +
                "EXPERIENCE_DETAILS, RESUME_FILE_NAME, RESUME_FILE_PATH " +
                "FROM JOB_SEEKER_PROFILES WHERE USER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    User user = new User();

                    user.setUserId(userId);
                    user.setSkills(rs.getString("SKILLS"));
                    user.setEducation(rs.getString("EDUCATION"));

                    double years = rs.getDouble("EXPERIENCE_YEARS");
                    user.setExperienceYears(
                            rs.wasNull() ? 0.0 : years
                    );

                    user.setExperienceDetails(
                            rs.getString("EXPERIENCE_DETAILS")
                    );

                    user.setResumeFileName(
                            rs.getString("RESUME_FILE_NAME")
                    );

                    user.setResumeFilePath(
                            rs.getString("RESUME_FILE_PATH")
                    );

                    return user;
                }
            }
        }

        return null;
    }

    public boolean saveProfessionalProfile(User user) throws SQLException {

        String updateSql = "UPDATE JOB_SEEKER_PROFILES SET " +
                "SKILLS = ?, EDUCATION = ?, EXPERIENCE_YEARS = ?, " +
                "EXPERIENCE_DETAILS = ?, UPDATED_AT = CURRENT_TIMESTAMP " +
                "WHERE USER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement updatePs = con.prepareStatement(updateSql)) {

            updatePs.setString(1, user.getSkills());
            updatePs.setString(2, user.getEducation());
            updatePs.setDouble(3, user.getExperienceYears());
            updatePs.setString(4, user.getExperienceDetails());
            updatePs.setInt(5, user.getUserId());

            if (updatePs.executeUpdate() > 0) {
                return true;
            }
        }

        String insertSql = "INSERT INTO JOB_SEEKER_PROFILES " +
                "(PROFILE_ID, USER_ID, SKILLS, EDUCATION, " +
                "EXPERIENCE_YEARS, EXPERIENCE_DETAILS) " +
                "VALUES (SEQ_JOB_SEEKER_PROFILES.NEXTVAL, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement insertPs = con.prepareStatement(insertSql)) {

            insertPs.setInt(1, user.getUserId());
            insertPs.setString(2, user.getSkills());
            insertPs.setString(3, user.getEducation());
            insertPs.setDouble(4, user.getExperienceYears());
            insertPs.setString(5, user.getExperienceDetails());

            return insertPs.executeUpdate() == 1;
        }
    }


    public boolean saveResumeDetails(
            int userId,
            String originalFileName,
            String storedFilePath) throws SQLException {

        String updateSql =
                "UPDATE JOB_SEEKER_PROFILES " +
                        "SET RESUME_FILE_NAME = ?, RESUME_FILE_PATH = ?, " +
                        "UPDATED_AT = CURRENT_TIMESTAMP " +
                        "WHERE USER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(updateSql)) {

            ps.setString(1, originalFileName);
            ps.setString(2, storedFilePath);
            ps.setInt(3, userId);

            if (ps.executeUpdate() > 0) {
                return true;
            }
        }

        String insertSql =
                "INSERT INTO JOB_SEEKER_PROFILES " +
                        "(PROFILE_ID, USER_ID, RESUME_FILE_NAME, RESUME_FILE_PATH) " +
                        "VALUES (SEQ_JOB_SEEKER_PROFILES.NEXTVAL, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(insertSql)) {

            ps.setInt(1, userId);
            ps.setString(2, originalFileName);
            ps.setString(3, storedFilePath);

            return ps.executeUpdate() == 1;
        }
    }

    public User getResumeDetails(int userId) throws SQLException {

        String sql =
                "SELECT RESUME_FILE_NAME, RESUME_FILE_PATH " +
                        "FROM JOB_SEEKER_PROFILES " +
                        "WHERE USER_ID = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(userId);
                    user.setResumeFileName(
                            rs.getString("RESUME_FILE_NAME"));
                    user.setResumeFilePath(
                            rs.getString("RESUME_FILE_PATH"));
                    return user;
                }
            }
        }

        return null;
    }


}

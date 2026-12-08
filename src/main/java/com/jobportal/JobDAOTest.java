
package com.jobportal;

import com.jobportal.dao.JobDAO;
import com.jobportal.model.Job;

import java.sql.SQLException;
import java.util.List;

public class JobDAOTest {

    public static void main(String[] args) {

        JobDAO jobDAO = new JobDAO();

        try {
            List<Job> jobs = jobDAO.getAllOpenJobs();

            System.out.println("Total open jobs: " + jobs.size());

            for (Job job : jobs) {
                System.out.println("------------------------");
                System.out.println("Job ID: " + job.getJobId());
                System.out.println("Title: " + job.getTitle());
                System.out.println("Location: " + job.getLocation());
                System.out.println("Job Type: " + job.getJobType());
                System.out.println("Status: " + job.getStatus());
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

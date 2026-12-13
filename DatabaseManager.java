package org.example.database;

import org.example.models.Candidate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import org.example.models.Job;
import java.sql.ResultSet;

public class DatabaseManager {

    public void saveCandidateProfile(Candidate candidate) {
        String query = "INSERT INTO candidate_profiles " +
                "(user_id, full_name, education, experience, skills) " +
                "VALUES (?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "full_name = VALUES(full_name), " +
                "education = VALUES(education), " +
                "experience = VALUES(experience), " +
                "skills = VALUES(skills)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query))
        {
            ps.setInt(1, candidate.getUserId());
            ps.setString(2, candidate.getCandidateName());
            ps.setString(3, candidate.getEducation());
            ps.setInt(4, candidate.getExperience());
            ps.setString(5, String.join(", ", candidate.getSkills()));
            ps.executeUpdate();
            System.out.println("Candidate profile saved in MySQL!");
        }

        catch (Exception e) {
            System.out.println("Error saving candidate profile!");
            System.out.println(e.getMessage());
        }
    }

    public void saveJob(Job job, int recruiterId) {
        String query = "INSERT INTO jobs " + "(job_title, company_name, description, required_skills, minimum_experience, posted_by) " + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, job.getJobTitle());
            ps.setString(2, job.getCompanyName());
            ps.setString(3, job.getDescription());
            ps.setString(4, String.join(", ", job.getRequiredSkills()));
            ps.setInt(5, job.getMinimumExperience());
            ps.setInt(6, recruiterId);
            ps.executeUpdate();
            System.out.println("Job posted successfully!");

        }

        catch (Exception e) {
            System.out.println("Error posting job!");
            System.out.println(e.getMessage());
        }
    }

    public void displayPublicJobs() {
        String query = "SELECT job_id, job_title, company_name, description FROM jobs";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\n===== AVAILABLE JOBS =====");
            boolean found = false;

            while (rs.next()) {
                found = true;
                System.out.println("\nJob ID: " + rs.getInt("job_id"));
                System.out.println("Job Title: " + rs.getString("job_title"));
                System.out.println("Company: " + rs.getString("company_name"));
                System.out.println("Description: " + rs.getString("description"));
                System.out.println("-----------------------------");
            }

            if (!found) {
                System.out.println("No jobs available currently.");
            }
        }

        catch (Exception e) {
            System.out.println("Error displaying jobs!");
            System.out.println(e.getMessage());
        }
    }

    public Candidate getCandidateProfile(int userId) {
        String query = "SELECT * FROM candidate_profiles WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("full_name");
                    String education = rs.getString("education");
                    int experience = rs.getInt("experience");
                    String skillData = rs.getString("skills");
                    ArrayList<String> skills = new ArrayList<>();
                    String[] skillArray = skillData.split(",");

                    for (String skill : skillArray) {skills.add(skill.trim());}
                    Candidate candidate = new Candidate(userId, name, education, experience, skills);
                    return candidate;
                }
            }
        }

        catch (Exception e) {
            System.out.println("Error retrieving candidate profile!");
            System.out.println(e.getMessage());
        }
        return null;
    }

    public ArrayList<Candidate> getAllCandidateProfiles() {
        ArrayList<Candidate> candidates = new ArrayList<>();
        String query = "SELECT * FROM candidate_profiles";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int userId = rs.getInt("user_id");
                String name = rs.getString("full_name");
                String education = rs.getString("education");
                int experience = rs.getInt("experience");
                String skillData = rs.getString("skills");
                ArrayList<String> skills = new ArrayList<>();

                if (skillData != null && !skillData.isEmpty()) {
                    String[] skillArray = skillData.split(",");

                    for (String skill : skillArray) {
                        skills.add(skill.trim());
                    }
                }
                Candidate candidate = new Candidate(userId, name, education, experience, skills);
                candidates.add(candidate);
            }
        }

        catch (SQLException e) {
            System.out.println("Error retrieving candidates: " + e.getMessage());
        }
        return candidates;
    }

    public Job getJobById(int jobId) {
        String query = "SELECT * FROM jobs WHERE job_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, jobId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String title = rs.getString("job_title");
                    String company = rs.getString("company_name");
                    String description = rs.getString("description");
                    String skillData = rs.getString("required_skills");
                    int experience = rs.getInt("minimum_experience");
                    ArrayList<String> skills = new ArrayList<>();
                    String[] skillArray = skillData.split(",");

                    for (String skill : skillArray) {
                        skills.add(skill.trim());
                    }
                    return new Job(
                            jobId, title, company, description, skills, experience
                    );
                }
            }
        }

        catch (Exception e) {
            System.out.println("Error retrieving job!");
            System.out.println(e.getMessage());
        }
        return null;
    }

    // Count candidates who have uploaded their profiles
    public int getTotalCandidates() {
        int count = 0;
        String query = "SELECT COUNT(*) FROM candidate_profiles";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                count = rs.getInt(1);
            }
        }

        catch (SQLException e) {
            System.out.println("Error counting candidates: " + e.getMessage());
        }
        return count;
    }

    // Count total jobs posted
    public int getTotalJobs() {
        int count = 0;
        String query = "SELECT COUNT(*) FROM jobs";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                count = rs.getInt(1);
            }
        }
        catch (SQLException e) {
            System.out.println("Error counting jobs: " + e.getMessage());
        }
        return count;
    }

}

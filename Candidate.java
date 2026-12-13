package org.example.models;

import java.util.ArrayList;

public class Candidate extends User {
    private int candidateId;
    private Resume resume;
    public Candidate(int candidateId, String candidateName, String education, int experience, ArrayList<String> skills) {
        super(candidateId, candidateName, "");
        this.candidateId = candidateId;
        this.resume = new Resume(
                candidateName,
                education,
                experience,
                skills
        );
    }

    // Constructor used when a candidate logs in
    public Candidate(int userId, String username, String password) {
        super(userId, username, password);
        this.candidateId = userId;
        this.resume = null;
    }

    public int getCandidateId() {
        return candidateId;
    }

    public String getCandidateName() {
        return resume.getCandidateName();
    }

    public String getEducation() {
        return resume.getEducation();
    }

    public int getExperience() {
        return resume.getExperience();
    }

    public ArrayList<String> getSkills() {
        return resume.getSkills();
    }

    @Override
    public void showDashboard() {
        System.out.println("\n===== CANDIDATE DASHBOARD =====");
        System.out.println("1. Upload Resume");
        System.out.println("2. Find Matching Jobs");
        System.out.println("3. View Profile");
        System.out.println("4. Logout");
    }
}
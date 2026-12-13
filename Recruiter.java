package org.example.models;

public class Recruiter extends User {
    public Recruiter(int userId, String username, String password) {
        super(userId, username, password);
    }
    @Override
    public void showDashboard() {
        System.out.println("\n===== RECRUITER DASHBOARD =====");
        System.out.println("1. Post Job");
        System.out.println("2. View Candidates");
        System.out.println("3. Rank Candidates");
        System.out.println("4. View Reports");
        System.out.println("5. Logout");
    }
}
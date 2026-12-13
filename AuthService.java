package org.example.services;

import org.example.models.User;
import org.example.models.Candidate;
import org.example.models.Recruiter;
import org.example.database.DatabaseConnection;
import org.example.utilities.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthService {
    // Register a candidate
    public boolean registerCandidate(String username, String password) {
        return registerUser(username, password, "CANDIDATE");
    }
    // Register a recruiter
    public boolean registerRecruiter(String username, String password) {
        return registerUser(username, password, "ADMIN");
    }
    // Common registration method
    private boolean registerUser(
            String username, String password, String role) {
        String query = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";

        try {
            String hashedPassword = PasswordUtil.hashPassword(password);

            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, username);
                ps.setString(2, hashedPassword);
                ps.setString(3, role);
                ps.executeUpdate();
                System.out.println("Registration successful!");
                return true;
            }
        }

        catch (Exception e) {
            System.out.println("Registration failed!");
            System.out.println(e.getMessage());
            return false;
        }
    }
    // Login method
    public User login(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    String storedPassword = rs.getString("password");

                    if (PasswordUtil.verifyPassword(password, storedPassword)) {
                        int userId = rs.getInt("user_id");
                        String role = rs.getString("role");
                        System.out.println("Login successful!");

                        if (role.equals("CANDIDATE")) {
                            return new Candidate(userId, username, password);
                        }

                        if (role.equals("ADMIN")) {
                            return new Recruiter(userId, username, password);
                        }
                    }
                }
            }
            System.out.println("Invalid username or password!");
        }

        catch (Exception e) {
            System.out.println("Login error!");
            System.out.println(e.getMessage());
        }
        return null;
    }
}

package org.example;

import org.example.services.AuthService;
public class RecruiterSetup {
    public static void main(String[] args) {
        AuthService authService = new AuthService();
        authService.registerRecruiter("admin", "admin123");
    }
}
